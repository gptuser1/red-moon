/*
 * Copyright (c) 2016  Marien Raat <marienraat@riseup.net>
 * Copyright (c) 2017  Stephen Michel <s@smichel.me>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.jmstudios.redmoon

import com.jmstudios.redmoon.helper.KLogging

private const val BROADCAST_ACTION = "com.jmstudios.redmoon.RED_MOON_TOGGLED"
private const val BROADCAST_FIELD  = "jmstudios.bundle.key.FILTER_IS_ON"

/**
 * This singleton provides allows easy access to the shared preferences
 */
object Config : Preferences(appContext) {
    private val Log = KLogging.logger("Config")

    //region state
    var filterIsOn by BooleanPreference(R.string.pref_key_filter_is_on, false) {
        Log.i("Sending update broadcasts: filter is on: $it")
        // If an app like Tasker wants to do something each time
        // Red Moon is toggled, it can listen for this event
        context.sendBroadcast(intent().apply {
            action = BROADCAST_ACTION
            putExtra(BROADCAST_FIELD, it)
        })
        EventBus.post(filterIsOnChanged())
    }

    var brightnessLowered by BooleanPreference(R.string.pref_key_brightness_lowered, false)
    var brightness by IntPreference(R.string.pref_key_brightness, 0)
    var automaticBrightness by BooleanPreference(R.string.pref_key_automatic_brightness, true)
    //endregion

    //region filter
    var color by IntPreference(R.string.pref_key_color, 10) {
        activeProfile.run { if (it != color) activateProfile(copy(color = it)) }
    }

    var intensity by IntPreference(R.string.pref_key_intensity, 30) {
        activeProfile.run { if (it != intensity) activateProfile(copy(intensity = it)) }
    }

    var dimLevel by IntPreference(R.string.pref_key_dim, 40) {
        activeProfile.run { if (it != dimLevel) activateProfile(copy(dimLevel = it)) }
    }

    var lowerBrightness by BooleanPreference(R.string.pref_key_lower_brightness, false) {
        activeProfile.run { if (it != lowerBrightness) activateProfile(copy(lowerBrightness = it)) }
    }

    private fun activateProfile(profile: Profile) {
        Log.i("Activating profile: $profile")
        custom = profile
        activeProfile = profile
    }

    private var _custom by StringOrNullPreference(R.string.pref_key_custom_profile)
    var custom: Profile
        get() = _custom?.let { Profile.parse(it) } ?: activeProfile
        set(value) {
            Log.i("custom set to $value")
            _custom = value.toString()
        }
    //endregion

    //region settings
    var darkThemeFlag by BooleanPreference(R.string.pref_key_dark_theme, false)
    //endregion

    //region application
    var fromVersionCode by IntPreference(R.string.pref_key_from_version_code, -1)
    //endregion
}
