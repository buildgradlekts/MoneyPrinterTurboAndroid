package com.moneyprinterturbo.subtitles

/**
 * Cue de subtítulo (inicio/fin en ms + texto) y estilo de renderizado.
 * Fase 2 expone los tipos; el pipeline de generación/alineación llegará después.
 */
data class SubtitleCue(
    val startMs: Long,
    val endMs: Long,
    val text: String,
)

data class SubtitleStyle(
    val position: String,
    val fontSize: Int,
    val foregroundColor: String,
    val backgroundColor: String? = null,
    val animation: String,
)
