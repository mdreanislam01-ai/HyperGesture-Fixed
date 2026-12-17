// This file is part of HyperGesture Fixed, derived from HyperGesture v2.4.0.
// Copyright (C) 2026 HyperGesture Fixed contributors.
// SPDX-License-Identifier: GPL-3.0-or-later
package com.rean.gesture

import android.app.Application
import com.rean.gesture.language.AppLanguage

class HyperGestureApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppLanguage.initializeDefault(this)
    }
}
