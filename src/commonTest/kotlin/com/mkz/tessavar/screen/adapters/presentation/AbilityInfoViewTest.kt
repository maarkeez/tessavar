package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.AbilityInfoView.AbilityInfo
import com.mkz.tessavar.screen.adapters.presentation.AbilityInfoView.AbilityInfo.Effect
import com.mkz.tessavar.screen.adapters.presentation.AbilityInfoView.AbilityInfo.Reason
import com.mkz.tessavar.screen.adapters.presentation.AbilityInfoView.AbilityInfo.Targeting
import com.mkz.tessavar.screen.adapters.presentation.AbilityInfoView.Mark
import com.mkz.tessavar.screen.adapters.presentation.GameSceneResourcesLoaderMother.loadedResourcesLoader
import com.mkz.tessavar.shared.adapters.presentation.HudStyle
import com.mkz.tessavar.shared.adapters.presentation.sharedViewsTest
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.doubles.shouldBeLessThanOrEqual
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import korlibs.korge.tests.ViewsForTesting
import kotlin.test.Test

class AbilityInfoViewTest : ViewsForTesting() {
    private val heightUnderFocusedHeader = 178.0

    private val skull =
        AbilityInfo(
            abilityId = "skull",
            theme = AbilityIconView.Theme.VENOM,
            manaCost = 10,
            cooldown = 0,
            targeting = Targeting.ADJACENT_ENEMY,
            effects = listOf(Effect.Damage(10), Effect.OnDefeatedDamageAdjacentAllies(damage = 3, turns = 5)),
        )
    private val mending =
        AbilityInfo(
            abilityId = "mending",
            theme = AbilityIconView.Theme.HEALING,
            manaCost = 10,
            cooldown = 2,
            targeting = Targeting.CASTER,
            effects = listOf(Effect.HealCaster(15), Effect.HealAdjacentAllies(15)),
        )

    private val thunder =
        AbilityInfo(
            abilityId = "thunder",
            theme = AbilityIconView.Theme.THUNDER,
            manaCost = 10,
            cooldown = 2,
            targeting = Targeting.ADJACENT_ENEMY,
            effects =
                listOf(
                    Effect.NegateActions(effectId = "stun", turns = 1),
                    Effect.IfOngoing(ongoingEffectId = "soak", effect = Effect.NegateActions(effectId = "stun-long", turns = 2)),
                ),
        )
    private val splash =
        AbilityInfo(
            abilityId = "splash",
            theme = AbilityIconView.Theme.WATER,
            manaCost = 10,
            cooldown = 1,
            targeting = Targeting.ADJACENT_ENEMY,
            effects = listOf(Effect.Resist(effectId = "soak", resistedEffectId = "burn", share = 50, turns = 2)),
        )
    private val fireball =
        AbilityInfo(
            abilityId = "fireball",
            theme = AbilityIconView.Theme.FIRE,
            manaCost = 10,
            cooldown = 1,
            targeting = Targeting.ADJACENT_ENEMY,
            effects =
                listOf(
                    Effect.DamageOnPlayerTurnStarted(effectId = "burn", damage = 4, turns = 2),
                    Effect.IfOngoing(ongoingEffectId = "venom-damage", effect = Effect.DamageAdjacentAllies(effectId = "venom-damage", damage = 3, turns = 5)),
                ),
        )
    private val teleport =
        AbilityInfo(
            abilityId = "teleport",
            theme = AbilityIconView.Theme.ARCANE,
            manaCost = 5,
            cooldown = 1,
            targeting = Targeting.VACANT_TILE_ADJACENT_TO_ANOTHER_BATTLE_UNIT,
            effects = listOf(Effect.Teleport),
            range = 4,
        )

    private suspend fun abilityInfoView() = AbilityInfoView(AbilityInfoView.WIDTH, loadedResourcesLoader(), MessagesMother.messages())

