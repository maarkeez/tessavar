package com.mkz.tessavar.terrain.adapters.resources

import com.mkz.tessavar.terrain.domain.Terrain
import com.mkz.tessavar.terrain.domain.TerrainError.TerrainDrawOrderNotUnique
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import korlibs.io.file.std.MemoryVfsMix
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class ResourcesTerrainLoaderTest {
    @Test
    fun `InitResources should load the terrain definitions when resources are initialized`() =
        runTest {
            // Given
            val terrainRoot =
                MemoryVfsMix(
                    "terrain/sand.toml" to "canBeOccupied = true\ndrawOrder = 3",
                    "terrain/void.toml" to "canBeOccupied = false\ndrawOrder = 0",
                )["terrain"]
            val loader = ResourcesTerrainLoader(terrainRoot = terrainRoot)
            // When
            loader.initResources()
            // Then
            val terrains = loader.loadTerrains()
            terrains.map { it.id }.shouldContainExactlyInAnyOrder("sand", "void")
        }

    @Test
    fun `InitResources should load no terrain definitions when the terrain folder does not exist`() =
        runTest {
            // Given
            val terrainRoot = MemoryVfsMix()
            val loader = ResourcesTerrainLoader(terrainRoot = terrainRoot["terrain"])
            // When
            loader.initResources()
            // Then
            val terrains = loader.loadTerrains()
            terrains.shouldBeEmpty()
        }

    @Test
    fun `LoadTerrains should return the terrain when a definition exists`() =
        runTest {
            // Given
            val terrainRoot = MemoryVfsMix("terrain/sand.toml" to "canBeOccupied = true\ndrawOrder = 3")["terrain"]
            val loader = ResourcesTerrainLoader(terrainRoot = terrainRoot)
            loader.initResources()
            // When
            val terrains = loader.loadTerrains()
            // Then
            terrains.shouldContainExactly(Terrain.Dto(id = "sand", canBeOccupied = true, drawOrder = 3, effectIds = emptyList()))
        }

    @Test
    fun `LoadTerrains should return all the terrains when there are multiple definitions`() =
        runTest {
            // Given
            val terrainRoot =
                MemoryVfsMix(
                    "terrain/sand.toml" to "canBeOccupied = true\ndrawOrder = 3",
                    "terrain/void.toml" to "canBeOccupied = false\ndrawOrder = 0",
                    "terrain/forest.toml" to "canBeOccupied = true\ndrawOrder = 4",
                )["terrain"]
            val loader = ResourcesTerrainLoader(terrainRoot = terrainRoot)
            loader.initResources()
            // When
            val terrains = loader.loadTerrains()
            // Then
            terrains.map { it.id }.shouldContainExactly("forest", "sand", "void")
            terrains.first { it.id == "void" }.canBeOccupied.shouldBeFalse()
            terrains.first { it.id == "forest" }.canBeOccupied.shouldBeTrue()
        }

    @Test
    fun `LoadTerrains should not load a terrain definition when the file is not a toml file`() =
        runTest {
            // Given
            val terrainRoot =
                MemoryVfsMix(
                    "terrain/sand.toml" to "canBeOccupied = true\ndrawOrder = 3",
                    "terrain/void.png" to "png",
                )["terrain"]
            val loader = ResourcesTerrainLoader(terrainRoot = terrainRoot)
            loader.initResources()
            // When
            val terrains = loader.loadTerrains()
            // Then
            terrains.map { it.id }.shouldContainExactly("sand")
        }

    @Test
    fun `Loader should read the effect ids of lava in order`() =
        runTest {
            // Given
            val terrainRoot = MemoryVfsMix("terrain/lava.toml" to "canBeOccupied = true\ndrawOrder = 2\neffectIds = [\"lava-damage\", \"burn\"]")["terrain"]
            val loader = ResourcesTerrainLoader(terrainRoot = terrainRoot)
            loader.initResources()
            // When
            val terrains = loader.loadTerrains()
            // Then
            terrains.first { it.id == "lava" }.effectIds.shouldContainExactly("lava-damage", "burn")
        }

    @Test
    fun `LoadTerrains should load no effect ids when the terrain definition does not contain any`() =
        runTest {
            // Given
            val terrainRoot = MemoryVfsMix("terrain/sand.toml" to "canBeOccupied = true\ndrawOrder = 3")["terrain"]
            val loader = ResourcesTerrainLoader(terrainRoot = terrainRoot)
            loader.initResources()
            // When
            val terrains = loader.loadTerrains()
            // Then
            terrains.first { it.id == "sand" }.effectIds.shouldBeEmpty()
        }

    @Test
    fun `LoadTerrains should load the terrains of the default resources in their draw order`() =
        runTest {
            // Given
            val loader = ResourcesTerrainLoader()
            loader.initResources()
            // When
            val terrains = loader.loadTerrains()
            // Then
            terrains.sortedBy(Terrain.Dto::drawOrder).map(Terrain.Dto::id).shouldContainExactly("void", "water", "lava", "sand", "grass")
        }

    @Test
    fun `LoadTerrains should give each terrain its draw order when it is loaded`() =
        runTest {
            // Given
            val terrainRoot =
                MemoryVfsMix(
                    "terrain/sand.toml" to "canBeOccupied = true\ndrawOrder = 3",
                    "terrain/void.toml" to "canBeOccupied = false\ndrawOrder = 0",
                )["terrain"]
            val loader = ResourcesTerrainLoader(terrainRoot = terrainRoot)
            loader.initResources()
            // When
            val terrains = loader.loadTerrains()
            // Then
            terrains.associate { terrain -> terrain.id to terrain.drawOrder } shouldBe mapOf("sand" to 3, "void" to 0)
        }

    @Test
    fun `LoadTerrains should fail when two terrains share a draw order`() =
        runTest {
            // Given
            val terrainRoot =
                MemoryVfsMix(
                    "terrain/grass.toml" to "canBeOccupied = true\ndrawOrder = 3",
                    "terrain/sand.toml" to "canBeOccupied = true\ndrawOrder = 3",
                    "terrain/void.toml" to "canBeOccupied = false\ndrawOrder = 0",
                )["terrain"]
            val loader = ResourcesTerrainLoader(terrainRoot = terrainRoot)
            loader.initResources()
            // When
            val result = runCatching { loader.loadTerrains() }
            // Then
            val error = result.exceptionOrNull().shouldBeInstanceOf<TerrainDrawOrderNotUnique>()
            error.drawOrder shouldBe 3
            error.terrainIds.shouldContainExactly("grass", "sand")
        }

    @Test
    fun `LoadTerrains should fail when a terrain has no draw order`() =
        runTest {
            // Given
            val terrainRoot = MemoryVfsMix("terrain/sand.toml" to "canBeOccupied = true")["terrain"]
            val loader = ResourcesTerrainLoader(terrainRoot = terrainRoot)
            // When
            val result = runCatching { loader.initResources() }
            // Then
            result.exceptionOrNull().shouldBeInstanceOf<IllegalStateException>()
        }
}
