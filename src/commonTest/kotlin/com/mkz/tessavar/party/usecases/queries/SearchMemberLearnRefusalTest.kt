package com.mkz.tessavar.party.usecases.queries

import com.mkz.tessavar.battleUnit.domain.BattleUnitMother.battleUnit
import com.mkz.tessavar.party.domain.Party.Dto.LearnRefusalDto
import com.mkz.tessavar.party.domain.PartyMother.party
import com.mkz.tessavar.shared.usecases.InMemoryQueries
import com.mkz.tessavar.unit.domain.UnitMother.unit
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlin.test.BeforeTest
import kotlin.test.Test

class SearchMemberLearnRefusalTest {
    private val queries = InMemoryQueries()
    private val searchMemberLearnRefusal = SearchMemberLearnRefusal(queries.partyRepository, queries.searchLearnRefusal)

    @BeforeTest
    fun setUp() {
        queries.battleUnitRepository.create(battleUnit(id = "knight-1", unit = unit(startingAbilities = listOf("sword")).toDto()))
        queries.battleUnitRepository.create(battleUnit(id = "rat-1", unit = unit(startingAbilities = emptyList()).toDto()))
    }

    @Test
    fun `should be null when the party member can learn the ability`() {
        // Given
        queries.partyRepository.save(party(battleUnitIds = listOf("knight-1")))
        // Then
        searchMemberLearnRefusal(battleUnitId = "knight-1", abilityId = "teleport").shouldBeNull()
    }

    @Test
    fun `should be the ability known when the party member already knows the ability`() {
        // Given
        queries.partyRepository.save(party(battleUnitIds = listOf("knight-1")))
        // Then
        searchMemberLearnRefusal(battleUnitId = "knight-1", abilityId = "sword") shouldBe LearnRefusalDto.ABILITY_KNOWN
    }

    @Test
    fun `should be not a party member when the battle unit is no party member`() {
        // Given
        queries.partyRepository.save(party(battleUnitIds = listOf("knight-1")))
        // Then
        searchMemberLearnRefusal(battleUnitId = "rat-1", abilityId = "teleport") shouldBe LearnRefusalDto.NOT_A_PARTY_MEMBER
    }

    @Test
    fun `should be not a party member when there is no party`() {
        // Then
        searchMemberLearnRefusal(battleUnitId = "knight-1", abilityId = "teleport") shouldBe LearnRefusalDto.NOT_A_PARTY_MEMBER
    }

    @Test
    fun `should be the maximum abilities when the party member already knows its maximum`() {
        // Given
        queries.battleUnitRepository.create(battleUnit(id = "goat-1", unit = unit(startingAbilities = List(6) { index -> "ability-$index" }).toDto()))
        queries.partyRepository.save(party(battleUnitIds = listOf("goat-1")))
        // Then
        searchMemberLearnRefusal(battleUnitId = "goat-1", abilityId = "teleport") shouldBe LearnRefusalDto.MAXIMUM_ABILITIES
    }
}
