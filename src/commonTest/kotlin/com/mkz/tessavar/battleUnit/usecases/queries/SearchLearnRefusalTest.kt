package com.mkz.tessavar.battleUnit.usecases.queries

import com.mkz.tessavar.battleUnit.domain.BattleUnit.Dto.LearnRefusalDto
import com.mkz.tessavar.battleUnit.domain.BattleUnitMother.battleUnit
import com.mkz.tessavar.shared.usecases.InMemoryQueries
import com.mkz.tessavar.unit.domain.UnitMother.unit
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class SearchLearnRefusalTest {
    private val queries = InMemoryQueries()
    private val searchLearnRefusal = queries.searchLearnRefusal

    @Test
    fun `should be null when the battle unit can learn the ability`() {
        // Given
        queries.battleUnitRepository.create(battleUnit(id = "viking-1", unit = unit(startingAbilities = listOf("sword")).toDto()))
        // When
        val result = searchLearnRefusal(battleUnitId = "viking-1", abilityId = "teleport")
        // Then
        result.shouldBeNull()
    }

    @Test
    fun `should be the ability known when the battle unit already knows the ability`() {
        // Given
        queries.battleUnitRepository.create(battleUnit(id = "knight-1", unit = unit(startingAbilities = listOf("sword", "teleport")).toDto()))
        // When
        val result = searchLearnRefusal(battleUnitId = "knight-1", abilityId = "teleport")
        // Then
        result shouldBe LearnRefusalDto.ABILITY_KNOWN
    }

    @Test
    fun `should be no battle unit when the battle unit does not exist`() {
        // Given
        // When
        val result = searchLearnRefusal(battleUnitId = "unknown-battle-unit", abilityId = "teleport")
        // Then
        result shouldBe LearnRefusalDto.NO_BATTLE_UNIT
    }
}
