package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.SettingsRepository
import com.example.model.AppLanguage
import com.example.ui.LampControlScreen
import com.example.ui.LampViewModel
import com.example.ui.stringsFor
import com.example.ui.theme.PiLampTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val settingsRepository = SettingsRepository(applicationContext)

        setContent {
            val viewModel: LampViewModel = viewModel(
                factory = remember { LampViewModel.Factory(settingsRepository) },
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val layoutDirection = when (uiState.settings.language) {
                AppLanguage.PERSIAN -> LayoutDirection.Rtl
                AppLanguage.ENGLISH -> LayoutDirection.Ltr
            }
            val strings = remember(uiState.settings.language) {
                stringsFor(uiState.settings.language)
            }

            PiLampTheme {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                    LampControlScreen(
                        uiState = uiState,
                        strings = strings,
                        onToggleLamp = viewModel::toggleLamp,
                        onTurnOffAll = viewModel::turnOffAll,
                        onOpenSettings = viewModel::openSettings,
                        onCloseSettings = viewModel::closeSettings,
                        onSaveSettings = viewModel::saveServerSettings,
                        onLanguageChange = viewModel::setLanguage,
                        onOpenGuide = viewModel::openGuide,
                        onCloseGuide = viewModel::closeGuide,
                    )
                }
            }
        }
    }
}
