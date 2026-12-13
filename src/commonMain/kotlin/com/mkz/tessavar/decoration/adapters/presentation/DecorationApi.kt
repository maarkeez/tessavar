package com.mkz.tessavar.decoration.adapters.presentation

import com.mkz.tessavar.decoration.adapters.events.OnRequestPlaceDecorations
import com.mkz.tessavar.decoration.adapters.storage.InMemoryDecorationRepository
import com.mkz.tessavar.decoration.domain.DecorationRepository
import com.mkz.tessavar.decoration.usecases.commands.PlaceDecorations
import com.mkz.tessavar.decoration.usecases.queries.SearchDecorations
import com.mkz.tessavar.decoration.usecases.services.DecorationLoader
import com.mkz.tessavar.shared.domain.EventBus

class DecorationApi(
    eventBus: EventBus,
    private val decorationLoader: DecorationLoader,
) {
    private val decorationRepository: DecorationRepository = InMemoryDecorationRepository()

    val placeDecorations = PlaceDecorations(decorationLoader, decorationRepository, eventBus)

    val searchDecorations = SearchDecorations(decorationRepository)

    private val onRequestPlaceDecorations = OnRequestPlaceDecorations(placeDecorations, eventBus)

    suspend fun init() {
        decorationLoader.initResources()
    }
}
