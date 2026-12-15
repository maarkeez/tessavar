package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.GameSceneResourcesLoaderMother.loadedResourcesLoader
import com.mkz.tessavar.screen.adapters.presentation.ItemInfoMother.hammer
import com.mkz.tessavar.screen.adapters.presentation.ItemInfoMother.teleportEssence
import com.mkz.tessavar.screen.adapters.presentation.ItemInfoMother.teleportKnown
import com.mkz.tessavar.screen.adapters.presentation.ShopView.StorageSpace
import com.mkz.tessavar.shared.adapters.presentation.sharedViewsTest
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.comparables.shouldBeLessThanOrEqualTo
import io.kotest.matchers.doubles.plusOrMinus
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import korlibs.korge.tests.ViewsForTesting
import kotlin.test.Test

class ShopViewTest : ViewsForTesting() {
    private class RecordingDelegate : ShopView.Delegate {
        val selectedStorageSpaces = mutableListOf<Int>()
        val steps = mutableListOf<Int>()
        var actions = 0
        var isBackSelected = false

        override fun shopStorageSpaceSelected(index: Int) {
            selectedStorageSpaces += index
        }

        override fun shopBuyerStepped(step: Int) {
            steps += step
        }
    }

    private val knight = ShopView.Buyer(name = "Knight", gold = 20, usedStorageSpace = 11, maximumStorageSpace = 12, partyIndex = 1, partySize = 3)

    private fun ShopView.displayMerchant(
        storageSpaces: List<StorageSpace> = listOf(StorageSpace("mana-potion", isEquipped = false, isTradeable = true), StorageSpace("hammer", isEquipped = false, isTradeable = true)),
        buyer: ShopView.Buyer = knight,
    ) = display(storageSpaces = storageSpaces, buyer = buyer)

    @Test
    fun `Init should display 12 empty storage spaces, under the header and above the hint`() =
        sharedViewsTest {
            // When
            val shopView = ShopView(loadedResourcesLoader(), MessagesMother.messages())
            // Then
            shopView.storageSpaceCount() shouldBe 12
            shopView.storageSpaceBitmaps().all { bitmap -> bitmap == null }.shouldBeTrue()
            shopView.isLaidOut().shouldBeTrue()
        }

    @Test
    fun `Init should lay the boxes and the arrows out 12 px in from each side of the screen`() =
        sharedViewsTest {
            // When
            val shopView = ShopView(loadedResourcesLoader(), MessagesMother.messages())
            // Then
            shopView.rowSides() shouldContainExactly listOf(12.0 to 378.0, 12.0 to 378.0)
            shopView.storageSpaceWidths().all { width -> width == 56.0 }.shouldBeTrue()
            shopView.arrowSides() shouldBe (12.0 to 378.0)
        }

    @Test
    fun `Display should display the items in order followed by the empty storage spaces`() =
        sharedViewsTest {
            // Given
            val resourcesLoader = loadedResourcesLoader()
            val shopView = ShopView(resourcesLoader, MessagesMother.messages())
            // When
            shopView.displayMerchant()
            // Then
            shopView.storageSpaceBitmaps().take(3).shouldContainExactly(
                resourcesLoader.bitmap("lootableItem/mana-potion.png"),
                resourcesLoader.bitmap("lootableItem/hammer.png"),
                null,
            )
        }

    @Test
    fun `Display should frame the equipped items in gold`() =
        sharedViewsTest {
            // Given
            val shopView = ShopView(loadedResourcesLoader(), MessagesMother.messages())
            // When
            shopView.displayMerchant(storageSpaces = listOf(StorageSpace("health-potion", isEquipped = false, isTradeable = true), StorageSpace("hammer", isEquipped = true, isTradeable = false)))
            // Then
            shopView.equippedStorageSpaceIndexes().shouldContainExactly(1)
        }

    @Test
    fun `Display should dim the items the buyer can not trade`() =
        sharedViewsTest {
            // Given
            val shopView = ShopView(loadedResourcesLoader(), MessagesMother.messages())
            // When
            shopView.displayMerchant(storageSpaces = listOf(StorageSpace("health-potion", isEquipped = false, isTradeable = true), StorageSpace("hammer", isEquipped = false, isTradeable = false)))
            // Then
            shopView.dimmedStorageSpaceIndexes().shouldContainExactly(1)
            shopView.itemAlphas()[0] shouldBe 1.0
            shopView.itemAlphas()[1]!! shouldBe (StorageSpaceView.DIMMED_ALPHA plusOrMinus 0.001)
            // When
            shopView.displayMerchant(storageSpaces = listOf(StorageSpace("hammer", isEquipped = false, isTradeable = true)))
            // Then
            shopView.dimmedStorageSpaceIndexes().shouldBeEmpty()
        }

    @Test
    fun `Display should display the buyer's name, gold and inventory, between both arrows enabled`() =
        sharedViewsTest {
            // Given
            val shopView = ShopView(loadedResourcesLoader(), MessagesMother.messages())
            // When
            shopView.displayMerchant()
            // Then
            shopView.buyerText() shouldBe "Knight · 20 G · Inventory 11/12"
            shopView.arrowsEnabled() shouldBe (true to true)
        }

