package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.ability.domain.Ability
import com.mkz.tessavar.ability.domain.Ability.Dto.EffectTargetDto.Type.TARGETED_TILE
import com.mkz.tessavar.ability.domain.Ability.Dto.TargetingDto
import com.mkz.tessavar.ability.domain.AbilityMother.ability
import com.mkz.tessavar.ability.domain.AbilityMother.abilityEffect
import com.mkz.tessavar.battleUnit.domain.BattleUnitMother.battleUnit
import com.mkz.tessavar.effect.domain.Effect
import com.mkz.tessavar.effect.domain.EffectMother.healEffect
import com.mkz.tessavar.effect.domain.EffectMother.increaseMaximumHealthEffect
import com.mkz.tessavar.effect.domain.EffectMother.increaseMaximumManaEffect
import com.mkz.tessavar.effect.domain.EffectMother.learnAbilityEffect
import com.mkz.tessavar.effect.domain.EffectMother.restoreManaEffect
import com.mkz.tessavar.effect.domain.EffectMother.teleportEffect
import com.mkz.tessavar.inventory.domain.Inventory.Dto.ConsumeRefusalDto
import com.mkz.tessavar.lootableItem.domain.LootableItem
import com.mkz.tessavar.lootableItem.domain.LootableItem.Dto.LootTypeDto.EquippableDto.EquipmentZoneDto
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.consumable
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.consumableLootableItem
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.equippable
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.equippableLootableItem
import com.mkz.tessavar.lootableItem.domain.LootableItemMother.ingredientLootableItem
import com.mkz.tessavar.screen.adapters.presentation.ItemInfoView.ItemInfo
import com.mkz.tessavar.unit.domain.UnitMother.unit
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlin.test.Test

class ItemInfoMapperTest {
    private val teleport =
        ability(
            id = "teleport",
            manaCost = 5,
            cooldown = 1,
            targeting = TargetingDto.VACANT_TILE_ADJACENT_TO_ANOTHER_BATTLE_UNIT,
            range = 4,
            abilityEffects = listOf(abilityEffect("teleport-effect", TARGETED_TILE)),
        ).toDto()
    private val effects =
        listOf(
            healEffect(id = "heal", healing = 30),
            restoreManaEffect(id = "restore", mana = 10),
            increaseMaximumHealthEffect(id = "maximum-health-20", maximumHealth = 20),
            increaseMaximumManaEffect(id = "maximum-mana-20", maximumMana = 20),
            learnAbilityEffect(id = "learn-teleport", abilityId = "teleport"),
            teleportEffect(id = "teleport-effect"),
        ).map(Effect::toDto).associateBy(Effect.Dto::id)
    private val teleportEssence = consumableLootableItem(id = "teleport-essence", consumable = consumable(effectIds = setOf("learn-teleport"))).toDto()
    private val knight = battleUnit(id = "knight-1", unit = unit(id = "knight", startingAbilities = listOf("sword", "teleport")).toDto()).toDto()

    private fun itemInfo(
        lootableItem: LootableItem.Dto,
        gold: Int? = 12,
        reason: ItemInfo.Reason? = null,
        abilities: List<Ability.Dto> = listOf(teleport),
    ): ItemInfo = ItemInfoMapper.itemInfo(lootableItem, gold, reason, searchEffect = effects::get, searchAbility = abilities.associateBy(Ability.Dto::id)::get, searchUnit = { null })

    @Test
    fun `ItemInfoMapper should give the heal when the consumable heals`() {
        // Given
        val healthElixir = consumableLootableItem(id = "health-elixir", consumable = consumable(effectIds = setOf("heal"))).toDto()
        // When
        val itemInfo = itemInfo(healthElixir)
        // Then
        itemInfo shouldBe ItemInfo("health-elixir", ItemInfo.Type.CONSUMABLE, gold = 12, sentences = listOf(ItemInfo.Sentence.Heal(30)))
    }

    @Test
    fun `ItemInfoMapper should give the mana when the consumable restores mana`() {
        // Given
        val manaPotion = consumableLootableItem(id = "mana-potion", consumable = consumable(effectIds = setOf("restore"))).toDto()
        // When
        val itemInfo = itemInfo(manaPotion)
        // Then
        itemInfo.sentences.shouldContainExactly(ItemInfo.Sentence.RestoreMana(10))
    }

