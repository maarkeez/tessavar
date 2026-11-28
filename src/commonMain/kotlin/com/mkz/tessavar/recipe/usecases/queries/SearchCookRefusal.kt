package com.mkz.tessavar.recipe.usecases.queries

import com.mkz.tessavar.recipe.domain.Recipe.Dto.CookRefusalDto
import com.mkz.tessavar.recipe.domain.RecipeError.RecipeDoesNotExist
import com.mkz.tessavar.recipe.domain.RecipeRepository
import com.mkz.tessavar.recipe.usecases.services.CookRule

class SearchCookRefusal(
    private val recipeRepository: RecipeRepository,
    private val cookRule: CookRule,
) {
    operator fun invoke(
        battleUnitId: String,
        dishId: String,
    ): CookRefusalDto? = cookRule.refusal(battleUnitId, recipeRepository.searchByDishId(dishId) ?: throw RecipeDoesNotExist())
}
