package com.ishara.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.ishara.app.data.RuntimeState
import com.ishara.app.data.SettingsRepository
import com.ishara.app.service.IsharaService
import com.ishara.app.ui.IsharaApp
import com.ishara.app.ui.theme.IsharaTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#0B0E14")),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#0B0E14"))
        )

        // Ensure foreground service matches persisted master switch when app opens
        lifecycleScope.launch {
            val repo = SettingsRepository(applicationContext)
            val settings = repo.getSettings()
            if (settings.masterEnabled && !RuntimeState.isServiceRunning.value) {
                IsharaService.start(applicationContext)
            }
        }

        setContent {
            IsharaTheme {
                IsharaApp()
            }
        }
    }
}
