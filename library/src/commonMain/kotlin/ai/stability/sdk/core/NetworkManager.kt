package ai.stability.sdk.core

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

internal class NetworkManager(private val apiKey: String) {
    private val baseUrl = "https://api.stability.ai"

    val httpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
                encodeDefaults = true
            })
        }
    }

    suspend inline fun <reified T> get(path: String): T {
        val response = httpClient.get("$baseUrl$path") {
            header("Authorization", "Bearer $apiKey")
            header("Accept", "application/json")
        }
        handleErrorResponse(response)
        return response.body()
    }

    suspend inline fun <reified T> post(path: String, body: Any? = null): T {
        val response = httpClient.post("$baseUrl$path") {
            header("Authorization", "Bearer $apiKey")
            header("Accept", "application/json")
            contentType(ContentType.Application.Json)
            body?.let { setBody(it) }
        }
        handleErrorResponse(response)
        return response.body()
    }

    suspend fun postMultipart(path: String, block: FormBuilder.() -> Unit): ByteArray {
        val response = httpClient.post("$baseUrl$path") {
            header("Authorization", "Bearer $apiKey")
            setBody(MultiPartFormDataContent(formData(block)))
        }
        handleErrorResponse(response)
        return response.body()
    }

    suspend fun delete(path: String) {
        val response = httpClient.delete("$baseUrl$path") {
            header("Authorization", "Bearer $apiKey")
        }
        handleErrorResponse(response)
    }

    private suspend fun handleErrorResponse(response: HttpResponse) {
        if (!response.status.isSuccess()) {
            val errorBody = try {
                response.bodyAsText()
            } catch (e: Exception) {
                ""
            }
            throw StabilityError.fromHttpStatus(response.status.value, errorBody)
        }
    }
}
