// Copyright (C) 2026  Henrique Almeida <me@h3nc4.com>
// Copyright (C) 2026  Victor Eduardo (@victoresidoro)
//
// This file is part of HyperGesture.
//
// This program is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by
// the Free Software Foundation, either version 3 of the License, or
// (at your option) any later version.
//
// This program is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program.  If not, see <https://www.gnu.org/licenses/>.

package com.rean.gesture.ui

import android.app.Activity
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rean.gesture.R
import com.rean.gesture.language.AppLanguage
import com.rean.gesture.ui.theme.HyperGestureTheme
import com.rean.gesture.update.UpdateViewModel

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Android 15 draws edge to edge anyway, and without this the status bar keeps white
        // icons on the light theme, so the clock and battery vanish.
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val opening = if (intent.getBooleanExtra(EXTRA_OPEN_UPDATES, false)) Screen.UPDATES else null
        val themePrefs = getSharedPreferences("theme", Context.MODE_PRIVATE)
        setContent {
            var themeMode by rememberSaveable { mutableIntStateOf(themePrefs.getInt("mode", 0)) }
            val dark = when (themeMode) {
                1 -> false
                2 -> true
                else -> isSystemInDarkTheme()
            }
            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val window = (view.context as? Activity)?.window ?: return@SideEffect
                    WindowCompat.getInsetsController(window, view).apply {
                        isAppearanceLightStatusBars = !dark
                        isAppearanceLightNavigationBars = !dark
                    }
                }
            }
            HyperGestureTheme(darkTheme = dark) {
                HyperGestureApp(opening = opening, themeMode = themeMode, dark = dark) {
                    themeMode = (themeMode + 1) % 3
                    themePrefs.edit().putInt("mode", themeMode).apply()
                }
            }
        }
    }

    companion object {
        const val EXTRA_OPEN_UPDATES = "com.rean.gesture.OPEN_UPDATES"
    }
}

/** Every screen sits one level under home, so a list of them is the whole back stack. */
internal enum class Screen(@param:StringRes val title: Int) {
    HOME(R.string.app_name),
    SETUP(R.string.section_setup),
    APP_SWITCHING(R.string.section_app_switch),
    CIRCLE_TO_SEARCH(R.string.section_circle_to_search),
    UPDATES(R.string.section_updates),
    GESTURE_SETTINGS(R.string.section_gestures),
    EXCLUDED_APPS(R.string.section_excluded_apps),
    SERVICE_OFF_APPS(R.string.section_service_off_apps),
    TROUBLESHOOTING(R.string.section_troubleshooting),
    ABOUT(R.string.section_about),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HyperGestureApp(
    opening: Screen?,
    themeMode: Int = 0,
    dark: Boolean = false,
    onTheme: () -> Unit = {},
) {
    val model = rememberAppModel()
    // Held here rather than in Updates. The daily check runs on app open and home reads its result.
    val updates: UpdateViewModel = viewModel()
    LifecycleResumeEffect(updates) {
        updates.onResume()
        onPauseOrDispose {}
    }
    var stack by rememberSaveable(stateSaver = BackStackSaver) { mutableStateOf(listOfNotNull(Screen.HOME, opening)) }
    val screen = stack.last()
    val back = { stack = stack.dropLast(1) }
    BackHandler(enabled = stack.size > 1, onBack = back)

    // Test tags become resource ids, so the e2e suites select rows without matching text.
    Scaffold(
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        topBar = {
            // The bar takes the screen background, matching the list below it.
            TopAppBar(
                title = {
                    if (screen == Screen.HOME) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (dark) Color(0xFFF3F6FB) else Color.White,
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                ),
                                shadowElevation = 2.dp,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_logo),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize().padding(6.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(screen.title),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = stringResource(R.string.app_tagline),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    } else {
                        Text(
                            text = stringResource(screen.title),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
                actions = {
                    if (screen == Screen.HOME) {
                        LanguageButton()
                        OverflowMenu(themeMode = themeMode, onTheme = onTheme) { target ->
                            stack = stack.opening(target)
                        }
                    }
                },
                navigationIcon = {
                    if (screen != Screen.HOME) {
                        IconButton(onClick = back, modifier = Modifier.testTag(TestTags.NAV_BACK)) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.action_navigate_up),
                            )
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(model.snackbar) },
    ) { padding ->
        // Keyed by screen. Each one opens at its top rather than at the previous scroll.
        key(screen) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
            ) {
                when (screen) {
                    Screen.HOME -> HomeScreen(model, updates) { stack = stack.opening(it) }
                    Screen.SETUP -> SetupScreen(model)
                    Screen.APP_SWITCHING -> AppSwitchingScreen(model)
                    Screen.CIRCLE_TO_SEARCH -> CircleToSearchScreen(model)
                    Screen.UPDATES -> UpdatesScreen(updates)
                    Screen.GESTURE_SETTINGS -> GestureSettingsScreen(model)
                    Screen.EXCLUDED_APPS -> ExcludedAppsScreen(model)
                    Screen.SERVICE_OFF_APPS -> ServiceOffAppsScreen(model)
                    Screen.TROUBLESHOOTING -> TroubleshootingScreen(model)
                    Screen.ABOUT -> AboutScreen(model)
                }
            }
        }
    }
}
