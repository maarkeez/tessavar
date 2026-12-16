package com.mkz.tessavar.screen.adapters.presentation

import io.kotest.matchers.maps.shouldBeEmpty
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class DecorationPiecesTest {
    @Test
    fun `Of should give no pieces when no tile around has a decoration`() {
        // Given
        val battlefield = battlefield(rows = 4, columns = 4, grassTufts = setOf(TilePosition(3, 3)))
        // When
        val pieces = DecorationPieces.of(battlefield, TilePosition(1, 1))
        // Then
        pieces.shouldBeEmpty()
    }

    @Test
    fun `Of should set the corners of the tiles holding the decoration when some tiles meeting at a corner hold it`() {
        // Given
        val battlefield = battlefield(rows = 5, columns = 6, grassTufts = setOf(TilePosition(2, 3), TilePosition(2, 4)))
        // When
        val pieces = DecorationPieces.of(battlefield, TilePosition(2, 4))
        // Then
        pieces shouldBe
            mapOf(
                Corner.NORTH_WEST to listOf(DecorationPiece("grass-tufts", 12)),
                Corner.NORTH_EAST to listOf(DecorationPiece("grass-tufts", 8)),
                Corner.SOUTH_EAST to listOf(DecorationPiece("grass-tufts", 1)),
                Corner.SOUTH_WEST to listOf(DecorationPiece("grass-tufts", 3)),
            )
    }

    @Test
    fun `Of should give a piece per decoration in draw order when a tile holds two`() {
        // Given
        val battlefield = battlefield(rows = 5, columns = 6, grassTufts = setOf(TilePosition(2, 3), TilePosition(2, 4)), flowers = setOf(TilePosition(2, 4)))
        // When
        val pieces = DecorationPieces.of(battlefield, TilePosition(2, 4))
        // Then
        pieces shouldBe
            mapOf(
                Corner.NORTH_WEST to listOf(DecorationPiece("grass-tufts", 12), DecorationPiece("flowers", 4)),
                Corner.NORTH_EAST to listOf(DecorationPiece("grass-tufts", 8), DecorationPiece("flowers", 8)),
                Corner.SOUTH_EAST to listOf(DecorationPiece("grass-tufts", 1), DecorationPiece("flowers", 1)),
                Corner.SOUTH_WEST to listOf(DecorationPiece("grass-tufts", 3), DecorationPiece("flowers", 2)),
            )
    }

    @Test
    fun `Of should take the nearest tile's decorations when a corner is on the edge of the battlefield`() {
        // Given
        val battlefield = battlefield(rows = 2, columns = 2, grassTufts = setOf(TilePosition(0, 0)))
        // When
        val pieces = DecorationPieces.of(battlefield, TilePosition(0, 0))
        // Then
        pieces shouldBe
            mapOf(
                Corner.NORTH_WEST to listOf(DecorationPiece("grass-tufts", 15)),
                Corner.NORTH_EAST to listOf(DecorationPiece("grass-tufts", 9)),
                Corner.SOUTH_EAST to listOf(DecorationPiece("grass-tufts", 1)),
                Corner.SOUTH_WEST to listOf(DecorationPiece("grass-tufts", 3)),
            )
    }

    @Test
    fun `Lone should give the piece of the tile alone at each corner`() {
        // Given
        val battlefield = battlefield(rows = 3, columns = 3, grassTufts = setOf(TilePosition(1, 1)))
        // When
        val pieces = DecorationPieces.lone("grass-tufts")
        // Then
        pieces shouldBe
            mapOf(
                Corner.NORTH_WEST to listOf(DecorationPiece("grass-tufts", 4)),
                Corner.NORTH_EAST to listOf(DecorationPiece("grass-tufts", 8)),
                Corner.SOUTH_EAST to listOf(DecorationPiece("grass-tufts", 1)),
                Corner.SOUTH_WEST to listOf(DecorationPiece("grass-tufts", 2)),
            )
        pieces shouldBe DecorationPieces.of(battlefield, TilePosition(1, 1))
    }

    private fun battlefield(
        rows: Int,
        columns: Int,
        grassTufts: Set<TilePosition> = emptySet(),
        flowers: Set<TilePosition> = emptySet(),
    ) = BattlefieldTerrain(
        rows = rows,
        columns = columns,
        tiles = (0 until rows).flatMap { row -> (0 until columns).map { column -> TilePosition(row, column) } }.associateWith { BattlefieldTerrain.Tile("grass") },
        drawOrders = mapOf("grass" to 4),
        decorations = listOf(BattlefieldDecoration(id = "flowers", drawOrder = 1, tiles = flowers), BattlefieldDecoration(id = "grass-tufts", drawOrder = 0, tiles = grassTufts)),
    )
}
