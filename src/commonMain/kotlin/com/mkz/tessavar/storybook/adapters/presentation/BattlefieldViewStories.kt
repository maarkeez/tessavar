package com.mkz.tessavar.storybook.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.BattlefieldDecoration
import com.mkz.tessavar.screen.adapters.presentation.BattlefieldHealthBarPreviewView.PreviewOption
import com.mkz.tessavar.screen.adapters.presentation.BattlefieldTerrain
import com.mkz.tessavar.screen.adapters.presentation.BattlefieldView
import com.mkz.tessavar.screen.adapters.presentation.TilePosition
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ComponentDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ControlDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.StoryDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ValueDto
import korlibs.io.async.launchImmediately
import korlibs.korge.view.View
import korlibs.korge.view.addUpdater
import kotlinx.coroutines.CoroutineScope

object BattlefieldViewStories : StoryBinding {
    private val MAP =
        listOf(
            "VGSSSS",
            "GSSSSS",
            "SSSSSS",
            "WSSSSS",
            "WSSSSL",
            "WWSSVL",
        )
    private val WOODLAND_MAP = List(6) { "GGGGGG" }
    private val GRASS_OVER_SAND_MAP =
        listOf(
            "GGGGGG",
            "SSSSSG",
            "SGSWSG",
            "SSSSSG",
            "GGGSGG",
            "GGGSGG",
        )
    private val SAND_OVER_WATER_MAP =
        listOf(
            "GGGGGG",
            "SSSSSS",
            "SWSWWW",
            "SSSWSW",
            "SWWWWW",
            "SSSSSS",
        )
    private val SAND_OVER_LAVA_MAP =
        listOf(
            "GGGGGG",
            "SSSSSS",
            "SLSLLL",
            "SSSLSL",
            "SLLLLL",
            "SSSSSS",
        )
    private val TERRAINS = mapOf('S' to "sand", 'G' to "grass", 'W' to "water", 'L' to "lava", 'V' to "void")
    private val THREE_TERRAINS_TILE = TilePosition(row = 1, column = 1)

    private val BUILDING_TILE = TilePosition(row = 0, column = 2)
    private val NPC_TILE = TilePosition(row = 2, column = 0)
    private val BATTLE_UNIT_TILE = TilePosition(row = 4, column = 2)
    private val OTHER_BATTLE_UNIT_TILE = TilePosition(row = 4, column = 4)
    private val DROPPED_ITEM_TILE = TilePosition(row = 3, column = 1)
    private val CHEST_TILE = TilePosition(row = 5, column = 3)

    private const val GRASS_TUFTS = "grass-tufts"
    private val GRASS_TUFTS_TILES = setOf(TilePosition(row = 0, column = 1), TilePosition(row = 1, column = 0), BATTLE_UNIT_TILE)

    private const val GRASS_OVER_SAND = "grass-over-sand"
    private val GRASS_OVER_SAND_TILES = tiles(GRASS_OVER_SAND_MAP) { letter -> letter != 'G' }
    private val GRASS_OVER_SAND_BATTLE_UNIT_TILE = TilePosition(row = 3, column = 2)

    private const val SAND_OVER_WATER = "sand-over-water"
    private val SAND_OVER_WATER_TILES = tiles(SAND_OVER_WATER_MAP) { letter -> letter == 'W' }
    private val SAND_OVER_WATER_GRASS_OVER_SAND_TILES = tiles(SAND_OVER_WATER_MAP) { letter -> letter != 'G' }
    private val SAND_OVER_WATER_BATTLE_UNIT_TILE = TilePosition(row = 3, column = 2)

    private const val SAND_OVER_LAVA = "sand-over-lava"
    private val SAND_OVER_LAVA_TILES = tiles(SAND_OVER_LAVA_MAP) { letter -> letter == 'L' }
    private val SAND_OVER_LAVA_GRASS_OVER_SAND_TILES = tiles(SAND_OVER_LAVA_MAP) { letter -> letter != 'G' }
    private val SAND_OVER_LAVA_BATTLE_UNIT_TILE = TilePosition(row = 3, column = 2)

