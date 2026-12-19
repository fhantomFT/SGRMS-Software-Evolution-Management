package com.example.grademanager.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SGRMSColorScheme = lightColorScheme(

    // Primary
    primary = PrimaryNavy,
    onPrimary = SurfaceWhite,
    primaryContainer = PrimaryNavyContainer,
    onPrimaryContainer = TextPrimary,

    // Secondary
    secondary = SecondaryGold,
    onSecondary = SurfaceWhite,
    secondaryContainer = SecondaryGoldContainer,
    onSecondaryContainer = TextPrimary,

    // Background
    background = BackgroundGray,
    onBackground = TextPrimary,

    // Surface
    surface = SurfaceWhite,
    onSurface = TextPrimary,

    // Error
    error = ErrorRed,
    onError = SurfaceWhite,

    // Surface Variants
    surfaceVariant = BackgroundGray,
    onSurfaceVariant = TextSecondary,

    outline = DividerColor
)

@Composable
fun SchoolGradeRecordManagementSystemTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SGRMSColorScheme,
        typography = Typography,
        content = content
    )
}