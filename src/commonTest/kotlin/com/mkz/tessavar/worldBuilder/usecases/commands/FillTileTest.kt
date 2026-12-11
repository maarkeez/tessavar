package com.mkz.tessavar.worldBuilder.usecases.commands

import com.mkz.tessavar.shared.domain.FakeEventBus
import com.mkz.tessavar.shared.domain.shouldHavePublishedEvents
import com.mkz.tessavar.terrain.adapters.storage.InMemoryTerrainRepository
import com.mkz.tessavar.terrain.domain.TerrainMother.terrainThatCanBeOccupied
import com.mkz.tessavar.terrain.domain.TerrainMother.terrainThatCanNotBeOccupied
import com.mkz.tessavar.terrain.usecases.queries.SearchTerrainById
import com.mkz.tessavar.world.domain.World
import com.mkz.tessavar.worldBuilder.adapters.storage.InMemoryWorldBuilderRepository
import com.mkz.tessavar.worldBuilder.domain.WorldBuilder
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderError.WorldNotCreated
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.AreaFilled
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderMother
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class FillTileTest {
    private val worldBuilderRepository = InMemoryWorldBuilderRepository()
    private val eventBus = FakeEventBus()

    private val terrainRepository =
        InMemoryTerrainRepository().apply {
            create(terrainThatCanBeOccupied(id = "sand"))
            create(terrainThatCanNotBeOccupied(id = "lava"))
            create(terrainThatCanBeOccupied(id = "water"))
        }
    private val fillTile = FillTile(worldBuilderRepository, SearchTerrainById(terrainRepository), eventBus)

    private fun givenWorld(
        tiles: List<List<String>>,
        selectedTerrainId: String,
    ) = worldBuilderRepository.save(
        WorldBuilder
            .create()
            .import(
                WorldBuilderMother.file(tiles),
                currentVersion = World.CURRENT_VERSION,
                catalog = WorldBuilderMother.catalog(),
                isKnownTerrain = { true },
                isOccupiable = { true },
            ).selectTerrain(selectedTerrainId)
            .pullEvents()
            .second,
    )

    @Test
    fun `should fill the connected area of one terrain when a tile of it is filled`() {
        // Given
        givenWorld(listOf(listOf("lava", "lava", "water", "water")), selectedTerrainId = "sand")
        // When
        fillTile(row = 0, column = 3)
        // Then
        worldBuilderRepository.search()!!.toDto().tiles shouldBe listOf(listOf("lava", "lava", "sand", "sand"))
        eventBus.shouldHavePublishedEvents(AreaFilled(row = 0, column = 3, terrainId = "sand", tileCount = 2))
    }

    @Test
    fun `should fill the connected area of one terrain whatever the tiles around it are`() {
        // Given
        givenWorld(listOf(listOf("sand", "sand", "lava")), selectedTerrainId = "water")
        // When
        fillTile(row = 0, column = 0)
        // Then
        worldBuilderRepository.search()!!.toDto().tiles shouldBe listOf(listOf("water", "water", "lava"))
        eventBus.shouldHavePublishedEvents(AreaFilled(row = 0, column = 0, terrainId = "water", tileCount = 2))
    }

    @Test
    fun `should fail when the world has not been created`() {
        // When
        val fill = { fillTile(row = 0, column = 0) }
        // Then
        shouldThrow<WorldNotCreated> { fill() }
    }
}
