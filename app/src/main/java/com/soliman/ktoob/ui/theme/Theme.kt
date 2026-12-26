package com.soliman.ktoob.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.soliman.ktoob.R

val Cairo = FontFamily(
    Font(R.font.cairo, FontWeight.Light),
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Medium),
    Font(R.font.cairo, FontWeight.SemiBold),
    Font(R.font.cairo, FontWeight.Bold),
    Font(R.font.cairo, FontWeight.ExtraBold),
)

val Amiri = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold),
)

data class KtoobColors(
    val bg: Color,
    val bgAlt: Color,
    val text: Color,
    val muted: Color,
    val yellow: Color,
    val onYellow: Color,
    val glassTop: Color,
    val glassBottom: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val glassBorder: Color,
    val hairline: Color,
    val glowA: Color,
    val glowB: Color,
    val isDark: Boolean,
)

val LightKtoob = KtoobColors(
    bg = Color(0xFFF6F3EA),
    bgAlt = Color(0xFFFFFDF6),
    text = Color(0xFF14110B),
    muted = Color(0xFF6F685A),
    yellow = Color(0xFFFFC531),
    onYellow = Color(0xFF1B1505),
    glassTop = Color(0xE6FFFFFF),
    glassBottom = Color(0x8CFFFFFF),
    cardTop = Color(0xFFFFFFFF),
    cardBottom = Color(0xFFFAF5E9),
    glassBorder = Color(0xB3FFFFFF),
    hairline = Color(0x14000000),
    glowA = Color(0x2BFFC531),
    glowB = Color(0x16FFE7A3),
    isDark = false,
)

val DarkKtoob = KtoobColors(
    bg = Color(0xFF09090B),
    bgAlt = Color(0xFF121216),
    text = Color(0xFFF7F3E8),
    muted = Color(0xFF9C958A),
    yellow = Color(0xFFFFD24A),
    onYellow = Color(0xFF181300),
    glassTop = Color(0x1FFFFFFF),
    glassBottom = Color(0x0AFFFFFF),
    cardTop = Color(0xFF1B1B21),
    cardBottom = Color(0xFF101015),
    glassBorder = Color(0x2BFFFFFF),
    hairline = Color(0x1FFFFFFF),
    glowA = Color(0x2EFFC531),
    glowB = Color(0x146B4E00),
    isDark = true,
)

val LocalKtoobColors = staticCompositionLocalOf { LightKtoob }

object KtoobPalette {
    val colors: KtoobColors
        @Composable get() = LocalKtoobColors.current
}

private val KtoobTypography = Typography(
    displayLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.ExtraBold, fontSize = 40.sp, lineHeight = 48.sp),
    displaySmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 38.sp),
    headlineMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp),
    headlineSmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp),
    bodyLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp),
)

@Composable
fun KtoobTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val c = if (darkTheme) DarkKtoob else LightKtoob
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = c.yellow, onPrimary = c.onYellow,
            background = c.bg, onBackground = c.text,
            surface = c.bgAlt, onSurface = c.text,
        )
    } else {
        lightColorScheme(
            primary = c.yellow, onPrimary = c.onYellow,
            background = c.bg, onBackground = c.text,
            surface = c.bgAlt, onSurface = c.text,
        )
    }
    CompositionLocalProvider(LocalKtoobColors provides c) {
        MaterialTheme(colorScheme = scheme, typography = KtoobTypography, content = content)
    }
}
