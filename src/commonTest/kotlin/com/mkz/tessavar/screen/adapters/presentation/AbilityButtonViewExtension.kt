package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.shared.adapters.presentation.RoundedRect
import com.mkz.tessavar.shared.adapters.presentation.clickOn
import korlibs.image.paint.Paint
import korlibs.korge.tests.ViewsForTesting
import korlibs.korge.view.Container
import korlibs.korge.view.Text
import kotlin.math.abs

fun AbilityButtonView.isAbilityIconDisplayed(): Boolean = abilityIconView.isIconDisplayed()

fun AbilityButtonView.isAbilityIconDarkened(): Boolean = abilityIconView.state == AbilityIconView.State.COOLDOWN

fun AbilityButtonView.isAbilityIconTintedBlue(): Boolean = abilityIconView.state == AbilityIconView.State.NOT_ENOUGH_MANA

fun AbilityButtonView.cooldownBadgeText(): String? =
    (findViewByName(AbilityButtonView.COOLDOWN) as? Container)
        ?.children
        ?.filterIsInstance<Text>()
        ?.firstOrNull()
        ?.text

fun AbilityButtonView.cooldownBadgeCount(): Int = children.count { child -> child.name == AbilityButtonView.COOLDOWN }

fun AbilityButtonView.isCooldownCentered(): Boolean {
    val turnsLeft = (findViewByName(AbilityButtonView.COOLDOWN) as? Container)?.children?.filterIsInstance<Text>()?.firstOrNull() ?: return false
    val bounds = turnsLeft.getBounds(this)
    return abs(bounds.centerX - width / 2) < 1 && abs(bounds.centerY - height / 2) < 1
}

fun AbilityButtonView.costBadgeText(): String? = (findViewByName(AbilityButtonView.COST) as? PillView)?.labelText()

fun AbilityButtonView.isSelected(): Boolean = selectionIconCount() > 0

fun AbilityButtonView.selectionIconCount(): Int = children.count { child -> child.name == AbilityButtonView.ABILITY_SELECTION }

suspend fun ViewsForTesting.clickAbilityButton(abilityButtonView: AbilityButtonView) = clickOn(abilityButtonView)

fun AbilityButtonView.selectionFills(): List<Paint> =
    (findViewByName(AbilityButtonView.ABILITY_SELECTION) as? Container)?.children?.filterIsInstance<RoundedRect>()?.map { frame -> frame.fill } ?: emptyList()

fun AbilityButtonView.tileInset(): Double = abilityIconView.inset

fun AbilityButtonView.isRingUnderTile(): Boolean = findViewByName(AbilityButtonView.ABILITY_SELECTION)!!.index < abilityIconView.index
