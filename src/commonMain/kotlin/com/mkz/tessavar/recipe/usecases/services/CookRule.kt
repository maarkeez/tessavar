package com.mkz.tessavar.recipe.usecases.services

import com.mkz.tessavar.building.usecases.queries.IsAdjacentToCampfire
import com.mkz.tessavar.inventory.usecases.queries.CanReplaceStoredItems
import com.mkz.tessavar.party.usecases.queries.SearchParty
import com.mkz.tessavar.recipe.domain.Recipe
import com.mkz.tessavar.recipe.domain.Recipe.Dto.CookRefusalDto

class CookRule(
    private val searchParty: SearchParty,
    private val isAdjacentToCampfire: IsAdjacentToCampfire,
    private val canReplaceStoredItems: CanReplaceStoredItems,
) {
    fun refusal(
        battleUnitId: String,
        recipe: Recipe,
    ): CookRefusalDto? {
        val party = searchParty()
        val dishId = recipe.toDto().dishId
        return when {
            party == null || !party.isExploring || battleUnitId !in party.battleUnitIds -> CookRefusalDto.NOT_EXPLORING
            party.leaderBattleUnitId?.let(isAdjacentToCampfire::invoke) != true -> CookRefusalDto.NOT_AT_A_CAMPFIRE
            !canReplaceStoredItems(battleUnitId, recipe.lootableItemIdsToUseUp(), listOf(dishId)) -> CookRefusalDto.MISSING_INGREDIENTS
            else -> null
        }
    }
}
