package com.moneyprinterturbo.app.ui.info

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moneyprinterturbo.app.viewmodel.HomeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectInfoScreen(
    projectId: Long,
    onBack: () -> Unit,
    onDeleted: () -> Unit,
) {
    val viewModel: HomeViewModel = viewModel()
    val scope = rememberCoroutineScope()
    var showDeleteConfirm by remember { mutableStateOf(false) }

    androidx.compose.material3.Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Proyecto") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(text = "<")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
        ) {
            Text(
                text = "ID: ${projectId}",
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(modifier = Modifier.padding(vertical = 16.dp))
            androidx.compose.material3.Button(onClick = { scope.launch { showDeleteConfirm = true } }) {
                Text(text = "Eliminar proyecto")
            }
        }
    }

    if (showDeleteConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        scope.launch {
                            if (viewModel.deleteProject(projectId)) {
                                showDeleteConfirm = false
                                onDeleted()
                            }
                        }
                    },
                ) {
                    Text(text = "Eliminar")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(text = "Cancelar")
                }
            },
            title = { Text(text = "Eliminar proyecto") },
            text = { Text(text = "¿Seguro que quieres eliminar este proyecto?") },
        )
    }
}
