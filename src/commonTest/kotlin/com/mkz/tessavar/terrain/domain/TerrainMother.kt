package com.mkz.tessavar.terrain.domain

object TerrainMother {
    fun terrainThatCanBeOccupied(
        id: String = terrainId(),
        drawOrder: Int = 0,
        transitionsTo: Set<String> = emptySet(),
        effectIds: List<String> = emptyList(),
    ) = Terrain
        .create(
            Terrain.Dto(
                id = id,
                canBeOccupied = true,
                drawOrder = drawOrder,
                transitionsTo = transitionsTo,
                effectIds = effectIds,
            ),
        )

    fun terrainThatCanNotBeOccupied(
        id: String = terrainId(),
        drawOrder: Int = 0,
        transitionsTo: Set<String> = emptySet(),
        effectIds: List<String> = emptyList(),
    ) = Terrain
        .create(
            Terrain.Dto(
                id = id,
                canBeOccupied = false,
                drawOrder = drawOrder,
                transitionsTo = transitionsTo,
                effectIds = effectIds,
            ),
        )

    fun terrainId() = listOf("sand", "void").random()
}
