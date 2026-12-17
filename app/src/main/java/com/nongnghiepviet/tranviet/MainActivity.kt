package com.nongnghiepviet.tranviet

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.nongnghiepviet.tranviet.data.datastore.UserPreferences
import com.nongnghiepviet.tranviet.domain.model.AppSettings
import com.nongnghiepviet.tranviet.domain.model.ThemeModePreference
import com.nongnghiepviet.tranviet.domain.repository.ScheduleRepository
import com.nongnghiepviet.tranviet.presentation.navigation.TranVietNavGraph
import com.nongnghiepviet.tranviet.presentation.theme.TranVietTheme
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    userPreferences: UserPreferences,
    scheduleRepository: ScheduleRepository
) : ViewModel() {
    val settings: StateFlow<AppSettings> = userPreferences.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    val pendingScheduleCount: StateFlow<Int> = scheduleRepository.getPendingCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = hiltViewModel()
            val settings by mainViewModel.settings.collectAsStateWithLifecycle()
            val pendingCount by mainViewModel.pendingScheduleCount.collectAsStateWithLifecycle()

            val useDarkTheme = when (settings.themeMode) {
                ThemeModePreference.SYSTEM -> isSystemInDarkTheme()
                ThemeModePreference.LIGHT -> false
                ThemeModePreference.DARK -> true
            }

            // Full Android 15 / 16 (API 35 & 36) edge-to-edge system bar contrast synchronization
            DisposableEffect(useDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (useDarkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (useDarkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            TranVietTheme(
                darkTheme = useDarkTheme,
                fontScale = settings.fontSize.scale
            ) {
                TranVietNavGraph(pendingScheduleCount = pendingCount)
            }
        }
    }
}
