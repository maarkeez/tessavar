package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.AbilityInfoView.AbilityInfo
import com.mkz.tessavar.screen.adapters.presentation.ItemInfoView.ItemInfo

object ItemInfoMother {
    val teleport =
        AbilityInfo(
            abilityId = "teleport",
            theme = AbilityIconView.Theme.ARCANE,
            manaCost = 5,
            cooldown = 1,
            targeting = AbilityInfo.Targeting.VACANT_TILE_ADJACENT_TO_ANOTHER_BATTLE_UNIT,
            effects = listOf(AbilityInfo.Effect.Teleport),
            range = 4,
        )

    val hammer = ItemInfo("hammer", ItemInfo.Type.WEAPON, gold = 25, sentences = listOf(ItemInfo.Sentence.IncreaseMaximumHealth(20), ItemInfo.Sentence.IncreaseMaximumMana(20)))

    val healthElixir = ItemInfo("health-elixir", ItemInfo.Type.CONSUMABLE, gold = 12, sentences = listOf(ItemInfo.Sentence.Heal(30)))

    val teleportEssence = ItemInfo("teleport-essence", ItemInfo.Type.CONSUMABLE, gold = 50, sentences = listOf(ItemInfo.Sentence.LearnAbility("teleport")), taughtAbility = teleport)

    val teleportKnown = ItemInfo.Reason.AbilityKnown(unitId = "hero", abilityId = "teleport")
}
