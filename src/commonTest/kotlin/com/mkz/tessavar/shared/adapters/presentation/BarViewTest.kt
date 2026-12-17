package com.mkz.tessavar.shared.adapters.presentation

import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import korlibs.image.color.Colors
import korlibs.korge.tests.ViewsForTesting
import korlibs.math.geom.Size
import kotlin.test.Test

class BarViewTest : ViewsForTesting() {
    @Test
    fun `Init should not be visible when is initialized`() =
        sharedViewsTest {
            // Given
            val barView = BarView(Size(width = 100.00, height = 50.00), Colors.RED)
            // When
            // Then
            barView.isVisibleToUser().shouldBeFalse()
            barView.isProgressBarShown().shouldBeFalse()
            barView.isLabelShown().shouldBeFalse()
        }

    @Test
    fun `Display should be visible when is displayed`() =
        sharedViewsTest {
            // Given
            val barView = BarView(Size(width = 100.00, height = 50.00), Colors.RED)
            // When
            barView.display(remaining = 50, maximum = 100)
            // Then
            barView.isVisibleToUser().shouldBeTrue()
            barView.isProgressBarShown().shouldBeTrue()
            barView.isLabelShown().shouldBeTrue()
        }

    @Test
    fun `Display should modify label when is displayed`() =
        sharedViewsTest {
            // Given
            val barView = BarView(Size(width = 100.00, height = 50.00), Colors.RED)
            // When
            barView.display(remaining = 50, maximum = 100)
            // Then
            barView.labelText() shouldBe "50/100"
        }

    @Test
    fun `Display should display the value after the bar when it is displayed`() =
        sharedViewsTest {
            // Given
            val barView = BarView(Size(width = 200.00, height = 16.00), Colors.RED)
            // When
            barView.display(remaining = 18, maximum = 30)
            // Then
            barView.labelText() shouldBe "18/30"
            barView.isLabelAfterBar().shouldBeTrue()
        }

    @Test
    fun `Display should modify progress bar when is displayed`() =
        sharedViewsTest {
            // Given
            val barView = BarView(Size(width = 100.00, height = 50.00), Colors.RED)
            val remaining = 50
            val maximum = 100
            val percentage = (remaining.toDouble() / maximum.toDouble()) * 100
            // When
            barView.display(remaining = 50, maximum = 100)
            // Then
            barView.progressPercentage() shouldBe percentage
        }

    @Test
    fun `Hide should be visible when was hide`() =
        sharedViewsTest {
            // Given
            val barView = BarView(Size(width = 100.00, height = 50.00), Colors.RED)
            barView.display(remaining = 50, maximum = 100)
            // When
            barView.hide()
            // Then
            barView.isVisibleToUser().shouldBeFalse()
            barView.isProgressBarShown().shouldBeFalse()
            barView.isLabelShown().shouldBeFalse()
        }

    @Test
    fun `Display should draw the bar with the same width when the value has one, two or three digits`() =
        sharedViewsTest {
            // Given
            val barView = BarView(Size(width = 228.00, height = 14.00), Colors.RED)
            // When
            val barWidths =
                listOf(0 to 0, 10 to 10, 30 to 30, 100 to 100, 8 to 190).map { (remaining, maximum) ->
                    barView.display(remaining = remaining, maximum = maximum)
                    barView.barWidth()
                }
            // Then
            barWidths.distinct().shouldHaveSize(1)
        }

    @Test
    fun `Display should keep the value at the right edge when it is shorter than the room it has`() =
        sharedViewsTest {
            // Given
            val barView = BarView(Size(width = 228.00, height = 14.00), Colors.RED)
            // When
            barView.display(remaining = 0, maximum = 0)
            // Then
            barView.isLabelAtRightEdge().shouldBeTrue()
            barView.isLabelAfterBar().shouldBeTrue()
        }

    @Test
    fun `Display should fill the whole width when it shows no value`() =
        sharedViewsTest {
            // Given
            val barView = BarView(Size(width = 228.00, height = 14.00), Colors.RED, showValue = false)
            // When
            barView.display(remaining = 30, maximum = 30)
            // Then
            barView.barWidth() shouldBe 228.00
        }
}
