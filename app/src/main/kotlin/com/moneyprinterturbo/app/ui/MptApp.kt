package com.moneyprinterturbo.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.moneyprinterturbo.app.ui.create.CreateProjectScreen
import com.moneyprinterturbo.app.ui.home.HomeScreen
import com.moneyprinterturbo.app.ui.info.ProjectInfoScreen
import com.moneyprinterturbo.app.ui.settings.SettingsScreen
import com.moneyprinterturbo.app.ui.theme.MptTheme
import com.moneyprinterturbo.app.viewmodel.SettingsViewModel

sealed interface Screen {
    data object Home : Screen
    data object Create : Screen
    data class Info(val id: Long) : Screen
    data object Settings : Screen
}

@Composable
fun MptApp() {
    val settingsViewModel: SettingsViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val themeDark by settingsViewModel.themeDark.collectAsState()

    var screen by rememberSaveable { mutableStateOf<Screen>(Screen.Home) }
    val current: Screen = screen

    MptTheme(darkTheme = themeDark) {
        when (current) {
            Screen.Home -> {
                HomeScreen(
                    onCreateProject = { screen = Screen.Create },
                    onOpenProject = { project ->
                        screen = Screen.Info(project.id)
                    },
                )
            }

            Screen.Create -> {
                CreateProjectScreen(
                    onCreated = { screen = Screen.Home },
                    onCancel = { screen = Screen.Home },
                )
            }

            is Screen.Info -> {
                ProjectInfoScreen(
                    projectId = current.id,
                    onBack = { screen = Screen.Home },
                    onDeleted = { screen = Screen.Home },
                )
            }

            Screen.Settings -> {
                SettingsScreen(
                    onBack = { screen = Screen.Home },
                )
            }
        }
    }
}
