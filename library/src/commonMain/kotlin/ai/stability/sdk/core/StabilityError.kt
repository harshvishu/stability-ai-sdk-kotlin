package ai.stability.sdk.core

sealed class StabilityError(message: String) : Exception(message) {
    data class Unauthorized(val msg: String = "Invalid API key") : StabilityError(msg)
    data class BadRequest(val msg: String, val details: String? = null) : StabilityError(msg)
    data class NotFound(val msg: String = "Resource not found") : StabilityError(msg)
    data class RateLimitExceeded(val retryAfter: Int? = null) : StabilityError("Rate limit exceeded")
    data class ServerError(val msg: String, val statusCode: Int) : StabilityError(msg)
    data class NetworkError(val msg: String) : StabilityError(msg)
    data class InvalidResponse(val msg: String = "Invalid response from server") : StabilityError(msg)
    data class Timeout(val msg: String = "Operation timed out") : StabilityError(msg)
    data class InvalidImageData(val msg: String = "Invalid image data") : StabilityError(msg)

    companion object {
        fun fromHttpStatus(statusCode: Int, body: String): StabilityError {
            return when (statusCode) {
                401 -> Unauthorized(body.ifEmpty { "Invalid API key" })
                400 -> BadRequest(body.ifEmpty { "Bad request" })
                404 -> NotFound(body.ifEmpty { "Resource not found" })
                429 -> RateLimitExceeded()
                in 500..599 -> ServerError(body.ifEmpty { "Server error" }, statusCode)
                else -> InvalidResponse("HTTP $statusCode: $body")
            }
        }
    }
}
