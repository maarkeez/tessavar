package com.mkz.tessavar.inventory.usecases.commands

import com.mkz.tessavar.inventory.domain.InventoryError.InventoryLootableItemDoesNotExist
import com.mkz.tessavar.inventory.domain.InventoryError.ItemNotStored
import com.mkz.tessavar.inventory.domain.InventoryRepository
import com.mkz.tessavar.lootableItem.usecases.queries.SearchLootableItemById
import com.mkz.tessavar.shared.domain.EventBus

class ReplaceStoredItems(
    private val inventoryRepository: InventoryRepository,
    private val searchLootableItemById: SearchLootableItemById,
    private val eventBus: EventBus,
) {
    operator fun invoke(
        battleUnitId: String,
        lootableItemIdsToUseUp: List<String>,
        lootableItemIdsToStore: List<String>,
    ) {
        val inventory = inventoryRepository.searchByBattleUnitId(battleUnitId) ?: throw ItemNotStored()
        lootableItemIdsToStore.forEach { lootableItemId -> searchLootableItemById(lootableItemId) ?: throw InventoryLootableItemDoesNotExist() }
        val (events, updatedInventory) = inventory.replace(lootableItemIdsToUseUp, lootableItemIdsToStore).pullEvents()
        inventoryRepository.create(updatedInventory)
        eventBus.publish(events)
    }
}
