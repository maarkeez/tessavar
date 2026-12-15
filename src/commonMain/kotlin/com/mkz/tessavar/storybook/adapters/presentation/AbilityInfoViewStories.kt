package com.mkz.tessavar.storybook.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.AbilityInfoView
import com.mkz.tessavar.screen.adapters.presentation.AbilityInfoView.AbilityInfo
import com.mkz.tessavar.screen.adapters.presentation.AbilityInfoView.AbilityInfo.Effect
import com.mkz.tessavar.screen.adapters.presentation.AbilityInfoView.AbilityInfo.Reason
import com.mkz.tessavar.screen.adapters.presentation.AbilityInfoView.AbilityInfo.Targeting
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ComponentDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ControlDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.StoryDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ValueDto
import korlibs.korge.view.View

object AbilityInfoViewStories : StoryBinding {
    private const val COOLDOWN_LIMIT = 9
    private const val MANA_LIMIT = 20

    private const val ABILITY = "ability"
    private const val COOLDOWN_TURNS_LEFT = "cooldownTurnsLeft"
    private const val REMAINING_MANA = "remainingMana"

    private fun abilities(context: StoryContext): Map<String, AbilityInfo> {
        fun ability(
            abilityId: String,
            manaCost: Int,
            cooldown: Int,
            targeting: Targeting,
            effects: List<Effect>,
            range: Int? = null,
        ) = AbilityInfo(abilityId, context.abilityTheme(abilityId), manaCost, cooldown, targeting, effects, range = range)

        return listOf(
            ability("sword", manaCost = 0, cooldown = 0, Targeting.ADJACENT_ENEMY, listOf(Effect.Damage(10))),
            ability("skull", manaCost = 10, cooldown = 0, Targeting.ADJACENT_ENEMY, listOf(Effect.Damage(10), Effect.OnDefeatedDamageAdjacentAllies(damage = 3, turns = 5))),
            ability("bat", manaCost = 10, cooldown = 0, Targeting.VACANT_TILE_ADJACENT_TO_CASTER, listOf(Effect.Summon(unitId = "bat", turns = 5, baseMaximumHealth = 10))),
            ability("mending", manaCost = 10, cooldown = 2, Targeting.CASTER, listOf(Effect.HealCaster(15), Effect.HealAdjacentAllies(15))),
            ability("teleport", manaCost = 5, cooldown = 1, Targeting.VACANT_TILE_ADJACENT_TO_ANOTHER_BATTLE_UNIT, listOf(Effect.Teleport), range = 4),
            ability("cleave", manaCost = 5, cooldown = 1, Targeting.ALL_ADJACENT_ENEMIES, listOf(Effect.Damage(15))),
            ability(
                "venom-strike",
                manaCost = 5,
                cooldown = 1,
                Targeting.ADJACENT_ENEMY,
                listOf(Effect.Damage(5), Effect.DamageOnPlayerTurnStarted(effectId = "venom-damage", damage = 3, turns = 5)),
            ),
            ability("poisoned-sword", manaCost = 5, cooldown = 1, Targeting.ADJACENT_ENEMY, listOf(Effect.DamageOnPlayerTurnStarted(effectId = "venom-damage", damage = 3, turns = 5))),
            ability("mushroom", manaCost = 10, cooldown = 0, Targeting.ALL_ADJACENT_ENEMIES, listOf(Effect.DamageOnPlayerTurnStarted(effectId = "venom-damage", damage = 3, turns = 5))),
            ability("heal", manaCost = 10, cooldown = 2, Targeting.CASTER, listOf(Effect.HealCaster(20))),
            ability("bee", manaCost = 10, cooldown = 0, Targeting.VACANT_TILE_ADJACENT_TO_CASTER, listOf(Effect.Summon(unitId = "bee", turns = 5, baseMaximumHealth = 10))),
            ability("splash", manaCost = 10, cooldown = 1, Targeting.ADJACENT_ENEMY, listOf(Effect.Resist(effectId = "soak", resistedEffectId = "burn", share = 50, turns = 2))),
            ability(
                "fireball",
                manaCost = 10,
                cooldown = 1,
                Targeting.ADJACENT_ENEMY,
                listOf(
                    Effect.DamageOnPlayerTurnStarted(effectId = "burn", damage = 4, turns = 2),
                    Effect.IfOngoing(ongoingEffectId = "venom-damage", effect = Effect.DamageAdjacentAllies(effectId = "venom-damage", damage = 3, turns = 5)),
                ),
            ),
            ability(
                "thunder",
                manaCost = 10,
                cooldown = 2,
                Targeting.ADJACENT_ENEMY,
                listOf(Effect.NegateActions(effectId = "stun", turns = 1), Effect.IfOngoing(ongoingEffectId = "soak", effect = Effect.NegateActions(effectId = "stun-long", turns = 2))),
            ),
            ability(
                "fire-punch",
                manaCost = 10,
                cooldown = 1,
                Targeting.ADJACENT_ENEMY,
                listOf(
                    Effect.Damage(5),
                    Effect.DamageOnPlayerTurnStarted(effectId = "burn", damage = 4, turns = 2),
                    Effect.IfOngoing(ongoingEffectId = "venom-damage", effect = Effect.DamageAdjacentAllies(effectId = "venom-damage", damage = 3, turns = 5)),
                ),
            ),
            ability(
                "thunder-punch",
                manaCost = 10,
                cooldown = 2,
                Targeting.ADJACENT_ENEMY,
                listOf(
                    Effect.Damage(5),
                    Effect.NegateActions(effectId = "stun", turns = 1),
                    Effect.IfOngoing(ongoingEffectId = "soak", effect = Effect.NegateActions(effectId = "stun-long", turns = 2)),
                ),
            ),
            ability(
                "water-punch",
                manaCost = 10,
                cooldown = 1,
                Targeting.ADJACENT_ENEMY,
                listOf(Effect.Damage(5), Effect.Resist(effectId = "soak", resistedEffectId = "burn", share = 50, turns = 2)),
            ),
        ).associateBy(AbilityInfo::abilityId)
    }

