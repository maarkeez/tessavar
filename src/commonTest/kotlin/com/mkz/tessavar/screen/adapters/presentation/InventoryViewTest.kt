package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.GameSceneResourcesLoaderMother.loadedResourcesLoader
import com.mkz.tessavar.screen.adapters.presentation.InventoryView.Owner
import com.mkz.tessavar.screen.adapters.presentation.InventoryView.StorageSpace
import com.mkz.tessavar.screen.adapters.presentation.ItemInfoMother.teleportEssence
import com.mkz.tessavar.screen.adapters.presentation.ItemInfoMother.teleportKnown
import com.mkz.tessavar.shared.adapters.presentation.sharedViewsTest
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.comparables.shouldBeLessThanOrEqualTo
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.shouldBe
import korlibs.korge.tests.ViewsForTesting
import kotlin.test.Test

class InventoryViewTest : ViewsForTesting() {
    private class RecordingDelegate : InventoryView.Delegate {
        val selectedStorageSpaces = mutableListOf<Int>()
        val steps = mutableListOf<Int>()
        var isClosed = false
        var goldSelections = 0

        override fun storageSpaceSelected(index: Int) {
            selectedStorageSpaces += index
        }

        override fun inventoryOwnerStepped(step: Int) {
            steps += step
        }

        override fun inventoryClosed() {
            isClosed = true
        }

        override fun goldSelected() {
            goldSelections++
        }
    }

    @Test
    fun `Init should display the inventory title and 12 empty storage spaces when is initialized`() =
        sharedViewsTest {
            // Given
            // When
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            // Then
            inventoryView.titleText() shouldBe "Inventory"
            inventoryView.arrowsVisible().shouldBeFalse()
            inventoryView.storageSpaceCount() shouldBe 12
            inventoryView.storageSpaceBitmaps().all { bitmap -> bitmap == null }.shouldBeTrue()
        }

    @Test
    fun `Init should lay the boxes out 12 px in from each side of the screen, 56 px wide, when is initialized`() =
        sharedViewsTest {
            // When
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            // Then
            inventoryView.rowSides() shouldContainExactly listOf(12.0 to 378.0, 12.0 to 378.0)
            inventoryView.storageSpaceWidths().all { width -> width == 56.0 }.shouldBeTrue()
        }

    @Test
    fun `Init should keep close 12 px in from the right side of the screen when is initialized`() =
        sharedViewsTest {
            // When
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            // Then
            inventoryView.closeSides() shouldBe (298.0 to 378.0)
        }

    @Test
    fun `Display should display the stored items in order followed by the empty storage spaces when is displayed`() =
        sharedViewsTest {
            // Given
            val resourcesLoader = loadedResourcesLoader()
            val inventoryView = InventoryView(resourcesLoader, MessagesMother.messages())
            // When
            inventoryView.display(listOf(StorageSpace("hammer", isEquipped = false), StorageSpace("health-potion", isEquipped = false)), gold = 0)
            // Then
            inventoryView.storageSpaceBitmaps().take(3).shouldContainExactly(
                resourcesLoader.bitmap("lootableItem/hammer.png"),
                resourcesLoader.bitmap("lootableItem/health-potion.png"),
                null,
            )
        }

    @Test
    fun `Display should display the gold on the title line when is displayed`() =
        sharedViewsTest {
            // Given
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            // When
            inventoryView.display(listOf(StorageSpace("hammer", isEquipped = false)), gold = 120)
            // Then
            inventoryView.titleText() shouldBe "Inventory"
            inventoryView.goldText() shouldBe "120 G"
        }

    @Test
    fun `Display should frame the equipped items in gold when is displayed`() =
        sharedViewsTest {
            // Given
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            // When
            inventoryView.display(listOf(StorageSpace("health-potion", isEquipped = false), StorageSpace("hammer", isEquipped = true)), gold = 0)
            // Then
            inventoryView.equippedStorageSpaceIndexes().shouldContainExactly(1)
        }

    @Test
    fun `Display should clear the selected storage space when is displayed again`() =
        sharedViewsTest {
            // Given
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            inventoryView.display(listOf(StorageSpace("hammer", isEquipped = false)), gold = 0)
            inventoryView.selectStorageSpace(0)
            // When
            inventoryView.display(listOf(StorageSpace("hammer", isEquipped = true)), gold = 0)
            // Then
            inventoryView.selectedStorageSpaceIndexes().shouldBeEmpty()
        }

    @Test
    fun `SelectStorageSpace should frame only the selected storage space when another one was selected`() =
        sharedViewsTest {
            // Given
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            inventoryView.display(listOf(StorageSpace("hammer", isEquipped = false), StorageSpace("health-potion", isEquipped = false)), gold = 0)
            inventoryView.selectStorageSpace(0)
            // When
            inventoryView.selectStorageSpace(1)
            // Then
            inventoryView.selectedStorageSpaceIndexes().shouldContainExactly(1)
        }

