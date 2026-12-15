package com.mkz.tessavar.battleUnit.usecases.queries

import com.mkz.tessavar.battleUnit.domain.BattleUnit.Dto.LearnRefusalDto
import com.mkz.tessavar.battleUnit.domain.BattleUnitRepository

class SearchLearnRefusal(
    private val battleUnitRepository: BattleUnitRepository,
) {
    operator fun invoke(
        battleUnitId: String,
        abilityId: String,
    ): LearnRefusalDto? {
        val battleUnit = battleUnitRepository.searchById(battleUnitId) ?: return LearnRefusalDto.NO_BATTLE_UNIT
        return battleUnit.learnRefusal(abilityId)
    }
}
