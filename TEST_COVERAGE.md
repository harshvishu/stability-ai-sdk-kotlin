# Test Coverage Summary

## Overview

The Stability.ai Kotlin Multiplatform SDK includes **59 comprehensive unit tests** covering all core functionality.

## Test Files

### 1. StabilityClientTest.kt (38 tests)

**Client & Infrastructure Tests:**
- ✅ Client initialization with all API groups
- ✅ Error mapping for all HTTP status codes (401, 400, 404, 429, 500, 503)

**ImageData Tests:**
- ✅ ImageData creation from ByteArray
- ✅ Different MIME types (PNG, JPEG, WebP)

**Model Tests:**
- ✅ TextPrompt with default and custom weights
- ✅ AspectRatio enum values
- ✅ SD3Model enum values
- ✅ Model3D equality
- ✅ Video equality

**Parameter Tests:**
- ✅ TextToImageParameters (with defaults and custom values)
- ✅ ImageToImageParameters
- ✅ UltraParameters
- ✅ CoreParameters
- ✅ SD3TextToImageParameters
- ✅ SD3ImageToImageParameters
- ✅ EraseParameters
- ✅ InpaintParameters
- ✅ OutpaintParameters
- ✅ SearchAndReplaceParameters
- ✅ SketchParameters
- ✅ StructureParameters
- ✅ StyleParameters

**Async Operation Tests:**
- ✅ AsyncOperationPoller configuration (default and custom)
- ✅ UpscaleResult completion states
- ✅ VideoResult completion states
- ✅ GenerationID

### 2. AsyncOperationPollerTest.kt (4 tests)

**Polling Behavior:**
- ✅ Immediate completion (single poll)
- ✅ Multiple polling iterations
- ✅ Timeout handling with StabilityError.Timeout
- ✅ Custom configuration

### 3. SerializationTest.kt (17 tests)

**Model Serialization:**
- ✅ TextPrompt
- ✅ Account with Organizations
- ✅ Balance
- ✅ Engine
- ✅ Artifact
- ✅ GenerationResponse
- ✅ GenerationID
- ✅ UpscaleResult
- ✅ VideoResult

**Enum Serialization:**
- ✅ AspectRatio
- ✅ OutputFormat
- ✅ StylePreset
- ✅ Sampler
- ✅ FinishReason
- ✅ MaskSource

## Test Statistics

- **Total Tests**: 59
- **Test Files**: 3
- **Lines of Test Code**: 643
- **Coverage Areas**:
  - ✅ Core infrastructure
  - ✅ Error handling
  - ✅ All parameter classes
  - ✅ All model classes
  - ✅ All enum types
  - ✅ Async operations
  - ✅ Serialization/deserialization

## Running Tests

```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests "ai.stability.sdk.StabilityClientTest"

# Run with verbose output
./gradlew test --info
```

## Test Coverage by Component

| Component | Tests | Coverage |
|-----------|-------|----------|
| Client Initialization | 1 | ✅ Complete |
| Error Handling | 6 | ✅ All error types |
| ImageData | 2 | ✅ All platforms |
| V1 Parameters | 2 | ✅ Complete |
| V2Beta Parameters | 11 | ✅ All endpoints |
| Models | 4 | ✅ Complete |
| Enums | 6 | ✅ All types |
| Async Operations | 6 | ✅ Complete |
| Serialization | 17 | ✅ All models |

## What's Tested

### ✅ Covered
- Client initialization and API group access
- HTTP error code mapping to StabilityError types
- ImageData creation with different MIME types
- All parameter class instantiation and defaults
- Model equality and data classes
- Enum value correctness
- Async operation polling (immediate, delayed, timeout)
- JSON serialization/deserialization for all models
- AsyncResult interface implementation

### ⚠️ Not Covered (Requires Live API)
- Actual HTTP requests to Stability.ai API
- Network error handling
- Multipart form data encoding
- Platform-specific image conversions (Bitmap, UIImage, BufferedImage)
- Real async operation polling with API

## Notes

- All tests are in `commonTest` and run on all platforms
- Tests use mock data and don't require API keys
- Platform-specific image conversion tests would require platform-specific test source sets
- Integration tests with real API calls should be added separately

## Future Test Additions

1. **Platform-Specific Tests**:
   - Android: Bitmap conversion tests in `androidTest`
   - iOS: UIImage conversion tests in `iosTest`
   - JVM: BufferedImage conversion tests in `jvmTest`

2. **Integration Tests**:
   - Real API calls with test API key
   - Network error scenarios
   - Rate limiting behavior
   - Multipart upload validation

3. **Performance Tests**:
   - Large image handling
   - Concurrent request handling
   - Memory usage with multiple operations
