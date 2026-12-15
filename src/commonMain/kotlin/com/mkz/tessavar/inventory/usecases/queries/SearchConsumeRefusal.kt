package com.mkz.tessavar.inventory.usecases.queries

import com.mkz.tessavar.inventory.domain.Inventory.Dto.ConsumeRefusalDto
import com.mkz.tessavar.inventory.domain.InventoryRepository
import com.mkz.tessavar.inventory.usecases.services.ConsumptionRule
import com.mkz.tessavar.lootableItem.usecases.queries.SearchLootableItemById

class SearchConsumeRefusal(
    private val inventoryRepository: InventoryRepository,
    private val searchLootableItemById: SearchLootableItemById,
    private val consumptionRule: ConsumptionRule,
) {
    operator fun invoke(
        battleUnitId: String,
        lootableItemId: String,
    ): ConsumeRefusalDto? {
        val consumable = searchLootableItemById(lootableItemId)?.lootType?.consumable ?: return ConsumeRefusalDto.NOT_CONSUMABLE
        val isStored = inventoryRepository.searchByBattleUnitId(battleUnitId)?.canConsume(lootableItemId) == true
        return consumptionRule.refusal(battleUnitId, consumable) ?: ConsumeRefusalDto.NOT_STORED.takeUnless { isStored }
    }
}
