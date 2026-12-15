package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.GameSceneResourcesLoaderMother.loadedResourcesLoader
import com.mkz.tessavar.screen.adapters.presentation.ItemInfoMother.hammer
import com.mkz.tessavar.screen.adapters.presentation.ItemInfoMother.healthElixir
import com.mkz.tessavar.screen.adapters.presentation.ItemInfoMother.teleportEssence
import com.mkz.tessavar.screen.adapters.presentation.ItemInfoMother.teleportKnown
import com.mkz.tessavar.screen.adapters.presentation.ItemInfoView.ItemInfo
import com.mkz.tessavar.shared.adapters.presentation.HudStyle
import com.mkz.tessavar.shared.adapters.presentation.sharedViewsTest
import io.kotest.assertions.withClue
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.comparables.shouldBeLessThanOrEqualTo
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import korlibs.korge.tests.ViewsForTesting
import kotlin.test.Test

class ItemInfoViewTest : ViewsForTesting() {
    private suspend fun itemInfoView(languageCode: String = "en") = ItemInfoView(HudStyle.CONTENT_WIDTH, loadedResourcesLoader(), MessagesMother.messages(languageCode))

    @Test
    fun `Display should display the name, the type, the gold and the sentences when it is displayed`() =
        sharedViewsTest {
            // Given
            val itemInfoView = itemInfoView()
            // When
            itemInfoView.display(hammer)
            // Then
            itemInfoView.visible.shouldBeTrue()
            itemInfoView.itemName() shouldBe "Hammer"
            itemInfoView.type() shouldBe "Weapon"
            itemInfoView.gold() shouldBe "25 G"
            itemInfoView.sentences().shouldContainExactly("+20 maximum health while equipped.", "+20 maximum mana while equipped.")
            itemInfoView.reason().shouldBeNull()
            itemInfoView.taughtAbilityName().shouldBeNull()
        }

    @Test
    fun `Display should display the item info in Spanish when the language is Spanish`() =
        sharedViewsTest {
            // Given
            val itemInfoView = itemInfoView(languageCode = "es")
            // When
            itemInfoView.display(teleportEssence.copy(reason = teleportKnown))
            // Then
            itemInfoView.type() shouldBe "Consumible"
            itemInfoView.sentences().shouldContainExactly("Enseña Teletransporte.")
            itemInfoView.reason() shouldBe "Maga ya conoce Teletransporte."
        }

    @Test
    fun `Display should display no gold when there is none`() =
        sharedViewsTest {
            // Given
            val itemInfoView = itemInfoView()
            itemInfoView.display(hammer)
            // When
            itemInfoView.display(hammer.copy(gold = null))
            // Then
            itemInfoView.gold().shouldBeNull()
        }

    @Test
    fun `Display should display the type alone when the item is an ingredient`() =
        sharedViewsTest {
            // Given
            val itemInfoView = itemInfoView()
            // When
            itemInfoView.display(ItemInfo("rat-meat", ItemInfo.Type.INGREDIENT, gold = 1, sentences = emptyList()))
            // Then
            itemInfoView.type() shouldBe "Ingredient"
            itemInfoView.sentences().shouldBeEmpty()
        }

    @Test
    fun `Display should display the reason when the ability can not be learned`() =
        sharedViewsTest {
            // Given
            val itemInfoView = itemInfoView()
            // When
            itemInfoView.display(teleportEssence.copy(reason = teleportKnown))
            val abilityKnown = itemInfoView.reason()
            itemInfoView.display(teleportEssence.copy(reason = ItemInfo.Reason.MaximumAbilitiesKnown(unitId = "hero", count = 6)))
            val maximumAbilitiesKnown = itemInfoView.reason()
            // Then
            abilityKnown shouldBe "Mage already knows Teleport."
            maximumAbilitiesKnown shouldBe "Mage already knows 6 abilities."
        }

    @Test
    fun `Display should display the cost and the targeting of the taught ability when there is one`() =
        sharedViewsTest {
            // Given
            val itemInfoView = itemInfoView()
            // When
            itemInfoView.display(teleportEssence)
            // Then
            itemInfoView.taughtAbilityName() shouldBe "Teleport"
            itemInfoView.taughtAbilityCosts().shouldContainExactly("5", "1")
            val abilityInfoView = AbilityInfoView(HudStyle.CONTENT_WIDTH, loadedResourcesLoader(), MessagesMother.messages())
            abilityInfoView.display(ItemInfoMother.teleport)
            itemInfoView.taughtAbilityTargeting() shouldBe abilityInfoView.targeting()
        }

    @Test
    fun `Display should be at most 130 px high when an essence has a reason`() =
        sharedViewsTest {
            // Given
            val itemInfoView = itemInfoView()
            // When
            itemInfoView.display(teleportEssence.copy(reason = teleportKnown))
            // Then
            itemInfoView.infoHeight shouldBeLessThanOrEqualTo ItemInfoView.MAXIMUM_HEIGHT
        }

    @Test
    fun `Display should keep the name clear of the gold when the name is the longest, in English and in Spanish`() =
        sharedViewsTest {
            listOf("en", "es").forEach { languageCode ->
                // Given
                val itemInfoView = itemInfoView(languageCode)
                loadedResourcesLoader().bitmaps("lootableItem").keys.map { name -> name.removeSuffix(".png") }.forEach { lootableItemId ->
                    // When
                    itemInfoView.display(hammer.copy(lootableItemId = lootableItemId, type = ItemInfo.Type.INGREDIENT, gold = 999))
                    // Then
                    withClue("$lootableItemId in $languageCode") {
                        itemInfoView.isNameClearOfGold().shouldBeTrue()
                        itemInfoView.areSentencesClearOfType().shouldBeTrue()
                    }
                }
            }
        }

    @Test
    fun `Click should tell the taught ability, and not the card, when its row is tapped`() =
        sharedViewsTest {
            // Given
            val taps = mutableListOf<String>()
            val itemInfoView = itemInfoView()
            itemInfoView.setOnTapped { taps += "card" }
            itemInfoView.setOnTaughtAbilityTapped { ability -> taps += ability.abilityId }
            addChild(itemInfoView)
            itemInfoView.display(teleportEssence)
            // When
            clickTaughtAbility(itemInfoView)
            // Then
            taps.shouldContainExactly("teleport")
        }

    @Test
    fun `Click should tell the card when it is tapped out of the taught ability`() =
        sharedViewsTest {
            // Given
            val taps = mutableListOf<String>()
            val itemInfoView = itemInfoView()
            itemInfoView.setOnTapped { taps += "card" }
            itemInfoView.setOnTaughtAbilityTapped { ability -> taps += ability.abilityId }
            addChild(itemInfoView)
            itemInfoView.display(teleportEssence)
            // When
            clickItemName(itemInfoView)
            // Then
            taps.shouldContainExactly("card")
        }

    @Test
    fun `Hide should not be visible when it is hidden`() =
        sharedViewsTest {
            // Given
            val itemInfoView = itemInfoView()
            itemInfoView.display(healthElixir)
            // When
            itemInfoView.hide()
            // Then
            itemInfoView.visible.shouldBeFalse()
        }
}
