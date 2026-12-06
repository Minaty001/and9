package com.jarvis.assistant.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * JARVIS design tokens.
 *
 * Direction: AI-native voice interface + restrained HUD accent, OLED-first.
 * Rules: dark-only, one accent (cyan), semantic tokens, text contrast >= 4.5:1.
 */

// Brand / accent
val JarvisCyan = Color(0xFF22D3EE)
val JarvisBlue = Color(0xFF38BDF8)
val JarvisGreen = Color(0xFF34D399)
val JarvisAmber = Color(0xFFFBBF24)
val JarvisRed = Color(0xFFF87171)

// Surfaces (OLED-first)
val JarvisDark = Color(0xFF04070D)
val JarvisBg = Color(0xFF04070D)
val JarvisSurface = Color(0xFF08111B)
val JarvisCard = Color(0xFF0C1824)
val JarvisSurfaceElevated = Color(0xFF122234)
val JarvisOutline = Color(0xFF1D3346)
val JarvisOutlineStrong = Color(0xFF2B4A63)

// Text
val JarvisTextPrimary = Color(0xFFE8F1F8)
val JarvisTextSecondary = Color(0xFFA3B7C9)
val JarvisTextMuted = Color(0xFF6F8497)

// Effects
val JarvisGlow = Color(0x3322D3EE)
val JarvisGlowGreen = Color(0x3334D399)

// Status aliases
val JarvisSuccess = JarvisGreen
val JarvisWarning = JarvisAmber
val JarvisDanger = JarvisRed
