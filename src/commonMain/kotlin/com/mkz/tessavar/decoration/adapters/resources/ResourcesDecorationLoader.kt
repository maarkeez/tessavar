package com.mkz.tessavar.decoration.adapters.resources

import com.mkz.tessavar.decoration.domain.Decoration
import com.mkz.tessavar.decoration.domain.Decoration.Dto.TileDto
import com.mkz.tessavar.decoration.domain.DecorationError.DecorationDrawOrderNotUnique
import com.mkz.tessavar.decoration.usecases.services.DecorationLoader
import com.mkz.tessavar.shared.adapters.resources.ResourcesBundle
import com.mkz.tessavar.shared.adapters.toml.fromResource
import com.mkz.tessavar.shared.adapters.toml.readTomlFiles
import com.mkz.tessavar.shared.adapters.toml.readTomlSection
import korlibs.io.file.VfsFile
import kotlinx.serialization.Serializable

class ResourcesDecorationLoader(
    private val worldFile: VfsFile = ResourcesBundle.root[ResourcesBundle.CAMPAIGN_WORLD_FILE],
    private val decorationRoot: VfsFile = ResourcesBundle.root["decoration"],
) : DecorationLoader {
    private var decorations = emptyList<Decoration.Dto>()

    override suspend fun initResources() {
        val catalog = decorationRoot.readTomlFiles<DecorationDefinition>()
        checkDrawOrders(catalog)
        decorations =
            worldFile
                .readTomlSection<DecorationsSection>()
                .decorations
                .groupBy(DecorationPlacement::decorationId)
                .map { (decorationId, placements) ->
                    fromResource(worldFile.path) {
                        val definition = requireNotNull(catalog[decorationId]) { "'decorations.decorationId' must be a decoration of the game, but was '$decorationId'" }
                        Decoration.Dto(id = decorationId, drawOrder = definition.drawOrder, tiles = placements.flatMap(DecorationPlacement::toTiles))
                    }
                }
    }

    override fun loadDecorations(): List<Decoration.Dto> = decorations

    private fun checkDrawOrders(catalog: Map<String, DecorationDefinition>) {
        catalog.entries
            .groupBy({ (_, definition) -> definition.drawOrder }, { (decorationId, _) -> decorationId })
            .entries
            .firstOrNull { (_, decorationIds) -> decorationIds.size > 1 }
            ?.let { (drawOrder, decorationIds) -> throw DecorationDrawOrderNotUnique(drawOrder, decorationIds.sorted()) }
    }

    @Serializable
    data class DecorationsSection(
        val decorations: List<DecorationPlacement> = emptyList(),
    )

    @Serializable
    data class DecorationPlacement(
        val decorationId: String,
        val tiles: List<List<Int>>,
    ) {
        fun toTiles(): List<TileDto> =
            tiles.map { tile ->
                require(tile.size == 2) { "'decorations.tiles' must hold lists of [row, column], but held $tile" }
                TileDto(row = tile[0], column = tile[1])
            }
    }

    @Serializable
    data class DecorationDefinition(
        val drawOrder: Int,
    )
}
