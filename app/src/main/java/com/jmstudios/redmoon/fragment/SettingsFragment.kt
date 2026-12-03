/*
 * Copyright (c) 2016 Marien Raat <marienraat@riseup.net>
 * Copyright (c) 2017  Stephen Michel <s@smichel.me>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.jmstudios.redmoon.fragment

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreference
import com.jmstudios.redmoon.*
import com.jmstudios.redmoon.helper.Logger

class SettingsFragment : PreferenceFragmentCompat() {
    private val themePref: SwitchPreference
        get() = pref(R.string.pref_key_dark_theme) as SwitchPreference

    private val accessibilityServicePref: Preference
        get() = pref(R.string.pref_key_use_accessibility_service) as Preference

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.settings, rootKey)

        themePref.setOnPreferenceChangeListener { _, newValue ->
            val theme = when (newValue as Boolean) {
                true -> AppCompatDelegate.MODE_NIGHT_YES
                false -> AppCompatDelegate.MODE_NIGHT_NO
            }
            AppCompatDelegate.setDefaultNightMode(theme)
            true
        }

        accessibilityServicePref.setOnPreferenceClickListener { _ ->
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            true
        }
    }

    override fun onStart() {
        super.onStart()
        activity?.setTitle(R.string.activity_settings)
    }

    companion object : Logger()
}
