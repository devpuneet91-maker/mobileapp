package com.supreme.cardsp.audio

data class DspState(
    val enabled: Boolean = false,
    val eq: List<Float> = List(10) { 0f },
    val bass: Float = 35f,
    val virtualizer: Float = 20f,
    val gain: Float = 0f,
    val compressor: Boolean = true,
    val limiter: Boolean = true,
    val preset: String = "Flat",
    val output: String = "Phone speaker",
    val status: String = "DSP is off"
)

object Presets {
    val frequencies = listOf("31", "62", "125", "250", "500", "1K", "2K", "4K", "8K", "16K")
    val values = linkedMapOf(
        "Flat" to listOf(0f,0f,0f,0f,0f,0f,0f,0f,0f,0f),
        "Deep Bass Car" to listOf(7f,6f,5f,3f,1f,0f,1f,2f,2f,1f),
        "Clear Vocals" to listOf(-2f,-1f,0f,1f,2f,4f,5f,4f,2f,1f),
        "Luxury Car" to listOf(4f,3f,2f,1f,0f,1f,2f,3f,3f,2f),
        "Front Stage" to listOf(1f,1f,0f,0f,1f,2f,3f,4f,2f,1f),
        "Highway Mode" to listOf(5f,4f,2f,0f,1f,2f,3f,4f,4f,3f)
    )
}
