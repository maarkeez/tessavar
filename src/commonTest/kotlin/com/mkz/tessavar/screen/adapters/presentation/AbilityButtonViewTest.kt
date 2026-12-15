package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.AbilityIconView.Theme.VENOM
import com.mkz.tessavar.screen.adapters.presentation.GameSceneResourcesLoaderMother.loadedResourcesLoader
import com.mkz.tessavar.shared.adapters.presentation.HudStyle
import com.mkz.tessavar.shared.adapters.presentation.sharedViewsTest
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import korlibs.korge.tests.ViewsForTesting
import korlibs.math.geom.Size
import kotlin.test.Test

class AbilityButtonViewTest : ViewsForTesting() {
    @Test
    fun `Display should be visible when is displayed`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            // When
            abilityButtonView.display(abilityId = "mushroom", theme = VENOM, remainingCooldown = 0, hasEnoughMana = true, manaCost = 10)
            // Then
            abilityButtonView.isVisibleToUser().shouldBeTrue()
        }

    @Test
    fun `Display should display ability icon when is displayed`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            // When
            abilityButtonView.display(abilityId = "mushroom", theme = VENOM, remainingCooldown = 0, hasEnoughMana = true, manaCost = 10)
            // Then
            abilityButtonView.isAbilityIconDisplayed().shouldBeTrue()
        }

    @Test
    fun `Display should neither shade the ability icon nor display a cooldown badge when the ability can be cast`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            // When
            abilityButtonView.display(abilityId = "mushroom", theme = VENOM, remainingCooldown = 0, hasEnoughMana = true, manaCost = 10)
            // Then
            abilityButtonView.isAbilityIconDarkened().shouldBeFalse()
            abilityButtonView.isAbilityIconTintedBlue().shouldBeFalse()
            abilityButtonView.cooldownBadgeText() shouldBe null
        }

    @Test
    fun `Display should darken the ability icon and display the cooldown turns left when the ability is in cooldown`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            // When
            abilityButtonView.display(abilityId = "mushroom", theme = VENOM, remainingCooldown = 2, hasEnoughMana = true, manaCost = 10)
            // Then
            abilityButtonView.isAbilityIconDarkened().shouldBeTrue()
            abilityButtonView.cooldownBadgeText() shouldBe "2"
        }

    @Test
    fun `Display should tint the ability icon blue without a cooldown badge when there is not enough mana`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            // When
            abilityButtonView.display(abilityId = "mushroom", theme = VENOM, remainingCooldown = 0, hasEnoughMana = false, manaCost = 10)
            // Then
            abilityButtonView.isAbilityIconTintedBlue().shouldBeTrue()
            abilityButtonView.cooldownBadgeText() shouldBe null
        }

    @Test
    fun `Display should darken the ability icon and display the cooldown turns left when in cooldown and without enough mana`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            // When
            abilityButtonView.display(abilityId = "mushroom", theme = VENOM, remainingCooldown = 1, hasEnoughMana = false, manaCost = 10)
            // Then
            abilityButtonView.isAbilityIconDarkened().shouldBeTrue()
            abilityButtonView.cooldownBadgeText() shouldBe "1"
        }

    @Test
    fun `Display should remove the cooldown badge when displayed again once the cooldown is over`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            abilityButtonView.display(abilityId = "mushroom", theme = VENOM, remainingCooldown = 1, hasEnoughMana = true, manaCost = 10)
            // When
            abilityButtonView.display(abilityId = "mushroom", theme = VENOM, remainingCooldown = 0, hasEnoughMana = true, manaCost = 10)
            // Then
            abilityButtonView.cooldownBadgeCount() shouldBe 0
            abilityButtonView.isAbilityIconDarkened().shouldBeFalse()
        }

    @Test
    fun `Display should display the mana cost badge when there is not enough mana`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            // When
            abilityButtonView.display(abilityId = "mushroom", theme = VENOM, remainingCooldown = 0, hasEnoughMana = false, manaCost = 10)
            // Then
            abilityButtonView.costBadgeText() shouldBe "10"
        }

    @Test
    fun `Display should display no mana cost badge when there is enough mana`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            // When
            abilityButtonView.display(abilityId = "mushroom", theme = VENOM, remainingCooldown = 0, hasEnoughMana = true, manaCost = 10)
            // Then
            abilityButtonView.costBadgeText() shouldBe null
        }

    @Test
    fun `Display should display the cooldown turns left over the ability when it is in cooldown`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            // When
            abilityButtonView.display(abilityId = "mushroom", theme = VENOM, remainingCooldown = 2, hasEnoughMana = false, manaCost = 10)
            // Then
            abilityButtonView.isCooldownCentered().shouldBeTrue()
            abilityButtonView.costBadgeText() shouldBe null
        }

    @Test
    fun `Select should ring the ability when it is selected`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            // When
            abilityButtonView.select()
            // Then
            abilityButtonView.isSelected().shouldBeTrue()
        }

    @Test
    fun `Select should frame the ability in a dark band around a cream ring when it is selected`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            // When
            abilityButtonView.select()
            // Then
            abilityButtonView.selectionFills().shouldContainExactly(HudStyle.BUTTON_BORDER, HudStyle.PANEL_RAISED)
        }

    @Test
    fun `Select should not ring the ability twice when it is selected twice`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            abilityButtonView.select()
            // When
            abilityButtonView.select()
            // Then
            abilityButtonView.selectionIconCount() shouldBe 1
        }

    @Test
    fun `Unselect should remove the ring when it is unselected`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            abilityButtonView.select()
            // When
            abilityButtonView.unselect()
            // Then
            abilityButtonView.isSelected().shouldBeFalse()
        }

    @Test
    fun `Hide should not be visible when is hidden`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            abilityButtonView.display(abilityId = "mushroom", theme = VENOM, remainingCooldown = 0, hasEnoughMana = true, manaCost = 10)
            // When
            abilityButtonView.hide()
            // Then
            abilityButtonView.isVisibleToUser().shouldBeFalse()
        }

    @Test
    fun `ButtonClick should notify delegate with ability id when button is clicked`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            val selectedAbilityIds = mutableListOf<String>()
            abilityButtonView.setDelegate(
                object : AbilityButtonView.Delegate {
                    override fun abilitySelected(abilityId: String) {
                        selectedAbilityIds += abilityId
                    }
                },
            )
            abilityButtonView.display(abilityId = "mushroom", theme = VENOM, remainingCooldown = 0, hasEnoughMana = true, manaCost = 10)
            addChild(abilityButtonView)
            // When
            clickAbilityButton(abilityButtonView)
            // Then
            selectedAbilityIds.shouldContainExactly("mushroom")
        }

    @Test
    fun `Select should show the cream ring around the tile when it is selected`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            abilityButtonView.display(abilityId = "mushroom", theme = VENOM, remainingCooldown = 0, hasEnoughMana = true, manaCost = 10)
            // When
            abilityButtonView.select()
            // Then
            abilityButtonView.tileInset() shouldBe 2.0
            abilityButtonView.isRingUnderTile().shouldBeTrue()
        }

    @Test
    fun `Unselect should fill the button with the tile when it is unselected`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            abilityButtonView.display(abilityId = "mushroom", theme = VENOM, remainingCooldown = 0, hasEnoughMana = true, manaCost = 10)
            abilityButtonView.select()
            // When
            abilityButtonView.unselect()
            // Then
            abilityButtonView.tileInset() shouldBe 0.0
        }

    @Test
    fun `Display should fill the button with the tile again when a selected ability is displayed again`() =
        sharedViewsTest {
            // Given
            val abilityButtonView = AbilityButtonView(Size(width = 54, height = 54), loadedResourcesLoader())
            abilityButtonView.display(abilityId = "mushroom", theme = VENOM, remainingCooldown = 0, hasEnoughMana = true, manaCost = 10)
            abilityButtonView.select()
            // When
            abilityButtonView.display(abilityId = "mushroom", theme = VENOM, remainingCooldown = 0, hasEnoughMana = true, manaCost = 10)
            // Then
            abilityButtonView.isSelected().shouldBeFalse()
            abilityButtonView.tileInset() shouldBe 0.0
        }
}
