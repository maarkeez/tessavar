package com.mkz.tessavar.building.adapters.resources

import com.mkz.tessavar.building.domain.Building
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.string.shouldContain
import korlibs.io.file.std.MemoryVfsMix
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class ResourcesBuildingLoaderTest {
    private val files =
        MemoryVfsMix(
            "world/world.toml" to "version = 2\n\n[[buildings]]\nid = \"fortress-1\"\nbuildingId = \"fortress\"\nrow = 17\ncolumn = 13\n",
            "world/unknown.toml" to "[[buildings]]\nid = \"castle-1\"\nbuildingId = \"castle\"\nrow = 1\ncolumn = 1\n",
            "building/fortress.toml" to "rows = 4\ncolumns = 4\n",
            "building/campfire.toml" to "rows = 1\ncolumns = 1\ncampfire = true\n",
            "world/campfire.toml" to "[[buildings]]\nid = \"campfire-1\"\nbuildingId = \"campfire\"\nrow = 2\ncolumn = 3\n",
            "building/woodland-tree.toml" to "rows = 2\ncolumns = 2\ntree = true\n",
            "world/trees.toml" to "[[trees]]\nbuildingId = \"woodland-tree\"\ntiles = [\n    [2, 5], [2, 7],\n    [3, 6],\n]\n",
            "world/treeInBuildings.toml" to "[[buildings]]\nid = \"tree-1\"\nbuildingId = \"woodland-tree\"\nrow = 1\ncolumn = 1\n",
            "world/fortressInTrees.toml" to "[[trees]]\nbuildingId = \"fortress\"\ntiles = [[1, 1]]\n",
            "world/notATile.toml" to "[[trees]]\nbuildingId = \"woodland-tree\"\ntiles = [[1, 1], [2]]\n",
        )

    @Test
    fun `ResourcesBuildingLoader should decode its section when given a world file, with the size of each building of the catalog`() =
        runTest {
            // Given
            val loader = ResourcesBuildingLoader(worldFile = files["world/world.toml"], buildingRoot = files["building"])
            // When
            loader.initResources()
            // Then
            loader.loadBuildings().shouldContainExactly(Building.Dto(id = "fortress-1", buildingId = "fortress", row = 17, column = 13, rows = 4, columns = 4, campfire = false, tree = false))
        }

    @Test
    fun `ResourcesBuildingLoader should read campfire as false when the definition does not say`() =
        runTest {
            // Given
            val loader = ResourcesBuildingLoader(worldFile = files["world/world.toml"], buildingRoot = files["building"])
            // When
            loader.initResources()
            // Then
            loader
                .loadBuildings()
                .single()
                .campfire
                .shouldBeFalse()
        }

    @Test
    fun `ResourcesBuildingLoader should read campfire as true when the definition says so`() =
        runTest {
            // Given
            val loader = ResourcesBuildingLoader(worldFile = files["world/campfire.toml"], buildingRoot = files["building"])
            // When
            loader.initResources()
            // Then
            loader.loadBuildings().shouldContainExactly(Building.Dto(id = "campfire-1", buildingId = "campfire", row = 2, column = 3, rows = 1, columns = 1, campfire = true, tree = false))
        }

    @Test
    fun `ResourcesBuildingLoader should fail with the world file when a building's buildingId is not in the catalog`() =
        runTest {
            // Given
            val loader = ResourcesBuildingLoader(worldFile = files["world/unknown.toml"], buildingRoot = files["building"])
            // When
            val initialisation = suspend { loader.initResources() }
            // Then
            shouldThrow<IllegalStateException> { initialisation() }.message.shouldContain("world/unknown.toml").shouldContain("castle")
        }

    @Test
    fun `ResourcesBuildingLoader should decode the trees of a world file, each named after its kind and its top-left tile`() =
        runTest {
            // Given
            val loader = ResourcesBuildingLoader(worldFile = files["world/trees.toml"], buildingRoot = files["building"])
            // When
            loader.initResources()
            // Then
            val tree = Building.Dto(id = "woodland-tree-2-5", buildingId = "woodland-tree", row = 2, column = 5, rows = 2, columns = 2, campfire = false, tree = true)
            loader.loadBuildings().shouldContainExactly(tree, tree.copy(id = "woodland-tree-2-7", column = 7), tree.copy(id = "woodland-tree-3-6", row = 3, column = 6))
        }

    @Test
    fun `ResourcesBuildingLoader should fail with the world file when a tree is in the buildings or another building is in the trees`() =
        runTest {
            // Given
            val treeInBuildings = ResourcesBuildingLoader(worldFile = files["world/treeInBuildings.toml"], buildingRoot = files["building"])
            val fortressInTrees = ResourcesBuildingLoader(worldFile = files["world/fortressInTrees.toml"], buildingRoot = files["building"])
            // When
            val treeInitialisation = suspend { treeInBuildings.initResources() }
            val fortressInitialisation = suspend { fortressInTrees.initResources() }
            // Then
            shouldThrow<IllegalStateException> { treeInitialisation() }.message.shouldContain("world/treeInBuildings.toml").shouldContain("woodland-tree")
            shouldThrow<IllegalStateException> { fortressInitialisation() }.message.shouldContain("world/fortressInTrees.toml").shouldContain("fortress")
        }

    @Test
    fun `ResourcesBuildingLoader should fail with the world file when the tile of a tree is not a row and a column`() =
        runTest {
            // Given
            val loader = ResourcesBuildingLoader(worldFile = files["world/notATile.toml"], buildingRoot = files["building"])
            // When
            val initialisation = suspend { loader.initResources() }
            // Then
            shouldThrow<IllegalStateException> { initialisation() }.message.shouldContain("world/notATile.toml").shouldContain("[2]")
        }
}
