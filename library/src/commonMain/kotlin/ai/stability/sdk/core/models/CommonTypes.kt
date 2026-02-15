package ai.stability.sdk.core.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class AspectRatio(val value: String) {
    @SerialName("16:9") RATIO_16_9("16:9"),
    @SerialName("1:1") RATIO_1_1("1:1"),
    @SerialName("21:9") RATIO_21_9("21:9"),
    @SerialName("2:3") RATIO_2_3("2:3"),
    @SerialName("3:2") RATIO_3_2("3:2"),
    @SerialName("4:5") RATIO_4_5("4:5"),
    @SerialName("5:4") RATIO_5_4("5:4"),
    @SerialName("9:16") RATIO_9_16("9:16"),
    @SerialName("9:21") RATIO_9_21("9:21")
}

@Serializable
enum class OutputFormat {
    @SerialName("png") PNG,
    @SerialName("jpeg") JPEG,
    @SerialName("webp") WEBP
}

@Serializable
enum class StylePreset {
    @SerialName("3d-model") THREE_D_MODEL,
    @SerialName("analog-film") ANALOG_FILM,
    @SerialName("anime") ANIME,
    @SerialName("cinematic") CINEMATIC,
    @SerialName("comic-book") COMIC_BOOK,
    @SerialName("digital-art") DIGITAL_ART,
    @SerialName("enhance") ENHANCE,
    @SerialName("fantasy-art") FANTASY_ART,
    @SerialName("isometric") ISOMETRIC,
    @SerialName("line-art") LINE_ART,
    @SerialName("low-poly") LOW_POLY,
    @SerialName("modeling-compound") MODELING_COMPOUND,
    @SerialName("neon-punk") NEON_PUNK,
    @SerialName("origami") ORIGAMI,
    @SerialName("photographic") PHOTOGRAPHIC,
    @SerialName("pixel-art") PIXEL_ART
}

@Serializable
enum class Sampler {
    @SerialName("DDIM") DDIM,
    @SerialName("DDPM") DDPM,
    @SerialName("K_DPMPP_2M") K_DPMPP_2M,
    @SerialName("K_DPMPP_2S_ANCESTRAL") K_DPMPP_2S_ANCESTRAL,
    @SerialName("K_DPM_2") K_DPM_2,
    @SerialName("K_DPM_2_ANCESTRAL") K_DPM_2_ANCESTRAL,
    @SerialName("K_EULER") K_EULER,
    @SerialName("K_EULER_ANCESTRAL") K_EULER_ANCESTRAL,
    @SerialName("K_HEUN") K_HEUN,
    @SerialName("K_LMS") K_LMS
}

@Serializable
enum class FinishReason {
    @SerialName("SUCCESS") SUCCESS,
    @SerialName("ERROR") ERROR,
    @SerialName("CONTENT_FILTERED") CONTENT_FILTERED
}

@Serializable
enum class MaskSource {
    @SerialName("MASK_IMAGE_WHITE") MASK_IMAGE_WHITE,
    @SerialName("MASK_IMAGE_BLACK") MASK_IMAGE_BLACK,
    @SerialName("INIT_IMAGE_ALPHA") INIT_IMAGE_ALPHA
}

@Serializable
data class TextPrompt(
    val text: String,
    val weight: Float = 1.0f
)
