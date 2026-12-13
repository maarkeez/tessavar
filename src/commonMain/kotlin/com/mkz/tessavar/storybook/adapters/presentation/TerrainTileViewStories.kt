package com.mkz.tessavar.storybook.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.BattlefieldDecoration
import com.mkz.tessavar.screen.adapters.presentation.BattlefieldTerrain
import com.mkz.tessavar.screen.adapters.presentation.BattlefieldView
import com.mkz.tessavar.screen.adapters.presentation.DecorationPieces
import com.mkz.tessavar.screen.adapters.presentation.TerrainBitmaps
import com.mkz.tessavar.screen.adapters.presentation.TerrainPieces
import com.mkz.tessavar.screen.adapters.presentation.TerrainTileView
import com.mkz.tessavar.screen.adapters.presentation.TilePosition
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ComponentDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ControlDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.StoryDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ValueDto
import korlibs.korge.view.Container
import korlibs.korge.view.View

object TerrainTileViewStories : StoryBinding {
    private const val DEFAULT_TERRAIN = "sand"
    private const val TERRAIN = StoryTiles.TERRAIN
    private const val AROUND = "around"
    private const val NEIGHBOURS = "neighbours"
    private const val DECORATION = "decoration"
    private const val DECORATED_TERRAIN = "grass"
    private const val GRASS_TUFTS = "grass-tufts"
    private const val ALL = "all"

    private const val SIZE = 3
    private val TILE = TilePosition(row = 1, column = 1)

    private val NEIGHBOUR_OFFSETS_CLOCKWISE_FROM_NORTH = listOf(-1 to 0, -1 to 1, 0 to 1, 1 to 1, 1 to 0, 1 to -1, 0 to -1, -1 to -1)
    private val MAXIMUM_NEIGHBOURS = (1 shl NEIGHBOUR_OFFSETS_CLOCKWISE_FROM_NORTH.size) - 1

    private const val NORTH = 1
    private const val NORTH_EAST = 2
    private const val EAST = 4
    private const val SOUTH_EAST = 8
    private const val SOUTH = 16
    private const val SOUTH_WEST = 32
    private const val WEST = 64
    private const val NORTH_WEST = 128

    private val sand =
        StoryDto(id = "screen-terrain-tile--sand", name = "Sand", description = "A tile among tiles of its own terrain: the terrain fills the whole tile and the tiles around it.", args = emptyMap())
    private val water =
        StoryDto(id = "screen-terrain-tile--water", name = "Water", description = "Another terrain: any terrain with a sheet can be picked.", args = mapOf(TERRAIN to ValueDto.text("water")))
    private val sandInACornerOfVoid =
        StoryDto(
            id = "screen-terrain-tile--sand-in-a-corner-of-void",
            name = "Sand in a corner of void",
            description = "Void to the north, the north west and the west of the tile in the middle: the sand, drawn over the void, rounds its corner and edges it in brown.",
            args = mapOf(AROUND to ValueDto.text("void"), NEIGHBOURS to ValueDto.int(NORTH + NORTH_WEST + WEST)),
        )
    private val waterBesideSand =
        StoryDto(
            id = "screen-terrain-tile--water-beside-sand",
            name = "Water beside sand",
            description = "Sand to the east of the tile in the middle: the sand, higher in the draw order, draws its shore, edged in brown, on its own side of the border.",
            args = mapOf(TERRAIN to ValueDto.text("water"), AROUND to ValueDto.text("sand"), NEIGHBOURS to ValueDto.int(NORTH_EAST + EAST + SOUTH_EAST)),
        )
    private val sandUnderGrass =
        StoryDto(
            id = "screen-terrain-tile--sand-under-grass",
            name = "Sand under grass",
            description = "Grass to the south of the tile in the middle: the grass, the highest in the draw order, draws its dark edge on its own side of the border.",
            args = mapOf(AROUND to ValueDto.text("grass"), NEIGHBOURS to ValueDto.int(SOUTH_EAST + SOUTH + SOUTH_WEST)),
        )

