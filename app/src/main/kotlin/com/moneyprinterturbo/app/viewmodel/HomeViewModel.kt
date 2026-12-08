package com.moneyprinterturbo.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.WhileSubscribed
import androidx.lifecycle.viewmodel.ViewModel
import androidx.lifecycle.viewmodel.viewModelScope
import com.moneyprinterturbo.storage.data.entity.ProjectEntity
import com.moneyprinterturbo.storage.data.repository.ProjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    application: Application,
) : AndroidViewModel(application) {
    private val repository = application.projectRepository

    private val _projectsState = MutableStateFlow<List<ProjectEntity>>(emptyList())
    val projectsState: StateFlow<List<ProjectEntity>> = _projectsState.asStateFlow()

    val isLoading: StateFlow<Boolean> = MutableStateFlow(true).asStateFlow()

    private val _errorState = MutableStateFlow<String?>(null)
    val errorState: StateFlow<String?> = _errorState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.projects().collect { list ->
                _projectsState.value = list
                _isLoading.value = false
            }
        }
    }

    fun createProject(name: String): Boolean =
        runCatching { repository.createProject(name) }
            .onSuccess { _errorState.value = null }
            .onFailure { _errorState.value = "No se pudo crear el proyecto." }
            .isSuccess

    fun deleteProject(id: Long): Boolean =
        runCatching { repository.deleteProject(id) }
            .onSuccess { _errorState.value = null }
            .onFailure { _errorState.value = "No se pudo eliminar el proyecto." }
            .isSuccess
}
