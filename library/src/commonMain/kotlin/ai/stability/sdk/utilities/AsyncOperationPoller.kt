package ai.stability.sdk.utilities

import ai.stability.sdk.core.StabilityError
import kotlinx.coroutines.delay

class AsyncOperationPoller(private val config: Configuration = Configuration()) {
    data class Configuration(
        val pollInterval: Long = 10_000L,
        val timeout: Long = 600_000L
    )

    suspend fun <T> poll(
        fetch: suspend () -> AsyncResult<T>
    ): T {
        val startTime = System.currentTimeMillis()
        
        while (true) {
            val result = fetch()
            
            if (result.isComplete) {
                return result.getResult()
            }
            
            val elapsed = System.currentTimeMillis() - startTime
            if (elapsed >= config.timeout) {
                throw StabilityError.Timeout("Operation timed out after ${config.timeout}ms")
            }
            
            delay(config.pollInterval)
        }
    }
}

interface AsyncResult<T> {
    val isComplete: Boolean
    fun getResult(): T
}
