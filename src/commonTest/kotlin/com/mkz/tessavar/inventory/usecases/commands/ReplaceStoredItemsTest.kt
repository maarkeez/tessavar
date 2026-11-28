package com.mkz.tessavar.inventory.usecases.commands

import com.mkz.tessavar.inventory.adapters.storage.InMemoryInventoryRepository
import com.mkz.tessavar.inventory.domain.InventoryError.InventoryLootableItemDoesNotExist
import com.mkz.tessavar.inventory.domain.InventoryError.ItemNotStored
import com.mkz.tessavar.inventory.domain.InventoryEvent.StoredItemsReplaced
import com.mkz.tessavar.inventory.domain.InventoryMother.inventory
import com.mkz.tessavar.lootableItem.adapters.storage.InMemoryLootableItemRepository
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.consumableLootableItem
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.ingredientLootableItem
import com.mkz.tessavar.lootableItem.usecases.queries.SearchLootableItemById
import com.mkz.tessavar.shared.domain.FakeEventBus
import com.mkz.tessavar.shared.domain.shouldHavePublishedEvents
import com.mkz.tessavar.shared.domain.shouldNotHavePublishedEvents
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldContainExactly
import kotlin.test.BeforeTest
import kotlin.test.Test

class ReplaceStoredItemsTest {
    private val inventoryRepository = InMemoryInventoryRepository()
    private val lootableItemRepository = InMemoryLootableItemRepository()
    private val eventBus = FakeEventBus()
    private val replaceStoredItems = ReplaceStoredItems(inventoryRepository, SearchLootableItemById(lootableItemRepository), eventBus)

    @BeforeTest
    fun setUp() {
        lootableItemRepository.create(ingredientLootableItem(id = "bat-wing"))
        lootableItemRepository.create(consumableLootableItem(id = "bat-wing-skewer"))
    }

    @Test
    fun `ReplaceStoredItems should use up the items, store the others and announce it when every item to use up is stored`() {
        // Given
        inventoryRepository.create(inventory(battleUnitId = "hero", storedItems = listOf("bat-wing", "bat-wing")))
        // When
        replaceStoredItems(battleUnitId = "hero", lootableItemIdsToUseUp = listOf("bat-wing", "bat-wing"), lootableItemIdsToStore = listOf("bat-wing-skewer"))
        // Then
        inventoryRepository
            .searchByBattleUnitId("hero")!!
            .toDto()
            .storedItems
            .shouldContainExactly("bat-wing-skewer")
        eventBus.shouldHavePublishedEvents(
            StoredItemsReplaced(battleUnitId = "hero", usedUpLootableItemIds = listOf("bat-wing", "bat-wing"), storedLootableItemIds = listOf("bat-wing-skewer")),
        )
    }

    @Test
    fun `ReplaceStoredItems should fail and change nothing when an item to use up is not stored`() {
        // Given
        inventoryRepository.create(inventory(battleUnitId = "hero", storedItems = listOf("bat-wing")))
        // When
        val replacing = { replaceStoredItems(battleUnitId = "hero", lootableItemIdsToUseUp = listOf("bat-wing", "bat-wing"), lootableItemIdsToStore = listOf("bat-wing-skewer")) }
        // Then
        shouldThrow<ItemNotStored> { replacing() }
        inventoryRepository
            .searchByBattleUnitId("hero")!!
            .toDto()
            .storedItems
            .shouldContainExactly("bat-wing")
        eventBus.shouldNotHavePublishedEvents()
    }

    @Test
    fun `ReplaceStoredItems should fail when an item to store is no lootable item`() {
        // Given
        inventoryRepository.create(inventory(battleUnitId = "hero", storedItems = listOf("bat-wing", "bat-wing")))
        // When
        val replacing = { replaceStoredItems(battleUnitId = "hero", lootableItemIdsToUseUp = listOf("bat-wing", "bat-wing"), lootableItemIdsToStore = listOf("missing-lootable-item")) }
        // Then
        shouldThrow<InventoryLootableItemDoesNotExist> { replacing() }
        eventBus.shouldNotHavePublishedEvents()
    }

    @Test
    fun `ReplaceStoredItems should fail when the battle unit has no inventory`() {
        // When
        val replacing = { replaceStoredItems(battleUnitId = "bee-1", lootableItemIdsToUseUp = listOf("bat-wing"), lootableItemIdsToStore = listOf("bat-wing-skewer")) }
        // Then
        shouldThrow<ItemNotStored> { replacing() }
    }
}
