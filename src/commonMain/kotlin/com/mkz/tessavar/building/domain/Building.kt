package com.mkz.tessavar.building.domain

import com.mkz.tessavar.battlefield.domain.Battlefield.Dto.PositionDto
import com.mkz.tessavar.battlefield.domain.BattlefieldEvent.RequestOccupyTiles
import com.mkz.tessavar.building.domain.BuildingError.BuildingSizeNotPositive
import com.mkz.tessavar.building.domain.BuildingEvent.BuildingPlaced
import com.mkz.tessavar.shared.domain.DomainEvent
import kotlin.jvm.JvmInline

@ConsistentCopyVisibility
data class Building private constructor(
    private val id: Id,
    private val buildingId: String,
    private val area: Area,
    private val campfire: Boolean,
    private val tree: Boolean,
    private val events: Set<DomainEvent>,
) {
    companion object {
        fun place(
            dto: Dto,
            tilesOfTrees: Set<PositionDto> = emptySet(),
        ): Building {
            val area = Area(row = dto.row, column = dto.column, rows = dto.rows, columns = dto.columns)
            val tilesToOccupy = area.tiles() - tilesOfTrees
            return Building(
                id = Id(dto.id),
                buildingId = dto.buildingId,
                area = area,
                campfire = dto.campfire,
                tree = dto.tree,
                events =
                    setOfNotNull(
                        BuildingPlaced(id = dto.id, buildingId = dto.buildingId, row = dto.row, column = dto.column),
                        RequestOccupyTiles(occupantId = dto.id, tiles = tilesToOccupy).takeIf { tilesToOccupy.isNotEmpty() },
                    ),
            )
        }
    }

    fun isCampfire(): Boolean = campfire

    fun tiles(): List<PositionDto> = area.tiles()

    fun isAdjacentTo(
        row: Int,
        column: Int,
    ): Boolean =
        !area.contains(row, column) &&
            listOf(row - 1 to column, row + 1 to column, row to column - 1, row to column + 1).any { (adjacentRow, adjacentColumn) -> area.contains(adjacentRow, adjacentColumn) }

    fun pullEvents(): Pair<Set<DomainEvent>, Building> = events to copy(events = emptySet())

    fun toDto() =
        Dto(
            id = id.value,
            buildingId = buildingId,
            row = area.row,
            column = area.column,
            rows = area.rows,
            columns = area.columns,
            campfire = campfire,
            tree = tree,
        )

    @JvmInline private value class Id(
        val value: String,
    )

    private data class Area(
        val row: Int,
        val column: Int,
        val rows: Int,
        val columns: Int,
    ) {
        init {
            if (rows < 1 || columns < 1) throw BuildingSizeNotPositive()
        }

        fun tiles(): List<PositionDto> = (row until row + rows).flatMap { areaRow -> (column until column + columns).map { areaColumn -> PositionDto(row = areaRow, column = areaColumn) } }

        fun contains(
            row: Int,
            column: Int,
        ): Boolean = row in this.row until this.row + rows && column in this.column until this.column + columns
    }

    data class Dto(
        val id: String,
        val buildingId: String,
        val row: Int,
        val column: Int,
        val rows: Int,
        val columns: Int,
        val campfire: Boolean,
        val tree: Boolean,
    )
}
