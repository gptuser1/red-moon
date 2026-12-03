/*
 * Copyright (c) 2016  Stephen Michel <s@smichel.me>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.jmstudios.redmoon.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.jmstudios.redmoon.Command
import com.jmstudios.redmoon.Config
import com.jmstudios.redmoon.manager.BrightnessManager
import com.jmstudios.redmoon.helper.Logger

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.i("Boot broadcast received!")

        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // If the filter was on when the device was powered down and the
            // automatic brightness setting is on, then it still uses the
            // dimmed brightness and we need to restore the saved brightness.
            BrightnessManager(context).brightnessLowered = false
            Command.toggle(Config.filterIsOn)
        }
    }

    companion object : Logger()
}
