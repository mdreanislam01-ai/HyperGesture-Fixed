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

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rean.gesture.R
import com.rean.gesture.diagnostics.ServiceStatus
import com.rean.gesture.gesture.GestureConfiguration
import com.rean.gesture.pause.PauseReason
import com.rean.gesture.pause.PauseText
import com.rean.gesture.ui.theme.onSuccessContainer
import com.rean.gesture.ui.theme.onWarningContainer
import com.rean.gesture.ui.theme.success
import com.rean.gesture.ui.theme.successContainer
import com.rean.gesture.ui.theme.warning
import com.rean.gesture.ui.theme.warningContainer

/** The answer to why the app was opened, with the one action the current state needs. */
@Composable
internal fun StatusBlock(
    status: ServiceStatus,
    configuration: GestureConfiguration,
    pauseReasons: Set<PauseReason> = emptySet(),
) {
    val context = LocalContext.current
    val title = when (status) {
        ServiceStatus.OFF -> R.string.status_off
        ServiceStatus.STOPPED -> R.string.status_stopped
        ServiceStatus.DEGRADED -> R.string.status_degraded
        ServiceStatus.PAUSED -> R.string.status_paused
        ServiceStatus.WORKING -> R.string.status_working
    }
    val body = when (status) {
        ServiceStatus.OFF -> R.string.status_off_body
        ServiceStatus.STOPPED -> R.string.status_stopped_body
        ServiceStatus.DEGRADED -> R.string.status_degraded_body
        ServiceStatus.PAUSED -> R.string.status_paused_lead
        ServiceStatus.WORKING -> workingBody(configuration)
    }
    val (containerColor, accentColor, badgeColor) = when (status) {
        ServiceStatus.WORKING -> Triple(
            successContainer.copy(alpha = 0.45f),
            success,
            onSuccessContainer,
        )
        ServiceStatus.PAUSED -> Triple(
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.onSurface,
        )
        ServiceStatus.OFF, ServiceStatus.STOPPED, ServiceStatus.DEGRADED -> Triple(
            warningContainer.copy(alpha = 0.45f),
            warning,
            onWarningContainer,
        )
    }
    val statusIcon = when (status) {
        ServiceStatus.WORKING -> R.drawable.ic_check_circle
        ServiceStatus.PAUSED -> R.drawable.ic_pause_circle
        ServiceStatus.OFF, ServiceStatus.STOPPED, ServiceStatus.DEGRADED -> R.drawable.ic_warning
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.30f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(accentColor.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(statusIcon),
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Text(
                    text = stringResource(title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .testTag(TestTags.SERVICE_STATUS),
                )
            }
            Text(
                text = stringResource(body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (status == ServiceStatus.PAUSED) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    PauseText.linesOf(pauseReasons).forEach { line ->
                        Text(
                            text = "• " + (line.label?.let { stringResource(line.text, stringResource(it)) }
                                ?: stringResource(line.text)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            when (status) {
                ServiceStatus.OFF -> {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(onClick = { openAccessibility(context) }) {
                            Text(stringResource(R.string.action_turn_on))
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            OutlinedButton(onClick = { openAppInfo(context) }) {
                                Text(stringResource(R.string.action_open_app_info))
                            }
                        }
                    }
                    // Restricted settings arrived in Android 13, for apps installed outside a store.
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Text(
                            text = stringResource(R.string.status_restricted_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                ServiceStatus.STOPPED, ServiceStatus.DEGRADED -> {
                    Button(onClick = { openAccessibility(context) }) {
                        Text(stringResource(R.string.action_fix))
                    }
                }
                ServiceStatus.WORKING, ServiceStatus.PAUSED -> Unit
            }
        }
    }
}

private fun workingBody(configuration: GestureConfiguration): Int = when {
    !configuration.bottomGestureEnabled -> R.string.status_working_body_no_bottom
    configuration.leftEdgeBackEnabled && configuration.rightEdgeBackEnabled ->
        R.string.status_working_body
    configuration.leftEdgeBackEnabled -> R.string.status_working_body_left
    configuration.rightEdgeBackEnabled -> R.string.status_working_body_right
    else -> R.string.status_working_body_bottom
}
