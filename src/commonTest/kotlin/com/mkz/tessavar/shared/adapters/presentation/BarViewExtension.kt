package com.mkz.tessavar.shared.adapters.presentation

import kotlin.math.abs

fun BarView.labelText(): String = label.text

fun BarView.isLabelShown(): Boolean = label.isShown()

fun BarView.isProgressBarShown(): Boolean = track?.isShown() == true

fun BarView.progressPercentage(): Double = ratio * 100

fun BarView.isLabelAfterBar(): Boolean {
    val track = track ?: return false
    return label.x >= track.x + track.width
}

fun BarView.barWidth(): Double = requireNotNull(track).width

fun BarView.isLabelAtRightEdge(): Boolean = abs(label.x + label.width - width) < 0.01
