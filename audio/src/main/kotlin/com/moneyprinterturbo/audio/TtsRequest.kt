package com.moneyprinterturbo.audio

/**
 * Petición de síntesis de voz (TTS) y resultado. Fase 2 define el contrato;
 * los proveedores concretos (Edge TTS, Azure, ElevenLabs, MiniMax, Gemini,
 * SiliconFlow, VoxCPM, etc.) se integrarán en fases posteriores.
 */
data class TtsRequest(
    val text: String,
    val voiceName: String,
    val rate: Double,
    val volume: Double,
    val language: String? = null,
)

data class TtsResult(
    val audioBytes: ByteArray? = null,
    val durationMs: Long? = null,
    val mimeType: String? = null,
)

interface TtsProvider {
    suspend fun synthesize(request: TtsRequest): TtsResult
}
