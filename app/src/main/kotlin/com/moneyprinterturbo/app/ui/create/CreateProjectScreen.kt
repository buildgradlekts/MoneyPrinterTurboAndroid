package com.moneyprinterturbo.app.ui.create

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moneyprinterturbo.app.viewmodel.HomeViewModel
import com.moneyprinterturbo.core.ProjectName
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateProjectScreen(
    onCreated: () -> Unit,
    onCancel: () -> Unit,
) {
    val viewModel: HomeViewModel = viewModel()
    val scope = rememberCoroutineScope()
    var rawName by rememberSaveable { mutableStateOf("") }
    val name = ProjectName.validate(rawName)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Nuevo proyecto") },
                navigationIcon = {
                    androidx.compose.material3.TextButton(onClick = onCancel) {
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
            OutlinedTextField(
                value = rawName,
                onValueChange = { rawName = it },
                label = { Text(text = "Nombre del proyecto") },
                singleLine = true,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.padding(vertical = 16.dp))
            Button(
                onClick = {
                    val valid = name
                    if (valid != null) {
                        scope.launch {
                            if (viewModel.createProject(valid)) {
                                onCreated()
                            }
                        }
                    }
                },
                enabled = name != null,
            ) {
                Text(text = "Crear proyecto")
            }
        }
    }
}
