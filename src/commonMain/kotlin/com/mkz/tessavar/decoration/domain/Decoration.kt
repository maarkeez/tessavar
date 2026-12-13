package com.mkz.tessavar.decoration.domain

import com.mkz.tessavar.decoration.domain.DecorationEvent.DecorationPlaced
import kotlin.jvm.JvmInline

@ConsistentCopyVisibility
data class Decoration private constructor(
    private val id: Id,
    private val drawOrder: DrawOrder,
    private val tiles: Set<Tile>,
    private val events: Set<DecorationEvent>,
) {
    companion object {
        fun place(dto: Dto): Decoration =
            Decoration(
                id = Id(dto.id),
                drawOrder = DrawOrder(dto.drawOrder),
                tiles = dto.tiles.map { tile -> Tile(row = tile.row, column = tile.column) }.toSet(),
                events = setOf(DecorationPlaced(decorationId = dto.id)),
            )
    }

    fun pullEvents(): Pair<Set<DecorationEvent>, Decoration> = events to copy(events = emptySet())

    fun toDto() =
        Dto(
            id = id.value,
            drawOrder = drawOrder.value,
            tiles = tiles.map { tile -> Dto.TileDto(row = tile.row, column = tile.column) },
        )

    @JvmInline private value class Id(
        val value: String,
    )

    @JvmInline private value class DrawOrder(
        val value: Int,
    )

    private data class Tile(
        val row: Int,
        val column: Int,
    )

    data class Dto(
        val id: String,
        val drawOrder: Int,
        val tiles: List<TileDto>,
    ) {
        data class TileDto(
            val row: Int,
            val column: Int,
        )
    }
}
