package com.mkz.tessavar.terrain.adapters.resources

import com.mkz.tessavar.shared.adapters.resources.ResourcesBundle
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import korlibs.image.format.readBitmap
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class TerrainSheetImageResourcesTest {
    @Test
    fun `should find a sheet of 16 terrain pieces of 32x32 pixels for every terrain`() =
        runTest {
            // Given
            val terrainIds =
                ResourcesBundle.root[TERRAIN_DIRECTORY]
                    .listNames()
                    .filter { fileName -> fileName.endsWith(".toml") }
                    .map { fileName -> fileName.removeSuffix(".toml") }
            // When
            val mismatches =
                terrainIds.mapNotNull { terrainId ->
                    val sheetFile = ResourcesBundle.root["$TERRAIN_DIRECTORY/$terrainId.png"]
                    if (!sheetFile.exists()) return@mapNotNull "$terrainId: no sheet"
                    val sheet = sheetFile.readBitmap()
                    if (sheet.width == SHEET_WIDTH && sheet.height == PIECE_PIXEL_SIZE) return@mapNotNull null
                    "$terrainId: ${sheet.width}x${sheet.height} instead of ${SHEET_WIDTH}x$PIECE_PIXEL_SIZE"
                }
            // Then
            terrainIds.shouldNotBeEmpty()
            mismatches.shouldBeEmpty()
        }

    private companion object {
        const val TERRAIN_DIRECTORY = "terrain"
        const val PIECE_PIXEL_SIZE = 32
        const val PIECES_PER_SHEET = 16
        const val SHEET_WIDTH = PIECE_PIXEL_SIZE * PIECES_PER_SHEET
    }
}
