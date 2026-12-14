package com.mkz.tessavar.shared.usecases.acceptance

import com.mkz.tessavar.ability.adapters.presentation.AbilityApi
import com.mkz.tessavar.ability.adapters.resources.ResourcesAbilityLoader
import com.mkz.tessavar.battle.adapters.presentation.BattleApi
import com.mkz.tessavar.battleUnit.adapters.presentation.BattleUnitApi
import com.mkz.tessavar.battleUnit.adapters.resources.ResourcesBattleUnitLoader
import com.mkz.tessavar.battlefield.adapters.presentation.BattlefieldApi
import com.mkz.tessavar.battlefield.adapters.resources.ResourcesBattlefieldLoader
import com.mkz.tessavar.battlefield.adapters.resources.TomlBattlefieldDecoder
import com.mkz.tessavar.battlefield.adapters.resources.TomlBattlefieldEncoder
import com.mkz.tessavar.building.adapters.presentation.BuildingApi
import com.mkz.tessavar.building.domain.Building
import com.mkz.tessavar.building.usecases.services.FakeBuildingLoader
import com.mkz.tessavar.effect.adapters.presentation.EffectApi
import com.mkz.tessavar.effect.adapters.resources.ResourcesEffectLoader
import com.mkz.tessavar.effect.domain.Effect.Dto.EffectApplicationDto
import com.mkz.tessavar.effect.domain.Effect.Dto.EffectApplicationDto.SourceDto
import com.mkz.tessavar.effect.domain.Effect.Dto.RecipientDto
import com.mkz.tessavar.inventory.adapters.presentation.InventoryApi
import com.mkz.tessavar.lootDrop.adapters.presentation.LootDropApi
import com.mkz.tessavar.lootDrop.adapters.resources.ResourcesLootDropLoader
import com.mkz.tessavar.lootTable.adapters.presentation.LootTableApi
import com.mkz.tessavar.lootTable.adapters.resources.ResourcesLootTableLoader
import com.mkz.tessavar.lootableItem.adapters.presentation.LootableItemApi
import com.mkz.tessavar.lootableItem.adapters.resources.ResourcesLootableItemLoader
import com.mkz.tessavar.npc.adapters.presentation.NpcApi
import com.mkz.tessavar.npc.adapters.resources.ResourcesNpcLoader
import com.mkz.tessavar.party.adapters.presentation.PartyApi
import com.mkz.tessavar.player.adapters.presentation.PlayerApi
import com.mkz.tessavar.player.adapters.resources.ResourcesPlayerLoader
import com.mkz.tessavar.recipe.adapters.presentation.RecipeApi
import com.mkz.tessavar.recipe.adapters.resources.ResourcesRecipeLoader
import com.mkz.tessavar.recipe.domain.Recipe.Dto.CookRefusalDto
import com.mkz.tessavar.shared.adapters.events.InMemoryEventBus
import com.mkz.tessavar.terrain.adapters.presentation.TerrainApi
import com.mkz.tessavar.terrain.adapters.resources.ResourcesTerrainLoader
import com.mkz.tessavar.unit.adapters.presentation.UnitApi
import com.mkz.tessavar.world.adapters.presentation.WorldApi
import com.mkz.tessavar.world.adapters.resources.ResourcesWorldLoader
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlin.random.Random
import kotlin.test.Test

