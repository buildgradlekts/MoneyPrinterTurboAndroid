package com.moneyprinterturbo.ai

/**
 * Proveedor de lenguaje (LLM) intercambiable. Fase 2 expone el contrato; las
 * implementaciones por proveedor (OpenAI, Anthropic, Gemini, DashScope, LiteLLM,
 * gateways, etc.) se incorporarán en fases posteriores sin cambiar la UI.
 */
interface LlmProvider {
    suspend fun generate(request: LlmRequest): LlmGeneration
}

data class LlmRequest(
    val systemPrompt: String,
    val userPrompt: String,
    val maxTokens: Int,
)

data class LlmGeneration(
    val text: String,
    val model: String? = null,
)

data class LlmUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val generation: LlmGeneration? = null,
)
