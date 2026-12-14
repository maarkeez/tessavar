package com.mkz.tessavar.building.adapters.resources

import com.mkz.tessavar.building.domain.Building
import com.mkz.tessavar.building.usecases.services.BuildingLoader
import com.mkz.tessavar.shared.adapters.resources.ResourcesBundle
import com.mkz.tessavar.shared.adapters.toml.fromResource
import com.mkz.tessavar.shared.adapters.toml.readTomlFiles
import com.mkz.tessavar.shared.adapters.toml.readTomlSection
import korlibs.io.file.VfsFile
import kotlinx.serialization.Serializable

class ResourcesBuildingLoader(
    private val worldFile: VfsFile = ResourcesBundle.root[ResourcesBundle.CAMPAIGN_WORLD_FILE],
    private val buildingRoot: VfsFile = ResourcesBundle.root["building"],
) : BuildingLoader {
    private var buildings = emptyList<Building.Dto>()

    override suspend fun initResources() {
        val catalog = buildingRoot.readTomlFiles<BuildingDefinition>()
        val section = worldFile.readTomlSection<BuildingsSection>()
        buildings =
            fromResource(worldFile.path) {
                section.buildings.map { placement ->
                    val definition = requireNotNull(catalog[placement.buildingId]) { "'buildings.buildingId' must be a building of the game, but was '${placement.buildingId}'" }
                    require(!definition.tree) { "'${placement.buildingId}' is a tree: it goes in 'trees', not in 'buildings'" }
                    placement.toDto(definition)
                } +
                    section.trees.flatMap { placement ->
                        val definition = requireNotNull(catalog[placement.buildingId]) { "'trees.buildingId' must be a building of the game, but was '${placement.buildingId}'" }
                        require(definition.tree) { "'${placement.buildingId}' is not a tree: it goes in 'buildings', not in 'trees'" }
                        placement.toDtos(definition)
                    }
            }
    }

    override fun loadBuildings(): List<Building.Dto> = buildings

    @Serializable
    data class BuildingsSection(
        val buildings: List<BuildingPlacement> = emptyList(),
        val trees: List<TreesPlacement> = emptyList(),
    )

    @Serializable
    data class BuildingPlacement(
        val id: String,
        val buildingId: String,
        val row: Int,
        val column: Int,
    ) {
        fun toDto(definition: BuildingDefinition): Building.Dto =
            Building.Dto(
                id = id,
                buildingId = buildingId,
                row = row,
                column = column,
                rows = definition.rows,
                columns = definition.columns,
                campfire = definition.campfire,
                tree = definition.tree,
            )
    }

    @Serializable
    data class TreesPlacement(
        val buildingId: String,
        val tiles: List<List<Int>>,
    ) {
        fun toDtos(definition: BuildingDefinition): List<Building.Dto> =
            tiles.map { tile ->
                require(tile.size == 2) { "'trees.tiles' must hold lists of [row, column], but held $tile" }
                val (row, column) = tile
                BuildingPlacement(id = "$buildingId-$row-$column", buildingId = buildingId, row = row, column = column).toDto(definition)
            }
    }

    @Serializable
    data class BuildingDefinition(
        val rows: Int,
        val columns: Int,
        val campfire: Boolean = false,
        val tree: Boolean = false,
    )
}
