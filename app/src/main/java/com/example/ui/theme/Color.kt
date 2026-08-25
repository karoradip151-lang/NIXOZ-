package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Brand Accents
val NixoxViolet = Color(0xFF8B5CF6)
val NixoxCyan = Color(0xFF06B6D4)
val NixoxPink = Color(0xFFEC4899)
val NixoxIndigo = Color(0xFF6366F1)
val NixoxGreen = Color(0xFF10B981)
val NixoxAmber = Color(0xFFF59E0B)

// Dark Theme Surfaces
val DarkBackground = Color(0xFF0A0C13)
val DarkSurface = Color(0xFF121624)
val DarkSurfaceElevated = Color(0xFF1A1F33)
val DarkSurfaceBorder = Color(0xFF2B324E)
val DarkSurfaceHighlight = Color(0xFF252B44)

// Text Colors
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val TextTertiary = Color(0xFF64748B)

// Chat Bubbles
val BubbleUserStart = Color(0xFF8B5CF6)
val BubbleUserEnd = Color(0xFF6366F1)
val BubbleOther = Color(0xFF1E2338)

// Gradients
val NixoxGradientPrimary = Brush.linearGradient(
    listOf(NixoxViolet, NixoxCyan)
)

val NixoxGradientAccent = Brush.horizontalGradient(
    listOf(NixoxPink, NixoxViolet, NixoxCyan)
)

val NixoxStoryGradients = listOf(
    Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFFEC4899))),
    Brush.linearGradient(listOf(Color(0xFF06B6D4), Color(0xFF3B82F6))),
    Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFEF4444))),
    Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF06B6D4))),
    Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF8B5CF6))),
    Brush.linearGradient(listOf(Color(0xFFEC4899), Color(0xFFF43F5E)))
)

val AvatarColors = listOf(
    Color(0xFF8B5CF6),
    Color(0xFF06B6D4),
    Color(0xFFEC4899),
    Color(0xFF10B981),
    Color(0xFFF59E0B),
    Color(0xFF3B82F6),
    Color(0xFF6366F1),
    Color(0xFF14B8A6)
)
