package ai.stability.sdk.v2beta

import ai.stability.sdk.core.NetworkManager
import ai.stability.sdk.core.models.*
import io.ktor.client.request.forms.*
import io.ktor.http.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

class GenerateAPI(private val networkManager: NetworkManager) {
    suspend fun ultra(parameters: UltraParameters): ImageData {
        val response = networkManager.postMultipart("/v2beta/stable-image/generate/ultra") {
            append("prompt", parameters.prompt)
            parameters.negativePrompt?.let { append("negative_prompt", it) }
            parameters.aspectRatio?.let { append("aspect_ratio", it.value) }
            parameters.seed?.let { append("seed", it.toString()) }
            parameters.outputFormat?.let { append("output_format", it.name.lowercase()) }
        }
        return ImageData.fromByteArray(response, "image/png")
    }

    suspend fun core(parameters: CoreParameters): ImageData {
        val response = networkManager.postMultipart("/v2beta/stable-image/generate/core") {
            append("prompt", parameters.prompt)
            parameters.negativePrompt?.let { append("negative_prompt", it) }
            parameters.aspectRatio?.let { append("aspect_ratio", it.value) }
            parameters.seed?.let { append("seed", it.toString()) }
            parameters.stylePreset?.let { append("style_preset", it.name.lowercase().replace("_", "-")) }
            parameters.outputFormat?.let { append("output_format", it.name.lowercase()) }
        }
        return ImageData.fromByteArray(response, "image/png")
    }

    suspend fun sd3TextToImage(parameters: SD3TextToImageParameters): ImageData {
        val response = networkManager.postMultipart("/v2beta/stable-image/generate/sd3") {
            append("prompt", parameters.prompt)
            append("mode", "text-to-image")
            parameters.model?.let { append("model", it.value) }
            parameters.negativePrompt?.let { append("negative_prompt", it) }
            parameters.aspectRatio?.let { append("aspect_ratio", it.value) }
            parameters.seed?.let { append("seed", it.toString()) }
            parameters.outputFormat?.let { append("output_format", it.name.lowercase()) }
        }
        return ImageData.fromByteArray(response, "image/png")
    }

    suspend fun sd3ImageToImage(parameters: SD3ImageToImageParameters): ImageData {
        val response = networkManager.postMultipart("/v2beta/stable-image/generate/sd3") {
            append("prompt", parameters.prompt)
            append("mode", "image-to-image")
            append("image", parameters.image.data, Headers.build {
                append(HttpHeaders.ContentType, parameters.image.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=image.png")
            })
            parameters.strength?.let { append("strength", it.toString()) }
            parameters.model?.let { append("model", it.value) }
            parameters.negativePrompt?.let { append("negative_prompt", it) }
            parameters.seed?.let { append("seed", it.toString()) }
            parameters.outputFormat?.let { append("output_format", it.name.lowercase()) }
        }
        return ImageData.fromByteArray(response, "image/png")
    }
}

data class UltraParameters(
    val prompt: String,
    val negativePrompt: String? = null,
    val aspectRatio: AspectRatio? = null,
    val seed: Int? = null,
    val outputFormat: OutputFormat? = null
)

data class CoreParameters(
    val prompt: String,
    val negativePrompt: String? = null,
    val aspectRatio: AspectRatio? = null,
    val seed: Int? = null,
    val stylePreset: StylePreset? = null,
    val outputFormat: OutputFormat? = null
)

data class SD3TextToImageParameters(
    val prompt: String,
    val model: SD3Model? = null,
    val negativePrompt: String? = null,
    val aspectRatio: AspectRatio? = null,
    val seed: Int? = null,
    val outputFormat: OutputFormat? = null
)

data class SD3ImageToImageParameters(
    val image: ImageData,
    val prompt: String,
    val strength: Float? = null,
    val model: SD3Model? = null,
    val negativePrompt: String? = null,
    val seed: Int? = null,
    val outputFormat: OutputFormat? = null
)

enum class SD3Model(val value: String) {
    SD3_LARGE("sd3-large"),
    SD3_LARGE_TURBO("sd3-large-turbo"),
    SD3_MEDIUM("sd3-medium")
}
