package com.mkz.tessavar.building.usecases.queries

import com.mkz.tessavar.battlefield.adapters.storage.InMemoryBattlefieldRepository
import com.mkz.tessavar.battlefield.domain.BattlefieldMother.battlefield
import com.mkz.tessavar.battlefield.usecases.queries.SearchPosition
import com.mkz.tessavar.building.adapters.storage.InMemoryBuildingRepository
import com.mkz.tessavar.building.domain.BuildingMother.building
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import kotlin.test.Test

class IsAdjacentToCampfireTest {
    private val battlefieldRepository = InMemoryBattlefieldRepository()
    private val buildingRepository = InMemoryBuildingRepository()
    private val isAdjacentToCampfire = IsAdjacentToCampfire(buildingRepository, SearchPosition(battlefieldRepository))

    private fun heroAt(
        row: Int,
        column: Int,
    ) = battlefieldRepository.create(
        battlefield(". . .\n. . .\n. . .")
            .occupy(row, column, "hero")
            .pullEvents()
            .second,
    )

    @Test
    fun `IsAdjacentToCampfire should be true when the occupant stands next to a campfire`() {
        // Given
        heroAt(row = 1, column = 0)
        buildingRepository.save(building(id = "campfire-1", buildingId = "campfire", row = 1, column = 1, campfire = true))
        // When
        val adjacent = isAdjacentToCampfire("hero")
        // Then
        adjacent.shouldBeTrue()
    }

    @Test
    fun `IsAdjacentToCampfire should be false when the occupant stands next to a building that is not a campfire`() {
        // Given
        heroAt(row = 1, column = 0)
        buildingRepository.save(building(id = "fortress-1", buildingId = "fortress", row = 1, column = 1))
        buildingRepository.save(building(id = "campfire-1", buildingId = "campfire", row = 2, column = 2, campfire = true))
        // When
        val adjacent = isAdjacentToCampfire("hero")
        // Then
        adjacent.shouldBeFalse()
    }

    @Test
    fun `IsAdjacentToCampfire should be false when the occupant is not on the battlefield`() {
        // Given
        heroAt(row = 1, column = 0)
        buildingRepository.save(building(id = "campfire-1", buildingId = "campfire", row = 1, column = 1, campfire = true))
        // When
        val adjacent = isAdjacentToCampfire("rat-1")
        // Then
        adjacent.shouldBeFalse()
    }
}
