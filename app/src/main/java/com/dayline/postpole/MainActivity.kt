package com.dayline.postpole

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dayline.postpole.data.model.AppThemeMode
import com.dayline.postpole.notifications.ReminderScheduler
import com.dayline.postpole.ui.navigation.DaylineNavHost
import com.dayline.postpole.ui.theme.DaylineAppTheme
import com.dayline.postpole.ui.viewmodel.DaylineViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: DaylineViewModel by viewModels {
        DaylineViewModel.Factory((application as DaylineApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val notificationTaskId = intent?.getStringExtra(ReminderScheduler.EXTRA_TASK_ID)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.settings.themeMode) {
                val style = when (uiState.settings.themeMode) {
                    AppThemeMode.LIGHT -> SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    else -> SystemBarStyle.dark(Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            DaylineAppTheme(themeMode = uiState.settings.themeMode) {
                DaylineNavHost(
                    viewModel = viewModel,
                    initialTaskIdFromNotification = notificationTaskId
                )
            }
        }
    }
}
