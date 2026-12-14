package com.mkz.tessavar.worldBuilder.domain

import com.mkz.tessavar.world.domain.World
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderError.TileNotFound
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.AreaFilled
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.DecorationErased
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.DecorationFilled
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.DecorationPlaced
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.EditRedone
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.EditUndone
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.NpcRestocked
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.OccupantErased
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.OccupantPlaceRejected
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.OccupantPlaced
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.OccupiedTilePaintRejected
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.QuestAdded
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.QuestEdited
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.QuestRejected
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.QuestRemoved
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.QuestTilePaintRejected
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.TerrainSelected
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.TilePainted
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.TreesFilled
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.WorldImportRejected
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.WorldImportRejected.Reason
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.WorldImported
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.WorldOpened
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderEvent.WorldResized
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderMother.decoration
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderMother.trees
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.assertions.throwables.shouldThrowAny
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class WorldBuilderTest {
    private val isOccupiable = { terrainId: String -> terrainId != "void" }
    private val catalog = WorldBuilderMother.catalog()
    private val newWorldReasons =
        listOf(WorldBuilder.Dto.UnplayableReasonDto.NO_HUMAN_BATTLE_UNIT, WorldBuilder.Dto.UnplayableReasonDto.NO_CPU_BATTLE_UNIT, WorldBuilder.Dto.UnplayableReasonDto.NO_MAIN_QUEST)

    private fun newWorld(): WorldBuilder = WorldBuilder.create().pullEvents().second

    @Test
    fun `should be 16 x 16 sand tiles with sand selected when it is created`() {
        // When
        val (events, worldBuilder) = WorldBuilder.create().pullEvents()
        // Then
        worldBuilder.toDto() shouldBe
            WorldBuilder.Dto(
                rows = 16,
                columns = 16,
                tiles =
                    List(16) {
                        List(16) { "sand" }
                    },
                selectedTerrainId = "sand",
                canUndo = false,
                canRedo = false,
                name = "",
                author = "",
                buildings = emptyList(),
                trees = emptyList(),
                battleUnits = emptyList(),
                npcs = emptyList(),
                decorations = emptyList(),
                quests = emptyList(),
                unplayableReasons = newWorldReasons,
            )
        events.shouldContainExactly(WorldOpened(rows = 16, columns = 16))
    }

    @Test
    fun `should keep the tiles that fit and fill the new ones with sand when it is resized`() {
        // Given
        val worldBuilder =
            newWorld()
                .selectTerrain("lava")
                .paint(row = 0, column = 1, isOccupiable)
                .paint(row = 1, column = 0, isOccupiable)
                .pullEvents()
                .second
        // When
        val (events, resized) = worldBuilder.resize(rows = 1, columns = 3).pullEvents()
        // Then
        resized.toDto().tiles shouldBe listOf(listOf("sand", "lava", "sand"))
        events.shouldContainExactly(WorldResized(rows = 1, columns = 3))
    }

    @Test
    fun `should grow up to 128 rows and columns when it is resized to the maximum size`() {
        // When
        val resized = newWorld().resize(rows = 128, columns = 128)
        // Then
        (resized.toDto().rows to resized.toDto().columns) shouldBe (128 to 128)
        resized
            .toDto()
            .tiles
            .flatten()
            .toSet() shouldBe setOf("sand")
    }

    @Test
    fun `should be ignored when it is resized out of 1 to 128 rows or columns`() {
        // Given
        val worldBuilder = newWorld()
        // When
        val resizedWorlds = listOf(worldBuilder.resize(rows = 0, columns = 16), worldBuilder.resize(rows = 16, columns = 129))
        // Then
        resizedWorlds.forEach { resized -> resized shouldBe worldBuilder }
    }

    @Test
    fun `should announce nothing when it is resized to its size`() {
        // When
        val (events, _) = newWorld().resize(rows = 16, columns = 16).pullEvents()
        // Then
        events.shouldBeEmpty()
    }

    @Test
    fun `should select the terrain the tiles are painted with when a terrain is selected`() {
        // When
        val (events, worldBuilder) = newWorld().selectTerrain("water").pullEvents()
        // Then
        worldBuilder.toDto().selectedTerrainId shouldBe "water"
        events.shouldContainExactly(TerrainSelected(terrainId = "water"))
    }

    @Test
    fun `should paint the tile with the selected terrain when its adjacent tiles can be next to it`() {
        // Given
        val worldBuilder = newWorld().selectTerrain("lava").pullEvents().second
        // When
        val (events, painted) = worldBuilder.paint(row = 2, column = 3, isOccupiable).pullEvents()
        // Then
        painted.toDto().tiles[2][3] shouldBe "lava"
        events.shouldContainExactly(TilePainted(row = 2, column = 3, terrainId = "lava"))
    }

    @Test
    fun `should paint the tile with the selected terrain whatever its adjacent tiles are`() {
        // Given
        val worldBuilder =
            newWorld()
                .selectTerrain("lava")
                .paint(row = 2, column = 3, isOccupiable)
                .selectTerrain("water")
                .pullEvents()
                .second
        // When
        val (events, painted) = worldBuilder.paint(row = 2, column = 4, isOccupiable).pullEvents()
        // Then
        painted.toDto().tiles[2][4] shouldBe "water"
        events.shouldContainExactly(TilePainted(row = 2, column = 4, terrainId = "water"))
    }

    @Test
    fun `should announce nothing when the tile already has the selected terrain`() {
        // When
        val (events, _) = newWorld().paint(row = 0, column = 0, isOccupiable).pullEvents()
        // Then
        events.shouldBeEmpty()
    }

    @Test
    fun `should fail when the painted tile is out of the world`() {
        // When
        val paint = { newWorld().paint(row = 16, column = 0, isOccupiable) }
        // Then
        shouldThrow<TileNotFound> { paint() }
    }

    private fun worldOf(vararg rows: String): WorldBuilder =
        newWorld()
            .import(
                WorldBuilderMother.file(
                    rows.map { row ->
                        row.split(" ")
                    },
                ),
                currentVersion = World.CURRENT_VERSION,
                catalog = catalog,
                isKnownTerrain = { true },
                isOccupiable = isOccupiable,
            ).pullEvents()
            .second

    @Test
    fun `should fill the connected area of one terrain when a tile of it is filled`() {
        // Given
        val worldBuilder =
            worldOf(
                "sand sand lava",
                "sand lava sand",
                "lava sand sand",
            ).selectTerrain("lava").pullEvents().second
        // When
        val (events, filled) = worldBuilder.fill(row = 0, column = 0, isOccupiable).pullEvents()
        // Then
        filled.toDto().tiles shouldBe
            listOf(
                listOf("lava", "lava", "lava"),
                listOf("lava", "lava", "sand"),
                listOf("lava", "sand", "sand"),
            )
        events.shouldContainExactly(AreaFilled(row = 0, column = 0, terrainId = "lava", tileCount = 3))
    }

    @Test
    fun `should fill the connected area of one terrain whatever the tiles around it are`() {
        // Given
        val worldBuilder =
            worldOf(
                "sand sand sand",
                "sand sand sand",
                "sand sand lava",
            ).selectTerrain("water").pullEvents().second
        // When
        val (events, filled) = worldBuilder.fill(row = 0, column = 0, isOccupiable).pullEvents()
        // Then
        filled.toDto().tiles shouldBe
            listOf(
                listOf("water", "water", "water"),
                listOf("water", "water", "water"),
                listOf("water", "water", "lava"),
            )
        events.shouldContainExactly(AreaFilled(row = 0, column = 0, terrainId = "water", tileCount = 8))
    }

    @Test
    fun `should announce nothing when the filled area already has the selected terrain`() {
        // When
        val (events, _) = newWorld().fill(row = 0, column = 0, isOccupiable).pullEvents()
        // Then
        events.shouldBeEmpty()
    }

    @Test
    fun `should fail when the filled tile is out of the world`() {
        // When
        val fill = { newWorld().fill(row = 0, column = 16, isOccupiable) }
        // Then
        shouldThrow<TileNotFound> { fill() }
    }

    private val isKnownTerrain = { terrainId: String -> terrainId in setOf("sand", "lava", "water") }

    @Test
    fun `should replace the tiles and keep the selected terrain when a world is imported`() {
        // Given
        val worldBuilder = newWorld().selectTerrain("lava").pullEvents().second
        val tiles = listOf(listOf("sand", "lava", "lava"), listOf("water", "sand", "sand"))
        // When
        val (events, imported) = worldBuilder.import(WorldBuilderMother.file(tiles), currentVersion = World.CURRENT_VERSION, catalog, isKnownTerrain, isOccupiable).pullEvents()
        // Then
        imported.toDto() shouldBe
            WorldBuilder.Dto(
                rows = 2,
                columns = 3,
                tiles = tiles,
                selectedTerrainId = "lava",
                canUndo = true,
                canRedo = false,
                name = "",
                author = "",
                buildings = emptyList(),
                trees = emptyList(),
                battleUnits = emptyList(),
                npcs = emptyList(),
                decorations = emptyList(),
                quests = emptyList(),
                unplayableReasons = newWorldReasons,
            )
        events.shouldContainExactly(WorldImported(rows = 2, columns = 3))
    }

    @Test
    fun `should reject the import and keep the world when the imported text is not a world`() {
        // Given
        val worldBuilder = newWorld()
        // When
        val (events, rejected) = worldBuilder.import(null, currentVersion = World.CURRENT_VERSION, catalog, isKnownTerrain, isOccupiable).pullEvents()
        // Then
        rejected shouldBe worldBuilder
        events.shouldContainExactly(WorldImportRejected(reason = Reason.NOT_A_WORLD))
    }

    @Test
    fun `should reject the import when the imported world is larger than 128 rows or columns`() {
        // When
        val (events, _) =
            newWorld()
                .import(
                    WorldBuilderMother.file(
                        List(129) {
                            List(4) { "sand" }
                        },
                    ),
                    currentVersion = World.CURRENT_VERSION,
                    catalog,
                    isKnownTerrain,
                    isOccupiable,
                ).pullEvents()
        // Then
        events.shouldContainExactly(WorldImportRejected(reason = Reason.SIZE_OUT_OF_RANGE))
    }

    @Test
    fun `should reject the import when the imported world has no columns`() {
        // When
        val (events, _) = newWorld().import(WorldBuilderMother.file(listOf(emptyList())), currentVersion = World.CURRENT_VERSION, catalog, isKnownTerrain, isOccupiable).pullEvents()
        // Then
        events.shouldContainExactly(WorldImportRejected(reason = Reason.SIZE_OUT_OF_RANGE))
    }

    @Test
    fun `should reject the import with the terrain when the imported world has an unknown terrain`() {
        // When
        val (events, _) =
            newWorld()
                .import(
                    WorldBuilderMother.file(listOf(listOf("sand", "forest"))),
                    currentVersion = World.CURRENT_VERSION,
                    catalog,
                    isKnownTerrain,
                    isOccupiable,
                ).pullEvents()
        // Then
        events.shouldContainExactly(WorldImportRejected(reason = Reason.UNKNOWN_TERRAIN, terrainId = "forest"))
    }

    private fun WorldBuilder.paintLava(vararg positions: Pair<Int, Int>): WorldBuilder =
        positions.fold(selectTerrain("lava")) { worldBuilder, (row, column) -> worldBuilder.paint(row, column, isOccupiable) }.pullEvents().second

    @Test
    fun `should undo the last edit when undoing`() {
        // Given
        val worldBuilder = newWorld().paintLava(0 to 0, 0 to 1)
        // When
        val (events, undone) = worldBuilder.undo().pullEvents()
        // Then
        undone.toDto().tiles[0].take(2) shouldBe listOf("lava", "sand")
        undone.toDto().canRedo shouldBe true
        events.shouldContainExactly(EditUndone(rows = 16, columns = 16))
    }

    @Test
    fun `should undo the resize when undoing after a resize`() {
        // Given
        val worldBuilder =
            newWorld()
                .paintLava(15 to 15)
                .resize(rows = 8, columns = 4)
                .pullEvents()
                .second
        // When
        val (events, undone) = worldBuilder.undo().pullEvents()
        // Then
        undone.toDto().tiles[15][15] shouldBe "lava"
        events.shouldContainExactly(EditUndone(rows = 16, columns = 16))
    }

    @Test
    fun `should redo the undone edit when redoing`() {
        // Given
        val worldBuilder =
            newWorld()
                .paintLava(0 to 0)
                .undo()
                .pullEvents()
                .second
        // When
        val (events, redone) = worldBuilder.redo().pullEvents()
        // Then
        redone.toDto().tiles[0][0] shouldBe "lava"
        redone.toDto().canRedo shouldBe false
        events.shouldContainExactly(EditRedone(rows = 16, columns = 16))
    }

    @Test
    fun `should forget the undone edits when an edit is made after undoing`() {
        // Given
        val worldBuilder =
            newWorld()
                .paintLava(0 to 0)
                .undo()
                .pullEvents()
                .second
        // When
        val edited = worldBuilder.paintLava(1 to 1)
        // Then
        edited.toDto().canRedo shouldBe false
    }

    @Test
    fun `should forget the oldest edit when more than 50 edits are made`() {
        // Given
        val positions = (0 until 51).map { index -> index / 16 to index % 16 }
        val worldBuilder = newWorld().paintLava(*positions.toTypedArray())
        // When
        val undone = (1..50).fold(worldBuilder) { undoing, _ -> undoing.undo() }.pullEvents().second
        // Then
        undone.toDto().canUndo shouldBe false
        undone.toDto().tiles[0][0] shouldBe "lava"
        undone.toDto().tiles[0][1] shouldBe "sand"
    }

    @Test
    fun `should announce nothing when there is nothing to undo or redo`() {
        // When
        val (events, _) =
            newWorld()
                .undo()
                .redo()
                .pullEvents()
        // Then
        events.shouldBeEmpty()
    }

    @Test
    fun `should not count selecting a terrain as an edit when a terrain is selected`() {
        // When
        val worldBuilder = newWorld().selectTerrain("lava")
        // Then
        worldBuilder.toDto().canUndo shouldBe false
    }

    @Test
    fun `should hold the tiles kept with sand selected and nothing to undo when it is restored`() {
        // When
        val (events, restored) = WorldBuilder.restore(WorldBuilderMother.file(listOf(listOf("lava", "sand")), name = "The Keep", author = "maarkeez"), catalog).pullEvents()
        // Then
        restored.toDto() shouldBe
            WorldBuilder.Dto(
                rows = 1,
                columns = 2,
                tiles = listOf(listOf("lava", "sand")),
                selectedTerrainId = "sand",
                canUndo = false,
                canRedo = false,
                name = "The Keep",
                author = "maarkeez",
                buildings = emptyList(),
                trees = emptyList(),
                battleUnits = emptyList(),
                npcs = emptyList(),
                decorations = emptyList(),
                quests = emptyList(),
                unplayableReasons = newWorldReasons,
            )
        events.shouldBeEmpty()
    }

    @Test
    fun `should fail when the tiles restored have no columns`() {
        // When
        val restore = { WorldBuilder.restore(WorldBuilderMother.file(listOf(emptyList())), catalog) }
        // Then
        shouldThrowAny { restore() }
    }

    @Test
    fun `should announce its size when it is opened again`() {
        // When
        val (events, _) =
            newWorld()
                .resize(rows = 3, columns = 5)
                .pullEvents()
                .second
                .reopen()
                .pullEvents()
        // Then
        events.shouldContainExactly(WorldOpened(rows = 3, columns = 5))
    }

    @Test
    fun `should hold the name and the author typed, and undo them, when it is renamed`() {
        // When
        val (events, renamed) = newWorld().rename(name = "The Sunken Keep", author = "maarkeez").pullEvents()
        // Then
        (renamed.toDto().name to renamed.toDto().author) shouldBe ("The Sunken Keep" to "maarkeez")
        events.shouldContainExactly(WorldBuilderEvent.WorldRenamed(name = "The Sunken Keep", author = "maarkeez"))
        renamed.undo().toDto().name shouldBe ""
    }

    @Test
    fun `should announce nothing when it is renamed to its name and author`() {
        // When
        val (events, _) = newWorld().rename(name = "", author = "").pullEvents()
        // Then
        events.shouldBeEmpty()
    }

    private fun voidAt(
        row: Int,
        column: Int,
    ): WorldBuilder =
        newWorld()
            .selectTerrain("void")
            .paint(row = row, column = column, isOccupiable)
            .selectTerrain("sand")
            .pullEvents()
            .second

    @Test
    fun `WorldBuilder should place a battle unit of the player, named after its unit, when its tile is vacant and occupiable`() {
        // Given
        val worldBuilder = newWorld().placeBattleUnit(unitId = "rat", playerId = "player-two", row = 1, column = 1, isOccupiable).pullEvents().second
        // When
        val (events, placed) = worldBuilder.placeBattleUnit(unitId = "rat", playerId = "player-two", row = 2, column = 3, isOccupiable).pullEvents()
        // Then
        placed.toDto().battleUnits shouldBe
            listOf(
                WorldBuilder.Dto.BattleUnitDto(id = "rat-1", unitId = "rat", playerId = "player-two", row = 1, column = 1),
                WorldBuilder.Dto.BattleUnitDto(id = "rat-2", unitId = "rat", playerId = "player-two", row = 2, column = 3),
            )
        placed.toDto().canUndo shouldBe true
        events.shouldContainExactly(OccupantPlaced(occupantId = "rat-2", row = 2, column = 3))
    }

    @Test
    fun `WorldBuilder should reject placing a building when it would stand on void`() {
        // When
        val (events, rejected) = voidAt(row = 3, column = 3).placeBuilding(buildingId = "fortress", row = 2, column = 2, catalog, isOccupiable).pullEvents()
        // Then
        rejected.toDto().buildings.shouldBeEmpty()
        events.shouldContainExactly(OccupantPlaceRejected(row = 2, column = 2, reason = OccupantPlaceRejected.Reason.NOT_OCCUPIABLE, terrainId = "void"))
    }

    @Test
    fun `WorldBuilder should place a battle unit in a corner of void when its tile can be occupied`() {
        // Given
        val worldBuilder =
            voidAt(row = 1, column = 2)
                .selectTerrain("void")
                .paint(row = 2, column = 1, isOccupiable)
                .pullEvents()
                .second
        // When
        val (events, placed) = worldBuilder.placeBattleUnit(unitId = "knight", playerId = "player-one", row = 2, column = 2, isOccupiable).pullEvents()
        // Then
        placed
            .toDto()
            .battleUnits
            .map(WorldBuilder.Dto.BattleUnitDto::id)
            .shouldContainExactly("knight-1")
        events.shouldContainExactly(OccupantPlaced(occupantId = "knight-1", row = 2, column = 2))
    }

    @Test
    fun `WorldBuilder should reject placing a building when it would stand partly out of the world`() {
        // When
        val (events, _) = newWorld().placeBuilding(buildingId = "fortress", row = 15, column = 0, catalog, isOccupiable).pullEvents()
        // Then
        events.shouldContainExactly(OccupantPlaceRejected(row = 15, column = 0, reason = OccupantPlaceRejected.Reason.OUT_OF_WORLD))
    }

    @Test
    fun `WorldBuilder should reject placing an npc when a building stands on its tile`() {
        // Given
        val worldBuilder = newWorld().placeBuilding(buildingId = "fortress", row = 2, column = 2, catalog, isOccupiable).pullEvents().second
        // When
        val (events, rejected) = worldBuilder.placeNpc(npcId = "alchemist", row = 3, column = 3, isOccupiable).pullEvents()
        // Then
        rejected.toDto().npcs.shouldBeEmpty()
        events.shouldContainExactly(OccupantPlaceRejected(row = 3, column = 3, reason = OccupantPlaceRejected.Reason.NOT_VACANT))
    }

    @Test
    fun `PlaceBuilding should place another building of the same definition, named with the next free number`() {
        // Given
        val worldBuilder = newWorld().placeBuilding(buildingId = "fortress", row = 0, column = 0, catalog, isOccupiable).pullEvents().second
        // When
        val (events, placed) = worldBuilder.placeBuilding(buildingId = "fortress", row = 2, column = 2, catalog, isOccupiable).pullEvents()
        // Then
        placed.toDto().buildings.shouldContainExactly(
            WorldBuilder.Dto.BuildingDto(id = "fortress-1", buildingId = "fortress", row = 0, column = 0),
            WorldBuilder.Dto.BuildingDto(id = "fortress-2", buildingId = "fortress", row = 2, column = 2),
        )
        events.shouldContainExactly(OccupantPlaced(occupantId = "fortress-2", row = 2, column = 2))
    }

    @Test
    fun `PlaceBuilding should do nothing when a building of the same definition already has its top-left tile there`() {
        // Given
        val worldBuilder = newWorld().placeBuilding(buildingId = "fortress", row = 2, column = 2, catalog, isOccupiable).pullEvents().second
        // When
        val (events, same) = worldBuilder.placeBuilding(buildingId = "fortress", row = 2, column = 2, catalog, isOccupiable).pullEvents()
        // Then
        same.toDto().buildings.shouldContainExactly(WorldBuilder.Dto.BuildingDto(id = "fortress-1", buildingId = "fortress", row = 2, column = 2))
        events.shouldBeEmpty()
    }

    private fun WorldBuilder.placeTrees(
        buildingId: String,
        vararg tiles: Pair<Int, Int>,
    ): WorldBuilder = tiles.fold(this) { worldBuilder, (row, column) -> worldBuilder.placeBuilding(buildingId = buildingId, row = row, column = column, catalog, isOccupiable) }

    @Test
    fun `PlaceBuilding should place a tree on the tiles of other trees, of any kind`() {
        // Given
        val worldBuilder = newWorld().placeTrees("woodland-tree", 2 to 2).pullEvents().second
        // When
        val (events, placed) = worldBuilder.placeTrees("woodland-tree", 3 to 3, 2 to 2).placeTrees("pine-tree", 2 to 1).pullEvents()
        // Then
        placed.toDto().trees shouldBe trees("pine-tree", 2 to 1) + trees("woodland-tree", 2 to 2, 3 to 3)
        placed.toDto().buildings.shouldBeEmpty()
        events.shouldContainExactly(OccupantPlaced(occupantId = "woodland-tree-3-3", row = 3, column = 3), OccupantPlaced(occupantId = "pine-tree-2-1", row = 2, column = 1))
    }

    @Test
    fun `PlaceBuilding should reject a tree when another building, a battle unit or an npc stands on one of its tiles`() {
        // Given
        val notVacant = { row: Int, column: Int -> OccupantPlaceRejected(row = row, column = column, reason = OccupantPlaceRejected.Reason.NOT_VACANT) }
        val worldBuilder =
            newWorld()
                .placeBuilding(buildingId = "fortress", row = 2, column = 2, catalog, isOccupiable)
                .placeBattleUnit(unitId = "rat", playerId = "player-two", row = 6, column = 6, isOccupiable)
                .placeNpc(npcId = "alchemist", row = 9, column = 9, isOccupiable)
                .pullEvents()
                .second
        // When
        val (events, rejected) = worldBuilder.placeTrees("woodland-tree", 1 to 1, 5 to 5, 8 to 9).pullEvents()
        // Then
        rejected.toDto().trees.shouldBeEmpty()
        events.shouldContainExactly(notVacant(1, 1), notVacant(5, 5), notVacant(8, 9))
    }

    @Test
    fun `PlaceBuilding should reject a tree when one of another kind has the same top-left tile`() {
        // Given
        val worldBuilder = newWorld().placeTrees("woodland-tree", 2 to 2).pullEvents().second
        // When
        val (events, rejected) = worldBuilder.placeTrees("pine-tree", 2 to 2).pullEvents()
        // Then
        rejected.toDto().trees shouldBe trees("woodland-tree", 2 to 2)
        events.shouldContainExactly(OccupantPlaceRejected(row = 2, column = 2, reason = OccupantPlaceRejected.Reason.NOT_VACANT))
    }

    @Test
    fun `WorldBuilder should reject placing another building, a battle unit or an npc when a tree stands there`() {
        // Given
        val notVacant = OccupantPlaceRejected(row = 3, column = 3, reason = OccupantPlaceRejected.Reason.NOT_VACANT)
        val worldBuilder = newWorld().placeTrees("woodland-tree", 2 to 2).pullEvents().second
        // When
        val rejections =
            listOf(
                worldBuilder.placeBuilding(buildingId = "fortress", row = 3, column = 3, catalog, isOccupiable),
                worldBuilder.placeBattleUnit(unitId = "rat", playerId = "player-two", row = 3, column = 3, isOccupiable),
                worldBuilder.placeNpc(npcId = "alchemist", row = 3, column = 3, isOccupiable),
            ).map { rejected -> rejected.pullEvents().first }
        // Then
        rejections.forEach { events -> events.shouldContainExactly(notVacant) }
    }

    private fun WorldBuilder.fillTrees(
        row: Int,
        column: Int,
        buildingId: String = "woodland-tree",
    ): WorldBuilder = fillTrees(buildingId = buildingId, row = row, column = column, catalog, isOccupiable)

    private fun worldOf(
        tiles: List<List<String>>,
        quests: List<WorldBuilder.Dto.QuestDto> = emptyList(),
    ): WorldBuilder = WorldBuilder.restore(WorldBuilderMother.file(tiles, quests = quests), catalog)

    private fun WorldBuilder.tilesOfTrees(): Set<Pair<Int, Int>> =
        toDto().trees.flatMap { tree -> listOf(tree.row to tree.column, tree.row to tree.column + 1, tree.row + 1 to tree.column, tree.row + 1 to tree.column + 1) }.toSet()

    @Test
    fun `FillTrees should cover the connected area of one terrain with trees in staggered rows, as one edit`() {
        // Given
        val worldBuilder = worldOf(List(3) { List(4) { "sand" } + "lava" + List(2) { "sand" } })
        // When
        val (events, filled) = worldBuilder.fillTrees(row = 2, column = 3).pullEvents()
        // Then
        filled.toDto().trees shouldBe trees("woodland-tree", 0 to 0, 0 to 2, 1 to 0, 1 to 1, 1 to 2)
        events.shouldContainExactly(TreesFilled(buildingId = "woodland-tree", row = 2, column = 3, treeCount = 5))
        filled
            .undo()
            .toDto()
            .trees
            .shouldBeEmpty()
    }

    @Test
    fun `FillTrees should place trees around the occupants and the tiles a quest uses, keeping the trees already there`() {
        // Given
        val quest = WorldBuilderMother.quest(startTiles = listOf(WorldBuilder.Dto.TileDto(row = 0, column = 0)), tasks = listOf(WorldBuilderMother.visitTask(5 to 5)))
        val worldBuilder =
            worldOf(List(8) { List(8) { "sand" } }, quests = listOf(quest))
                .placeBuilding(buildingId = "fortress", row = 2, column = 2, catalog, isOccupiable)
                .placeBattleUnit(unitId = "rat", playerId = "player-two", row = 0, column = 7, isOccupiable)
                .placeNpc(npcId = "alchemist", row = 7, column = 0, isOccupiable)
                .placeTrees("pine-tree", 4 to 3)
                .pullEvents()
                .second
        // When
        val filled = worldBuilder.fillTrees(row = 1, column = 1)
        // Then
        val takenTiles = setOf(0 to 0, 5 to 5, 2 to 2, 2 to 3, 3 to 2, 3 to 3, 0 to 7, 7 to 0)
        val everyTile = (0..7).flatMap { row -> (0..7).map { column -> row to column } }.toSet()
        filled.tilesOfTrees() shouldBe everyTile - takenTiles
        filled.toDto().trees.filter { tree -> tree.buildingId == "pine-tree" } shouldBe trees("pine-tree", 4 to 3)
    }

    @Test
    fun `FillTrees should announce nothing when no tree fits or the area is full of trees`() {
        // Given
        val strip = worldOf(listOf(List(5) { "sand" }, List(5) { "void" }))
        val full = worldOf(List(5) { List(5) { "sand" } }).fillTrees(row = 0, column = 0).pullEvents().second
        // When
        val (stripEvents, _) = strip.fillTrees(row = 0, column = 2).pullEvents()
        val (fullEvents, same) = full.fillTrees(row = 4, column = 4).pullEvents()
        // Then
        stripEvents.shouldBeEmpty()
        fullEvents.shouldBeEmpty()
        same shouldBe full
    }

    @Test
    fun `FillTrees should be rejected when nothing can stand on the terrain of the area`() {
        // When
        val (events, _) = worldOf(List(3) { List(3) { "void" } }).fillTrees(row = 1, column = 1).pullEvents()
        // Then
        events.shouldContainExactly(OccupantPlaceRejected(row = 1, column = 1, reason = OccupantPlaceRejected.Reason.NOT_OCCUPIABLE, terrainId = "void"))
    }

    @Test
    fun `WorldBuilder should erase the front tree first when trees share the tile erased, and undo bring it back`() {
        // Given
        val worldBuilder = newWorld().placeTrees("woodland-tree", 3 to 3, 3 to 2, 2 to 3).pullEvents().second
        // When
        val (events, erased) = worldBuilder.erase(row = 3, column = 3, catalog).pullEvents()
        val (nextEvents, _) = erased.erase(row = 3, column = 3, catalog).pullEvents()
        // Then
        erased.toDto().trees shouldBe trees("woodland-tree", 2 to 3, 3 to 2)
        events.shouldContainExactly(OccupantErased(occupantId = "woodland-tree-3-3", row = 3, column = 3))
        nextEvents.shouldContainExactly(OccupantErased(occupantId = "woodland-tree-3-2", row = 3, column = 3))
        erased.undo().toDto().trees shouldBe trees("woodland-tree", 2 to 3, 3 to 2, 3 to 3)
    }

    @Test
    fun `WorldBuilder should keep what an npc sells when it is moved`() {
        // Given
        val worldBuilder =
            newWorld()
                .placeNpc(npcId = "alchemist", row = 2, column = 2, isOccupiable)
                .restock(npcId = "alchemist", stock = listOf("mana-potion"))
                .pullEvents()
                .second
        // When
        val moved = worldBuilder.placeNpc(npcId = "alchemist", row = 5, column = 6, isOccupiable)
        // Then
        moved.toDto().npcs.shouldContainExactly(WorldBuilder.Dto.NpcDto(id = "alchemist", row = 5, column = 6, stock = listOf("mana-potion")))
    }

    @Test
    fun `WorldBuilder should erase the building standing on any of its tiles, and undo bring it back`() {
        // Given
        val worldBuilder = newWorld().placeBuilding(buildingId = "fortress", row = 2, column = 2, catalog, isOccupiable).pullEvents().second
        // When
        val (events, erased) = worldBuilder.erase(row = 3, column = 3, catalog).pullEvents()
        // Then
        erased.toDto().buildings.shouldBeEmpty()
        events.shouldContainExactly(OccupantErased(occupantId = "fortress-1", row = 3, column = 3))
        erased
            .undo()
            .toDto()
            .buildings
            .shouldContainExactly(WorldBuilder.Dto.BuildingDto(id = "fortress-1", buildingId = "fortress", row = 2, column = 2))
    }

    @Test
    fun `WorldBuilder should announce nothing when the erased tile is vacant`() {
        // When
        val (events, _) = newWorld().erase(row = 3, column = 3, catalog).pullEvents()
        // Then
        events.shouldBeEmpty()
    }

    @Test
    fun `WorldBuilder should change what a placed npc sells when it is restocked`() {
        // Given
        val worldBuilder = newWorld().placeNpc(npcId = "alchemist", row = 2, column = 2, isOccupiable).pullEvents().second
        // When
        val (events, restocked) = worldBuilder.restock(npcId = "alchemist", stock = listOf("mana-potion", "health-potion")).pullEvents()
        // Then
        restocked
            .toDto()
            .npcs
            .single()
            .stock shouldBe listOf("mana-potion", "health-potion")
        events.shouldContainExactly(NpcRestocked(npcId = "alchemist", stock = listOf("mana-potion", "health-potion")))
    }

    @Test
    fun `WorldBuilder should reject painting a terrain nothing can stand on under a battle unit`() {
        // Given
        val worldBuilder =
            newWorld()
                .placeBattleUnit(unitId = "knight", playerId = "player-one", row = 2, column = 2, isOccupiable)
                .selectTerrain("void")
                .pullEvents()
                .second
        // When
        val (events, rejected) = worldBuilder.paint(row = 2, column = 2, isOccupiable).pullEvents()
        // Then
        rejected.toDto().tiles[2][2] shouldBe "sand"
        events.shouldContainExactly(OccupiedTilePaintRejected(row = 2, column = 2, terrainId = "void"))
    }

    @Test
    fun `WorldBuilder should take away what no longer fits when it is resized`() {
        // Given
        val worldBuilder =
            newWorld()
                .placeBattleUnit(unitId = "knight", playerId = "player-one", row = 1, column = 1, isOccupiable)
                .placeNpc(npcId = "alchemist", row = 5, column = 5, isOccupiable)
                .placeBuilding(buildingId = "fortress", row = 2, column = 2, catalog, isOccupiable)
                .placeDecoration(decorationId = "grass-tufts", row = 2, column = 2, catalog)
                .placeDecoration(decorationId = "grass-tufts", row = 3, column = 2, catalog)
                .placeDecoration(decorationId = "flowers", row = 2, column = 3, catalog)
                .placeBuilding(buildingId = "woodland-tree", row = 0, column = 2, catalog, isOccupiable)
                .placeBuilding(buildingId = "woodland-tree", row = 5, column = 2, catalog, isOccupiable)
                .pullEvents()
                .second
        // When
        val resized = worldBuilder.resize(rows = 3, columns = 4).toDto()
        // Then
        resized.battleUnits.map(WorldBuilder.Dto.BattleUnitDto::id).shouldContainExactly("knight-1")
        resized.npcs.shouldBeEmpty()
        resized.buildings.shouldBeEmpty()
        resized.trees shouldBe trees("woodland-tree", 0 to 2)
        resized.decorations.shouldContainExactly(decoration("flowers", 2 to 3), decoration("grass-tufts", 2 to 2))
    }

    @Test
    fun `WorldBuilder should import the buildings, battle units and npcs of a world file`() {
        // Given
        val file =
            WorldBuilderMother.file(
                tiles = List(4) { List(4) { "sand" } },
                buildings = listOf(WorldBuilder.Dto.BuildingDto(id = "fortress-1", buildingId = "fortress", row = 0, column = 0)),
                battleUnits = listOf(WorldBuilder.Dto.BattleUnitDto(id = "hero", unitId = "knight", playerId = "player-one", row = 3, column = 3)),
                npcs = listOf(WorldBuilder.Dto.NpcDto(id = "alchemist", row = 0, column = 3, stock = listOf("mana-potion"))),
            )
        // When
        val imported = newWorld().import(file, currentVersion = World.CURRENT_VERSION, catalog, isKnownTerrain = { true }, isOccupiable).toDto()
        // Then
        imported.buildings shouldBe file.buildings
        imported.battleUnits shouldBe file.battleUnits
        imported.npcs shouldBe file.npcs
    }

    private fun importEvents(file: WorldBuilder.Dto.WorldFileDto): Set<WorldBuilderEvent> =
        newWorld().import(file, currentVersion = World.CURRENT_VERSION, catalog, isKnownTerrain = { true }, isOccupiable).pullEvents().first

    @Test
    fun `WorldBuilder should import the trees of a world file, sharing tiles`() {
        // Given
        val file = WorldBuilderMother.file(tiles = List(4) { List(4) { "sand" } }, trees = trees("woodland-tree", 1 to 1, 0 to 0) + trees("pine-tree", 2 to 2))
        // When
        val imported = newWorld().import(file, currentVersion = World.CURRENT_VERSION, catalog, isKnownTerrain = { true }, isOccupiable)
        // Then
        imported.toDto().trees shouldBe trees("woodland-tree", 0 to 0, 1 to 1) + trees("pine-tree", 2 to 2)
        imported.toWorldFile(World.CURRENT_VERSION).trees shouldBe imported.toDto().trees
    }

    @Test
    fun `WorldBuilder should reject the import when a tree is in the buildings or another building is in the trees`() {
        // Given
        val tiles = List(4) { List(4) { "sand" } }
        val treeInBuildings = WorldBuilderMother.file(tiles, buildings = listOf(WorldBuilder.Dto.BuildingDto(id = "tree-1", buildingId = "woodland-tree", row = 0, column = 0)))
        val fortressInTrees = WorldBuilderMother.file(tiles, trees = trees("fortress", 0 to 0))
        // When
        val (treeEvents, fortressEvents) = listOf(treeInBuildings, fortressInTrees).map(::importEvents)
        // Then
        treeEvents.shouldContainExactly(WorldImportRejected(reason = Reason.WRONG_TABLE, occupantId = "woodland-tree"))
        fortressEvents.shouldContainExactly(WorldImportRejected(reason = Reason.WRONG_TABLE, occupantId = "fortress"))
    }

    @Test
    fun `WorldBuilder should reject the import with the tree when it is listed twice or stands on a tile it can not share`() {
        // Given
        val tiles = listOf(listOf("sand", "sand", "sand"), listOf("sand", "sand", "sand"), listOf("void", "sand", "sand"))
        val rat = WorldBuilder.Dto.BattleUnitDto(id = "rat-1", unitId = "rat", playerId = "player-two", row = 2, column = 2)
        val twice = WorldBuilderMother.file(tiles, trees = trees("woodland-tree", 0 to 0, 0 to 0))
        val twoKinds = WorldBuilderMother.file(tiles, trees = trees("woodland-tree", 0 to 0) + trees("pine-tree", 0 to 0))
        val onBattleUnit = WorldBuilderMother.file(tiles, battleUnits = listOf(rat), trees = trees("woodland-tree", 1 to 1))
        val onVoid = WorldBuilderMother.file(tiles, trees = trees("woodland-tree", 1 to 0))
        // When
        val events = listOf(twice, twoKinds, onBattleUnit, onVoid).map { file -> importEvents(file).single() }
        // Then
        events.shouldContainExactly(
            WorldImportRejected(reason = Reason.DUPLICATE_OCCUPANT, occupantId = "woodland-tree-0-0"),
            WorldImportRejected(reason = Reason.MISPLACED_OCCUPANT, occupantId = "pine-tree-0-0"),
            WorldImportRejected(reason = Reason.MISPLACED_OCCUPANT, occupantId = "woodland-tree-1-1"),
            WorldImportRejected(reason = Reason.MISPLACED_OCCUPANT, occupantId = "woodland-tree-1-0"),
        )
    }

    @Test
    fun `Import should reject a world file whose building names no building of the catalog`() {
        // Given
        val file = WorldBuilderMother.file(tiles = List(4) { List(4) { "sand" } }, buildings = listOf(WorldBuilder.Dto.BuildingDto(id = "castle-1", buildingId = "castle", row = 0, column = 0)))
        // When
        val (events, _) = newWorld().import(file, currentVersion = World.CURRENT_VERSION, catalog, isKnownTerrain = { true }, isOccupiable).pullEvents()
        // Then
        events.shouldContainExactly(WorldImportRejected(reason = Reason.UNKNOWN_OCCUPANT, occupantId = "castle"))
    }

    @Test
    fun `WorldBuilder should paint void beside a battle unit when the battle unit's own tile can still be occupied`() {
        // Given
        val worldBuilder =
            voidAt(row = 1, column = 2)
                .placeBattleUnit(unitId = "knight", playerId = "player-one", row = 2, column = 2, isOccupiable)
                .selectTerrain("void")
                .pullEvents()
                .second
        // When
        val (events, painted) = worldBuilder.paint(row = 2, column = 1, isOccupiable).pullEvents()
        // Then
        painted.toDto().tiles[2][1] shouldBe "void"
        events.shouldContainExactly(TilePainted(row = 2, column = 1, terrainId = "void"))
    }

    @Test
    fun `WorldBuilder should import the world with an occupant standing in a corner of void`() {
        // Given
        val file =
            WorldBuilderMother.file(
                tiles = listOf(listOf("void", "void", "void"), listOf("void", "sand", "sand"), listOf("void", "sand", "sand")),
                npcs = listOf(WorldBuilder.Dto.NpcDto(id = "alchemist", row = 1, column = 1, stock = emptyList())),
            )
        // When
        val (events, imported) = newWorld().import(file, currentVersion = World.CURRENT_VERSION, catalog, isKnownTerrain = { true }, isOccupiable).pullEvents()
        // Then
        imported.toDto().npcs.map(WorldBuilder.Dto.NpcDto::id) shouldBe listOf("alchemist")
        events.shouldContainExactly(WorldImported(rows = 3, columns = 3))
    }

    @Test
    fun `WorldBuilder should reject the import with the occupant when two of them stand on one tile`() {
        // Given
        val file =
            WorldBuilderMother.file(
                tiles = List(4) { List(4) { "sand" } },
                buildings = listOf(WorldBuilder.Dto.BuildingDto(id = "fortress-1", buildingId = "fortress", row = 0, column = 0)),
                npcs = listOf(WorldBuilder.Dto.NpcDto(id = "alchemist", row = 1, column = 1, stock = emptyList())),
            )
        // When
        val (events, _) = newWorld().import(file, currentVersion = World.CURRENT_VERSION, catalog, isKnownTerrain = { true }, isOccupiable).pullEvents()
        // Then
        events.shouldContainExactly(WorldImportRejected(reason = Reason.MISPLACED_OCCUPANT, occupantId = "alchemist"))
    }

    @Test
    fun `WorldBuilder should reject the import with the occupant when the world places it twice`() {
        // Given
        val knight = WorldBuilder.Dto.BattleUnitDto(id = "hero", unitId = "knight", playerId = "player-one", row = 0, column = 0)
        val file = WorldBuilderMother.file(tiles = List(4) { List(4) { "sand" } }, battleUnits = listOf(knight, knight.copy(row = 1)))
        // When
        val (events, _) = newWorld().import(file, currentVersion = World.CURRENT_VERSION, catalog, isKnownTerrain = { true }, isOccupiable).pullEvents()
        // Then
        events.shouldContainExactly(WorldImportRejected(reason = Reason.DUPLICATE_OCCUPANT, occupantId = "hero"))
    }

    @Test
    fun `WorldBuilder should add a quest named after its number, with nothing in it yet, when a quest is added`() {
        // When
        val (events, added) = newWorld().addQuest(WorldBuilder.Dto.QuestTypeDto.SIDE).pullEvents()
        // Then
        val quest = added.toDto().quests.single()
        (quest.id to quest.type) shouldBe ("quest-1" to WorldBuilder.Dto.QuestTypeDto.SIDE)
        quest.tasks.shouldBeEmpty()
        events.shouldContainExactly(QuestAdded(questId = "quest-1"))
    }

    @Test
    fun `WorldBuilder should reject a second main quest when one is added or edited into one`() {
        // Given
        val worldBuilder =
            newWorld()
                .addQuest(WorldBuilder.Dto.QuestTypeDto.MAIN)
                .addQuest(WorldBuilder.Dto.QuestTypeDto.SIDE)
                .pullEvents()
                .second
        val sideQuest = worldBuilder.toDto().quests.last()
        // When
        val (addEvents, _) = worldBuilder.addQuest(WorldBuilder.Dto.QuestTypeDto.MAIN).pullEvents()
        val (editEvents, edited) = worldBuilder.editQuest(sideQuest.copy(type = WorldBuilder.Dto.QuestTypeDto.MAIN), isOccupiable).pullEvents()
        // Then
        addEvents.shouldContainExactly(QuestRejected(reason = QuestRejected.Reason.MAIN_QUEST_TAKEN))
        editEvents.shouldContainExactly(QuestRejected(reason = QuestRejected.Reason.MAIN_QUEST_TAKEN))
        edited
            .toDto()
            .quests
            .last()
            .type shouldBe WorldBuilder.Dto.QuestTypeDto.SIDE
    }

    @Test
    fun `WorldBuilder should replace the quest, keeping only its tiles in the world, when it is edited`() {
        // Given
        val worldBuilder = newWorld().addQuest(WorldBuilder.Dto.QuestTypeDto.MAIN).pullEvents().second
        val quest = worldBuilder.toDto().quests.single()
        val tiles = listOf(WorldBuilder.Dto.TileDto(row = 2, column = 3), WorldBuilder.Dto.TileDto(row = 20, column = 3))
        // When
        val (events, edited) = worldBuilder.editQuest(quest.copy(name = "The Keep", startTiles = tiles), isOccupiable).pullEvents()
        // Then
        edited
            .toDto()
            .quests
            .single()
            .name shouldBe "The Keep"
        edited
            .toDto()
            .quests
            .single()
            .startTiles
            .shouldContainExactly(WorldBuilder.Dto.TileDto(row = 2, column = 3))
        events.shouldContainExactly(QuestEdited(questId = quest.id))
    }

    private fun worldWithQuestTiles(): WorldBuilder {
        val file =
            WorldBuilderMother.file(
                tiles = List(8) { List(8) { "sand" } },
                quests =
                    listOf(
                        WorldBuilderMother.quest(
                            startTiles = listOf(WorldBuilder.Dto.TileDto(row = 1, column = 1)),
                            tasks = listOf(WorldBuilderMother.defeatTask(), WorldBuilderMother.visitTask(5 to 5)),
                        ),
                    ),
            )
        return newWorld().import(file, currentVersion = World.CURRENT_VERSION, catalog, isKnownTerrain = { true }, isOccupiable).pullEvents().second
    }

    @Test
    fun `WorldBuilder should reject placing a building when it would stand on a tile a quest uses`() {
        // Given
        val worldBuilder = worldWithQuestTiles()
        // When
        val (startEvents, onStart) = worldBuilder.placeBuilding(buildingId = "fortress", row = 0, column = 0, catalog, isOccupiable).pullEvents()
        val (visitEvents, onVisit) = worldBuilder.placeBuilding(buildingId = "fortress", row = 5, column = 5, catalog, isOccupiable).pullEvents()
        // Then
        onStart.toDto().buildings.shouldBeEmpty()
        onVisit.toDto().buildings.shouldBeEmpty()
        startEvents.shouldContainExactly(OccupantPlaceRejected(row = 0, column = 0, reason = OccupantPlaceRejected.Reason.QUEST_TILE))
        visitEvents.shouldContainExactly(OccupantPlaceRejected(row = 5, column = 5, reason = OccupantPlaceRejected.Reason.QUEST_TILE))
    }

    @Test
    fun `WorldBuilder should place a battle unit when its tile is one a quest uses`() {
        // When
        val (events, _) = worldWithQuestTiles().placeBattleUnit(unitId = "rat", playerId = "player-two", row = 5, column = 5, isOccupiable).pullEvents()
        // Then
        events.shouldContainExactly(OccupantPlaced(occupantId = "rat-1", row = 5, column = 5))
    }

    @Test
    fun `WorldBuilder should reject painting or filling a terrain nothing can stand on when a quest uses one of the tiles`() {
        // Given
        val worldBuilder = worldWithQuestTiles().selectTerrain("void").pullEvents().second
        // When
        val (paintEvents, painted) = worldBuilder.paint(row = 1, column = 1, isOccupiable).pullEvents()
        val (fillEvents, filled) = worldBuilder.fill(row = 7, column = 0, isOccupiable).pullEvents()
        // Then
        painted.toDto().tiles[1][1] shouldBe "sand"
        filled.toDto().tiles[7][0] shouldBe "sand"
        paintEvents.shouldContainExactly(QuestTilePaintRejected(row = 1, column = 1, terrainId = "void"))
        fillEvents.shouldContainExactly(QuestTilePaintRejected(row = 7, column = 0, terrainId = "void"))
    }

    @Test
    fun `WorldBuilder should reject the quest edited when a tile it adds holds a building or can not be occupied`() {
        // Given
        val worldBuilder =
            worldWithQuestTiles()
                .placeBuilding(buildingId = "fortress", row = 2, column = 2, catalog, isOccupiable)
                .selectTerrain("void")
                .paint(row = 7, column = 7, isOccupiable)
                .pullEvents()
                .second
        val quest = worldBuilder.toDto().quests.single()
        val onBuilding = quest.copy(startTiles = quest.startTiles + WorldBuilder.Dto.TileDto(row = 3, column = 3))
        val onVoid = quest.copy(tasks = listOf(WorldBuilderMother.visitTask(7 to 7)))
        // When
        val (buildingEvents, unchanged) = worldBuilder.editQuest(onBuilding, isOccupiable).pullEvents()
        val (voidEvents, _) = worldBuilder.editQuest(onVoid, isOccupiable).pullEvents()
        // Then
        unchanged.toDto().quests shouldBe listOf(quest)
        buildingEvents.shouldContainExactly(QuestRejected(reason = QuestRejected.Reason.BLOCKED_TILE))
        voidEvents.shouldContainExactly(QuestRejected(reason = QuestRejected.Reason.BLOCKED_TILE))
    }

    @Test
    fun `WorldBuilder should reject the import with the quest when one of its tiles holds a building, can not be occupied or is out of the world`() {
        // Given
        val fortress = WorldBuilder.Dto.BuildingDto(id = "fortress-1", buildingId = "fortress", row = 0, column = 0)
        val tiles = listOf(listOf("sand", "sand", "void"), listOf("sand", "sand", "sand"), listOf("sand", "sand", "sand"))

        fun file(vararg visited: Pair<Int, Int>) =
            WorldBuilderMother.file(
                tiles = tiles,
                buildings = listOf(fortress),
                quests = listOf(WorldBuilderMother.quest(id = "the-keep", startTiles = listOf(WorldBuilder.Dto.TileDto(row = 2, column = 2)), tasks = listOf(WorldBuilderMother.visitTask(*visited)))),
            )
        val files = listOf(file(1 to 1), file(0 to 2), file(3 to 0))
        // When
        val events = files.map { file -> newWorld().import(file, currentVersion = World.CURRENT_VERSION, catalog, isKnownTerrain = { true }, isOccupiable).pullEvents().first }
        // Then
        events.forEach { importEvents -> importEvents.shouldContainExactly(WorldImportRejected(reason = Reason.BLOCKED_QUEST_TILE, questId = "the-keep")) }
    }

    @Test
    fun `WorldBuilder should take the quest away, and undo bring it back, when it is removed`() {
        // Given
        val worldBuilder = newWorld().addQuest(WorldBuilder.Dto.QuestTypeDto.SIDE).pullEvents().second
        // When
        val (events, removed) = worldBuilder.removeQuest("quest-1").pullEvents()
        // Then
        removed.toDto().quests.shouldBeEmpty()
        events.shouldContainExactly(QuestRemoved(questId = "quest-1"))
        removed
            .undo()
            .toDto()
            .quests
            .map(WorldBuilder.Dto.QuestDto::id)
            .shouldContainExactly("quest-1")
    }

    @Test
    fun `WorldBuilder should remove the tasks naming a battle unit when it is erased, the last of its unit`() {
        // Given
        val worldBuilder =
            newWorld()
                .placeBattleUnit(unitId = "rat", playerId = "player-two", row = 1, column = 1, isOccupiable)
                .placeBattleUnit(unitId = "rat", playerId = "player-two", row = 2, column = 2, isOccupiable)
                .addQuest(WorldBuilder.Dto.QuestTypeDto.MAIN)
                .pullEvents()
                .second
        val quest = worldBuilder.toDto().quests.single()
        val withTasks = worldBuilder.editQuest(quest.copy(tasks = listOf(WorldBuilderMother.defeatTask("rat"), WorldBuilderMother.talkTask())), isOccupiable)
        // When
        val oneErased = withTasks.erase(row = 1, column = 1, catalog)
        val bothErased = oneErased.erase(row = 2, column = 2, catalog)
        // Then
        oneErased
            .toDto()
            .quests
            .single()
            .tasks.size shouldBe 2
        bothErased
            .toDto()
            .quests
            .single()
            .tasks
            .shouldContainExactly(WorldBuilderMother.talkTask())
        bothErased
            .undo()
            .toDto()
            .quests
            .single()
            .tasks.size shouldBe 2
    }

    @Test
    fun `WorldBuilder should remove the talk tasks and the side quests of an npc when it is erased`() {
        // Given
        val worldBuilder =
            newWorld()
                .placeNpc(npcId = "alchemist", row = 1, column = 1, isOccupiable)
                .addQuest(WorldBuilder.Dto.QuestTypeDto.MAIN)
                .addQuest(WorldBuilder.Dto.QuestTypeDto.SIDE)
                .pullEvents()
                .second
        val (mainQuest, sideQuest) = worldBuilder.toDto().quests
        val withQuests =
            worldBuilder
                .editQuest(mainQuest.copy(tasks = listOf(WorldBuilderMother.talkTask("alchemist"), WorldBuilderMother.defeatTask())), isOccupiable)
                .editQuest(sideQuest.copy(questGiverNpcId = "alchemist"), isOccupiable)
        // When
        val erased = withQuests.erase(row = 1, column = 1, catalog).toDto()
        // Then
        erased.quests.map(WorldBuilder.Dto.QuestDto::id).shouldContainExactly(mainQuest.id)
        erased.quests
            .single()
            .tasks
            .shouldContainExactly(WorldBuilderMother.defeatTask())
    }

    @Test
    fun `WorldBuilder should be playable when it has a battle unit of each player and a main quest with start tiles`() {
        // Given
        val file =
            WorldBuilderMother.file(
                tiles = List(4) { List(4) { "sand" } },
                battleUnits =
                    listOf(
                        WorldBuilder.Dto.BattleUnitDto(id = "hero", unitId = "knight", playerId = "player-one", row = 0, column = 0),
                        WorldBuilder.Dto.BattleUnitDto(id = "rat-1", unitId = "rat", playerId = "player-two", row = 3, column = 3),
                    ),
                quests = listOf(WorldBuilderMother.quest()),
            )
        // When
        val imported = newWorld().import(file, currentVersion = World.CURRENT_VERSION, catalog, isKnownTerrain = { true }, isOccupiable)
        // Then
        imported.toDto().unplayableReasons.shouldBeEmpty()
        imported.toDto().quests shouldBe file.quests
    }

    @Test
    fun `WorldBuilder should not be playable when its main quest has no start tiles and a quest has no tasks`() {
        // Given
        val file = WorldBuilderMother.file(tiles = List(4) { List(4) { "sand" } }, quests = listOf(WorldBuilderMother.quest(startTiles = emptyList(), tasks = emptyList())))
        // When
        val imported = newWorld().import(file, currentVersion = World.CURRENT_VERSION, catalog, isKnownTerrain = { true }, isOccupiable)
        // Then
        imported.toDto().unplayableReasons.shouldContainExactly(
            WorldBuilder.Dto.UnplayableReasonDto.NO_HUMAN_BATTLE_UNIT,
            WorldBuilder.Dto.UnplayableReasonDto.NO_CPU_BATTLE_UNIT,
            WorldBuilder.Dto.UnplayableReasonDto.NO_START_TILES,
            WorldBuilder.Dto.UnplayableReasonDto.QUEST_WITHOUT_TASKS,
        )
    }

    @Test
    fun `WorldBuilder should place a decoration on any terrain, under an occupant too`() {
        // Given
        val worldBuilder =
            newWorld()
                .selectTerrain("void")
                .paint(row = 0, column = 0, isOccupiable)
                .placeBattleUnit(unitId = "knight", playerId = "player-one", row = 1, column = 1, isOccupiable)
                .pullEvents()
                .second
        // When
        val (events, decorated) =
            worldBuilder
                .placeDecoration(decorationId = "flowers", row = 1, column = 1, catalog)
                .placeDecoration(decorationId = "flowers", row = 0, column = 0, catalog)
                .pullEvents()
        // Then
        decorated.toDto().decorations.shouldContainExactly(decoration("flowers", 0 to 0, 1 to 1))
        decorated.toDto().battleUnits shouldBe worldBuilder.toDto().battleUnits
        events.shouldContainExactly(DecorationPlaced(decorationId = "flowers", row = 1, column = 1), DecorationPlaced(decorationId = "flowers", row = 0, column = 0))
    }

    @Test
    fun `WorldBuilder should place two different decorations on one tile, and announce nothing when one is placed again`() {
        // Given
        val worldBuilder =
            newWorld()
                .placeDecoration(decorationId = "grass-tufts", row = 2, column = 3, catalog)
                .placeDecoration(decorationId = "flowers", row = 2, column = 3, catalog)
                .pullEvents()
                .second
        // When
        val (events, placedAgain) = worldBuilder.placeDecoration(decorationId = "flowers", row = 2, column = 3, catalog).pullEvents()
        // Then
        placedAgain.toDto().decorations.shouldContainExactly(decoration("flowers", 2 to 3), decoration("grass-tufts", 2 to 3))
        events.shouldBeEmpty()
    }

    @Test
    fun `WorldBuilder should announce nothing when the decoration placed or filled is not in the catalog`() {
        // Given
        val worldBuilder = newWorld()
        // When
        val (events, _) =
            worldBuilder
                .placeDecoration(decorationId = "mushrooms", row = 2, column = 3, catalog)
                .fillDecoration(decorationId = "mushrooms", row = 2, column = 3, catalog)
                .pullEvents()
        // Then
        events.shouldBeEmpty()
    }

    @Test
    fun `WorldBuilder should fail when a decoration is placed or filled out of the world`() {
        // Given
        val worldBuilder = newWorld()
        // When
        val place = { worldBuilder.placeDecoration(decorationId = "flowers", row = 16, column = 0, catalog) }
        val fill = { worldBuilder.fillDecoration(decorationId = "flowers", row = 0, column = -1, catalog) }
        // Then
        shouldThrow<TileNotFound> { place() }
        shouldThrow<TileNotFound> { fill() }
    }

    @Test
    fun `WorldBuilder should place the decoration on the connected area of one terrain, as one edit, when it is filled`() {
        // Given
        val worldBuilder = worldOf("sand sand lava", "lava lava sand").placeDecoration(decorationId = "flowers", row = 0, column = 0, catalog).pullEvents().second
        // When
        val (events, filled) = worldBuilder.fillDecoration(decorationId = "flowers", row = 0, column = 1, catalog).pullEvents()
        val (eventsFilledAgain, _) = filled.fillDecoration(decorationId = "flowers", row = 0, column = 1, catalog).pullEvents()
        // Then
        filled.toDto().decorations.shouldContainExactly(decoration("flowers", 0 to 0, 0 to 1))
        filled
            .undo()
            .toDto()
            .decorations
            .shouldContainExactly(decoration("flowers", 0 to 0))
        events.shouldContainExactly(DecorationFilled(decorationId = "flowers", row = 0, column = 1, tileCount = 1))
        eventsFilledAgain.shouldBeEmpty()
    }

    @Test
    fun `WorldBuilder should keep the decoration when another terrain is painted under it`() {
        // Given
        val worldBuilder = newWorld().placeDecoration(decorationId = "flowers", row = 2, column = 3, catalog)
        // When
        val painted = worldBuilder.selectTerrain("water").paint(row = 2, column = 3, isOccupiable)
        val filled = painted.selectTerrain("lava").fill(row = 0, column = 0, isOccupiable)
        // Then
        painted.toDto().decorations.shouldContainExactly(decoration("flowers", 2 to 3))
        filled.toDto().decorations.shouldContainExactly(decoration("flowers", 2 to 3))
    }

    @Test
    fun `WorldBuilder should erase the occupant first, then the decorations from the highest draw order, when a tile is erased again and again`() {
        // Given
        val worldBuilder =
            newWorld()
                .placeDecoration(decorationId = "flowers", row = 1, column = 1, catalog)
                .placeDecoration(decorationId = "grass-tufts", row = 1, column = 1, catalog)
                .placeBattleUnit(unitId = "rat", playerId = "player-two", row = 1, column = 1, isOccupiable)
                .pullEvents()
                .second
        // When
        val (events, erased) = (1..4).fold(worldBuilder) { world, _ -> world.erase(row = 1, column = 1, catalog) }.pullEvents()
        // Then
        events.shouldContainExactly(
            OccupantErased(occupantId = "rat-1", row = 1, column = 1),
            DecorationErased(decorationId = "flowers", row = 1, column = 1),
            DecorationErased(decorationId = "grass-tufts", row = 1, column = 1),
        )
        erased.toDto().decorations.shouldBeEmpty()
    }

    @Test
    fun `WorldBuilder should bring the decoration back when undoing its erase`() {
        // Given
        val erased = newWorld().placeDecoration(decorationId = "flowers", row = 1, column = 1, catalog).erase(row = 1, column = 1, catalog)
        // When
        val undone = erased.undo()
        // Then
        undone.toDto().decorations.shouldContainExactly(decoration("flowers", 1 to 1))
        undone
            .redo()
            .toDto()
            .decorations
            .shouldBeEmpty()
    }

    @Test
    fun `WorldBuilder should import the decorations of a world file, the tiles of a decoration listed twice put together`() {
        // Given
        val file =
            WorldBuilderMother.file(
                tiles = List(4) { List(4) { "sand" } },
                decorations = listOf(decoration("grass-tufts", 3 to 1), decoration("flowers", 0 to 0), decoration("grass-tufts", 1 to 2, 3 to 1)),
            )
        // When
        val imported = newWorld().import(file, currentVersion = World.CURRENT_VERSION, catalog, isKnownTerrain = { true }, isOccupiable)
        // Then
        imported.toDto().decorations.shouldContainExactly(decoration("flowers", 0 to 0), decoration("grass-tufts", 1 to 2, 3 to 1))
        imported.toWorldFile(World.CURRENT_VERSION).decorations shouldBe imported.toDto().decorations
    }

    @Test
    fun `WorldBuilder should reject the import with the decoration when the game does not have it`() {
        // Given
        val file = WorldBuilderMother.file(tiles = List(4) { List(4) { "sand" } }, decorations = listOf(decoration("mushrooms", 0 to 0)))
        // When
        val (events, _) = newWorld().import(file, currentVersion = World.CURRENT_VERSION, catalog, isKnownTerrain = { true }, isOccupiable).pullEvents()
        // Then
        events.shouldContainExactly(WorldImportRejected(reason = Reason.UNKNOWN_DECORATION, decorationId = "mushrooms"))
    }

    @Test
    fun `WorldBuilder should reject the import with the decoration when one of its tiles is out of the world`() {
        // Given
        val file = WorldBuilderMother.file(tiles = List(4) { List(4) { "sand" } }, decorations = listOf(decoration("flowers", 0 to 0, 4 to 0)))
        // When
        val (events, _) = newWorld().import(file, currentVersion = World.CURRENT_VERSION, catalog, isKnownTerrain = { true }, isOccupiable).pullEvents()
        // Then
        events.shouldContainExactly(WorldImportRejected(reason = Reason.DECORATION_OUT_OF_WORLD, decorationId = "flowers"))
    }

    @Test
    fun `WorldBuilder should drop the decorations the game no longer has when it is restored`() {
        // Given
        val file = WorldBuilderMother.file(tiles = List(4) { List(4) { "sand" } }, decorations = listOf(decoration("mushrooms", 0 to 0), decoration("flowers", 0 to 1)))
        // When
        val restored = WorldBuilder.restore(file, catalog)
        // Then
        restored.toDto().decorations.shouldContainExactly(decoration("flowers", 0 to 1))
    }
}
