package com.mkz.tessavar.worldBuilder.usecases.commands

import com.mkz.tessavar.shared.domain.FakeEventBus
import com.mkz.tessavar.shared.domain.shouldHavePublishedEvents
import com.mkz.tessavar.worldBuilder.adapters.storage.InMemoryWorldBuilderRepository
import com.mkz.tessavar.worldBuilder.domain.WorldBuilder
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderError.WorldNotCreated
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.DecorationErased
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.OccupantErased
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderMother
import com.mkz.tessavar.worldBuilder.usecases.services.FakeCatalog
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class EraseTileTest {
    private val worldBuilderRepository = InMemoryWorldBuilderRepository()
    private val eventBus = FakeEventBus()

    private val eraseTile = EraseTile(worldBuilderRepository, FakeCatalog(), eventBus)

    @Test
    fun `EraseTile should take away the battle unit standing on the tile`() {
        // Given
        val worldBuilder = WorldBuilder.create().placeBattleUnit(unitId = "rat", playerId = "player-two", row = 1, column = 1, isOccupiable = { true })
        worldBuilderRepository.save(worldBuilder.pullEvents().second)
        // When
        eraseTile(row = 1, column = 1)
        // Then
        worldBuilderRepository.search()!!.toDto().battleUnits shouldBe emptyList()
        eventBus.shouldHavePublishedEvents(OccupantErased(occupantId = "rat-1", row = 1, column = 1))
    }

    @Test
    fun `EraseTile should take away the decoration when nothing stands on the tile`() {
        // Given
        val worldBuilder = WorldBuilder.create().placeDecoration(decorationId = "flowers", row = 1, column = 1, catalog = WorldBuilderMother.catalog())
        worldBuilderRepository.save(worldBuilder.pullEvents().second)
        // When
        eraseTile(row = 1, column = 1)
        // Then
        worldBuilderRepository.search()!!.toDto().decorations shouldBe emptyList()
        eventBus.shouldHavePublishedEvents(DecorationErased(decorationId = "flowers", row = 1, column = 1))
    }

    @Test
    fun `EraseTile should fail when the world has not been created`() {
        // When
        val erase = { eraseTile(row = 1, column = 1) }
        // Then
        shouldThrow<WorldNotCreated> { erase() }
    }
}
