package ai.stability.sdk.v2beta

import ai.stability.sdk.core.NetworkManager

class V2BetaClient(private val networkManager: NetworkManager) {
    val generate = GenerateAPI(networkManager)
    val edit = EditAPI(networkManager)
    val upscale = UpscaleAPI(networkManager)
    val control = ControlAPI(networkManager)
    val threeD = ThreeDAPI(networkManager)
    val video = VideoAPI(networkManager)
}
