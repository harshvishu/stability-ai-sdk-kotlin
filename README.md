# Stability.ai Kotlin Multiplatform SDK

A comprehensive Kotlin Multiplatform SDK for [Stability.ai](https://stability.ai) REST APIs (v1 and v2beta) with support for Android, iOS, JVM, and Linux.

## Features

- ✅ **Complete API Coverage**: Both v1 (legacy) and v2beta (current) endpoints
- ✅ **Multiplatform**: Android (API 21+), iOS, JVM, and Linux support
- ✅ **Kotlin Coroutines**: Async/await throughout
- ✅ **Type-Safe**: Strongly-typed enums and comprehensive error handling
- ✅ **Async Operations**: Built-in polling for long-running operations
- ✅ **Platform-Specific Image Handling**: Native image types on each platform

## Installation

### Gradle (Kotlin DSL)

Add the dependency to your `build.gradle.kts`:

```kotlin
dependencies {
    implementation("ai.stability.sdk:stability-ai-sdk:1.0.0")
}
```

### Maven

```xml
<dependency>
    <groupId>ai.stability.sdk</groupId>
    <artifactId>stability-ai-sdk</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Quick Start

```kotlin
import ai.stability.sdk.core.StabilityClient
import ai.stability.sdk.v2beta.UltraParameters
import ai.stability.sdk.core.models.AspectRatio

// Initialize the client with your API key
val client = StabilityClient("your-api-key")

// Generate an image using Stable Image Ultra
val image = client.v2Beta.generate.ultra(
    UltraParameters(
        prompt = "A serene mountain landscape at sunset",
        aspectRatio = AspectRatio.RATIO_16_9
    )
)

// Convert to platform-specific image type
// Android
val bitmap = image.toBitmap()

// iOS
val uiImage = image.toUIImage()

// JVM
val bufferedImage = image.toBufferedImage()
```

## API Reference

### V1 API (Legacy)

#### User Operations

```kotlin
// Get account information
val account = client.v1.user.getAccount()
println("Email: ${account.email}")

// Get credit balance
val balance = client.v1.user.getBalance()
println("Credits: ${balance.credits}")
```

#### Engine Operations

```kotlin
// List available engines
val engines = client.v1.engines.listEngines()
engines.forEach { engine ->
    println("${engine.name}: ${engine.description}")
}
```

#### Generation Operations

```kotlin
// Text-to-image
val response = client.v1.generation.textToImage(
    engineId = "stable-diffusion-xl-1024-v1-0",
    prompts = listOf(TextPrompt("A futuristic city", 1.0f)),
    parameters = TextToImageParameters(
        width = 1024,
        height = 1024,
        steps = 30,
        seed = 42
    )
)

// Convert artifacts to images
response.artifacts.forEach { artifact ->
    val imageData = artifact.toImageData()
    // Use imageData
}

// Image-to-image
val result = client.v1.generation.imageToImage(
    engineId = "stable-diffusion-xl-1024-v1-0",
    initImage = inputImage,
    prompts = listOf(TextPrompt("Make it more vibrant")),
    parameters = ImageToImageParameters(imageStrength = 0.5f)
)

// Upscale
val upscaled = client.v1.generation.upscale(
    engineId = "esrgan-v1-x2plus",
    image = inputImage
)

// Masking/Inpainting
val masked = client.v1.generation.masking(
    engineId = "stable-diffusion-xl-1024-v1-0",
    initImage = inputImage,
    maskImage = maskImage,
    prompts = listOf(TextPrompt("A red car")),
    maskSource = MaskSource.MASK_IMAGE_WHITE
)
```

### V2Beta API (Current)

#### Generate Operations

```kotlin
// Stable Image Ultra (highest quality)
val ultraImage = client.v2Beta.generate.ultra(
    UltraParameters(
        prompt = "A majestic lion in the savanna",
        aspectRatio = AspectRatio.RATIO_16_9,
        seed = 12345
    )
)

// Stable Image Core (optimized for speed)
val coreImage = client.v2Beta.generate.core(
    CoreParameters(
        prompt = "Abstract geometric patterns",
        stylePreset = StylePreset.DIGITAL_ART,
        aspectRatio = AspectRatio.RATIO_1_1
    )
)

// Stable Diffusion 3 - Text-to-Image
val sd3Image = client.v2Beta.generate.sd3TextToImage(
    SD3TextToImageParameters(
        prompt = "A cyberpunk street scene",
        model = SD3Model.SD3_LARGE,
        aspectRatio = AspectRatio.RATIO_16_9
    )
)

// Stable Diffusion 3 - Image-to-Image
val sd3Modified = client.v2Beta.generate.sd3ImageToImage(
    SD3ImageToImageParameters(
        image = inputImage,
        prompt = "Transform into watercolor painting",
        strength = 0.7f
    )
)
```

#### Edit Operations

```kotlin
// Remove background
val noBg = client.v2Beta.edit.removeBackground(
    image = inputImage,
    outputFormat = OutputFormat.PNG
)

// Erase objects
val erased = client.v2Beta.edit.erase(
    EraseParameters(
        image = inputImage,
        mask = maskImage
    )
)

// Inpaint
val inpainted = client.v2Beta.edit.inpaint(
    InpaintParameters(
        image = inputImage,
        prompt = "A beautiful garden",
        mask = maskImage
    )
)

// Outpaint (extend image)
val extended = client.v2Beta.edit.outpaint(
    OutpaintParameters(
        image = inputImage,
        left = 100,
        right = 100,
        prompt = "Continue the landscape"
    )
)

// Search and replace
val replaced = client.v2Beta.edit.searchAndReplace(
    SearchAndReplaceParameters(
        image = inputImage,
        prompt = "A red sports car",
        searchPrompt = "blue sedan"
    )
)
```

#### Upscale Operations

```kotlin
// Conservative upscale (fast, synchronous)
val upscaled = client.v2Beta.upscale.conservative(inputImage)

// Creative upscale (high quality, asynchronous with automatic polling)
val creativeUpscaled = client.v2Beta.upscale.creative(
    image = inputImage,
    prompt = "Enhance details and sharpness"
)

// Manual control over async upscale
val generationID = client.v2Beta.upscale.creativeStart(
    image = inputImage,
    prompt = "Enhance details"
)

// Poll manually
var result = client.v2Beta.upscale.creativeFetch(generationID.id)
while (!result.isComplete) {
    delay(10_000) // 10 seconds
    result = client.v2Beta.upscale.creativeFetch(generationID.id)
}

val upscaledImage = result.getResult()
```

#### Control Operations

```kotlin
// Sketch to image
val sketchResult = client.v2Beta.control.sketch(
    SketchParameters(
        image = sketchImage,
        prompt = "A detailed architectural drawing",
        controlStrength = 0.7f
    )
)

// Structure-based generation
val structureResult = client.v2Beta.control.structure(
    StructureParameters(
        image = structureImage,
        prompt = "A modern building",
        controlStrength = 0.8f
    )
)

// Style transfer
val styledImage = client.v2Beta.control.style(
    StyleParameters(
        image = styleReference,
        prompt = "Apply this artistic style",
        fidelity = 0.5f
    )
)
```

#### 3D Operations

```kotlin
// Generate 3D model from image
val model3D = client.v2Beta.threeD.stableFast3D(
    image = inputImage,
    textureResolution = 1024,
    foregroundRatio = 0.85f
)

// Save GLB file
File("output.glb").writeBytes(model3D.data)
```

#### Video Operations

```kotlin
// Image-to-video with automatic polling
val video = client.v2Beta.video.imageToVideo(
    image = inputImage,
    cfgScale = 1.8f,
    motionBucketId = 127
)

// Save video
File("output.mp4").writeBytes(video.data)

// Manual control over async video generation
val videoGenID = client.v2Beta.video.imageToVideoStart(inputImage)

// Poll manually
var videoResult = client.v2Beta.video.imageToVideoFetch(videoGenID.id)
while (!videoResult.isComplete) {
    delay(10_000)
    videoResult = client.v2Beta.video.imageToVideoFetch(videoGenID.id)
}
```

## Error Handling

The SDK provides comprehensive error handling:

```kotlin
try {
    val image = client.v2Beta.generate.ultra(
        UltraParameters(prompt = "A sunset")
    )
} catch (e: StabilityError) {
    when (e) {
        is StabilityError.Unauthorized -> 
            println("Auth error: ${e.message}")
        is StabilityError.RateLimitExceeded -> 
            println("Rate limited. Retry after: ${e.retryAfter} seconds")
        is StabilityError.BadRequest -> 
            println("Bad request: ${e.message}")
        is StabilityError.ServerError -> 
            println("Server error (${e.statusCode}): ${e.message}")
        else -> 
            println("Error: ${e.message}")
    }
}
```

## Platform-Specific Image Handling

### Android

```kotlin
import ai.stability.sdk.core.models.ImageData
import android.graphics.Bitmap

// From Bitmap
val imageData = ImageData.fromBitmap(bitmap)

// To Bitmap
val bitmap = imageData.toBitmap()
```

### iOS

```kotlin
import ai.stability.sdk.core.models.ImageData
import platform.UIKit.UIImage

// From UIImage
val imageData = ImageData.fromUIImage(uiImage)

// To UIImage
val uiImage = imageData.toUIImage()
```

### JVM

```kotlin
import ai.stability.sdk.core.models.ImageData
import java.awt.image.BufferedImage

// From BufferedImage
val imageData = ImageData.fromBufferedImage(bufferedImage)

// To BufferedImage
val bufferedImage = imageData.toBufferedImage()
```

## Async Operation Polling

Customize polling behavior for long-running operations:

```kotlin
import ai.stability.sdk.utilities.AsyncOperationPoller

val config = AsyncOperationPoller.Configuration(
    pollInterval = 5_000L,  // Poll every 5 seconds
    timeout = 600_000L      // Timeout after 10 minutes
)

val video = client.v2Beta.video.imageToVideo(
    image = inputImage,
    pollingConfig = config
)
```

## Requirements

- **Android**: API 21+ (Android 5.0+)
- **iOS**: iOS 13+
- **JVM**: Java 11+
- **Kotlin**: 2.2.20+

## Getting an API Key

1. Create an account at [platform.stability.ai](https://platform.stability.ai)
2. Navigate to [API Keys](https://platform.stability.ai/account/keys)
3. Generate a new API key

⚠️ **Keep your API key secure!** Never commit it to version control or share it publicly.

## Documentation

Full API documentation is available at [platform.stability.ai/docs](https://platform.stability.ai/docs)

## License

This SDK is provided under the MIT License. See LICENSE file for details.

## Support

- [Platform Documentation](https://platform.stability.ai/docs)
- [Support Form](https://platform.stability.ai/support)
- [Discord Community](https://discord.com/channels/1002292111942635562/1042896447311454361)
- [Status Page](https://stabilityai.instatus.com/)

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

