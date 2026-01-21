package util

import kotlinx.coroutines.delay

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
