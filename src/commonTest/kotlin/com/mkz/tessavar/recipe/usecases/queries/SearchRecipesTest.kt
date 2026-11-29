package com.mkz.tessavar.recipe.usecases.queries

import com.mkz.tessavar.recipe.domain.Recipe
import com.mkz.tessavar.recipe.usecases.services.CookMother
import io.kotest.matchers.collections.shouldContainExactly
import kotlin.test.Test

class SearchRecipesTest {
    private val searchRecipes = SearchRecipes(CookMother().recipeRepository)

    @Test
    fun `SearchRecipes should list every recipe ordered by dish id`() {
        // Then
        searchRecipes() shouldContainExactly
            listOf(
                Recipe.Dto(dishId = "bat-wing-skewer", ingredients = mapOf("bat-wing" to 2)),
                Recipe.Dto(dishId = "rat-stew", ingredients = mapOf("rat-meat" to 2)),
            )
    }
}
