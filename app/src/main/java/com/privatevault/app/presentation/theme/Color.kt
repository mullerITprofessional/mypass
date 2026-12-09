package com.privatevault.app.presentation.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ==========================================
// MYPASS PREMIUM COLOR PALETTE
// ==========================================

// Primary Accents
val ElectricBlue = Color(0xFF0072FF)
val ElectricCyan = Color(0xFF00E5FF)
val BrightCyan = Color(0xFF00D4FF)
val DeepSapphire = Color(0xFF0052CC)

// Primary Gradient (Button, Highlights, Floating Action Button)
val PrimaryButtonGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF0072FF), Color(0xFF00D4FF))
)

val CardGlowGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF16294D), Color(0xFF0D172A))
)

val ActiveCardBorderGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF00D4FF), Color(0xFF0072FF))
)

// Dark Theme (Deep Midnight Cyber / Navy)
val DarkBackground = Color(0xFF060B15)
val DarkSurface = Color(0xFF0D162B)
val DarkSurfaceVariant = Color(0xFF131F3B)
val DarkCardBorder = Color(0xFF1C2E52)
val DarkActiveCardBorder = Color(0xFF0072FF)
val DarkTextPrimary = Color(0xFFFFFFFF)
val DarkTextSecondary = Color(0xFF8F9EB8)
val DarkTextMuted = Color(0xFF5A6985)

// Light Theme (Clean Crisp Minimal Snow / Slate)
val LightBackground = Color(0xFFF4F7FB)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEBF1F9)
val LightCardBorder = Color(0xFFD8E1F0)
val LightActiveCardBorder = Color(0xFF0072FF)
val LightTextPrimary = Color(0xFF0A1326)
val LightTextSecondary = Color(0xFF556582)
val LightTextMuted = Color(0xFF8896AF)

// Status & Badge Colors
val StatusActiveGreen = Color(0xFF00D084)
val StatusFavoriteGold = Color(0xFFFFB800)
val FavoriteGold = StatusFavoriteGold
val StatusSecurePurple = Color(0xFF7E57C2)
val StatusWarningAmber = Color(0xFFFF9100)
val StatusDeleteRed = Color(0xFFE53935)
val StatusRedDark = Color(0xFF2A1015)

// Category Accent Colors
val CatEmailColor = Color(0xFF00A2FF)
val CatServerColor = Color(0xFF38BDF8)
val CatWebsiteColor = Color(0xFF00E5FF)
val CatToolsColor = Color(0xFF818CF8)
val CatPersonalColor = Color(0xFF34D399)
val CatOtherColor = Color(0xFF94A3B8)
