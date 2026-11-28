package com.mkz.tessavar.recipe.domain

import com.mkz.tessavar.shared.domain.DomainEvent

sealed interface RecipeEvent : DomainEvent {
    object RequestInitialiseRecipes : RecipeEvent

    data class RecipeCreated(
        val dishId: String,
    ) : RecipeEvent

    data class DishCooked(
        val battleUnitId: String,
        val dishId: String,
    ) : RecipeEvent
}
