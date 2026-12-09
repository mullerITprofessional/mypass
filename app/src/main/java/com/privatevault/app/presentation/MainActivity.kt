package com.privatevault.app.presentation

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.rememberNavController
import com.privatevault.app.di.ServiceLocator
import com.privatevault.app.domain.model.AppThemeMode
import com.privatevault.app.presentation.navigation.AppNavGraph
import com.privatevault.app.presentation.theme.PrivateVaultTheme

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Strict Mobile Security Requirement: Protect against screenshots and recent-apps switcher previews
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        setContent {
            val settingsFlow = rememberNavController()
            val securitySettings by ServiceLocator.securityPrefs.getSecuritySettings()
                .collectAsState(initial = com.privatevault.app.domain.model.SecuritySettings())

            PrivateVaultTheme(themeMode = securitySettings.themeMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavGraph(navController = settingsFlow)
                }
            }
        }
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        // Reset auto-lock activity timer on any touch or key interaction
        ServiceLocator.sessionManager.recordUserInteraction()
    }
}