    @Test
    fun `StorageSpaceClick should notify the delegate with the storage space when one is clicked`() =
        sharedViewsTest {
            // Given
            val delegate = RecordingDelegate()
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            inventoryView.setDelegate(delegate)
            inventoryView.display(listOf(StorageSpace("hammer", isEquipped = false), StorageSpace("health-potion", isEquipped = false)), gold = 0)
            addChild(inventoryView)
            // When
            clickStorageSpace(inventoryView, 1)
            // Then
            delegate.selectedStorageSpaces.shouldContainExactly(1)
        }

    @Test
    fun `CloseClick should notify the delegate when close is clicked`() =
        sharedViewsTest {
            // Given
            val delegate = RecordingDelegate()
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            inventoryView.setDelegate(delegate)
            addChild(inventoryView)
            // When
            clickClose(inventoryView)
            // Then
            delegate.isClosed.shouldBeTrue()
        }

    @Test
    fun `Display should name the owner between both arrows enabled, the gold before the next one`() =
        sharedViewsTest {
            // Given
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            addChild(inventoryView)
            // When
            inventoryView.display(emptyList(), gold = 20, owner = Owner(name = "Viking", partyIndex = 1, partySize = 3, canGiveGold = true))
            // Then
            inventoryView.titleText() shouldBe "Viking"
            inventoryView.goldText() shouldBe "20 G"
            inventoryView.arrowsVisible().shouldBeTrue()
            inventoryView.arrowsEnabled() shouldBe (true to true)
            inventoryView.arrowsFaded() shouldBe (false to false)
            inventoryView.isTitleLaidOut().shouldBeTrue()
        }

    @Test
    fun `Display should disable the arrows at the ends of the party`() =
        sharedViewsTest {
            // Given
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            // When
            inventoryView.display(emptyList(), gold = 0, owner = Owner(name = "Knight", partyIndex = 0, partySize = 1, canGiveGold = true))
            // Then
            inventoryView.arrowsEnabled() shouldBe (false to false)
            inventoryView.arrowsFaded() shouldBe (true to true)
        }

    @Test
    fun `Display should hide the arrows and display the inventory title again when there is no owner`() =
        sharedViewsTest {
            // Given
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            inventoryView.display(emptyList(), gold = 0, owner = Owner(name = "Knight", partyIndex = 0, partySize = 2, canGiveGold = true))
            // When
            inventoryView.display(emptyList(), gold = 0)
            // Then
            inventoryView.titleText() shouldBe "Inventory"
            inventoryView.arrowsVisible().shouldBeFalse()
        }

    @Test
    fun `Display should draw the gold as a button when it names an owner`() =
        sharedViewsTest {
            // Given
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            // When
            inventoryView.display(emptyList(), gold = 120, owner = Owner(name = "Knight", partyIndex = 0, partySize = 3, canGiveGold = true))
            // Then
            inventoryView.isDisplayingGoldButton().shouldBeTrue()
            inventoryView.goldButtonText() shouldBe "120 G"
            inventoryView.isGoldButtonFaded().shouldBeFalse()
        }

    @Test
    fun `Display should draw the gold as plain text when it names no owner`() =
        sharedViewsTest {
            // Given
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            inventoryView.display(emptyList(), gold = 120, owner = Owner(name = "Knight", partyIndex = 0, partySize = 3, canGiveGold = true))
            // When
            inventoryView.display(emptyList(), gold = 120)
            // Then
            inventoryView.isDisplayingGoldButton().shouldBeFalse()
            inventoryView.goldView.visible.shouldBeTrue()
            inventoryView.goldText() shouldBe "120 G"
        }

    @Test
    fun `Display should fade the gold button when the owner can not give gold`() =
        sharedViewsTest {
            // Given
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            // When
            inventoryView.display(emptyList(), gold = 0, owner = Owner(name = "Knight", partyIndex = 0, partySize = 3, canGiveGold = false))
            // Then
            inventoryView.isDisplayingGoldButton().shouldBeTrue()
            inventoryView.isGoldButtonFaded().shouldBeTrue()
        }

    @Test
    fun `GoldButton should call the delegate when it is tapped, also when faded`() =
        sharedViewsTest {
            // Given
            val delegate = RecordingDelegate()
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            inventoryView.setDelegate(delegate)
            addChild(inventoryView)
            // When
            inventoryView.display(emptyList(), gold = 120, owner = Owner(name = "Knight", partyIndex = 0, partySize = 3, canGiveGold = true))
            clickGoldButton(inventoryView)
            inventoryView.display(emptyList(), gold = 0, owner = Owner(name = "Knight", partyIndex = 0, partySize = 3, canGiveGold = false))
            clickGoldButton(inventoryView)
            // Then
            delegate.goldSelections shouldBe 2
        }