    private const val TREE = "woodland-tree"
    private val LONE_TREE = TilePosition(row = 0, column = 4)
    private val FOREST =
        listOf(
            TilePosition(row = 1, column = 1),
            TilePosition(row = 2, column = 0),
            TilePosition(row = 2, column = 2),
            TilePosition(row = 3, column = 1),
            TilePosition(row = 3, column = 3),
            TilePosition(row = 4, column = 0),
            TilePosition(row = 4, column = 2),
        )
    private val WOODLAND_BATTLE_UNIT_TILE = TilePosition(row = 2, column = 4)

    private val WALKING_RANGE = listOf(TilePosition(4, 1), TilePosition(4, 3), TilePosition(5, 2), TilePosition(3, 1), TilePosition(5, 3))
    private val CAST_RANGE = listOf(TilePosition(4, 1), TilePosition(4, 3), TilePosition(4, 4), TilePosition(5, 2), TilePosition(5, 3), TilePosition(3, 1))
    private val CAST_GROUP = listOf(TilePosition(4, 3), OTHER_BATTLE_UNIT_TILE, TilePosition(5, 3))

    private const val DEFAULT_UNIT = "hero"
    private const val OTHER_UNIT = "rat"
    private const val DEFAULT_NPC = "alchemist"
    private const val DEFAULT_DROPPED_ITEM = "health-potion"
    private const val BUILDING = "fortress"
    private const val CHEST_ITEMS = 2

    private const val NONE = "none"

    private const val MAP_CONTROL = "map"
    private const val LAYER = "layer"
    private const val SELECTED_TILE = "selectedTile"
    private const val HEALTH_PREVIEW = "healthPreview"
    private const val UNIT = "unit"
    private const val NPC = "npc"
    private const val DROPPED_ITEM = "droppedItem"
    private const val REPLAY = "replay"
    private const val REPLAY_MAXIMUM = 9

    private enum class StoryMap { TINY, WOODLAND, GRASS_OVER_SAND, SAND_OVER_WATER, SAND_OVER_LAVA }

    private enum class Layer {
        NONE,
        WALKING_RANGE,
        CAST_RANGE,
        HEALTH_PREVIEW,
        HEALTH_BLINK,
    }

    private val map =
        StoryDto(
            id = "screen-battlefield--map",
            name = "Map",
            description = "The tiny map as the battlefield draws it, with nothing selected. Grass tufts lie on the two grass tiles, and on the sand under the battle unit.",
            args = emptyMap(),
        )
    private val threeTerrains =
        StoryDto(
            id = "screen-battlefield--three-terrains",
            name = "Three terrains",
            description =
                "The tile framed has void, grass and sand meeting at its north west corner: each terrain draws its border over the ones lower in the draw order, " +
                    "void under sand under grass.",
            args = mapOf(SELECTED_TILE to ValueDto.text("${THREE_TERRAINS_TILE.row},${THREE_TERRAINS_TILE.column}")),
        )
    private val walkingRange =
        StoryDto(
            id = "screen-battlefield--walking-range",
            name = "Walking range",
            description = "The battle unit selected: its tile selected, the tiles it can walk to framed, and the others dimmed.",
            args = mapOf(LAYER to ValueDto.text(Layer.WALKING_RANGE.name), SELECTED_TILE to ValueDto.text("${BATTLE_UNIT_TILE.row},${BATTLE_UNIT_TILE.column}")),
        )
    private val castRange =
        StoryDto(
            id = "screen-battlefield--cast-range",
            name = "Cast range",
            description = "An ability selected: the tiles it can be cast on framed, and the others dimmed.",
            args = mapOf(LAYER to ValueDto.text(Layer.CAST_RANGE.name)),
        )
    private val selectedTile =
        StoryDto(
            id = "screen-battlefield--selected-tile",
            name = "Selected tile",
            description = "A tile selected, e.g.: by tapping it: the tile is framed and recorded in the Actions as `tileSelected`.",
            args = mapOf(SELECTED_TILE to ValueDto.text("${DROPPED_ITEM_TILE.row},${DROPPED_ITEM_TILE.column}")),
        )
    private val healthPreview =
        StoryDto(
            id = "screen-battlefield--health-preview",
            name = "Health preview",
            description = "A cast previewed: the battle unit on the cast tiles shows the health it would have left, over its tile, and the vacant tiles are selected.",
            args = mapOf(LAYER to ValueDto.text(Layer.HEALTH_PREVIEW.name), HEALTH_PREVIEW to ValueDto.text(PreviewOption.TWO_OUT_OF_THREE.name)),
        )
    private val defeatedPreview =
        StoryDto(
            id = "screen-battlefield--health-preview-defeated",
            name = "Health preview, defeated",
            description = "A cast that would defeat the battle unit: its health preview is empty.",
            args = mapOf(LAYER to ValueDto.text(Layer.HEALTH_PREVIEW.name), HEALTH_PREVIEW to ValueDto.text(PreviewOption.EMPTY.name)),
        )

