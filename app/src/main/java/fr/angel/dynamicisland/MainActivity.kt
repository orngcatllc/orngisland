package fr.angel.dynamicisland

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.core.view.WindowCompat
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import fr.angel.dynamicisland.model.SETTINGS_KEY
import fr.angel.dynamicisland.model.SETTINGS_THEME_INVERTED
import fr.angel.dynamicisland.model.THEME_INVERTED
import fr.angel.dynamicisland.navigation.*
import fr.angel.dynamicisland.plugins.ExportedPlugins
import fr.angel.dynamicisland.island.IslandSettings
import fr.angel.dynamicisland.model.DISCLOSURE_ACCEPTED
import fr.angel.dynamicisland.ui.settings.settings
import fr.angel.dynamicisland.ui.theme.DynamicIslandTheme
import fr.angel.dynamicisland.ui.theme.Theme

class MainActivity : ComponentActivity() {

	private lateinit var settingsPreferences: SharedPreferences

	companion object {
		lateinit var instance: MainActivity
	}

	var actions = mutableStateListOf<@Composable () -> Unit>()

	@OptIn(ExperimentalMaterial3Api::class)
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		instance = this

		settingsPreferences = getSharedPreferences(SETTINGS_KEY, Context.MODE_PRIVATE)

		WindowCompat.setDecorFitsSystemWindows(window, false)

		// Invert theme in app
		settingsPreferences.edit().putBoolean(THEME_INVERTED, true).apply()
		sendBroadcast(Intent(SETTINGS_THEME_INVERTED))

		setContent {
			// Setup plugins
			ExportedPlugins.setupPermissions(LocalContext.current)

			// Init
			Theme.instance.Init()
			IslandSettings.instance.loadSettings(this)

			val disclosureAccepted by remember { mutableStateOf(settingsPreferences.getBoolean(
				DISCLOSURE_ACCEPTED, false)
			) }

			if (!disclosureAccepted) {
				startActivity(Intent(this, DisclosureActivity::class.java))
				finish()
			}

			val orangeAppGradient = Brush.verticalGradient(
				colors = listOf(
					Color(0xFFFF6D00).copy(alpha = 0.28f),
					Color(0xFFFF9E40).copy(alpha = 0.12f),
					Color.Transparent
				)
			)

			DynamicIslandTheme(
				darkTheme = Theme.instance.isDarkTheme,
			) {
				Surface(
					modifier = Modifier.fillMaxSize(),
					color = MaterialTheme.colorScheme.background
				) {
					Box(
						modifier = Modifier
							.fillMaxSize()
							.background(orangeAppGradient)
					) {
						// Navigation
						val settingsRoutes = settings.map { (it as IslandDestination).route }

						val navController = rememberNavController()
						val currentBackStack by navController.currentBackStackEntryAsState()
						val currentDestination = currentBackStack?.destination
						val currentScreen : IslandDestination =
							bottomDestinations.find { it.route == currentDestination?.route } ?:
							(settings.find { (it as IslandDestination).route == currentDestination?.route }
								?: if (currentDestination?.route == IslandPluginSettings.routeWithArgs) IslandPluginSettings else IslandHome
									) as IslandDestination

						// Top app bar
						val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

						LaunchedEffect(currentScreen) {
							actions.clear()
						}
						Scaffold(
							containerColor = Color.Transparent,
							modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
							topBar = {
								CenterAlignedTopAppBar(
									colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
										containerColor = Color.Transparent,
										scrolledContainerColor = Color(0xFFFF6D00).copy(alpha = 0.15f)
									),
									title = {
										Crossfade(
											targetState = currentScreen,
										) { screen ->
											Text(
												text = if (screen == IslandHome) {
													stringResource(id = R.string.app_name)
												} else {
													screen.title
												},
												textAlign = TextAlign.Center,
												modifier = Modifier
													.fillMaxWidth()
											)
										}
									},
									navigationIcon = {
										if (
											currentDestination?.route in settingsRoutes
											|| currentDestination?.route == IslandPluginSettings.routeWithArgs
										) {
											IconButton(onClick = { navController.popBackStack() }) {
												Icon(
													imageVector = Icons.Default.ArrowBack,
													contentDescription = "Back"
												)
											}
										}
									},
									actions = {
										actions.forEach { it() }
									},
									scrollBehavior = scrollBehavior
								)
							},
							bottomBar = {
								NavigationBar(
									containerColor = Color(0xFFFF6D00).copy(alpha = 0.10f)
								) {
									for (destination in bottomDestinations) {
										NavigationBarItem(
											icon = { Icon(destination.icon, contentDescription = null) },
											label = { Text(destination.title) },
											selected = currentScreen == destination
													|| (destination == fr.angel.dynamicisland.navigation.IslandSettings && settings.contains(currentScreen))
													|| (destination == IslandPlugins && currentScreen == IslandPluginSettings),
											onClick = {
												navController.navigateSingleTopTo(destination.route)
											}
										)
									}
								}
							},
						) {
							IslandNavHost(
								modifier = Modifier
									.padding(it)
									.fillMaxSize(),
								navController = navController
							)
						}
					}
				}
			}
		}
	}

	override fun onDestroy() {
		super.onDestroy()
		settingsPreferences.edit().putBoolean(THEME_INVERTED, false).apply()
		sendBroadcast(Intent(SETTINGS_THEME_INVERTED))
	}

	override fun onStop() {
		super.onStop()
		settingsPreferences.edit().putBoolean(THEME_INVERTED, false).apply()
		sendBroadcast(Intent(SETTINGS_THEME_INVERTED))
	}

	override fun onPause() {
		super.onPause()
		settingsPreferences.edit().putBoolean(THEME_INVERTED, false).apply()
		sendBroadcast(Intent(SETTINGS_THEME_INVERTED))
	}

	override fun onResume() {
		super.onResume()
		settingsPreferences.edit().putBoolean(THEME_INVERTED, true).apply()
		sendBroadcast(Intent(SETTINGS_THEME_INVERTED))
	}
}
