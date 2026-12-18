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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.rean.gesture.R
import com.rean.gesture.update.UpdateViewModel

@Composable
internal fun HomeScreen(model: AppModel, updates: UpdateViewModel, onOpen: (Screen) -> Unit) {
    val updateState by updates.state.collectAsState()
    StatusBlock(model.status, model.configuration, model.pauseReasons)
    SetupGroup(model) { onOpen(Screen.SETUP) }

    SectionHeader(stringResource(R.string.section_features))
    SettingsGroup {
        SplitSwitchRow(
            title = stringResource(R.string.section_app_switch),
            supporting = appSwitchingSummary(model),
            checked = model.configuration.appSwitchEnabled,
            rowTag = TestTags.ROW_APP_SWITCHING,
            switchTag = TestTags.SWITCH_APP_SWITCH,
            icon = R.drawable.ic_app_switch,
            onOpen = { onOpen(Screen.APP_SWITCHING) },
        ) { on -> model.update { it.copy(appSwitchEnabled = on) } }
        GroupDivider()
        SplitSwitchRow(
            title = stringResource(R.string.section_circle_to_search),
            supporting = circleToSearchSummary(model),
            checked = model.configuration.circleToSearchEnabled,
            rowTag = TestTags.ROW_CIRCLE_TO_SEARCH,
            switchTag = TestTags.SWITCH_CIRCLE_TO_SEARCH,
            icon = R.drawable.ic_search_circle,
            onOpen = { onOpen(Screen.CIRCLE_TO_SEARCH) },
        ) { on -> model.update { it.copy(circleToSearchEnabled = on) } }
        GroupDivider()
        SplitSwitchRow(
            title = stringResource(R.string.section_updates),
            supporting = updatesSummary(updateState),
            checked = updateState.enabled,
            rowTag = TestTags.ROW_UPDATES,
            switchTag = TestTags.SWITCH_UPDATE_CHECK,
            icon = R.drawable.ic_update,
            onOpen = { onOpen(Screen.UPDATES) },
            onChange = updates::setEnabled,
        )
    }

    SectionHeader(stringResource(R.string.section_more))
    SettingsGroup {
        NavigationRow(
            title = stringResource(R.string.section_gestures),
            supporting = gestureSettingsSummary(model.configuration),
            tag = TestTags.ROW_GESTURE_SETTINGS,
            icon = R.drawable.ic_tune,
        ) { onOpen(Screen.GESTURE_SETTINGS) }
        GroupDivider()
        NavigationRow(
            title = stringResource(R.string.section_excluded_apps),
            supporting = excludedAppsSummary(model.excludedApps.size),
            tag = TestTags.ROW_EXCLUDED_APPS,
            icon = R.drawable.ic_block,
        ) { onOpen(Screen.EXCLUDED_APPS) }
        GroupDivider()
        NavigationRow(
            title = stringResource(R.string.section_service_off_apps),
            supporting = excludedAppsSummary(model.serviceOffApps.size),
            tag = TestTags.ROW_SERVICE_OFF_APPS,
            icon = R.drawable.ic_power_off,
        ) { onOpen(Screen.SERVICE_OFF_APPS) }
        GroupDivider()
        NavigationRow(
            title = stringResource(R.string.section_troubleshooting),
            tag = TestTags.ROW_TROUBLESHOOTING,
            icon = R.drawable.ic_help,
        ) { onOpen(Screen.TROUBLESHOOTING) }
        GroupDivider()
        NavigationRow(
            title = stringResource(R.string.section_about),
            supporting = model.diagnostics.appVersionName?.let {
                stringResource(R.string.about_version_summary, it)
            },
            tag = TestTags.ROW_ABOUT,
            icon = R.drawable.ic_info,
        ) { onOpen(Screen.ABOUT) }
    }
}

/** The checklist stays on home until gestures can run unattended, then folds into one row. */
@Composable
private fun SetupGroup(model: AppModel, onOpenSetup: () -> Unit) {
    val checklist = model.checklist
    if (checklist.essentialsDone) {
        val left = checklist.recommendedLeft
        SettingsGroup {
            NavigationRow(
                title = stringResource(R.string.section_setup),
                supporting = if (left == 0) {
                    stringResource(R.string.chip_done)
                } else {
                    pluralStringResource(R.plurals.setup_recommended_left, left, left)
                },
                tag = TestTags.ROW_SETUP,
                icon = R.drawable.ic_setup,
                onClick = onOpenSetup,
            )
        }
        return
    }
    SectionHeader(
        pluralStringResource(
            R.plurals.setup_progress,
            checklist.required.size,
            checklist.requiredDone,
            checklist.required.size,
        ),
    )
    SettingsGroup {
        SetupRows(checklist.required, model)
    }
}
