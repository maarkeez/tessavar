package com.mkz.tessavar.ability.domain

sealed class AbilityError(
    message: String,
) : Throwable(message = message) {
    class InvalidTargeting : AbilityError(message = "Invalid targeting")

    class AbilityEffectDoesNotExist : AbilityError(message = "Ability effect does not exist")

    class EmptyAbilityId : AbilityError(message = "Ability id is empty")

    class NegativeAbilityManaCost : AbilityError(message = "Ability mana cost is negative")

    class AbilityManaCostAboveLimit : AbilityError(message = "Ability mana cost is higher than 999")

    class NegativeAbilityCooldown : AbilityError(message = "Ability cooldown is negative")

    class AbilityCooldownAboveLimit : AbilityError(message = "Ability cooldown is higher than 99")

    class AbilitySummonDurationBelowMinimum : AbilityError(message = "Ability summon duration is lower than 1")

    class AbilitySummonDurationAboveLimit : AbilityError(message = "Ability summon duration is higher than 99")

    class AbilitySummonDurationMissing : AbilityError(message = "Ability deploying a battle unit requires a summon duration")

    class AbilitySummonDurationNotAllowed : AbilityError(message = "Only an ability deploying a battle unit can have a summon duration")

    class AbilityRangeBelowMinimum : AbilityError(message = "Ability range is lower than 1")

    class AbilityRangeAboveLimit : AbilityError(message = "Ability range is higher than 99")

    class AbilityRangeMissing : AbilityError(message = "Ability cast on a vacant tile adjacent to another battle unit requires a range")

    class AbilityRangeNotAllowed : AbilityError(message = "Only an ability cast on a vacant tile adjacent to another battle unit can have a range")

    class AbilityEmptyEffects : AbilityError(message = "At least one effect is required")

    class AbilityEffectsAboveLimit : AbilityError(message = "Maximum of 3 effects are allowed")
}
