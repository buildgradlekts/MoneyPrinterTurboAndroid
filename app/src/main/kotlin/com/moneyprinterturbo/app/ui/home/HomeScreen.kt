package com.moneyprinterturbo.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moneyprinterturbo.app.ui.state.HomeUiState
import com.moneyprinterturbo.app.viewmodel.HomeViewModel
import com.moneyprinterturbo.storage.data.entity.ProjectEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val createdAtFormatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

private fun formatCreatedAt(timestampMillis: Long): String =
    createdAtFormatter.format(Date(timestampMillis))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onCreateProject: () -> Unit,
    onOpenProject: (ProjectEntity) -> Unit,
) {
    val viewModel: HomeViewModel = viewModel()
    val uiState = rememberHomeUiState(viewModel)

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = "MoneyPrinterTurbo") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateProject) {
                Text(text = "+")
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                uiState is HomeUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                uiState is HomeUiState.Error -> {
                    ErrorContent(message = uiState.message, onCreateProject = onCreateProject)
                }

                uiState is HomeUiState.Empty -> {
                    EmptyContent(onCreateProject = onCreateProject)
                }

                uiState is HomeUiState.Success -> {
                    ProjectListContent(
                        projects = uiState.projects,
                        onOpenProject = onOpenProject,
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberHomeUiState(viewModel: HomeViewModel): HomeUiState {
    val isLoading by viewModel.isLoading.collectAsState()
    val projects by viewModel.projectsState.collectAsState()
    val error by viewModel.errorState.collectAsState()

    return remember(isLoading, projects, error) {
        when {
            isLoading -> HomeUiState.Loading
            error != null -> HomeUiState.Error(message = error!!)
            projects.isEmpty() -> HomeUiState.Empty
            else -> HomeUiState.Success(projects = projects)
        }
    }
}

@Composable
private fun EmptyContent(onCreateProject: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = "Aún no hay proyectos.")
        Spacer(modifier = Modifier.padding(vertical = 16.dp))
        Button(onClick = onCreateProject) {
            Text(text = "Crear proyecto")
        }
    }
}

@Composable
private fun ErrorContent(
    message: String,
    onCreateProject: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = message)
        Spacer(modifier = Modifier.padding(vertical = 16.dp))
        Button(onClick = onCreateProject) {
            Text(text = "Crear proyecto")
        }
    }
}

@Composable
private fun ProjectListContent(
    projects: List<ProjectEntity>,
    onOpenProject: (ProjectEntity) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
    ) {
        items(projects, key = { it.id }) { project ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                onClick = { onOpenProject(project) },
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = project.name,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "Creado: ${formatCreatedAt(project.createdAt)}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}
