package util

import client.HttpConfig
import dto.*
import java.time.Instant
import java.util.Random

/**
 * Генератор тестовых данных для автотестов API Petstore.
 *
 * <p>
 * Предназначен для централизованного создания валидных DTO-объектов
 * (питомцы, заказы, пользователи), используемых в автотестах.
 * </p>
 *
 * <p>
 * Все идентификаторы генерируются псевдослучайно с использованием
 * общего {@link Random}, инициализированного seed’ом из конфигурации.
 * </p>
 */
object TestData {

    /** Генератор псевдослучайных чисел с фиксированным seed для воспроизводимости тестов */
    private val rnd = Random(HttpConfig.seed)

    /**
     * Создаёт тестового питомца с валидным набором данных.
     *
     * @param status статус питомца (available, pending, sold);
     *               если не задан, выбирается случайное допустимое значение
     * @param withTags признак, определяющий, будут ли добавлены теги питомцу
     * @return экземпляр {@link PetDto} с заполненными полями
     */
    fun newPet(
        status: String? = listOf("available", "pending", "sold").random(rnd),
        withTags: Boolean = true
    ): PetDto {
        val id = nextId()
        return PetDto(
            id = id,
            category = CategoryDto(id = nextId(), name = "cat-${nextId()}"),
            name = "pet-$id",
            photoUrls = listOf("https://example.com/$id.png"),
            tags = if (!withTags) null else listOf(TagDto(id = nextId(), name = "tag-${nextId()}")),
            status = status
        )
    }

    /**
     * Создаёт тестовый заказ для указанного питомца.
     *
     * @param petId идентификатор питомца, к которому относится заказ
     * @return экземпляр {@link OrderDto} с валидными случайными значениями
     */
    fun newOrder(petId: Long): OrderDto {
        val id = nextId()
        return OrderDto(
            id = id,
            petId = petId,
            quantity = rnd.nextInt(1, 5),
            shipDate = Instant.now().toString(),
            status = listOf("placed", "approved", "delivered").random(rnd),
            complete = rnd.nextBoolean()
        )
    }

    /**
     * Создаёт тестового пользователя с уникальными значениями полей.
     *
     * @return экземпляр {@link UserDto}, готовый для использования в API-тестах
     */
    fun newUser(): UserDto {
        val id = nextId()
        val username = "user_$id"
        return UserDto(
            id = id,
            username = username,
            firstName = "FN$id",
            lastName = "LN$id",
            email = "u$id@example.com",
            password = "p$id",
            phone = "+100000$id",
            userStatus = rnd.nextInt(0, 2)
        )
    }

    /**
     * Генерирует псевдослучайный идентификатор.
     *
     * <p>
     * Используется для создания уникальных ID сущностей в рамках тестов.
     * </p>
     *
     * @return случайное положительное значение {@link Long}
     */
    private fun nextId(): Long =
        rnd.nextLong(0, Long.MAX_VALUE)
}

/**
 * Расширение для выбора случайного элемента из списка
 * с использованием переданного генератора случайных чисел.
 *
 * @param rnd генератор псевдослучайных чисел
 * @return случайный элемент списка
 */
private fun <T> List<T>.random(rnd: Random): T =
    this[rnd.nextInt(this.size)]
