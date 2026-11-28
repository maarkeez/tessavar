package com.mkz.tessavar.recipe.usecases.commands

import com.mkz.tessavar.inventory.domain.InventoryEvent.RequestReplaceStoredItems
import com.mkz.tessavar.party.usecases.queries.SearchParty
import com.mkz.tessavar.recipe.domain.Recipe.Dto.CookRefusalDto
import com.mkz.tessavar.recipe.domain.RecipeError.MissingIngredients
import com.mkz.tessavar.recipe.domain.RecipeError.NotAPartyMember
import com.mkz.tessavar.recipe.domain.RecipeError.NotAtACampfire
import com.mkz.tessavar.recipe.domain.RecipeError.NotExploringTheParty
import com.mkz.tessavar.recipe.domain.RecipeError.RecipeDoesNotExist
import com.mkz.tessavar.recipe.domain.RecipeEvent.DishCooked
import com.mkz.tessavar.recipe.domain.RecipeRepository
import com.mkz.tessavar.recipe.usecases.services.CookRule
import com.mkz.tessavar.shared.domain.EventBus
import com.mkz.tessavar.telemetry.domain.TelemetryEvent.RequestRecordDishCooked

class CookDish(
    private val recipeRepository: RecipeRepository,
    private val searchParty: SearchParty,
    private val cookRule: CookRule,
    private val eventBus: EventBus,
) {
    operator fun invoke(
        battleUnitId: String,
        dishId: String,
    ) {
        val recipe = recipeRepository.searchByDishId(dishId) ?: throw RecipeDoesNotExist()
        if (searchParty()?.battleUnitIds?.contains(battleUnitId) != true) throw NotAPartyMember()
        when (cookRule.refusal(battleUnitId, recipe)) {
            CookRefusalDto.NOT_EXPLORING -> throw NotExploringTheParty()
            CookRefusalDto.NOT_AT_A_CAMPFIRE -> throw NotAtACampfire()
            CookRefusalDto.MISSING_INGREDIENTS -> throw MissingIngredients()
            null -> Unit
        }
        eventBus.publish(RequestReplaceStoredItems(battleUnitId = battleUnitId, lootableItemIdsToUseUp = recipe.lootableItemIdsToUseUp(), lootableItemIdsToStore = listOf(dishId)))
        eventBus.publish(DishCooked(battleUnitId = battleUnitId, dishId = dishId))
        eventBus.publish(RequestRecordDishCooked(lootableItemId = dishId))
    }
}
