package com.mkz.tessavar.screen.adapters.presentation

data class BattlefieldTerrain(
    val rows: Int,
    val columns: Int,
    val tiles: Map<TilePosition, Tile>,
    val drawOrders: Map<String, Int>,
) {
    data class Tile(
        val terrainId: String,
    )
}
