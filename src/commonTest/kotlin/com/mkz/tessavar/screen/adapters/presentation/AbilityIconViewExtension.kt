package com.mkz.tessavar.screen.adapters.presentation

import korlibs.image.bitmap.Bitmap
import korlibs.image.color.RGBA
import korlibs.korge.view.Image
import korlibs.korge.view.filter.filter

fun AbilityIconView.isIconDisplayed(): Boolean = icon != null

fun AbilityIconView.iconBitmap(): Bitmap = icon!!.bitmap.base as Bitmap

fun AbilityIconView.iconColors(): Set<RGBA> {
    val bitmap = iconBitmap()
    return (0 until bitmap.height).flatMap { y -> (0 until bitmap.width).map { x -> bitmap.getRgba(x, y) } }.filter { color -> color.a > 0 }.toSet()
}

fun AbilityIconView.isIconSmoothedOrFiltered(): Boolean = icon!!.smoothing || icon!!.filter != null

fun AbilityIconView.iconCount(): Int = children.count { child -> child is Image }

fun AbilityIconView.tileColor(): RGBA? = tileFill?.fill as? RGBA
