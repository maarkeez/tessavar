package com.mkz.tessavar.terrain.usecases.commands

import com.mkz.tessavar.shared.domain.FakeEventBus
import com.mkz.tessavar.shared.domain.shouldHavePublishedEvents
import com.mkz.tessavar.terrain.adapters.storage.InMemoryTerrainRepository
import com.mkz.tessavar.terrain.domain.Terrain
import com.mkz.tessavar.terrain.domain.TerrainError.TerrainAlreadyExists
import com.mkz.tessavar.terrain.domain.TerrainEvent
import com.mkz.tessavar.terrain.domain.TerrainMother.terrainThatCanBeOccupied
import com.mkz.tessavar.terrain.usecases.services.FakeTerrainLoader
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.test.Test

class InitialiseTerrainsTest {
    private val terrainRepository = InMemoryTerrainRepository()
    private val eventBus = FakeEventBus()

    @Test
    fun `should create and store all the terrains when terrains are loaded`() {
        // Given
        val initialiseTerrains =
            InitialiseTerrains(
                FakeTerrainLoader(
                    terrains =
                        listOf(
                            Terrain.Dto(id = "sand", canBeOccupied = true, drawOrder = 3, transitionsTo = setOf("sand", "void"), effectIds = emptyList()),
                            Terrain.Dto(id = "void", canBeOccupied = false, drawOrder = 0, transitionsTo = setOf("void", "sand"), effectIds = emptyList()),
                        ),
                ),
                terrainRepository,
                eventBus,
            )
        // When
        initialiseTerrains()
        // Then
        terrainRepository.searchById("sand")?.toDto() shouldBe Terrain.Dto(id = "sand", canBeOccupied = true, drawOrder = 3, transitionsTo = setOf("sand", "void"), effectIds = emptyList())
        terrainRepository.searchById("void")?.toDto() shouldBe Terrain.Dto(id = "void", canBeOccupied = false, drawOrder = 0, transitionsTo = setOf("void", "sand"), effectIds = emptyList())
    }

    @Test
    fun `should publish a terrain created event per terrain when the terrains are created`() {
        // Given
        val initialiseTerrains =
            InitialiseTerrains(
                FakeTerrainLoader(
                    terrains =
                        listOf(
                            Terrain.Dto(id = "sand", canBeOccupied = true, drawOrder = 3, transitionsTo = emptySet(), effectIds = emptyList()),
                            Terrain.Dto(id = "void", canBeOccupied = false, drawOrder = 0, transitionsTo = emptySet(), effectIds = emptyList()),
                        ),
                ),
                terrainRepository,
                eventBus,
            )
        // When
        initialiseTerrains()
        // Then
        eventBus.shouldHavePublishedEvents(
            TerrainEvent.TerrainCreated(terrainId = "sand"),
            TerrainEvent.TerrainCreated(terrainId = "void"),
        )
    }

    @Test
    fun `should fail when a terrain already exists`() {
        // Given
        terrainRepository.create(terrainThatCanBeOccupied(id = "sand"))
        val initialiseTerrains =
            InitialiseTerrains(
                FakeTerrainLoader(terrains = listOf(Terrain.Dto(id = "sand", canBeOccupied = true, drawOrder = 3, transitionsTo = emptySet(), effectIds = emptyList()))),
                terrainRepository,
                eventBus,
            )
        // When
        val result = runCatching { initialiseTerrains() }
        // Then
        result.exceptionOrNull().shouldBeInstanceOf<TerrainAlreadyExists>()
    }

    @Test
    fun `should not create any terrain when no terrains are loaded`() {
        // Given
        val initialiseTerrains = InitialiseTerrains(FakeTerrainLoader(terrains = emptyList()), terrainRepository, eventBus)
        // When
        initialiseTerrains()
        // Then
        terrainRepository.searchById("sand").shouldBeNull()
        eventBus.publishedEvents.shouldBeEmpty()
    }
}
