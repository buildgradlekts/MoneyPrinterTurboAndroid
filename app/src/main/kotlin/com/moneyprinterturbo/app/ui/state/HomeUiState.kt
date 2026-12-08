package com.moneyprinterturbo.app.ui.state

import com.moneyprinterturbo.storage.data.entity.ProjectEntity

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Error(val message: String) : HomeUiState
    data object Empty : HomeUiState
    data class Success(val projects: List<ProjectEntity>) : HomeUiState
}
