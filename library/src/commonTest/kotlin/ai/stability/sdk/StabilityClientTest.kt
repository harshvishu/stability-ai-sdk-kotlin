package ai.stability.sdk

import ai.stability.sdk.core.StabilityClient
import ai.stability.sdk.core.StabilityError
import ai.stability.sdk.core.models.*
import ai.stability.sdk.v1.*
import ai.stability.sdk.v2beta.*
import ai.stability.sdk.utilities.AsyncOperationPoller
import kotlin.test.*

class StabilityClientTest {
    @Test
    fun testClientInitialization() {
        val client = StabilityClient("test-api-key")
        assertNotNull(client.v1)
        assertNotNull(client.v2Beta)
        assertNotNull(client.v1.user)
        assertNotNull(client.v1.engines)
        assertNotNull(client.v1.generation)
        assertNotNull(client.v2Beta.generate)
        assertNotNull(client.v2Beta.edit)
        assertNotNull(client.v2Beta.upscale)
        assertNotNull(client.v2Beta.control)
        assertNotNull(client.v2Beta.threeD)
        assertNotNull(client.v2Beta.video)
    }

    @Test
    fun testErrorMapping() {
        val error401 = StabilityError.fromHttpStatus(401, "Unauthorized")
        assertTrue(error401 is StabilityError.Unauthorized)

        val error400 = StabilityError.fromHttpStatus(400, "Bad request")
        assertTrue(error400 is StabilityError.BadRequest)

        val error404 = StabilityError.fromHttpStatus(404, "Not found")
        assertTrue(error404 is StabilityError.NotFound)

        val error429 = StabilityError.fromHttpStatus(429, "Rate limited")
        assertTrue(error429 is StabilityError.RateLimitExceeded)

        val error500 = StabilityError.fromHttpStatus(500, "Server error")
        assertTrue(error500 is StabilityError.ServerError)

        val error503 = StabilityError.fromHttpStatus(503, "Service unavailable")
        assertTrue(error503 is StabilityError.ServerError)
        assertEquals(503, (error503 as StabilityError.ServerError).statusCode)
    }

    @Test
    fun testImageDataCreation() {
        val data = ByteArray(10) { it.toByte() }
        val imageData = ImageData.fromByteArray(data, "image/png")
        assertEquals("image/png", imageData.mimeType)
        assertTrue(imageData.data.contentEquals(data))
    }

    @Test
    fun testImageDataWithDifferentMimeTypes() {
        val data = ByteArray(5)
        
        val png = ImageData.fromByteArray(data, "image/png")
        assertEquals("image/png", png.mimeType)
        
        val jpeg = ImageData.fromByteArray(data, "image/jpeg")
        assertEquals("image/jpeg", jpeg.mimeType)
        
        val webp = ImageData.fromByteArray(data, "image/webp")
        assertEquals("image/webp", webp.mimeType)
    }

    @Test
    fun testTextPrompt() {
        val prompt = TextPrompt("test prompt", 0.8f)
        assertEquals("test prompt", prompt.text)
        assertEquals(0.8f, prompt.weight)
        
        val defaultPrompt = TextPrompt("default")
        assertEquals(1.0f, defaultPrompt.weight)
    }

    @Test
    fun testAspectRatioValues() {
        assertEquals("16:9", AspectRatio.RATIO_16_9.value)
        assertEquals("1:1", AspectRatio.RATIO_1_1.value)
        assertEquals("9:16", AspectRatio.RATIO_9_16.value)
        assertEquals("21:9", AspectRatio.RATIO_21_9.value)
    }

    @Test
    fun testSD3ModelValues() {
        assertEquals("sd3-large", SD3Model.SD3_LARGE.value)
        assertEquals("sd3-large-turbo", SD3Model.SD3_LARGE_TURBO.value)
        assertEquals("sd3-medium", SD3Model.SD3_MEDIUM.value)
    }

    @Test
    fun testTextToImageParameters() {
        val params = TextToImageParameters(
            width = 1024,
            height = 768,
            steps = 30,
            seed = 42
        )
        assertEquals(1024, params.width)
        assertEquals(768, params.height)
        assertEquals(30, params.steps)
        assertEquals(42, params.seed)
    }

    @Test
    fun testTextToImageParametersDefaults() {
        val params = TextToImageParameters()
        assertNull(params.width)
        assertNull(params.height)
        assertNull(params.steps)
        assertNull(params.seed)
    }

    @Test
    fun testImageToImageParameters() {
        val params = ImageToImageParameters(
            imageStrength = 0.7f,
            steps = 25,
            seed = 123
        )
        assertEquals(0.7f, params.imageStrength)
        assertEquals(25, params.steps)
        assertEquals(123, params.seed)
    }

    @Test
    fun testUltraParameters() {
        val params = UltraParameters(
            prompt = "test prompt",
            aspectRatio = AspectRatio.RATIO_16_9,
            seed = 42
        )
        assertEquals("test prompt", params.prompt)
        assertEquals(AspectRatio.RATIO_16_9, params.aspectRatio)
        assertEquals(42, params.seed)
    }

    @Test
    fun testCoreParameters() {
        val params = CoreParameters(
            prompt = "test",
            stylePreset = StylePreset.DIGITAL_ART,
            aspectRatio = AspectRatio.RATIO_1_1
        )
        assertEquals("test", params.prompt)
        assertEquals(StylePreset.DIGITAL_ART, params.stylePreset)
        assertEquals(AspectRatio.RATIO_1_1, params.aspectRatio)
    }

