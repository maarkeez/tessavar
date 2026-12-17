package com.mkz.tessavar.storybook.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.BattleUnitInfo
import com.mkz.tessavar.screen.adapters.presentation.CastPreviewView
import com.mkz.tessavar.screen.adapters.presentation.EffectsView
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ComponentDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ControlDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.StoryDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ValueDto
import korlibs.korge.view.View

object CastPreviewViewStories : StoryBinding {
    private const val DEFAULT_ABILITY = "mushroom"
    private const val DEFAULT_CASTER = "hero"
    private const val DEFAULT_RECIPIENT = "goat-wizard"
    private const val MAXIMUM_HEALTH = 30
    private const val CASTER_HEALTH = 20
    private const val CASTER_MANA = 20
    private const val RECIPIENT_MANA = 10
    private const val RECIPIENTS_LIMIT = 4
    private const val EFFECTS_LIMIT = 4

    private const val MIXED_RECIPIENTS = "mixed"

    private data class HealthChange(
        val unitId: String,
        val healthBefore: Int,
        val healthAfter: Int,
    )

    private val MIXED_HEALTH_CHANGES =
        listOf(
            HealthChange("viking-warrior", healthBefore = 150, healthAfter = 138),
            HealthChange("rat", healthBefore = 20, healthAfter = 8),
            HealthChange("bat", healthBefore = 10, healthAfter = 0),
        )

    private const val ABILITY = "ability"
    private const val CASTER = "caster"
    private const val RECIPIENT = "recipient"
    private const val RECIPIENTS = "recipients"
    private const val MANA_COST = "manaCost"
    private const val CASTER_HEALTH_AFTER = "casterHealthAfter"
    private const val RECIPIENT_HEALTH_AFTER = "recipientHealthAfter"
    private const val EFFECTS = "effects"
    private const val NEW_EFFECTS = "newEffects"
    private const val CONDITIONAL_ABILITY = "thunder"
    private const val SOAK_REMAINING_DURATION = 2
    private const val STUN_DURATION = 1
    private const val STUN_LONG_DURATION = 2

    private val oneEnemy =
        StoryDto(
            id = "screen-cast-preview--one-enemy",
            name = "One enemy",
            description = "An ability cast on an enemy: the ability and its caster on a line with the mana it spends, then the enemy's row with the health it would lose.",
            args = emptyMap(),
        )
    private val selfCast =
        StoryDto(
            id = "screen-cast-preview--self-cast",
            name = "Self cast",
            description = "An ability cast on the caster alone, e.g.: a heal: only its row, with the health it would gain in green.",
            args = mapOf(ABILITY to ValueDto.text("heal"), RECIPIENTS to ValueDto.int(0), CASTER_HEALTH_AFTER to ValueDto.int(25)),
        )
    private val severalEnemies =
        StoryDto(
            id = "screen-cast-preview--several-enemies",
            name = "Several enemies",
            description = "Three enemies, a row each, all in sight: there is no scroll.",
            args = mapOf(RECIPIENTS to ValueDto.int(3)),
        )
    private val defeat =
        StoryDto(
            id = "screen-cast-preview--defeat",
            name = "Defeat",
            description = "An enemy that the cast would defeat: it reads KO, its portrait ringed grey.",
            args = mapOf(RECIPIENT_HEALTH_AFTER to ValueDto.int(0)),
        )
    private val newEffects =
        StoryDto(
            id = "screen-cast-preview--new-effects",
            name = "New effects",
            description = "The effects the cast would apply, after the ones the battle units have already.",
            args = mapOf(NEW_EFFECTS to ValueDto.int(2)),
        )

    private val conditional =
        StoryDto(
            id = "screen-cast-preview--conditional",
            name = "Conditional",
            description = "Thunder on a soaked enemy: its row shows the soak it has, then the stun and the longer stun the cast would apply. On a dry enemy, only the stun would show.",
            args = mapOf(ABILITY to ValueDto.text(CONDITIONAL_ABILITY), CASTER to ValueDto.text("storm-bat"), RECIPIENT_HEALTH_AFTER to ValueDto.int(MAXIMUM_HEALTH)),
        )

    private val mixedRecipients =
        StoryDto(
            id = "screen-cast-preview--mixed-recipients",
            name = "Mixed recipients",
            description = "Three enemies from 10 to 150 health, the last one defeated: their bars line up, with the values at the right edge.",
            args = mapOf(RECIPIENT to ValueDto.text(MIXED_RECIPIENTS), RECIPIENTS to ValueDto.int(MIXED_HEALTH_CHANGES.size)),
        )

