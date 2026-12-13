package com.mkz.tessavar.decoration.usecases.queries

import com.mkz.tessavar.decoration.adapters.storage.InMemoryDecorationRepository
import com.mkz.tessavar.decoration.domain.DecorationMother.decoration
import io.kotest.matchers.collections.shouldContainExactly
import kotlin.test.Test

class SearchDecorationsTest {
    private val decorationRepository = InMemoryDecorationRepository()
    private val searchDecorations = SearchDecorations(decorationRepository)

    @Test
    fun `should give the decorations placed, the lowest draw order first`() {
        // Given
        val flowers = decoration(id = "flowers", drawOrder = 1)
        val grassTufts = decoration(id = "grass-tufts", drawOrder = 0)
        decorationRepository.save(flowers)
        decorationRepository.save(grassTufts)
        // When
        val decorations = searchDecorations()
        // Then
        decorations.shouldContainExactly(grassTufts.toDto(), flowers.toDto())
    }
}
