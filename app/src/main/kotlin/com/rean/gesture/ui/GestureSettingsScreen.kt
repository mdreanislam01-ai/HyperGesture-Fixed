// Copyright (C) 2026  Henrique Almeida <me@h3nc4.com>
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

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.rean.gesture.R
import com.rean.gesture.gesture.GestureConfiguration
import com.rean.gesture.gesture.SettingsLimits
import com.rean.gesture.gesture.SidePosition
import com.rean.gesture.gesture.toFloatRange
import com.rean.gesture.settings.SettingsBackup
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
internal fun GestureSettingsScreen(model: AppModel) {
    val configuration = model.configuration
    SectionHeader(stringResource(R.string.gestures_title))
    SettingsGroup {
        CheatSheet(configuration)
    }

    SectionHeader(stringResource(R.string.section_keyboard))
    SettingsGroup {
        ToggleRow(
            label = stringResource(R.string.label_bottom_yields_to_keyboard),
            checked = configuration.bottomYieldsToKeyboard,
            supporting = stringResource(R.string.label_bottom_yields_to_keyboard_body),
            tag = TestTags.SWITCH_BOTTOM_YIELDS_TO_KEYBOARD,
            icon = R.drawable.ic_keyboard,
        ) { updated -> model.update { it.copy(bottomYieldsToKeyboard = updated) } }
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.label_sides_yield_to_keyboard),
            checked = configuration.sidesYieldToKeyboard,
            supporting = stringResource(R.string.label_sides_yield_to_keyboard_body),
            tag = TestTags.SWITCH_SIDES_YIELD_TO_KEYBOARD,
            icon = R.drawable.ic_keyboard,
        ) { updated -> model.update { it.copy(sidesYieldToKeyboard = updated) } }
    }

    SectionHeader(stringResource(R.string.section_edges))
    SettingsGroup {
        ThresholdSlider(
            label = stringResource(R.string.label_edge_width),
            value = configuration.edgeWidthDp,
            range = SettingsLimits.EDGE_WIDTH_DP,
            formatter = { stringResource(R.string.value_dp, it) },
        ) { updated -> model.update { it.copy(edgeWidthDp = updated) } }
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.label_left_edge_back),
            checked = configuration.leftEdgeBackEnabled,
            icon = R.drawable.ic_nav_bar,
        ) { updated -> model.update { it.copy(leftEdgeBackEnabled = updated) } }
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.label_right_edge_back),
            checked = configuration.rightEdgeBackEnabled,
            icon = R.drawable.ic_nav_bar,
        ) { updated -> model.update { it.copy(rightEdgeBackEnabled = updated) } }
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.label_bottom_edge),
            checked = configuration.bottomGestureEnabled,
            tag = TestTags.SWITCH_BOTTOM_EDGE,
            icon = R.drawable.ic_nav_bar,
        ) { updated -> model.update { it.copy(bottomGestureEnabled = updated) } }
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.label_landscape_confirm),
            checked = configuration.landscapeConfirmEnabled,
            supporting = stringResource(R.string.label_landscape_confirm_body),
            tag = TestTags.SWITCH_LANDSCAPE_CONFIRM,
            icon = R.drawable.ic_shield_lock,
        ) { updated -> model.update { it.copy(landscapeConfirmEnabled = updated) } }
        GroupDivider()
        ToggleRow(
            label = stringResource(R.string.label_pause_in_landscape),
            checked = configuration.pauseInLandscape,
            supporting = stringResource(R.string.label_pause_in_landscape_body),
            tag = TestTags.SWITCH_PAUSE_IN_LANDSCAPE,
            icon = R.drawable.ic_pause_circle,
        ) { updated -> model.update { it.copy(pauseInLandscape = updated) } }
    }

    SectionHeader(stringResource(R.string.section_side_position))
    SettingsGroup {
        SidePosition.entries.forEachIndexed { index, position ->
            if (index > 0) GroupDivider()
            ChoiceRow(
                label = stringResource(sidePositionLabel(position)),
                selected = configuration.sidePosition == position,
            ) { model.update { it.copy(sidePosition = position) } }
        }
    }

    SectionHeader(stringResource(R.string.section_distance_and_timing))
    SettingsGroup {
        ThresholdSlider(
            label = stringResource(R.string.label_side_distance),
            value = configuration.sideMinimumSwipeDistanceDp,
            range = SettingsLimits.SIDE_DISTANCE_DP,
            formatter = { stringResource(R.string.value_dp, it) },
        ) { updated -> model.update { it.copy(sideMinimumSwipeDistanceDp = updated) } }
        GroupDivider()
        ThresholdSlider(
            label = stringResource(R.string.label_bottom_distance),
            value = configuration.bottomMinimumSwipeDistanceDp,
            range = SettingsLimits.BOTTOM_DISTANCE_DP,
            formatter = { stringResource(R.string.value_dp, it) },
        ) { updated -> model.update { it.copy(bottomMinimumSwipeDistanceDp = updated) } }
        GroupDivider()
        ThresholdSlider(
            label = stringResource(R.string.label_recents_hold),
            value = configuration.recentsHoldMs.toFloat(),
            range = SettingsLimits.RECENTS_HOLD_MS.toFloatRange(),
            formatter = { stringResource(R.string.value_ms, it) },
        ) { updated -> model.update { it.copy(recentsHoldMs = updated.toLong()) } }
        GroupDivider()
        ThresholdSlider(
            label = stringResource(R.string.label_maximum_duration),
            value = configuration.maximumArmDurationMs.toFloat(),
            range = SettingsLimits.MAX_ARM_DURATION_MS.toFloatRange(),
            formatter = { stringResource(R.string.value_ms, it) },
        ) { updated -> model.update { it.copy(maximumArmDurationMs = updated.toLong()) } }
    }

    SectionHeader(stringResource(R.string.section_feedback))
    SettingsGroup {
        ToggleRow(
            label = stringResource(R.string.label_haptics),
            checked = configuration.hapticFeedbackEnabled,
            icon = R.drawable.ic_haptics,
        ) { updated -> model.update { it.copy(hapticFeedbackEnabled = updated) } }
    }

    val resetMessage = stringResource(R.string.snackbar_reset)
    val undo = stringResource(R.string.action_undo)
    TextButton(
        onClick = { model.resetGestureSettings(resetMessage, undo) },
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(stringResource(R.string.action_reset_defaults))
    }

    SettingsBackupSection(model)
}

