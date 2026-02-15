package examples

import ai.stability.sdk.core.StabilityClient
import ai.stability.sdk.core.StabilityError
import ai.stability.sdk.core.models.AspectRatio
import ai.stability.sdk.core.models.OutputFormat
import ai.stability.sdk.v2beta.*
import kotlinx.coroutines.runBlocking

/**
 * Basic usage examples for the Stability.ai SDK
 */
fun main() = runBlocking {
    // Initialize client with your API key
    val client = StabilityClient("your-api-key-here")

    try {
        // Example 1: Get account information
        println("=== Account Information ===")
        val account = client.v1.user.getAccount()
        println("Email: ${account.email}")
        
        val balance = client.v1.user.getBalance()
        println("Credits: ${balance.credits}")

        // Example 2: Generate image with Ultra
        println("\n=== Generate Image with Ultra ===")
        val ultraImage = client.v2Beta.generate.ultra(
            UltraParameters(
                prompt = "A serene mountain landscape at sunset",
                aspectRatio = AspectRatio.RATIO_16_9,
                seed = 42
            )
        )
        println("Generated image: ${ultraImage.data.size} bytes")

        // Example 3: Generate image with Core
        println("\n=== Generate Image with Core ===")
        val coreImage = client.v2Beta.generate.core(
            CoreParameters(
                prompt = "Abstract geometric patterns",
                aspectRatio = AspectRatio.RATIO_1_1
            )
        )
        println("Generated image: ${coreImage.data.size} bytes")

        // Example 4: Remove background
        println("\n=== Remove Background ===")
        val noBgImage = client.v2Beta.edit.removeBackground(
            image = ultraImage,
            outputFormat = OutputFormat.PNG
        )
        println("Background removed: ${noBgImage.data.size} bytes")

        // Example 5: Conservative upscale (fast)
        println("\n=== Conservative Upscale ===")
        val upscaled = client.v2Beta.upscale.conservative(ultraImage)
        println("Upscaled image: ${upscaled.data.size} bytes")

        // Example 6: Creative upscale with automatic polling
        println("\n=== Creative Upscale (with polling) ===")
        val creativeUpscaled = client.v2Beta.upscale.creative(
            image = ultraImage,
            prompt = "Enhance details and sharpness"
        )
        println("Creative upscaled image: ${creativeUpscaled.data.size} bytes")

        // Example 7: List available engines
        println("\n=== Available Engines ===")
        val engines = client.v1.engines.listEngines()
        engines.take(3).forEach { engine ->
            println("${engine.name}: ${engine.description}")
        }

    } catch (e: StabilityError) {
        when (e) {
            is StabilityError.Unauthorized -> 
                println("Error: Invalid API key")
            is StabilityError.RateLimitExceeded -> 
                println("Error: Rate limit exceeded. Retry after ${e.retryAfter} seconds")
            is StabilityError.BadRequest -> 
                println("Error: Bad request - ${e.message}")
            is StabilityError.ServerError -> 
                println("Error: Server error (${e.statusCode}) - ${e.message}")
            else -> 
                println("Error: ${e.message}")
        }
    }
}
