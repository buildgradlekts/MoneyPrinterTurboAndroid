package com.moneyprinterturbo.core

/**
 * Errores base del dominio de MoneyPrinterTurbo.
 *
 * Fase 1 de la auditoría (docs/FASE1_AUDITORIA.md) mapeó el error handling del
 * monolito Python (`app/services/task.py`, `app/models/exception.py`) a un
 * modelo por capa que aquí se refleja de forma mínima en el módulo `core`.
 */
sealed class MptError(open val message: String) {
    data class Api(val code: Int, override val message: String) : MptError(message)
    data class Storage(override val message: String) : MptError(message)
    data class Render(override val message: String) : MptError(message)
    data class Cancelled(override val message: String) : MptError(message)
    data class Unknown(override val message: String, val cause: Throwable? = null) : MptError(message)
}
