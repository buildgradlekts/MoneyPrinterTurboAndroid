package com.moneyprinterturbo.media

/**
 * Fuentes de material (imágenes/vídeos) como objeto de dominio.
 */
sealed interface MediaSource {
    data class Local(val path: String) : MediaSource
    data class Remote(val url: String) : MediaSource
}

data class MediaAsset(
    val id: String,
    val source: MediaSource,
    val mimeType: String,
    val durationMs: Long? = null,
    val width: Int? = null,
    val height: Int? = null,
    val sizeBytes: Long? = null,
)
