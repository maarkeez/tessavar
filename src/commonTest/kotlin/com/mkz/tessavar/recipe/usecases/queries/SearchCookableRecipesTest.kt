package com.mkz.tessavar.recipe.usecases.queries

import com.mkz.tessavar.recipe.domain.Recipe
import com.mkz.tessavar.recipe.usecases.services.CookMother
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import kotlin.test.Test

class SearchCookableRecipesTest {
    private val cook = CookMother()
    private val searchCookableRecipes = SearchCookableRecipes(cook.recipeRepository, cook.cookRule)

    @Test
    fun `SearchCookableRecipes should list the recipes the party member stores the ingredients of, ordered by dish id`() {
        // Given
        cook.campfireNextToTheLeader()
        cook.store("hero-1", "rat-meat", "bat-wing", "rat-meat", "bat-wing")
        // Then
        searchCookableRecipes("hero-1").map(Recipe.Dto::dishId).shouldContainExactly("bat-wing-skewer", "rat-stew")
    }

    @Test
    fun `SearchCookableRecipes should list nothing when the leader is not next to a campfire`() {
        // Given
        cook.store("hero-1", "rat-meat", "rat-meat")
        // Then
        searchCookableRecipes("hero-1").shouldBeEmpty()
    }
}
