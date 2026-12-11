package com.mkz.tessavar.terrain.domain

sealed class TerrainError(
    message: String,
) : Throwable(message = message) {
    class TerrainAlreadyExists : TerrainError(message = "Terrain already exists")

    class TerrainDrawOrderNotUnique(
        val drawOrder: Int,
        val terrainIds: List<String>,
    ) : TerrainError(message = "Terrains ${terrainIds.joinToString()} share the draw order $drawOrder")
}
