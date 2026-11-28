package com.mkz.tessavar.building.usecases.queries

import com.mkz.tessavar.battlefield.usecases.queries.SearchPosition
import com.mkz.tessavar.building.domain.BuildingRepository

class IsAdjacentToCampfire(
    private val buildingRepository: BuildingRepository,
    private val searchPosition: SearchPosition,
) {
    operator fun invoke(occupantId: String): Boolean {
        val position = searchPosition(occupantId) ?: return false
        return buildingRepository.searchAll().any { building -> building.isCampfire() && building.isAdjacentTo(position.row, position.column) }
    }
}
