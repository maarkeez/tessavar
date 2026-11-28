package com.mkz.tessavar.recipe.adapters.events

import com.mkz.tessavar.recipe.domain.RecipeEvent
import com.mkz.tessavar.recipe.usecases.commands.InitialiseRecipes
import com.mkz.tessavar.shared.domain.EventBus
import com.mkz.tessavar.shared.domain.subscribe

class OnRequestInitialiseRecipes(
    initialiseRecipes: InitialiseRecipes,
    eventBus: EventBus,
) {
    val subscription =
        eventBus.subscribe<RecipeEvent.RequestInitialiseRecipes> {
            initialiseRecipes()
        }
}
