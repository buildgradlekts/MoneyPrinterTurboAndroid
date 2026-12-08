package com.moneyprinterturbo.core

/**
 * Validación y normalización del nombre de un proyecto de vídeo.
 * Equivalente Kotlin de la validación de entrada del backend original.
 */
object ProjectName {
    const val MAX_LENGTH = 60

    /**
     * @return el nombre normalizado (recortado) o `null` si no es válido.
     */
    fun validate(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        if (trimmed.length > MAX_LENGTH) return null
        return trimmed
    }
}
