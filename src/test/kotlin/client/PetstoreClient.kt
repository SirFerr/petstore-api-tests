package client

import dto.OrderDto
import dto.PetDto
import dto.UserDto
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonArray
import org.slf4j.LoggerFactory

class PetstoreClient : AutoCloseable {

    private val log = LoggerFactory.getLogger(PetstoreClient::class.java)

    private val http = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    encodeDefaults = true
                }
            )
        }

        install(HttpTimeout) {
            connectTimeoutMillis = HttpConfig.connectTimeoutMs
            requestTimeoutMillis = HttpConfig.requestTimeoutMs
            socketTimeoutMillis = HttpConfig.socketTimeoutMs
        }

        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    this@PetstoreClient.log.debug(message)
                }
            }
            level = LogLevel.HEADERS
        }

        expectSuccess = false
    }

    private val baseUrl = HttpConfig.baseUrl

    // ---------- PET ----------
    suspend fun createPet(pet: PetDto): Pair<HttpStatusCode, PetDto?> {
        val resp = http.post("$baseUrl/pet") {
            contentType(ContentType.Application.Json)
            setBody(pet)
        }
        return resp.status to resp.bodyOrNull()
    }

    suspend fun updatePet(pet: PetDto): Pair<HttpStatusCode, PetDto?> {
        val resp = http.put("$baseUrl/pet") {
            contentType(ContentType.Application.Json)
            setBody(pet)
        }
        return resp.status to resp.bodyOrNull()
    }

    suspend fun getPet(petId: Long): Pair<HttpStatusCode, PetDto?> {
        val resp = http.get("$baseUrl/pet/$petId")
        return resp.status to resp.bodyOrNull()
    }

    suspend fun deletePet(petId: Long, apiKey: String? = null): HttpStatusCode =
        http.delete("$baseUrl/pet/$petId") { apiKey?.let { header("api_key", it) } }.status


    private val lenientJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        explicitNulls = false
    }

    suspend fun findByStatus(statuses: List<String>): Pair<HttpStatusCode, List<PetDto>?> {
        val resp = http.get("$baseUrl/pet/findByStatus") {
            statuses.forEach { parameter("status", it) }
        }
        if (!resp.status.isSuccess()) return resp.status to null

        return resp.status to resp.decodeJsonArrayLenientOrNull<PetDto>(lenientJson)
    }


    suspend fun updatePetWithForm(petId: Long, name: String? = null, status: String? = null): HttpStatusCode =
        http.post("$baseUrl/pet/$petId") {
            contentType(ContentType.Application.FormUrlEncoded)
            setBody(
                listOfNotNull(
                    name?.let { "name" to it },
                    status?.let { "status" to it }
                ).formUrlEncode()
            )
        }.status

    // ---------- STORE ----------
    suspend fun storeInventory(): Pair<HttpStatusCode, Map<String, Int>?> {
        val resp = http.get("$baseUrl/store/inventory")
        return resp.status to resp.bodyOrNull()
    }

    suspend fun placeOrder(order: OrderDto): Pair<HttpStatusCode, OrderDto?> {
        val resp = http.post("$baseUrl/store/order") {
            contentType(ContentType.Application.Json)
            setBody(order)
        }
        return resp.status to resp.bodyOrNull()
    }

    suspend fun getOrder(orderId: Long): Pair<HttpStatusCode, OrderDto?> {
        val resp = http.get("$baseUrl/store/order/$orderId")
        return resp.status to resp.bodyOrNull()
    }

    suspend fun deleteOrder(orderId: Long): HttpStatusCode =
        http.delete("$baseUrl/store/order/$orderId").status

    // ---------- USER ----------
    suspend fun createUser(user: UserDto): HttpStatusCode =
        http.post("$baseUrl/user") {
            contentType(ContentType.Application.Json)
            setBody(user)
        }.status

    suspend fun createUsersWithArray(users: Array<UserDto>): HttpStatusCode =
        http.post("$baseUrl/user/createWithArray") {
            contentType(ContentType.Application.Json)
            setBody(users)
        }.status

    suspend fun createUsersWithList(users: List<UserDto>): HttpStatusCode =
        http.post("$baseUrl/user/createWithList") {
            contentType(ContentType.Application.Json)
            setBody(users)
        }.status

    suspend fun getUser(username: String): Pair<HttpStatusCode, UserDto?> {
        val resp = http.get("$baseUrl/user/$username")
        return resp.status to resp.bodyOrNull()
    }

    suspend fun updateUser(username: String, user: UserDto): HttpStatusCode =
        http.put("$baseUrl/user/$username") {
            contentType(ContentType.Application.Json)
            setBody(user)
        }.status

    suspend fun deleteUser(username: String): HttpStatusCode =
        http.delete("$baseUrl/user/$username").status

    suspend fun login(username: String, password: String): Pair<HttpStatusCode, String> {
        val resp = http.get("$baseUrl/user/login") {
            parameter("username", username)
            parameter("password", password)
        }
        return resp.status to resp.bodyAsText()
    }

    suspend fun logout(): HttpStatusCode =
        http.get("$baseUrl/user/logout").status

    override fun close() = http.close()

    /**
     * Безопасно десериализует тело HTTP-ответа в указанный тип.
     *
     *
     * <p>
     * В случае любой ошибки при чтении или преобразовании тела ответа
     * (например, некорректный JSON или несовпадение схемы),
     * метод возвращает {@code null} вместо выброса исключения.
     * </p>
     *
     * @param T ожидаемый тип тела ответа
     * @return десериализованное тело ответа или {@code null} при ошибке
     */
    private suspend inline fun <reified T> HttpResponse.bodyOrNull(): T? =
        runCatching { this.body<T>() }.getOrNull()

    /**
     * Выполняет "мягкую" (lenient) десериализацию JSON-массива из тела HTTP-ответа.
     *
     * <p>
     * Метод предназначен для работы с публичными или нестабильными API,
     * которые могут возвращать неконсистентные данные, некорректные элементы
     * или частично повреждённые объекты внутри JSON-массива.
     * </p>
     *
     * <p>
     * Алгоритм работы:
     * <ul>
     *   <li>читает тело ответа как строку;</li>
     *   <li>пытается распарсить его как JSON-массив;</li>
     *   <li>десериализует каждый элемент массива отдельно;</li>
     *   <li>пропускает элементы, которые не удалось корректно преобразовать.</li>
     * </ul>
     * </p>
     *
     * <p>
     * Если тело ответа не является валидным JSON-массивом,
     * метод возвращает {@code null}.
     * </p>
     *
     * @param T тип элементов JSON-массива
     * @param json экземпляр {@link Json} с настроенным lenient-режимом
     * @return список успешно десериализованных элементов или {@code null},
     *         если тело ответа не удалось распарсить как JSON-массив
     */
    private suspend inline fun <reified T> HttpResponse.decodeJsonArrayLenientOrNull(
        json: Json
    ): List<T>? {
        val text = bodyAsText()
        val arr = runCatching { json.parseToJsonElement(text).jsonArray }.getOrNull() ?: return null
        return arr.mapNotNull { runCatching { json.decodeFromJsonElement<T>(it) }.getOrNull() }
    }

}
