package util

import kotlinx.coroutines.delay

/**
 * Утилита для повторного выполнения асинхронного блока кода
 * до успешного завершения или истечения таймаута.
 *
 * <p>
 * Используется в автотестах для стабилизации проверок
 * в условиях асинхронной обработки, eventual consistency
 * или нестабильного внешнего сервиса.
 * </p>
 *
 * <p>
 * Функция повторяет выполнение {@code block} с заданным интервалом,
 * пока блок не выполнится без исключений либо не будет превышен таймаут.
 * Если все попытки завершились ошибкой, выбрасывается {@link AssertionError}
 * с последним пойманным исключением.
 * </p>
 *
 * @param timeoutMs максимальное время ожидания успешного выполнения, в миллисекундах
 * @param intervalMs интервал между повторными попытками, в миллисекундах
 * @param block асинхронный блок кода, выполнение которого проверяется
 * @return результат выполнения {@code block}, если он завершился успешно
 * @throws AssertionError если таймаут истёк и {@code block} продолжает выбрасывать исключения
 */
suspend fun <T> eventually(
    timeoutMs: Long = 5000,
    intervalMs: Long = 250,
    block: suspend () -> T
): T {
    val deadline = System.currentTimeMillis() + timeoutMs
    var lastErr: Throwable? = null

    while (System.currentTimeMillis() < deadline) {
        try {
            return block()
        } catch (t: Throwable) {
            lastErr = t
            delay(intervalMs)
        }
    }
    throw AssertionError("eventually() timeout after ${timeoutMs}ms", lastErr)
}
