package com.nubix.app.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Dark = darkColorScheme(
    background = Color(0xFF090B12), surface = Color(0xFF121625), surfaceVariant = Color(0xFF191F30),
    primary = Color(0xFF7967FF), secondary = Color(0xFF42C8D9), onBackground = Color.White,
    onSurface = Color.White, onSurfaceVariant = Color(0xFF9BA3B7), outline = Color(0x1AFFFFFF))
private val Light = lightColorScheme(
    background = Color(0xFFF6F7FC), surface = Color.White, surfaceVariant = Color(0xFFEDEFF9),
    primary = Color(0xFF6955ED), secondary = Color(0xFF28AFC1), onBackground = Color(0xFF171827),
    onSurface = Color(0xFF171827), onSurfaceVariant = Color(0xFF6B7287), outline = Color(0x14000000))

private val Type = Typography(
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 26.sp, letterSpacing = (-0.5).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyMedium = TextStyle(fontSize = 14.sp), bodySmall = TextStyle(fontSize = 12.sp),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.4.sp))

private val Shapes = Shapes(small = RoundedCornerShape(14.dp), medium = RoundedCornerShape(18.dp), large = RoundedCornerShape(24.dp))

@Composable
fun NubixTheme(dark: Boolean, content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (dark) Dark else Light, typography = Type, shapes = Shapes, content = content)