    private val healthBlink =
        StoryDto(
            id = "screen-battlefield--health-blink",
            name = "Health blink",
            description =
                "The health of the battle unit changed while exploring, e.g.: standing on lava: it blinks, and the health it has left " +
                    "blinks over it as long as it blinks, stays still, and fades out. Change replay to play it again.",
            args = mapOf(LAYER to ValueDto.text(Layer.HEALTH_BLINK.name), HEALTH_PREVIEW to ValueDto.text(PreviewOption.TWO_OUT_OF_THREE.name)),
        )

    private val trees =
        StoryDto(
            id = "screen-battlefield--trees",
            name = "Trees",
            description =
                "The woodland: a tree standing alone, and a forest, the same tree planted in staggered rows. Trees share their tiles, " +
                    "each drawn over the ones behind it, and the battle unit stands between them.",
            args = mapOf(MAP_CONTROL to ValueDto.text(StoryMap.WOODLAND.name)),
        )

    private val grassOverSand =
        StoryDto(
            id = "screen-battlefield--grass-over-sand",
            name = "Grass over sand",
            description =
                "Grass over sand lies on every tile that isn't grass: a wavy band covers each terrain transition between the grass and the sand, " +
                    "and the pond, with only sand around it, keeps its shore.",
            args = mapOf(MAP_CONTROL to ValueDto.text(StoryMap.GRASS_OVER_SAND.name)),
        )

    private val sandOverWater =
        StoryDto(
            id = "screen-battlefield--sand-over-water",
            name = "Sand over water",
            description =
                "Sand over water lies on every tile of water: wet sand, a thin line and foam cover each terrain transition between the sand and the water, " +
                    "around a pond, along a lake and around an island.",
            args = mapOf(MAP_CONTROL to ValueDto.text(StoryMap.SAND_OVER_WATER.name)),
        )

    private val sandOverLava =
        StoryDto(
            id = "screen-battlefield--sand-over-lava",
            name = "Sand over lava",
            description =
                "Sand over lava lies on every tile of lava: a burnt edge covers each terrain transition between the sand and the lava, " +
                    "around a pool of one tile, along a lake and around an island.",
            args = mapOf(MAP_CONTROL to ValueDto.text(StoryMap.SAND_OVER_LAVA.name)),
        )

    override fun component(context: StoryContext) =
        ComponentDto(
            id = "screen-battlefield",
            group = "Screen",
            title = "Battlefield",
            description =
                "The map of the game, dragged to scroll, with its battle units, npcs, buildings and dropped items. " +
                    "map: the tiny map with everything on it, or, with only the battle unit and without layers, a woodland with trees, grass over sand, sand over water, or sand over lava. " +
                    "layer: what is drawn over the tiles. selectedTile: `row,column`, or none. healthPreview: what a cast leaves, " +
                    "or the health left blinked. replay: changed to play the health blink again.",
            controls =
                listOf(
                    ControlDto.pick(MAP_CONTROL, StoryMap.entries.map { map -> map.name }),
                    ControlDto.pick(LAYER, Layer.entries.map { layer -> layer.name }),
                    ControlDto.text(SELECTED_TILE),
                    ControlDto.pick(HEALTH_PREVIEW, PreviewOption.entries.map { option -> option.name }),
                    ControlDto.pick(UNIT, context.unitIds()),
                    ControlDto.pick(NPC, listOf(NONE) + context.npcIds()),
                    ControlDto.pick(DROPPED_ITEM, context.lootableItemIds()),
                    ControlDto.int(REPLAY, minimum = 0, maximum = REPLAY_MAXIMUM),
                ),
            args =
                mapOf(
                    MAP_CONTROL to ValueDto.text(StoryMap.TINY.name),
                    LAYER to ValueDto.text(Layer.NONE.name),
                    SELECTED_TILE to ValueDto.text(NONE),
                    HEALTH_PREVIEW to ValueDto.text(PreviewOption.FULL.name),
                    UNIT to ValueDto.text(DEFAULT_UNIT),
                    NPC to ValueDto.text(DEFAULT_NPC),
                    DROPPED_ITEM to ValueDto.text(DEFAULT_DROPPED_ITEM),
                    REPLAY to ValueDto.int(0),
                ),
            stories = listOf(map, threeTerrains, walkingRange, castRange, selectedTile, healthPreview, defeatedPreview, healthBlink, trees, grassOverSand, sandOverWater, sandOverLava),
        )

