package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.battlefield.domain.Battlefield
import com.mkz.tessavar.terrain.domain.Terrain

object BattlefieldTerrainMother {
    private val TERRAIN_IDS_BY_DRAW_ORDER = listOf("void", "water", "lava", "sand", "grass")

    fun terrains(): List<Terrain.Dto> =
        TERRAIN_IDS_BY_DRAW_ORDER.mapIndexed { drawOrder, terrainId ->
            Terrain.Dto(id = terrainId, canBeOccupied = terrainId != "void", drawOrder = drawOrder, transitionsTo = emptySet(), effectIds = emptyList())
        }
}

fun Battlefield.toTerrain(): BattlefieldTerrain = BattlefieldMapper.terrain(toDto(), BattlefieldTerrainMother.terrains())
