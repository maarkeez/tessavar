package com.mkz.tessavar.terrain.adapters.resources

import com.mkz.tessavar.shared.adapters.resources.ResourcesBundle
import com.mkz.tessavar.shared.adapters.toml.readTomlFiles
import com.mkz.tessavar.terrain.domain.Terrain
import com.mkz.tessavar.terrain.domain.TerrainError.TerrainDrawOrderNotUnique
import com.mkz.tessavar.terrain.usecases.services.TerrainLoader
import korlibs.io.file.VfsFile
import kotlinx.serialization.Serializable

class ResourcesTerrainLoader(
    private val terrainRoot: VfsFile = ResourcesBundle.root["terrain"],
) : TerrainLoader {
    private var terrainDefinitions = emptyMap<String, TerrainDefinition>()

    override suspend fun initResources() {
        terrainDefinitions = terrainRoot.readTomlFiles<TerrainDefinition>()
    }

    override fun loadTerrains(): List<Terrain.Dto> {
        terrainDefinitions.entries
            .groupBy({ (_, definition) -> definition.drawOrder }, { (terrainId, _) -> terrainId })
            .entries
            .firstOrNull { (_, terrainIds) -> terrainIds.size > 1 }
            ?.let { (drawOrder, terrainIds) -> throw TerrainDrawOrderNotUnique(drawOrder, terrainIds.sorted()) }
        return terrainDefinitions
            .entries
            .sortedBy { it.key }
            .map { (terrainId, definition) ->
                Terrain.Dto(
                    id = terrainId,
                    canBeOccupied = definition.canBeOccupied,
                    drawOrder = definition.drawOrder,
                    effectIds = definition.effectIds,
                )
            }
    }

    @Serializable
    data class TerrainDefinition(
        val canBeOccupied: Boolean,
        val drawOrder: Int,
        val effectIds: List<String> = emptyList(),
    )
}
