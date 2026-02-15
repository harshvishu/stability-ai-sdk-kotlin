package ai.stability.sdk.core.models

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream

actual class ImageData(
    actual val data: ByteArray,
    actual val mimeType: String
) {
    fun toBitmap(): Bitmap? {
        return try {
            BitmapFactory.decodeByteArray(data, 0, data.size)
        } catch (e: Exception) {
            null
        }
    }

    actual companion object {
        actual fun fromByteArray(data: ByteArray, mimeType: String): ImageData {
            return ImageData(data, mimeType)
        }

        fun fromBitmap(bitmap: Bitmap, format: Bitmap.CompressFormat = Bitmap.CompressFormat.PNG): ImageData {
            val stream = ByteArrayOutputStream()
            bitmap.compress(format, 100, stream)
            val mimeType = when (format) {
                Bitmap.CompressFormat.PNG -> "image/png"
                Bitmap.CompressFormat.JPEG -> "image/jpeg"
                Bitmap.CompressFormat.WEBP, Bitmap.CompressFormat.WEBP_LOSSLESS, Bitmap.CompressFormat.WEBP_LOSSY -> "image/webp"
            }
            return ImageData(stream.toByteArray(), mimeType)
        }
    }
}
