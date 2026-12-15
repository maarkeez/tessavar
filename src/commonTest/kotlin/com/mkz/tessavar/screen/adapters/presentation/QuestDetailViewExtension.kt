package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.shared.adapters.presentation.clickOn
import com.mkz.tessavar.shared.adapters.presentation.descendants
import com.mkz.tessavar.shared.adapters.presentation.isShown
import korlibs.korge.tests.ViewsForTesting
import korlibs.korge.view.Text
import korlibs.korge.view.View

fun QuestDetailView.isDetailShown(): Boolean = isShown()

fun QuestDetailView.displayedCaption(): String? = captionText?.text

fun QuestDetailView.displayedName(): List<String> = linesOf(nameView)

fun QuestDetailView.isRepeatablePillShown(): Boolean = repeatablePillView != null

fun QuestDetailView.rewardBottom(): Double = requireNotNull(rewardView) { "It displays no quest" }.getBounds(this).bottom

fun QuestDetailView.displayedDescription(): List<String> = linesOf(descriptionView)

fun QuestDetailView.displayedTask(): String? = taskText?.text

fun QuestDetailView.displayedCount(): String? = countText?.text

fun QuestDetailView.isProgressBarShown(): Boolean = progressBarView != null

fun QuestDetailView.displayedTasksDone(): String? = tasksDoneText?.text

fun QuestDetailView.isTargetTicked(): Boolean = targetTick != null

fun QuestDetailView.displayedReward(): List<String> = linesOf(rewardView)

fun QuestDetailView.displayedItemInfo(): ItemInfoView? = itemInfoView.takeIf { itemInfoView -> itemInfoView.visible }

fun QuestDetailView.isDisplayingAbilityInfo(): Boolean = abilityInfoView.visible

fun QuestDetailView.isTaskShown(): Boolean = taskView?.visible == true

fun QuestDetailView.framedItems(): Int = requireNotNull(rewardView) { "It displays no quest" }.descendants().count { view -> view.name == QuestViewParts.REWARD_ITEM_FRAME }

fun QuestDetailView.itemInfoBottom(): Double = itemInfoView.y + itemInfoView.infoHeight

fun QuestDetailView.rewardTop(): Double = requireNotNull(rewardView) { "It displays no quest" }.getBounds(this).top

suspend fun ViewsForTesting.clickRewardItem(
    detailView: QuestDetailView,
    index: Int,
) = clickOn(requireNotNull(detailView.rewardView?.findViewByName("${QuestViewParts.REWARD_ITEM}$index")) { "The reward has no item $index" })

private fun linesOf(view: View?): List<String> =
    view
        ?.descendants()
        .orEmpty()
        .filterIsInstance<Text>()
        .map { line -> line.text }