    @Test
    fun testSD3TextToImageParameters() {
        val params = SD3TextToImageParameters(
            prompt = "test",
            model = SD3Model.SD3_LARGE,
            aspectRatio = AspectRatio.RATIO_16_9
        )
        assertEquals("test", params.prompt)
        assertEquals(SD3Model.SD3_LARGE, params.model)
        assertEquals(AspectRatio.RATIO_16_9, params.aspectRatio)
    }

    @Test
    fun testSD3ImageToImageParameters() {
        val imageData = ImageData.fromByteArray(ByteArray(10), "image/png")
        val params = SD3ImageToImageParameters(
            image = imageData,
            prompt = "transform",
            strength = 0.8f
        )
        assertEquals("transform", params.prompt)
        assertEquals(0.8f, params.strength)
        assertNotNull(params.image)
    }

    @Test
    fun testEraseParameters() {
        val image = ImageData.fromByteArray(ByteArray(10), "image/png")
        val mask = ImageData.fromByteArray(ByteArray(10), "image/png")
        val params = EraseParameters(
            image = image,
            mask = mask,
            seed = 42
        )
        assertNotNull(params.image)
        assertNotNull(params.mask)
        assertEquals(42, params.seed)
    }

    @Test
    fun testInpaintParameters() {
        val image = ImageData.fromByteArray(ByteArray(10), "image/png")
        val params = InpaintParameters(
            image = image,
            prompt = "fill with flowers"
        )
        assertEquals("fill with flowers", params.prompt)
        assertNotNull(params.image)
        assertNull(params.mask)
    }

    @Test
    fun testOutpaintParameters() {
        val image = ImageData.fromByteArray(ByteArray(10), "image/png")
        val params = OutpaintParameters(
            image = image,
            left = 100,
            right = 100,
            up = 50,
            down = 50
        )
        assertEquals(100, params.left)
        assertEquals(100, params.right)
        assertEquals(50, params.up)
        assertEquals(50, params.down)
    }

    @Test
    fun testSearchAndReplaceParameters() {
        val image = ImageData.fromByteArray(ByteArray(10), "image/png")
        val params = SearchAndReplaceParameters(
            image = image,
            prompt = "red car",
            searchPrompt = "blue car"
        )
        assertEquals("red car", params.prompt)
        assertEquals("blue car", params.searchPrompt)
    }

    @Test
    fun testSketchParameters() {
        val image = ImageData.fromByteArray(ByteArray(10), "image/png")
        val params = SketchParameters(
            image = image,
            prompt = "detailed drawing",
            controlStrength = 0.7f
        )
        assertEquals("detailed drawing", params.prompt)
        assertEquals(0.7f, params.controlStrength)
    }

    @Test
    fun testStructureParameters() {
        val image = ImageData.fromByteArray(ByteArray(10), "image/png")
        val params = StructureParameters(
            image = image,
            prompt = "modern building",
            controlStrength = 0.8f
        )
        assertEquals("modern building", params.prompt)
        assertEquals(0.8f, params.controlStrength)
    }

    @Test
    fun testStyleParameters() {
        val image = ImageData.fromByteArray(ByteArray(10), "image/png")
        val params = StyleParameters(
            image = image,
            prompt = "apply style",
            fidelity = 0.6f
        )
        assertEquals("apply style", params.prompt)
        assertEquals(0.6f, params.fidelity)
    }

    @Test
    fun testModel3DEquality() {
        val data1 = ByteArray(10) { it.toByte() }
        val data2 = ByteArray(10) { it.toByte() }
        val data3 = ByteArray(5) { it.toByte() }
        
        val model1 = Model3D(data1)
        val model2 = Model3D(data2)
        val model3 = Model3D(data3)
        
        assertEquals(model1, model2)
        assertNotEquals(model1, model3)
    }

    @Test
    fun testVideoEquality() {
        val data1 = ByteArray(10) { it.toByte() }
        val data2 = ByteArray(10) { it.toByte() }
        val data3 = ByteArray(5) { it.toByte() }
        
        val video1 = Video(data1)
        val video2 = Video(data2)
        val video3 = Video(data3)
        
        assertEquals(video1, video2)
        assertNotEquals(video1, video3)
    }

    @Test
    fun testAsyncOperationPollerConfiguration() {
        val config = AsyncOperationPoller.Configuration(
            pollInterval = 5000L,
            timeout = 300000L
        )
        assertEquals(5000L, config.pollInterval)
        assertEquals(300000L, config.timeout)
    }

    @Test
    fun testAsyncOperationPollerDefaultConfiguration() {
        val config = AsyncOperationPoller.Configuration()
        assertEquals(10_000L, config.pollInterval)
        assertEquals(600_000L, config.timeout)
    }

    @Test
    fun testUpscaleResultComplete() {
        val result = UpscaleResult(
            id = "test-id",
            status = "complete",
            image = "dGVzdA==" // base64 "test"
        )
        assertTrue(result.isComplete)
    }

    @Test
    fun testUpscaleResultIncomplete() {
        val result = UpscaleResult(
            id = "test-id",
            status = "processing",
            image = null
        )
        assertFalse(result.isComplete)
    }

    @Test
    fun testVideoResultComplete() {
        val result = VideoResult(
            id = "test-id",
            status = "complete",
            video = "dGVzdA==" // base64 "test"
        )
        assertTrue(result.isComplete)
    }

    @Test
    fun testVideoResultIncomplete() {
        val result = VideoResult(
            id = "test-id",
            status = "in-progress",
            video = null
        )
        assertFalse(result.isComplete)
    }

    @Test
    fun testGenerationID() {
        val genId = GenerationID("abc-123")
        assertEquals("abc-123", genId.id)
    }
}
