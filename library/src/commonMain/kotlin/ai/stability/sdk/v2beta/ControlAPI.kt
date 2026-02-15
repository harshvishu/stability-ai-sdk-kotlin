package ai.stability.sdk.v2beta

import ai.stability.sdk.core.NetworkManager
import ai.stability.sdk.core.models.*
import io.ktor.client.request.forms.*
import io.ktor.http.*

class ControlAPI(private val networkManager: NetworkManager) {
    suspend fun sketch(parameters: SketchParameters): ImageData {
        val response = networkManager.postMultipart("/v2beta/stable-image/control/sketch") {
            append("image", parameters.image.data, Headers.build {
                append(HttpHeaders.ContentType, parameters.image.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=image.png")
            })
            append("prompt", parameters.prompt)
            parameters.controlStrength?.let { append("control_strength", it.toString()) }
            parameters.negativePrompt?.let { append("negative_prompt", it) }
            parameters.seed?.let { append("seed", it.toString()) }
            parameters.outputFormat?.let { append("output_format", it.name.lowercase()) }
        }
        return ImageData.fromByteArray(response, "image/png")
    }

    suspend fun structure(parameters: StructureParameters): ImageData {
        val response = networkManager.postMultipart("/v2beta/stable-image/control/structure") {
            append("image", parameters.image.data, Headers.build {
                append(HttpHeaders.ContentType, parameters.image.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=image.png")
            })
            append("prompt", parameters.prompt)
            parameters.controlStrength?.let { append("control_strength", it.toString()) }
            parameters.negativePrompt?.let { append("negative_prompt", it) }
            parameters.seed?.let { append("seed", it.toString()) }
            parameters.outputFormat?.let { append("output_format", it.name.lowercase()) }
        }
        return ImageData.fromByteArray(response, "image/png")
    }

    suspend fun style(parameters: StyleParameters): ImageData {
        val response = networkManager.postMultipart("/v2beta/stable-image/control/style") {
            append("image", parameters.image.data, Headers.build {
                append(HttpHeaders.ContentType, parameters.image.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=image.png")
            })
            append("prompt", parameters.prompt)
            parameters.fidelity?.let { append("fidelity", it.toString()) }
            parameters.negativePrompt?.let { append("negative_prompt", it) }
            parameters.seed?.let { append("seed", it.toString()) }
            parameters.outputFormat?.let { append("output_format", it.name.lowercase()) }
        }
        return ImageData.fromByteArray(response, "image/png")
    }
}

data class SketchParameters(
    val image: ImageData,
    val prompt: String,
    val controlStrength: Float? = null,
    val negativePrompt: String? = null,
    val seed: Int? = null,
    val outputFormat: OutputFormat? = null
)

data class StructureParameters(
    val image: ImageData,
    val prompt: String,
    val controlStrength: Float? = null,
    val negativePrompt: String? = null,
    val seed: Int? = null,
    val outputFormat: OutputFormat? = null
)

data class StyleParameters(
    val image: ImageData,
    val prompt: String,
    val fidelity: Float? = null,
    val negativePrompt: String? = null,
    val seed: Int? = null,
    val outputFormat: OutputFormat? = null
)
