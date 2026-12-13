package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.GameSceneResourcesLoaderMother.loadedResourcesLoader
import com.mkz.tessavar.shared.adapters.presentation.sharedViewsTest
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import korlibs.image.bitmap.Bitmap
import korlibs.image.bitmap.Bitmap32
import korlibs.image.color.Colors
import korlibs.image.color.RGBA
import korlibs.image.format.PNG
import korlibs.io.file.std.MemoryVfsMix
import korlibs.korge.tests.ViewsForTesting
import kotlin.test.Test

class TerrainTileViewTest : ViewsForTesting() {
    private val tileSize = BattlefieldView.TILE_SIZE.toDouble()

    @Test
    fun `Display should draw a quarter of each piece at each corner when a tile is displayed`() =
        sharedViewsTest {
            // Given
            val terrainBitmaps = TerrainBitmaps(loadedResourcesLoader())
            val terrainTileView = TerrainTileView(terrainBitmaps)
            val pieces =
                mapOf(
                    Corner.NORTH_WEST to listOf(TerrainPiece("sand", 4)),
                    Corner.NORTH_EAST to listOf(TerrainPiece("water", 12)),
                    Corner.SOUTH_EAST to listOf(TerrainPiece("lava", 15)),
                    Corner.SOUTH_WEST to listOf(TerrainPiece("grass", 6)),
                )
            // When
            terrainTileView.display(pieces)
            // Then
            pieces.forEach { (corner, cornerPieces) ->
                val piece = terrainBitmaps.piece(cornerPieces.single().terrainId, cornerPieces.single().corners)
                quarterPixels(terrainTileView.drawnBitmap(), corner) shouldBe quarterPixels(piece, corner.opposite)
            }
        }

    @Test
    fun `Display should draw the lower piece under the higher one when two terrains meet at a corner`() =
        sharedViewsTest {
            // Given
            val terrainBitmaps = TerrainBitmaps(loadedResourcesLoader())
            val terrainTileView = TerrainTileView(terrainBitmaps)
            val voidPixels = quarterPixels(terrainBitmaps.piece("void", 15), Corner.SOUTH_EAST)
            val sandPixels = quarterPixels(terrainBitmaps.piece("sand", 4), Corner.SOUTH_EAST)
            // When
            terrainTileView.display(TerrainPieces.whole("sand") + (Corner.NORTH_WEST to listOf(TerrainPiece("void", 15), TerrainPiece("sand", 4))))
            // Then
            val drawnPixels = quarterPixels(terrainTileView.drawnBitmap(), Corner.NORTH_WEST)
            drawnPixels shouldBe sandPixels.zip(voidPixels) { sand, void -> if (sand.a == 0) void else sand }
            sandPixels.any { sand -> sand.a == 0 }.shouldBeTrue()
        }

    @Test
    fun `Display should replace the pieces drawn when other pieces are displayed`() =
        sharedViewsTest {
            // Given
            val terrainBitmaps = TerrainBitmaps(loadedResourcesLoader())
            val terrainTileView = TerrainTileView(terrainBitmaps)
            terrainTileView.display(TerrainPieces.whole("sand"))
            // When
            terrainTileView.display(TerrainPieces.whole("lava"))
            // Then
            terrainTileView.drawnBitmap() shouldBe terrainBitmaps.tile(TerrainPieces.whole("lava"))
            terrainTileView.layerCount() shouldBe 1
        }

    @Test
    fun `Display should fill the tile at a whole scale when a terrain is displayed`() =
        sharedViewsTest {
            // Given
            val terrainTileView = TerrainTileView(TerrainBitmaps(loadedResourcesLoader()))
            // When
            terrainTileView.display(TerrainPieces.whole("grass"))
            // Then
            terrainTileView.placement() shouldBe TilePlacement(x = 0.0, y = 0.0, width = tileSize, height = tileSize)
            (tileSize / terrainTileView.drawnBitmap().width) % 1.0 shouldBe 0.0
        }

    @Test
    fun `Display should draw the terrain without smoothing when a terrain is displayed`() =
        sharedViewsTest {
            // Given
            val terrainTileView = TerrainTileView(TerrainBitmaps(loadedResourcesLoader()))
            // When
            terrainTileView.display(TerrainPieces.whole("water"))
            // Then
            terrainTileView.isSmoothed().shouldBeFalse()
        }

    @Test
    fun `Display should draw the decoration with the higher draw order over the other when a tile holds two`() =
        sharedViewsTest {
            // Given
            val resourcesLoader =
                GameSceneResourcesLoader(
                    MemoryVfsMix("terrain/grass.png" to sheet(Colors.GREEN), "decoration/grass-tufts.png" to sheet(Colors.BLUE), "decoration/flowers.png" to sheet(Colors.RED)),
                ).also { loader -> loader.load() }
            val terrainTileView = TerrainTileView(TerrainBitmaps(resourcesLoader))
            val battlefield =
                BattlefieldTerrain(
                    rows = 1,
                    columns = 1,
                    tiles = mapOf(TilePosition(0, 0) to BattlefieldTerrain.Tile("grass")),
                    drawOrders = mapOf("grass" to 4),
                    decorations =
                        listOf(
                            BattlefieldDecoration(id = "flowers", drawOrder = 1, tiles = setOf(TilePosition(0, 0))),
                            BattlefieldDecoration(id = "grass-tufts", drawOrder = 0, tiles = setOf(TilePosition(0, 0))),
                        ),
                )
            // When
            terrainTileView.display(TerrainPieces.of(battlefield, TilePosition(0, 0)), DecorationPieces.of(battlefield, TilePosition(0, 0)))
            // Then
            Corner.entries.flatMap { corner -> quarterPixels(terrainTileView.drawnBitmap(), corner) }.toSet() shouldBe setOf(Colors.RED)
        }

    private fun sheet(colour: RGBA): ByteArray = PNG.encode(Bitmap32(512, 32, colour.premultiplied))

    private fun quarterPixels(
        bitmap: Bitmap,
        corner: Corner,
    ): List<RGBA> {
        val quarterSize = bitmap.width / 2
        return (0 until quarterSize).flatMap { y ->
            (0 until quarterSize).map { x -> bitmap.getRgba(corner.columnOffset * quarterSize + x, corner.rowOffset * quarterSize + y) }
        }
    }
}
