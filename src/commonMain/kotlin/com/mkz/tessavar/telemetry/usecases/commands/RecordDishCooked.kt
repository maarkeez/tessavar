package com.mkz.tessavar.telemetry.usecases.commands

import com.mkz.tessavar.telemetry.usecases.services.RecordProductEvent

class RecordDishCooked(
    private val recordProductEvent: RecordProductEvent,
) {
    operator fun invoke(lootableItemId: String) {
        recordProductEvent { telemetry, occurredAt -> telemetry.dishCooked(lootableItemId, occurredAt) }
    }
}
