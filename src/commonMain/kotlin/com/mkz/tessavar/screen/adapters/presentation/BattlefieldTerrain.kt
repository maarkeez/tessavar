package com.mkz.tessavar.screen.adapters.presentation

data class BattlefieldTerrain(
    val rows: Int,
    val columns: Int,
    val tiles: Map<TilePosition, Tile>,
    val drawOrders: Map<String, Int>,
    val decorations: List<BattlefieldDecoration> = emptyList(),
) {
    data class Tile(
        val terrainId: String,
    )
}

data class BattlefieldDecoration(
    val id: String,
    val drawOrder: Int,
    val tiles: Set<TilePosition>,
)
