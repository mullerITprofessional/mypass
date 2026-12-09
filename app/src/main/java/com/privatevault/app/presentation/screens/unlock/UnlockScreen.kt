package com.privatevault.app.presentation.screens.unlock

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.privatevault.app.R
import com.privatevault.app.di.ServiceLocator
import com.privatevault.app.presentation.components.PremiumPasswordField
import com.privatevault.app.presentation.components.PremiumPrimaryButton
import com.privatevault.app.presentation.theme.ElectricBlue
import com.privatevault.app.presentation.theme.ElectricCyan
import com.privatevault.app.presentation.theme.StatusDeleteRed

@Composable
fun UnlockScreen(
    viewModel: UnlockViewModel,
    onUnlockSuccess: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showPasswordInputMode by remember { mutableStateOf(!state.canUseBiometrics) }

    val triggerBiometrics: () -> Unit = {
        val activity = context as? FragmentActivity
        val cipher = viewModel.prepareBiometricCipher()
        if (activity != null && cipher != null) {
            ServiceLocator.biometricHelper.showBiometricPrompt(
                activity = activity,
                title = "Unlock myPass",
                subtitle = "Touch sensor to unlock credentials",
                negativeButtonText = "Use Password",
                cipher = cipher,
                onSuccess = { authenticatedCipher ->
                    viewModel.completeBiometricUnlock(authenticatedCipher)
                },
                onError = { _, _ -> showPasswordInputMode = true },
                onFailed = {}
            )
        }
    }

    LaunchedEffect(state.isUnlocked) {
        if (state.isUnlocked) {
            onUnlockSuccess()
        }
    }

    // Auto-prompt biometrics once on screen launch if available
    LaunchedEffect(state.canUseBiometrics) {
        if (state.canUseBiometrics && !state.isUnlocked) {
            triggerBiometrics()
        }
    }

    // Pulse animation for fingerprint sensor
    val infiniteTransition = rememberInfiniteTransition(label = "fingerprint_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(56.dp))

        // Neon Blue myPass Lock Logo
        Image(
            painter = painterResource(id = R.drawable.app_logo),
            contentDescription = "myPass Logo",
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(24.dp))
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Unlock myPass",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp
            ),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Enter your master password or use fingerprint",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(36.dp))

        // Password input field
        PremiumPasswordField(
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            label = "Master Password",
            placeholder = "••••••••"
        )

        AnimatedVisibility(
            visible = state.errorMessage != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Text(
                text = state.errorMessage ?: "",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = StatusDeleteRed,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Unlock Button
        PremiumPrimaryButton(
            text = "Unlock",
            onClick = viewModel::unlockWithPassword,
            isLoading = state.isLoading
        )

        Spacer(modifier = Modifier.height(36.dp))

        // Circular Fingerprint Sensor Trigger
        if (state.canUseBiometrics) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(ElectricBlue.copy(alpha = 0.12f))
                    .clickable(onClick = triggerBiometrics),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = "Unlock with Fingerprint",
                        tint = ElectricCyan,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Touch Fingerprint Sensor",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}
