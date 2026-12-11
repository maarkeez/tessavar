package com.mkz.tessavar.battlefield.usecases.queries

import com.mkz.tessavar.battlefield.adapters.storage.InMemoryBattlefieldRepository
import com.mkz.tessavar.battlefield.domain.BattlefieldMother.battlefield
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import kotlin.test.Test

class IsTileVacantTest {
    private val battlefieldRepository = InMemoryBattlefieldRepository()
    private val isTileVacant = IsTileVacant(battlefieldRepository)

    @Test
    fun `should return true when the tile is vacant and within boundaries`() {
        // Given
        battlefieldRepository.create(
            battlefield(),
        )
        // When
        val result = isTileVacant(1, 1)
        // Then
        result.shouldBeTrue()
    }

    @Test
    fun `should return false when the tile is occupied`() {
        // Given
        val battlefield =
            battlefield()
                .occupy(1, 1, "battle-unit-1")
                .pullEvents()
                .second
        battlefieldRepository.create(battlefield)
        // When
        val result = isTileVacant(1, 1)
        // Then
        result.shouldBeFalse()
    }

    @Test
    fun `should return false when the tile is out of boundaries`() {
        // Given
        battlefieldRepository.create(
            battlefield(),
        )
        // When
        val result = isTileVacant(5, 5)
        // Then
        result.shouldBeFalse()
    }

    @Test
    fun `should return true when the tile terrain can be occupied and has a single non occupiable adjacent terrain`() {
        // Given
        battlefieldRepository.create(
            battlefield(
                rows = 2,
                columns = 2,
                tiles =
                    listOf(
                        listOf("void", "sand"),
                        listOf("sand", "sand"),
                    ),
            ),
        )
        // When
        val result = isTileVacant(1, 0)
        // Then
        result.shouldBeTrue()
    }

    @Test
    fun `should return false when the tile terrain can not be occupied`() {
        // Given
        battlefieldRepository.create(
            battlefield(
                rows = 1,
                columns = 1,
                tiles = listOf(listOf("void")),
            ),
        )
        // When
        val result = isTileVacant(0, 0)
        // Then
        result.shouldBeFalse()
    }

    @Test
    fun `should return true when the tile terrain can be occupied and void is on two adjacent sides`() {
        // Given
        battlefieldRepository.create(
            battlefield(
                rows = 2,
                columns = 2,
                tiles =
                    listOf(
                        listOf("void", "void"),
                        listOf("sand", "void"),
                    ),
            ),
        )
        // When
        val result = isTileVacant(1, 0)
        // Then
        result.shouldBeTrue()
    }
}
