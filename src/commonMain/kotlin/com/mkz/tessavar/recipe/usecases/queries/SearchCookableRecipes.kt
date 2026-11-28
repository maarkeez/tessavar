package com.mkz.tessavar.recipe.usecases.queries

import com.mkz.tessavar.recipe.domain.Recipe
import com.mkz.tessavar.recipe.domain.RecipeRepository
import com.mkz.tessavar.recipe.usecases.services.CookRule

class SearchCookableRecipes(
    private val recipeRepository: RecipeRepository,
    private val cookRule: CookRule,
) {
    operator fun invoke(battleUnitId: String): List<Recipe.Dto> =
        recipeRepository
            .searchAll()
            .filter { recipe -> cookRule.refusal(battleUnitId, recipe) == null }
            .map(Recipe::toDto)
            .sortedBy(Recipe.Dto::dishId)
}
