package com.mkz.tessavar.recipe.domain

sealed class RecipeError(
    message: String,
) : Throwable(message = message) {
    class RecipeDoesNotExist : RecipeError("The recipe does not exist")

    class RecipeLootableItemDoesNotExist : RecipeError("The dish or an ingredient of the recipe is no lootable item")

    class DishNotConsumable : RecipeError("The dish of a recipe must be a consumable")

    class NotAnIngredient : RecipeError("Every ingredient of a recipe must be an ingredient")

    class IngredientCountNotPositive : RecipeError("A recipe must use each of its ingredients at least once")

    class NotAPartyMember : RecipeError("Only a party member can cook")

    class NotExploringTheParty : RecipeError("A dish can only be cooked while the party explores")

    class NotAtACampfire : RecipeError("A dish can only be cooked while the party leader stands next to a campfire")

    class MissingIngredients : RecipeError("The cook does not store the ingredients of the recipe")
}
