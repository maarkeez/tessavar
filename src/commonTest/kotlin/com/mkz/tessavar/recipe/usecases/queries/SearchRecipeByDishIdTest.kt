package com.mkz.tessavar.recipe.usecases.queries

import com.mkz.tessavar.recipe.domain.Recipe
import com.mkz.tessavar.recipe.usecases.services.CookMother
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class SearchRecipeByDishIdTest {
    private val searchRecipeByDishId = SearchRecipeByDishId(CookMother().recipeRepository)

    @Test
    fun `SearchRecipeByDishId should find the recipe that cooks the dish, or none`() {
        // Then
        searchRecipeByDishId("rat-stew") shouldBe Recipe.Dto(dishId = "rat-stew", ingredients = mapOf("rat-meat" to 2))
        searchRecipeByDishId("health-potion").shouldBeNull()
    }
}
