package com.liangyuchen.timetable.ui

import kotlin.math.roundToInt

/** 越过半格再多走 6% 才切换，避免手指在分界线上抖动时反复振动。 */
internal fun snapPeriod(position: Float, previous: Int): Int =
    if (kotlin.math.abs(position - previous) < .56f) previous else position.roundToInt()
