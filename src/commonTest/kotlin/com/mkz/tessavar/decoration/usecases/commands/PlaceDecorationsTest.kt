package com.mkz.tessavar.decoration.usecases.commands

import com.mkz.tessavar.decoration.adapters.storage.InMemoryDecorationRepository
import com.mkz.tessavar.decoration.domain.DecorationEvent.DecorationPlaced
import com.mkz.tessavar.decoration.domain.DecorationMother.decoration
import com.mkz.tessavar.decoration.usecases.services.FakeDecorationLoader
import com.mkz.tessavar.shared.domain.FakeEventBus
import com.mkz.tessavar.shared.domain.shouldHavePublishedEvents
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class PlaceDecorationsTest {
    private val decorationRepository = InMemoryDecorationRepository()
    private val eventBus = FakeEventBus()

    @Test
    fun `should place every loaded decoration when the decorations are placed`() {
        // Given
        val grassTufts = decoration(id = "grass-tufts", drawOrder = 0).toDto()
        val flowers = decoration(id = "flowers", drawOrder = 1).toDto()
        val placeDecorations = PlaceDecorations(FakeDecorationLoader(listOf(grassTufts, flowers)), decorationRepository, eventBus)
        // When
        placeDecorations()
        // Then
        decorationRepository.searchById("grass-tufts")?.toDto() shouldBe grassTufts
        decorationRepository.searchById("flowers")?.toDto() shouldBe flowers
        eventBus.shouldHavePublishedEvents(DecorationPlaced(decorationId = "grass-tufts"), DecorationPlaced(decorationId = "flowers"))
    }
}