    @Test
    fun `ItemInfoMapper should give one sentence per effect when the equippable has several`() {
        // Given
        val hammer = equippableLootableItem(id = "hammer", equippable = equippable(effectIds = setOf("maximum-health-20", "maximum-mana-20"))).toDto()
        // When
        val itemInfo = itemInfo(hammer)
        // Then
        itemInfo.sentences.shouldContainExactly(ItemInfo.Sentence.IncreaseMaximumHealth(20), ItemInfo.Sentence.IncreaseMaximumMana(20))
    }

    @Test
    fun `ItemInfoMapper should give the equipment zone as the type when the item is an equippable`() {
        // Given
        val items = EquipmentZoneDto.entries.map { zone -> equippableLootableItem(equippable = equippable(effectIds = setOf("maximum-health-20"), equipmentZone = zone)).toDto() }
        // When
        val types = items.map { item -> itemInfo(item).type }
        // Then
        types.shouldContainExactly(ItemInfo.Type.HEAD, ItemInfo.Type.BODY, ItemInfo.Type.ARMS, ItemInfo.Type.LEGS, ItemInfo.Type.WEAPON)
    }

    @Test
    fun `ItemInfoMapper should give no sentence when the item is an ingredient`() {
        // Given
        val ratMeat = ingredientLootableItem(id = "rat-meat").toDto()
        // When
        val itemInfo = itemInfo(ratMeat)
        // Then
        itemInfo.type shouldBe ItemInfo.Type.INGREDIENT
        itemInfo.sentences.shouldBeEmpty()
    }

    @Test
    fun `ItemInfoMapper should give the taught ability when the consumable teaches one`() {
        // Given
        // When
        val itemInfo = itemInfo(teleportEssence)
        // Then
        itemInfo.sentences.shouldContainExactly(ItemInfo.Sentence.LearnAbility("teleport"))
        val taughtAbility = itemInfo.taughtAbility.shouldNotBeNull()
        taughtAbility.abilityId shouldBe "teleport"
        taughtAbility.manaCost shouldBe 5
        taughtAbility.cooldown shouldBe 1
    }

    @Test
    fun `ItemInfoMapper should fail naming the item when an effect has no sentence`() {
        // Given
        val scroll = consumableLootableItem(id = "teleport-scroll", consumable = consumable(effectIds = setOf("teleport-effect"))).toDto()
        // When
        val mapping = { itemInfo(scroll) }
        // Then
        shouldThrow<IllegalStateException> { mapping() }.message.shouldContain("teleport-scroll")
    }

    @Test
    fun `ItemInfoMapper should fail naming the item when the taught ability does not exist`() {
        // Given
        // When
        val mapping = { itemInfo(teleportEssence, abilities = emptyList()) }
        // Then
        shouldThrow<IllegalStateException> { mapping() }.message.shouldContain("teleport-essence")
    }

    @Test
    fun `Reason should name the battle unit and the ability when the ability is known`() {
        // Given
        // When
        val reason = ItemInfoMapper.reason(teleportEssence, ConsumeRefusalDto.ABILITY_KNOWN, knight, effects::get)
        // Then
        reason shouldBe ItemInfo.Reason.AbilityKnown(unitId = "knight", abilityId = "teleport")
    }

    @Test
    fun `Reason should count the abilities when the battle unit knows its maximum`() {
        // Given
        // When
        val reason = ItemInfoMapper.reason(teleportEssence, ConsumeRefusalDto.MAXIMUM_ABILITIES, knight, effects::get)
        // Then
        reason shouldBe ItemInfo.Reason.MaximumAbilitiesKnown(unitId = "knight", count = 2)
    }

    @Test
    fun `Reason should be null when the item is refused for a reason that is not about the ability`() {
        // Given
        val refusals = listOf(null, ConsumeRefusalDto.NOT_STORED, ConsumeRefusalDto.NOT_CONSUMABLE, ConsumeRefusalDto.NOT_A_PARTY_MEMBER)
        // Then
        refusals.forEach { refusal -> ItemInfoMapper.reason(teleportEssence, refusal, knight, effects::get).shouldBeNull() }
    }
}
