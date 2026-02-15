package ai.stability.sdk.core.models

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePNGRepresentation

@OptIn(ExperimentalForeignApi::class)
actual class ImageData(
    actual val data: ByteArray,
    actual val mimeType: String
) {
    fun toUIImage(): UIImage? {
        val nsData = data.usePinned {
            NSData.create(bytes = it.addressOf(0), length = data.size.toULong())
        }
        return UIImage.imageWithData(nsData)
    }

    actual companion object {
        actual fun fromByteArray(data: ByteArray, mimeType: String): ImageData {
            return ImageData(data, mimeType)
        }

        fun fromUIImage(image: UIImage, format: ImageFormat = ImageFormat.PNG): ImageData {
            val nsData = when (format) {
                ImageFormat.PNG -> UIImagePNGRepresentation(image)
                ImageFormat.JPEG -> UIImageJPEGRepresentation(image, 1.0)
            } ?: throw IllegalArgumentException("Failed to convert UIImage to data")

            val bytes = ByteArray(nsData.length.toInt())
            bytes.usePinned {
                nsData.getBytes(it.addressOf(0), nsData.length)
            }

            val mimeType = when (format) {
                ImageFormat.PNG -> "image/png"
                ImageFormat.JPEG -> "image/jpeg"
            }
            return ImageData(bytes, mimeType)
        }
    }

    enum class ImageFormat {
        PNG, JPEG
    }
}
