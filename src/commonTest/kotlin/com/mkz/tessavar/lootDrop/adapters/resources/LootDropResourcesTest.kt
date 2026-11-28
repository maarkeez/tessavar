package com.mkz.tessavar.lootDrop.adapters.resources

import com.mkz.tessavar.lootTable.adapters.resources.ResourcesLootTableLoader
import io.kotest.matchers.maps.shouldContainExactly
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class LootDropResourcesTest {
    @Test
    fun `Every bat should drop bat wings and every rat rat meat`() =
        runTest {
            // Given
            val lootDrops = ResourcesLootDropLoader().also { loader -> loader.initResources() }.loadLootDrops()
            val lootTables = ResourcesLootTableLoader().also { loader -> loader.initResources() }.loadLootTables().associateBy { lootTable -> lootTable.id }
            // When
            val ingredients =
                lootDrops
                    .filter { lootDrop -> lootDrop.unitId.endsWith("bat") || lootDrop.unitId == "rat" }
                    .associate { lootDrop ->
                        lootDrop.unitId to
                            lootDrop.lootTableIds
                                .flatMap { lootTableId -> lootTables.getValue(lootTableId).entries }
                                .mapNotNull { entry -> entry.lootableItemId }
                                .filter { lootableItemId -> lootableItemId == "bat-wing" || lootableItemId == "rat-meat" }
                    }
            // Then
            ingredients.shouldContainExactly(
                mapOf(
                    "bat" to listOf("bat-wing"),
                    "fire-bat" to listOf("bat-wing"),
                    "storm-bat" to listOf("bat-wing"),
                    "water-bat" to listOf("bat-wing"),
                    "rat" to listOf("rat-meat"),
                ),
            )
        }
}
