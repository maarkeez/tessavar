package com.mkz.tessavar.recipe.usecases.services

import com.mkz.tessavar.recipe.domain.Recipe

class FakeRecipeLoader(
    private val recipes: List<Recipe.Dto> = emptyList(),
) : RecipeLoader {
    override fun loadRecipes(): List<Recipe.Dto> = recipes
}
