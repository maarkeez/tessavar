package com.mkz.tessavar.terrain.adapters.resources

import com.mkz.tessavar.terrain.domain.Terrain
import com.mkz.tessavar.terrain.domain.TerrainError.TerrainDrawOrderNotUnique
import com.mkz.tessavar.terrain.domain.TerrainError.TerrainNotFound
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotBeEmpty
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
            terrains.shouldContainExactly(Terrain.Dto(id = "sand", canBeOccupied = true, drawOrder = 3, transitionsTo = setOf("sand"), effectIds = emptyList()))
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
    fun `LoadTerrains should give a transition only to the target terrain when a transition asset exists`() =
        runTest {
            // Given
            val terrainRoot =
                MemoryVfsMix(
                    "terrain/sand.toml" to "canBeOccupied = true\ndrawOrder = 3",
                    "terrain/void.toml" to "canBeOccupied = false\ndrawOrder = 0",
                    "terrain/transitions/sand_to_void.png" to "png",
                )["terrain"]
            val loader = ResourcesTerrainLoader(terrainRoot = terrainRoot)
            loader.initResources()
            // When
            val terrains = loader.loadTerrains()
            // Then
            terrains.first { it.id == "sand" }.transitionsTo.shouldContainExactlyInAnyOrder("sand", "void")
            terrains.first { it.id == "void" }.transitionsTo.shouldContainExactly("void")
        }

    @Test
    fun `LoadTerrains should give a terrain a transition to itself when it is loaded`() =
        runTest {
            // Given
            val terrainRoot = MemoryVfsMix("terrain/sand.toml" to "canBeOccupied = true\ndrawOrder = 3")["terrain"]
            val loader = ResourcesTerrainLoader(terrainRoot = terrainRoot)
            loader.initResources()
            // When
            val terrains = loader.loadTerrains()
            // Then
            terrains.first { it.id == "sand" }.transitionsTo.shouldContain("sand")
        }

    @Test
    fun `LoadTerrains should accumulate the transitions of a terrain when it appears in multiple assets`() =
        runTest {
            // Given
            val terrainRoot =
                MemoryVfsMix(
                    "terrain/sand.toml" to "canBeOccupied = true\ndrawOrder = 3",
                    "terrain/void.toml" to "canBeOccupied = false\ndrawOrder = 0",
                    "terrain/forest.toml" to "canBeOccupied = true\ndrawOrder = 4",
                    "terrain/transitions/sand_to_void.png" to "png",
                    "terrain/transitions/sand_to_forest.png" to "png",
                )["terrain"]
            val loader = ResourcesTerrainLoader(terrainRoot = terrainRoot)
            loader.initResources()
            // When
            val terrains = loader.loadTerrains()
            // Then
            terrains.first { it.id == "sand" }.transitionsTo.shouldContainExactlyInAnyOrder("sand", "void", "forest")
            terrains.first { it.id == "void" }.transitionsTo.shouldContainExactly("void")
        }

    @Test
    fun `LoadTerrains should fail when a transition references a terrain without a definition`() =
        runTest {
            // Given
            val terrainRoot =
                MemoryVfsMix(
                    "terrain/sand.toml" to "canBeOccupied = true\ndrawOrder = 3",
                    "terrain/transitions/sand_to_void.png" to "png",
                )["terrain"]
            val loader = ResourcesTerrainLoader(terrainRoot = terrainRoot)
            loader.initResources()
            // When
            val result = runCatching { loader.loadTerrains() }
            // Then
            result.exceptionOrNull().shouldBeInstanceOf<TerrainNotFound>()
            result.exceptionOrNull().shouldBeInstanceOf<TerrainNotFound>().terrainId shouldBe "void"
        }

    @Test
    fun `LoadTerrains should not return a transition when the asset does not follow the naming convention`() =
        runTest {
            // Given
            val terrainRoot =
                MemoryVfsMix(
                    "terrain/sand.toml" to "canBeOccupied = true\ndrawOrder = 3",
                    "terrain/transitions/sand.png" to "png",
                    "terrain/transitions/sand_to.png" to "png",
                    "terrain/transitions/_to_void.png" to "png",
                    "terrain/transitions/sand_to_void_to_forest.png" to "png",
                    "terrain/transitions/sand_to_void.txt" to "text",
                )["terrain"]
            val loader = ResourcesTerrainLoader(terrainRoot = terrainRoot)
            loader.initResources()
            // When
            val terrains = loader.loadTerrains()
            // Then
            terrains.first { it.id == "sand" }.transitionsTo.shouldContainExactly("sand")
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
    fun `LoadTerrains should only declare valid terrain resources in the default resources`() =
        runTest {
            // Given
            val loader = ResourcesTerrainLoader()
            loader.initResources()
            // When
            val terrains = loader.loadTerrains()
            // Then
            val terrainIds = terrains.map { it.id }.toSet()
            terrainIds.shouldNotBeEmpty()
            terrains.forEach { terrain ->
                terrainIds.shouldContainAll(terrain.transitionsTo)
                terrain.transitionsTo.shouldContain(terrain.id)
            }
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
