package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.effect.adapters.resources.ResourcesEffectLoader
import com.mkz.tessavar.effect.domain.Effect.Dto.EffectOutcomeDto
import com.mkz.tessavar.lootableItem.adapters.resources.ResourcesLootableItemLoader
import com.mkz.tessavar.screen.adapters.presentation.BattleUnitInfoMother.battleUnitInfo
import com.mkz.tessavar.screen.adapters.presentation.BattleUnitInfoMother.turnActions
import com.mkz.tessavar.screen.adapters.presentation.GameSceneResourcesLoaderMother.loadedResourcesLoader
import com.mkz.tessavar.shared.adapters.presentation.sharedViewsTest
import com.mkz.tessavar.unit.adapters.resources.ResourcesUnitLoader
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.ints.shouldBeGreaterThan
import korlibs.korge.tests.ViewsForTesting
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class BattleUnitInfoResourcesTest : ViewsForTesting() {
    private val sword =
        AbilityInfoView.AbilityInfo(
            abilityId = "sword",
            theme = AbilityIconView.Theme.BLADE,
            manaCost = 0,
            cooldown = 0,
            targeting = AbilityInfoView.AbilityInfo.Targeting.ADJACENT_ENEMY,
            effects = listOf(AbilityInfoView.AbilityInfo.Effect.Damage(10)),
        )

    @Test
    fun `BattleUnitInfoView should draw the steps of every unit inside the strip when it reads the game resources`() =
        sharedViewsTest {
            // Given
            val units = ResourcesUnitLoader().also { loader -> loader.initResources() }.loadUnits()
            val battleUnitInfoView = BattleUnitInfoView(loadedResourcesLoader(), MessagesMother.messages())
            addChild(battleUnitInfoView)
            // When
            val overflowing =
                units.filterNot { unit ->
                    battleUnitInfoView.display(
                        battleUnit = battleUnitInfo(unitId = unit.id),
                        turnActions = turnActions(remainingSteps = unit.maximumSteps, maximumSteps = unit.maximumSteps),
                        remainingTurns = null,
                        abilities = emptyList(),
                    )
                    battleUnitInfoView.displayAbilityInfo(sword)
                    battleUnitInfoView.areStripStepsInsideItsPanel()
                }
            // Then
            units.shouldNotBeEmpty()
            withClue("Units whose steps end past the strip of the battle unit info: give them fewer steps or lay the strip out again") {
                overflowing.map { unit -> "${unit.id} (${unit.maximumSteps} steps)" }.shouldBeEmpty()
            }
        }

    @Test
    fun `Every unit should have at most 999 health and mana when it wears its best equipment`() =
        runTest {
            // Given
            val units = ResourcesUnitLoader().also { loader -> loader.initResources() }.loadUnits()
            val outcomes = ResourcesEffectLoader().also { loader -> loader.initResources() }.loadEffects().associate { effect -> effect.id to effect.outcome }
            val equippables = ResourcesLootableItemLoader().also { loader -> loader.initResources() }.loadLootableItems().mapNotNull { lootableItem -> lootableItem.lootType.equippable }

            fun bestBonus(bonus: (EffectOutcomeDto) -> Int?): Int =
                equippables
                    .groupBy { equippable -> equippable.equipmentZone }
                    .values
                    .sumOf { zone -> zone.maxOf { equippable -> equippable.effectIds.sumOf { effectId -> bonus(outcomes.getValue(effectId)) ?: 0 } } }
            // When
            val healthBonus = bestBonus { outcome -> outcome.increaseMaximumHealth?.maximumHealth }
            val manaBonus = bestBonus { outcome -> outcome.increaseMaximumMana?.maximumMana }
            val overflowing = units.filter { unit -> unit.baseMaximumHealth + healthBonus > WIDEST_MAXIMUM || unit.baseMaximumMana + manaBonus > WIDEST_MAXIMUM }
            // Then
            units.shouldNotBeEmpty()
            healthBonus shouldBeGreaterThan 0
            manaBonus shouldBeGreaterThan 0
            withClue("Units whose health or mana would overlap its bar: lower them, or make room for more digits in BarView and PreviewBarView") {
                overflowing.map { unit -> unit.id }.shouldBeEmpty()
            }
        }

    private companion object {
        const val WIDEST_MAXIMUM = 999
    }
}
