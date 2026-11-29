package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.battle.domain.BattleEvent.BattleStarted
import com.mkz.tessavar.battleUnit.adapters.presentation.BattleUnitApi
import com.mkz.tessavar.battlefield.adapters.presentation.BattlefieldApi
import com.mkz.tessavar.effect.adapters.presentation.EffectApi
import com.mkz.tessavar.effect.domain.Effect.Dto.EffectOutcomeDto
import com.mkz.tessavar.effect.domain.Effect.Dto.TimingDto.TimingTypeDto
import com.mkz.tessavar.inventory.adapters.presentation.InventoryApi
import com.mkz.tessavar.inventory.domain.InventoryEvent.StoredItemsReplaced
import com.mkz.tessavar.lootableItem.adapters.presentation.LootableItemApi
import com.mkz.tessavar.party.adapters.presentation.PartyApi
import com.mkz.tessavar.recipe.adapters.presentation.RecipeApi
import com.mkz.tessavar.recipe.domain.Recipe
import com.mkz.tessavar.shared.domain.EventBus
import com.mkz.tessavar.shared.domain.Subscription
import com.mkz.tessavar.shared.domain.subscribe

/**
 * The cooking panel, opened on a party member next to a campfire: it lists every recipe with what the party member
 * stores of each ingredient. A dish tapped shows Back and Cook, Cook makes one dish and blinks the cook, and the panel
 * stays open until Back, or a battle, closes it.
 */
