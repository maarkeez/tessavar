package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.battlefield.domain.Battlefield
import com.mkz.tessavar.terrain.domain.Terrain

internal object BattlefieldMapper {
    fun terrain(
        battlefield: Battlefield.Dto,
        terrains: List<Terrain.Dto>,
    ): BattlefieldTerrain =
        BattlefieldTerrain(
            rows = battlefield.rows,
            columns = battlefield.columns,
            tiles = battlefield.tiles.entries.associate { (position, tile) -> position(position) to BattlefieldTerrain.Tile(terrainId = tile.terrainId) },
            drawOrders = terrains.associate { terrain -> terrain.id to terrain.drawOrder },
        )

    fun position(position: Battlefield.Dto.PositionDto): TilePosition = TilePosition(row = position.row, column = position.column)

    fun positions(positions: Collection<Battlefield.Dto.PositionDto>): Set<TilePosition> = positions.map(::position).toSet()
}
