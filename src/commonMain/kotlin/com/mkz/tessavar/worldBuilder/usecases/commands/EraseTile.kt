package com.mkz.tessavar.worldBuilder.usecases.commands

import com.mkz.tessavar.shared.domain.EventBus
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderError.WorldNotCreated
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderRepository
import com.mkz.tessavar.worldBuilder.usecases.services.Catalog

class EraseTile(
    private val worldBuilderRepository: WorldBuilderRepository,
    private val catalog: Catalog,
    private val eventBus: EventBus,
) {
    operator fun invoke(
        row: Int,
        column: Int,
    ) {
        val worldBuilder = worldBuilderRepository.search() ?: throw WorldNotCreated()
        val (events, erasedWorldBuilder) = worldBuilder.erase(row = row, column = column, catalog = catalog.loadCatalog()).pullEvents()
        worldBuilderRepository.save(erasedWorldBuilder)
        eventBus.publish(events)
    }
}
