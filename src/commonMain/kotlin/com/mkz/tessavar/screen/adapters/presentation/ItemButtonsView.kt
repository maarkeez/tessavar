package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.shared.adapters.presentation.GameButton
import com.mkz.tessavar.shared.adapters.presentation.HudStyle
import com.mkz.tessavar.shared.adapters.presentation.gameButton
import korlibs.image.color.RGBA
import korlibs.korge.input.onClick
import korlibs.korge.ui.UIButton
import korlibs.korge.ui.uiHorizontalStack
import korlibs.korge.view.Container
import korlibs.math.geom.Size

class ItemButtonsView(
    actions: List<Button>,
) : Container() {
    companion object {
        private const val WIDTH = HudStyle.CONTENT_WIDTH
        private const val SPACING = 10.0
    }

    data class Button(
        val label: String,
        val isEnabled: Boolean = true,
        val color: RGBA = GameButton.GREY,
        val pressedColor: RGBA = GameButton.GREY_OVER,
        val onSelected: () -> Unit,
    )

    internal var gameButtons: List<GameButton> = emptyList()

    init {
        uiHorizontalStack(padding = SPACING) {
            x = HudStyle.SCREEN_MARGIN
            val buttonWidth = (WIDTH - SPACING * (actions.size - 1)) / actions.size
            gameButtons =
                actions.map { action ->
                    gameButton(action.label, Size(buttonWidth, UIButton.DEFAULT_SIZE.height), action.color, action.pressedColor) {
                        enabled = action.isEnabled
                        onClick { action.onSelected() }
                    }
                }
        }
    }
}
