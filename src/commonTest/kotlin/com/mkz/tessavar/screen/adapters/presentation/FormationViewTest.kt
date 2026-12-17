package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.FormationView.Row
import com.mkz.tessavar.screen.adapters.presentation.GameSceneResourcesLoaderMother.loadedResourcesLoader
import com.mkz.tessavar.shared.adapters.presentation.sharedViewsTest
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import korlibs.korge.tests.ViewsForTesting
import kotlin.test.Test

class FormationViewTest : ViewsForTesting() {
    private class RecordingDelegate : FormationView.Delegate {
        val selectedRows = mutableListOf<Int>()

        override fun formationRowSelected(index: Int) {
            selectedRows += index
        }
    }

    private val knight = Row(unitId = "hero", name = "Mage", remainingHealth = 20, maximumHealth = 30, remainingMana = 5, maximumMana = 10, isLeader = true)
    private val viking = Row(unitId = "viking-warrior", name = "Viking", remainingHealth = 40, maximumHealth = 40, remainingMana = 0, maximumMana = 0, isLeader = false)

    @Test
    fun `Init should stack the rows above the hint`() =
        sharedViewsTest {
            // When
            val formationView = FormationView(loadedResourcesLoader())
            addChild(formationView)
            // Then
            formationView.isLaidOut().shouldBeTrue()
        }

    @Test
    fun `Display should display a row per party member in order, with its portrait, name, health and mana`() =
        sharedViewsTest {
            // Given
            val resourcesLoader = loadedResourcesLoader()
            val formationView = FormationView(resourcesLoader)
            // When
            formationView.display(listOf(knight, viking))
            // Then
            formationView.names().shouldContainExactly("Mage", "Viking")
            formationView.portraitBitmaps().shouldContainExactly(
                resourcesLoader.bitmap("unit/hero_portrait.png"),
                resourcesLoader.bitmap("unit/viking-warrior_portrait.png"),
            )
            formationView.bars().shouldContainExactly("20/30" to "5/10", "40/40" to "0/0")
        }

    @Test
    fun `Display should crown the leader only`() =
        sharedViewsTest {
            // Given
            val resourcesLoader = loadedResourcesLoader()
            val formationView = FormationView(resourcesLoader)
            // When
            formationView.display(listOf(knight, viking))
            // Then
            formationView.crownedRowIndexes().shouldContainExactly(0)
            formationView.crownBitmap() shouldBe resourcesLoader.bitmap(FormationView.CROWN)
        }

    @Test
    fun `Display should move the crown when another party member leads`() =
        sharedViewsTest {
            // Given
            val formationView = FormationView(loadedResourcesLoader())
            formationView.display(listOf(knight, viking))
            // When
            formationView.display(listOf(viking.copy(isLeader = true), knight.copy(isLeader = false)))
            // Then
            formationView.names().shouldContainExactly("Viking", "Mage")
            formationView.crownedRowIndexes().shouldContainExactly(0)
        }

    @Test
    fun `Display should hide the rows of a smaller party and clear the selection`() =
        sharedViewsTest {
            // Given
            val formationView = FormationView(loadedResourcesLoader())
            formationView.display(listOf(knight, viking))
            formationView.selectRow(1)
            // When
            formationView.display(listOf(knight))
            // Then
            formationView.names().shouldContainExactly("Mage")
            formationView.selectedRowIndexes().shouldBeEmpty()
        }

    @Test
    fun `SelectRow should select only the given row, or none`() =
        sharedViewsTest {
            // Given
            val formationView = FormationView(loadedResourcesLoader())
            formationView.display(listOf(knight, viking))
            // When
            formationView.selectRow(1)
            // Then
            formationView.selectedRowIndexes().shouldContainExactly(1)
            // When
            formationView.selectRow(null)
            // Then
            formationView.selectedRowIndexes().shouldBeEmpty()
        }

    @Test
    fun `DisplayHint should use the whole width`() =
        sharedViewsTest {
            // Given
            val formationView = FormationView(loadedResourcesLoader())
            // When
            formationView.displayHint("Tap two members to reorder them")
            // Then
            formationView.hint() shouldBe "Tap two members to reorder them"
            formationView.hintWidth() shouldBe 370.0
        }

    @Test
    fun `ClickRow should notify the delegate of the row tapped, also on its portrait`() =
        sharedViewsTest {
            // Given
            val formationView = FormationView(loadedResourcesLoader())
            val delegate = RecordingDelegate()
            formationView.setDelegate(delegate)
            formationView.display(listOf(knight, viking))
            addChild(formationView)
            // When
            clickRow(formationView, 1)
            clickPortrait(formationView, 0)
            // Then
            delegate.selectedRows.shouldContainExactly(1, 0)
        }

    @Test
    fun `Init should display no crown before the party is displayed`() =
        sharedViewsTest {
            // When
            val formationView = FormationView(loadedResourcesLoader())
            // Then
            formationView.crownBitmap().shouldBeNull()
        }

    @Test
    fun `Display should draw the bars of every row with the same width when the party members have different maximums`() =
        sharedViewsTest {
            // Given
            val formationView = FormationView(loadedResourcesLoader())
            // When
            formationView.display(listOf(knight.copy(remainingHealth = 100, maximumHealth = 100), viking))
            // Then
            formationView.barWidths().shouldHaveSize(4)
            formationView.barWidths().distinct().shouldHaveSize(1)
        }
}
