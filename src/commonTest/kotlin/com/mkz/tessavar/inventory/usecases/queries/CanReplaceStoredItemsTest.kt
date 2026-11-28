package com.mkz.tessavar.inventory.usecases.queries

import com.mkz.tessavar.inventory.adapters.storage.InMemoryInventoryRepository
import com.mkz.tessavar.inventory.domain.InventoryMother
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import kotlin.test.Test

class CanReplaceStoredItemsTest {
    private val inventoryRepository = InMemoryInventoryRepository()
    private val canReplaceStoredItems = CanReplaceStoredItems(inventoryRepository)

    @Test
    fun `should not allow replacing when the battle unit has no inventory`() {
        // When
        val canReplace = canReplaceStoredItems(InventoryMother.battleUnitId(), listOf("bat-wing"), listOf("bat-wing-skewer"))
        // Then
        canReplace.shouldBeFalse()
    }

    @Test
    fun `should allow replacing when every item to use up is stored`() {
        // Given
        val inventory = InventoryMother.inventory(storedItems = listOf("bat-wing", "bat-wing"))
        inventoryRepository.create(inventory)
        // When
        val canReplace = canReplaceStoredItems(inventory.toDto().battleUnitId, listOf("bat-wing", "bat-wing"), listOf("bat-wing-skewer"))
        // Then
        canReplace.shouldBeTrue()
    }

    @Test
    fun `should not allow replacing when an item to use up is not stored as many times as asked`() {
        // Given
        val inventory = InventoryMother.inventory(storedItems = listOf("bat-wing"))
        inventoryRepository.create(inventory)
        // When
        val canReplace = canReplaceStoredItems(inventory.toDto().battleUnitId, listOf("bat-wing", "bat-wing"), listOf("bat-wing-skewer"))
        // Then
        canReplace.shouldBeFalse()
    }
}
