package com.healthindia360.app.ui.theme

import androidx.compose.ui.graphics.Color

// Enterprise Dark Glass & Reflective Obsidian Palette
val ObsidianTop = Color(0xFF06080D)
val ObsidianBottom = Color(0xFF0B101B)
val ObsidianRadialGlow = Color(0x2606B6D4) // Subtle top-left cyan glow

val GlassCardTop = Color(0xE6111827)
val GlassCardBottom = Color(0xCC131C2E)
val GlassSurfaceElevated = Color(0xFF172033)

val RimHighlightTopLeft = Color(0x52FFFFFF)
val RimHighlightCyan = Color(0x6622D3EE)
val RimTransparent = Color(0x00000000)

// High-Contrast Typography
val TextPrimaryObsidian = Color(0xFFF8FAFC)
val TextSecondaryObsidian = Color(0xFF94A3B8)
val TextMutedObsidian = Color(0xFF64748B)

// Semantic Accents
val CyanAccent = Color(0xFF22D3EE)
val EmeraldAccent = Color(0xFF10B981)
val IndigoAccent = Color(0xFF6366F1)
val AmberAccent = Color(0xFFF59E0B)
val CoralAccent = Color(0xFFFB7185)
val CobaltAccent = Color(0xFF38BDF8)

// Backwards-compatible Light/Dark tokens required by Theme.kt
val PrimaryLight = EmeraldAccent
val OnPrimaryLight = Color(0xFF042F2E)
val PrimaryContainerLight = Color(0xFF0F2E28)
val OnPrimaryContainerLight = Color(0xFFA7F3D0)

val SecondaryLight = CobaltAccent
val OnSecondaryLight = Color(0xFF082F49)
val SecondaryContainerLight = Color(0xFF0F223A)
val OnSecondaryContainerLight = Color(0xFFBAE6FD)

val TertiaryLight = CoralAccent
val OnTertiaryLight = Color(0xFF4C0519)
val TertiaryContainerLight = Color(0xFF2D1622)
val OnTertiaryContainerLight = Color(0xFFFECDD3)

val SurfaceLight = ObsidianTop
val OnSurfaceLight = TextPrimaryObsidian
val SurfaceVariantLight = GlassSurfaceElevated
val OnSurfaceVariantLight = TextSecondaryObsidian
val SurfaceContainerLight = Color(0xFF0E1422)
val SurfaceContainerHighLight = Color(0xFF111827)
val SurfaceContainerHighestLight = Color(0xFF1A2438)
val OutlineLight = Color(0xFF334155)
val OutlineVariantLight = Color(0xFF1E293B)
val ErrorLight = Color(0xFFEF4444)
val OnErrorLight = Color(0xFFFFFFFF)

val PrimaryDark = EmeraldAccent
val OnPrimaryDark = OnPrimaryLight
val PrimaryContainerDark = PrimaryContainerLight
val OnPrimaryContainerDark = OnPrimaryContainerLight
val SecondaryDark = CobaltAccent
val OnSecondaryDark = OnSecondaryLight
val SecondaryContainerDark = SecondaryContainerLight
val OnSecondaryContainerDark = OnSecondaryContainerLight
val TertiaryDark = CoralAccent
val OnTertiaryDark = OnTertiaryLight
val TertiaryContainerDark = TertiaryContainerLight
val OnTertiaryContainerDark = OnTertiaryContainerLight
val SurfaceDark = SurfaceLight
val OnSurfaceDark = OnSurfaceLight
val SurfaceVariantDark = SurfaceVariantLight
val OnSurfaceVariantDark = OnSurfaceVariantLight
val SurfaceContainerDark = SurfaceContainerLight
val SurfaceContainerHighDark = SurfaceContainerHighLight
val SurfaceContainerHighestDark = SurfaceContainerHighestLight
val OutlineDark = OutlineLight
val OutlineVariantDark = OutlineVariantLight
val ErrorDark = ErrorLight
val OnErrorDark = OnErrorLight

val EmeraldAccentLight = EmeraldAccent
val CoralAccentLight = CoralAccent
val CobaltAccentLight = CobaltAccent
val EmeraldAccentDark = EmeraldAccent
val CoralAccentDark = CoralAccent
val CobaltAccentDark = CobaltAccent