@Composable
private fun SettingsBackupSection(model: AppModel) {
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    val exporter = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(SettingsBackup.MIME_TYPE),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val saved = model.exportSettings(uri)
            model.announce(resources.getString(if (saved) R.string.backup_exported else R.string.backup_export_failed))
        }
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ignored = model.importSettings(uri)
            model.announce(
                when (ignored) {
                    null -> resources.getString(R.string.backup_import_invalid)
                    0 -> resources.getString(R.string.backup_imported)
                    else -> resources.getQuantityString(R.plurals.backup_imported_partial, ignored, ignored)
                },
            )
        }
    }
    SectionHeader(stringResource(R.string.section_backup))
    SettingsGroup {
        InfoRow(
            title = stringResource(R.string.section_backup),
            icon = R.drawable.ic_backup,
            actions = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { exporter.launch(SettingsBackup.FILE_NAME) }) {
                        Text(stringResource(R.string.action_backup_export))
                    }
                    OutlinedButton(onClick = { importer.launch(arrayOf(SettingsBackup.MIME_TYPE, "application/octet-stream")) }) {
                        Text(stringResource(R.string.action_backup_import))
                    }
                }
            },
        )
    }
}

private fun sidePositionLabel(position: SidePosition): Int = when (position) {
    SidePosition.Top -> R.string.side_position_top
    SidePosition.Center -> R.string.side_position_middle
    SidePosition.Bottom -> R.string.side_position_bottom
}

/** Only the gestures this configuration has, so a turned-off one is not advertised. */
@Composable
private fun CheatSheet(configuration: GestureConfiguration) {
    val back = when {
        configuration.leftEdgeBackEnabled && configuration.rightEdgeBackEnabled -> R.string.gesture_back_how
        configuration.leftEdgeBackEnabled -> R.string.gesture_back_left_how
        configuration.rightEdgeBackEnabled -> R.string.gesture_back_right_how
        else -> null
    }
    val items = buildList {
        back?.let { add(Triple(R.string.gesture_back_name, it, R.drawable.ic_nav_bar)) }
        if (configuration.bottomGestureEnabled) {
            add(Triple(R.string.gesture_home_recents_name, R.string.gesture_home_recents_how, R.drawable.ic_nav_bar))
        }
        if (configuration.bottomGestureEnabled && configuration.appSwitchEnabled) {
            add(Triple(R.string.gesture_switch_apps_name, R.string.gesture_switch_apps_how, R.drawable.ic_app_switch))
        }
        if (configuration.bottomGestureEnabled && configuration.circleToSearchEnabled) {
            add(Triple(R.string.gesture_circle_to_search_name, R.string.gesture_circle_to_search_how, R.drawable.ic_search_circle))
        }
    }
    items.forEachIndexed { index, (name, how, icon) ->
        if (index > 0) GroupDivider()
        InfoRow(title = stringResource(name), supporting = stringResource(how), icon = icon)
    }
}

@Composable
internal fun gestureSettingsSummary(configuration: GestureConfiguration): String = stringResource(
    R.string.gesture_settings_summary,
    configuration.edgeWidthDp.roundToInt(),
    configuration.sideMinimumSwipeDistanceDp.roundToInt(),
    configuration.bottomMinimumSwipeDistanceDp.roundToInt(),
)