    @Test
    fun `AbilityInfoView should display the mana cost and cooldown as pills when it displays an ability`() =
        sharedViewsTest {
            // Given
            val abilityInfoView = abilityInfoView()
            // When
            abilityInfoView.display(mending)
            // Then
            abilityInfoView.isVisibleToUser().shouldBeTrue()
            abilityInfoView.abilityName() shouldBe "Mending"
            abilityInfoView.manaCost() shouldBe "10"
            abilityInfoView.cooldown() shouldBe "2"
            abilityInfoView.targeting() shouldBe "Yourself"
            abilityInfoView.reason().shouldBeNull()
        }

    @Test
    fun `AbilityInfoView should display no cooldown pill when the ability has no cooldown`() =
        sharedViewsTest {
            // Given
            val abilityInfoView = abilityInfoView()
            // When
            abilityInfoView.display(skull)
            // Then
            abilityInfoView.manaCost() shouldBe "10"
            abilityInfoView.cooldown().shouldBeNull()
        }

    @Test
    fun `AbilityInfoView should display one sentence per effect when the ability has several effects`() =
        sharedViewsTest {
            // Given
            val abilityInfoView = abilityInfoView()
            // When
            abilityInfoView.display(skull)
            // Then
            abilityInfoView.effects() shouldBe
                listOf(
                    "Deals 10 damage.",
                    "When defeated: poisons its adjacent allies (3 damage each turn for 5 turns).",
                )
        }

    @Test
    fun `AbilityInfoView should start the sentence of an effect with its condition when it applies only if the target has an ongoing effect`() =
        sharedViewsTest {
            // Given
            val abilityInfoView = abilityInfoView()
            // When
            abilityInfoView.display(thunder)
            // Then
            abilityInfoView.effects() shouldBe listOf("Stuns for 1 turn.", "If soaked: stuns for 2 turns.")
        }

    @Test
    fun `AbilityInfoView should name the effect and the damage it resists when the ability soaks`() =
        sharedViewsTest {
            // Given
            val abilityInfoView = abilityInfoView()
            // When
            abilityInfoView.display(splash)
            // Then
            abilityInfoView.effects() shouldBe listOf("Soaks: 50% less damage from burn for 2 turns.")
        }

    @Test
    fun `AbilityInfoView should tell the burn and the spread of venom when the ability is fireball`() =
        sharedViewsTest {
            // Given
            val abilityInfoView = abilityInfoView()
            // When
            abilityInfoView.display(fireball)
            // Then
            abilityInfoView.effects() shouldBe
                listOf(
                    "Burns: 4 damage each turn for 2 turns.",
                    "If poisoned: poisons its adjacent allies (3 damage each turn for 5 turns).",
                )
        }

    @Test
    fun `AbilityInfoView should translate the conditions when the language is Spanish`() =
        sharedViewsTest {
            // Given
            val abilityInfoView = AbilityInfoView(AbilityInfoView.WIDTH, loadedResourcesLoader(), MessagesMother.messages("es"))
            // When
            abilityInfoView.display(thunder)
            // Then
            abilityInfoView.effects() shouldBe listOf("Aturde durante 1 turno.", "Si está empapado: aturde durante 2 turnos.")
        }

    @Test
    fun `AbilityInfoView should display the numbers of the effects in gold when it displays an ability`() =
        sharedViewsTest {
            // Given
            val abilityInfoView = abilityInfoView()
            // When
            abilityInfoView.display(skull)
            // Then
            abilityInfoView.highlightedWords() shouldBe listOf("10", "(3", "5")
        }

    @Test
    fun `AbilityInfoView should display the reason as a banner when the ability is in cooldown`() =
        sharedViewsTest {
            // Given
            val abilityInfoView = abilityInfoView()
            // When
            abilityInfoView.display(mending.copy(reason = Reason.Cooldown(turnsLeft = 1)))
            // Then
            abilityInfoView.reason() shouldBe "Ready in 1 turn"
            abilityInfoView.isReasonInBanner().shouldBeTrue()
        }

