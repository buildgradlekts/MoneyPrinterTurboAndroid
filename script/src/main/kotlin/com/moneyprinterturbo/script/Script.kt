package com.moneyprinterturbo.script

/**
 * Guion de vídeo como objeto de dominio. Fase 2 expone la representación;
 * el prompt engineering y la generación con LLM llegarán en fases posteriores.
 */
data class Script(
    val id: String,
    val content: String,
    val language: String? = null,
) {
    fun paragraphs(): List<String> = content
        .split("\n")
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    fun isValid(): Boolean = content.isNotBlank()
}
