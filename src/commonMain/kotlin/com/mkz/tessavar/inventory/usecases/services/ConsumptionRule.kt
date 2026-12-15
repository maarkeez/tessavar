package com.mkz.tessavar.inventory.usecases.services

import com.mkz.tessavar.effect.usecases.queries.SearchEffectById
import com.mkz.tessavar.inventory.domain.Inventory.Dto.ConsumeRefusalDto
import com.mkz.tessavar.inventory.domain.InventoryError.AbilityCanNotBeLearned
import com.mkz.tessavar.lootableItem.domain.LootableItem.Dto.LootTypeDto.ConsumableDto
import com.mkz.tessavar.party.domain.Party.Dto.LearnRefusalDto
import com.mkz.tessavar.party.usecases.queries.SearchMemberLearnRefusal

class ConsumptionRule(
    private val searchEffectById: SearchEffectById,
    private val searchMemberLearnRefusal: SearchMemberLearnRefusal,
) {
    fun refusal(
        battleUnitId: String,
        consumable: ConsumableDto,
    ): ConsumeRefusalDto? =
        consumable.effectIds.firstNotNullOfOrNull { effectId ->
            searchEffectById(effectId)?.outcome?.learnAbility?.abilityId?.let { abilityId ->
                when (searchMemberLearnRefusal(battleUnitId, abilityId)) {
                    LearnRefusalDto.NOT_A_PARTY_MEMBER -> ConsumeRefusalDto.NOT_A_PARTY_MEMBER
                    LearnRefusalDto.ABILITY_KNOWN -> ConsumeRefusalDto.ABILITY_KNOWN
                    LearnRefusalDto.MAXIMUM_ABILITIES -> ConsumeRefusalDto.MAXIMUM_ABILITIES
                    null -> null
                }
            }
        }

    fun requireConsumable(
        battleUnitId: String,
        consumable: ConsumableDto,
    ) {
        if (refusal(battleUnitId, consumable) != null) throw AbilityCanNotBeLearned()
    }
}
