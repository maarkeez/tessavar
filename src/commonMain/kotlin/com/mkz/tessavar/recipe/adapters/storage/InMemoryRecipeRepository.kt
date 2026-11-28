package com.mkz.tessavar.recipe.adapters.storage

import com.mkz.tessavar.recipe.domain.Recipe
import com.mkz.tessavar.recipe.domain.RecipeRepository

class InMemoryRecipeRepository : RecipeRepository {
    private val recipes = mutableMapOf<String, Recipe>()

    override fun create(recipe: Recipe) {
        recipes[recipe.toDto().dishId] = recipe
    }

    override fun searchByDishId(dishId: String) = recipes[dishId]

    override fun searchAll(): List<Recipe> = recipes.values.toList()
}
