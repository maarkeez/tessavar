package com.mkz.tessavar.recipe.adapters.events

import com.mkz.tessavar.lootableItem.adapters.storage.InMemoryLootableItemRepository
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.consumableLootableItem
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.ingredientLootableItem
import com.mkz.tessavar.lootableItem.usecases.queries.SearchLootableItemById
import com.mkz.tessavar.recipe.adapters.storage.InMemoryRecipeRepository
import com.mkz.tessavar.recipe.domain.Recipe
import com.mkz.tessavar.recipe.domain.RecipeEvent
import com.mkz.tessavar.recipe.usecases.commands.InitialiseRecipes
import com.mkz.tessavar.recipe.usecases.services.FakeRecipeLoader
import com.mkz.tessavar.shared.adapters.events.InMemoryEventBus
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlin.test.Test

class OnRequestInitialiseRecipesTest {
    private val eventBus = InMemoryEventBus()
    private val lootableItemRepository = InMemoryLootableItemRepository()
    private val recipeRepository = InMemoryRecipeRepository()
    private val onRequestInitialiseRecipes =
        OnRequestInitialiseRecipes(
            InitialiseRecipes(
                FakeRecipeLoader(listOf(Recipe.Dto(dishId = "bat-wing-skewer", ingredients = mapOf("bat-wing" to 2)))),
                recipeRepository,
                SearchLootableItemById(lootableItemRepository),
                eventBus,
            ),
            eventBus,
        )

    @Test
    fun `should initialise the recipes when it is requested`() {
        // Given
        lootableItemRepository.create(ingredientLootableItem(id = "bat-wing"))
        lootableItemRepository.create(consumableLootableItem(id = "bat-wing-skewer"))
        eventBus.publish(RecipeEvent.RequestInitialiseRecipes)
        // When
        eventBus.dispatch()
        // Then
        recipeRepository.searchByDishId("bat-wing-skewer").shouldNotBeNull()
    }
}
