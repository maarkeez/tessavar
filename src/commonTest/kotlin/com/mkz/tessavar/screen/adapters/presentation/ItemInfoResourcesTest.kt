package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.ability.adapters.resources.ResourcesAbilityLoader
import com.mkz.tessavar.effect.adapters.resources.ResourcesEffectLoader
import com.mkz.tessavar.lootableItem.adapters.resources.ResourcesLootableItemLoader
import com.mkz.tessavar.unit.adapters.resources.ResourcesUnitLoader
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class ItemInfoResourcesTest {
    @Test
    fun `ItemInfoMapper should map every item when it reads the game resources`() =
        runTest {
            // Given
            val lootableItems = ResourcesLootableItemLoader().also { loader -> loader.initResources() }.loadLootableItems()
            val effectsById = ResourcesEffectLoader().also { loader -> loader.initResources() }.loadEffects().associateBy { effect -> effect.id }
            val abilitiesById = ResourcesAbilityLoader().also { loader -> loader.initResources() }.loadAbilities().associateBy { ability -> ability.id }
            val unitsById = ResourcesUnitLoader().also { loader -> loader.initResources() }.loadUnits().associateBy { unit -> unit.id }
            // When
            val failures =
                lootableItems.mapNotNull { lootableItem ->
                    runCatching {
                        ItemInfoMapper.itemInfo(lootableItem, gold = lootableItem.price, reason = null, effectsById::get, abilitiesById::get, unitsById::get)
                    }.exceptionOrNull()?.message
                }
            // Then
            lootableItems.shouldNotBeEmpty()
            withClue("Items the item info can not tell: $failures") { failures.shouldBeEmpty() }
        }
}
