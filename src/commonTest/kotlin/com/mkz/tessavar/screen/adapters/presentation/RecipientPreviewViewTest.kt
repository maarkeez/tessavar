package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.BattleUnitInfoMother.battleUnitInfo
import com.mkz.tessavar.screen.adapters.presentation.GameSceneResourcesLoaderMother.loadedResourcesLoader
import com.mkz.tessavar.shared.adapters.presentation.HudStyle
import com.mkz.tessavar.shared.adapters.presentation.sharedViewsTest
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import korlibs.korge.tests.ViewsForTesting
import kotlin.test.Test

class RecipientPreviewViewTest : ViewsForTesting() {
    @Test
    fun `Display should display KO when the recipient would be left with no health`() =
        sharedViewsTest {
            // Given
            val recipientPreviewView = RecipientPreviewView(loadedResourcesLoader(), MessagesMother.messages())
            // When
            recipientPreviewView.display(battleUnit = battleUnitInfo(unitId = "rat", isHumanPlayers = false), remainingHealth = -5)
            // Then
            recipientPreviewView.isKnockedOut().shouldBeTrue()
            recipientPreviewView.portraitRingColor() shouldBe HudStyle.DEFEATED
        }

    @Test
    fun `Display should not draw the equipped effects`() =
        sharedViewsTest {
            // Given
            val recipientPreviewView = RecipientPreviewView(loadedResourcesLoader(), MessagesMother.messages())
            val battleUnit = battleUnitInfo(effects = listOf(EffectsView.Effect("venom-damage", remainingDuration = 3))).copy(equippedEffects = listOf(EffectsView.Effect("maximum-health-30")))
            // When
            recipientPreviewView.display(battleUnit = battleUnit, remainingHealth = 10)
            // Then
            recipientPreviewView.effectsView.displayedEffectCount() shouldBe 1
        }

    @Test
    fun `Display should display the change of health when it is displayed`() =
        sharedViewsTest {
            // Given
            val recipientPreviewView = RecipientPreviewView(loadedResourcesLoader(), MessagesMother.messages())
            // When
            recipientPreviewView.display(battleUnit = battleUnitInfo(unitId = "rat", remainingHealth = 20, isHumanPlayers = false), remainingHealth = 8)
            // Then
            recipientPreviewView.unitName() shouldBe "Rat"
            recipientPreviewView.healthChange() shouldBe "-12"
            recipientPreviewView.healthChangeColor() shouldBe HudStyle.LOSS
            recipientPreviewView.isKnockedOut().shouldBeFalse()
            recipientPreviewView.portraitRingColor() shouldBe HudStyle.ENEMY
        }

    @Test
    fun `Display should draw the health and mana bars with the same width when the recipients have different health`() =
        sharedViewsTest {
            // Given
            val recipientPreviewViews = List(2) { RecipientPreviewView(loadedResourcesLoader(), MessagesMother.messages()) }
            // When
            recipientPreviewViews[0].display(battleUnit = battleUnitInfo(unitId = "viking-warrior", remainingHealth = 150, maximumHealth = 150), remainingHealth = 138)
            recipientPreviewViews[1].display(battleUnit = battleUnitInfo(unitId = "bat", remainingHealth = 10, maximumHealth = 10), remainingHealth = 0)
            // Then
            recipientPreviewViews.flatMap { recipientPreviewView -> recipientPreviewView.barWidths() }.distinct().shouldHaveSize(1)
        }
}
