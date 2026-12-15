package com.mkz.tessavar.battlefield.usecases.queries

import io.kotest.matchers.shouldBe
import kotlin.test.Test

class SearchTilesApartTest {
    private val searchTilesApart = SearchTilesApart()

    @Test
    fun `should return the rows plus the columns between two tiles`() {
        // Given
        // When
        val tilesApart = searchTilesApart(fromRow = 44, fromColumn = 12, toRow = 43, toColumn = 10)
        // Then
        tilesApart shouldBe 3
    }

    @Test
    fun `should return zero when both tiles are the same`() {
        // Given
        // When
        val tilesApart = searchTilesApart(fromRow = 44, fromColumn = 12, toRow = 44, toColumn = 12)
        // Then
        tilesApart shouldBe 0
    }
}
