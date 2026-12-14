package com.mkz.tessavar.building.usecases.commands

import com.mkz.tessavar.battlefield.domain.BattlefieldEvent.RequestOccupyTiles
import com.mkz.tessavar.battlefield.domain.BattlefieldMother.battlefield
import com.mkz.tessavar.battlefield.domain.BattlefieldMother.position
import com.mkz.tessavar.battlefield.domain.BattlefieldMother.tilesOf
import com.mkz.tessavar.building.adapters.storage.InMemoryBuildingRepository
import com.mkz.tessavar.building.domain.Building
import com.mkz.tessavar.building.domain.BuildingError
import com.mkz.tessavar.building.domain.BuildingEvent.BuildingPlaced
import com.mkz.tessavar.building.domain.BuildingMother.building
import com.mkz.tessavar.building.usecases.services.FakeBuildingLoader
import com.mkz.tessavar.shared.domain.FakeEventBus
import com.mkz.tessavar.shared.domain.shouldHavePublishedEvents
import com.mkz.tessavar.shared.domain.shouldNotHavePublishedEvents
import com.mkz.tessavar.shared.usecases.InMemoryQueries
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeTypeOf
import kotlin.test.Test

class PlaceBuildingsTest {
    private val queries = InMemoryQueries()
    private val buildingRepository = InMemoryBuildingRepository()
    private val eventBus = FakeEventBus()

    private fun placeBuildings(vararg buildings: Building.Dto) = PlaceBuildings(FakeBuildingLoader(buildings.toList()), buildingRepository, queries.isTileVacant, eventBus)()

    @Test
    fun `should place every loaded building on its tiles, requesting the battlefield to occupy them, when the buildings are placed`() {
        // Given
        queries.battlefieldRepository.create(battlefield(". . .\n. . .\n. . ."))
        val fortress = building(id = "fortress-1", buildingId = "fortress", row = 0, column = 0, rows = 2, columns = 2).toDto()
        val tower = building(id = "tower-1", buildingId = "tower", row = 2, column = 2).toDto()
        // When
        placeBuildings(fortress, tower)
        // Then
        buildingRepository.searchById("fortress-1")?.toDto() shouldBe fortress
        buildingRepository.searchById("tower-1")?.toDto() shouldBe tower
        eventBus.shouldHavePublishedEvents(
            BuildingPlaced(id = "fortress-1", buildingId = "fortress", row = 0, column = 0),
            RequestOccupyTiles(occupantId = "fortress-1", tiles = tilesOf(row = 0, column = 0, rows = 2, columns = 2)),
            BuildingPlaced(id = "tower-1", buildingId = "tower", row = 2, column = 2),
            RequestOccupyTiles(occupantId = "tower-1", tiles = tilesOf(row = 2, column = 2, rows = 1, columns = 1)),
        )
    }

    @Test
    fun `should not place a building again when it is already placed`() {
        // Given
        queries.battlefieldRepository.create(battlefield(". . ."))
        buildingRepository.save(building(id = "fortress", row = 0, column = 0))
        // When
        placeBuildings(building(id = "fortress", row = 0, column = 2).toDto())
        // Then
        buildingRepository.searchById("fortress")?.toDto()?.column shouldBe 0
        eventBus.shouldNotHavePublishedEvents()
    }

    @Test
    fun `should fail when any tile of the building is void`() {
        // Given
        queries.battlefieldRepository.create(battlefield(". . .\n. . #"))
        // When
        val result = runCatching { placeBuildings(building(id = "fortress", row = 0, column = 1, rows = 2, columns = 2).toDto()) }
        // Then
        result.exceptionOrNull().shouldBeTypeOf<BuildingError.BuildingTileNotVacant>()
        buildingRepository.searchById("fortress").shouldBeNull()
        eventBus.shouldNotHavePublishedEvents()
    }

    @Test
    fun `should fail when any tile of the building is out of the battlefield`() {
        // Given
        queries.battlefieldRepository.create(battlefield(". .\n. ."))
        // When
        val result = runCatching { placeBuildings(building(id = "fortress", row = 1, column = 0, rows = 2, columns = 2).toDto()) }
        // Then
        result.exceptionOrNull().shouldBeTypeOf<BuildingError.BuildingTileNotVacant>()
        buildingRepository.searchById("fortress").shouldBeNull()
    }

    @Test
    fun `should place the trees after the buildings, from back to front, each occupying the tiles no tree occupies yet`() {
        // Given
        queries.battlefieldRepository.create(battlefield(". . . .\n. . . .\n. . . ."))
        val tower = building(id = "tower-1", buildingId = "tower", row = 0, column = 3).toDto()

        fun tree(
            row: Int,
            column: Int,
        ) = building(id = "woodland-tree-$row-$column", buildingId = "woodland-tree", row = row, column = column, rows = 2, columns = 2, tree = true).toDto()
        // When
        placeBuildings(tree(1, 1), tree(1, 0), tree(0, 0), tower)
        // Then
        eventBus.shouldHavePublishedEvents(
            BuildingPlaced(id = "tower-1", buildingId = "tower", row = 0, column = 3),
            RequestOccupyTiles(occupantId = "tower-1", tiles = listOf(position(0, 3))),
            BuildingPlaced(id = "woodland-tree-0-0", buildingId = "woodland-tree", row = 0, column = 0),
            RequestOccupyTiles(occupantId = "woodland-tree-0-0", tiles = tilesOf(row = 0, column = 0, rows = 2, columns = 2)),
            BuildingPlaced(id = "woodland-tree-1-0", buildingId = "woodland-tree", row = 1, column = 0),
            RequestOccupyTiles(occupantId = "woodland-tree-1-0", tiles = listOf(position(2, 0), position(2, 1))),
            BuildingPlaced(id = "woodland-tree-1-1", buildingId = "woodland-tree", row = 1, column = 1),
            RequestOccupyTiles(occupantId = "woodland-tree-1-1", tiles = listOf(position(1, 2), position(2, 2))),
        )
    }

    @Test
    fun `should place two buildings of the same definition when their ids differ`() {
        // Given
        queries.battlefieldRepository.create(battlefield(". . ."))
        val campfire1 = building(id = "campfire-1", buildingId = "campfire", row = 0, column = 0).toDto()
        val campfire2 = building(id = "campfire-2", buildingId = "campfire", row = 0, column = 2).toDto()
        // When
        placeBuildings(campfire1, campfire2)
        // Then
        buildingRepository.searchAll().map(Building::toDto).shouldContainExactlyInAnyOrder(campfire1, campfire2)
    }
}
