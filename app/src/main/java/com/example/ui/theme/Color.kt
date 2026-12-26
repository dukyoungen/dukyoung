package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Core Brand — Precision Logistics Blue & Navy Ink
val DispatchBlue = Color(0xFF1D4ED8)
val DispatchBlueDark = Color(0xFF1E40AF)
val DispatchBlueSoft = Color(0xFFDBEAFE)
val DispatchBlueBright = Color(0xFF60A5FA)

val NavyInk = Color(0xFF0F172A)
val SlateText = Color(0xFF334155)
val SlateMuted = Color(0xFF64748B)
val CanvasLight = Color(0xFFF3F5F9)
val SurfaceWhite = Color(0xFFFFFFFF)
val SurfaceAltLight = Color(0xFFF8FAFC)
val BorderLight = Color(0xFFE2E8F0)

val CanvasDark = Color(0xFF0B1220)
val SurfaceDark = Color(0xFF111A2C)
val SurfaceAltDark = Color(0xFF18243A)
val BorderDark = Color(0xFF26344D)
val TextDarkPrimary = Color(0xFFF1F5F9)
val TextDarkSecondary = Color(0xFF94A3B8)

// Semantic Status & Notice Colors
@Immutable
data class DispatchColors(
  val pendingBg: Color,
  val pendingFg: Color,
  val pendingDot: Color,
  val confirmedBg: Color,
  val confirmedFg: Color,
  val confirmedDot: Color,
  val completedBg: Color,
  val completedFg: Color,
  val completedDot: Color,
  val noteBg: Color,
  val noteFg: Color,
  val noteBorder: Color,
  val cardBorder: Color,
  val tableHeaderBg: Color,
  val tableStripeBg: Color,
  val danger: Color,
  val dangerSoft: Color,
  val originDot: Color,
  val destinationDot: Color,
)

val LightDispatchColors =
  DispatchColors(
    pendingBg = Color(0xFFE2E8F0),
    pendingFg = Color(0xFF334155),
    pendingDot = Color(0xFF64748B),
    confirmedBg = Color(0xFFDBEAFE),
    confirmedFg = Color(0xFF1D4ED8),
    confirmedDot = Color(0xFF2563EB),
    completedBg = Color(0xFFDCFCE7),
    completedFg = Color(0xFF15803D),
    completedDot = Color(0xFF16A34A),
    noteBg = Color(0xFFFFFBEB),
    noteFg = Color(0xFF92400E),
    noteBorder = Color(0xFFFDE68A),
    cardBorder = Color(0xFFE2E8F0),
    tableHeaderBg = Color(0xFFEEF2F8),
    tableStripeBg = Color(0xFFF8FAFC),
    danger = Color(0xFFDC2626),
    dangerSoft = Color(0xFFFEE2E2),
    originDot = Color(0xFF2563EB),
    destinationDot = Color(0xFF16A34A),
  )

val DarkDispatchColors =
  DispatchColors(
    pendingBg = Color(0xFF334155),
    pendingFg = Color(0xFFE2E8F0),
    pendingDot = Color(0xFF94A3B8),
    confirmedBg = Color(0xFF1E3A8A),
    confirmedFg = Color(0xFFBFDBFE),
    confirmedDot = Color(0xFF60A5FA),
    completedBg = Color(0xFF14532D),
    completedFg = Color(0xFFBBF7D0),
    completedDot = Color(0xFF4ADE80),
    noteBg = Color(0xFF362408),
    noteFg = Color(0xFFFCD34D),
    noteBorder = Color(0xFF78350F),
    cardBorder = Color(0xFF26344D),
    tableHeaderBg = Color(0xFF18243A),
    tableStripeBg = Color(0xFF131D30),
    danger = Color(0xFFF87171),
    dangerSoft = Color(0xFF450A0A),
    originDot = Color(0xFF60A5FA),
    destinationDot = Color(0xFF4ADE80),
  )

val LocalDispatchColors = staticCompositionLocalOf { LightDispatchColors }
