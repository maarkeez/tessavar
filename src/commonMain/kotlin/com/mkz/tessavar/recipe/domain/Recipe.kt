package com.mkz.tessavar.recipe.domain

import com.mkz.tessavar.recipe.domain.RecipeError.IngredientCountNotPositive
import com.mkz.tessavar.recipe.domain.RecipeEvent.RecipeCreated
import kotlin.jvm.JvmInline

@ConsistentCopyVisibility
data class Recipe private constructor(
    private val dishId: DishId,
    private val ingredients: Ingredients,
    private val events: Set<RecipeEvent>,
) {
    companion object {
        fun create(dto: Dto): Recipe =
            Recipe(
                dishId = DishId(dto.dishId),
                ingredients = Ingredients(dto.ingredients),
                events = setOf(RecipeCreated(dishId = dto.dishId)),
            )
    }

    fun pullEvents(): Pair<Set<RecipeEvent>, Recipe> = events to copy(events = emptySet())

    fun lootableItemIdsToUseUp(): List<String> = ingredients.value.flatMap { (lootableItemId, count) -> List(count) { lootableItemId } }

    fun toDto() =
        Dto(
            dishId = dishId.value,
            ingredients = ingredients.value,
        )

    @JvmInline private value class DishId(
        val value: String,
    )

    @JvmInline private value class Ingredients(
        val value: Map<String, Int>,
    ) {
        init {
            if (value.values.any { count -> count < 1 }) throw IngredientCountNotPositive()
        }
    }

    data class Dto(
        val dishId: String,
        val ingredients: Map<String, Int>,
    ) {
        enum class CookRefusalDto {
            NOT_EXPLORING,
            NOT_AT_A_CAMPFIRE,
            MISSING_INGREDIENTS,
        }
    }
}
