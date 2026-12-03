package com.jmstudios.redmoon.service

import android.accessibilityservice.AccessibilityService
import android.animation.ValueAnimator
import android.graphics.PixelFormat
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import com.jmstudios.redmoon.*
import com.jmstudios.redmoon.helper.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel


class AccessibilityFilterService : AccessibilityService() {
    lateinit var mFilter: Overlay
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onAccessibilityEvent(event: AccessibilityEvent) {}
    override fun onInterrupt() {}

    override fun onServiceConnected() {
        mFilter = Overlay(applicationContext)
        (getSystemService(WINDOW_SERVICE) as WindowManager).addView(mFilter, mFilter.mLayoutParams)
        mFilter.visibility = View.GONE;
        EventBus.subscribe<accessibilityServiceCommand>(serviceScope) { cmd ->
            mFilter.setBackgroundColor(activeProfile.filterColor)
            mFilter.visibility = if (cmd.command.turnOn) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        (getSystemService(WINDOW_SERVICE) as WindowManager).removeView(mFilter)
        super.onDestroy()
    }
}
