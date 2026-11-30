package fr.angel.dynamicisland.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import fr.angel.dynamicisland.model.SETTINGS_KEY
import fr.angel.dynamicisland.model.STYLE
import fr.angel.dynamicisland.model.THEME
import fr.angel.dynamicisland.ui.theme.themes.BlackTheme
import fr.angel.dynamicisland.ui.theme.themes.QuinacridoneMagentaThemeDarkColors
import fr.angel.dynamicisland.ui.theme.themes.QuinacridoneMagentaThemeLightColors

val OrngIslandLightColors = lightColorScheme(
	primary = Color(0xFFE65100),
	onPrimary = Color(0xFFFFFFFF),
	primaryContainer = Color(0xFFFFE0B2),
	onPrimaryContainer = Color(0xFF3E1400),
	secondary = Color(0xFF8D4E2A),
	onSecondary = Color(0xFFFFFFFF),
	secondaryContainer = Color(0xFFFFDBCA),
	onSecondaryContainer = Color(0xFF331100),
	tertiary = Color(0xFF705D00),
	primaryFixed = Color(0xFFFFE0B2),
)

val OrngIslandDarkColors = darkColorScheme(
	primary = Color(0xFFFF9100),
	onPrimary = Color(0xFF3E1400),
	primaryContainer = Color(0xFF6B2A00),
	onPrimaryContainer = Color(0xFFFFE0B2),
	secondary = Color(0xFFFFB68F),
	onSecondary = Color(0xFF532203),
	secondaryContainer = Color(0xFF703716),
	onSecondaryContainer = Color(0xFFFFDBCA),
	tertiary = Color(0xFFE6C449),
)

class Theme {

	enum class ThemeStyle(
		val lightScheme: ColorScheme? = null,
		val darkScheme: ColorScheme? = null,
		val styleName: String,
		val previewColorLight: Color?,
		val previewColorDark: Color?
	) {
		OrngIsland(
			lightScheme = OrngIslandLightColors,
			darkScheme = OrngIslandDarkColors,
			styleName = "OrngIsland",
			previewColorLight = OrngIslandLightColors.primary,
			previewColorDark = OrngIslandDarkColors.primary
		),
		MaterialYou(
			styleName = "Material You",
			previewColorLight = null,
			previewColorDark = null
		),
		Black(
			darkScheme = BlackTheme,
			styleName = "Black & White",
			previewColorLight = Color.Black,
			previewColorDark = Color.White
		),
		QuinacridoneMagenta(
			lightScheme = QuinacridoneMagentaThemeLightColors,
			darkScheme = QuinacridoneMagentaThemeDarkColors,
			styleName = "Quinacridone Magenta",
			previewColorLight = QuinacridoneMagentaThemeLightColors.primary,
			previewColorDark = QuinacridoneMagentaThemeDarkColors.primary
		),
	}

	companion object {
		val instance = Theme()
	}

	var isDarkTheme by mutableStateOf(false)
	var themeStyle by mutableStateOf(ThemeStyle.OrngIsland)
	@Composable
	fun Init(
		isSystemInDarkTheme: Boolean = isSystemInDarkTheme(),
	) {
		val context = LocalContext.current
		val settingsPreferences = context.getSharedPreferences(SETTINGS_KEY, Context.MODE_PRIVATE)

		isDarkTheme = when (settingsPreferences.getString(THEME, "System")) {
			"System" -> { isSystemInDarkTheme }
			"Dark" -> { true }
			"Light" -> { false }
			else -> { isSystemInDarkTheme }
		}

		themeStyle = when (settingsPreferences.getString(STYLE, "OrngIsland")) {
			ThemeStyle.OrngIsland.name -> { ThemeStyle.OrngIsland }
			ThemeStyle.MaterialYou.name -> { ThemeStyle.MaterialYou }
			ThemeStyle.Black.name -> { ThemeStyle.Black }
			ThemeStyle.QuinacridoneMagenta.name -> { ThemeStyle.QuinacridoneMagenta }
			else -> { ThemeStyle.OrngIsland }
		}
	}
}

@Composable
fun DynamicIslandTheme(
	darkTheme: Boolean = isSystemInDarkTheme(),
	style: Theme.ThemeStyle = Theme.instance.themeStyle,
	content: @Composable () -> Unit
) {
	val context = LocalContext.current
	val systemUiController = rememberSystemUiController()

	SideEffect {
		systemUiController.setSystemBarsColor(
			color = Color.Transparent,
			darkIcons = when(style) {
				Theme.ThemeStyle.MaterialYou -> {
					!darkTheme
				}
				else -> {
					if (darkTheme) {
						style.darkScheme == null
					} else {
						style.lightScheme != null
					}
				}
			}
		)
	}

	MaterialTheme(
		colorScheme = when(style) {
			Theme.ThemeStyle.MaterialYou -> {
				if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
			}
			else -> {
				if (darkTheme) {
					style.darkScheme ?: style.lightScheme ?: dynamicDarkColorScheme(context)
				} else {
					style.lightScheme ?: style.darkScheme ?: dynamicLightColorScheme(context)
				}
			}
		},
		typography = Typography,
		content = content
	)
}
