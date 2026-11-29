package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.shared.adapters.presentation.GameButton
import com.mkz.tessavar.shared.adapters.presentation.HudFonts
import com.mkz.tessavar.shared.adapters.presentation.HudStyle
import com.mkz.tessavar.shared.adapters.presentation.gameButton
import korlibs.image.color.Colors
import korlibs.image.color.RGBA
import korlibs.image.font.Font
import korlibs.korge.input.SwipeDirection
import korlibs.korge.input.onClick
import korlibs.korge.input.onSwipe
import korlibs.korge.ui.UIContainer
import korlibs.korge.view.Container
import korlibs.korge.view.Text
import korlibs.korge.view.container
import korlibs.korge.view.image
import korlibs.korge.view.position
import korlibs.korge.view.roundRect
import korlibs.korge.view.solidRect
import korlibs.korge.view.xy
import korlibs.math.geom.RectCorners
import korlibs.math.geom.Size

/**
 * The cooking panel, in the HUD in place of the battle unit info: the owner stepper, as in the inventory, with the
 * campfire where the inventory's Close is, then a row per dish with its icon, name and heal, and each ingredient's icon
 * with what the party member stores of what the recipe needs, red while missing. A dish that can not be cooked is faded.
 */
open class CookingPanelView(
    private val resourcesLoader: GameSceneResourcesLoader,
    private val messages: Messages,
) : Container() {
    companion object {
        const val DISH = "DISH"
        const val NAME = "NAME"
        const val HEAL = "HEAL"
        const val INGREDIENT = "INGREDIENT"
        const val COUNT = "COUNT"
        const val SELECTION = "SELECTION"

        const val ROW_HEIGHT = 56.0
        const val ROW_SPACING = 6.0
        const val FADED_ALPHA = 0.5
        const val SWIPE_THRESHOLD = InventoryView.SWIPE_THRESHOLD

        private const val SCREEN_WIDTH = HudStyle.CONTENT_WIDTH + 2 * HudStyle.SCREEN_MARGIN
        private const val WIDTH = HudStyle.CONTENT_WIDTH
        private const val HEIGHT = 300.0
        private const val BAR_HEIGHT = 32.0
        private const val ARROW_WIDTH = 40.0
        private const val TITLE_SPACING = 10.0
        private const val CAMPFIRE_WIDTH = 80.0
        private const val TITLE_LINE_WIDTH = WIDTH - CAMPFIRE_WIDTH
        private const val TEXT_HEIGHT = 20.0
        private const val TEXT_WIDTH = TITLE_LINE_WIDTH - 2 * ARROW_WIDTH - 3 * TITLE_SPACING
        private const val ROWS_Y = BAR_HEIGHT + 10.0
        private const val SELECTION_THICKNESS = 3.0
        private const val DISH_SCALE = 3.0
        private const val DISH_INSET = 4.0
        private const val TEXT_X = 62.0
        private const val NAME_Y = 9.0
        private const val HEAL_Y = 30.0
        private const val INGREDIENT_SCALE = 2.0
        private const val INGREDIENT_SIZE = 32.0
        private const val INGREDIENT_GAP = 4.0
        private const val INGREDIENT_SPACING = 12.0
        private const val RIGHT_PADDING = 10.0
    }

    data class Owner(
        val name: String,
        val partyIndex: Int,
        val partySize: Int,
    )

    data class Ingredient(
        val lootableItemId: String,
        val stored: Int,
        val count: Int,
    ) {
        val isMissing: Boolean get() = stored < count
    }

    data class Dish(
        val dishId: String,
        val name: String,
        val heal: Int?,
        val ingredients: List<Ingredient>,
        val isCookable: Boolean,
    )

    interface Delegate {
        fun cookingDishSelected(index: Int)

        fun cookingOwnerStepped(step: Int)
    }

    private var delegate: Delegate? = null
    private var dishes: List<Dish> = emptyList()
    private var selectedIndex: Int? = null

    internal val previousOwnerButton: GameButton
    internal val nextOwnerButton: GameButton
    internal val ownerNameView = UnitNameView(Size(TEXT_WIDTH, TEXT_HEIGHT))
    internal val campfireView = UnitNameView(Size(CAMPFIRE_WIDTH, TEXT_HEIGHT))
    internal val rows = Container()

    init {
        solidRect(Size(SCREEN_WIDTH, HEIGHT), Colors.TRANSPARENT)
        val titleLine = UIContainer(Size(WIDTH, BAR_HEIGHT)).position(HudStyle.SCREEN_MARGIN, 0.0)
        addChild(titleLine)
        previousOwnerButton = titleLine.gameButton("<", Size(ARROW_WIDTH, BAR_HEIGHT)) { onClick { delegate?.cookingOwnerStepped(-1) } }
        titleLine.addChild(ownerNameView.position(ARROW_WIDTH + TITLE_SPACING, (BAR_HEIGHT - TEXT_HEIGHT) / 2))
        nextOwnerButton =
            titleLine.gameButton(">", Size(ARROW_WIDTH, BAR_HEIGHT)) { onClick { delegate?.cookingOwnerStepped(1) } }.position(TITLE_LINE_WIDTH - TITLE_SPACING - ARROW_WIDTH, 0.0)
        campfireView.alignTextToRight()
        campfireView.display(messages[UiMessage.COOKING_TITLE])
        titleLine.addChild(campfireView.position(TITLE_LINE_WIDTH, (BAR_HEIGHT - TEXT_HEIGHT) / 2))
        addChild(rows.position(HudStyle.SCREEN_MARGIN, ROWS_Y))
        onSwipe(threshold = SWIPE_THRESHOLD) { swipe ->
            when (swipe.direction) {
                SwipeDirection.LEFT -> swiped(-1)
                SwipeDirection.RIGHT -> swiped(1)
                else -> Unit
            }
        }
    }

    open fun setDelegate(delegate: Delegate) {
        this.delegate = delegate
    }

    internal fun swiped(step: Int) {
        delegate?.cookingOwnerStepped(step)
    }

    open fun display(
        owner: Owner,
        dishes: List<Dish>,
    ) {
        ownerNameView.display(owner.name)
        previousOwnerButton.enabled = owner.partyIndex > 0
        nextOwnerButton.enabled = owner.partyIndex < owner.partySize - 1
        this.dishes = dishes
        selectedIndex = null
        displayRows()
    }

    open fun selectDish(index: Int?) {
        selectedIndex = index
        displayRows()
    }

    private fun displayRows() {
        rows.removeChildren()
        dishes.forEachIndexed { index, dish ->
            val row = row(dish, isSelected = index == selectedIndex).position(0.0, index * (ROW_HEIGHT + ROW_SPACING))
            row.onClick { delegate?.cookingDishSelected(index) }
            rows.addChild(row)
        }
    }

    private fun row(
        dish: Dish,
        isSelected: Boolean,
    ): Container =
        Container().apply {
            roundRect(Size(WIDTH, ROW_HEIGHT), RectCorners(HudStyle.SLOT_RADIUS), fill = if (isSelected) HudStyle.SELECTION else HudStyle.EMPTY_STORAGE_SPACE)
            if (isSelected) {
                roundRect(
                    Size(WIDTH - 2 * SELECTION_THICKNESS, ROW_HEIGHT - 2 * SELECTION_THICKNESS),
                    RectCorners(HudStyle.SLOT_RADIUS - SELECTION_THICKNESS),
                    fill = HudStyle.SELECTED_ROW,
                ) {
                    name = SELECTION
                    xy(SELECTION_THICKNESS, SELECTION_THICKNESS)
                }
            }
            val iconAlpha = if (dish.isCookable) 1.0 else FADED_ALPHA
            item(dish.dishId, DISH, DISH_SCALE, iconAlpha).xy(DISH_INSET, DISH_INSET)
            text(dish.name, NAME, HudFonts.TITLE, if (dish.isCookable) HudStyle.TEXT else HudStyle.DISABLED_LABEL).xy(TEXT_X, NAME_Y)
            dish.heal?.let { heal ->
                text(messages[UiMessage.COOKING_HEALS, "heal" to heal], HEAL, HudFonts.BODY, if (dish.isCookable) HudStyle.MUTED else HudStyle.DISABLED_LABEL).xy(TEXT_X, HEAL_Y)
            }
            var right = WIDTH - RIGHT_PADDING
            dish.ingredients.reversed().forEach { ingredient ->
                val count = text("${ingredient.stored}/${ingredient.count}", COUNT, HudFonts.TITLE, if (ingredient.isMissing) HudStyle.LOSS else HudStyle.TEXT)
                right -= count.width
                count.xy(right, (ROW_HEIGHT - count.height) / 2)
                right -= INGREDIENT_GAP + INGREDIENT_SIZE
                item(ingredient.lootableItemId, INGREDIENT, INGREDIENT_SCALE, iconAlpha).xy(right, (ROW_HEIGHT - INGREDIENT_SIZE) / 2)
                right -= INGREDIENT_SPACING
            }
        }

    // A missing image leaves its place empty, so the texts keep theirs.
    private fun Container.item(
        lootableItemId: String,
        viewName: String,
        itemScale: Double,
        itemAlpha: Double,
    ): Container =
        container {
            name = viewName
            alpha = itemAlpha
            resourcesLoader.bitmapOrNull("lootableItem/$lootableItemId.png")?.let { bitmap ->
                image(bitmap) {
                    smoothing = false
                    scale = itemScale
                }
            }
        }

    private fun Container.text(
        value: String,
        viewName: String,
        font: Font,
        color: RGBA,
    ): Text =
        Text(value, font = font, textSize = HudStyle.BODY, color = color).also { text ->
            text.name = viewName
            addChild(text)
        }
}
