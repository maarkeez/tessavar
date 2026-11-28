package com.mkz.tessavar.recipe.adapters.storage

import com.mkz.tessavar.recipe.domain.RecipeMother.recipe
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class InMemoryRecipeRepositoryTest {
    private val recipeRepository = InMemoryRecipeRepository()

    @Test
    fun `should find a recipe by its dish id when it was created`() {
        // Given
        val skewer = recipe(dishId = "bat-wing-skewer")
        val stew = recipe(dishId = "rat-stew", ingredients = mapOf("rat-meat" to 2))
        recipeRepository.create(skewer)
        recipeRepository.create(stew)
        // Then
        recipeRepository.searchByDishId("rat-stew") shouldBe stew
        recipeRepository.searchByDishId("health-potion").shouldBeNull()
        recipeRepository.searchAll().shouldContainExactlyInAnyOrder(skewer, stew)
    }
}
