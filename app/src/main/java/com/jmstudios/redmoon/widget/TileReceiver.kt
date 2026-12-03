/* Copyright (c) 2017-12-01  cj
 * Copyright (c) 2017  Stephen Michel <s@smichel.me>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.jmstudios.redmoon.widget

import android.annotation.TargetApi
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

import com.jmstudios.redmoon.Command
import com.jmstudios.redmoon.filterIsOn
import com.jmstudios.redmoon.filterIsOnChanged
import com.jmstudios.redmoon.EventBus

@TargetApi(24)
class TileReceiver : TileService() {
    private var listenScope: CoroutineScope? = null

    override fun onStartListening() {
        listenScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate).also { scope ->
            EventBus.subscribe<filterIsOnChanged>(scope) { updateState() }
        }
        updateState()
    }

    override fun onClick() {
        super.onClick()
        Command.toggle(!filterIsOn)
    }

    override fun onStopListening() {
        listenScope?.cancel()
        listenScope = null
    }

    private fun updateState() = qsTile.run {
        state = if (filterIsOn) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        updateTile()
    }
}
