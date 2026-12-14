package com.mkz.tessavar.worldBuilder.adapters.resources

import com.mkz.tessavar.shared.adapters.resources.ResourcesBundle
import com.mkz.tessavar.worldBuilder.domain.WorldBuilder
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderMother
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderMother.decoration
import com.mkz.tessavar.worldBuilder.domain.WorldBuilderMother.trees
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class TomlWorldFileCodecTest {
    private val codec = WorldFileCodecMother.codec()

    @Test
    fun `TomlWorldFileCodec should write the campaign exactly as its world file when it is decoded and encoded again`() =
        runTest {
            // Given
            val campaign = ResourcesBundle.root[ResourcesBundle.CAMPAIGN_WORLD_FILE].readString()
            // When
            val encoded = codec.encode(codec.decode(campaign)!!)
            // Then
            encoded shouldBe campaign
        }

    @Test
    fun `TomlWorldFileCodec should read the header, tiles, buildings, battle units, npcs and quests, and keep the other sections as they are written`() {
        // Given
        val text =
            "version = 2\nname = \"The \\\"Sunken\\\" Keep\"\nauthor = \"maarkeez\"\n\n[[npcs]]\nid = \"elf\"\nrow = 0\ncolumn = 0\nstock = [\"hammer\"]\n\n" +
                "[battlefield]\ntiles = [\n    [\"sand\"],\n]\n\n[[notes]]\ntext = \"a\"\n\n[[buildings]]\nid = \"fortress-1\"\nbuildingId = \"fortress\"\nrow = 1\ncolumn = 2\n\n" +
                "[[battleUnits]]\nid = \"rat-1\"\nunitId = \"rat\"\nplayerId = \"player-two\"\nrow = 3\ncolumn = 4\n"
        // When
        val file = codec.decode(text)
        // Then
        file shouldBe
            WorldBuilderMother.file(
                tiles = listOf(listOf("sand")),
                name = "The \"Sunken\" Keep",
                author = "maarkeez",
                keptSections = "[[notes]]\ntext = \"a\"",
                buildings = listOf(WorldBuilder.Dto.BuildingDto(id = "fortress-1", buildingId = "fortress", row = 1, column = 2)),
                battleUnits = listOf(WorldBuilder.Dto.BattleUnitDto(id = "rat-1", unitId = "rat", playerId = "player-two", row = 3, column = 4)),
                npcs = listOf(WorldBuilder.Dto.NpcDto(id = "elf", row = 0, column = 0, stock = listOf("hammer"))),
            )
    }

    @Test
    fun `TomlWorldFileCodec should write the buildings, battle units and npcs after the battlefield, an npc's stock only when it sells something`() {
        // Given
        val file =
            WorldBuilderMother.file(
                tiles = listOf(listOf("sand")),
                name = "Keep",
                author = "maarkeez",
                buildings = listOf(WorldBuilder.Dto.BuildingDto(id = "fortress-1", buildingId = "fortress", row = 1, column = 2)),
                battleUnits = listOf(WorldBuilder.Dto.BattleUnitDto(id = "rat-1", unitId = "rat", playerId = "player-two", row = 3, column = 4)),
                npcs =
                    listOf(
                        WorldBuilder.Dto.NpcDto(id = "elf", row = 0, column = 0, stock = emptyList()),
                        WorldBuilder.Dto.NpcDto(id = "alchemist", row = 5, column = 6, stock = listOf("hammer", "mana-potion")),
                    ),
            )
        // When
        val text = codec.encode(file)
        // Then
        text shouldBe
            "version = 2\nname = \"Keep\"\nauthor = \"maarkeez\"\n\n[battlefield]\ntiles = [\n    [\"sand\"],\n]\n\n" +
            "[[buildings]]\nid = \"fortress-1\"\nbuildingId = \"fortress\"\nrow = 1\ncolumn = 2\n\n" +
            "[[battleUnits]]\nid = \"rat-1\"\nunitId = \"rat\"\nplayerId = \"player-two\"\nrow = 3\ncolumn = 4\n\n" +
            "[[npcs]]\nid = \"elf\"\nrow = 0\ncolumn = 0\n\n" +
            "[[npcs]]\nid = \"alchemist\"\nrow = 5\ncolumn = 6\nstock = [\"hammer\", \"mana-potion\"]\n"
        codec.decode(text) shouldBe file
    }

    @Test
    fun `TomlWorldFileCodec should write and read back the buildingId of every building`() {
        // Given
        val file =
            WorldBuilderMother.file(
                tiles = listOf(listOf("sand", "sand")),
                buildings =
                    listOf(
                        WorldBuilder.Dto.BuildingDto(id = "campfire-1", buildingId = "campfire", row = 0, column = 0),
                        WorldBuilder.Dto.BuildingDto(id = "campfire-2", buildingId = "campfire", row = 0, column = 1),
                    ),
            )
        // When
        val text = codec.encode(file)
        // Then
        text.shouldContain("[[buildings]]\nid = \"campfire-2\"\nbuildingId = \"campfire\"\nrow = 0\ncolumn = 1\n")
        codec.decode(text) shouldBe file
    }

    @Test
    fun `TomlWorldFileCodec should keep only the world version when a building names no buildingId, as in world version 1`() {
        // When
        val file = codec.decode("version = 1\n\n[battlefield]\ntiles = [[\"sand\"]]\n\n[[buildings]]\nid = \"fortress\"\nrow = 0\ncolumn = 0\n")
        // Then
        file!!.version shouldBe 1
        file.tiles.shouldBeEmpty()
    }

    @Test
    fun `TomlWorldFileCodec should read nothing when the file has no world version`() {
        // When
        val file = codec.decode("[battlefield]\ntiles = [[\"sand\"]]\n")
        // Then
        file.shouldBeNull()
    }

    @Test
    fun `TomlWorldFileCodec should write the decorations by id, their tiles sorted with a line per row, and read them back`() {
        // Given
        val file =
            WorldBuilderMother.file(
                tiles = listOf(listOf("sand")),
                buildings = listOf(WorldBuilder.Dto.BuildingDto(id = "campfire-1", buildingId = "campfire", row = 0, column = 0)),
                battleUnits = listOf(WorldBuilder.Dto.BattleUnitDto(id = "rat-1", unitId = "rat", playerId = "player-two", row = 3, column = 4)),
                decorations = listOf(decoration("grass-tufts", 3 to 3, 2 to 4, 2 to 3), decoration("flowers", 10 to 2)),
            )
        // When
        val text = codec.encode(file)
        // Then
        text.shouldContain(
            "column = 0\n\n[[decorations]]\ndecorationId = \"flowers\"\ntiles = [\n    [10, 2],\n]\n\n" +
                "[[decorations]]\ndecorationId = \"grass-tufts\"\ntiles = [\n    [2, 3], [2, 4],\n    [3, 3],\n]\n\n[[battleUnits]]\n",
        )
        val decoded = codec.decode(text)!!
        decoded.decorations shouldBe listOf(decoration("flowers", 10 to 2), decoration("grass-tufts", 2 to 3, 2 to 4, 3 to 3))
        decoded.keptSections shouldBe ""
    }

    @Test
    fun `TomlWorldFileCodec should write the trees by kind, their tiles sorted with a line per row, and read them back`() {
        // Given
        val file =
            WorldBuilderMother.file(
                tiles = listOf(listOf("sand")),
                buildings = listOf(WorldBuilder.Dto.BuildingDto(id = "campfire-1", buildingId = "campfire", row = 0, column = 0)),
                trees = trees("woodland-tree", 2 to 2, 1 to 3, 1 to 1) + trees("pine-tree", 9 to 12),
                decorations = listOf(decoration("flowers", 10 to 2)),
            )
        // When
        val text = codec.encode(file)
        // Then
        text.shouldContain(
            "column = 0\n\n[[trees]]\nbuildingId = \"pine-tree\"\ntiles = [\n    [9, 12],\n]\n\n" +
                "[[trees]]\nbuildingId = \"woodland-tree\"\ntiles = [\n    [1, 1], [1, 3],\n    [2, 2],\n]\n\n[[decorations]]\n",
        )
        val decoded = codec.decode(text)!!
        decoded.trees shouldBe trees("pine-tree", 9 to 12) + trees("woodland-tree", 1 to 1, 1 to 3, 2 to 2)
        decoded.keptSections shouldBe ""
    }

    @Test
    fun `TomlWorldFileCodec should write no table when a decoration has no tiles`() {
        // Given
        val file = WorldBuilderMother.file(tiles = listOf(listOf("sand")), decorations = listOf(decoration("flowers")))
        // When
        val text = codec.encode(file)
        // Then
        text.shouldNotContain("decorations")
    }

    @Test
    fun `TomlWorldFileCodec should read nothing when a tile of a decoration is not a row and a column`() {
        // When
        val file = codec.decode("version = 2\n\n[battlefield]\ntiles = [[\"sand\"]]\n\n[[decorations]]\ndecorationId = \"flowers\"\ntiles = [[0]]\n")
        // Then
        file.shouldBeNull()
    }

    @Test
    fun `TomlWorldFileCodec should read nothing when the tile of a tree is not a row and a column`() {
        // When
        val file = codec.decode("version = 2\n\n[battlefield]\ntiles = [[\"sand\"]]\n\n[[trees]]\nbuildingId = \"woodland-tree\"\ntiles = [[0]]\n")
        // Then
        file.shouldBeNull()
    }
}
