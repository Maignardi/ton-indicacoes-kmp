package br.com.maignardi.indicacoes.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object TonColors {
    val GreenPrimary = Color(0xFF178246)
    val GreenBrand = Color(0xFF00A868)
    val GreenDark = Color(0xFF146C3A)
    val GreenContainer = Color(0xFFEAF7DF)
    val GreenBorder = Color(0xFF43B958)

    val Background = Color(0xFFF3F4F6)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceSubtle = Color(0xFFF1F2F4)
    val Border = Color(0xFFE8EAED)
    val IconMuted = Color(0xFFA2A9B4)
    val ChevronMuted = Color(0xFFC2C8D0)

    val TextPrimary = Color(0xFF1A1D1F)
    val TextSecondary = Color(0xFF6B7280)
    val TextMuted = Color(0xFF7B838E)

    val BadgeValidBg = Color(0xFFDFF5E3)
    val BadgeValidText = Color(0xFF1A7A42)

    val BadgePendingBg = Color(0xFFEFF1F4)
    val BadgePendingText = Color(0xFF2D333A)

    val BadgeReviewBg = Color(0xFFFBF0DA)
    val BadgeReviewText = Color(0xFF9A6300)

    val BadgeErrorBg = Color(0xFFFCE8E8)
    val BadgeErrorText = Color(0xFFC93232)
}

private val TonLightColorScheme = lightColorScheme(
    primary = TonColors.GreenBrand,
    onPrimary = Color.White,
    primaryContainer = TonColors.GreenContainer,
    onPrimaryContainer = TonColors.GreenDark,
    secondary = TonColors.TextPrimary,
    onSecondary = Color.White,
    background = TonColors.Background,
    onBackground = TonColors.TextPrimary,
    surface = TonColors.Surface,
    onSurface = TonColors.TextPrimary,
    surfaceVariant = TonColors.SurfaceSubtle,
    onSurfaceVariant = TonColors.TextSecondary,
    outline = TonColors.Border,
    error = TonColors.BadgeErrorText,
    errorContainer = TonColors.BadgeErrorBg,
)

private val TonTypography = Typography(
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold,
        color = TonColors.TextPrimary,
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        color = TonColors.TextPrimary,
    ),
    titleSmall = TextStyle(
        fontSize = 14.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.SemiBold,
        color = TonColors.TextPrimary,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
        color = TonColors.TextPrimary,
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal,
        color = TonColors.TextSecondary,
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = TonColors.TextPrimary,
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.4.sp,
        color = TonColors.TextSecondary,
    ),
)

@Composable
fun TonTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TonLightColorScheme,
        typography = TonTypography,
        content = content,
    )
}
