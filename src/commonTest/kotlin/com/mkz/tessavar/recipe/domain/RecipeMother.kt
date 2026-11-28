package com.mkz.tessavar.recipe.domain

object RecipeMother {
    fun recipe(
        dishId: String = "bat-wing-skewer",
        ingredients: Map<String, Int> = mapOf("bat-wing" to 2),
    ): Recipe = Recipe.create(Recipe.Dto(dishId = dishId, ingredients = ingredients)).pullEvents().second
}
