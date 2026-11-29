package com.mkz.tessavar.recipe.usecases.queries

import com.mkz.tessavar.recipe.domain.Recipe
import com.mkz.tessavar.recipe.domain.RecipeRepository

class SearchRecipes(
    private val recipeRepository: RecipeRepository,
) {
    operator fun invoke(): List<Recipe.Dto> =
        recipeRepository
            .searchAll()
            .map(Recipe::toDto)
            .sortedBy(Recipe.Dto::dishId)
}
