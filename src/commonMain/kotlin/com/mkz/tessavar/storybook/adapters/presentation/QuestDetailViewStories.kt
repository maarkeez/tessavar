package com.mkz.tessavar.storybook.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.QuestDetailView
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ComponentDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ControlDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.StoryDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ValueDto
import korlibs.korge.view.View

object QuestDetailViewStories : StoryBinding {
    private const val NO_ITEM = "none"
    private const val ITEMS_LIMIT = 4

    private const val QUEST = "quest"
    private const val TAPPED_ITEM = "tappedItem"

    private val rewardItemTapped =
        StoryDto(
            id = "screen-quest-detail--reward-item-tapped",
            name = "Reward item tapped",
            description = "An item of the reward tapped, framed in dark gold: what it does, in a card in place of the current task, until the item or the card is tapped.",
            args = mapOf(QUEST to ValueDto.text(QuestSample.LARGE_REWARD.name), TAPPED_ITEM to ValueDto.text("2")),
        )

    private fun story(
        id: String,
        sample: QuestSample,
    ) = StoryDto(id = "screen-quest-detail--$id", name = sample.title, description = sample.state, args = mapOf(QUEST to ValueDto.text(sample.name)))

    override fun component(context: StoryContext) =
        ComponentDto(
            id = "screen-quest-detail",
            group = "Screen",
            title = "Quest detail",
            description =
                "A quest in full, in place of the pad, led by who its current task is about, its content evenly apart. Its buttons are in the row of the call to action. " +
                    "tappedItem: the item of the reward whose item info is open.",
            controls =
                listOf(
                    ControlDto.pick(QUEST, QuestSample.entries.map { sample -> sample.name }),
                    ControlDto.pick(TAPPED_ITEM, listOf(NO_ITEM) + (0 until ITEMS_LIMIT).map { index -> index.toString() }),
                ),
            args = mapOf(QUEST to ValueDto.text(QuestSample.GOAT_WIZARD.name), TAPPED_ITEM to ValueDto.text(NO_ITEM)),
            stories =
                listOf(
                    story("goat-wizard", QuestSample.GOAT_WIZARD),
                    story("defeats-counted", QuestSample.DEFEATS_COUNTED),
                    story("talk", QuestSample.TALK),
                    story("visit", QuestSample.VISIT),
                    story("several-tasks", QuestSample.SEVERAL_TASKS),
                    story("item-rewards", QuestSample.ITEM_REWARDS),
                    story("long-text", QuestSample.LONG_TEXT),
                    story("completed", QuestSample.COMPLETED),
                    story("side-quest", QuestSample.SIDE_QUEST),
                    story("repeatable", QuestSample.REPEATABLE),
                    story("completed-repeatable", QuestSample.COMPLETED_REPEATABLE),
                    story("large-reward", QuestSample.LARGE_REWARD),
                    rewardItemTapped,
                ),
        )

    override fun render(
        args: Args,
        context: StoryContext,
    ): View =
        QuestDetailView(context.resourcesLoader, context.messages).apply {
            val quest = QuestSample.valueOf(args.text(QUEST)).quest(context.messages)
            display(quest.copy(items = quest.items.map { item -> item.copy(itemInfo = context.itemInfo(item.id).copy(gold = null)) }))
            args.text(TAPPED_ITEM).toIntOrNull()?.let(::tapRewardItem)
        }
}
