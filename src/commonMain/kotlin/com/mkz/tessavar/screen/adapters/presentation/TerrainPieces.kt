package com.mkz.tessavar.screen.adapters.presentation

enum class Corner(
    val bit: Int,
    internal val rowOffset: Int,
    internal val columnOffset: Int,
) {
    NORTH_WEST(bit = 1, rowOffset = 0, columnOffset = 0),
    NORTH_EAST(bit = 2, rowOffset = 0, columnOffset = 1),
    SOUTH_EAST(bit = 4, rowOffset = 1, columnOffset = 1),
    SOUTH_WEST(bit = 8, rowOffset = 1, columnOffset = 0),
    ;

    val opposite: Corner
        get() = entries[(ordinal + 2) % entries.size]
}

data class TerrainPiece(
    val terrainId: String,
    val corners: Int,
)

object TerrainPieces {
    const val FULL = 15

    fun of(
        terrain: BattlefieldTerrain,
        position: TilePosition,
    ): Map<Corner, List<TerrainPiece>> =
        Corner.entries.associateWith { corner ->
            piecesWhereTilesMeet(terrain, row = position.row + corner.rowOffset, column = position.column + corner.columnOffset)
        }

    fun whole(terrainId: String): Map<Corner, List<TerrainPiece>> = Corner.entries.associateWith { listOf(TerrainPiece(terrainId, FULL)) }

    private fun piecesWhereTilesMeet(
        terrain: BattlefieldTerrain,
        row: Int,
        column: Int,
    ): List<TerrainPiece> {
        val terrainIds =
            Corner.entries.associateWith { corner ->
                terrain.nearestTerrainId(row = row + corner.rowOffset - 1, column = column + corner.columnOffset - 1)
            }
        return terrainIds.values
            .distinct()
            .sortedBy { terrainId -> terrain.drawOrder(terrainId) }
            .map { terrainId ->
                val drawOrder = terrain.drawOrder(terrainId)
                TerrainPiece(
                    terrainId = terrainId,
                    corners = terrainIds.filterValues { cornerTerrainId -> terrain.drawOrder(cornerTerrainId) >= drawOrder }.keys.sumOf(Corner::bit),
                )
            }
    }

    private fun BattlefieldTerrain.nearestTerrainId(
        row: Int,
        column: Int,
    ): String = tiles.getValue(nearestTile(row, column)).terrainId

    private fun BattlefieldTerrain.drawOrder(terrainId: String): Int = drawOrders[terrainId] ?: throw IllegalStateException("Terrain $terrainId has no draw order")
}

internal fun BattlefieldTerrain.nearestTile(
    row: Int,
    column: Int,
): TilePosition = TilePosition(row = row.coerceIn(0, rows - 1), column = column.coerceIn(0, columns - 1))
