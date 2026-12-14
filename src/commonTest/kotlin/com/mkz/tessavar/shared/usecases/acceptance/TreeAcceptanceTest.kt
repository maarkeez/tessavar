package com.mkz.tessavar.shared.usecases.acceptance

import com.mkz.tessavar.ability.adapters.presentation.AbilityApi
import com.mkz.tessavar.ability.adapters.resources.ResourcesAbilityLoader
import com.mkz.tessavar.battleUnit.adapters.presentation.BattleUnitApi
import com.mkz.tessavar.battleUnit.adapters.resources.ResourcesBattleUnitLoader
import com.mkz.tessavar.battlefield.adapters.presentation.BattlefieldApi
import com.mkz.tessavar.battlefield.adapters.resources.ResourcesBattlefieldLoader
import com.mkz.tessavar.battlefield.adapters.resources.TomlBattlefieldDecoder
import com.mkz.tessavar.battlefield.adapters.resources.TomlBattlefieldEncoder
import com.mkz.tessavar.battlefield.domain.Battlefield.Dto.PositionDto
import com.mkz.tessavar.building.adapters.presentation.BuildingApi
import com.mkz.tessavar.building.domain.Building
import com.mkz.tessavar.building.usecases.services.FakeBuildingLoader
import com.mkz.tessavar.effect.adapters.presentation.EffectApi
import com.mkz.tessavar.effect.adapters.resources.ResourcesEffectLoader
import com.mkz.tessavar.party.adapters.presentation.PartyApi
import com.mkz.tessavar.party.domain.Party.Dto.DirectionDto
import com.mkz.tessavar.player.adapters.presentation.PlayerApi
import com.mkz.tessavar.player.adapters.resources.ResourcesPlayerLoader
import com.mkz.tessavar.player.usecases.commands.RequestPlayerCreation.PlayerType.HUMAN
import com.mkz.tessavar.shared.adapters.events.InMemoryEventBus
import com.mkz.tessavar.terrain.adapters.presentation.TerrainApi
import com.mkz.tessavar.terrain.adapters.resources.ResourcesTerrainLoader
import com.mkz.tessavar.unit.adapters.presentation.UnitApi
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class TreeAcceptanceTest {
    private val eventBus = InMemoryEventBus()
    private val terrainApi = TerrainApi(eventBus, ResourcesTerrainLoader())
    private val unitApi = UnitApi(eventBus, AcceptanceUnitLoader())
    private val playerApi = PlayerApi(eventBus, ResourcesPlayerLoader())
    private val battlefieldApi = BattlefieldApi(terrainApi, eventBus, ResourcesBattlefieldLoader(), TomlBattlefieldEncoder(), TomlBattlefieldDecoder())
    private val effectApi = EffectApi(eventBus, ResourcesEffectLoader())
    private val abilityApi = AbilityApi(effectApi, eventBus, ResourcesAbilityLoader())
    private val battleUnitApi = BattleUnitApi(effectApi, abilityApi, unitApi, playerApi, battlefieldApi, eventBus, ResourcesBattleUnitLoader())
    private val partyApi = PartyApi(playerApi, battleUnitApi, battlefieldApi, eventBus)

    private val backTree = Building.Dto(id = "woodland-tree-0-2", buildingId = "woodland-tree", row = 0, column = 2, rows = 2, columns = 2, campfire = false, tree = true)
    private val frontTree = backTree.copy(id = "woodland-tree-1-3", row = 1, column = 3)
    private val buildingApi = BuildingApi(battlefieldApi, eventBus, FakeBuildingLoader(listOf(frontTree, backTree)))

    private suspend fun setUp() {
        terrainApi.init()
        effectApi.init()
        abilityApi.init()
        unitApi.init()
        terrainApi.initialiseTerrains()
        effectApi.initialiseEffects()
        abilityApi.initialiseAbilities()
        unitApi.initialiseUnits()
        playerApi.requestPlayerCreation("human", HUMAN)
        battlefieldApi.requestBattlefieldCreation(4, 5, List(4) { List(5) { "sand" } })
        eventBus.dispatch()
        buildingApi.placeBuildings()
        eventBus.dispatch()
        battleUnitApi.deployBattleUnit("knight-1", "knight", "human", deployAtRow = 0, deployAtColumn = 1)
        battleUnitApi.deployBattleUnit("knight-2", "knight", "human", deployAtRow = 1, deployAtColumn = 1)
        partyApi.startExploration()
        eventBus.dispatch()
    }

    private fun walk(direction: DirectionDto) {
        partyApi.stepParty(direction)
        eventBus.dispatch()
    }

    @Test
    fun `should not let the party step onto any tile of trees that share tiles`() =
        scenarioTest({ setUp() }) {
            // Given
            val tilesOfTrees = listOf(0 to 2, 0 to 3, 1 to 2, 1 to 3, 1 to 4, 2 to 3, 2 to 4)
            // When
            walk(DirectionDto.EAST)
            walk(DirectionDto.SOUTH)
            walk(DirectionDto.SOUTH)
            walk(DirectionDto.EAST)
            walk(DirectionDto.EAST)
            // Then
            battlefieldApi.searchPosition("knight-1") shouldBe PositionDto(row = 2, column = 2)
            battlefieldApi.searchOccupant(row = 1, column = 3) shouldBe "woodland-tree-0-2"
            tilesOfTrees.filter { (row, column) -> battlefieldApi.isTileVacant(row, column) }.shouldBeEmpty()
        }
}