    @Test
    fun `ArrowClick should notify the delegate of the step when an arrow is clicked`() =
        sharedViewsTest {
            // Given
            val delegate = RecordingDelegate()
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            inventoryView.setDelegate(delegate)
            inventoryView.display(emptyList(), gold = 0, owner = Owner(name = "Viking", partyIndex = 1, partySize = 3, canGiveGold = true))
            addChild(inventoryView)
            // When
            clickPreviousOwner(inventoryView)
            clickNextOwner(inventoryView)
            // Then
            delegate.steps.shouldContainExactly(-1, 1)
        }

    @Test
    fun `Swipe should be ignored when it started before the inventory was displayed again`() =
        sharedViewsTest {
            // Given
            val delegate = RecordingDelegate()
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            inventoryView.setDelegate(delegate)
            inventoryView.display(listOf(StorageSpace("hammer", isEquipped = false)), gold = 0, owner = Owner(name = "Viking", partyIndex = 1, partySize = 3, canGiveGold = true))
            addChild(inventoryView)
            // When
            swipeInventoryWhileItIsDisplayedAgain(inventoryView, dx = 100.0)
            // Then
            delegate.steps.shouldBeEmpty()
        }

    @Test
    fun `Swipe should notify the delegate of the direction, without selecting a storage space`() =
        sharedViewsTest {
            // Given
            val delegate = RecordingDelegate()
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            inventoryView.setDelegate(delegate)
            inventoryView.display(listOf(StorageSpace("hammer", isEquipped = false)), gold = 0, owner = Owner(name = "Viking", partyIndex = 1, partySize = 3, canGiveGold = true))
            addChild(inventoryView)
            // When
            swipeInventory(inventoryView, dx = -100.0)
            swipeInventory(inventoryView, dx = 100.0)
            // Then
            delegate.steps.shouldContainExactly(-1, 1)
            delegate.selectedStorageSpaces.shouldBeEmpty()
        }

    @Test
    fun `Swipe should not notify the delegate when the drag is too short`() =
        sharedViewsTest {
            // Given
            val delegate = RecordingDelegate()
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            inventoryView.setDelegate(delegate)
            addChild(inventoryView)
            // When
            swipeInventory(inventoryView, dx = 20.0)
            // Then
            delegate.steps.shouldBeEmpty()
        }

    @Test
    fun `DisplayItemInfo should display the card under the storage spaces, within the HUD, when it is displayed`() =
        sharedViewsTest {
            // Given
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            inventoryView.display(listOf(StorageSpace("teleport-essence", isEquipped = false)), gold = 0)
            // When
            inventoryView.displayItemInfo(teleportEssence.copy(reason = teleportKnown))
            // Then
            inventoryView.isDisplayingItemInfo().shouldBeTrue()
            inventoryView.storageSpacesBottom() shouldBe (160.0 plusOrMinus 0.001)
            inventoryView.itemInfoSides().first shouldBe 170.0
            inventoryView.itemInfoSides().second shouldBeLessThanOrEqualTo HUD_HEIGHT
        }

    @Test
    fun `TaughtAbilityClick should display the ability info in place of the storage spaces, and a tap on it bring them back`() =
        sharedViewsTest {
            // Given
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            addChild(inventoryView)
            inventoryView.display(listOf(StorageSpace("teleport-essence", isEquipped = false)), gold = 0)
            inventoryView.displayItemInfo(teleportEssence)
            // When
            clickTaughtAbility(inventoryView)
            // Then
            inventoryView.isDisplayingAbilityInfo().shouldBeTrue()
            inventoryView.isDisplayingItemInfo().shouldBeFalse()
            inventoryView.areStorageSpacesVisible().shouldBeFalse()
            // When
            clickAbilityInfo(inventoryView)
            // Then
            inventoryView.isDisplayingAbilityInfo().shouldBeFalse()
            inventoryView.isDisplayingItemInfo().shouldBeTrue()
            inventoryView.areStorageSpacesVisible().shouldBeTrue()
        }

    @Test
    fun `HideItemInfo should close the ability info and bring the storage spaces back when the ability info is open`() =
        sharedViewsTest {
            // Given
            val inventoryView = InventoryView(loadedResourcesLoader(), MessagesMother.messages())
            addChild(inventoryView)
            inventoryView.display(listOf(StorageSpace("teleport-essence", isEquipped = false)), gold = 0)
            inventoryView.displayItemInfo(teleportEssence)
            clickTaughtAbility(inventoryView)
            // When
            inventoryView.hideItemInfo()
            // Then
            inventoryView.isDisplayingAbilityInfo().shouldBeFalse()
            inventoryView.isDisplayingItemInfo().shouldBeFalse()
            inventoryView.areStorageSpacesVisible().shouldBeTrue()
        }

    private companion object {
        const val HUD_HEIGHT = 300.0
    }
}
