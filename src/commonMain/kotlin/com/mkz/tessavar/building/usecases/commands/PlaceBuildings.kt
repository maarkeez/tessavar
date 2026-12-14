package com.mkz.tessavar.building.usecases.commands

import com.mkz.tessavar.battlefield.domain.Battlefield.Dto.PositionDto
import com.mkz.tessavar.battlefield.usecases.queries.IsTileVacant
import com.mkz.tessavar.building.domain.Building
import com.mkz.tessavar.building.domain.BuildingError.BuildingTileNotVacant
import com.mkz.tessavar.building.domain.BuildingRepository
import com.mkz.tessavar.building.usecases.services.BuildingLoader
import com.mkz.tessavar.shared.domain.DomainEvent
import com.mkz.tessavar.shared.domain.EventBus

class PlaceBuildings(
    private val buildingLoader: BuildingLoader,
    private val buildingRepository: BuildingRepository,
    private val isTileVacant: IsTileVacant,
    private val eventBus: EventBus,
) {
    operator fun invoke() {
        val events = mutableSetOf<DomainEvent>()
        val (trees, otherBuildings) = buildingLoader.loadBuildings().partition(Building.Dto::tree)
        otherBuildings.forEach { buildingDto -> events += place(buildingDto, tilesOfTrees = emptySet()) }
        val tilesOfTrees = mutableSetOf<PositionDto>()
        trees.sortedWith(compareBy(Building.Dto::row, Building.Dto::column)).forEach { treeDto ->
            events += place(treeDto, tilesOfTrees)
            tilesOfTrees += buildingRepository.searchById(treeDto.id)?.tiles().orEmpty()
        }
        eventBus.publish(events)
    }

    private fun place(
        buildingDto: Building.Dto,
        tilesOfTrees: Set<PositionDto>,
    ): Set<DomainEvent> {
        if (buildingRepository.searchById(buildingDto.id) != null) return emptySet()
        val (buildingEvents, building) = Building.place(buildingDto, tilesOfTrees).pullEvents()
        if (!building.tiles().all { tile -> tile in tilesOfTrees || isTileVacant(tile.row, tile.column) }) throw BuildingTileNotVacant()
        buildingRepository.save(building)
        return buildingEvents
    }
}