    private val grassTuftsOnOneTile =
        StoryDto(
            id = "screen-terrain-tile--grass-tufts-on-one-tile",
            name = "Grass tufts on one tile",
            description = "The tile in the middle alone holds grass tufts: only whole tufts are drawn, all inside the tile.",
            args = mapOf(TERRAIN to ValueDto.text(DECORATED_TERRAIN), DECORATION to ValueDto.text(GRASS_TUFTS)),
        )
    private val grassTuftsOnAField =
        StoryDto(
            id = "screen-terrain-tile--grass-tufts-on-a-field",
            name = "Grass tufts on a field",
            description = "The 9 tiles hold grass tufts: they go on from one tile to the next.",
            args = mapOf(TERRAIN to ValueDto.text(DECORATED_TERRAIN), DECORATION to ValueDto.text(GRASS_TUFTS), NEIGHBOURS to ValueDto.int(MAXIMUM_NEIGHBOURS)),
        )
    private val grassTuftsAndFlowers =
        StoryDto(
            id = "screen-terrain-tile--grass-tufts-and-flowers",
            name = "Grass tufts and flowers",
            description = "The 9 tiles hold every decoration: the flowers, higher in the draw order, lie over the grass tufts.",
            args = mapOf(TERRAIN to ValueDto.text(DECORATED_TERRAIN), DECORATION to ValueDto.text(ALL), NEIGHBOURS to ValueDto.int(MAXIMUM_NEIGHBOURS)),
        )

    override fun component(context: StoryContext) =
        ComponentDto(
            id = "screen-terrain-tile",
            group = "Screen",
            title = "Terrain tile",
            description =
                "The terrain of a tile of the battlefield, the bottom layer of the tile, drawn as four quarters of the terrain pieces at its corners, " +
                    "shown in the middle of the 8 tiles around it. around: the terrain of the tiles around it, or none. neighbours: which of the 8 tiles around have that terrain, " +
                    "N 1, NE 2, E 4, SE 8, S 16, SW 32, W 64 and NW 128, added up. decoration: what lies over the terrain of the tile in the middle and of those neighbours, all of them or none.",
            controls =
                listOf(
                    ControlDto.pick(TERRAIN, context.terrainIds()),
                    ControlDto.pick(AROUND, listOf(StoryTiles.NONE) + context.terrainIds()),
                    ControlDto.int(NEIGHBOURS, minimum = 0, maximum = MAXIMUM_NEIGHBOURS),
                    ControlDto.pick(DECORATION, listOf(StoryTiles.NONE) + context.decorationIds() + ALL),
                ),
            args =
                mapOf(
                    TERRAIN to ValueDto.text(DEFAULT_TERRAIN),
                    AROUND to ValueDto.text(StoryTiles.NONE),
                    NEIGHBOURS to ValueDto.int(0),
                    DECORATION to ValueDto.text(StoryTiles.NONE),
                ),
            stories = listOf(sand, water, sandInACornerOfVoid, waterBesideSand, sandUnderGrass, grassTuftsOnOneTile, grassTuftsOnAField, grassTuftsAndFlowers),
        )

    override fun render(
        args: Args,
        context: StoryContext,
    ): View {
        val terrainId = args.text(TERRAIN)
        val aroundTerrainId = args.text(AROUND).takeUnless { around -> around == StoryTiles.NONE } ?: terrainId
        val neighbours = args.int(NEIGHBOURS)
        val aroundPositions =
            NEIGHBOUR_OFFSETS_CLOCKWISE_FROM_NORTH
                .filterIndexed { index, _ -> neighbours and (1 shl index) != 0 }
                .map { (rowOffset, columnOffset) -> TilePosition(TILE.row + rowOffset, TILE.column + columnOffset) }
                .toSet()
        val tiles =
            (0 until SIZE)
                .flatMap { row -> (0 until SIZE).map { column -> TilePosition(row, column) } }
                .associateWith { position -> BattlefieldTerrain.Tile(if (position in aroundPositions) aroundTerrainId else terrainId) }
        val decorationId = args.text(DECORATION)
        val decorations =
            context
                .decorationDrawOrders()
                .filterKeys { id -> decorationId == ALL || id == decorationId }
                .map { (id, drawOrder) -> BattlefieldDecoration(id = id, drawOrder = drawOrder, tiles = aroundPositions + TILE) }
        val terrain = BattlefieldTerrain(rows = SIZE, columns = SIZE, tiles = tiles, drawOrders = context.terrainDrawOrders(), decorations = decorations)
        val terrainBitmaps = TerrainBitmaps(context.resourcesLoader)
        return Container().apply {
            tiles.keys.forEach { position ->
                addChild(
                    TerrainTileView(terrainBitmaps).apply {
                        display(TerrainPieces.of(terrain, position), DecorationPieces.of(terrain, position))
                        x = position.column * BattlefieldView.TILE_SIZE.toDouble()
                        y = position.row * BattlefieldView.TILE_SIZE.toDouble()
                    },
                )
            }
        }
    }
}
