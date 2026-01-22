package util

import client.PetstoreClient
import kotlinx.coroutines.coroutineScope

/**
 * Вспомогательный класс для отслеживания ресурсов,
 * созданных в процессе выполнения автотестов,
 * и их гарантированной очистки после завершения теста.
 *
 * <p>
 * Используется для предотвращения загрязнения тестового стенда
 * (накопления пользователей, питомцев, заказов и т.д.)
 * </p>
 *
 * <p>
 * Класс хранит идентификаторы созданных ресурсов во время теста
 * и удаляет их в методе {@link #cleanup()} в обратном порядке создания.
 * Удаление выполняется через API сервиса.
 * </p>
 *
 * <p>
 * Метод {@code cleanup()} должен вызываться из {@code @AfterEach},
 * чтобы гарантировать выполнение очистки независимо от результата теста.
 * Все ошибки при удалении ресурсов подавляются, чтобы не маскировать
 * результат самого теста.
 * </p>
 *
 * @param client HTTP-клиент для взаимодействия с API Petstore
 */
class ResourceTracker(
    private val client: PetstoreClient
) {

    /** Идентификаторы созданных питомцев */
    private val pets = mutableListOf<Long>()

    /** Идентификаторы созданных заказов */
    private val orders = mutableListOf<Long>()

    /** Имена созданных пользователей */
    private val users = mutableListOf<String>()

    /**
     * Регистрирует созданного питомца для последующей очистки.
     *
     * @param id идентификатор питомца
     * @return текущий экземпляр {@code ResourceTracker} для удобства чейнинга
     */
    fun trackPet(id: Long) = apply { pets += id }

    /**
     * Регистрирует созданный заказ для последующей очистки.
     *
     * @param id идентификатор заказа
     * @return текущий экземпляр {@code ResourceTracker} для удобства чейнинга
     */
    fun trackOrder(id: Long) = apply { orders += id }

    /**
     * Регистрирует созданного пользователя для последующей очистки.
     *
     * @param username имя пользователя
     * @return текущий экземпляр {@code ResourceTracker} для удобства чейнинга
     */
    fun trackUser(username: String) = apply { users += username }

    /**
     * Выполняет очистку всех ресурсов, зарегистрированных во время теста.
     *
     * <p>
     * Удаление ресурсов выполняется в обратном порядке их создания,
     * чтобы избежать проблем с зависимостями между сущностями.
     * </p>
     *
     * <p>
     * Все исключения при удалении ресурсов подавляются, так как цель метода —
     * попытаться очистить стенд, а не повлиять на результат теста.
     * </p>
     */
    suspend fun cleanup() = coroutineScope {
        orders.asReversed().forEach { runCatching { client.deleteOrder(it) } }
        pets.asReversed().forEach { runCatching { client.deletePet(it) } }
        users.asReversed().forEach { runCatching { client.deleteUser(it) } }

        orders.clear()
        pets.clear()
        users.clear()
    }
}
