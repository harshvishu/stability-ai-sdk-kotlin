# Quick Start Guide - Stability.ai Kotlin Multiplatform SDK

## Installation

Add to your `build.gradle.kts`:

```kotlin
dependencies {
    implementation("ai.stability.sdk:stability-ai-sdk:1.0.0")
}
```

## Basic Usage

```kotlin
import ai.stability.sdk.core.StabilityClient
import ai.stability.sdk.v2beta.*
import ai.stability.sdk.core.models.*

// Initialize
val client = StabilityClient("your-api-key")

// Generate image
val image = client.v2Beta.generate.ultra(
    UltraParameters(
        prompt = "A mountain landscape",
        aspectRatio = AspectRatio.RATIO_16_9
    )
)

// Use platform-specific conversion
// Android: image.toBitmap()
// iOS: image.toUIImage()
// JVM: image.toBufferedImage()
```

## Common Operations

### Generate Image
```kotlin
// Ultra (highest quality)
val ultra = client.v2Beta.generate.ultra(
    UltraParameters(prompt = "...")
)

// Core (faster)
val core = client.v2Beta.generate.core(
    CoreParameters(prompt = "...")
)

// SD3
val sd3 = client.v2Beta.generate.sd3TextToImage(
    SD3TextToImageParameters(
        prompt = "...",
        model = SD3Model.SD3_LARGE
    )
)
```

### Edit Image
```kotlin
// Remove background
val noBg = client.v2Beta.edit.removeBackground(image)

// Inpaint
val inpainted = client.v2Beta.edit.inpaint(
    InpaintParameters(
        image = image,
        prompt = "...",
        mask = maskImage
    )
)

// Outpaint
val extended = client.v2Beta.edit.outpaint(
    OutpaintParameters(
        image = image,
        left = 100,
        right = 100
    )
)
```

### Upscale
```kotlin
// Fast (synchronous)
val upscaled = client.v2Beta.upscale.conservative(image)

// High quality (async with auto-polling)
val creative = client.v2Beta.upscale.creative(
    image = image,
    prompt = "Enhance details"
)
```

### Control
```kotlin
// Sketch to image
val sketch = client.v2Beta.control.sketch(
    SketchParameters(
        image = sketchImage,
        prompt = "..."
    )
)

// Style transfer
val styled = client.v2Beta.control.style(
    StyleParameters(
        image = styleImage,
        prompt = "..."
    )
)
```

### 3D & Video
```kotlin
// Generate 3D model
val model3D = client.v2Beta.threeD.stableFast3D(image)
File("model.glb").writeBytes(model3D.data)

// Generate video (async with auto-polling)
val video = client.v2Beta.video.imageToVideo(image)
File("video.mp4").writeBytes(video.data)
```

## Error Handling

```kotlin
try {
    val image = client.v2Beta.generate.ultra(...)
} catch (e: StabilityError) {
    when (e) {
        is StabilityError.Unauthorized -> 
            println("Invalid API key")
        is StabilityError.RateLimitExceeded -> 
            println("Rate limited")
        is StabilityError.BadRequest -> 
            println("Bad request: ${e.message}")
        else -> 
            println("Error: ${e.message}")
    }
}
```

## Platform-Specific Image Handling

### Android
```kotlin
import android.graphics.Bitmap

// From Bitmap
val imageData = ImageData.fromBitmap(bitmap)

// To Bitmap
val bitmap = imageData.toBitmap()
```

### iOS
```kotlin
import platform.UIKit.UIImage

// From UIImage
val imageData = ImageData.fromUIImage(uiImage)

// To UIImage
val uiImage = imageData.toUIImage()
```

### JVM
```kotlin
import java.awt.image.BufferedImage

// From BufferedImage
val imageData = ImageData.fromBufferedImage(image)

// To BufferedImage
val bufferedImage = imageData.toBufferedImage()
```

## Async Operations

Customize polling for long-running operations:

```kotlin
import ai.stability.sdk.utilities.AsyncOperationPoller

val config = AsyncOperationPoller.Configuration(
    pollInterval = 5_000L,  // 5 seconds
    timeout = 600_000L      // 10 minutes
)

val video = client.v2Beta.video.imageToVideo(
    image = image,
    pollingConfig = config
)
```

## V1 API (Legacy)

```kotlin
// Account info
val account = client.v1.user.getAccount()
val balance = client.v1.user.getBalance()

// List engines
val engines = client.v1.engines.listEngines()

// Text to image
val response = client.v1.generation.textToImage(
    engineId = "stable-diffusion-xl-1024-v1-0",
    prompts = listOf(TextPrompt("A sunset", 1.0f)),
    parameters = TextToImageParameters(
        width = 1024,
        height = 1024
    )
)

// Convert artifacts
response.artifacts.forEach { artifact ->
    val image = artifact.toImageData()
}
```

## Common Enums

```kotlin
// Aspect ratios
AspectRatio.RATIO_16_9
AspectRatio.RATIO_1_1
AspectRatio.RATIO_9_16

// Output formats
OutputFormat.PNG
OutputFormat.JPEG
OutputFormat.WEBP

// Style presets
StylePreset.DIGITAL_ART
StylePreset.PHOTOGRAPHIC
StylePreset.ANIME
StylePreset.CINEMATIC

// SD3 models
SD3Model.SD3_LARGE
SD3Model.SD3_LARGE_TURBO
SD3Model.SD3_MEDIUM
```

## Requirements

- Android: API 21+
- iOS: iOS 13+
- JVM: Java 11+
- Kotlin: 2.3.0+

## Get API Key

1. Visit [platform.stability.ai](https://platform.stability.ai)
2. Go to [API Keys](https://platform.stability.ai/account/keys)
3. Generate new key

⚠️ Keep your API key secure!

## Full Documentation

See [README.md](README.md) for complete API reference and examples.
