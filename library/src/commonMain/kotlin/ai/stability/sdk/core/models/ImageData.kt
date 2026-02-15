package ai.stability.sdk.core.models

expect class ImageData {
    val data: ByteArray
    val mimeType: String

    companion object {
        fun fromByteArray(data: ByteArray, mimeType: String = "image/png"): ImageData
    }
}
