package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.battle.domain.BattleEvent.BattleStarted
import com.mkz.tessavar.battleUnit.usecases.services.BattleUnitLoader.Deployment
import com.mkz.tessavar.building.domain.BuildingMother.building
import com.mkz.tessavar.effect.domain.EffectMother.healEffect
import com.mkz.tessavar.lootDrop.domain.LootDropMother.lootDrop
import com.mkz.tessavar.lootTable.domain.LootTableMother.lootTable
import com.mkz.tessavar.lootTable.domain.LootTableMother.nothingEntry
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.consumable
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.consumableLootableItem
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.ingredientLootableItem
import com.mkz.tessavar.player.domain.Player.Dto.PlayerTypeDto.CPU
import com.mkz.tessavar.player.domain.Player.Dto.PlayerTypeDto.HUMAN
import com.mkz.tessavar.player.domain.PlayerMother.player
import com.mkz.tessavar.recipe.domain.Recipe
import com.mkz.tessavar.screen.adapters.presentation.GameSceneTimelineMother.gameSceneTimeline
import com.mkz.tessavar.shared.adapters.presentation.HudStyle
import com.mkz.tessavar.shared.adapters.presentation.SubdomainApis
import com.mkz.tessavar.terrain.domain.TerrainMother.terrainThatCanBeOccupied
import com.mkz.tessavar.unit.domain.UnitMother.unit
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class CookingPresenterTest {
    private val apis =
        SubdomainApis(
            terrains = listOf(terrainThatCanBeOccupied(id = "sand").toDto()),
            effects = listOf(healEffect(id = "bat-wing-skewer-heal", healing = 20).toDto(), healEffect(id = "rat-stew-heal", healing = 50).toDto()),
            lootableItems =
                listOf(
                    ingredientLootableItem(id = "bat-wing").toDto(),
                    ingredientLootableItem(id = "rat-meat").toDto(),
                    consumableLootableItem(id = "bat-wing-skewer", consumable = consumable(effectIds = setOf("bat-wing-skewer-heal"))).toDto(),
                    consumableLootableItem(id = "rat-stew", consumable = consumable(effectIds = setOf("rat-stew-heal"))).toDto(),
                ),
            units = listOf(unit(id = "hero").toDto(), unit(id = "viking-warrior").toDto(), unit(id = "bat").toDto()),
            players = listOf(player(id = "human", type = HUMAN).toDto(), player(id = "cpu", type = CPU).toDto()),
            tiles = List(3) { List(3) { "sand" } },
            deployments =
                listOf(
                    Deployment(battleUnitId = "hero-1", unitId = "hero", playerId = "human", row = 1, column = 1),
                    Deployment(battleUnitId = "viking-1", unitId = "viking-warrior", playerId = "human", row = 2, column = 1),
                ),
            lootTables = listOf(lootTable(id = "bat-loot", entries = listOf(nothingEntry())).toDto()),
            lootDrops = listOf(lootDrop(unitId = "bat", lootTableIds = listOf("bat-loot")).toDto()),
            buildings = listOf(building(id = "campfire-1", buildingId = "campfire", row = 0, column = 1, campfire = true).toDto()),
            recipes =
                listOf(
                    Recipe.Dto(dishId = "rat-stew", ingredients = mapOf("rat-meat" to 2)),
                    Recipe.Dto(dishId = "bat-wing-skewer", ingredients = mapOf("bat-wing" to 2)),
                ),
            explore = true,
        ).also(SubdomainApis::initialise)
    private val eventBus = apis.eventBus
    private val messages = MessagesMother.messages()
    private val cookingPanelView = CookingPanelView(GameSceneResourcesLoader(), messages)
    private val battlefieldView = FakeBattlefieldView()
    private val callToActionView = FakeCallToActionView()
    private val timeline = gameSceneTimeline()
    private val presenter =
        CookingPresenter(
            cookingPanelView,
            battlefieldView,
            callToActionView,
            apis.partyApi,
            apis.inventoryApi,
            apis.lootableItemApi,
            apis.recipeApi,
            apis.battleUnitApi,
            apis.battlefieldApi,
            apis.effectApi,
            messages,
            timeline,
            eventBus,
        )

    private var backCount = 0

    private fun store(
        battleUnitId: String,
        vararg lootableItemIds: String,
    ) {
        lootableItemIds.forEach { lootableItemId ->
            apis.lootDropApi.dropItemWithoutRolling(unitId = "bat", lootableItemId = lootableItemId, row = 1, column = 1)
            apis.inventoryApi.storeLootedItem(battleUnitId = battleUnitId, lootableItemId = lootableItemId, row = 1, column = 1)
        }
        eventBus.dispatch()
    }

    private fun open(battleUnitId: String = "hero-1") = timeline.play { presenter.open(battleUnitId) { backCount++ } }

    private fun action(): Pair<String, Boolean>? = callToActionView.displayedActions?.getOrNull(1)?.let { action -> action.label to action.isEnabled }

    @Test
    fun `Init should hide the cooking panel when it is created`() {
        // Then
        cookingPanelView.visible.shouldBeFalse()
        presenter.isOpen.shouldBeFalse()
    }

    @Test
    fun `Open should list every recipe for the party member's stored items`() {
        // Given
        store("hero-1", "bat-wing")
        // When
        open()
        // Then
        presenter.isOpen.shouldBeTrue()
        cookingPanelView.visible.shouldBeTrue()
        cookingPanelView.ownerName() shouldBe messages.unitName("hero")
        cookingPanelView.ownerArrowsEnabled() shouldBe (false to true)
        cookingPanelView.rowCount() shouldBe 2
        cookingPanelView.dishName(0) shouldBe messages.lootableItemName("bat-wing-skewer")
        cookingPanelView.healText(0) shouldBe "Heals 20 HP."
        cookingPanelView.counts(0).shouldContainExactly("1/2")
        cookingPanelView.healText(1) shouldBe "Heals 50 HP."
        cookingPanelView.counts(1).shouldContainExactly("0/2")
        cookingPanelView.dishNameColor(0) shouldBe HudStyle.DISABLED_LABEL
        callToActionView.actionLabels().shouldContainExactly("Back")
        battlefieldView.tileSelections.last() shouldBe TilePosition(row = 1, column = 1)
        battlefieldView.scrolledToTiles.last() shouldBe TilePosition(row = 1, column = 1)
    }

    @Test
    fun `SelectDish should show Cook faded and reading Missing when the party member misses an ingredient`() {
        // Given
        store("hero-1", "bat-wing")
        open()
        // When
        presenter.cookingDishSelected(0)
        // Then
        cookingPanelView.selectedRows().shouldContainExactly(0)
        action() shouldBe ("Missing" to false)
    }

    @Test
    fun `Cook should cook the dish, display the panel again and blink the cook when the party member can cook`() {
        // Given
        store("viking-1", "bat-wing", "bat-wing")
        open()
        presenter.cookingOwnerStepped(1)
        presenter.cookingDishSelected(0)
        action() shouldBe ("Cook" to true)
        // When
        callToActionView.chooseAction("Cook")
        eventBus.dispatch()
        // Then
        apis.inventoryApi
            .searchInventoryByBattleUnitId("viking-1")
            ?.storedItems
            .shouldBe(listOf("bat-wing-skewer"))
        cookingPanelView.ownerName() shouldBe messages.unitName("viking-warrior")
        cookingPanelView.counts(0).shouldContainExactly("0/2")
        cookingPanelView.selectedRows().shouldContainExactly(0)
        action() shouldBe ("Missing" to false)
        battlefieldView.blinkedBattleUnits.last() shouldBe FakeBattlefieldView.BattleUnitAt(row = 2, column = 1, unitId = "viking-warrior")
    }

    @Test
    fun `CookingOwnerStepped should display the next party member's stored items and clear the dish selected`() {
        // Given
        store("viking-1", "bat-wing", "bat-wing")
        open()
        presenter.cookingDishSelected(0)
        // When
        presenter.cookingOwnerStepped(1)
        // Then
        cookingPanelView.counts(0).shouldContainExactly("2/2")
        cookingPanelView.selectedRows().shouldBeEmpty()
        callToActionView.actionLabels().shouldContainExactly("Back")
        battlefieldView.tileSelections.last() shouldBe TilePosition(row = 2, column = 1)
    }

    @Test
    fun `Back should close the panel and go back to where it was opened`() {
        // Given
        open()
        // When
        callToActionView.chooseAction("Back")
        // Then
        presenter.isOpen.shouldBeFalse()
        cookingPanelView.visible.shouldBeFalse()
        backCount shouldBe 1
    }

    @Test
    fun `BattleStarted should close the panel when a battle starts while it is open`() {
        // Given
        open()
        // When
        eventBus.publish(BattleStarted)
        eventBus.dispatch()
        // Then
        presenter.isOpen.shouldBeFalse()
        cookingPanelView.visible.shouldBeFalse()
        backCount shouldBe 0
    }
}
