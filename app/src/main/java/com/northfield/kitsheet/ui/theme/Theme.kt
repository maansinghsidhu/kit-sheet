package com.northfield.kitsheet.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val KitSheetDarkScheme = darkColorScheme(
    primary = SafetyYellow,
    onPrimary = SafetyYellowInk,
    primaryContainer = SafetyYellowContainerDark,
    onPrimaryContainer = SafetyYellowOnContainerDark,
    secondary = TimecodeBlueDark,
    onSecondary = SlateTextPrimaryDark,
    secondaryContainer = TimecodeBlueContainerDark,
    onSecondaryContainer = TimecodeBlueOnContainerDark,
    tertiary = VerifiedGreenDark,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = SlateTextPrimaryDark,
    surface = SlateDeckDark,
    onSurface = SlateTextPrimaryDark,
    surfaceVariant = NestedTrayDark,
    onSurfaceVariant = SlateTextMutedDark,
    outline = SlateBorderDark,
    error = RedlineAlertDark,
    onError = ObsidianBlack,
    errorContainer = RedlineContainerDark,
    onErrorContainer = RedlineOnContainerDark,
)

private val KitSheetLightScheme = lightColorScheme(
    primary = SafetyGoldTextLight,
    onPrimary = CaseCardLight,
    primaryContainer = SafetyYellow,
    onPrimaryContainer = SafetyYellowInk,
    secondary = TimecodeBlueLight,
    onSecondary = CaseCardLight,
    secondaryContainer = TimecodeBlueContainerLight,
    onSecondaryContainer = TimecodeBlueOnContainerLight,
    tertiary = VerifiedGreenLight,
    onTertiary = CaseCardLight,
    background = SlatePaperLight,
    onBackground = SlateTextPrimaryLight,
    surface = CaseCardLight,
    onSurface = SlateTextPrimaryLight,
    surfaceVariant = NestedTrayLight,
    onSurfaceVariant = SlateTextMutedLight,
    outline = SlateBorderLight,
    error = RedlineAlertLight,
    onError = CaseCardLight,
    errorContainer = RedlineContainerLight,
    onErrorContainer = RedlineOnContainerLight,
)

@Composable
fun KitSheetTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> KitSheetDarkScheme
        else -> KitSheetLightScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = KitSheetTypography,
        content = content,
    )
}
