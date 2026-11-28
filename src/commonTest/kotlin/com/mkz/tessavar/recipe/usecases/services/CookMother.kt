package com.mkz.tessavar.recipe.usecases.services

import com.mkz.tessavar.battlefield.domain.BattlefieldMother.battlefield
import com.mkz.tessavar.building.adapters.storage.InMemoryBuildingRepository
import com.mkz.tessavar.building.domain.BuildingMother.building
import com.mkz.tessavar.building.usecases.queries.IsAdjacentToCampfire
import com.mkz.tessavar.inventory.adapters.storage.InMemoryInventoryRepository
import com.mkz.tessavar.inventory.domain.InventoryMother.inventory
import com.mkz.tessavar.inventory.usecases.queries.CanReplaceStoredItems
import com.mkz.tessavar.party.domain.PartyMother.party
import com.mkz.tessavar.recipe.adapters.storage.InMemoryRecipeRepository
import com.mkz.tessavar.recipe.domain.RecipeMother.recipe
import com.mkz.tessavar.shared.usecases.InMemoryQueries

class CookMother {
    val queries = InMemoryQueries()
    val buildingRepository = InMemoryBuildingRepository()
    val inventoryRepository = InMemoryInventoryRepository()
    val recipeRepository = InMemoryRecipeRepository()
    val cookRule = CookRule(queries.searchParty, IsAdjacentToCampfire(buildingRepository, queries.searchPosition), CanReplaceStoredItems(inventoryRepository))

    private val battleUnitIds = listOf("hero-1", "elf-1")

    init {
        queries.partyRepository.save(party(battleUnitIds = battleUnitIds))
        queries.battlefieldRepository.create(battlefield(". . .\n. . .\n. . .").occupy(1, 0, "hero-1").pullEvents().second)
        recipeRepository.create(recipe(dishId = "bat-wing-skewer", ingredients = mapOf("bat-wing" to 2)))
        recipeRepository.create(recipe(dishId = "rat-stew", ingredients = mapOf("rat-meat" to 2)))
    }

    fun campfireNextToTheLeader() = buildingRepository.save(building(id = "campfire-1", buildingId = "campfire", row = 1, column = 1, campfire = true))

    fun battle() = queries.partyRepository.save(party(battleUnitIds = battleUnitIds).interrupt().pullEvents().second)

    fun store(
        battleUnitId: String,
        vararg lootableItemIds: String,
    ) = inventoryRepository.create(inventory(battleUnitId = battleUnitId, storedItems = lootableItemIds.toList()))

    fun storedItems(battleUnitId: String): List<String>? = inventoryRepository.searchByBattleUnitId(battleUnitId)?.toDto()?.storedItems
}