    override fun component(context: StoryContext) =
        ComponentDto(
            id = "screen-cast-preview",
            group = "Screen",
            title = "Cast preview",
            description =
                "The cast waiting to be confirmed, in the HUD, as a forecast: the ability and its caster, then a row per battle unit it changes. " +
                    "effects: the ones every battle unit has already. newEffects: the ones the cast would apply to each. recipient: with mixed, enemies whose health differs, in place of recipientHealthAfter. With thunder, the enemy is soaked, and the cast would stun it twice.",
            controls =
                listOf(
                    ControlDto.pick(ABILITY, context.abilityIds()),
                    ControlDto.pick(CASTER, context.unitIds()),
                    ControlDto.pick(RECIPIENT, context.unitIds() + MIXED_RECIPIENTS),
                    ControlDto.int(RECIPIENTS, minimum = 0, maximum = RECIPIENTS_LIMIT),
                    ControlDto.int(MANA_COST, minimum = 0, maximum = CASTER_MANA),
                    ControlDto.int(CASTER_HEALTH_AFTER, minimum = 0, maximum = MAXIMUM_HEALTH),
                    ControlDto.int(RECIPIENT_HEALTH_AFTER, minimum = 0, maximum = MAXIMUM_HEALTH),
                    ControlDto.int(EFFECTS, minimum = 0, maximum = EFFECTS_LIMIT),
                    ControlDto.int(NEW_EFFECTS, minimum = 0, maximum = EFFECTS_LIMIT),
                ),
            args =
                mapOf(
                    ABILITY to ValueDto.text(DEFAULT_ABILITY),
                    CASTER to ValueDto.text(DEFAULT_CASTER),
                    RECIPIENT to ValueDto.text(DEFAULT_RECIPIENT),
                    RECIPIENTS to ValueDto.int(1),
                    MANA_COST to ValueDto.int(10),
                    CASTER_HEALTH_AFTER to ValueDto.int(CASTER_HEALTH),
                    RECIPIENT_HEALTH_AFTER to ValueDto.int(18),
                    EFFECTS to ValueDto.int(0),
                    NEW_EFFECTS to ValueDto.int(0),
                ),
            stories = listOf(oneEnemy, selfCast, severalEnemies, defeat, newEffects, conditional, mixedRecipients),
        )

    override fun render(
        args: Args,
        context: StoryContext,
    ): View {
        val isConditional = args.text(ABILITY) == CONDITIONAL_ABILITY
        val effects = context.effects(args.int(EFFECTS), args.int(NEW_EFFECTS))
        val currentEffects = effects.filterNot { effect -> effect.isNew }
        val caster =
            BattleUnitInfo(
                unitId = args.text(CASTER),
                remainingHealth = CASTER_HEALTH,
                maximumHealth = MAXIMUM_HEALTH,
                remainingMana = CASTER_MANA,
                maximumMana = CASTER_MANA,
                effects = effects,
                isHumanPlayers = true,
            )
        val healthChanges =
            if (args.text(RECIPIENT) == MIXED_RECIPIENTS) {
                MIXED_HEALTH_CHANGES
            } else {
                listOf(HealthChange(args.text(RECIPIENT), healthBefore = MAXIMUM_HEALTH, healthAfter = args.int(RECIPIENT_HEALTH_AFTER)))
            }

        fun recipient(healthChange: HealthChange) =
            CastPreviewView.Recipient(
                battleUnit =
                    BattleUnitInfo(
                        unitId = healthChange.unitId,
                        remainingHealth = healthChange.healthBefore,
                        maximumHealth = healthChange.healthBefore,
                        remainingMana = RECIPIENT_MANA,
                        maximumMana = RECIPIENT_MANA,
                        effects =
                            if (isConditional) {
                                currentEffects + EffectsView.Effect("soak", remainingDuration = SOAK_REMAINING_DURATION) +
                                    listOf("stun" to STUN_DURATION, "stun-long" to STUN_LONG_DURATION).map { (effectId, duration) ->
                                        EffectsView.Effect(effectId, remainingDuration = duration, isNew = true)
                                    }
                            } else {
                                effects
                            },
                        isHumanPlayers = false,
                    ),
                remainingHealth = healthChange.healthAfter,
            )
        return CastPreviewView(context.resourcesLoader, context.messages).apply {
            display(
                abilityId = args.text(ABILITY),
                theme = context.abilityTheme(args.text(ABILITY)),
                casterBattleUnit = caster,
                manaCost = args.int(MANA_COST),
                recipients = List(args.int(RECIPIENTS)) { index -> recipient(healthChanges[index % healthChanges.size]) },
                casterRemainingHealth = args.int(CASTER_HEALTH_AFTER),
            )
        }
    }
}
