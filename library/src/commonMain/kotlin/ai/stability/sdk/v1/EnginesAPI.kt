package ai.stability.sdk.v1

import ai.stability.sdk.core.NetworkManager
import kotlinx.serialization.Serializable

class EnginesAPI(private val networkManager: NetworkManager) {
    suspend fun listEngines(): List<Engine> {
        return networkManager.get("/v1/engines/list")
    }
}

@Serializable
data class Engine(
    val id: String,
    val name: String,
    val description: String,
    val type: String
)
