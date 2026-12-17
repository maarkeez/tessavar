package com.mkz.tessavar.shared.adapters.presentation

import korlibs.image.color.RGBA
import korlibs.korge.ui.UIContainer
import korlibs.korge.view.Text
import korlibs.korge.view.text
import korlibs.korge.view.xy
import korlibs.math.geom.Size
import kotlin.math.min

open class BarView(
    size: Size,
    private val color: RGBA,
    private val showValue: Boolean = true,
) : UIContainer(size) {
    companion object {
        const val BAR_HEIGHT = 12.0
        const val TEXT_SIZE = HudStyle.CAPTION
        private const val VALUE_SPACING = 6.0
        private const val WIDEST_VALUE = "000/000"

        val TRACK = HudStyle.TRACK
        val TRACK_STROKE = HudStyle.STROKE
    }

    internal var track: RoundedRect? = null
    internal var fill: RoundedRect? = null
    internal val label: Text = text(text = "", font = HudFonts.TITLE, textSize = TEXT_SIZE, color = HudStyle.TEXT)

    internal var ratio: Double = 1.0

    init {
        visible = false
    }

    fun display(
        remaining: Int,
        maximum: Int,
    ) {
        ratio = if (maximum > 0) remaining.coerceIn(0, maximum).toDouble() / maximum else 0.0
        track?.removeFromParent()
        fill?.removeFromParent()
        label.text = "$remaining/$maximum"
        label.visible = showValue
        val widestValueWidth = if (showValue) Text(WIDEST_VALUE, font = HudFonts.TITLE, textSize = TEXT_SIZE).width + VALUE_SPACING else 0.0
        val barWidth = width - widestValueWidth
        val barHeight = min(height, BAR_HEIGHT)
        val barY = (height - barHeight) / 2
        val radius = barHeight / 2
        track =
            roundedRect(Size(barWidth, barHeight), radius, fill = TRACK, stroke = TRACK_STROKE, strokeThickness = 1.0) {
                xy(0.0, barY)
            }
        val fillWidth = barWidth * ratio
        fill =
            roundedRect(Size(fillWidth, barHeight), min(radius, fillWidth / 2), fill = color) {
                xy(0.0, barY)
                visible = fillWidth > 0
            }
        label.xy(width - label.width, (height - label.height) / 2)
        addChild(label)
        visible = true
    }

    fun hide() {
        visible = false
    }
}
