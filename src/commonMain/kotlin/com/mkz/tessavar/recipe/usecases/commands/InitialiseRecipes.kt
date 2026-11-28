package com.mkz.tessavar.recipe.usecases.commands

import com.mkz.tessavar.lootableItem.domain.LootableItem.Dto.LootTypeDto.TypeDto
import com.mkz.tessavar.lootableItem.usecases.queries.SearchLootableItemById
import com.mkz.tessavar.recipe.domain.Recipe
import com.mkz.tessavar.recipe.domain.RecipeError.DishNotConsumable
import com.mkz.tessavar.recipe.domain.RecipeError.NotAnIngredient
import com.mkz.tessavar.recipe.domain.RecipeError.RecipeLootableItemDoesNotExist
import com.mkz.tessavar.recipe.domain.RecipeEvent
import com.mkz.tessavar.recipe.domain.RecipeRepository
import com.mkz.tessavar.recipe.usecases.services.RecipeLoader
import com.mkz.tessavar.shared.domain.EventBus

class InitialiseRecipes(
    private val recipeLoader: RecipeLoader,
    private val recipeRepository: RecipeRepository,
    private val searchLootableItemById: SearchLootableItemById,
    private val eventBus: EventBus,
) {
    operator fun invoke() {
        val events = mutableSetOf<RecipeEvent>()
        recipeLoader.loadRecipes().forEach { recipeDto ->
            if (recipeRepository.searchByDishId(recipeDto.dishId) != null) return@forEach
            if (typeOf(recipeDto.dishId) != TypeDto.CONSUMABLE) throw DishNotConsumable()
            if (recipeDto.ingredients.keys.any { lootableItemId -> typeOf(lootableItemId) != TypeDto.INGREDIENT }) throw NotAnIngredient()
            val (recipeEvents, recipe) = Recipe.create(recipeDto).pullEvents()
            recipeRepository.create(recipe)
            events += recipeEvents
        }
        eventBus.publish(events)
    }

    private fun typeOf(lootableItemId: String): TypeDto = searchLootableItemById(lootableItemId)?.lootType?.type ?: throw RecipeLootableItemDoesNotExist()
}
