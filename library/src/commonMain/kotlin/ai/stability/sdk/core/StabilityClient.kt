package ai.stability.sdk.core

import ai.stability.sdk.v1.V1Client
import ai.stability.sdk.v2beta.V2BetaClient

/**
 * Main entry point for the Stability.ai SDK.
 *
 * @param apiKey Your Stability.ai API key
 */
class StabilityClient(apiKey: String) {
    private val networkManager = NetworkManager(apiKey)

    /** Access to v1 API endpoints */
    val v1 = V1Client(networkManager)

    /** Access to v2beta API endpoints */
    val v2Beta = V2BetaClient(networkManager)
}
