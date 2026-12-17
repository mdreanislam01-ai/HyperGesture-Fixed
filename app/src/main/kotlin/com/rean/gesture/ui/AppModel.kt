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

import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.rean.gesture.diagnostics.Diagnostics
import com.rean.gesture.diagnostics.DiagnosticsCollector
import com.rean.gesture.diagnostics.FailureLog
import com.rean.gesture.diagnostics.ServiceStatus
import com.rean.gesture.diagnostics.StatusSettle
import com.rean.gesture.diagnostics.StopLog
import com.rean.gesture.gesture.GestureConfiguration
import com.rean.gesture.navigation.ButtonRestore
import com.rean.gesture.navigation.NavigationIntegration
import com.rean.gesture.navigation.NavigationIntegrationFactory
import com.rean.gesture.navigation.NavigationKeeperSettings
import com.rean.gesture.navigation.NavigationMode
import com.rean.gesture.pause.PauseReason
import com.rean.gesture.service.HyperGestureAccessibilityService
import com.rean.gesture.settings.GestureSettingsRepository
import com.rean.gesture.settings.SettingsBackupIo
import com.rean.gesture.settings.excludedApps
import com.rean.gesture.settings.serviceOffApps
import com.rean.gesture.setup.SetupChecklist
import com.rean.gesture.setup.SetupFacts
import com.rean.gesture.setup.SetupFlag
import com.rean.gesture.setup.SetupRecord
import com.rean.gesture.setup.serviceRestoreSettings
import com.rean.gesture.setup.SetupStateRepository
import com.rean.gesture.service.serviceOffAvailable
import com.rean.gesture.service.serviceOffPause
import com.rean.gesture.setup.StopNotifier
import com.rean.gesture.setup.setupState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Everything the screens show, read once per resume and kept current by the two flows. */
@Stable
internal class AppModel(
    private val context: Context,
    private val settings: GestureSettingsRepository,
    private val setupState: SetupStateRepository,
    private val scope: CoroutineScope,
) {
    val integration: NavigationIntegration get() = NavigationIntegrationFactory.create(context)
    private val keeperSettings = NavigationKeeperSettings(context)
    private val restoreSettings = context.serviceRestoreSettings
    private val excludedAppsStore = context.excludedApps
    private val serviceOffStore = context.serviceOffApps
    val snackbar = SnackbarHostState()

    /** Null where the integration has no keeper, so the screen leaves the row out. */
    var keeperGranted: Boolean? by mutableStateOf(integration.keeper?.granted)
        private set
    var keeperEnabled by mutableStateOf(false)
        private set
    var restoreServiceEnabled by mutableStateOf(false)
        private set

    var configuration by mutableStateOf(GestureConfiguration())
        private set
    var excludedApps: Set<String> by mutableStateOf(emptySet())
        private set
    var serviceOffApps: Set<String> by mutableStateOf(emptySet())
        private set
    var serviceOffGranted by mutableStateOf(serviceOffAvailable(context))
        private set
    var record by mutableStateOf(SetupRecord())
        private set
    var diagnostics: Diagnostics by mutableStateOf(DiagnosticsCollector.collect(context))
        private set
    var usageAccess by mutableStateOf(hasUsageAccess(context))
        private set
    var assistant by mutableStateOf(readAssistant(context))
        private set
    private var batteryUnrestricted by mutableStateOf(batteryUnrestricted(context))
    private var notificationsAllowed by mutableStateOf(notificationsAllowed(context))

    private val settle = StatusSettle(STATUS_GRACE_MS, diagnostics.serviceStatus, diagnostics.pauseReasons)
    private var settling: Job? = null

    /** Lags a fall into STOPPED or DEGRADED by [STATUS_GRACE_MS], so home keeps its layout through a rebind. */
    var status: ServiceStatus by mutableStateOf(settle.shown)
        private set

    /** The reasons read with [status], held through the same grace. */
    var pauseReasons: Set<PauseReason> by mutableStateOf(settle.shownReasons)
        private set

    val checklist: SetupChecklist
        get() = SetupChecklist.evaluate(
            SetupFacts(
                restrictedSettingsApply = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                restrictedSettingsConfirmed = record.restrictedSettingsConfirmed,
                serviceEverEnabled = record.serviceEverEnabled,
                service = status,
                batteryUnrestricted = batteryUnrestricted,
                batteryConfirmed = record.batteryConfirmed,
                autostartApplies = diagnostics.navigationIntegrationAvailable,
                autostartConfirmed = record.autostartConfirmed,
                recentsLockApplies = diagnostics.navigationIntegrationAvailable,
                recentsLockConfirmed = record.recentsLockConfirmed,
                tileAdded = record.tileAdded,
                notificationsApply = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                notificationsAllowed = notificationsAllowed,
                navigationBarChangeable = diagnostics.navigationIntegrationAvailable,
                navigationBarHidden = diagnostics.navigationMode == NavigationMode.GESTURAL,
            ),
        )

    private var collecting: Job? = null

    /** Opening this app means the listed app is gone, so a service left out for it goes back. */
    fun onOpened() {
        scope.launch(Dispatchers.IO) { serviceOffPause(context).end() }
    }

    fun refresh(heldMs: Long = 0) {
        usageAccess = hasUsageAccess(context)
        assistant = readAssistant(context)
        batteryUnrestricted = batteryUnrestricted(context)
        notificationsAllowed = notificationsAllowed(context)
        keeperGranted = integration.keeper?.granted
        serviceOffGranted = serviceOffAvailable(context)
        restoreButtonsIfStopped()
        // The collection reads the log files, so it runs off the main thread. A newer refresh cancels an older one.
        collecting?.cancel()
        collecting = scope.launch {
            diagnostics = withContext(Dispatchers.IO) {
                // A force-stop also switches the service off, so opening the app may be the next start.
                StopLog.recordPreviousStop(context)
                DiagnosticsCollector.collect(context)
            }
            settleStatus(heldMs)
            if (diagnostics.serviceStatus != ServiceStatus.OFF && !record.serviceEverEnabled) {
                setFlag(SetupFlag.SERVICE_EVER_ENABLED, true)
            }
            StopNotifier.sync(context)
        }
    }

    private fun settleStatus(heldMs: Long = 0) {
        settling?.cancel()
        val wait = settle.offer(
            diagnostics.serviceStatus,
            SystemClock.elapsedRealtime(),
            heldMs,
            diagnostics.pauseReasons,
        )
        status = settle.shown
        pauseReasons = settle.shownReasons
        if (wait != null) {
            settling = scope.launch {
                delay(wait)
                settleStatus()
            }
        }
    }

    /** The record outlives the fault, so the user drops it once it is read. */
    fun clearRecordedFailure() {
        scope.launch {
            withContext(Dispatchers.IO) { FailureLog.clear(context) }
            refresh()
        }
    }

    // Catches a kill that skipped the service's unbind, which would leave neither gestures nor buttons.
    private fun restoreButtonsIfStopped() {
        val restore = integration.keeper?.let { ButtonRestore(it, keeperSettings) } ?: return
        scope.launch(Dispatchers.IO) {
            restore.gesturesStopped(HyperGestureAccessibilityService.isRunning())?.let {
                Log.i(TAG, ButtonRestore.logLine(it))
                StopLog.recordNavigation(context, StopLog.WRITTEN_BY_APP)
            }
        }
    }

    fun update(transform: (GestureConfiguration) -> GestureConfiguration) {
        scope.launch { settings.update(transform) }
    }

    suspend fun exportSettings(uri: Uri): Boolean =
        SettingsBackupIo.export(context, uri, configuration)

    /** The count of lines the file had that were not valid, or null when it is not a settings file. */
    suspend fun importSettings(uri: Uri): Int? {
        val decoded = SettingsBackupIo.import(context, uri) ?: return null
        settings.update { decoded.configuration.copy(platform = it.platform) }
        return decoded.ignored
    }

    fun setFlag(flag: SetupFlag, value: Boolean) {
        scope.launch { setupState.set(flag, value) }
    }

    fun switchRestoreService(enabled: Boolean) {
        scope.launch { restoreSettings.setEnabled(enabled) }
    }

    fun setExcluded(packageName: String, excluded: Boolean) {
        scope.launch { excludedAppsStore.set(packageName, excluded) }
    }

    fun setServiceOff(packageName: String, listed: Boolean) {
        scope.launch { serviceOffStore.set(packageName, listed) }
    }

    fun switchKeeper(enabled: Boolean) {
        scope.launch { keeperSettings.setEnabled(enabled) }
    }

    fun announce(message: String) {
        scope.launch { snackbar.showSnackbar(message, withDismissAction = true) }
    }

    /** Reset has no confirmation, so the snackbar offers the old values back instead. */
    fun resetGestureSettings(message: String, undoLabel: String) {
        val previous = configuration
        update { it.withGestureSettingsOf(GestureConfiguration()) }
        scope.launch {
            val result = snackbar.showSnackbar(message, actionLabel = undoLabel, withDismissAction = true)
            if (result == SnackbarResult.ActionPerformed) update { it.withGestureSettingsOf(previous) }
        }
    }

    internal suspend fun observe() {
        scope.launch { settings.configuration.collect { configuration = it } }
        scope.launch { setupState.record.collect { record = it } }
        scope.launch { keeperSettings.enabled.collect { keeperEnabled = it } }
        scope.launch { restoreSettings.enabled.collect { restoreServiceEnabled = it } }
        scope.launch { excludedAppsStore.packages.collect { excludedApps = it } }
        scope.launch { serviceOffStore.packages.collect { serviceOffApps = it } }
        scope.launch { HyperGestureAccessibilityService.attachedStrips.drop(1).collect { refresh() } }
        scope.launch { HyperGestureAccessibilityService.connectionLost.drop(1).collect { refresh() } }
        scope.launch { HyperGestureAccessibilityService.pauseReasons.drop(1).collect { refresh() } }
        // UiAutomation, which uiautomator and screen readers use, unbinds the service for a moment.
        // So a stop shows only once it outlasts that, and a return shows at once.
        HyperGestureAccessibilityService.running.collectLatest { running ->
            if (running) {
                refresh()
            } else {
                delay(STOP_GRACE_MS)
                refresh(heldMs = STOP_GRACE_MS)
            }
        }
    }
}

private const val STOP_GRACE_MS = 3_000L

// The installer's first three retries span 1.75 s, and a strip Android really refuses still shows within 3 s.
private const val STATUS_GRACE_MS = 3_000L

private const val TAG = "HyperGesture"

@Composable
internal fun rememberAppModel(): AppModel {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val model = remember {
        AppModel(
            context.applicationContext,
            GestureSettingsRepository(context.applicationContext),
            context.applicationContext.setupState,
            scope,
        )
    }
    LaunchedEffect(model) { model.observe() }
    // Settings changes everything here from another activity, so it is read again on resume.
    LifecycleResumeEffect(model) {
        model.onOpened()
        model.refresh()
        onPauseOrDispose {}
    }
    return model
}
