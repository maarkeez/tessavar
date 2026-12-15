package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.ability.domain.Ability
import com.mkz.tessavar.battleUnit.domain.BattleUnit
import com.mkz.tessavar.effect.domain.Effect
import com.mkz.tessavar.effect.domain.Effect.Dto.EffectOutcomeDto
import com.mkz.tessavar.effect.domain.Effect.Dto.TimingDto.TimingTypeDto
import com.mkz.tessavar.inventory.domain.Inventory.Dto.ConsumeRefusalDto
import com.mkz.tessavar.lootableItem.domain.LootableItem
import com.mkz.tessavar.lootableItem.domain.LootableItem.Dto.LootTypeDto
import com.mkz.tessavar.lootableItem.domain.LootableItem.Dto.LootTypeDto.EquippableDto.EquipmentZoneDto
import com.mkz.tessavar.screen.adapters.presentation.ItemInfoView.ItemInfo
import com.mkz.tessavar.unit.domain.Unit

internal object ItemInfoMapper {
    fun itemInfo(
        lootableItem: LootableItem.Dto,
        gold: Int?,
        reason: ItemInfo.Reason?,
        searchEffect: (String) -> Effect.Dto?,
        searchAbility: (String) -> Ability.Dto?,
        searchUnit: (String) -> Unit.Dto?,
    ): ItemInfo {
        val sentences = effectIds(lootableItem).map { effectId -> sentence(lootableItem, effectId, searchEffect) }
        val taughtAbilityId = sentences.firstNotNullOfOrNull { sentence -> (sentence as? ItemInfo.Sentence.LearnAbility)?.abilityId }
        return ItemInfo(
            lootableItemId = lootableItem.id,
            type = type(lootableItem.lootType),
            gold = gold,
            sentences = sentences,
            taughtAbility =
                taughtAbilityId?.let { abilityId ->
                    val ability = searchAbility(abilityId) ?: error("The item '${lootableItem.id}' teaches the ability '$abilityId', which does not exist")
                    AbilityInfoMapper.abilityInfo(ability, searchEffect, searchUnit)
                },
            reason = reason,
        )
    }

    fun reason(
        lootableItem: LootableItem.Dto,
        refusal: ConsumeRefusalDto?,
        battleUnit: BattleUnit.Dto,
        searchEffect: (String) -> Effect.Dto?,
    ): ItemInfo.Reason? =
        when (refusal) {
            ConsumeRefusalDto.ABILITY_KNOWN ->
                effectIds(lootableItem)
                    .mapNotNull { effectId -> searchEffect(effectId)?.outcome?.learnAbility?.abilityId }
                    .firstOrNull { abilityId -> abilityId in battleUnit.knownAbilities }
                    ?.let { abilityId -> ItemInfo.Reason.AbilityKnown(unitId = battleUnit.unitId, abilityId = abilityId) }
            ConsumeRefusalDto.MAXIMUM_ABILITIES -> ItemInfo.Reason.MaximumAbilitiesKnown(unitId = battleUnit.unitId, count = battleUnit.knownAbilities.size)
            ConsumeRefusalDto.NOT_CONSUMABLE, ConsumeRefusalDto.NOT_A_PARTY_MEMBER, ConsumeRefusalDto.NOT_STORED, null -> null
        }

    private fun effectIds(lootableItem: LootableItem.Dto): List<String> = (lootableItem.lootType.consumable?.effectIds ?: lootableItem.lootType.equippable?.effectIds).orEmpty().toList()

    private fun type(lootType: LootTypeDto): ItemInfo.Type =
        when (lootType.type) {
            LootTypeDto.TypeDto.CONSUMABLE -> ItemInfo.Type.CONSUMABLE
            LootTypeDto.TypeDto.INGREDIENT -> ItemInfo.Type.INGREDIENT
            LootTypeDto.TypeDto.EQUIPPABLE ->
                when (lootType.equippable!!.equipmentZone) {
                    EquipmentZoneDto.HEAD -> ItemInfo.Type.HEAD
                    EquipmentZoneDto.BODY -> ItemInfo.Type.BODY
                    EquipmentZoneDto.ARMS -> ItemInfo.Type.ARMS
                    EquipmentZoneDto.LEGS -> ItemInfo.Type.LEGS
                    EquipmentZoneDto.WEAPON -> ItemInfo.Type.WEAPON
                }
        }

    private fun sentence(
        lootableItem: LootableItem.Dto,
        effectId: String,
        searchEffect: (String) -> Effect.Dto?,
    ): ItemInfo.Sentence {
        val effect = searchEffect(effectId) ?: error("The item '${lootableItem.id}' has the effect '$effectId', which does not exist")
        val outcome = effect.outcome
        return when (outcome.type to effect.timing.type) {
            EffectOutcomeDto.TypeDto.HEAL to TimingTypeDto.IMMEDIATELY -> ItemInfo.Sentence.Heal(healing = outcome.heal!!.healing)
            EffectOutcomeDto.TypeDto.RESTORE_MANA to TimingTypeDto.IMMEDIATELY -> ItemInfo.Sentence.RestoreMana(mana = outcome.restoreMana!!.mana)
            EffectOutcomeDto.TypeDto.LEARN_ABILITY to TimingTypeDto.IMMEDIATELY -> ItemInfo.Sentence.LearnAbility(abilityId = outcome.learnAbility!!.abilityId)
            EffectOutcomeDto.TypeDto.INCREASE_MAXIMUM_HEALTH to TimingTypeDto.WHILE_EQUIPPED ->
                ItemInfo.Sentence.IncreaseMaximumHealth(amount = outcome.increaseMaximumHealth!!.maximumHealth)
            EffectOutcomeDto.TypeDto.INCREASE_MAXIMUM_MANA to TimingTypeDto.WHILE_EQUIPPED -> ItemInfo.Sentence.IncreaseMaximumMana(amount = outcome.increaseMaximumMana!!.maximumMana)
            else -> error("The item '${lootableItem.id}' has the effect '${effect.id}' (${outcome.type}, ${effect.timing.type}), which has no sentence in ItemInfoMapper")
        }
    }
}
