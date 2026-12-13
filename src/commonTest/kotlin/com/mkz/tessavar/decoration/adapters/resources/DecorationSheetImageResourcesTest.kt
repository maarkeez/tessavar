package com.mkz.tessavar.decoration.adapters.resources

import com.mkz.tessavar.shared.adapters.resources.ResourcesBundle
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import korlibs.image.format.readBitmap
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class DecorationSheetImageResourcesTest {
    @Test
    fun `should find a sheet of 16 decoration pieces of 32x32 pixels for every decoration`() =
        runTest {
            // Given
            val decorationIds =
                ResourcesBundle.root[DECORATION_DIRECTORY]
                    .listNames()
                    .filter { fileName -> fileName.endsWith(".toml") }
                    .map { fileName -> fileName.removeSuffix(".toml") }
            // When
            val mismatches =
                decorationIds.mapNotNull { decorationId ->
                    val sheetFile = ResourcesBundle.root["$DECORATION_DIRECTORY/$decorationId.png"]
                    if (!sheetFile.exists()) return@mapNotNull "$decorationId: no sheet"
                    val sheet = sheetFile.readBitmap()
                    if (sheet.width == SHEET_WIDTH && sheet.height == PIECE_PIXEL_SIZE) return@mapNotNull null
                    "$decorationId: ${sheet.width}x${sheet.height} instead of ${SHEET_WIDTH}x$PIECE_PIXEL_SIZE"
                }
            // Then
            decorationIds.shouldNotBeEmpty()
            mismatches.shouldBeEmpty()
        }

    private companion object {
        const val DECORATION_DIRECTORY = "decoration"
        const val PIECE_PIXEL_SIZE = 32
        const val PIECES_PER_SHEET = 16
        const val SHEET_WIDTH = PIECE_PIXEL_SIZE * PIECES_PER_SHEET
    }
}
