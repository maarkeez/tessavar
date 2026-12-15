package com.mkz.tessavar.party.usecases.queries

import com.mkz.tessavar.battleUnit.domain.BattleUnit
import com.mkz.tessavar.battleUnit.usecases.queries.SearchLearnRefusal
import com.mkz.tessavar.party.domain.Party.Dto.LearnRefusalDto
import com.mkz.tessavar.party.domain.PartyRepository

class SearchMemberLearnRefusal(
    private val partyRepository: PartyRepository,
    private val searchLearnRefusal: SearchLearnRefusal,
) {
    operator fun invoke(
        battleUnitId: String,
        abilityId: String,
    ): LearnRefusalDto? {
        val party = partyRepository.search() ?: return LearnRefusalDto.NOT_A_PARTY_MEMBER
        if (battleUnitId !in party.toDto().battleUnitIds) return LearnRefusalDto.NOT_A_PARTY_MEMBER
        return when (searchLearnRefusal(battleUnitId, abilityId)) {
            BattleUnit.Dto.LearnRefusalDto.NO_BATTLE_UNIT -> LearnRefusalDto.NOT_A_PARTY_MEMBER
            BattleUnit.Dto.LearnRefusalDto.ABILITY_KNOWN -> LearnRefusalDto.ABILITY_KNOWN
            BattleUnit.Dto.LearnRefusalDto.MAXIMUM_ABILITIES -> LearnRefusalDto.MAXIMUM_ABILITIES
            null -> null
        }
    }
}
