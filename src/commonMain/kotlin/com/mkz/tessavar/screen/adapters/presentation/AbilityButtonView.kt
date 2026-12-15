package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.shared.adapters.presentation.HudFonts
import com.mkz.tessavar.shared.adapters.presentation.HudStyle
import korlibs.image.color.Colors
import korlibs.image.color.RGBA
import korlibs.korge.input.onClick
import korlibs.korge.ui.UIButton
import korlibs.korge.view.Container
import korlibs.korge.view.align.centerOn
import korlibs.korge.view.container
import korlibs.korge.view.roundRect
import korlibs.korge.view.text
import korlibs.korge.view.xy
import korlibs.math.geom.RectCorners
import korlibs.math.geom.Size

class AbilityButtonView(
    size: Size,
    resourcesLoader: GameSceneResourcesLoader,
) : UIButton(size) {
    companion object {
        const val ABILITY_SELECTION = "ABILITY_SELECTION"
        const val COOLDOWN = "COOLDOWN"

        const val COST = "COST"

        private const val ICON_SCALE = 3.0
        private const val COOLDOWN_TEXT_SIZE = HudStyle.TITLE
        private val COOLDOWN_OVERLAY_COLOR = RGBA(0, 0, 0, 0x70)

        private const val SELECTION_THICKNESS = 2.0
        private const val BAND_THICKNESS = 3.0
        private val SELECTION_BAND = HudStyle.BUTTON_BORDER
        private val SELECTION_RING = HudStyle.PANEL_RAISED

        private const val COST_TEXT_SIZE = HudStyle.CAPTION
        private const val COST_MARGIN = 2.0
    }

    private var delegate: Delegate? = null
    private var abilityId: String? = null
    internal val abilityIconView = AbilityIconView(size.width, ICON_SCALE, resourcesLoader).also { view -> addChild(view) }

    init {
        bgColorOut = Colors.TRANSPARENT
        bgColorOver = Colors.TRANSPARENT
        background.borderColor = Colors.TRANSPARENT
        background.bgColor = Colors.TRANSPARENT

        onClick {
            if (delegate == null) return@onClick
            if (abilityId == null) return@onClick
            delegate?.abilitySelected(abilityId = abilityId!!)
        }
    }

    fun setDelegate(delegate: Delegate) {
        this.delegate = delegate
    }

    fun display(
        abilityId: String,
        theme: AbilityIconView.Theme,
        remainingCooldown: Int,
        hasEnoughMana: Boolean,
        manaCost: Int,
    ) {
        this.abilityId = abilityId
        unselect()
        findViewByName(COOLDOWN)?.removeFromParent()
        findViewByName(COST)?.removeFromParent()
        val isInCooldown = remainingCooldown > 0
        abilityIconView.display(
            abilityId = abilityId,
            theme = theme,
            state =
                when {
                    isInCooldown -> AbilityIconView.State.COOLDOWN
                    !hasEnoughMana -> AbilityIconView.State.NOT_ENOUGH_MANA
                    else -> AbilityIconView.State.READY
                },
        )
        if (isInCooldown) {
            displayCooldownOverlay(remainingCooldown)
        } else if (!hasEnoughMana) {
            displayCostBadge(manaCost)
        }
        visible = true
    }

    private fun displayCooldownOverlay(remainingCooldown: Int) {
        val abilityButton = this
        abilityButton.container {
            name = COOLDOWN
            roundRect(
                Size(abilityButton.width - 2 * SELECTION_THICKNESS, abilityButton.height - 2 * SELECTION_THICKNESS),
                RectCorners(HudStyle.SLOT_RADIUS - SELECTION_THICKNESS),
                fill = COOLDOWN_OVERLAY_COLOR,
            ) { xy(SELECTION_THICKNESS, SELECTION_THICKNESS) }
            text(text = "$remainingCooldown", font = HudFonts.TITLE, textSize = COOLDOWN_TEXT_SIZE, color = Colors.WHITE) {
                centerOn(abilityButton)
            }
        }
    }

    private fun displayCostBadge(manaCost: Int) {
        val abilityButton = this
        val badge = PillView(color = HudStyle.MANA, glyph = PillView.Glyph.MANA, solid = true, textSize = COST_TEXT_SIZE)
        badge.name = COST
        badge.display("$manaCost")
        abilityButton.addChild(badge)
        badge.xy(abilityButton.width - badge.width - COST_MARGIN, abilityButton.height - badge.pillHeight - COST_MARGIN)
    }

    fun select() {
        if (findViewByName(ABILITY_SELECTION) != null) return
        val abilityButton = this
        val selection =
            Container().apply {
                name = ABILITY_SELECTION
                roundRect(
                    Size(abilityButton.width + 2 * BAND_THICKNESS, abilityButton.height + 2 * BAND_THICKNESS),
                    RectCorners(HudStyle.SLOT_RADIUS + BAND_THICKNESS),
                    fill = SELECTION_BAND,
                ) { xy(-BAND_THICKNESS, -BAND_THICKNESS) }
                roundRect(abilityButton.size, RectCorners(HudStyle.SLOT_RADIUS), fill = SELECTION_RING)
            }
        addChildAt(selection, abilityIconView.index)
        abilityIconView.inset = SELECTION_THICKNESS
    }

    fun unselect() {
        findViewByName(ABILITY_SELECTION)?.removeFromParent()
        abilityIconView.inset = 0.0
    }

    fun hide() {
        visible = false
    }

    interface Delegate {
        fun abilitySelected(abilityId: String)
    }
}
