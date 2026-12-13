package com.mkz.tessavar.decoration.adapters.events

import com.mkz.tessavar.decoration.domain.DecorationEvent
import com.mkz.tessavar.decoration.usecases.commands.PlaceDecorations
import com.mkz.tessavar.shared.domain.EventBus
import com.mkz.tessavar.shared.domain.subscribe

class OnRequestPlaceDecorations(
    placeDecorations: PlaceDecorations,
    eventBus: EventBus,
) {
    val subscription =
        eventBus.subscribe<DecorationEvent.RequestPlaceDecorations> {
            placeDecorations()
        }
}
