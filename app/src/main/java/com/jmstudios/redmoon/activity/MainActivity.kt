/*
 * Copyright (c) 2016  Marien Raat <marienraat@riseup.net>
 * Copyright (c) 2017 Stephen Michel <s@smichel.me>
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * This file incorporates work covered by the following copyright and
 * permission notice:
 *
 *     Permission to use, copy, modify, and/or distribute this software
 *     for any purpose with or without fee is hereby granted, provided
 *     that the above copyright notice and this permission notice appear
 *     in all copies of the software and its documentation.
 */
package com.jmstudios.redmoon.activity

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.jmstudios.redmoon.*
import com.jmstudios.redmoon.fragment.FilterFragment
import com.jmstudios.redmoon.Event
import com.jmstudios.redmoon.EventBus
import com.jmstudios.redmoon.helper.Logger
import com.jmstudios.redmoon.helper.Permission
import com.jmstudios.redmoon.ProfilesModel

class MainActivity : ThemedAppCompatActivity() {

    data class UI(val isOpen: Boolean) : Event

    override val fragment = FilterFragment()
    override val tag = "jmstudios.fragment.tag.FILTER"

    private val fab get() = binding.fabToggle

    override fun onCreate(savedInstanceState: Bundle?) {
        Log.i("Got intent")
        super.onCreate(savedInstanceState)

        fab.setOnClickListener { _ -> Command.toggle() }
        fab.visibility = View.VISIBLE

        EventBus.subscribe<filterIsOnChanged>(lifecycleScope) {
            Log.i("FilterIsOnChanged")
            setFabIcon()
        }
        EventBus.subscribe<overlayPermissionDenied>(lifecycleScope) {
            setFabIcon(false)
            Permission.Overlay.request(this)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_activity_main, menu)
        return true
    }

    private fun setFabIcon(on: Boolean = filterIsOn) {
        fab.setImageResource(if (on) R.drawable.fab_pause else R.drawable.fab_start)
    }

    override fun onStart() {
        super.onStart()
        EventBus.postSticky(UI(isOpen = true))
    }

    override fun onResume() {
        Log.i("onResume")
        super.onResume()
        setFabIcon()
    }

    override fun onStop() {
        EventBus.postSticky(UI(isOpen = false))
        super.onStop()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.menu_about -> {
                startActivity(intent(AboutActivity::class))
            }
            R.id.menu_settings -> {
                startActivity(intent(SettingsActivity::class))
            }
            R.id.menu_restore_default_filters -> {
                ProfilesModel.restoreDefaultProfiles()
            }
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }
}
