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
        )

    @Test
    fun `ResourcesBuildingLoader should decode its section when given a world file, with the size of each building of the catalog`() =
        runTest {
            // Given
            val loader = ResourcesBuildingLoader(worldFile = files["world/world.toml"], buildingRoot = files["building"])
            // When
            loader.initResources()
            // Then
            loader.loadBuildings().shouldContainExactly(Building.Dto(id = "fortress-1", buildingId = "fortress", row = 17, column = 13, rows = 4, columns = 4, campfire = false))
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
            loader.loadBuildings().shouldContainExactly(Building.Dto(id = "campfire-1", buildingId = "campfire", row = 2, column = 3, rows = 1, columns = 1, campfire = true))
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
}
