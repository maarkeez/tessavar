package com.mkz.tessavar.worldBuilder.usecases.commands

import com.mkz.tessavar.shared.domain.FakeEventBus
import com.mkz.tessavar.shared.domain.shouldHavePublishedEvents
import com.mkz.tessavar.worldBuilder.adapters.storage.InMemoryWorldBuilderRepository
import com.mkz.tessavar.worldBuilder.domain.WorldBuilder
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderError.WorldNotCreated
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.DecorationFilled
import com.mkz.tessavar.worldBuilder.usecases.services.FakeCatalog
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class FillDecorationTest {
    private val worldBuilderRepository = InMemoryWorldBuilderRepository()
    private val eventBus = FakeEventBus()

    private val fillDecoration = FillDecoration(worldBuilderRepository, FakeCatalog(), eventBus)

    @Test
    fun `FillDecoration should place the decoration on the connected area of one terrain`() {
        // Given
        worldBuilderRepository.save(WorldBuilder.create().pullEvents().second)
        // When
        fillDecoration(decorationId = "flowers", row = 2, column = 3)
        // Then
        worldBuilderRepository
            .search()!!
            .toDto()
            .decorations
            .single()
            .tiles
            .size shouldBe 256
        eventBus.shouldHavePublishedEvents(DecorationFilled(decorationId = "flowers", row = 2, column = 3, tileCount = 256))
    }

    @Test
    fun `FillDecoration should fail when the world has not been created`() {
        // When
        val decorate = { fillDecoration(decorationId = "flowers", row = 2, column = 3) }
        // Then
        shouldThrow<WorldNotCreated> { decorate() }
    }
}
