package ai.stability.sdk.v2beta

import ai.stability.sdk.core.NetworkManager
import ai.stability.sdk.core.models.*
import ai.stability.sdk.utilities.AsyncOperationPoller
import ai.stability.sdk.utilities.AsyncResult
import io.ktor.client.request.forms.*
import io.ktor.http.*
import kotlinx.serialization.Serializable

class UpscaleAPI(private val networkManager: NetworkManager) {
    suspend fun conservative(image: ImageData, outputFormat: OutputFormat? = null): ImageData {
        val response = networkManager.postMultipart("/v2beta/stable-image/upscale/conservative") {
            append("image", image.data, Headers.build {
                append(HttpHeaders.ContentType, image.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=image.png")
            })
            outputFormat?.let { append("output_format", it.name.lowercase()) }
        }
        return ImageData.fromByteArray(response, "image/png")
    }

    suspend fun creativeStart(image: ImageData, prompt: String? = null, outputFormat: OutputFormat? = null): GenerationID {
        return networkManager.post("/v2beta/stable-image/upscale/creative") {
            append("image", image.data, Headers.build {
                append(HttpHeaders.ContentType, image.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=image.png")
            })
            prompt?.let { append("prompt", it) }
            outputFormat?.let { append("output_format", it.name.lowercase()) }
        }
    }

    suspend fun creativeFetch(generationID: String): UpscaleResult {
        return networkManager.get("/v2beta/stable-image/upscale/creative/result/$generationID")
    }

    suspend fun creative(
        image: ImageData,
        prompt: String? = null,
        outputFormat: OutputFormat? = null,
        pollingConfig: AsyncOperationPoller.Configuration = AsyncOperationPoller.Configuration()
    ): ImageData {
        val genId = creativeStart(image, prompt, outputFormat)
        val poller = AsyncOperationPoller(pollingConfig)
        return poller.poll { creativeFetch(genId.id) }
    }
}

@Serializable
data class GenerationID(val id: String)

@Serializable
data class UpscaleResult(
    val id: String,
    val status: String,
    val image: String? = null
) : AsyncResult<ImageData> {
    override val isComplete: Boolean
        get() = status == "complete"

    override fun getResult(): ImageData {
        val imageBase64 = image ?: throw IllegalStateException("Image not available")
        val bytes = kotlin.io.encoding.Base64.decode(imageBase64)
        return ImageData.fromByteArray(bytes, "image/png")
    }
}
