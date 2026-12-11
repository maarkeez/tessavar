package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.battlefield.domain.Battlefield
import com.mkz.tessavar.battlefield.domain.BattlefieldMother.battlefield
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class BattlefieldMapperTest {
    @Test
    fun `Terrain should keep the size and the terrain of each tile when the battlefield is mapped`() {
        // Given
        val battlefield = battlefield(rows = 1, columns = 2, tiles = listOf(listOf("sand", "sand"))).toDto()
        // When
        val terrain = BattlefieldMapper.terrain(battlefield, BattlefieldTerrainMother.terrains())
        // Then
        terrain.rows shouldBe 1
        terrain.columns shouldBe 2
        terrain.tiles shouldBe mapOf(TilePosition(0, 0) to BattlefieldTerrain.Tile("sand"), TilePosition(0, 1) to BattlefieldTerrain.Tile("sand"))
    }

    @Test
    fun `Terrain should keep the draw order of each terrain when the battlefield is mapped`() {
        // Given
        val battlefield = battlefield(rows = 1, columns = 2, tiles = listOf(listOf("sand", "sand"))).toDto()
        // When
        val terrain = BattlefieldMapper.terrain(battlefield, BattlefieldTerrainMother.terrains())
        // Then
        terrain.drawOrders shouldBe mapOf("void" to 0, "water" to 1, "lava" to 2, "sand" to 3, "grass" to 4)
    }

    @Test
    fun `Positions should keep the row and the column of each position when they are mapped`() {
        // When
        val positions = BattlefieldMapper.positions(listOf(Battlefield.Dto.PositionDto(2, 3), Battlefield.Dto.PositionDto(0, 1)))
        // Then
        positions shouldBe setOf(TilePosition(2, 3), TilePosition(0, 1))
    }
}
