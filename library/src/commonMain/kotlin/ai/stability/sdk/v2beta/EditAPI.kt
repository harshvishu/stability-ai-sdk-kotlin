package ai.stability.sdk.v2beta

import ai.stability.sdk.core.NetworkManager
import ai.stability.sdk.core.models.*
import io.ktor.client.request.forms.*
import io.ktor.http.*

class EditAPI(private val networkManager: NetworkManager) {
    suspend fun erase(parameters: EraseParameters): ImageData {
        val response = networkManager.postMultipart("/v2beta/stable-image/edit/erase") {
            append("image", parameters.image.data, Headers.build {
                append(HttpHeaders.ContentType, parameters.image.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=image.png")
            })
            append("mask", parameters.mask.data, Headers.build {
                append(HttpHeaders.ContentType, parameters.mask.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=mask.png")
            })
            parameters.seed?.let { append("seed", it.toString()) }
            parameters.outputFormat?.let { append("output_format", it.name.lowercase()) }
        }
        return ImageData.fromByteArray(response, "image/png")
    }

    suspend fun inpaint(parameters: InpaintParameters): ImageData {
        val response = networkManager.postMultipart("/v2beta/stable-image/edit/inpaint") {
            append("image", parameters.image.data, Headers.build {
                append(HttpHeaders.ContentType, parameters.image.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=image.png")
            })
            append("prompt", parameters.prompt)
            parameters.mask?.let {
                append("mask", it.data, Headers.build {
                    append(HttpHeaders.ContentType, it.mimeType)
                    append(HttpHeaders.ContentDisposition, "filename=mask.png")
                })
            }
            parameters.negativePrompt?.let { append("negative_prompt", it) }
            parameters.seed?.let { append("seed", it.toString()) }
            parameters.outputFormat?.let { append("output_format", it.name.lowercase()) }
        }
        return ImageData.fromByteArray(response, "image/png")
    }

    suspend fun outpaint(parameters: OutpaintParameters): ImageData {
        val response = networkManager.postMultipart("/v2beta/stable-image/edit/outpaint") {
            append("image", parameters.image.data, Headers.build {
                append(HttpHeaders.ContentType, parameters.image.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=image.png")
            })
            parameters.left?.let { append("left", it.toString()) }
            parameters.right?.let { append("right", it.toString()) }
            parameters.up?.let { append("up", it.toString()) }
            parameters.down?.let { append("down", it.toString()) }
            parameters.prompt?.let { append("prompt", it) }
            parameters.seed?.let { append("seed", it.toString()) }
            parameters.outputFormat?.let { append("output_format", it.name.lowercase()) }
        }
        return ImageData.fromByteArray(response, "image/png")
    }

    suspend fun searchAndReplace(parameters: SearchAndReplaceParameters): ImageData {
        val response = networkManager.postMultipart("/v2beta/stable-image/edit/search-and-replace") {
            append("image", parameters.image.data, Headers.build {
                append(HttpHeaders.ContentType, parameters.image.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=image.png")
            })
            append("prompt", parameters.prompt)
            append("search_prompt", parameters.searchPrompt)
            parameters.negativePrompt?.let { append("negative_prompt", it) }
            parameters.seed?.let { append("seed", it.toString()) }
            parameters.outputFormat?.let { append("output_format", it.name.lowercase()) }
        }
        return ImageData.fromByteArray(response, "image/png")
    }

    suspend fun removeBackground(image: ImageData, outputFormat: OutputFormat? = null): ImageData {
        val response = networkManager.postMultipart("/v2beta/stable-image/edit/remove-background") {
            append("image", image.data, Headers.build {
                append(HttpHeaders.ContentType, image.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=image.png")
            })
            outputFormat?.let { append("output_format", it.name.lowercase()) }
        }
        return ImageData.fromByteArray(response, "image/png")
    }
}

data class EraseParameters(
    val image: ImageData,
    val mask: ImageData,
    val seed: Int? = null,
    val outputFormat: OutputFormat? = null
)

data class InpaintParameters(
    val image: ImageData,
    val prompt: String,
    val mask: ImageData? = null,
    val negativePrompt: String? = null,
    val seed: Int? = null,
    val outputFormat: OutputFormat? = null
)

data class OutpaintParameters(
    val image: ImageData,
    val left: Int? = null,
    val right: Int? = null,
    val up: Int? = null,
    val down: Int? = null,
    val prompt: String? = null,
    val seed: Int? = null,
    val outputFormat: OutputFormat? = null
)

data class SearchAndReplaceParameters(
    val image: ImageData,
    val prompt: String,
    val searchPrompt: String,
    val negativePrompt: String? = null,
    val seed: Int? = null,
    val outputFormat: OutputFormat? = null
)
