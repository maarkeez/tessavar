package com.mkz.tessavar.recipe.adapters.presentation

import com.mkz.tessavar.building.adapters.presentation.BuildingApi
import com.mkz.tessavar.inventory.adapters.presentation.InventoryApi
import com.mkz.tessavar.lootableItem.adapters.presentation.LootableItemApi
import com.mkz.tessavar.party.adapters.presentation.PartyApi
import com.mkz.tessavar.recipe.adapters.events.OnRequestInitialiseRecipes
import com.mkz.tessavar.recipe.adapters.storage.InMemoryRecipeRepository
import com.mkz.tessavar.recipe.domain.RecipeRepository
import com.mkz.tessavar.recipe.usecases.commands.CookDish
import com.mkz.tessavar.recipe.usecases.commands.InitialiseRecipes
import com.mkz.tessavar.recipe.usecases.queries.SearchCookRefusal
import com.mkz.tessavar.recipe.usecases.queries.SearchCookableRecipes
import com.mkz.tessavar.recipe.usecases.queries.SearchRecipeByDishId
import com.mkz.tessavar.recipe.usecases.queries.SearchRecipes
import com.mkz.tessavar.recipe.usecases.services.CookRule
import com.mkz.tessavar.recipe.usecases.services.RecipeLoader
import com.mkz.tessavar.shared.domain.EventBus

class RecipeApi(
    lootableItemApi: LootableItemApi,
    inventoryApi: InventoryApi,
    partyApi: PartyApi,
    buildingApi: BuildingApi,
    eventBus: EventBus,
    private val recipeLoader: RecipeLoader,
) {
    private val recipeRepository: RecipeRepository = InMemoryRecipeRepository()

    private val cookRule = CookRule(partyApi.searchParty, buildingApi.isAdjacentToCampfire, inventoryApi.canReplaceStoredItems)

    val initialiseRecipes = InitialiseRecipes(recipeLoader, recipeRepository, lootableItemApi.searchLootableItemById, eventBus)
    val cookDish = CookDish(recipeRepository, partyApi.searchParty, cookRule, eventBus)

    val searchRecipes = SearchRecipes(recipeRepository)
    val searchRecipeByDishId = SearchRecipeByDishId(recipeRepository)
    val searchCookableRecipes = SearchCookableRecipes(recipeRepository, cookRule)
    val searchCookRefusal = SearchCookRefusal(recipeRepository, cookRule)

    private val onRequestInitialiseRecipes = OnRequestInitialiseRecipes(initialiseRecipes, eventBus)

    suspend fun init() {
        recipeLoader.initResources()
    }
}
