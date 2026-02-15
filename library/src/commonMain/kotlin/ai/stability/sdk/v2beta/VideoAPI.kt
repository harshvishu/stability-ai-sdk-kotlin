package ai.stability.sdk.v2beta

import ai.stability.sdk.core.NetworkManager
import ai.stability.sdk.core.models.ImageData
import ai.stability.sdk.utilities.AsyncOperationPoller
import ai.stability.sdk.utilities.AsyncResult
import io.ktor.client.request.forms.*
import io.ktor.http.*
import kotlinx.serialization.Serializable

class VideoAPI(private val networkManager: NetworkManager) {
    suspend fun imageToVideoStart(
        image: ImageData,
        cfgScale: Float? = null,
        motionBucketId: Int? = null,
        seed: Int? = null
    ): GenerationID {
        return networkManager.post("/v2beta/image-to-video") {
            append("image", image.data, Headers.build {
                append(HttpHeaders.ContentType, image.mimeType)
                append(HttpHeaders.ContentDisposition, "filename=image.png")
            })
            cfgScale?.let { append("cfg_scale", it.toString()) }
            motionBucketId?.let { append("motion_bucket_id", it.toString()) }
            seed?.let { append("seed", it.toString()) }
        }
    }

    suspend fun imageToVideoFetch(generationID: String): VideoResult {
        return networkManager.get("/v2beta/image-to-video/result/$generationID")
    }

    suspend fun imageToVideo(
        image: ImageData,
        cfgScale: Float? = null,
        motionBucketId: Int? = null,
        seed: Int? = null,
        pollingConfig: AsyncOperationPoller.Configuration = AsyncOperationPoller.Configuration()
    ): Video {
        val genId = imageToVideoStart(image, cfgScale, motionBucketId, seed)
        val poller = AsyncOperationPoller(pollingConfig)
        return poller.poll { imageToVideoFetch(genId.id) }
    }
}

@Serializable
data class VideoResult(
    val id: String,
    val status: String,
    val video: String? = null
) : AsyncResult<Video> {
    override val isComplete: Boolean
        get() = status == "complete"

    override fun getResult(): Video {
        val videoBase64 = video ?: throw IllegalStateException("Video not available")
        val bytes = kotlin.io.encoding.Base64.decode(videoBase64)
        return Video(bytes)
    }
}

data class Video(val data: ByteArray) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false
        other as Video
        return data.contentEquals(other.data)
    }

    override fun hashCode(): Int {
        return data.contentHashCode()
    }
}
