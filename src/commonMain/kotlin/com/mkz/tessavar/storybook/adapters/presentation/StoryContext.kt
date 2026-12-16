package com.mkz.tessavar.storybook.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.AbilityIconView
import com.mkz.tessavar.screen.adapters.presentation.EffectInfoView
import com.mkz.tessavar.screen.adapters.presentation.EffectsView
import com.mkz.tessavar.screen.adapters.presentation.GameSceneResourcesLoader
import com.mkz.tessavar.screen.adapters.presentation.ItemInfoView.ItemInfo
import com.mkz.tessavar.screen.adapters.presentation.Messages
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ValueDto

class StoryContext(
    val resourcesLoader: GameSceneResourcesLoader,
    val messages: Messages,
) {
    interface Delegate {
        fun actionCalled(
            name: String,
            arguments: List<String>,
            setArg: Pair<String, ValueDto>?,
        )
    }

    private companion object {
        const val ITEMS_DIRECTORY = "lootableItem"
        const val UNITS_DIRECTORY = "unit"
        const val NPCS_DIRECTORY = "npc"
        const val EFFECTS_DIRECTORY = "effect"
        const val ABILITIES_DIRECTORY = "ability"
        val SAMPLE_ABILITY_THEMES =
            mapOf(
                "sword" to AbilityIconView.Theme.BLADE,
                "cleave" to AbilityIconView.Theme.BLADE,
                "fireball" to AbilityIconView.Theme.FIRE,
                "fire-punch" to AbilityIconView.Theme.FIRE,
                "splash" to AbilityIconView.Theme.WATER,
                "water-punch" to AbilityIconView.Theme.WATER,
                "thunder" to AbilityIconView.Theme.THUNDER,
                "thunder-punch" to AbilityIconView.Theme.THUNDER,
                "venom-strike" to AbilityIconView.Theme.VENOM,
                "poisoned-sword" to AbilityIconView.Theme.VENOM,
                "mushroom" to AbilityIconView.Theme.VENOM,
                "skull" to AbilityIconView.Theme.VENOM,
                "heal" to AbilityIconView.Theme.HEALING,
                "mending" to AbilityIconView.Theme.HEALING,
                "bat" to AbilityIconView.Theme.ARCANE,
                "bee" to AbilityIconView.Theme.ARCANE,
                "teleport" to AbilityIconView.Theme.ARCANE,
            )
        val SAMPLE_ITEM_INFOS =
            listOf(
                ItemInfo("bat-wing", ItemInfo.Type.INGREDIENT, gold = 1, sentences = emptyList()),
                ItemInfo("bat-wing-skewer", ItemInfo.Type.CONSUMABLE, gold = 6, sentences = listOf(ItemInfo.Sentence.Heal(20))),
                ItemInfo("bee-essence", ItemInfo.Type.CONSUMABLE, gold = 60, sentences = listOf(ItemInfo.Sentence.LearnAbility("bee"))),
                ItemInfo("fire-punch-essence", ItemInfo.Type.CONSUMABLE, gold = 10, sentences = listOf(ItemInfo.Sentence.LearnAbility("fire-punch"))),
                ItemInfo("hammer", ItemInfo.Type.WEAPON, gold = 25, sentences = listOf(ItemInfo.Sentence.IncreaseMaximumHealth(20), ItemInfo.Sentence.IncreaseMaximumMana(20))),
                ItemInfo("health-elixir", ItemInfo.Type.CONSUMABLE, gold = 12, sentences = listOf(ItemInfo.Sentence.Heal(30))),
                ItemInfo("health-potion", ItemInfo.Type.CONSUMABLE, gold = 5, sentences = listOf(ItemInfo.Sentence.Heal(10))),
                ItemInfo("iron-hammer", ItemInfo.Type.WEAPON, gold = 45, sentences = listOf(ItemInfo.Sentence.IncreaseMaximumHealth(40))),
                ItemInfo("mana-elixir", ItemInfo.Type.CONSUMABLE, gold = 12, sentences = listOf(ItemInfo.Sentence.RestoreMana(30))),
                ItemInfo("mana-potion", ItemInfo.Type.CONSUMABLE, gold = 5, sentences = listOf(ItemInfo.Sentence.RestoreMana(10))),
                ItemInfo("rat-meat", ItemInfo.Type.INGREDIENT, gold = 1, sentences = emptyList()),
                ItemInfo("rat-stew", ItemInfo.Type.CONSUMABLE, gold = 15, sentences = listOf(ItemInfo.Sentence.Heal(50))),
                ItemInfo("rune-hammer", ItemInfo.Type.WEAPON, gold = 75, sentences = listOf(ItemInfo.Sentence.IncreaseMaximumHealth(30), ItemInfo.Sentence.IncreaseMaximumMana(40))),
                ItemInfo("teleport-essence", ItemInfo.Type.CONSUMABLE, gold = 50, sentences = listOf(ItemInfo.Sentence.LearnAbility("teleport"))),
                ItemInfo("thunder-punch-essence", ItemInfo.Type.CONSUMABLE, gold = 10, sentences = listOf(ItemInfo.Sentence.LearnAbility("thunder-punch"))),
                ItemInfo("water-punch-essence", ItemInfo.Type.CONSUMABLE, gold = 10, sentences = listOf(ItemInfo.Sentence.LearnAbility("water-punch"))),
            ).associateBy(ItemInfo::lootableItemId)
        const val TERRAIN_DIRECTORY = "terrain"
        val SAMPLE_DRAW_ORDER = listOf("void", "water", "lava", "sand", "grass")
        const val DECORATION_DIRECTORY = "decoration"
        val SAMPLE_DECORATION_DRAW_ORDER = listOf("grass-over-sand", "sand-over-water", "sand-over-lava", "grass-tufts", "flowers")
        const val PORTRAIT_SUFFIX = "_portrait"
        const val IMAGE_EXTENSION = ".png"
        const val ON_DEFEATED_EFFECT_ID = "venom-on-defeat"
        const val EQUIPPED_EFFECT_PREFIX = "maximum-"
        const val LONGEST_SAMPLE_DURATION = 5
    }

    private var delegate: Delegate? = null

    fun setDelegate(delegate: Delegate) {
        this.delegate = delegate
    }

    fun lootableItemIds(): List<String> = imageIds(ITEMS_DIRECTORY)

    fun unitIds(): List<String> = imageIds(UNITS_DIRECTORY).filter { id -> id.endsWith(PORTRAIT_SUFFIX) }.map { id -> id.removeSuffix(PORTRAIT_SUFFIX) }

    fun npcIds(): List<String> = imageIds(NPCS_DIRECTORY).filter { id -> id.endsWith(PORTRAIT_SUFFIX) }.map { id -> id.removeSuffix(PORTRAIT_SUFFIX) }

    fun effectIds(): List<String> = imageIds(EFFECTS_DIRECTORY)

    private fun ongoingEffectIds(): List<String> = effectIds().filterNot { effectId -> effectId.startsWith(EQUIPPED_EFFECT_PREFIX) }

    fun effects(
        count: Int,
        newCount: Int = 0,
    ): List<EffectsView.Effect> {
        val effectIds = ongoingEffectIds()
        return List(count + newCount) { index ->
            val effectId = effectIds[index % effectIds.size]
            EffectsView.Effect(
                effectId = effectId,
                remainingDuration = if (effectId == ON_DEFEATED_EFFECT_ID) null else LONGEST_SAMPLE_DURATION - index % LONGEST_SAMPLE_DURATION,
                isNew = index >= count,
            )
        }
    }

    fun effectInfo(
        effectId: String,
        stacks: Int = 1,
        isExploring: Boolean = false,
        longestRemainingDuration: Int? = LONGEST_SAMPLE_DURATION,
    ): EffectInfoView.EffectInfo =
        EffectInfoView.EffectInfo(
            effectId = effectId,
            stacks = stacks,
            sentence = sampleSentence(effectId),
            remainingDurations =
                if (effectId == ON_DEFEATED_EFFECT_ID || effectId.startsWith(EQUIPPED_EFFECT_PREFIX) || longestRemainingDuration == null) {
                    emptyList()
                } else {
                    List(stacks) { index -> maxOf(longestRemainingDuration - 2 * index, 1) }
                },
            isExploring = isExploring,
        )

    private fun sampleSentence(effectId: String): EffectInfoView.EffectInfo.Sentence =
        when (effectId) {
            "burn" -> EffectInfoView.EffectInfo.Sentence.DamageOnPlayerTurnStarted(damage = 4)
            "soak" -> EffectInfoView.EffectInfo.Sentence.Resist(resistedEffectId = "burn", share = 50)
            "stun", "stun-long" -> EffectInfoView.EffectInfo.Sentence.NegateActions
            ON_DEFEATED_EFFECT_ID -> EffectInfoView.EffectInfo.Sentence.OnDefeatedDamageAdjacentAllies(damage = 3, turns = 5)
            "maximum-health-20", "maximum-health-30", "maximum-health-40" -> EffectInfoView.EffectInfo.Sentence.IncreaseMaximumHealth(amount = effectId.substringAfterLast('-').toInt())
            "maximum-mana-20", "maximum-mana-40" -> EffectInfoView.EffectInfo.Sentence.IncreaseMaximumMana(amount = effectId.substringAfterLast('-').toInt())
            else -> EffectInfoView.EffectInfo.Sentence.DamageOnPlayerTurnStarted(damage = 3)
        }

    fun itemInfo(lootableItemId: String): ItemInfo {
        val itemInfo = SAMPLE_ITEM_INFOS[lootableItemId] ?: error("The item '$lootableItemId' has no sample item info in the Storybook")
        val taughtAbilityId = itemInfo.sentences.firstNotNullOfOrNull { sentence -> (sentence as? ItemInfo.Sentence.LearnAbility)?.abilityId }
        return itemInfo.copy(taughtAbility = taughtAbilityId?.let { abilityId -> AbilityInfoViewStories.abilityInfo(this, abilityId) })
    }

    fun abilityIds(): List<String> = imageIds(ABILITIES_DIRECTORY)

    fun abilityTheme(abilityId: String): AbilityIconView.Theme = SAMPLE_ABILITY_THEMES[abilityId] ?: error("The ability '$abilityId' has no sample theme in the Storybook")

    fun terrainIds(): List<String> = imageIds(TERRAIN_DIRECTORY)

    fun terrainDrawOrders(): Map<String, Int> = drawOrders(terrainIds(), SAMPLE_DRAW_ORDER)

    fun decorationIds(): List<String> = imageIds(DECORATION_DIRECTORY)

    fun decorationDrawOrders(): Map<String, Int> = drawOrders(decorationIds(), SAMPLE_DECORATION_DRAW_ORDER)

    private fun drawOrders(
        ids: List<String>,
        sampleOrder: List<String>,
    ): Map<String, Int> =
        ids
            .sortedBy { id -> sampleOrder.indexOf(id).takeIf { index -> index >= 0 } ?: sampleOrder.size }
            .withIndex()
            .associate { (drawOrder, id) -> id to drawOrder }

    private fun imageIds(directory: String): List<String> =
        resourcesLoader
            .bitmaps(directory)
            .keys
            .filter { name -> name.endsWith(IMAGE_EXTENSION) }
            .map { name -> name.removeSuffix(IMAGE_EXTENSION) }
            .sorted()

    fun action(
        name: String,
        vararg arguments: Any?,
        setArg: Pair<String, ValueDto>? = null,
    ) {
        delegate?.actionCalled(name, arguments.map { argument -> argument.toString() }, setArg)
    }
}
