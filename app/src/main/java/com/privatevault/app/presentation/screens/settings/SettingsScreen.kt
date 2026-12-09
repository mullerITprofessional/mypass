package com.privatevault.app.presentation.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.privatevault.app.di.ServiceLocator
import com.privatevault.app.domain.model.AppThemeMode
import com.privatevault.app.presentation.components.PasswordField
import com.privatevault.app.presentation.components.PremiumPrimaryButton
import com.privatevault.app.presentation.theme.ElectricBlue
import com.privatevault.app.presentation.theme.ElectricCyan
import com.privatevault.app.presentation.theme.StatusDeleteRed
import com.privatevault.app.presentation.theme.StatusWarningAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onLockVault: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var autoLockMenuExpanded by remember { mutableStateOf(false) }
    var clipboardMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(state.changePasswordSuccess) {
        if (state.changePasswordSuccess) {
            snackbarHostState.showSnackbar("Master password updated successfully")
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // THEME PREVIEWS SECTION (Matching reference image)
            SettingsSectionTitle("Theme Mode")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Dark Theme Card Preview
                ThemePreviewCard(
                    title = "Dark Theme",
                    subtitle = "Modern & Elegant",
                    icon = Icons.Default.DarkMode,
                    isSelected = state.settings.themeMode == AppThemeMode.DARK,
                    onClick = { viewModel.setThemeMode(AppThemeMode.DARK) },
                    modifier = Modifier.weight(1f)
                )

                // Light Theme Card Preview
                ThemePreviewCard(
                    title = "Light Theme",
                    subtitle = "Clean & Fresh",
                    icon = Icons.Default.LightMode,
                    isSelected = state.settings.themeMode == AppThemeMode.LIGHT,
                    onClick = { viewModel.setThemeMode(AppThemeMode.LIGHT) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // System Follow Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { viewModel.setThemeMode(AppThemeMode.SYSTEM) },
                shape = RoundedCornerShape(14.dp),
                color = if (state.settings.themeMode == AppThemeMode.SYSTEM) ElectricBlue.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (state.settings.themeMode == AppThemeMode.SYSTEM) 1.5.dp else 1.dp,
                    color = if (state.settings.themeMode == AppThemeMode.SYSTEM) ElectricCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.SettingsBrightness,
                        contentDescription = null,
                        tint = if (state.settings.themeMode == AppThemeMode.SYSTEM) ElectricCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Follow System Setting",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // SECURITY SECTION
            SettingsSectionTitle("Security & Authentication")

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column {
                    // Change Master Password
                    SettingsRowItem(
                        icon = Icons.Default.Key,
                        title = "Change Master Password",
                        subtitle = "Re-encrypts vault with new derived key",
                        onClick = viewModel::openChangePasswordDialog
                    )

                    // Fingerprint switch if supported
                    if (state.isBiometricHardwareAvailable) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ElectricBlue.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fingerprint,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Fingerprint Unlock",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Hardware-backed Keystore biometric access",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.settings.isBiometricEnabled,
                                onCheckedChange = { checked ->
                                    val activity = context as? FragmentActivity
                                    viewModel.toggleBiometrics(
                                        enable = checked,
                                        onPrompt = { cipher ->
                                            if (activity != null) {
                                                ServiceLocator.biometricHelper.showBiometricPrompt(
                                                    activity = activity,
                                                    title = "Confirm Fingerprint",
                                                    subtitle = "Touch sensor to enable",
                                                    cipher = cipher,
                                                    onSuccess = viewModel::completeBiometricEnrollment,
                                                    onError = { _, _ -> },
                                                    onFailed = {}
                                                )
                                            }
                                        }
                                    )
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = ElectricCyan
                                )
                            )
                        }
                    }

                    // Auto-Lock Duration
                    Box {
                        SettingsRowItem(
                            icon = Icons.Default.Timer,
                            title = "Auto-Lock Duration",
                            subtitle = when (state.settings.autoLockDurationSeconds) {
                                0 -> "Immediately on background"
                                30 -> "30 seconds"
                                60 -> "1 minute (Default)"
                                300 -> "5 minutes"
                                900 -> "15 minutes"
                                else -> "Never"
                            },
                            onClick = { autoLockMenuExpanded = true }
                        )

                        DropdownMenu(
                            expanded = autoLockMenuExpanded,
                            onDismissRequest = { autoLockMenuExpanded = false }
                        ) {
                            listOf(
                                0 to "Immediately on background",
                                30 to "30 seconds",
                                60 to "1 minute (Default)",
                                300 to "5 minutes",
                                900 to "15 minutes",
                                -1 to "Never"
                            ).forEach { (seconds, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        viewModel.setAutoLockDuration(seconds)
                                        autoLockMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Auto-Clear Clipboard
                    Box {
                        SettingsRowItem(
                            icon = Icons.Default.Security,
                            title = "Auto-Clear Clipboard",
                            subtitle = when (state.settings.clipboardClearSeconds) {
                                15 -> "15 seconds"
                                30 -> "30 seconds (Default)"
                                60 -> "60 seconds"
                                120 -> "2 minutes"
                                else -> "Never"
                            },
                            onClick = { clipboardMenuExpanded = true }
                        )

                        DropdownMenu(
                            expanded = clipboardMenuExpanded,
                            onDismissRequest = { clipboardMenuExpanded = false }
                        ) {
                            listOf(
                                15 to "15 seconds",
                                30 to "30 seconds (Default)",
                                60 to "60 seconds",
                                120 to "2 minutes",
                                0 to "Never"
                            ).forEach { (seconds, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        viewModel.setClipboardClearDuration(seconds)
                                        clipboardMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Lock Vault Now
                    SettingsRowItem(
                        icon = Icons.Default.Lock,
                        title = "Lock Vault Now",
                        subtitle = "Purges encryption keys from device memory",
                        tint = StatusDeleteRed,
                        onClick = {
                            viewModel.lockVault()
                            onLockVault()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ABOUT MYPASS SECTION
            SettingsSectionTitle("About myPass")

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column {
                    SettingsRowItem(
                        icon = Icons.Default.PrivacyTip,
                        title = "Zero-Knowledge Privacy",
                        subtitle = "No internet, 100% offline, zero telemetry",
                        onClick = { viewModel.showPrivacyDialog(true) }
                    )
                    SettingsRowItem(
                        icon = Icons.Default.Security,
                        title = "Security Architecture",
                        subtitle = "AES-256-GCM, Argon2id, SQLCipher",
                        onClick = { viewModel.showSecurityInfoDialog(true) }
                    )
                    SettingsRowItem(
                        icon = Icons.Default.Info,
                        title = "App Version",
                        subtitle = "myPass v1.0.0 (Release Build)",
                        onClick = {}
                    )
                }
            }

            Spacer(modifier = Modifier.height(60.dp))
        }

        // Change Master Password Dialog
        if (state.showChangePasswordDialog) {
            AlertDialog(
                onDismissRequest = viewModel::closeChangePasswordDialog,
                title = { Text("Change Master Password", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        PasswordField(
                            value = state.currentPasswordInput,
                            onValueChange = viewModel::onCurrentPasswordChange,
                            label = "Current Password",
                            placeholder = "Enter current master password"
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        PasswordField(
                            value = state.newPasswordInput,
                            onValueChange = viewModel::onNewPasswordChange,
                            label = "New Password",
                            placeholder = "At least 8 characters"
                        )
                        if (state.newPasswordInput.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (state.newPasswordStrength.score + 1) / 5f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = Color(state.newPasswordStrength.colorHex)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        PasswordField(
                            value = state.confirmPasswordInput,
                            onValueChange = viewModel::onConfirmPasswordChange,
                            label = "Confirm New Password",
                            placeholder = "Re-enter new password"
                        )
                        if (state.changePasswordError != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = state.changePasswordError ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusDeleteRed
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = viewModel::changeMasterPassword,
                        enabled = !state.isChangingPassword,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (state.isChangingPassword) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Update Password")
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = viewModel::closeChangePasswordDialog) {
                        Text("Cancel")
                    }
                },
                shape = RoundedCornerShape(18.dp),
                containerColor = MaterialTheme.colorScheme.surface
            )
        }

        // Privacy Policy Dialog
        if (state.showPrivacyDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.showPrivacyDialog(false) },
                title = { Text("Zero-Knowledge Privacy", fontWeight = FontWeight.Bold) },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text(
                            text = "• 100% Offline: myPass requires ZERO internet permissions. It cannot connect to any server or cloud.\n\n" +
                                    "• No Backup Leaks: Google Drive backups and Android device-transfer backups are explicitly disabled.\n\n" +
                                    "• Anti-Screen Capture: Sensitive screens are shielded by FLAG_SECURE against screenshots and app switcher snapshots.\n\n" +
                                    "• Zero Telemetry: No tracking, analytics, crash reporters, or advertising SDKs.",
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 20.sp
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { viewModel.showPrivacyDialog(false) }) {
                        Text("Close")
                    }
                },
                shape = RoundedCornerShape(18.dp),
                containerColor = MaterialTheme.colorScheme.surface
            )
        }

        // Security Architecture Dialog
        if (state.showSecurityInfoDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.showSecurityInfoDialog(false) },
                title = { Text("Security Architecture", fontWeight = FontWeight.Bold) },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text(
                            text = "• Authenticated Encryption: AES-256-GCM with fresh 96-bit random IVs and 128-bit integrity checksum tags.\n\n" +
                                    "• Key Derivation: Memory-hard Argon2id (and PBKDF2-HMAC-SHA256) deriving 256-bit KEK from master password.\n\n" +
                                    "• Encrypted Database: Encrypted Room database powered by SQLCipher.\n\n" +
                                    "• Hardware Keystore Biometrics: Fingerprint keys reside in secure Android Keystore hardware without master password exposure.\n\n" +
                                    "• RAM Zeroization: Decrypted keys and active database handles are wiped upon locking.",
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 20.sp
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { viewModel.showSecurityInfoDialog(false) }) {
                        Text("Understood")
                    }
                },
                shape = RoundedCornerShape(18.dp),
                containerColor = MaterialTheme.colorScheme.surface
            )
        }
    }
}

@Composable
private fun ThemePreviewCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) ElectricBlue.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.8.dp else 1.dp,
            color = if (isSelected) ElectricCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) ElectricCyan.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) ElectricCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        ),
        color = ElectricCyan,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tint: Color = ElectricCyan
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.size(18.dp)
        )
    }
}
