package com.mkz.tessavar.building.adapters.resources

import com.mkz.tessavar.building.adapters.resources.ResourcesBuildingLoader.BuildingDefinition
import com.mkz.tessavar.shared.adapters.resources.ResourcesBundle
import com.mkz.tessavar.shared.adapters.toml.readTomlFiles
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainAll
import korlibs.image.format.readBitmap
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class BuildingImageResourcesTest {
    @Test
    fun `should find the image of every building of the catalog in the resources, of 32 pixels per tile`() =
        runTest {
            // Given
            val catalog = ResourcesBundle.root["building"].readTomlFiles<BuildingDefinition>()
            // When
            val mismatches =
                catalog.mapNotNull { (buildingId, building) ->
                    val imageFile = ResourcesBundle.root["building/$buildingId.png"]
                    if (!imageFile.exists()) return@mapNotNull "$buildingId: no image"
                    val image = imageFile.readBitmap()
                    val expectedWidth = building.columns * TILE_PIXEL_SIZE
                    val expectedHeight = building.rows * TILE_PIXEL_SIZE
                    if (image.width == expectedWidth && image.height == expectedHeight) return@mapNotNull null
                    "$buildingId: ${image.width}x${image.height} instead of ${expectedWidth}x$expectedHeight"
                }
            // Then
            catalog.keys.shouldContainAll("campfire", "fortress", "woodland-tree")
            mismatches.shouldBeEmpty()
        }

    private companion object {
        const val TILE_PIXEL_SIZE = 32
    }
}