class CookAcceptanceTest {
    private val eventBus = InMemoryEventBus()
    private val terrainApi = TerrainApi(eventBus, ResourcesTerrainLoader())
    private val unitApi = UnitApi(eventBus, AcceptanceUnitLoader())
    private val playerApi = PlayerApi(eventBus, ResourcesPlayerLoader())
    private val battlefieldApi = BattlefieldApi(terrainApi, eventBus, ResourcesBattlefieldLoader(), TomlBattlefieldEncoder(), TomlBattlefieldDecoder())
    private val campfire = Building.Dto(id = "campfire-1", buildingId = "campfire", row = 2, column = 2, rows = 1, columns = 1, campfire = true, tree = false)
    private val buildingApi = BuildingApi(battlefieldApi, eventBus, FakeBuildingLoader(listOf(campfire)))
    private val effectApi = EffectApi(eventBus, ResourcesEffectLoader())
    private val abilityApi = AbilityApi(effectApi, eventBus, ResourcesAbilityLoader())
    private val lootableItemApi = LootableItemApi(effectApi, eventBus, ResourcesLootableItemLoader())
    private val lootTableApi = LootTableApi(lootableItemApi, eventBus, ResourcesLootTableLoader())
    private val battleUnitApi = BattleUnitApi(effectApi, abilityApi, unitApi, playerApi, battlefieldApi, eventBus, ResourcesBattleUnitLoader())
    private val lootDropApi = LootDropApi(unitApi, lootTableApi, eventBus, ResourcesLootDropLoader(), Random.Default)
    private val battleApi = BattleApi(eventBus)
    private val partyApi = PartyApi(playerApi, battleUnitApi, battlefieldApi, eventBus)
    private val npcApi = NpcApi(battlefieldApi, lootableItemApi, partyApi, eventBus, ResourcesNpcLoader())
    private val inventoryApi = InventoryApi(effectApi, lootableItemApi, unitApi, battleApi, partyApi, npcApi, eventBus)
    private val recipeApi = RecipeApi(lootableItemApi, inventoryApi, partyApi, buildingApi, eventBus, ResourcesRecipeLoader())
    private val worldApi = WorldApi(eventBus, ResourcesWorldLoader())

    private val hero = "hero"

    private suspend fun setUp() {
        terrainApi.init()
        effectApi.init()
        lootableItemApi.init()
        lootTableApi.init()
        recipeApi.init()
        abilityApi.init()
        unitApi.init()
        lootDropApi.init()
        playerApi.init()
        battlefieldApi.init()
        battleUnitApi.init()
        worldApi.setUpGame()
        eventBus.dispatch()
        repeat(6) {
            battleUnitApi.applyEffect(
                EffectApplicationDto(
                    source = SourceDto.terrain("lava"),
                    recipient = RecipientDto.battleUnit(hero),
                    effectId = "low-physical-damage",
                    destination = null,
                ),
            )
        }
        eventBus.dispatch()
    }

    private fun loot(
        unitId: String,
        lootableItemId: String,
    ) {
        lootDropApi.dropItemWithoutRolling(unitId = unitId, lootableItemId = lootableItemId, row = 3, column = 1)
        inventoryApi.storeLootedItem(battleUnitId = hero, lootableItemId = lootableItemId, row = 3, column = 1)
        eventBus.dispatch()
    }

    private fun cookAndConsume(dishId: String) {
        recipeApi.cookDish(battleUnitId = hero, dishId = dishId)
        eventBus.dispatch()
        inventoryApi.searchInventoryByBattleUnitId(hero)!!.storedItems.shouldContainExactly(dishId)
        inventoryApi.consumeItem(battleUnitId = hero, lootableItemId = dishId)
        eventBus.dispatch()
    }

    @Test
    fun `should heal the hero by 20 when the hero cooks two looted bat wings at a campfire and consumes the skewer`() =
        scenarioTest(::setUp) {
            // Given
            require(partyApi.searchParty()!!.leaderBattleUnitId == hero)
            require(battleUnitApi.searchBattleUnitById(hero)!!.remainingHealth == 40)
            loot("bat", "bat-wing")
            recipeApi.searchCookRefusal(battleUnitId = hero, dishId = "bat-wing-skewer") shouldBe CookRefusalDto.MISSING_INGREDIENTS
            loot("bat", "bat-wing")
            // When
            cookAndConsume("bat-wing-skewer")
            // Then
            battleUnitApi.searchBattleUnitById(hero)!!.remainingHealth shouldBe 60
            inventoryApi.searchInventoryByBattleUnitId(hero)!!.storedItems.shouldBeEmpty()
        }

    @Test
    fun `should heal the hero by 50 when the hero cooks two rat meat at a campfire and consumes the stew`() =
        scenarioTest(::setUp) {
            // Given
            loot("rat", "rat-meat")
            loot("rat", "rat-meat")
            // When
            cookAndConsume("rat-stew")
            // Then
            battleUnitApi.searchBattleUnitById(hero)!!.remainingHealth shouldBe 90
            inventoryApi.searchInventoryByBattleUnitId(hero)!!.storedItems.shouldBeEmpty()
        }
}