    private val sword = StoryDto(id = "screen-ability-info--sword", name = "Sword", description = "One effect, free and with no cooldown: no cooldown pill.", args = emptyMap())
    private val skull =
        StoryDto(
            id = "screen-ability-info--skull",
            name = "Skull",
            description = "An effect applied when the target is defeated, expanded one level.",
            args = mapOf(ABILITY to ValueDto.text("skull")),
        )
    private val bat = StoryDto(id = "screen-ability-info--bat", name = "Bat", description = "A summon, with its turns and health.", args = mapOf(ABILITY to ValueDto.text("bat")))
    private val mending =
        StoryDto(
            id = "screen-ability-info--mending",
            name = "Mending",
            description = "A heal of the caster and of its adjacent allies, marked green in the diagram.",
            args = mapOf(ABILITY to ValueDto.text("mending")),
        )
    private val teleport =
        StoryDto(
            id = "screen-ability-info--teleport",
            name = "Teleport",
            description = "A tile next to another unit, with how far it can be.",
            args = mapOf(ABILITY to ValueDto.text("teleport")),
        )
    private val inCooldown =
        StoryDto(
            id = "screen-ability-info--in-cooldown",
            name = "In cooldown",
            description = "Mending, cast last turn: the turns left, in an orange banner under its header.",
            args = mapOf(ABILITY to ValueDto.text("mending"), COOLDOWN_TURNS_LEFT to ValueDto.int(2)),
        )
    private val notEnoughMana =
        StoryDto(
            id = "screen-ability-info--not-enough-mana",
            name = "Not enough mana",
            description = "Bat, with 4 mana left: the mana missing, in a blue banner under its header.",
            args = mapOf(ABILITY to ValueDto.text("bat"), REMAINING_MANA to ValueDto.int(4)),
        )

    private val splash =
        StoryDto(
            id = "screen-ability-info--splash",
            name = "Splash",
            description = "A resist: the effect it soaks with, and the share of the damage of burn it lessens.",
            args = mapOf(ABILITY to ValueDto.text("splash")),
        )
    private val fireball =
        StoryDto(
            id = "screen-ability-info--fireball",
            name = "Fireball",
            description = "A burn, and the venom of a poisoned target spread to its adjacent allies, as a sentence that starts with the condition.",
            args = mapOf(ABILITY to ValueDto.text("fireball")),
        )
    private val thunder =
        StoryDto(
            id = "screen-ability-info--thunder",
            name = "Thunder",
            description = "A stun, and a longer one if the target is soaked, as a sentence that starts with the condition.",
            args = mapOf(ABILITY to ValueDto.text("thunder")),
        )
    private val firePunch =
        StoryDto(
            id = "screen-ability-info--fire-punch",
            name = "Fire Punch",
            description = "A party member's punch: its damage first, then the burn and the venom spread of Fireball.",
            args = mapOf(ABILITY to ValueDto.text("fire-punch")),
        )
    private val thunderPunch =
        StoryDto(
            id = "screen-ability-info--thunder-punch",
            name = "Thunder Punch",
            description = "A party member's punch: its damage first, then the stun of Thunder, and a longer one if the target is soaked.",
            args = mapOf(ABILITY to ValueDto.text("thunder-punch")),
        )
    private val waterPunch =
        StoryDto(
            id = "screen-ability-info--water-punch",
            name = "Water Punch",
            description = "A party member's punch: its damage first, then the soak of Splash.",
            args = mapOf(ABILITY to ValueDto.text("water-punch")),
        )

    override fun component(context: StoryContext) =
        ComponentDto(
            id = "screen-ability-info",
            group = "Screen",
            title = "Ability info",
            description = "What the selected ability does, as a card under the ability buttons: its costs as pills, why it can not be cast as a banner, its effects with their numbers in gold.",
            controls =
                listOf(
                    ControlDto.pick(ABILITY, abilities(context).keys.toList()),
                    ControlDto.int(COOLDOWN_TURNS_LEFT, minimum = 0, maximum = COOLDOWN_LIMIT),
                    ControlDto.int(REMAINING_MANA, minimum = 0, maximum = MANA_LIMIT),
                ),
            args = mapOf(ABILITY to ValueDto.text("sword"), COOLDOWN_TURNS_LEFT to ValueDto.int(0), REMAINING_MANA to ValueDto.int(MANA_LIMIT)),
            stories = listOf(sword, skull, bat, mending, teleport, inCooldown, notEnoughMana, splash, fireball, thunder, firePunch, thunderPunch, waterPunch),
        )

    override fun render(
        args: Args,
        context: StoryContext,
    ): View =
        AbilityInfoView(AbilityInfoView.WIDTH, context.resourcesLoader, context.messages).apply {
            display(abilityInfo(context, args.text(ABILITY), remainingCooldown = args.int(COOLDOWN_TURNS_LEFT), remainingMana = args.int(REMAINING_MANA)))
        }

    internal fun abilityInfo(
        context: StoryContext,
        abilityId: String,
        remainingCooldown: Int = 0,
        remainingMana: Int = MANA_LIMIT,
    ): AbilityInfo {
        val ability = abilities(context).getValue(abilityId)
        val reason =
            when {
                remainingCooldown > 0 -> Reason.Cooldown(remainingCooldown)
                remainingMana < ability.manaCost -> Reason.NotEnoughMana(manaCost = ability.manaCost, remainingMana = remainingMana)
                else -> null
            }
        return ability.copy(reason = reason)
    }
}
