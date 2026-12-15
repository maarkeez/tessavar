package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.AbilityIconView.State
import com.mkz.tessavar.screen.adapters.presentation.AbilityIconView.Theme
import com.mkz.tessavar.screen.adapters.presentation.GameSceneResourcesLoaderMother.loadedResourcesLoader
import com.mkz.tessavar.shared.adapters.presentation.HudStyle
import com.mkz.tessavar.shared.adapters.presentation.sharedViewsTest
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import korlibs.image.color.RGBA
import korlibs.korge.tests.ViewsForTesting
import kotlin.test.Test

class AbilityIconViewTest : ViewsForTesting() {
    private companion object {
        val FLAME_YELLOW = RGBA(0xFF, 0xE7, 0x37)
        val DARKENED_FLAME_YELLOW = RGBA(0x7F, 0x73, 0x1B)
    }

    private suspend fun abilityIconView() = AbilityIconView(size = 54.0, iconScale = 3.0, resourcesLoader = loadedResourcesLoader())

    @Test
    fun `Display should draw the tile in the colour of the theme when the ability can be cast`() =
        sharedViewsTest {
            // Given
            val abilityIconView = abilityIconView()
            // When
            abilityIconView.display(abilityId = "fireball", theme = Theme.FIRE)
            // Then
            abilityIconView.tileColor() shouldBe HudStyle.THEME_FIRE
            abilityIconView.iconColors() shouldContain FLAME_YELLOW
        }

    @Test
    fun `Display should darken the tile and the icon when the ability is in cooldown`() =
        sharedViewsTest {
            // Given
            val abilityIconView = abilityIconView()
            // When
            abilityIconView.display(abilityId = "fireball", theme = Theme.FIRE, state = State.COOLDOWN)
            // Then
            abilityIconView.tileColor() shouldBe State.COOLDOWN.tileColor(Theme.FIRE)
            (abilityIconView.tileColor()!!.r < HudStyle.THEME_FIRE.r).shouldBeTrue()
            abilityIconView.iconColors() shouldContain DARKENED_FLAME_YELLOW
            abilityIconView.iconColors() shouldNotContain FLAME_YELLOW
        }

    @Test
    fun `Display should grey the tile and turn the icon blue when there is not enough mana`() =
        sharedViewsTest {
            // Given
            val abilityIconView = abilityIconView()
            // When
            abilityIconView.display(abilityId = "fireball", theme = Theme.FIRE, state = State.NOT_ENOUGH_MANA)
            // Then
            abilityIconView.tileColor() shouldBe State.NOT_ENOUGH_MANA.tileColor(Theme.FIRE)
            abilityIconView.iconColors().shouldNotBeEmpty()
            abilityIconView.iconColors().all { color -> color.b >= color.g && color.g >= color.r }.shouldBeTrue()
        }

    @Test
    fun `Display should draw the icon without a filter nor smoothing when it is in any state`() =
        sharedViewsTest {
            State.values().forEach { state ->
                // Given
                val abilityIconView = abilityIconView()
                // When
                abilityIconView.display(abilityId = "fireball", theme = Theme.FIRE, state = state)
                // Then
                abilityIconView.isIconSmoothedOrFiltered().shouldBeFalse()
            }
        }

    @Test
    fun `Display should replace the previous icon when it is displayed again`() =
        sharedViewsTest {
            // Given
            val abilityIconView = abilityIconView()
            abilityIconView.display(abilityId = "fireball", theme = Theme.FIRE)
            // When
            abilityIconView.display(abilityId = "splash", theme = Theme.WATER)
            // Then
            abilityIconView.iconCount() shouldBe 1
            abilityIconView.iconColors() shouldNotContain FLAME_YELLOW
            abilityIconView.tileColor() shouldBe HudStyle.THEME_WATER
        }
}
