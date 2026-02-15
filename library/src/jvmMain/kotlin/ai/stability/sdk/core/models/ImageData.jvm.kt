package ai.stability.sdk.core.models

import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

actual class ImageData(
    actual val data: ByteArray,
    actual val mimeType: String
) {
    fun toBufferedImage(): BufferedImage? {
        return try {
            ImageIO.read(ByteArrayInputStream(data))
        } catch (e: Exception) {
            null
        }
    }

    actual companion object {
        actual fun fromByteArray(data: ByteArray, mimeType: String): ImageData {
            return ImageData(data, mimeType)
        }

        fun fromBufferedImage(image: BufferedImage, format: String = "png"): ImageData {
            val stream = ByteArrayOutputStream()
            ImageIO.write(image, format, stream)
            val mimeType = "image/$format"
            return ImageData(stream.toByteArray(), mimeType)
        }
    }
}