    override fun render(
        args: Args,
        context: StoryContext,
    ): View =
        BattlefieldView(context.resourcesLoader).apply {
            setDelegate(
                object : BattlefieldView.Delegate {
                    override fun tileSelected(
                        row: Int,
                        column: Int,
                    ) = context.action("tileSelected", row, column, setArg = SELECTED_TILE to ValueDto.text("$row,$column"))
                },
            )
            val selected = selectedTile(args.text(SELECTED_TILE))
            when (StoryMap.valueOf(args.text(MAP_CONTROL))) {
                StoryMap.TINY -> displayTinyMap(args, context, selected)
                StoryMap.WOODLAND -> displayWoodland(args, context)
                StoryMap.GRASS_OVER_SAND -> displayGrassOverSand(args, context)
                StoryMap.SAND_OVER_WATER -> displaySandOverWater(args, context)
                StoryMap.SAND_OVER_LAVA -> displaySandOverLava(args, context)
            }
            selected?.let { tile -> displayTileSelection(tile.row, tile.column) }
        }

    private fun BattlefieldView.displayTinyMap(
        args: Args,
        context: StoryContext,
        selected: TilePosition?,
    ) {
        displayBattlefield(terrain(MAP, mapOf(GRASS_TUFTS to GRASS_TUFTS_TILES), context))
        displayBuilding(BUILDING_TILE.row, BUILDING_TILE.column, BUILDING)
        args.text(NPC).takeUnless { npcId -> npcId == NONE }?.let { npcId -> displayNpc(NPC_TILE.row, NPC_TILE.column, npcId, unitId = null) }
        displayBattleUnit(BATTLE_UNIT_TILE.row, BATTLE_UNIT_TILE.column, args.text(UNIT))
        displayBattleUnit(OTHER_BATTLE_UNIT_TILE.row, OTHER_BATTLE_UNIT_TILE.column, OTHER_UNIT)
        displayDroppedItems(DROPPED_ITEM_TILE.row, DROPPED_ITEM_TILE.column, listOf(args.text(DROPPED_ITEM)))
        displayDroppedItems(CHEST_TILE.row, CHEST_TILE.column, List(CHEST_ITEMS) { args.text(DROPPED_ITEM) })
        when (Layer.valueOf(args.text(LAYER))) {
            Layer.NONE -> Unit
            Layer.WALKING_RANGE -> {
                WALKING_RANGE.forEach { tile -> displayPotentialMovement(tile.row, tile.column) }
                dimTilesExcept((WALKING_RANGE + selected + BATTLE_UNIT_TILE).filterNotNull().toSet())
            }
            Layer.CAST_RANGE -> {
                CAST_RANGE.forEach { tile -> displayPotentialCast(tile.row, tile.column) }
                dimTilesExcept((CAST_RANGE + BATTLE_UNIT_TILE).toSet())
            }
            Layer.HEALTH_PREVIEW -> {
                CAST_GROUP.forEach { tile ->
                    if (tile == OTHER_BATTLE_UNIT_TILE) {
                        displayHealthPreview(tile.row, tile.column, PreviewOption.valueOf(args.text(HEALTH_PREVIEW)))
                    } else {
                        displayTileSelection(tile.row, tile.column)
                    }
                }
                dimTilesExcept((CAST_GROUP + BATTLE_UNIT_TILE).toSet())
            }
            Layer.HEALTH_BLINK -> blinkHealthOnScreen(args.text(UNIT), PreviewOption.valueOf(args.text(HEALTH_PREVIEW)))
        }
    }

