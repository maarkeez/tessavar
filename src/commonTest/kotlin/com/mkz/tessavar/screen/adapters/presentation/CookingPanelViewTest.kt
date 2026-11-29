package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.CookingPanelView.Dish
import com.mkz.tessavar.screen.adapters.presentation.CookingPanelView.Ingredient
import com.mkz.tessavar.screen.adapters.presentation.CookingPanelView.Owner
import com.mkz.tessavar.screen.adapters.presentation.GameSceneResourcesLoaderMother.loadedResourcesLoader
import com.mkz.tessavar.shared.adapters.presentation.HudStyle
import com.mkz.tessavar.shared.adapters.presentation.sharedViewsTest
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import korlibs.korge.tests.ViewsForTesting
import kotlin.test.Test

class CookingPanelViewTest : ViewsForTesting() {
    private class RecordingDelegate : CookingPanelView.Delegate {
        val selectedDishes = mutableListOf<Int>()
        val steps = mutableListOf<Int>()

        override fun cookingDishSelected(index: Int) {
            selectedDishes += index
        }

        override fun cookingOwnerStepped(step: Int) {
            steps += step
        }
    }

    private val viking = Owner(name = "Viking", partyIndex = 1, partySize = 2)

    private val skewer = Dish("bat-wing-skewer", "Bat Wing Skewer", heal = 20, ingredients = listOf(Ingredient("bat-wing", stored = 2, count = 2)), isCookable = true)
    private val stew = Dish("rat-stew", "Rat Stew", heal = 50, ingredients = listOf(Ingredient("rat-meat", stored = 1, count = 2)), isCookable = false)

    private suspend fun ViewsForTesting.newCookingPanelView(delegate: CookingPanelView.Delegate = RecordingDelegate()): CookingPanelView =
        CookingPanelView(loadedResourcesLoader(), MessagesMother.messages()).also { cookingPanelView ->
            cookingPanelView.setDelegate(delegate)
            cookingPanelView.display(viking, listOf(skewer, stew))
            views.stage.addChild(cookingPanelView)
        }

    @Test
    fun `Display should draw a row per dish with each ingredient's stored and needed count`() =
        sharedViewsTest {
            // When
            val cookingPanelView = newCookingPanelView()
            // Then
            cookingPanelView.title() shouldBe "Campfire"
            cookingPanelView.ownerName() shouldBe "Viking"
            cookingPanelView.ownerArrowsEnabled() shouldBe (true to false)
            cookingPanelView.rowCount() shouldBe 2
            cookingPanelView.dishName(0) shouldBe "Bat Wing Skewer"
            cookingPanelView.healText(0) shouldBe "Heals 20 HP."
            cookingPanelView.counts(0).shouldContainExactly("2/2")
            cookingPanelView.countColors(0).shouldContainExactly(HudStyle.TEXT)
            cookingPanelView.counts(1).shouldContainExactly("1/2")
            cookingPanelView.countColors(1).shouldContainExactly(HudStyle.LOSS)
        }

    @Test
    fun `Display should draw a dish that can not be cooked faded`() =
        sharedViewsTest {
            // When
            val cookingPanelView = newCookingPanelView()
            // Then
            cookingPanelView.dishNameColor(0) shouldBe HudStyle.TEXT
            cookingPanelView.iconAlphas(0).shouldContainExactly(1.0, 1.0)
            cookingPanelView.dishNameColor(1) shouldBe HudStyle.DISABLED_LABEL
            cookingPanelView.iconAlphas(1).shouldContainExactly(CookingPanelView.FADED_ALPHA, CookingPanelView.FADED_ALPHA)
        }

    @Test
    fun `Display should draw no heal line for a dish that heals nothing`() =
        sharedViewsTest {
            // Given
            val cookingPanelView = newCookingPanelView()
            // When
            cookingPanelView.display(viking, listOf(skewer.copy(heal = null)))
            // Then
            cookingPanelView.healText(0).shouldBeNull()
        }

    @Test
    fun `SelectDish should frame the dish selected, and display should clear it`() =
        sharedViewsTest {
            // Given
            val cookingPanelView = newCookingPanelView()
            // When
            cookingPanelView.selectDish(1)
            // Then
            cookingPanelView.selectedRows().shouldContainExactly(1)
            // When
            cookingPanelView.display(viking, listOf(skewer, stew))
            // Then
            cookingPanelView.selectedRows().shouldBeEmpty()
        }

    @Test
    fun `Click should notify the delegate of the dish tapped and of the owner stepped`() =
        sharedViewsTest {
            // Given
            val delegate = RecordingDelegate()
            val cookingPanelView = newCookingPanelView(delegate)
            cookingPanelView.display(Owner(name = "Hero", partyIndex = 0, partySize = 2), listOf(skewer, stew))
            // When
            clickDish(cookingPanelView, 1)
            clickNextCook(cookingPanelView)
            // Then
            delegate.selectedDishes.shouldContainExactly(1)
            delegate.steps.shouldContainExactly(1)
        }

    @Test
    fun `Swipe should step the owner when it passes the threshold`() =
        sharedViewsTest {
            // Given
            val delegate = RecordingDelegate()
            val cookingPanelView = newCookingPanelView(delegate)
            // When
            swipeCookingPanel(cookingPanelView, dx = 20.0)
            swipeCookingPanel(cookingPanelView, dx = -100.0)
            swipeCookingPanel(cookingPanelView, dx = 100.0)
            // Then
            delegate.steps.shouldContainExactly(-1, 1)
        }
}
