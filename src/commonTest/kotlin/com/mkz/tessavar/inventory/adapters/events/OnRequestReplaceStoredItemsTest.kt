package com.mkz.tessavar.inventory.adapters.events

import com.mkz.tessavar.inventory.adapters.storage.InMemoryInventoryRepository
import com.mkz.tessavar.inventory.domain.InventoryEvent.RequestReplaceStoredItems
import com.mkz.tessavar.inventory.domain.InventoryMother.inventory
import com.mkz.tessavar.inventory.usecases.commands.ReplaceStoredItems
import com.mkz.tessavar.lootableItem.adapters.storage.InMemoryLootableItemRepository
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.consumableLootableItem
import com.mkz.tessavar.lootableItem.usecases.queries.SearchLootableItemById
import com.mkz.tessavar.shared.adapters.events.InMemoryEventBus
import io.kotest.matchers.collections.shouldContainExactly
import kotlin.test.Test

class OnRequestReplaceStoredItemsTest {
    private val eventBus = InMemoryEventBus()
    private val inventoryRepository = InMemoryInventoryRepository()
    private val lootableItemRepository = InMemoryLootableItemRepository()
    private val onRequestReplaceStoredItems =
        OnRequestReplaceStoredItems(ReplaceStoredItems(inventoryRepository, SearchLootableItemById(lootableItemRepository), eventBus), eventBus)

    @Test
    fun `should replace the stored items when it is requested`() {
        // Given
        lootableItemRepository.create(consumableLootableItem(id = "bat-wing-skewer"))
        inventoryRepository.create(inventory(battleUnitId = "hero", storedItems = listOf("bat-wing", "bat-wing")))
        eventBus.publish(RequestReplaceStoredItems(battleUnitId = "hero", lootableItemIdsToUseUp = listOf("bat-wing", "bat-wing"), lootableItemIdsToStore = listOf("bat-wing-skewer")))
        // When
        eventBus.dispatch()
        // Then
        inventoryRepository
            .searchByBattleUnitId("hero")!!
            .toDto()
            .storedItems
            .shouldContainExactly("bat-wing-skewer")
    }
}
