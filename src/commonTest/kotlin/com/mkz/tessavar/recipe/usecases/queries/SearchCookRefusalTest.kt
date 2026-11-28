package com.mkz.tessavar.recipe.usecases.queries

import com.mkz.tessavar.recipe.domain.Recipe.Dto.CookRefusalDto
import com.mkz.tessavar.recipe.usecases.services.CookMother
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class SearchCookRefusalTest {
    private val cook = CookMother()
    private val searchCookRefusal = SearchCookRefusal(cook.recipeRepository, cook.cookRule)

    @Test
    fun `SearchCookRefusal should refuse nothing when the party member stores the ingredients with the leader at a campfire`() {
        // Given
        cook.campfireNextToTheLeader()
        cook.store("elf-1", "rat-meat", "rat-meat")
        // Then
        searchCookRefusal(battleUnitId = "elf-1", dishId = "rat-stew").shouldBeNull()
    }

    @Test
    fun `SearchCookRefusal should refuse with NOT_EXPLORING first when the party is in a battle away from a campfire, without the ingredients`() {
        // Given
        cook.battle()
        // Then
        searchCookRefusal(battleUnitId = "elf-1", dishId = "rat-stew") shouldBe CookRefusalDto.NOT_EXPLORING
    }

    @Test
    fun `SearchCookRefusal should refuse with NOT_AT_A_CAMPFIRE before MISSING_INGREDIENTS when the leader is not next to a campfire`() {
        // Then
        searchCookRefusal(battleUnitId = "elf-1", dishId = "rat-stew") shouldBe CookRefusalDto.NOT_AT_A_CAMPFIRE
    }

    @Test
    fun `SearchCookRefusal should refuse with MISSING_INGREDIENTS when the party member stores one rat meat of the two`() {
        // Given
        cook.campfireNextToTheLeader()
        cook.store("elf-1", "rat-meat")
        // Then
        searchCookRefusal(battleUnitId = "elf-1", dishId = "rat-stew") shouldBe CookRefusalDto.MISSING_INGREDIENTS
    }
}
