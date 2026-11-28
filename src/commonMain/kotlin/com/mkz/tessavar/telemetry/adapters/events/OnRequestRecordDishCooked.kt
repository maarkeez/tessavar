package com.mkz.tessavar.telemetry.adapters.events

import com.mkz.tessavar.shared.domain.EventBus
import com.mkz.tessavar.shared.domain.subscribe
import com.mkz.tessavar.telemetry.domain.TelemetryEvent.RequestRecordDishCooked
import com.mkz.tessavar.telemetry.usecases.commands.RecordDishCooked

class OnRequestRecordDishCooked(
    recordDishCooked: RecordDishCooked,
    eventBus: EventBus,
) {
    val subscription =
        eventBus.subscribe<RequestRecordDishCooked> { event ->
            recordDishCooked(lootableItemId = event.lootableItemId)
        }
}
