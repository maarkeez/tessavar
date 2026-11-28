package com.mkz.tessavar.recipe.domain

import com.mkz.tessavar.recipe.domain.RecipeError.IngredientCountNotPositive
import com.mkz.tessavar.recipe.domain.RecipeEvent.RecipeCreated
import com.mkz.tessavar.recipe.domain.RecipeMother.recipe
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeTypeOf
import kotlin.test.Test

class RecipeTest {
    @Test
    fun `Create should create the recipe and announce it when its ingredients are counted at least once`() {
        // Given
        val dto = Recipe.Dto(dishId = "rat-stew", ingredients = mapOf("rat-meat" to 2))
        // When
        val (events, recipe) = Recipe.create(dto).pullEvents()
        // Then
        recipe.toDto() shouldBe dto
        events.shouldContainExactly(RecipeCreated(dishId = "rat-stew"))
    }

    @Test
    fun `Create should fail when an ingredient is counted less than once`() {
        // When
        val result = runCatching { Recipe.create(Recipe.Dto(dishId = "rat-stew", ingredients = mapOf("rat-meat" to 0))) }
        // Then
        result.exceptionOrNull().shouldBeTypeOf<IngredientCountNotPositive>()
    }

    @Test
    fun `LootableItemIdsToUseUp should list each ingredient once per count when the recipe is cooked`() {
        // Given
        val recipe = recipe(ingredients = mapOf("bat-wing" to 2, "rat-meat" to 1))
        // When
        val lootableItemIds = recipe.lootableItemIdsToUseUp()
        // Then
        lootableItemIds.shouldContainExactly("bat-wing", "bat-wing", "rat-meat")
    }
}
