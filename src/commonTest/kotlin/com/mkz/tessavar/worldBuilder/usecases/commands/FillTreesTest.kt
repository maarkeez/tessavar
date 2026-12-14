package com.mkz.tessavar.worldBuilder.usecases.commands

import com.mkz.tessavar.shared.domain.FakeEventBus
import com.mkz.tessavar.shared.domain.shouldHavePublishedEvents
import com.mkz.tessavar.terrain.adapters.storage.InMemoryTerrainRepository
import com.mkz.tessavar.terrain.domain.TerrainMother.terrainThatCanBeOccupied
import com.mkz.tessavar.terrain.usecases.queries.SearchTerrainById
import com.mkz.tessavar.worldBuilder.adapters.storage.InMemoryWorldBuilderRepository
import com.mkz.tessavar.worldBuilder.domain.WorldBuilder
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderError.WorldNotCreated
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.TreesFilled
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderMother.trees
import com.mkz.tessavar.worldBuilder.usecases.services.FakeCatalog
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class FillTreesTest {
    private val worldBuilderRepository = InMemoryWorldBuilderRepository()
    private val eventBus = FakeEventBus()
    private val terrainRepository = InMemoryTerrainRepository().apply { create(terrainThatCanBeOccupied(id = "sand")) }

    private val fillTrees = FillTrees(worldBuilderRepository, FakeCatalog(), SearchTerrainById(terrainRepository), eventBus)

    @Test
    fun `FillTrees should place trees over the connected area of one terrain`() {
        // Given
        worldBuilderRepository.save(
            WorldBuilder
                .create()
                .resize(rows = 2, columns = 3)
                .pullEvents()
                .second,
        )
        // When
        fillTrees(buildingId = "woodland-tree", row = 1, column = 2)
        // Then
        worldBuilderRepository.search()!!.toDto().trees shouldBe trees("woodland-tree", 0 to 0, 0 to 1)
        eventBus.shouldHavePublishedEvents(TreesFilled(buildingId = "woodland-tree", row = 1, column = 2, treeCount = 2))
    }

    @Test
    fun `FillTrees should fail when the world has not been created`() {
        // When
        val fill = { fillTrees(buildingId = "woodland-tree", row = 2, column = 3) }
        // Then
        shouldThrow<WorldNotCreated> { fill() }
    }
}