class CookingPresenter(
    private val cookingPanelView: CookingPanelView,
    private val battlefieldView: BattlefieldView,
    private val callToActionView: CallToActionView,
    private val partyApi: PartyApi,
    private val inventoryApi: InventoryApi,
    private val lootableItemApi: LootableItemApi,
    private val recipeApi: RecipeApi,
    private val battleUnitApi: BattleUnitApi,
    private val battlefieldApi: BattlefieldApi,
    private val effectApi: EffectApi,
    private val messages: Messages,
    private val timeline: GameSceneTimeline,
    eventBus: EventBus,
) : CookingPanelView.Delegate {
    private var partyMemberIds: List<String> = emptyList()
    private var cookIndex = 0
    private var recipes: List<Recipe.Dto> = emptyList()
    private var selectedIndex: Int? = null
    private var onBack: (() -> Unit)? = null

    val isOpen: Boolean get() = onBack != null

    private val subscriptions =
        listOf(
            eventBus.subscribe<StoredItemsReplaced> { event ->
                if (!isOpen || event.battleUnitId != cookId()) return@subscribe
                timeline.play { displayPanel(keepsSelection = true) }
                blinkCook(event.battleUnitId)
            },
            eventBus.subscribe<BattleStarted> { timeline.play { close() } },
        )

    init {
        cookingPanelView.visible = false
        cookingPanelView.setDelegate(this)
    }

    fun dispose() {
        subscriptions.forEach(Subscription::dispose)
    }

    suspend fun open(
        battleUnitId: String,
        onBack: () -> Unit,
    ) {
        partyMemberIds = partyApi.searchParty()?.battleUnitIds.orEmpty()
        cookIndex = partyMemberIds.indexOf(battleUnitId).takeIf { index -> index >= 0 } ?: return
        this.onBack = onBack
        displayPanel(keepsSelection = false)
        cookingPanelView.visible = true
        highlightCook()
    }

    fun close() {
        if (!isOpen) return
        onBack = null
        partyMemberIds = emptyList()
        recipes = emptyList()
        selectedIndex = null
        cookingPanelView.visible = false
        battlefieldView.resetTiles()
    }

    private fun cookId(): String? = partyMemberIds.getOrNull(cookIndex)

    private fun displayPanel(keepsSelection: Boolean) {
        val cookId = cookId() ?: return
        val storedItems = inventoryApi.searchInventoryByBattleUnitId(cookId)?.storedItems.orEmpty()
        recipes = recipeApi.searchRecipes()
        val dishes =
            recipes.map { recipe ->
                CookingPanelView.Dish(
                    dishId = recipe.dishId,
                    name = messages.lootableItemName(recipe.dishId),
                    heal = healOf(recipe.dishId),
                    ingredients =
                        recipe.ingredients.map { (lootableItemId, count) ->
                            CookingPanelView.Ingredient(lootableItemId, stored = storedItems.count { storedItem -> storedItem == lootableItemId }, count = count)
                        },
                    isCookable = recipeApi.searchCookRefusal(cookId, recipe.dishId) == null,
                )
            }
        val cookName = battleUnitApi.searchBattleUnitById(cookId)?.let { battleUnit -> messages.unitName(battleUnit.unitId) }.orEmpty()
        cookingPanelView.display(CookingPanelView.Owner(cookName, partyIndex = cookIndex, partySize = partyMemberIds.size), dishes)
        val selected = selectedIndex?.takeIf { index -> keepsSelection && index in recipes.indices }
        if (selected == null) clearSelection() else selectDish(selected)
    }

    // What the dish heals at once, as the healing of its immediate heal effect.
    private fun healOf(dishId: String): Int? =
        lootableItemApi
            .searchLootableItemById(dishId)
            ?.lootType
            ?.consumable
            ?.effectIds
            .orEmpty()
            .mapNotNull { effectId -> effectApi.searchEffectById(effectId) }
            .firstOrNull { effect -> effect.outcome.type == EffectOutcomeDto.TypeDto.HEAL && effect.timing.type == TimingTypeDto.IMMEDIATELY }
            ?.outcome
            ?.heal
            ?.healing

    private fun clearSelection() {
        selectedIndex = null
        cookingPanelView.selectDish(null)
        callToActionView.displayButtons(listOf(backAction()))
    }

    private fun selectDish(index: Int) {
        val cookId = cookId() ?: return
        val recipe = recipes.getOrNull(index) ?: return
        selectedIndex = index
        cookingPanelView.selectDish(index)
        val canCook = recipeApi.searchCookRefusal(cookId, recipe.dishId) == null
        val cookAction =
            if (canCook) {
                ButtonRowView.Action(messages[UiMessage.COOKING_COOK], PrimaryButton.COLOR, PrimaryButton.PRESSED_COLOR) { whenIdle { cook() } }
            } else {
                ButtonRowView.Action(messages[UiMessage.COOKING_MISSING], isEnabled = false) {}
            }
        callToActionView.displayButtons(listOf(backAction(), cookAction))
    }

    private fun backAction() = ButtonRowView.Action(messages[UiMessage.COOKING_BACK]) { whenIdle { back() } }

    private fun back() {
        val onBack = onBack ?: return
        timeline.play {
            close()
            onBack()
        }
    }

    private fun cook() {
        val cookId = cookId() ?: return
        val recipe = selectedIndex?.let(recipes::getOrNull) ?: return
        if (recipeApi.searchCookRefusal(cookId, recipe.dishId) != null) return
        recipeApi.cookDish(cookId, recipe.dishId)
    }

    private suspend fun highlightCook() {
        val position = cookId()?.let { cookId -> battlefieldApi.searchPosition(cookId) } ?: return
        battlefieldView.resetTiles()
        battlefieldView.displayTileSelection(position.row, position.column)
        battlefieldView.scrollToTile(position.row, position.column)
    }

    private fun blinkCook(battleUnitId: String) {
        val cook = battleUnitApi.searchBattleUnitById(battleUnitId) ?: return
        val position = battlefieldApi.searchPosition(battleUnitId) ?: return
        timeline.playAlongside { battlefieldView.blinkBattleUnit(row = position.row, column = position.column, unitId = cook.unitId) }
    }

    private fun switchCook(partyIndex: Int) =
        whenIdle {
            if (partyIndex !in partyMemberIds.indices || partyIndex == cookIndex) return@whenIdle
            timeline.play {
                cookIndex = partyIndex
                displayPanel(keepsSelection = false)
                highlightCook()
            }
        }

    private fun whenIdle(action: () -> Unit) {
        if (!timeline.isPlaying && isOpen) action()
    }

    override fun cookingDishSelected(index: Int) =
        whenIdle {
            timeline.play { if (index == selectedIndex) clearSelection() else selectDish(index) }
        }

    override fun cookingOwnerStepped(step: Int) = switchCook(cookIndex + step)
}
