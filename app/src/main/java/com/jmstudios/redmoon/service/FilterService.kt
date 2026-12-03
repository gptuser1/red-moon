/*
 * Copyright (c) 2016  Marien Raat <marienraat@riseup.net>
 * Copyright (c) 2017  Stephen Michel <s@smichel.me>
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
package com.jmstudios.redmoon.service

import android.animation.ValueAnimator
import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.jmstudios.redmoon.*
import com.jmstudios.redmoon.EventBus
import com.jmstudios.redmoon.Profile
import com.jmstudios.redmoon.helper.Logger
import com.jmstudios.redmoon.helper.Permission
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class FilterService : Service() {

    private lateinit var mFilter: Filter
    private lateinit var mAnimator: ValueAnimator
    private lateinit var mNotification: Notification
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        Log.i("onCreate")
        Log.i("Starting in overlay mode")
        mFilter = Overlay(this)
        mNotification = Notification(this)
        mAnimator = ValueAnimator.ofObject(ProfileEvaluator(), mFilter.profile).apply {
            addUpdateListener { valueAnimator ->
               mFilter.profile = valueAnimator.animatedValue as Profile
            }
        }
        startForeground(NOTIFICATION_ID, mNotification.build(false))
    }

    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
        Log.i("onStartCommand($intent, ${Command.getCommand(intent)}, $flags, $startId)")
        fun fadeInOrOut() {
            val cmd = Command.getCommand(intent)
            val end = if (cmd.turnOn) activeProfile else mFilter.profile.off
            mAnimator.run {
                setObjectValues(mFilter.profile, end)
                val fraction = if (isRunning) animatedFraction else 1f
                duration = (cmd.time * fraction).toLong()
                removeAllListeners()
                addListener(CommandAnimatorListener(cmd, this@FilterService))
                Log.i("Animating from ${mFilter.profile} to $end in $duration")
                start()
            }
        }
        if (isAccessibilityServiceOn(applicationContext)) {
            EventBus.post(accessibilityServiceCommand(Command.getCommand(intent)))
            Command.getCommand(intent).onAnimationStart(this@FilterService)
            Command.getCommand(intent).onAnimationEnd(this@FilterService)
        } else {
            if (Permission.Overlay.isGranted) {
                fadeInOrOut()
            } else {
                Log.i("Overlay permission denied.")
                EventBus.post(overlayPermissionDenied())
                stopForeground(false)
            }
        }

        // Do not attempt to restart if the hosting process is killed by Android
        return Service.START_NOT_STICKY
    }

    fun start(isOn: Boolean) {
        if (!filterIsOn) {
            filterIsOn = true
            EventBus.subscribeSticky<Profile>(serviceScope) { profile ->
                Log.i("onProfileUpdated")
                if (isAccessibilityServiceOn(applicationContext)) {
                    EventBus.post(accessibilityServiceCommand(Command.ON))
                } else {
                    mFilter.profile = profile
                }
                startForeground(NOTIFICATION_ID, mNotification.build(true))
            }
        }
        startForeground(NOTIFICATION_ID, mNotification.build(isOn))
    }

    override fun onDestroy() {
        Log.i("onDestroy")
        serviceScope.cancel()
        if (filterIsOn) {
            Log.w("Service killed while filter was on!")
            filterIsOn = false
        }
        if(isAccessibilityServiceOn(applicationContext)) {
            EventBus.post(accessibilityServiceCommand(Command.OFF))
        }
        mFilter.onDestroy()
        super.onDestroy()
    }

    override fun onBind(intent: Intent): IBinder? = null // Prevent binding.

    companion object : Logger() {
        private const val NOTIFICATION_ID = 1
    }
}
