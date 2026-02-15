package ai.stability.sdk.v2beta

import ai.stability.sdk.core.NetworkManager
import ai.stability.sdk.core.models.ImageData
import io.ktor.client.request.forms.*
import io.ktor.http.*

class ThreeDAPI(private val networkManager: NetworkManager) {
    suspend fun stableFast3D(
        image: ImageData,
        textureResolution: Int? = null,
        foregroundRatio: Float? = null
    ): Model3D {
        val response = networkManager.postMultipart("/v2beta/3d/stable-fast-3d") {
            append("image", image.data, Headers.build {
                append(HttpHeaders.ContentType, image.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=image.png")
            })
            textureResolution?.let { append("texture_resolution", it.toString()) }
            foregroundRatio?.let { append("foreground_ratio", it.toString()) }
        }
        return Model3D(response)
    }
}

data class Model3D(val data: ByteArray) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false
        other as Model3D
        return data.contentEquals(other.data)
    }

    override fun hashCode(): Int {
        return data.contentHashCode()
    }
}
