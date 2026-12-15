package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.shared.adapters.presentation.GameButton
import com.mkz.tessavar.shared.adapters.presentation.HudStyle
import com.mkz.tessavar.shared.adapters.presentation.gameButton
import korlibs.image.color.Colors
import korlibs.korge.input.SwipeDirection
import korlibs.korge.input.onClick
import korlibs.korge.input.onDown
import korlibs.korge.input.onSwipe
import korlibs.korge.ui.UIContainer
import korlibs.korge.ui.uiHorizontalStack
import korlibs.korge.ui.uiSpacing
import korlibs.korge.ui.uiVerticalStack
import korlibs.korge.view.Container
import korlibs.korge.view.position
import korlibs.korge.view.solidRect
import korlibs.math.geom.Size

open class InventoryView(
    resourcesLoader: GameSceneResourcesLoader,
    private val messages: Messages,
) : Container() {
    companion object {
        const val STORAGE_SPACES = 12
        const val STORAGE_SPACES_PER_ROW = 6
        private const val STORAGE_SPACE_SIZE = 56.0
        private const val STORAGE_SPACE_SPACING = 6.0
        private const val SCREEN_WIDTH = HudStyle.CONTENT_WIDTH + 2 * HudStyle.SCREEN_MARGIN
        private const val WIDTH = HudStyle.CONTENT_WIDTH
        private const val PADDING = 10.0
        private const val BAR_HEIGHT = 32.0
        private const val CLOSE_WIDTH = 80.0
        private const val ARROW_WIDTH = 40.0
        private const val TITLE_SPACING = 10.0
        private const val TITLE_LINE_WIDTH = WIDTH - CLOSE_WIDTH
        private const val TEXT_HEIGHT = 20.0

        private const val TEXT_WIDTH = TITLE_LINE_WIDTH - 2 * ARROW_WIDTH - 3 * TITLE_SPACING
        private const val STORAGE_SPACES_Y = BAR_HEIGHT + PADDING
        private const val HEIGHT = STORAGE_SPACES_Y + 2 * STORAGE_SPACE_SIZE + STORAGE_SPACE_SPACING
        private const val ITEM_INFO_Y = HEIGHT + PADDING

        const val SWIPE_THRESHOLD = 40.0
    }

    data class StorageSpace(
        val lootableItemId: String,
        val isEquipped: Boolean,
    )

    data class Owner(
        val name: String,
        val partyIndex: Int,
        val partySize: Int,
        val canGiveGold: Boolean,
    )

    interface Delegate {
        fun storageSpaceSelected(index: Int)

        fun inventoryOwnerStepped(step: Int)

        fun inventoryClosed()

        fun goldSelected()
    }

    private var delegate: Delegate? = null

    private var isPressedSinceDisplayed = false
    internal lateinit var previousOwnerButton: GameButton
    internal lateinit var nextOwnerButton: GameButton
    internal lateinit var titleView: UnitNameView
    internal lateinit var goldView: UnitNameView
    internal lateinit var goldButton: GoldButtonView
    internal lateinit var closeButton: GameButton
    internal val storageSpaceViews: List<StorageSpaceView> = List(STORAGE_SPACES) { StorageSpaceView(Size(STORAGE_SPACE_SIZE, STORAGE_SPACE_SIZE), resourcesLoader) }

    private val storageSpaceRows = mutableListOf<UIContainer>()

    internal val itemInfoView = ItemInfoView(WIDTH, resourcesLoader, messages)
    internal val abilityInfoView = AbilityInfoView(WIDTH, resourcesLoader, messages)

    init {
        solidRect(Size(SCREEN_WIDTH, HEIGHT), Colors.TRANSPARENT)
        uiVerticalStack(padding = PADDING) {
            x = HudStyle.SCREEN_MARGIN
            uiHorizontalStack {
                addChild(titleLine())
                closeButton = button(messages[UiMessage.INVENTORY_CLOSE], CLOSE_WIDTH) { delegate?.inventoryClosed() }
            }
            storageSpaceViews.chunked(STORAGE_SPACES_PER_ROW).forEachIndexed { rowIndex, rowStorageSpaces ->
                if (rowIndex > 0) uiSpacing(Size(0.0, STORAGE_SPACE_SPACING - 2 * PADDING))
                val row = UIContainer(Size(WIDTH, STORAGE_SPACE_SIZE))
                rowStorageSpaces.forEachIndexed { columnIndex, storageSpaceView -> storageSpaceView.x = columnIndex * (STORAGE_SPACE_SIZE + STORAGE_SPACE_SPACING) }
                rowStorageSpaces.forEach(row::addChild)
                storageSpaceRows += row
                addChild(row)
            }
        }
        storageSpaceViews.forEachIndexed { index, storageSpaceView -> storageSpaceView.setOnSelected { delegate?.storageSpaceSelected(index) } }
        onDown { isPressedSinceDisplayed = true }
        onSwipe(threshold = SWIPE_THRESHOLD) { swipe ->
            if (!isPressedSinceDisplayed) return@onSwipe
            when (swipe.direction) {
                SwipeDirection.LEFT -> swiped(-1)
                SwipeDirection.RIGHT -> swiped(1)
                else -> Unit
            }
        }
        addChild(itemInfoView.position(HudStyle.SCREEN_MARGIN, ITEM_INFO_Y))
        addChild(abilityInfoView.position(HudStyle.SCREEN_MARGIN, STORAGE_SPACES_Y))
        itemInfoView.setOnTaughtAbilityTapped(::openAbilityInfo)
        abilityInfoView.setOnTapped(::closeAbilityInfo)
        displayTitle(owner = null)
    }

    open fun setDelegate(delegate: Delegate) {
        this.delegate = delegate
    }

    internal fun swiped(step: Int) {
        delegate?.inventoryOwnerStepped(step)
    }

    open fun display(
        storageSpaces: List<StorageSpace>,
        gold: Int,
        owner: Owner? = null,
    ) {
        isPressedSinceDisplayed = false
        hideItemInfo()
        displayTitle(owner)
        displayGold(gold, owner)
        storageSpaceViews.forEachIndexed { index, storageSpaceView ->
            val storageSpace = storageSpaces.getOrNull(index)
            storageSpaceView.display(lootableItemId = storageSpace?.lootableItemId, isEquipped = storageSpace?.isEquipped ?: false)
        }
    }

    open fun displayItemInfo(itemInfo: ItemInfoView.ItemInfo) {
        closeAbilityInfo()
        itemInfoView.display(itemInfo)
    }

    open fun hideItemInfo() {
        closeAbilityInfo()
        itemInfoView.hide()
    }

    internal fun openAbilityInfo(ability: AbilityInfoView.AbilityInfo) {
        storageSpaceRows.forEach { row -> row.visible = false }
        itemInfoView.visible = false
        abilityInfoView.display(ability)
    }

    private fun closeAbilityInfo() {
        abilityInfoView.hide()
        storageSpaceRows.forEach { row -> row.visible = true }
        itemInfoView.visible = itemInfoView.itemInfo != null
    }

    open fun selectStorageSpace(index: Int?) {
        storageSpaceViews.forEachIndexed { storageSpaceIndex, storageSpaceView -> if (storageSpaceIndex == index) storageSpaceView.select() else storageSpaceView.unselect() }
    }

    private fun displayGold(
        gold: Int,
        owner: Owner?,
    ) {
        goldView.display(messages.gold(gold))
        goldButton.visible = owner != null
        if (owner == null) return
        goldView.hide()
        goldButton.display(messages.gold(gold), isFaded = !owner.canGiveGold)
        goldButton.position(goldView.x + TEXT_WIDTH - goldButton.buttonWidth, (BAR_HEIGHT - GoldButtonView.HEIGHT) / 2)
    }

    private fun displayTitle(owner: Owner?) {
        val hasArrows = owner != null
        previousOwnerButton.visible = hasArrows
        nextOwnerButton.visible = hasArrows
        previousOwnerButton.enabled = owner != null && owner.partyIndex > 0
        nextOwnerButton.enabled = owner != null && owner.partyIndex < owner.partySize - 1
        titleView.x = if (hasArrows) ARROW_WIDTH + TITLE_SPACING else 0.0
        goldView.x = if (hasArrows) ARROW_WIDTH + TITLE_SPACING else TITLE_LINE_WIDTH - TITLE_SPACING - TEXT_WIDTH
        titleView.display(owner?.name ?: messages[UiMessage.INVENTORY_TITLE])
    }

    private fun titleLine(): UIContainer =
        UIContainer(Size(TITLE_LINE_WIDTH, BAR_HEIGHT)).apply {
            previousOwnerButton = button("<", ARROW_WIDTH) { delegate?.inventoryOwnerStepped(-1) }
            val textY = (BAR_HEIGHT - TEXT_HEIGHT) / 2
            titleView = UnitNameView(Size(TEXT_WIDTH, TEXT_HEIGHT)).position(0.0, textY)
            addChild(titleView)
            goldView = UnitNameView(Size(TEXT_WIDTH, TEXT_HEIGHT)).position(0.0, textY)
            goldView.alignTextToRight()
            addChild(goldView)
            goldButton = GoldButtonView { delegate?.goldSelected() }
            goldButton.visible = false
            addChild(goldButton)
            nextOwnerButton = button(">", ARROW_WIDTH) { delegate?.inventoryOwnerStepped(1) }.position(TITLE_LINE_WIDTH - TITLE_SPACING - ARROW_WIDTH, 0.0)
        }

    private fun Container.button(
        label: String,
        width: Double,
        onSelected: () -> Unit,
    ): GameButton =
        gameButton(label, Size(width, BAR_HEIGHT)) {
            onClick { onSelected() }
        }
}
