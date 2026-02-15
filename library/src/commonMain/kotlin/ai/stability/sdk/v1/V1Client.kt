package ai.stability.sdk.v1

import ai.stability.sdk.core.NetworkManager

class V1Client(private val networkManager: NetworkManager) {
    val user = UserAPI(networkManager)
    val engines = EnginesAPI(networkManager)
    val generation = GenerationAPI(networkManager)
}
