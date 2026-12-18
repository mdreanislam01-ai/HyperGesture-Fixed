// This file is part of HyperGesture Fixed, derived from HyperGesture v2.4.0.
// Copyright (C) 2026 HyperGesture Fixed contributors.
// SPDX-License-Identifier: GPL-3.0-or-later
package com.rean.gesture.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.rean.gesture.R

@Composable
internal fun OverflowMenu(onTheme: () -> Unit = {}, onOpen: (Screen) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    androidx.compose.foundation.layout.Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.label_more_options))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text(stringResource(R.string.section_setup)) }, leadingIcon = { Text("✓") }, onClick = { expanded = false; onOpen(Screen.SETUP) })
            DropdownMenuItem(text = { Text(stringResource(R.string.section_app_switch)) }, leadingIcon = { Text("⇄") }, onClick = { expanded = false; onOpen(Screen.APP_SWITCHING) })
            DropdownMenuItem(text = { Text(stringResource(R.string.section_circle_to_search)) }, leadingIcon = { Text("⌕") }, onClick = { expanded = false; onOpen(Screen.CIRCLE_TO_SEARCH) })
            DropdownMenuItem(text = { Text(stringResource(R.string.section_updates)) }, leadingIcon = { Text("↻") }, onClick = { expanded = false; onOpen(Screen.UPDATES) })
            DropdownMenuItem(text = { Text(stringResource(R.string.section_gestures)) }, leadingIcon = { Text("⚙") }, onClick = { expanded = false; onOpen(Screen.GESTURE_SETTINGS) })
            DropdownMenuItem(text = { Text(stringResource(R.string.section_excluded_apps)) }, leadingIcon = { Text("⊘") }, onClick = { expanded = false; onOpen(Screen.EXCLUDED_APPS) })
            DropdownMenuItem(text = { Text(stringResource(R.string.section_service_off_apps)) }, leadingIcon = { Text("⏻") }, onClick = { expanded = false; onOpen(Screen.SERVICE_OFF_APPS) })
            DropdownMenuItem(text = { Text(stringResource(R.string.section_troubleshooting)) }, leadingIcon = { Text("?") }, onClick = { expanded = false; onOpen(Screen.TROUBLESHOOTING) })
            DropdownMenuItem(text = { Text(stringResource(R.string.section_theme)) }, leadingIcon = { Text("◐") }, onClick = { expanded = false; onTheme() })
            DropdownMenuItem(text = { Text(stringResource(R.string.section_about)) }, leadingIcon = { Text("ⓘ") }, onClick = { expanded = false; onOpen(Screen.ABOUT) })
        }
    }
}
