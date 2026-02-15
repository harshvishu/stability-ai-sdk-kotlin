package ai.stability.sdk.v1

import ai.stability.sdk.core.NetworkManager
import kotlinx.serialization.Serializable

class UserAPI(private val networkManager: NetworkManager) {
    suspend fun getAccount(): Account {
        return networkManager.get("/v1/user/account")
    }

    suspend fun getBalance(): Balance {
        return networkManager.get("/v1/user/balance")
    }
}

@Serializable
data class Account(
    val email: String,
    val id: String,
    val organizations: List<Organization>? = null,
    val profilePicture: String? = null
)

@Serializable
data class Organization(
    val id: String,
    val name: String,
    val role: String,
    val isDefault: Boolean
)

@Serializable
data class Balance(
    val credits: Double
)
