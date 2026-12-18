// This file is part of HyperGesture Fixed, derived from HyperGesture v2.4.0.
// Copyright (C) 2026 HyperGesture Fixed contributors.
// SPDX-License-Identifier: GPL-3.0-or-later
package com.rean.gesture.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.rean.gesture.R

@Composable
internal fun OverflowMenu(
    themeMode: Int = 0,
    onTheme: () -> Unit = {},
    onOpen: (Screen) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val themeLabel = when (themeMode) {
        1 -> stringResource(R.string.theme_mode_light)
        2 -> stringResource(R.string.theme_mode_dark)
        else -> stringResource(R.string.theme_mode_system)
    }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.label_more_options))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            MenuRow(R.string.section_setup, R.drawable.ic_setup) { expanded = false; onOpen(Screen.SETUP) }
            MenuRow(R.string.section_app_switch, R.drawable.ic_app_switch) { expanded = false; onOpen(Screen.APP_SWITCHING) }
            MenuRow(R.string.section_circle_to_search, R.drawable.ic_search_circle) { expanded = false; onOpen(Screen.CIRCLE_TO_SEARCH) }
            MenuRow(R.string.section_updates, R.drawable.ic_update) { expanded = false; onOpen(Screen.UPDATES) }
            MenuRow(R.string.section_gestures, R.drawable.ic_tune) { expanded = false; onOpen(Screen.GESTURE_SETTINGS) }
            MenuRow(R.string.section_excluded_apps, R.drawable.ic_block) { expanded = false; onOpen(Screen.EXCLUDED_APPS) }
            MenuRow(R.string.section_service_off_apps, R.drawable.ic_power_off) { expanded = false; onOpen(Screen.SERVICE_OFF_APPS) }
            MenuRow(R.string.section_troubleshooting, R.drawable.ic_help) { expanded = false; onOpen(Screen.TROUBLESHOOTING) }
            HorizontalDivider(modifier = Modifier.size(width = 180.dp, height = 1.dp))
            DropdownMenuItem(
                text = { Text("${stringResource(R.string.section_theme)}: $themeLabel") },
                leadingIcon = {
                    Icon(
                        painterResource(R.drawable.ic_palette),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                },
                onClick = { expanded = false; onTheme() },
            )
            MenuRow(R.string.section_about, R.drawable.ic_info) { expanded = false; onOpen(Screen.ABOUT) }
        }
    }
}

@Composable
private fun MenuRow(
    titleRes: Int,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(stringResource(titleRes)) },
        leadingIcon = {
            Icon(
                painterResource(iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        },
        onClick = onClick,
    )
}
