package com.mkz.tessavar.worldBuilder.adapters.resources

import com.mkz.tessavar.worldBuilder.domain.WorldBuilder
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class ResourcesCatalogTest {
    @Test
    fun `ResourcesCatalog should list the buildings, telling the trees, the units, the npcs with their unit, the players, the lootable items and the decorations of the game`() =
        runTest {
            // Given
            val catalog = ResourcesCatalog()
            // When
            catalog.initResources()
            // Then
            val loaded = catalog.loadCatalog()
            loaded.buildings.shouldContainExactly(
                WorldBuilder.Dto.CatalogBuildingDto(id = "campfire", rows = 1, columns = 1, tree = false),
                WorldBuilder.Dto.CatalogBuildingDto(id = "fortress", rows = 4, columns = 4, tree = false),
                WorldBuilder.Dto.CatalogBuildingDto(id = "woodland-tree", rows = 2, columns = 2, tree = true),
            )
            loaded.unitIds shouldContain "hero"
            loaded.npcs shouldContain WorldBuilder.Dto.CatalogNpcDto(id = "viking", unitId = "viking-warrior")
            loaded.npcs shouldContain WorldBuilder.Dto.CatalogNpcDto(id = "alchemist", unitId = null)
            loaded.playerIds.shouldContainExactly("player-one", "player-two")
            loaded.lootableItemIds shouldContain "health-potion"
            loaded.decorations.shouldContainExactly(
                WorldBuilder.Dto.CatalogDecorationDto(id = "flowers", drawOrder = 4),
                WorldBuilder.Dto.CatalogDecorationDto(id = "grass-over-sand", drawOrder = 0),
                WorldBuilder.Dto.CatalogDecorationDto(id = "grass-tufts", drawOrder = 3),
                WorldBuilder.Dto.CatalogDecorationDto(id = "sand-over-lava", drawOrder = 2),
                WorldBuilder.Dto.CatalogDecorationDto(id = "sand-over-water", drawOrder = 1),
            )
        }
}
