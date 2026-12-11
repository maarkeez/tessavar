package com.mkz.tessavar.screen.adapters.presentation

import io.kotest.matchers.shouldBe
import kotlin.test.Test

class TerrainPiecesTest {
    private val drawOrders = mapOf("void" to 0, "water" to 1, "lava" to 2, "sand" to 3, "grass" to 4)

    @Test
    fun `Of should give the full piece of the terrain at every corner when the tile and its neighbours share one terrain`() {
        // Given
        val terrain = terrain("sss", "sss", "sss")
        // When
        val pieces = TerrainPieces.of(terrain, TilePosition(1, 1))
        // Then
        pieces shouldBe TerrainPieces.whole("sand")
    }

    @Test
    fun `Of should draw the higher terrain over the lower one when two terrains meet at a corner`() {
        // Given
        val terrain = terrain("vvv", "vss", "vss")
        // When
        val pieces = TerrainPieces.of(terrain, TilePosition(1, 1))
        // Then
        pieces shouldBe
            mapOf(
                Corner.NORTH_WEST to listOf(TerrainPiece("void", 15), TerrainPiece("sand", 4)),
                Corner.NORTH_EAST to listOf(TerrainPiece("void", 15), TerrainPiece("sand", 12)),
                Corner.SOUTH_EAST to listOf(TerrainPiece("sand", 15)),
                Corner.SOUTH_WEST to listOf(TerrainPiece("void", 15), TerrainPiece("sand", 6)),
            )
    }

    @Test
    fun `Of should give a piece per terrain in draw order when three terrains meet at a corner`() {
        // Given
        val terrain = terrain("vs", "sg")
        // When
        val pieces = TerrainPieces.of(terrain, TilePosition(0, 0))
        // Then
        pieces.getValue(Corner.SOUTH_EAST) shouldBe listOf(TerrainPiece("void", 15), TerrainPiece("sand", 14), TerrainPiece("grass", 4))
    }

    @Test
    fun `Of should take the nearest tile's terrain when a corner is on the edge of the battlefield`() {
        // Given
        val terrain = terrain("vs", "ss")
        // When
        val pieces = TerrainPieces.of(terrain, TilePosition(0, 0))
        // Then
        pieces.getValue(Corner.NORTH_WEST) shouldBe listOf(TerrainPiece("void", 15))
        pieces.getValue(Corner.NORTH_EAST) shouldBe listOf(TerrainPiece("void", 15), TerrainPiece("sand", 6))
        pieces.getValue(Corner.SOUTH_WEST) shouldBe listOf(TerrainPiece("void", 15), TerrainPiece("sand", 12))
    }

    @Test
    fun `Of should throw when a terrain of the battlefield has no draw order`() {
        // Given
        val terrain = terrain("sf")
        // When
        val result = runCatching { TerrainPieces.of(terrain, TilePosition(0, 0)) }
        // Then
        result.exceptionOrNull()?.message shouldBe "Terrain forest has no draw order"
    }

    private fun terrain(vararg rows: String): BattlefieldTerrain {
        val terrainIds = mapOf('v' to "void", 's' to "sand", 'g' to "grass", 'f' to "forest")
        return BattlefieldTerrain(
            rows = rows.size,
            columns = rows.first().length,
            tiles =
                rows
                    .flatMapIndexed { row, letters -> letters.mapIndexed { column, letter -> TilePosition(row, column) to BattlefieldTerrain.Tile(terrainIds.getValue(letter)) } }
                    .toMap(),
            drawOrders = drawOrders,
        )
    }
}
