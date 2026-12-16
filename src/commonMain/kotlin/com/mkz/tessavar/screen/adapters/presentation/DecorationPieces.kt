package com.mkz.tessavar.screen.adapters.presentation

data class DecorationPiece(
    val decorationId: String,
    val corners: Int,
)

object DecorationPieces {
    fun of(
        battlefield: BattlefieldTerrain,
        position: TilePosition,
    ): Map<Corner, List<DecorationPiece>> =
        Corner.entries
            .associateWith { corner -> piecesWhereTilesMeet(battlefield, row = position.row + corner.rowOffset, column = position.column + corner.columnOffset) }
            .filterValues { pieces -> pieces.isNotEmpty() }

    fun lone(decorationId: String): Map<Corner, List<DecorationPiece>> = Corner.entries.associateWith { corner -> listOf(DecorationPiece(decorationId, corners = corner.opposite.bit)) }

    private fun piecesWhereTilesMeet(
        battlefield: BattlefieldTerrain,
        row: Int,
        column: Int,
    ): List<DecorationPiece> {
        val tiles =
            Corner.entries.associateWith { corner ->
                battlefield.nearestTile(row = row + corner.rowOffset - 1, column = column + corner.columnOffset - 1)
            }
        return battlefield.decorations
            .sortedBy(BattlefieldDecoration::drawOrder)
            .map { decoration -> DecorationPiece(decoration.id, corners = tiles.filterValues { tile -> tile in decoration.tiles }.keys.sumOf(Corner::bit)) }
            .filter { piece -> piece.corners != 0 }
    }
}
