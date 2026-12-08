package com.moneyprinterturbo.core

import java.util.concurrent.atomic.AtomicBoolean

/**
 * Token de cancelación liviano, sin dependencias de framework.
 * Reemplaza el concepto de cancelación de tareas del pipeline original
 * (`app/services/task.py`) en el módulo de dominio compartido.
 */
class CancelToken {
    private val cancelled = AtomicBoolean(false)

    val isCancelled: Boolean
        get() = cancelled.get()

    fun cancel() {
        cancelled.set(true)
    }
}
