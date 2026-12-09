package com.privatevault.app.domain.model

enum class AppThemeMode {
    DARK,
    LIGHT,
    SYSTEM
}

data class SecuritySettings(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val isBiometricEnabled: Boolean = false,
    val autoLockDurationSeconds: Int = 60, // Default 1 minute
    val clipboardClearSeconds: Int = 30,   // Default 30 seconds
    val kdfAlgorithm: String = "ARGON2ID"
)
