package com.mkz.tessavar.inventory.usecases.queries

import com.mkz.tessavar.inventory.domain.InventoryRepository

class CanReplaceStoredItems(
    private val inventoryRepository: InventoryRepository,
) {
    operator fun invoke(
        battleUnitId: String,
        lootableItemIdsToUseUp: List<String>,
        lootableItemIdsToStore: List<String>,
    ): Boolean = inventoryRepository.searchByBattleUnitId(battleUnitId)?.canReplace(lootableItemIdsToUseUp, lootableItemIdsToStore) ?: false
}
