package com.mkz.tessavar.storybook.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.ItemInfoView
import com.mkz.tessavar.screen.adapters.presentation.ItemInfoView.ItemInfo
import com.mkz.tessavar.shared.adapters.presentation.HudStyle
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ComponentDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ControlDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.StoryDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ValueDto
import korlibs.korge.view.View

object ItemInfoViewStories : StoryBinding {
    private const val GOLD_LIMIT = 999

    private const val MAXIMUM_ABILITIES = 6

    private const val UNIT_ID = "hero"

    private const val ITEM = "item"
    private const val GOLD = "gold"
    private const val REWARD = "reward"
    private const val REASON = "reason"

    private enum class ReasonKind { NONE, ABILITY_KNOWN, MAXIMUM_ABILITIES_KNOWN }

    private val heal =
        StoryDto(
            id = "screen-item-info--heal",
            name = "Heal",
            description = "A potion: its picture, its name, its sell price, its type and how much it heals.",
            args = emptyMap(),
        )
    private val restoreMana =
        StoryDto(
            id = "screen-item-info--restore-mana",
            name = "Restore mana",
            description = "A potion that restores mana.",
            args = mapOf(ITEM to ValueDto.text("mana-potion"), GOLD to ValueDto.int(5)),
        )
    private val weapon =
        StoryDto(
            id = "screen-item-info--weapon",
            name = "Weapon",
            description = "An item to equip: its equipment zone as its type, and one sentence per effect.",
            args = mapOf(ITEM to ValueDto.text("hammer"), GOLD to ValueDto.int(25)),
        )
    private val ingredient =
        StoryDto(
            id = "screen-item-info--ingredient",
            name = "Ingredient",
            description = "An ingredient: its type alone.",
            args = mapOf(ITEM to ValueDto.text("rat-meat"), GOLD to ValueDto.int(1)),
        )
    private val essence =
        StoryDto(
            id = "screen-item-info--essence",
            name = "Essence",
            description = "An essence: the ability it teaches, in a raised row that can be tapped, with its costs and where it is cast.",
            args = mapOf(ITEM to ValueDto.text("teleport-essence"), GOLD to ValueDto.int(50)),
        )
    private val abilityKnown =
        StoryDto(
            id = "screen-item-info--ability-known",
            name = "Ability known",
            description = "An essence whose ability the battle unit already knows: the reason, in a banner.",
            args = mapOf(ITEM to ValueDto.text("fire-punch-essence"), GOLD to ValueDto.int(10), REASON to ValueDto.text(ReasonKind.ABILITY_KNOWN.name)),
        )
    private val maximumAbilitiesKnown =
        StoryDto(
            id = "screen-item-info--maximum-abilities-known",
            name = "Maximum abilities known",
            description = "An essence for a battle unit that already knows 6 abilities: the reason, in a banner.",
            args = mapOf(ITEM to ValueDto.text("fire-punch-essence"), GOLD to ValueDto.int(10), REASON to ValueDto.text(ReasonKind.MAXIMUM_ABILITIES_KNOWN.name)),
        )
    private val reward =
        StoryDto(
            id = "screen-item-info--reward",
            name = "Reward",
            description = "An item of the reward of a quest: it has no gold.",
            args = mapOf(ITEM to ValueDto.text("iron-hammer"), REWARD to ValueDto.boolean(true)),
        )
    private val longName =
        StoryDto(
            id = "screen-item-info--long-name",
            name = "Long name",
            description = "The longest name, in Spanish, next to a price of three digits.",
            args = mapOf(ITEM to ValueDto.text("bat-wing-skewer"), GOLD to ValueDto.int(GOLD_LIMIT)),
        )

    override fun component(context: StoryContext) =
        ComponentDto(
            id = "screen-item-info",
            group = "Screen",
            title = "Item info",
            description =
                "What an item does, as a card: its type, its gold and a sentence per effect. Tapping the ability an essence teaches tells what the ability does. " +
                    "reward: no gold, as in the reward of a quest. reason: why the ability can not be learned.",
            controls =
                listOf(
                    ControlDto.pick(ITEM, context.lootableItemIds()),
                    ControlDto.int(GOLD, minimum = 0, maximum = GOLD_LIMIT),
                    ControlDto.boolean(REWARD),
                    ControlDto.enum(REASON, ReasonKind.entries.map { reason -> reason.name }),
                ),
            args =
                mapOf(
                    ITEM to ValueDto.text("health-elixir"),
                    GOLD to ValueDto.int(12),
                    REWARD to ValueDto.boolean(false),
                    REASON to ValueDto.text(ReasonKind.NONE.name),
                ),
            stories = listOf(heal, restoreMana, weapon, ingredient, essence, abilityKnown, maximumAbilitiesKnown, reward, longName),
        )

    override fun render(
        args: Args,
        context: StoryContext,
    ): View {
        val itemInfo = context.itemInfo(args.text(ITEM))
        return ItemInfoView(HudStyle.CONTENT_WIDTH, context.resourcesLoader, context.messages).apply {
            setOnTapped { context.action("onTapped") }
            setOnTaughtAbilityTapped { ability -> context.action("onTaughtAbilityTapped", ability.abilityId) }
            display(itemInfo.copy(gold = args.int(GOLD).takeUnless { args.boolean(REWARD) }, reason = reason(ReasonKind.valueOf(args.text(REASON)), itemInfo)))
        }
    }

    private fun reason(
        kind: ReasonKind,
        itemInfo: ItemInfo,
    ): ItemInfo.Reason? =
        when (kind) {
            ReasonKind.NONE -> null
            ReasonKind.ABILITY_KNOWN -> itemInfo.taughtAbility?.let { ability -> ItemInfo.Reason.AbilityKnown(unitId = UNIT_ID, abilityId = ability.abilityId) }
            ReasonKind.MAXIMUM_ABILITIES_KNOWN -> ItemInfo.Reason.MaximumAbilitiesKnown(unitId = UNIT_ID, count = MAXIMUM_ABILITIES)
        }
}
