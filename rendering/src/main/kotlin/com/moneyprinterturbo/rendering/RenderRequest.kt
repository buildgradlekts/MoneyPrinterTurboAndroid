package com.moneyprinterturbo.rendering

/**
 * Petición de renderizado final y contrato de trabajo del backend.
 * Fase 2 define el contrato; la implementación con Media3 Transformer /
 * FFmpegKit se incorporará en la fase de renderizado.
 */
data class RenderRequest(
    val videoPaths: List<String>,
    val audioPath: String,
    val subtitlePath: String? = null,
    val outputPath: String,
    val aspectRatio: String,
)

data class RenderProgress(
    val stage: String,
    val fraction: Float,
)

interface RenderJob {
    suspend fun render(request: RenderRequest, onProgress: (RenderProgress) -> Unit): Boolean
}
