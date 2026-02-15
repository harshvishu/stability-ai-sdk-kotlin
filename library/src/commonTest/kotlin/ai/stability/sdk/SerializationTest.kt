package ai.stability.sdk

import ai.stability.sdk.core.models.*
import ai.stability.sdk.v1.*
import ai.stability.sdk.v2beta.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.*

class SerializationTest {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun testTextPromptSerialization() {
        val prompt = TextPrompt("test prompt", 0.8f)
        val jsonString = json.encodeToString(prompt)
        val decoded = json.decodeFromString<TextPrompt>(jsonString)
        
        assertEquals(prompt.text, decoded.text)
        assertEquals(prompt.weight, decoded.weight)
    }

    @Test
    fun testAccountSerialization() {
        val account = Account(
            email = "test@example.com",
            id = "user-123",
            organizations = listOf(
                Organization(
                    id = "org-1",
                    name = "Test Org",
                    role = "admin",
                    isDefault = true
                )
            )
        )
        
        val jsonString = json.encodeToString(account)
        val decoded = json.decodeFromString<Account>(jsonString)
        
        assertEquals(account.email, decoded.email)
        assertEquals(account.id, decoded.id)
        assertEquals(1, decoded.organizations?.size)
    }

    @Test
    fun testBalanceSerialization() {
        val balance = Balance(credits = 100.5)
        val jsonString = json.encodeToString(balance)
        val decoded = json.decodeFromString<Balance>(jsonString)
        
        assertEquals(balance.credits, decoded.credits)
    }

    @Test
    fun testEngineSerialization() {
        val engine = Engine(
            id = "engine-1",
            name = "Test Engine",
            description = "A test engine",
            type = "image"
        )
        
        val jsonString = json.encodeToString(engine)
        val decoded = json.decodeFromString<Engine>(jsonString)
        
        assertEquals(engine.id, decoded.id)
        assertEquals(engine.name, decoded.name)
    }

    @Test
    fun testArtifactSerialization() {
        val artifact = Artifact(
            base64 = "dGVzdA==",
            seed = 42,
            finishReason = FinishReason.SUCCESS
        )
        
        val jsonString = json.encodeToString(artifact)
        val decoded = json.decodeFromString<Artifact>(jsonString)
        
        assertEquals(artifact.base64, decoded.base64)
        assertEquals(artifact.seed, decoded.seed)
        assertEquals(artifact.finishReason, decoded.finishReason)
    }

    @Test
    fun testGenerationResponseSerialization() {
        val response = GenerationResponse(
            artifacts = listOf(
                Artifact("dGVzdA==", 42, FinishReason.SUCCESS),
                Artifact("dGVzdDI=", 43, FinishReason.SUCCESS)
            )
        )
        
        val jsonString = json.encodeToString(response)
        val decoded = json.decodeFromString<GenerationResponse>(jsonString)
        
        assertEquals(2, decoded.artifacts.size)
        assertEquals(42, decoded.artifacts[0].seed)
    }

    @Test
    fun testGenerationIDSerialization() {
        val genId = GenerationID("gen-123")
        val jsonString = json.encodeToString(genId)
        val decoded = json.decodeFromString<GenerationID>(jsonString)
        
        assertEquals(genId.id, decoded.id)
    }

    @Test
    fun testUpscaleResultSerialization() {
        val result = UpscaleResult(
            id = "upscale-123",
            status = "complete",
            image = "dGVzdA=="
        )
        
        val jsonString = json.encodeToString(result)
        val decoded = json.decodeFromString<UpscaleResult>(jsonString)
        
        assertEquals(result.id, decoded.id)
        assertEquals(result.status, decoded.status)
        assertEquals(result.image, decoded.image)
    }

    @Test
    fun testVideoResultSerialization() {
        val result = VideoResult(
            id = "video-123",
            status = "in-progress",
            video = null
        )
        
        val jsonString = json.encodeToString(result)
        val decoded = json.decodeFromString<VideoResult>(jsonString)
        
        assertEquals(result.id, decoded.id)
        assertEquals(result.status, decoded.status)
        assertNull(decoded.video)
    }

    @Test
    fun testAspectRatioSerialization() {
        val aspectRatio = AspectRatio.RATIO_16_9
        val jsonString = json.encodeToString(aspectRatio)
        val decoded = json.decodeFromString<AspectRatio>(jsonString)
        
        assertEquals(aspectRatio, decoded)
    }

    @Test
    fun testOutputFormatSerialization() {
        val format = OutputFormat.PNG
        val jsonString = json.encodeToString(format)
        val decoded = json.decodeFromString<OutputFormat>(jsonString)
        
        assertEquals(format, decoded)
    }

    @Test
    fun testStylePresetSerialization() {
        val style = StylePreset.DIGITAL_ART
        val jsonString = json.encodeToString(style)
        val decoded = json.decodeFromString<StylePreset>(jsonString)
        
        assertEquals(style, decoded)
    }

    @Test
    fun testSamplerSerialization() {
        val sampler = Sampler.K_EULER
        val jsonString = json.encodeToString(sampler)
        val decoded = json.decodeFromString<Sampler>(jsonString)
        
        assertEquals(sampler, decoded)
    }

    @Test
    fun testFinishReasonSerialization() {
        val reason = FinishReason.SUCCESS
        val jsonString = json.encodeToString(reason)
        val decoded = json.decodeFromString<FinishReason>(jsonString)
        
        assertEquals(reason, decoded)
    }

    @Test
    fun testMaskSourceSerialization() {
        val maskSource = MaskSource.MASK_IMAGE_WHITE
        val jsonString = json.encodeToString(maskSource)
        val decoded = json.decodeFromString<MaskSource>(jsonString)
        
        assertEquals(maskSource, decoded)
    }
}