    @Test
    fun `Display should display the inventory is full, and disable the arrows at the ends of the party`() =
        sharedViewsTest {
            // Given
            val shopView = ShopView(loadedResourcesLoader(), MessagesMother.messages())
            // When
            shopView.displayMerchant(buyer = knight.copy(usedStorageSpace = 12, partyIndex = 0, partySize = 2))
            // Then
            shopView.buyerText() shouldBe "Knight · 20 G · Inventory full"
            shopView.arrowsEnabled() shouldBe (false to true)
            shopView.arrowsFaded() shouldBe (true to false)
            // When
            shopView.displayMerchant(buyer = knight.copy(partyIndex = 1, partySize = 2))
            // Then
            shopView.arrowsEnabled() shouldBe (true to false)
            shopView.arrowsFaded() shouldBe (false to true)
        }

    @Test
    fun `SelectStorageSpace should frame only the selected storage space, or none when none is selected`() =
        sharedViewsTest {
            // Given
            val shopView = ShopView(loadedResourcesLoader(), MessagesMother.messages())
            shopView.displayMerchant()
            shopView.selectStorageSpace(0)
            // When
            shopView.selectStorageSpace(1)
            // Then
            shopView.selectedStorageSpaceIndexes().shouldContainExactly(1)
            // When
            shopView.selectStorageSpace(null)
            // Then
            shopView.selectedStorageSpaceIndexes().shouldBeEmpty()
        }

    @Test
    fun `DisplayItem should display the item info in place of the hint, and DisplayHint the hint`() =
        sharedViewsTest {
            // Given
            val shopView = ShopView(loadedResourcesLoader(), MessagesMother.messages())
            // When
            shopView.displayItem(hammer.copy(gold = 50))
            // Then
            shopView.itemInfo().shouldNotBeNull().itemName() shouldBe "Hammer"
            shopView.itemInfo().shouldNotBeNull().gold() shouldBe "50 G"
            shopView.hint().shouldBeNull()
            // When
            shopView.displayHint("Tap an item to buy")
            // Then
            shopView.hint() shouldBe "Tap an item to buy"
            shopView.itemInfo().shouldBeNull()
        }

    @Test
    fun `DisplayItem should display the tallest item info under the storage spaces, within the HUD`() =
        sharedViewsTest {
            // Given
            val shopView = ShopView(loadedResourcesLoader(), MessagesMother.messages())
            // When
            shopView.displayItem(teleportEssence.copy(reason = teleportKnown))
            // Then
            shopView.itemInfoSides().first shouldBe 170.0
            shopView.itemInfoSides().second shouldBeLessThanOrEqualTo 300.0
        }

    @Test
    fun `TaughtAbilityClick should display the ability info in place of the storage spaces, and a tap on it bring them back`() =
        sharedViewsTest {
            // Given
            val shopView = newShopView(RecordingDelegate())
            shopView.displayItem(teleportEssence)
            // When
            clickTaughtAbility(shopView)
            // Then
            shopView.isDisplayingAbilityInfo().shouldBeTrue()
            shopView.itemInfo().shouldBeNull()
            shopView.areStorageSpacesVisible().shouldBeFalse()
            // When
            clickAbilityInfo(shopView)
            // Then
            shopView.isDisplayingAbilityInfo().shouldBeFalse()
            shopView.itemInfo().shouldNotBeNull()
            shopView.areStorageSpacesVisible().shouldBeTrue()
        }

    private suspend fun ViewsForTesting.newShopView(delegate: RecordingDelegate): ShopView {
        val shopView = ShopView(loadedResourcesLoader(), MessagesMother.messages())
        shopView.setDelegate(delegate)
        shopView.displayMerchant()
        views.stage.addChild(shopView)
        return shopView
    }

    @Test
    fun `Click should notify the delegate of the selected storage space and the arrows`() =
        sharedViewsTest {
            // Given
            val delegate = RecordingDelegate()
            val shopView = newShopView(delegate)
            // When
            clickStorageSpace(shopView, 1)
            clickPreviousBuyer(shopView)
            clickNextBuyer(shopView)
            // Then
            delegate.selectedStorageSpaces.shouldContainExactly(1)
            delegate.steps.shouldContainExactly(-1, 1)
        }

    @Test
    fun `Swipe should notify the delegate of the direction, without selecting a storage space`() =
        sharedViewsTest {
            // Given
            val delegate = RecordingDelegate()
            val shopView = newShopView(delegate)
            // When
            swipeShop(shopView, dx = -100.0)
            swipeShop(shopView, dx = 100.0)
            // Then
            delegate.steps.shouldContainExactly(-1, 1)
            delegate.selectedStorageSpaces.shouldBeEmpty()
        }

    @Test
    fun `Swipe should not notify the delegate when the drag is too short`() =
        sharedViewsTest {
            // Given
            val delegate = RecordingDelegate()
            val shopView = newShopView(delegate)
            // When
            swipeShop(shopView, dx = 20.0)
            // Then
            delegate.steps.shouldBeEmpty()
        }
}
