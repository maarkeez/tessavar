package com.mkz.tessavar.building.domain

import com.mkz.tessavar.battlefield.domain.BattlefieldEvent
import com.mkz.tessavar.battlefield.domain.BattlefieldMother.tilesOf
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeTypeOf
import kotlin.test.Test

class BuildingTest {
    private val fortress = Building.Dto(id = "fortress-1", buildingId = "fortress", row = 17, column = 13, rows = 4, columns = 4, campfire = false)

    @Test
    fun `Place should place the building on its tiles`() {
        // When
        val building = Building.place(fortress)
        // Then
        building.toDto() shouldBe fortress
    }

    @Test
    fun `Place should publish the building placed event, then request the battlefield to occupy its tiles, when the building is placed`() {
        // When
        val (events, _) = Building.place(fortress).pullEvents()
        // Then
        events.shouldContainExactly(
            BuildingEvent.BuildingPlaced(id = "fortress-1", buildingId = "fortress", row = 17, column = 13),
            BattlefieldEvent.RequestOccupyTiles(occupantId = "fortress-1", tiles = tilesOf(row = 17, column = 13, rows = 4, columns = 4)),
        )
    }

    @Test
    fun `PullEvents should clear the events once pulled`() {
        // Given
        val (_, building) = Building.place(fortress).pullEvents()
        // When
        val (events, _) = building.pullEvents()
        // Then
        events.shouldBeEmpty()
    }

    @Test
    fun `IsAdjacentTo should be true when the tile shares a side with one of the building's tiles`() {
        // Given
        val campfire = Building.place(Building.Dto(id = "campfire-1", buildingId = "campfire", row = 12, column = 8, rows = 1, columns = 1, campfire = true))
        // When
        val adjacentTiles = listOf(11 to 8, 13 to 8, 12 to 7, 12 to 9).filter { (row, column) -> campfire.isAdjacentTo(row, column) }
        // Then
        adjacentTiles.shouldContainExactly(11 to 8, 13 to 8, 12 to 7, 12 to 9)
    }

    @Test
    fun `IsAdjacentTo should be false when the tile is diagonal to the building or inside it`() {
        // Given
        val building = Building.place(fortress)
        // When
        val adjacentTiles = listOf(16 to 12, 21 to 17, 17 to 13, 20 to 16).filter { (row, column) -> building.isAdjacentTo(row, column) }
        // Then
        adjacentTiles.shouldBeEmpty()
    }

    @Test
    fun `Place should fail when the building has no rows`() {
        // When
        val result = runCatching { Building.place(fortress.copy(rows = 0)) }
        // Then
        result.exceptionOrNull().shouldBeTypeOf<BuildingError.BuildingSizeNotPositive>()
    }

    @Test
    fun `Place should fail when the building has no columns`() {
        // When
        val result = runCatching { Building.place(fortress.copy(columns = 0)) }
        // Then
        result.exceptionOrNull().shouldBeTypeOf<BuildingError.BuildingSizeNotPositive>()
    }
}
