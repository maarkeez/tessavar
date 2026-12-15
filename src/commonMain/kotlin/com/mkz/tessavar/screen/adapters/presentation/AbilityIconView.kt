package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.shared.adapters.presentation.HudStyle
import korlibs.image.bitmap.Bitmap
import korlibs.image.bitmap.Bitmap32
import korlibs.image.color.Colors
import korlibs.image.color.RGBA
import korlibs.image.color.mix
import korlibs.korge.view.Container
import korlibs.korge.view.Image
import korlibs.korge.view.RoundRect
import korlibs.korge.view.container
import korlibs.korge.view.image
import korlibs.korge.view.roundRect
import korlibs.korge.view.xy
import korlibs.math.geom.RectCorners
import korlibs.math.geom.Size
import korlibs.math.interpolation.Ratio
import korlibs.math.interpolation.toRatio

class AbilityIconView(
    size: Double,
    private val iconScale: Double,
    private val resourcesLoader: GameSceneResourcesLoader,
) : Container() {
    private companion object {
        const val LINE_THICKNESS = 1.5
        val EDGE_SHADE = 0.45.toRatio()
        val HIGHLIGHT_TINT = 0.28.toRatio()
        const val COOLDOWN_BRIGHTNESS = 0.5
    }

    enum class Theme(
        val color: RGBA,
    ) {
        BLADE(HudStyle.THEME_BLADE),
        FIRE(HudStyle.THEME_FIRE),
        WATER(HudStyle.THEME_WATER),
        THUNDER(HudStyle.THEME_THUNDER),
        VENOM(HudStyle.THEME_VENOM),
        HEALING(HudStyle.THEME_HEALING),
        ARCANE(HudStyle.THEME_ARCANE),
    }

    enum class State(
        private val fade: Pair<RGBA, Ratio>?,
    ) {
        READY(fade = null),
        COOLDOWN(fade = RGBA(0x4A, 0x40, 0x38) to 0.65.toRatio()),
        NOT_ENOUGH_MANA(fade = RGBA(0x8F, 0xA3, 0xB8) to 0.75.toRatio()),
        ;

        fun tileColor(theme: Theme): RGBA = fade?.let { (color, ratio) -> theme.color.mix(color, ratio) } ?: theme.color
    }

    private data class Displayed(
        val abilityId: String,
        val state: State,
    )

    internal val state: State? get() = displayed?.state

    private val side = size
    private val tile: Container = container()
    private var displayed: Displayed? = null
    private var tileColor: RGBA? = null

    internal var icon: Image? = null
        private set
    internal var tileFill: RoundRect? = null
        private set

    var inset: Double = 0.0
        set(value) {
            if (field == value) return
            field = value
            drawTile()
        }

    fun display(
        abilityId: String,
        theme: Theme,
        state: State = State.READY,
    ) {
        tileColor = state.tileColor(theme)
        drawTile()
        val toDisplay = Displayed(abilityId, state)
        if (toDisplay == displayed) return
        displayed = toDisplay
        drawIcon(abilityId, state)
    }

    private fun drawTile() {
        val color = tileColor ?: return
        val edgedSide = side - 2 * inset
        val innerSide = edgedSide - 2 * LINE_THICKNESS
        val radius = HudStyle.SLOT_RADIUS - inset
        val innerInset = inset + LINE_THICKNESS
        tile.removeChildren()
        tile.roundRect(Size(edgedSide, edgedSide), RectCorners(radius), fill = color.mix(Colors.BLACK, EDGE_SHADE)) { xy(inset, inset) }
        tile.roundRect(Size(innerSide, innerSide), RectCorners(radius - LINE_THICKNESS), fill = color.mix(Colors.WHITE, HIGHLIGHT_TINT)) { xy(innerInset, innerInset) }
        tileFill =
            tile.roundRect(Size(innerSide, innerSide - LINE_THICKNESS), RectCorners(radius - LINE_THICKNESS), fill = color) {
                xy(innerInset, innerInset + LINE_THICKNESS)
            }
    }

    private fun drawIcon(
        abilityId: String,
        state: State,
    ) {
        icon?.removeFromParent()
        icon =
            resourcesLoader.bitmapOrNull("ability/$abilityId.png")?.let { bitmap ->
                image(recoloured(bitmap, state)) {
                    smoothing = false
                    scale = iconScale
                    xy((side - bitmap.width * iconScale) / 2, (side - bitmap.height * iconScale) / 2)
                }
            }
    }

    private fun recoloured(
        bitmap: Bitmap,
        state: State,
    ): Bitmap {
        val recolour: (RGBA) -> RGBA =
            when (state) {
                State.READY -> return bitmap
                State.COOLDOWN -> ::darkened
                State.NOT_ENOUGH_MANA -> ::inBlues
            }
        val recoloured = Bitmap32(bitmap.width, bitmap.height, premultiplied = bitmap.premultiplied)
        for (y in 0 until bitmap.height) {
            for (x in 0 until bitmap.width) {
                val color = bitmap.getRgba(x, y)
                if (color.a > 0) recoloured.setRgba(x, y, recolour(color))
            }
        }
        return recoloured
    }

    private fun darkened(color: RGBA): RGBA = RGBA((color.r * COOLDOWN_BRIGHTNESS).toInt(), (color.g * COOLDOWN_BRIGHTNESS).toInt(), (color.b * COOLDOWN_BRIGHTNESS).toInt(), color.a)

    private fun inBlues(color: RGBA): RGBA =
        RGBA(
            r = (0.06 * color.r + 0.12 * color.g + 0.02 * color.b).toInt(),
            g = (0.18 * color.r + 0.35 * color.g + 0.07 * color.b).toInt(),
            b = (0.39 * color.r + 0.76 * color.g + 0.15 * color.b).toInt().coerceAtMost(0xFF),
            a = color.a,
        )
}
