package com.mkz.tessavar.recipe.usecases.commands

import com.mkz.tessavar.inventory.domain.InventoryEvent.RequestReplaceStoredItems
import com.mkz.tessavar.recipe.domain.RecipeError.MissingIngredients
import com.mkz.tessavar.recipe.domain.RecipeError.NotAPartyMember
import com.mkz.tessavar.recipe.domain.RecipeError.NotAtACampfire
import com.mkz.tessavar.recipe.domain.RecipeError.NotExploringTheParty
import com.mkz.tessavar.recipe.domain.RecipeError.RecipeDoesNotExist
import com.mkz.tessavar.recipe.domain.RecipeEvent.DishCooked
import com.mkz.tessavar.recipe.usecases.services.CookMother
import com.mkz.tessavar.shared.domain.FakeEventBus
import com.mkz.tessavar.shared.domain.shouldHavePublishedEvents
import com.mkz.tessavar.shared.domain.shouldNotHavePublishedEvents
import com.mkz.tessavar.telemetry.domain.TelemetryEvent.RequestRecordDishCooked
import io.kotest.assertions.throwables.shouldThrow
import kotlin.test.Test

class CookDishTest {
    private val cook = CookMother()
    private val eventBus = FakeEventBus()
    private val cookDish = CookDish(cook.recipeRepository, cook.queries.searchParty, cook.cookRule, eventBus)

    @Test
    fun `CookDish should request the replace, then publish dish cooked and request the product event, when the party member can cook`() {
        // Given
        cook.campfireNextToTheLeader()
        cook.store("elf-1", "bat-wing", "bat-wing")
        // When
        cookDish(battleUnitId = "elf-1", dishId = "bat-wing-skewer")
        // Then
        eventBus.shouldHavePublishedEvents(
            RequestReplaceStoredItems(battleUnitId = "elf-1", lootableItemIdsToUseUp = listOf("bat-wing", "bat-wing"), lootableItemIdsToStore = listOf("bat-wing-skewer")),
            DishCooked(battleUnitId = "elf-1", dishId = "bat-wing-skewer"),
            RequestRecordDishCooked(lootableItemId = "bat-wing-skewer"),
        )
    }

    @Test
    fun `CookDish should fail with NotAtACampfire when the leader is not next to a campfire`() {
        // Given
        cook.store("hero-1", "bat-wing", "bat-wing")
        // Then
        shouldThrow<NotAtACampfire> { cookDish(battleUnitId = "hero-1", dishId = "bat-wing-skewer") }
        eventBus.shouldNotHavePublishedEvents()
    }

    @Test
    fun `CookDish should fail with NotExploringTheParty when the party is in a battle`() {
        // Given
        cook.campfireNextToTheLeader()
        cook.store("hero-1", "bat-wing", "bat-wing")
        cook.battle()
        // Then
        shouldThrow<NotExploringTheParty> { cookDish(battleUnitId = "hero-1", dishId = "bat-wing-skewer") }
    }

    @Test
    fun `CookDish should fail with MissingIngredients when the party member stores one bat wing of the two`() {
        // Given
        cook.campfireNextToTheLeader()
        cook.store("hero-1", "bat-wing")
        // Then
        shouldThrow<MissingIngredients> { cookDish(battleUnitId = "hero-1", dishId = "bat-wing-skewer") }
    }

    @Test
    fun `CookDish should fail with NotAPartyMember when the battle unit is not in the party`() {
        // Given
        cook.campfireNextToTheLeader()
        cook.store("rat-1", "bat-wing", "bat-wing")
        // Then
        shouldThrow<NotAPartyMember> { cookDish(battleUnitId = "rat-1", dishId = "bat-wing-skewer") }
    }

    @Test
    fun `CookDish should fail with RecipeDoesNotExist when no recipe cooks the dish`() {
        // Then
        shouldThrow<RecipeDoesNotExist> { cookDish(battleUnitId = "hero-1", dishId = "health-potion") }
    }
}
