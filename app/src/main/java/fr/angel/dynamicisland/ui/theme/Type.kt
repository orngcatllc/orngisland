package fr.angel.dynamicisland.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import fr.angel.dynamicisland.R

val OrngFontFamily = FontFamily(
    Font(R.font.orngfont)
)

private val defaultTypography = Typography()

val Typography = Typography(
    displayLarge = defaultTypography.displayLarge.copy(fontFamily = OrngFontFamily),
    displayMedium = defaultTypography.displayMedium.copy(fontFamily = OrngFontFamily),
    displaySmall = defaultTypography.displaySmall.copy(fontFamily = OrngFontFamily),
    headlineLarge = defaultTypography.headlineLarge.copy(fontFamily = OrngFontFamily),
    headlineMedium = defaultTypography.headlineMedium.copy(fontFamily = OrngFontFamily),
    headlineSmall = defaultTypography.headlineSmall.copy(fontFamily = OrngFontFamily),
    titleLarge = defaultTypography.titleLarge.copy(fontFamily = OrngFontFamily),
    titleMedium = defaultTypography.titleMedium.copy(fontFamily = OrngFontFamily),
    titleSmall = defaultTypography.titleSmall.copy(fontFamily = OrngFontFamily),
    bodyLarge = defaultTypography.bodyLarge.copy(fontFamily = OrngFontFamily),
    bodyMedium = defaultTypography.bodyMedium.copy(fontFamily = OrngFontFamily),
    bodySmall = defaultTypography.bodySmall.copy(fontFamily = OrngFontFamily),
    labelLarge = defaultTypography.labelLarge.copy(fontFamily = OrngFontFamily),
    labelMedium = defaultTypography.labelMedium.copy(fontFamily = OrngFontFamily),
    labelSmall = defaultTypography.labelSmall.copy(fontFamily = OrngFontFamily)
)
