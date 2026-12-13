package com.mkz.tessavar.decoration.adapters.resources

import com.mkz.tessavar.decoration.domain.Decoration
import com.mkz.tessavar.decoration.domain.Decoration.Dto.TileDto
import com.mkz.tessavar.decoration.domain.DecorationError.DecorationDrawOrderNotUnique
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import korlibs.io.file.std.MemoryVfsMix
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class ResourcesDecorationLoaderTest {
    private val files =
        MemoryVfsMix(
            "world/world.toml" to
                "version = 2\n\n[[decorations]]\ndecorationId = \"flowers\"\ntiles = [[2, 4]]\n\n[[decorations]]\ndecorationId = \"grass-tufts\"\ntiles = [\n    [2, 3], [2, 4],\n    [3, 3],\n]\n",
            "world/bare.toml" to "version = 2\n",
            "world/twice.toml" to "[[decorations]]\ndecorationId = \"flowers\"\ntiles = [[2, 4]]\n\n[[decorations]]\ndecorationId = \"flowers\"\ntiles = [[5, 1]]\n",
            "world/unknown.toml" to "[[decorations]]\ndecorationId = \"mushrooms\"\ntiles = [[1, 1]]\n",
            "world/broken.toml" to "[[decorations]]\ndecorationId = \"flowers\"\ntiles = [[1, 1, 1]]\n",
            "decoration/grass-tufts.toml" to "drawOrder = 0\n",
            "decoration/flowers.toml" to "drawOrder = 1\n",
            "shared/grass-tufts.toml" to "drawOrder = 1\n",
            "shared/flowers.toml" to "drawOrder = 1\n",
        )

    private fun loader(
        worldFile: String,
        decorationRoot: String = "decoration",
    ) = ResourcesDecorationLoader(worldFile = files["world/$worldFile.toml"], decorationRoot = files[decorationRoot])

    @Test
    fun `ResourcesDecorationLoader should decode its section when given a world file, with the draw order of each decoration of the catalog`() =
        runTest {
            // Given
            val loader = loader("world")
            // When
            loader.initResources()
            // Then
            loader.loadDecorations().shouldContainExactly(
                Decoration.Dto(id = "flowers", drawOrder = 1, tiles = listOf(TileDto(2, 4))),
                Decoration.Dto(id = "grass-tufts", drawOrder = 0, tiles = listOf(TileDto(2, 3), TileDto(2, 4), TileDto(3, 3))),
            )
        }

    @Test
    fun `ResourcesDecorationLoader should load nothing when the world file has no decorations`() =
        runTest {
            // Given
            val loader = loader("bare")
            // When
            loader.initResources()
            // Then
            loader.loadDecorations().shouldBeEmpty()
        }

    @Test
    fun `ResourcesDecorationLoader should put the tiles together when a decoration has two tables`() =
        runTest {
            // Given
            val loader = loader("twice")
            // When
            loader.initResources()
            // Then
            loader.loadDecorations().shouldContainExactly(Decoration.Dto(id = "flowers", drawOrder = 1, tiles = listOf(TileDto(2, 4), TileDto(5, 1))))
        }

    @Test
    fun `ResourcesDecorationLoader should fail with the world file when a decorationId is not in the catalog`() =
        runTest {
            // Given
            val loader = loader("unknown")
            // When
            val initialisation = suspend { loader.initResources() }
            // Then
            shouldThrow<IllegalStateException> { initialisation() }.message.shouldContain("world/unknown.toml").shouldContain("mushrooms")
        }

    @Test
    fun `ResourcesDecorationLoader should fail with the world file when a tile is not a row and a column`() =
        runTest {
            // Given
            val loader = loader("broken")
            // When
            val initialisation = suspend { loader.initResources() }
            // Then
            shouldThrow<IllegalStateException> { initialisation() }.message.shouldContain("world/broken.toml").shouldContain("[1, 1, 1]")
        }

    @Test
    fun `ResourcesDecorationLoader should fail when two decorations share a draw order`() =
        runTest {
            // Given
            val loader = loader("world", decorationRoot = "shared")
            // When
            val initialisation = suspend { loader.initResources() }
            // Then
            val error = shouldThrow<DecorationDrawOrderNotUnique> { initialisation() }
            error.drawOrder shouldBe 1
            error.decorationIds.shouldContainExactly("flowers", "grass-tufts")
        }
}
