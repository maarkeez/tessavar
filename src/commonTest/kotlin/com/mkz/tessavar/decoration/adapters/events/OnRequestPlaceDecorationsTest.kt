package com.mkz.tessavar.decoration.adapters.events

import com.mkz.tessavar.decoration.adapters.storage.InMemoryDecorationRepository
import com.mkz.tessavar.decoration.domain.DecorationEvent
import com.mkz.tessavar.decoration.domain.DecorationMother.decoration
import com.mkz.tessavar.decoration.usecases.commands.PlaceDecorations
import com.mkz.tessavar.decoration.usecases.services.FakeDecorationLoader
import com.mkz.tessavar.shared.adapters.events.InMemoryEventBus
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class OnRequestPlaceDecorationsTest {
    private val eventBus = InMemoryEventBus()
    private val decorationRepository = InMemoryDecorationRepository()
    private val grassTufts = decoration(id = "grass-tufts").toDto()
    private val onRequestPlaceDecorations =
        OnRequestPlaceDecorations(
            PlaceDecorations(FakeDecorationLoader(listOf(grassTufts)), decorationRepository, eventBus),
            eventBus,
        )

    @Test
    fun `should place the decorations when they are requested`() {
        // Given
        eventBus.publish(DecorationEvent.RequestPlaceDecorations)
        // When
        eventBus.dispatch()
        // Then
        decorationRepository.searchById("grass-tufts")?.toDto() shouldBe grassTufts
    }
}
