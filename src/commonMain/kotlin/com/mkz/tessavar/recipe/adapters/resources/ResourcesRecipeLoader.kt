package com.mkz.tessavar.recipe.adapters.resources

import com.mkz.tessavar.recipe.domain.Recipe
import com.mkz.tessavar.recipe.usecases.services.RecipeLoader
import com.mkz.tessavar.shared.adapters.resources.ResourcesBundle
import com.mkz.tessavar.shared.adapters.toml.readTomlFiles
import korlibs.io.file.VfsFile
import kotlinx.serialization.Serializable

class ResourcesRecipeLoader(
    private val recipeRoot: VfsFile = ResourcesBundle.root["recipe"],
) : RecipeLoader {
    private var recipes = emptyList<Recipe.Dto>()

    override suspend fun initResources() {
        recipes = recipeRoot.readTomlFiles<RecipeDefinition>().map { (dishId, definition) -> definition.toDto(dishId) }
    }

    override fun loadRecipes(): List<Recipe.Dto> = recipes

    @Serializable
    data class RecipeDefinition(
        val ingredients: List<IngredientDefinition>,
    ) {
        fun toDto(dishId: String): Recipe.Dto =
            Recipe.Dto(
                dishId = dishId,
                ingredients = ingredients.associate { ingredient -> ingredient.lootableItemId to ingredient.count },
            )
    }

    @Serializable
    data class IngredientDefinition(
        val lootableItemId: String,
        val count: Int,
    )
}
