package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.shared.adapters.presentation.clickOn
import korlibs.image.color.RGBA
import korlibs.korge.tests.ViewsForTesting
import korlibs.korge.view.Container
import korlibs.korge.view.Text
import korlibs.korge.view.View

private fun CookingPanelView.row(index: Int): Container = rows.children[index] as Container

private fun Container.named(name: String): List<View> = children.filter { child -> child.name == name }

fun CookingPanelView.rowCount(): Int = rows.numChildren

fun CookingPanelView.dishName(index: Int): String = (row(index).named(CookingPanelView.NAME).single() as Text).text

fun CookingPanelView.dishNameColor(index: Int): RGBA = (row(index).named(CookingPanelView.NAME).single() as Text).color

fun CookingPanelView.healText(index: Int): String? = (row(index).named(CookingPanelView.HEAL).singleOrNull() as? Text)?.text

fun CookingPanelView.counts(index: Int): List<String> = row(index).named(CookingPanelView.COUNT).map { view -> (view as Text).text }.reversed()

fun CookingPanelView.countColors(index: Int): List<RGBA> = row(index).named(CookingPanelView.COUNT).map { view -> (view as Text).color }.reversed()

fun CookingPanelView.iconAlphas(index: Int): List<Double> = row(index).children.filter { child -> child.name == CookingPanelView.DISH || child.name == CookingPanelView.INGREDIENT }.map(View::alpha)

fun CookingPanelView.selectedRows(): List<Int> = (0 until rowCount()).filter { index -> row(index).findViewByName(CookingPanelView.SELECTION) != null }

fun CookingPanelView.ownerName(): String = ownerNameView.nameText()

fun CookingPanelView.title(): String = campfireView.nameText()

fun CookingPanelView.ownerArrowsEnabled(): Pair<Boolean, Boolean> = previousOwnerButton.enabled to nextOwnerButton.enabled

suspend fun ViewsForTesting.clickDish(
    cookingPanelView: CookingPanelView,
    index: Int,
) = clickOn(cookingPanelView.rows.children[index])

suspend fun ViewsForTesting.clickNextCook(cookingPanelView: CookingPanelView) = clickOn(cookingPanelView.nextOwnerButton)

suspend fun ViewsForTesting.swipeCookingPanel(
    cookingPanelView: CookingPanelView,
    dx: Double,
) {
    val start = cookingPanelView.rows.getGlobalBounds().center
    mouseMoveTo(start.x, start.y)
    mouseDown()
    val steps = 5
    for (step in 1..steps) mouseMoveTo(start.x + dx * step / steps, start.y)
    mouseUp()
}
