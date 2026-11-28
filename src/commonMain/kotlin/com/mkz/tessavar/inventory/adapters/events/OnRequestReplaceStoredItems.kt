package com.mkz.tessavar.inventory.adapters.events

import com.mkz.tessavar.inventory.domain.InventoryEvent.RequestReplaceStoredItems
import com.mkz.tessavar.inventory.usecases.commands.ReplaceStoredItems
import com.mkz.tessavar.shared.domain.EventBus
import com.mkz.tessavar.shared.domain.subscribe

class OnRequestReplaceStoredItems(
    replaceStoredItems: ReplaceStoredItems,
    eventBus: EventBus,
) {
    val subscription =
        eventBus.subscribe<RequestReplaceStoredItems> { event ->
            replaceStoredItems(
                battleUnitId = event.battleUnitId,
                lootableItemIdsToUseUp = event.lootableItemIdsToUseUp,
                lootableItemIdsToStore = event.lootableItemIdsToStore,
            )
        }
}
