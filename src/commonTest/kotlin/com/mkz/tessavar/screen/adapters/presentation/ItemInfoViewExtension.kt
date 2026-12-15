package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.shared.adapters.presentation.clickOn
import io.kotest.matchers.nulls.shouldNotBeNull
import korlibs.korge.tests.ViewsForTesting

fun ItemInfoView.itemName(): String = nameText.text

fun ItemInfoView.type(): String = typeText.text

fun ItemInfoView.gold(): String? = goldPill?.labelText()

fun ItemInfoView.sentences(): List<String> = sentenceWords.map { words -> words.joinToString(" ") { word -> word.text } }

fun ItemInfoView.reason(): String? = reasonText?.text

fun ItemInfoView.taughtAbilityName(): String? = taughtAbilityNameText?.text

fun ItemInfoView.taughtAbilityTargeting(): String? = taughtAbilityTargetingText?.text

fun ItemInfoView.taughtAbilityCosts(): List<String?> = taughtAbilityPills.map { pill -> pill.labelText() }

fun ItemInfoView.isNameClearOfGold(): Boolean = nameText.x + nameText.width < (goldPill?.x ?: Double.MAX_VALUE)

fun ItemInfoView.areSentencesClearOfType(): Boolean = sentenceWords.flatten().all { word -> word.x + word.width < typeText.x }

suspend fun ViewsForTesting.clickTaughtAbility(itemInfoView: ItemInfoView) = clickOn(itemInfoView.taughtAbilityRow.shouldNotBeNull())

suspend fun ViewsForTesting.clickItemName(itemInfoView: ItemInfoView) = clickOn(itemInfoView.nameText)