    private fun BattlefieldView.displayWoodland(
        args: Args,
        context: StoryContext,
    ) {
        displayBattlefield(terrain(WOODLAND_MAP, decorations = emptyMap(), context))
        (FOREST + LONE_TREE).sortedWith(compareBy(TilePosition::row, TilePosition::column)).forEach { tree -> displayBuilding(tree.row, tree.column, TREE) }
        displayBattleUnit(WOODLAND_BATTLE_UNIT_TILE.row, WOODLAND_BATTLE_UNIT_TILE.column, args.text(UNIT))
    }

    private fun BattlefieldView.displayGrassOverSand(
        args: Args,
        context: StoryContext,
    ) {
        displayBattlefield(terrain(GRASS_OVER_SAND_MAP, mapOf(GRASS_OVER_SAND to GRASS_OVER_SAND_TILES), context))
        displayBattleUnit(GRASS_OVER_SAND_BATTLE_UNIT_TILE.row, GRASS_OVER_SAND_BATTLE_UNIT_TILE.column, args.text(UNIT))
    }

    private fun BattlefieldView.displaySandOverWater(
        args: Args,
        context: StoryContext,
    ) {
        val decorations = mapOf(GRASS_OVER_SAND to SAND_OVER_WATER_GRASS_OVER_SAND_TILES, SAND_OVER_WATER to SAND_OVER_WATER_TILES)
        displayBattlefield(terrain(SAND_OVER_WATER_MAP, decorations, context))
        displayBattleUnit(SAND_OVER_WATER_BATTLE_UNIT_TILE.row, SAND_OVER_WATER_BATTLE_UNIT_TILE.column, args.text(UNIT))
    }

    private fun BattlefieldView.displaySandOverLava(
        args: Args,
        context: StoryContext,
    ) {
        val decorations = mapOf(GRASS_OVER_SAND to SAND_OVER_LAVA_GRASS_OVER_SAND_TILES, SAND_OVER_LAVA to SAND_OVER_LAVA_TILES)
        displayBattlefield(terrain(SAND_OVER_LAVA_MAP, decorations, context))
        displayBattleUnit(SAND_OVER_LAVA_BATTLE_UNIT_TILE.row, SAND_OVER_LAVA_BATTLE_UNIT_TILE.column, args.text(UNIT))
    }

    private fun BattlefieldView.blinkHealthOnScreen(
        unitId: String,
        previewOption: PreviewOption,
    ) {
        var isBlinked = false
        addUpdater {
            val views = stage?.views ?: return@addUpdater
            if (isBlinked) return@addUpdater
            isBlinked = true
            val scope = CoroutineScope(views.coroutineContext)
            scope.launchImmediately { blinkBattleUnit(BATTLE_UNIT_TILE.row, BATTLE_UNIT_TILE.column, unitId) }
            scope.launchImmediately { blinkHealth(BATTLE_UNIT_TILE.row, BATTLE_UNIT_TILE.column, previewOption) }
        }
    }

    private fun selectedTile(selectedTile: String): TilePosition? {
        val (row, column) = selectedTile.split(",").map { value -> value.trim().toIntOrNull() }.takeIf { values -> values.size == 2 } ?: return null
        if (row == null || column == null || row !in MAP.indices || column !in MAP.first().indices) return null
        return TilePosition(row, column)
    }

    private fun tiles(
        map: List<String>,
        holds: (letter: Char) -> Boolean,
    ): Set<TilePosition> =
        map
            .flatMapIndexed { row, letters -> letters.indices.filter { column -> holds(letters[column]) }.map { column -> TilePosition(row, column) } }
            .toSet()

    private fun terrain(
        map: List<String>,
        decorations: Map<String, Set<TilePosition>>,
        context: StoryContext,
    ): BattlefieldTerrain =
        BattlefieldTerrain(
            rows = map.size,
            columns = map.first().length,
            tiles =
                map
                    .flatMapIndexed { row, letters -> letters.mapIndexed { column, letter -> TilePosition(row, column) to BattlefieldTerrain.Tile(TERRAINS.getValue(letter)) } }
                    .toMap(),
            drawOrders = context.terrainDrawOrders(),
            decorations = decorations.map { (id, tiles) -> BattlefieldDecoration(id = id, drawOrder = context.decorationDrawOrders().getValue(id), tiles = tiles) },
        )
}
