package com.mkz.tessavar.decoration.usecases.commands

import com.mkz.tessavar.decoration.domain.Decoration
import com.mkz.tessavar.decoration.domain.DecorationEvent
import com.mkz.tessavar.decoration.domain.DecorationRepository
import com.mkz.tessavar.decoration.usecases.services.DecorationLoader
import com.mkz.tessavar.shared.domain.EventBus

class PlaceDecorations(
    private val decorationLoader: DecorationLoader,
    private val decorationRepository: DecorationRepository,
    private val eventBus: EventBus,
) {
    operator fun invoke() {
        val events = mutableSetOf<DecorationEvent>()
        decorationLoader.loadDecorations().forEach { decorationDto ->
            val (decorationEvents, decoration) = Decoration.place(decorationDto).pullEvents()
            decorationRepository.save(decoration)
            events += decorationEvents
        }
        eventBus.publish(events)
    }
}
