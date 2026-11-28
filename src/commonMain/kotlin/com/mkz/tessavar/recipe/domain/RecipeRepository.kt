package com.mkz.tessavar.recipe.domain

interface RecipeRepository {
    fun create(recipe: Recipe)

    fun searchByDishId(dishId: String): Recipe?

    fun searchAll(): List<Recipe>
}
