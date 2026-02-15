package ai.stability.sdk

import ai.stability.sdk.core.StabilityError
import ai.stability.sdk.utilities.AsyncOperationPoller
import ai.stability.sdk.utilities.AsyncResult
import kotlinx.coroutines.runBlocking
import kotlin.test.*

class AsyncOperationPollerTest {
    
    private class TestAsyncResult(
        override val isComplete: Boolean,
        private val result: String = "success"
    ) : AsyncResult<String> {
        override fun getResult(): String = result
    }

    @Test
    fun testPollerCompletesImmediately() = runBlocking {
        val poller = AsyncOperationPoller(
            AsyncOperationPoller.Configuration(
                pollInterval = 100L,
                timeout = 1000L
            )
        )
        
        var callCount = 0
        val result = poller.poll {
            callCount++
            TestAsyncResult(isComplete = true, result = "done")
        }
        
        assertEquals("done", result)
        assertEquals(1, callCount)
    }

    @Test
    fun testPollerPollsMultipleTimes() = runBlocking {
        val poller = AsyncOperationPoller(
            AsyncOperationPoller.Configuration(
                pollInterval = 50L,
                timeout = 1000L
            )
        )
        
        var callCount = 0
        val result = poller.poll {
            callCount++
            TestAsyncResult(isComplete = callCount >= 3, result = "done")
        }
        
        assertEquals("done", result)
        assertEquals(3, callCount)
    }

    @Test
    fun testPollerTimeout() = runBlocking {
        val poller = AsyncOperationPoller(
            AsyncOperationPoller.Configuration(
                pollInterval = 50L,
                timeout = 200L
            )
        )
        
        assertFailsWith<StabilityError.Timeout> {
            poller.poll {
                TestAsyncResult(isComplete = false)
            }
        }
    }

    @Test
    fun testPollerCustomConfiguration() {
        val config = AsyncOperationPoller.Configuration(
            pollInterval = 5000L,
            timeout = 300000L
        )
        
        val poller = AsyncOperationPoller(config)
        assertNotNull(poller)
    }
}
