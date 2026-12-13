package com.mkz.tessavar.decoration.domain

import com.mkz.tessavar.decoration.domain.Decoration.Dto.TileDto
import com.mkz.tessavar.decoration.domain.DecorationEvent.DecorationPlaced
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class DecorationTest {
    @Test
    fun `Place should place the decoration on its tiles, each once, when a tile is listed twice`() {
        // Given
        val dto = Decoration.Dto(id = "grass-tufts", drawOrder = 0, tiles = listOf(TileDto(2, 3), TileDto(2, 4), TileDto(2, 3)))
        // When
        val decoration = Decoration.place(dto)
        // Then
        decoration.toDto() shouldBe Decoration.Dto(id = "grass-tufts", drawOrder = 0, tiles = listOf(TileDto(2, 3), TileDto(2, 4)))
    }

    @Test
    fun `Place should publish the decoration placed event when the decoration is placed`() {
        // Given
        val dto = Decoration.Dto(id = "grass-tufts", drawOrder = 0, tiles = listOf(TileDto(2, 3)))
        // When
        val (events, decoration) = Decoration.place(dto).pullEvents()
        // Then
        events.shouldContainExactly(DecorationPlaced(decorationId = "grass-tufts"))
        decoration.pullEvents().first.shouldBeEmpty()
    }
}
