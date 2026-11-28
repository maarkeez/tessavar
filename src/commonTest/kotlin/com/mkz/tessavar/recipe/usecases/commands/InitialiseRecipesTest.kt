package com.mkz.tessavar.recipe.usecases.commands

import com.mkz.tessavar.lootableItem.adapters.storage.InMemoryLootableItemRepository
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.consumableLootableItem
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.equippableLootableItem
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.ingredientLootableItem
import com.mkz.tessavar.lootableItem.usecases.queries.SearchLootableItemById
import com.mkz.tessavar.recipe.adapters.storage.InMemoryRecipeRepository
import com.mkz.tessavar.recipe.domain.Recipe
import com.mkz.tessavar.recipe.domain.RecipeError.DishNotConsumable
import com.mkz.tessavar.recipe.domain.RecipeError.NotAnIngredient
import com.mkz.tessavar.recipe.domain.RecipeError.RecipeLootableItemDoesNotExist
import com.mkz.tessavar.recipe.domain.RecipeEvent.RecipeCreated
import com.mkz.tessavar.recipe.usecases.services.FakeRecipeLoader
import com.mkz.tessavar.shared.domain.FakeEventBus
import com.mkz.tessavar.shared.domain.shouldHavePublishedEvents
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import kotlin.test.BeforeTest
import kotlin.test.Test

class InitialiseRecipesTest {
    private val lootableItemRepository = InMemoryLootableItemRepository()
    private val recipeRepository = InMemoryRecipeRepository()
    private val eventBus = FakeEventBus()

    private fun initialiseRecipes(vararg recipes: Recipe.Dto) = InitialiseRecipes(FakeRecipeLoader(recipes.toList()), recipeRepository, SearchLootableItemById(lootableItemRepository), eventBus)()

    @BeforeTest
    fun setUp() {
        lootableItemRepository.create(ingredientLootableItem(id = "bat-wing"))
        lootableItemRepository.create(consumableLootableItem(id = "bat-wing-skewer"))
        lootableItemRepository.create(equippableLootableItem(id = "hammer"))
    }

    @Test
    fun `InitialiseRecipes should create every recipe and announce it when its dish is a consumable and its ingredients are ingredients`() {
        // Given
        val skewer = Recipe.Dto(dishId = "bat-wing-skewer", ingredients = mapOf("bat-wing" to 2))
        // When
        initialiseRecipes(skewer)
        // Then
        recipeRepository.searchByDishId("bat-wing-skewer")?.toDto() shouldBe skewer
        eventBus.shouldHavePublishedEvents(RecipeCreated(dishId = "bat-wing-skewer"))
    }

    @Test
    fun `InitialiseRecipes should fail when the dish is not a consumable`() {
        // When
        val initialising = { initialiseRecipes(Recipe.Dto(dishId = "hammer", ingredients = mapOf("bat-wing" to 2))) }
        // Then
        shouldThrow<DishNotConsumable> { initialising() }
    }

    @Test
    fun `InitialiseRecipes should fail when an ingredient is not an ingredient`() {
        // When
        val initialising = { initialiseRecipes(Recipe.Dto(dishId = "bat-wing-skewer", ingredients = mapOf("hammer" to 1))) }
        // Then
        shouldThrow<NotAnIngredient> { initialising() }
    }

    @Test
    fun `InitialiseRecipes should fail when the dish or an ingredient is no lootable item`() {
        // Then
        shouldThrow<RecipeLootableItemDoesNotExist> { initialiseRecipes(Recipe.Dto(dishId = "rat-stew", ingredients = mapOf("bat-wing" to 2))) }
        shouldThrow<RecipeLootableItemDoesNotExist> { initialiseRecipes(Recipe.Dto(dishId = "bat-wing-skewer", ingredients = mapOf("rat-meat" to 2))) }
    }
}
