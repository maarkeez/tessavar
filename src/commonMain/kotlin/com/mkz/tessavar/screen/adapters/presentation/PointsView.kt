package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.shared.adapters.presentation.RoundedRect
import com.mkz.tessavar.shared.adapters.presentation.roundedRect
import korlibs.image.color.RGBA
import korlibs.korge.view.Container
import korlibs.korge.view.xy
import korlibs.math.geom.Size

class PointsView(
    private val color: RGBA,
    private val outline: RGBA? = null,
) : Container() {
    companion object {
        const val FILLED = "FILLED"
        const val HOLLOW = "HOLLOW"

        const val POINT_WIDTH = 14.0
        const val POINT_HEIGHT = 7.0
        const val POINT_SPACING = 3.0
        const val SPENT_POINT_ALPHA = 0.14
        private const val SPENT_POINT_STROKE_THICKNESS = 1.5
        private const val FILLED_POINT_OUTLINE_THICKNESS = 1.0
    }

    internal val points: List<RoundedRect>
        get() = children.filterIsInstance<RoundedRect>()

    fun display(
        remaining: Int,
        maximum: Int,
    ) {
        removeChildren()
        repeat(maximum) { index ->
            val isFilled = index < remaining
            val inset = if (isFilled) 0.0 else SPENT_POINT_STROKE_THICKNESS / 2
            roundedRect(
                Size(POINT_WIDTH - inset * 2, POINT_HEIGHT - inset * 2),
                POINT_HEIGHT / 2 - inset,
                fill = if (isFilled) color else color.withAd(SPENT_POINT_ALPHA),
                stroke = outline ?: color,
                strokeThickness =
                    when {
                        !isFilled -> SPENT_POINT_STROKE_THICKNESS
                        outline != null -> FILLED_POINT_OUTLINE_THICKNESS
                        else -> 0.0
                    },
            ) {
                name = if (isFilled) FILLED else HOLLOW
                xy(index * (POINT_WIDTH + POINT_SPACING) + inset, inset)
            }
        }
    }
}
