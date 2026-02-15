package ai.stability.sdk.core.models

actual class ImageData(
    actual val data: ByteArray,
    actual val mimeType: String
) {
    actual companion object {
        actual fun fromByteArray(data: ByteArray, mimeType: String): ImageData {
            return ImageData(data, mimeType)
        }
    }
}
