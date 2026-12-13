package com.mkz.tessavar.worldBuilder.usecases.commands

import com.mkz.tessavar.shared.domain.FakeEventBus
import com.mkz.tessavar.shared.domain.shouldHavePublishedEvents
import com.mkz.tessavar.worldBuilder.adapters.storage.InMemoryWorldBuilderRepository
import com.mkz.tessavar.worldBuilder.domain.WorldBuilder
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderError.WorldNotCreated
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.DecorationPlaced
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderMother.decoration
import com.mkz.tessavar.worldBuilder.usecases.services.FakeCatalog
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class PlaceDecorationTest {
    private val worldBuilderRepository = InMemoryWorldBuilderRepository()
    private val eventBus = FakeEventBus()

    private val placeDecoration = PlaceDecoration(worldBuilderRepository, FakeCatalog(), eventBus)

    @Test
    fun `PlaceDecoration should place the decoration on the tile`() {
        // Given
        worldBuilderRepository.save(WorldBuilder.create().pullEvents().second)
        // When
        placeDecoration(decorationId = "flowers", row = 2, column = 3)
        // Then
        worldBuilderRepository.search()!!.toDto().decorations shouldBe listOf(decoration("flowers", 2 to 3))
        eventBus.shouldHavePublishedEvents(DecorationPlaced(decorationId = "flowers", row = 2, column = 3))
    }

    @Test
    fun `PlaceDecoration should fail when the world has not been created`() {
        // When
        val decorate = { placeDecoration(decorationId = "flowers", row = 2, column = 3) }
        // Then
        shouldThrow<WorldNotCreated> { decorate() }
    }
}
