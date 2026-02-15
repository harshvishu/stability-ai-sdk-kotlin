package ai.stability.sdk.v1

import ai.stability.sdk.core.NetworkManager
import ai.stability.sdk.core.StabilityError
import ai.stability.sdk.core.models.*
import io.ktor.client.request.forms.*
import io.ktor.http.*
import kotlinx.serialization.Serializable
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

class GenerationAPI(private val networkManager: NetworkManager) {
    suspend fun textToImage(
        engineId: String,
        prompts: List<TextPrompt>,
        parameters: TextToImageParameters = TextToImageParameters()
    ): GenerationResponse {
        return networkManager.post("/v1/generation/$engineId/text-to-image", 
            TextToImageRequest(prompts, parameters))
    }

    suspend fun imageToImage(
        engineId: String,
        initImage: ImageData,
        prompts: List<TextPrompt>,
        parameters: ImageToImageParameters = ImageToImageParameters()
    ): GenerationResponse {
        val response = networkManager.postMultipart("/v1/generation/$engineId/image-to-image") {
            append("init_image", initImage.data, Headers.build {
                append(HttpHeaders.ContentType, initImage.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=image.png")
            })
            prompts.forEachIndexed { index, prompt ->
                append("text_prompts[$index][text]", prompt.text)
                append("text_prompts[$index][weight]", prompt.weight.toString())
            }
            parameters.imageStrength?.let { append("image_strength", it.toString()) }
            parameters.steps?.let { append("steps", it.toString()) }
            parameters.seed?.let { append("seed", it.toString()) }
        }
        return parseGenerationResponse(response)
    }

    suspend fun upscale(engineId: String, image: ImageData): GenerationResponse {
        val response = networkManager.postMultipart("/v1/generation/$engineId/image-to-image/upscale") {
            append("image", image.data, Headers.build {
                append(HttpHeaders.ContentType, image.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=image.png")
            })
        }
        return parseGenerationResponse(response)
    }

    suspend fun masking(
        engineId: String,
        initImage: ImageData,
        maskImage: ImageData,
        prompts: List<TextPrompt>,
        maskSource: MaskSource = MaskSource.MASK_IMAGE_WHITE
    ): GenerationResponse {
        val response = networkManager.postMultipart("/v1/generation/$engineId/image-to-image/masking") {
            append("init_image", initImage.data, Headers.build {
                append(HttpHeaders.ContentType, initImage.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=init.png")
            })
            append("mask_image", maskImage.data, Headers.build {
                append(HttpHeaders.ContentType, maskImage.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=mask.png")
            })
            append("mask_source", maskSource.name)
            prompts.forEachIndexed { index, prompt ->
                append("text_prompts[$index][text]", prompt.text)
                append("text_prompts[$index][weight]", prompt.weight.toString())
            }
        }
        return parseGenerationResponse(response)
    }

    @OptIn(ExperimentalEncodingApi::class)
    private fun parseGenerationResponse(data: ByteArray): GenerationResponse {
        val json = data.decodeToString()
        return kotlinx.serialization.json.Json.decodeFromString(json)
    }
}

@Serializable
private data class TextToImageRequest(
    val textPrompts: List<TextPrompt>,
    val height: Int? = null,
    val width: Int? = null,
    val cfgScale: Double? = null,
    val clipGuidancePreset: String? = null,
    val sampler: Sampler? = null,
    val samples: Int? = null,
    val seed: Int? = null,
    val steps: Int? = null,
    val stylePreset: StylePreset? = null
) {
    constructor(prompts: List<TextPrompt>, params: TextToImageParameters) : this(
        textPrompts = prompts,
        height = params.height,
        width = params.width,
        cfgScale = params.cfgScale,
        sampler = params.sampler,
        samples = params.samples,
        seed = params.seed,
        steps = params.steps,
        stylePreset = params.stylePreset
    )
}

data class TextToImageParameters(
    val height: Int? = null,
    val width: Int? = null,
    val cfgScale: Double? = null,
    val sampler: Sampler? = null,
    val samples: Int? = null,
    val seed: Int? = null,
    val steps: Int? = null,
    val stylePreset: StylePreset? = null
)

data class ImageToImageParameters(
    val imageStrength: Float? = null,
    val steps: Int? = null,
    val seed: Int? = null
)

@Serializable
data class GenerationResponse(
    val artifacts: List<Artifact>
)

@Serializable
data class Artifact(
    val base64: String,
    val seed: Int,
    val finishReason: FinishReason
)

@OptIn(ExperimentalEncodingApi::class)
fun Artifact.toImageData(): ImageData {
    val bytes = Base64.decode(base64)
    return ImageData.fromByteArray(bytes, "image/png")
}
