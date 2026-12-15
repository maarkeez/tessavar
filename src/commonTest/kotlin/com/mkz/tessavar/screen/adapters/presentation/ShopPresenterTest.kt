package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.ability.domain.Ability.Dto.EffectTargetDto.Type.TARGETED_TILE
import com.mkz.tessavar.ability.domain.Ability.Dto.TargetingDto.VACANT_TILE_ADJACENT_TO_ANOTHER_BATTLE_UNIT
import com.mkz.tessavar.ability.domain.AbilityMother.ability
import com.mkz.tessavar.ability.domain.AbilityMother.abilityEffect
import com.mkz.tessavar.battleUnit.usecases.services.BattleUnitLoader.Deployment
import com.mkz.tessavar.effect.domain.EffectMother.healEffect
import com.mkz.tessavar.effect.domain.EffectMother.increaseMaximumHealthEffect
import com.mkz.tessavar.effect.domain.EffectMother.learnAbilityEffect
import com.mkz.tessavar.effect.domain.EffectMother.teleportEffect
import com.mkz.tessavar.lootableItem.domain.LootableItem.Dto.LootTypeDto.EquippableDto.EquipmentZoneDto.WEAPON
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.consumable
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.consumableLootableItem
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.equippable
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.equippableLootableItem
import com.mkz.tessavar.npc.domain.NpcMother.npc
import com.mkz.tessavar.player.domain.Player.Dto.PlayerTypeDto.CPU
import com.mkz.tessavar.player.domain.Player.Dto.PlayerTypeDto.HUMAN
import com.mkz.tessavar.player.domain.PlayerMother.player
import com.mkz.tessavar.screen.adapters.presentation.GameSceneTimelineMother.gameSceneTimeline
import com.mkz.tessavar.screen.adapters.presentation.GameSceneTimelineMother.playLongStep
import com.mkz.tessavar.screen.adapters.presentation.ShopView.Mode
import com.mkz.tessavar.shared.adapters.presentation.GameButton
import com.mkz.tessavar.shared.adapters.presentation.SubdomainApis
import com.mkz.tessavar.terrain.domain.TerrainMother.terrainThatCanBeOccupied
import com.mkz.tessavar.unit.domain.UnitMother.unit
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class ShopPresenterTest {
    private val merchant = npc(id = "merchant", row = 0, column = 1, stock = listOf("health-potion", "hammer", "teleport-essence")).toDto()
    private val apis =
        SubdomainApis(
            terrains = listOf(terrainThatCanBeOccupied(id = "sand").toDto()),
            effects =
                listOf(
                    healEffect(id = "cure").toDto(),
                    increaseMaximumHealthEffect(id = "sturdy").toDto(),
                    teleportEffect(id = "teleport").toDto(),
                    learnAbilityEffect(id = "learn-teleport", abilityId = "teleport").toDto(),
                ),
            abilities =
                listOf(
                    ability(
                        id = "teleport",
                        abilityEffects = listOf(abilityEffect(effectId = "teleport", target = TARGETED_TILE)),
                        targeting = VACANT_TILE_ADJACENT_TO_ANOTHER_BATTLE_UNIT,
                        range = 4,
                    ).toDto(),
                ),
            lootableItems =
                listOf(
                    consumableLootableItem(id = "health-potion", price = 10, consumable = consumable(effectIds = setOf("cure"))).toDto(),
                    equippableLootableItem(id = "hammer", price = 50, equippable = equippable(effectIds = setOf("sturdy"), equipmentZone = WEAPON)).toDto(),
                    consumableLootableItem(id = "teleport-essence", price = 10, consumable = consumable(effectIds = setOf("learn-teleport"))).toDto(),
                ),
            units =
                listOf(
                    unit(id = "hero", startingGold = 20, startingAbilities = listOf("teleport")).toDto(),
                    unit(id = "viking-warrior", startingGold = 100, startingAbilities = emptyList()).toDto(),
                ),
            players = listOf(player(id = "human", type = HUMAN).toDto(), player(id = "cpu", type = CPU).toDto()),
            tiles = List(3) { List(3) { "sand" } },
            deployments =
                listOf(
                    Deployment(battleUnitId = "knight-1", unitId = "hero", playerId = "human", row = 1, column = 1),
                    Deployment(battleUnitId = "viking-1", unitId = "viking-warrior", playerId = "human", row = 2, column = 1),
                ),
            npcs = listOf(merchant),
        ).also(SubdomainApis::initialise)
    private val eventBus = apis.eventBus
    private val shopView = ShopView(GameSceneResourcesLoader(), MessagesMother.messages())
    private val battlefieldView = FakeBattlefieldView()
    private val timeline = gameSceneTimeline()
    private val callToActionView = FakeCallToActionView()
    private val presenter =
        ShopPresenter(
            shopView,
            battlefieldView,
            callToActionView,
            apis.partyApi,
            apis.inventoryApi,
            apis.lootableItemApi,
            apis.battleUnitApi,
            apis.battlefieldApi,
            apis.effectApi,
            apis.abilityApi,
            apis.unitApi,
            MessagesMother.messages(),
            timeline,
            eventBus,
        )

    private val knightTile = TilePosition(row = 1, column = 1)
    private val vikingTile = TilePosition(row = 2, column = 1)
    private val merchantTile = TilePosition(row = 0, column = 1)

    private fun openTheShop(mode: Mode = Mode.BUY) {
        apis.partyApi.startExploration()
        eventBus.dispatch()
        apis.npcApi.talkToAdjacentNpc()
        eventBus.dispatch()
        timeline.play { presenter.open(merchant, mode) }
    }

    private fun reopenToSellTheVikingsHammer(beforeReopening: () -> Unit = {}) {
        openTheShop()
        presenter.shopBuyerStepped(1)
        presenter.shopStorageSpaceSelected(1)
        trade()
        presenter.close()
        beforeReopening()
        timeline.play { presenter.open(merchant, Mode.SELL) }
        presenter.shopBuyerStepped(1)
    }

    private fun trade() {
        callToActionView.displayedActions!!.last().onSelected()
        eventBus.dispatch()
    }

    private fun action(): Pair<String, Boolean>? = callToActionView.displayedActions?.getOrNull(1)?.let { action -> action.label to action.isEnabled }

    @Test
    fun `Init should hide the shop when is created`() {
        // Then
        shopView.visible.shouldBeFalse()
        presenter.isOpen.shouldBeFalse()
    }

    @Test
    fun `Open should display the merchant's items to buy, with the leader as buyer, and dim every tile but theirs`() {
        // When
        openTheShop()
        // Then
        presenter.isOpen.shouldBeTrue()
        shopView.visible.shouldBeTrue()
        shopView.buyerText() shouldBe "Mage · 20 G · Inventory 0/12"
        shopView.arrowsEnabled() shouldBe (false to true)
        shopView.hint() shouldBe "Tap an item to buy"
        action().shouldBeNull()
        battlefieldView.tilesNotDimmed.last() shouldBe setOf(knightTile, merchantTile)
        battlefieldView.scrolledToTiles.last() shouldBe knightTile
    }

    @Test
    fun `ShopStorageSpaceSelected should display the item price, and Buy disabled reading why when the buyer can not afford it`() {
        // Given
        openTheShop()
        // When
        presenter.shopStorageSpaceSelected(1)
        // Then
        shopView.selectedStorageSpaceIndexes().shouldContainExactly(1)
        shopView.itemInfo().shouldNotBeNull().itemName() shouldBe "Hammer"
        shopView.itemInfo().shouldNotBeNull().gold() shouldBe "50 G"
        action() shouldBe ("Not enough gold" to false)
    }

    @Test
    fun `ShopStorageSpaceSelected should display the item info with its price when buying, and its sell price when selling`() {
        // Given
        reopenToSellTheVikingsHammer()
        // When
        presenter.shopStorageSpaceSelected(0)
        // Then
        shopView.itemInfo().shouldNotBeNull().gold() shouldBe "25 G"
        // When
        presenter.close()
        timeline.play { presenter.open(merchant, Mode.BUY) }
        presenter.shopStorageSpaceSelected(1)
        // Then
        shopView.itemInfo().shouldNotBeNull().gold() shouldBe "50 G"
        shopView.itemInfo().shouldNotBeNull().type() shouldBe "Weapon"
    }

    @Test
    fun `ShopStorageSpaceSelected should display why the buyer can not learn the ability, with Buy enabled`() {
        // Given
        openTheShop()
        // When
        presenter.shopStorageSpaceSelected(2)
        // Then
        shopView.itemInfo().shouldNotBeNull().reason() shouldBe "Mage already knows Teleport."
        action() shouldBe ("Buy" to true)
        // When
        presenter.shopBuyerStepped(1)
        presenter.shopStorageSpaceSelected(2)
        // Then
        shopView
            .itemInfo()
            .shouldNotBeNull()
            .reason()
            .shouldBeNull()
    }

    @Test
    fun `Open should dim the items the buyer can not afford`() {
        // When
        openTheShop()
        // Then
        shopView.dimmedStorageSpaceIndexes().shouldContainExactly(1)
        // When
        presenter.shopBuyerStepped(1)
        // Then
        shopView.dimmedStorageSpaceIndexes().shouldBeEmpty()
    }

    @Test
    fun `ShopStorageSpaceSelected should clear the selection and display the hint again when an empty storage space is selected`() {
        // Given
        openTheShop()
        presenter.shopStorageSpaceSelected(0)
        // When
        presenter.shopStorageSpaceSelected(5)
        // Then
        shopView.selectedStorageSpaceIndexes().shouldBeEmpty()
        shopView.hint() shouldBe "Tap an item to buy"
        action().shouldBeNull()
    }

    @Test
    fun `ShopStorageSpaceSelected should clear the selection when the selected item is selected again`() {
        // Given
        openTheShop()
        presenter.shopStorageSpaceSelected(0)
        // When
        presenter.shopStorageSpaceSelected(0)
        // Then
        shopView.selectedStorageSpaceIndexes().shouldBeEmpty()
        shopView.hint() shouldBe "Tap an item to buy"
        // When
        presenter.shopStorageSpaceSelected(0)
        // Then
        shopView.selectedStorageSpaceIndexes().shouldContainExactly(0)
    }

    @Test
    fun `ShopBuyerStepped should switch the buyer, clear the selection, dim every tile but the new buyer's and the merchant's, and scroll to it`() {
        // Given
        openTheShop()
        presenter.shopStorageSpaceSelected(0)
        // When
        presenter.shopBuyerStepped(1)
        // Then
        shopView.buyerText() shouldBe "Viking · 100 G · Inventory 0/12"
        shopView.arrowsEnabled() shouldBe (true to false)
        shopView.selectedStorageSpaceIndexes().shouldBeEmpty()
        action().shouldBeNull()
        battlefieldView.tilesNotDimmed.last() shouldBe setOf(vikingTile, merchantTile)
        battlefieldView.scrolledToTiles.last() shouldBe vikingTile
    }

    @Test
    fun `ShopBuyerStepped should stop at the ends of the party`() {
        // Given
        openTheShop()
        // When
        presenter.shopBuyerStepped(-1)
        // Then
        shopView.buyerText() shouldBe "Mage · 20 G · Inventory 0/12"
        // When
        presenter.shopBuyerStepped(1)
        presenter.shopBuyerStepped(1)
        // Then
        shopView.buyerText() shouldBe "Viking · 100 G · Inventory 0/12"
    }

    @Test
    fun `ShopActionSelected should buy the item, keeping it selected with Buy checked again`() {
        // Given
        openTheShop()
        presenter.shopBuyerStepped(1)
        presenter.shopStorageSpaceSelected(1)
        // When
        trade()
        // Then
        shopView.buyerText() shouldBe "Viking · 50 G · Inventory 1/12"
        shopView.selectedStorageSpaceIndexes().shouldContainExactly(1)
        action() shouldBe ("Buy" to true)
        // When
        trade()
        // Then
        shopView.buyerText() shouldBe "Viking · 0 G · Inventory 2/12"
        action() shouldBe ("Not enough gold" to false)
        shopView.dimmedStorageSpaceIndexes().shouldContainExactly(0, 1, 2)
    }

    @Test
    fun `ShopActionSelected should do nothing when the buyer can not afford the item`() {
        // Given
        openTheShop()
        presenter.shopStorageSpaceSelected(1)
        // When
        trade()
        // Then
        shopView.buyerText() shouldBe "Mage · 20 G · Inventory 0/12"
    }

    @Test
    fun `Open should display the buyer's items to sell`() {
        // When
        reopenToSellTheVikingsHammer()
        // Then
        shopView.selectedStorageSpaceIndexes().shouldBeEmpty()
        shopView.hint() shouldBe "Tap an item to sell"
        // When
        presenter.shopStorageSpaceSelected(0)
        // Then
        shopView.itemInfo().shouldNotBeNull().itemName() shouldBe "Hammer"
    }

    @Test
    fun `Open should display there is nothing to sell when the buyer stores no item`() {
        // When
        openTheShop(Mode.SELL)
        // Then
        shopView.hint() shouldBe "Nothing to sell"
    }

    @Test
    fun `ShopActionSelected should sell the item for half the price and clear the selection`() {
        // Given
        reopenToSellTheVikingsHammer()
        presenter.shopStorageSpaceSelected(0)
        // Then
        shopView.itemInfo().shouldNotBeNull().gold() shouldBe "25 G"
        action() shouldBe ("Sell" to true)
        // When
        trade()
        // Then
        shopView.buyerText() shouldBe "Viking · 75 G · Inventory 0/12"
        shopView.selectedStorageSpaceIndexes().shouldBeEmpty()
        shopView.hint() shouldBe "Nothing to sell"
    }

    @Test
    fun `Sell should be disabled reading Equipped for the only copy of an equipped item, framed in gold and dimmed`() {
        // Given
        reopenToSellTheVikingsHammer {
            apis.inventoryApi.equipItem("viking-1", "hammer")
            eventBus.dispatch()
        }
        // When
        presenter.shopStorageSpaceSelected(0)
        // Then
        shopView.equippedStorageSpaceIndexes().shouldContainExactly(0)
        shopView.dimmedStorageSpaceIndexes().shouldContainExactly(0)
        action() shouldBe ("Equipped" to false)
    }

    @Test
    fun `ShopStorageSpaceSelected should do nothing while the scene plays the previous steps`() {
        // Given
        openTheShop()
        timeline.playLongStep()
        // When
        presenter.shopStorageSpaceSelected(0)
        // Then
        shopView.selectedStorageSpaceIndexes().shouldBeEmpty()
    }

    @Test
    fun `ShopBackSelected should call the back listener, still talking to the merchant`() {
        // Given
        var backs = 0
        presenter.setOnBack { backs++ }
        openTheShop()
        // When
        callToActionView.chooseAction("Back")
        eventBus.dispatch()
        // Then
        backs shouldBe 1
        apis.partyApi.searchParty()!!.talkingNpcId shouldBe "merchant"
    }

    @Test
    fun `Close should hide the shop and restore the tiles`() {
        // Given
        openTheShop()
        presenter.shopStorageSpaceSelected(0)
        val resetTilesCount = battlefieldView.resetTilesCount
        // When
        presenter.close()
        // Then
        presenter.isOpen.shouldBeFalse()
        shopView.visible.shouldBeFalse()
        battlefieldView.resetTilesCount shouldBe resetTilesCount + 1
    }

    @Test
    fun `open should display Back alone when nothing is selected`() {
        // When
        openTheShop()
        // Then
        callToActionView.actionLabels().shouldContainExactly("Back")
    }

    @Test
    fun `Selecting an item should display Back and the action when it can be traded`() {
        // Given
        openTheShop()
        presenter.shopBuyerStepped(1)
        // When
        presenter.shopStorageSpaceSelected(1)
        // Then
        callToActionView.actionLabels().shouldContainExactly("Back", "Buy")
        callToActionView.displayedActions!!
            .last()
            .isEnabled
            .shouldBeTrue()
    }

    @Test
    fun `Selecting an item to buy should display Buy in blue`() {
        // Given
        openTheShop()
        presenter.shopBuyerStepped(1)
        // When
        presenter.shopStorageSpaceSelected(1)
        // Then
        callToActionView.displayedActions!!.last().color shouldBe PrimaryButton.COLOR
        callToActionView.displayedActions!!.last().pressedColor shouldBe PrimaryButton.PRESSED_COLOR
    }

    @Test
    fun `Selecting an item to sell should display Sell in grey`() {
        // Given
        reopenToSellTheVikingsHammer()
        // When
        presenter.shopStorageSpaceSelected(0)
        // Then
        callToActionView.displayedActions!!.last().color shouldBe GameButton.GREY
        callToActionView.displayedActions!!.last().pressedColor shouldBe GameButton.GREY_OVER
    }

    @Test
    fun `Selecting an item should display the action disabled with why when it can not be traded`() {
        // Given
        openTheShop()
        // When
        presenter.shopStorageSpaceSelected(1)
        // Then
        callToActionView.actionLabels().shouldContainExactly("Back", "Not enough gold")
        callToActionView.displayedActions!!
            .last()
            .isEnabled
            .shouldBeFalse()
    }
}