    @Test
    fun `AbilityInfoView should display the mana missing when the ability costs more mana than is left`() =
        sharedViewsTest {
            // Given
            val abilityInfoView = abilityInfoView()
            // When
            abilityInfoView.display(skull.copy(reason = Reason.NotEnoughMana(manaCost = 10, remainingMana = 4)))
            // Then
            abilityInfoView.reason() shouldBe "Needs 10 mana, has 4"
        }

    @Test
    fun `AbilityInfoView should mark the four adjacent tiles as enemies when the ability targets all adjacent enemies`() =
        sharedViewsTest {
            // Given
            val abilityInfoView = abilityInfoView()
            // When
            abilityInfoView.display(skull.copy(abilityId = "cleave", targeting = Targeting.ALL_ADJACENT_ENEMIES))
            // Then
            abilityInfoView.casterMark() shouldBe Mark.CASTER
            abilityInfoView.adjacentMarks() shouldBe List(4) { Mark.ENEMY }
            abilityInfoView.isOneOfTheAdjacentTiles.shouldBeFalse()
        }

    @Test
    fun `AbilityInfoView should fit under the focused header when the ability has three effects and a reason`() =
        sharedViewsTest {
            // Given
            val abilityInfoView = abilityInfoView()
            // When
            abilityInfoView.display(
                skull.copy(
                    effects = skull.effects + Effect.DamageOnPlayerTurnStarted(effectId = "venom-damage", damage = 3, turns = 5),
                    reason = Reason.NotEnoughMana(manaCost = 10, remainingMana = 4),
                ),
            )
            // Then
            abilityInfoView.height shouldBeLessThanOrEqual heightUnderFocusedHeader
        }

    @Test
    fun `AbilityInfoView should translate the sentences when the language is Spanish`() =
        sharedViewsTest {
            // Given
            val abilityInfoView = AbilityInfoView(AbilityInfoView.WIDTH, loadedResourcesLoader(), MessagesMother.messages("es"))
            // When
            abilityInfoView.display(mending.copy(reason = Reason.Cooldown(turnsLeft = 2)))
            // Then
            abilityInfoView.reason() shouldBe "Disponible en 2 turnos"
            abilityInfoView.effects() shouldBe listOf("Te cura 15 PV.", "Cura 15 PV a los aliados adyacentes.")
        }

    @Test
    fun `AbilityInfoView should not be visible when it is hidden`() =
        sharedViewsTest {
            // Given
            val abilityInfoView = abilityInfoView()
            abilityInfoView.display(skull)
            // When
            abilityInfoView.hide()
            // Then
            abilityInfoView.isVisibleToUser().shouldBeFalse()
        }

    @Test
    fun `AbilityInfoView should tell how far the tile can be when the ability has a range`() =
        sharedViewsTest {
            // Given
            val abilityInfoView = abilityInfoView()
            // When
            abilityInfoView.display(teleport)
            // Then
            abilityInfoView.targeting() shouldBe "An empty tile next to another unit, up to 4 tiles away"
        }

    @Test
    fun `AbilityInfoView should keep the range inside the card when the language is Spanish`() =
        sharedViewsTest {
            // Given
            val abilityInfoView = AbilityInfoView(AbilityInfoView.WIDTH, loadedResourcesLoader(), MessagesMother.messages("es"))
            // When
            abilityInfoView.display(teleport)
            // Then
            abilityInfoView.targeting() shouldBe "Una casilla vacía junto a otra unidad, a 4 casillas o menos"
            abilityInfoView.targetingRight() shouldBeLessThanOrEqual AbilityInfoView.WIDTH
        }

    @Test
    fun `AbilityInfoView should display the icon on the tile of its theme when it displays an ability`() =
        sharedViewsTest {
            // Given
            val abilityInfoView = abilityInfoView()
            // When
            abilityInfoView.display(fireball)
            // Then
            abilityInfoView.abilityIconView.isIconDisplayed().shouldBeTrue()
            abilityInfoView.abilityIconView.tileColor() shouldBe HudStyle.THEME_FIRE
        }
}
