package com.mkz.tessavar.recipe.usecases.services

import com.mkz.tessavar.recipe.domain.Recipe

interface RecipeLoader {
    suspend fun initResources() {}

    fun loadRecipes(): List<Recipe.Dto>
}
