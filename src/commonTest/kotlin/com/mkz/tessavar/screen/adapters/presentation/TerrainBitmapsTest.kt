package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.GameSceneResourcesLoaderMother.loadedResourcesLoader
import com.mkz.tessavar.shared.adapters.presentation.sharedViewsTest
import com.mkz.tessavar.shared.adapters.resources.ResourcesBundle
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs
import korlibs.image.bitmap.Bitmap
import korlibs.image.format.readBitmap
import korlibs.korge.tests.ViewsForTesting
import kotlin.test.Test

class TerrainBitmapsTest : ViewsForTesting() {
    @Test
    fun `Piece should crop the piece of the corners from the terrain sheet`() =
        sharedViewsTest {
            // Given
            val terrainBitmaps = TerrainBitmaps(loadedResourcesLoader())
            val sheet = ResourcesBundle.root["terrain/sand.png"].readBitmap()
            // When
            val piece = terrainBitmaps.piece(terrainId = "sand", corners = 9)
            // Then
            piece.width shouldBe sheet.height
            piece.height shouldBe sheet.height
            matchesPiece(piece, sheet, corners = 9).shouldBeTrue()
        }

    @Test
    fun `Bitmap should return the full piece when a terrain is drawn alone`() =
        sharedViewsTest {
            // Given
            val terrainBitmaps = TerrainBitmaps(loadedResourcesLoader())
            val sheet = ResourcesBundle.root["terrain/void.png"].readBitmap()
            // When
            val bitmap = terrainBitmaps.bitmap(terrainId = "void")
            // Then
            matchesPiece(bitmap, sheet, corners = TerrainPieces.FULL).shouldBeTrue()
        }

    @Test
    fun `Bitmap should throw when the terrain has no sheet`() =
        sharedViewsTest {
            // Given
            val terrainBitmaps = TerrainBitmaps(loadedResourcesLoader())
            // When
            val result = runCatching { terrainBitmaps.bitmap(terrainId = "forest") }
            // Then
            result.exceptionOrNull().shouldBeInstanceOf<IllegalStateException>()
        }

    @Test
    fun `Tile should give the same bitmap when the same pieces are drawn again`() =
        sharedViewsTest {
            // Given
            val terrainBitmaps = TerrainBitmaps(loadedResourcesLoader())
            val pieces = TerrainPieces.whole("grass") + (Corner.NORTH_WEST to listOf(TerrainPiece("sand", 15), TerrainPiece("grass", 4)))
            val tile = terrainBitmaps.tile(pieces)
            // When
            val tileDrawnAgain = terrainBitmaps.tile(pieces.toMap())
            // Then
            tileDrawnAgain shouldBeSameInstanceAs tile
        }

    private fun matchesPiece(
        piece: Bitmap,
        sheet: Bitmap,
        corners: Int,
    ): Boolean {
        val pieceSize = sheet.height
        return (0 until pieceSize).all { y -> (0 until pieceSize).all { x -> piece.getRgba(x, y) == sheet.getRgba(corners * pieceSize + x, y) } }
    }
}
