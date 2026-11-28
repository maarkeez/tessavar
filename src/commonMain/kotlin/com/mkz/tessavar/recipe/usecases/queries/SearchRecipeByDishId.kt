package com.mkz.tessavar.recipe.usecases.queries

import com.mkz.tessavar.recipe.domain.Recipe
import com.mkz.tessavar.recipe.domain.RecipeRepository

class SearchRecipeByDishId(
    private val recipeRepository: RecipeRepository,
) {
    operator fun invoke(dishId: String): Recipe.Dto? = recipeRepository.searchByDishId(dishId)?.toDto()
}
