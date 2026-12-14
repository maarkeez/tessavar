package com.mkz.tessavar.building.domain

import korlibs.io.util.UUID

object BuildingMother {
    fun building(
        id: String = id(),
        buildingId: String = "fortress",
        row: Int = 0,
        column: Int = 0,
        rows: Int = 1,
        columns: Int = 1,
        campfire: Boolean = false,
        tree: Boolean = false,
    ): Building = Building.place(Building.Dto(id = id, buildingId = buildingId, row = row, column = column, rows = rows, columns = columns, campfire = campfire, tree = tree)).pullEvents().second

    fun id() = "building-${UUID.randomUUID()}"
}
