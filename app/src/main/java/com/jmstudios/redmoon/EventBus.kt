/*
 * Copyright (c) 2017  Stephen Michel <s@smichel.me>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package com.jmstudios.redmoon

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import kotlin.reflect.KClass

/**
 * 基于 Kotlin Flow 的进程内事件总线。
 *
 * - [post] 广播一次性事件，订阅方通过 [events] 收集。
 * - [postSticky] 除广播外还缓存最后一个事件，供 [getSticky] 随时读取（如 activeProfile）。
 *   sticky 语义通过 [stickyEvents] 实现，取代旧 EventBus 的 sticky event。
 */
object EventBus {
    // replay=0：新订阅者只收订阅之后的事件（sticky 由 stickyEvents 独立保存）。
    // extraBufferCapacity 仅缓冲订阅者忙碌时的事件，避免快速连续 post 丢失。
    private val _events = MutableSharedFlow<Event>(
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val events: SharedFlow<Event> = _events.asSharedFlow()

    private val stickyEvents = ConcurrentHashMap<KClass<*>, Event>()

    fun post(event: Event) {
        _events.tryEmit(event)
    }

    fun postSticky(event: Event) {
        stickyEvents[event::class] = event
        _events.tryEmit(event)
    }

    fun removeSticky(event: Event) {
        stickyEvents.remove(event::class)
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : Event> getSticky(eventClass: KClass<T>): T? =
        stickyEvents[eventClass] as? T

    /** 在 [scope] 中收集类型为 T 的事件，用于替代 @Subscribe 订阅。 */
    inline fun <reified T : Event> subscribe(
        scope: CoroutineScope,
        crossinline action: (T) -> Unit
    ): Job = scope.launch {
        events.filterIsInstance<T>().collect { action(it) }
    }

    /** 收集事件并立即投递当前 sticky 值（替代 sticky 事件的注册行为）。 */
    inline fun <reified T : Event> subscribeSticky(
        scope: CoroutineScope,
        crossinline action: (T) -> Unit
    ): Job = scope.launch {
        getSticky(T::class)?.let { action(it) }
        events.filterIsInstance<T>().collect { action(it) }
    }
}

interface Event

class filterIsOnChanged        : Event
class profilesUpdated          : Event

class overlayPermissionDenied  : Event
class changeBrightnessDenied   : Event

class accessibilityServiceCommand(val command: Command) : Event
