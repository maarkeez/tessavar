package com.mkz.tessavar.screen.adapters.presentation

import korlibs.korge.view.View

internal class TaughtAbilityToggle(
    private val itemInfoView: ItemInfoView,
    private val abilityInfoView: AbilityInfoView,
    private val coveredViews: List<View> = emptyList(),
    private val onOpened: () -> Unit = {},
) {
    init {
        itemInfoView.setOnTaughtAbilityTapped(::open)
        abilityInfoView.setOnTapped(::close)
    }

    fun open(ability: AbilityInfoView.AbilityInfo) {
        coveredViews.forEach { view -> view.visible = false }
        itemInfoView.visible = false
        abilityInfoView.display(ability)
        onOpened()
    }

    fun close() {
        abilityInfoView.hide()
        coveredViews.forEach { view -> view.visible = true }
        itemInfoView.visible = itemInfoView.itemInfo != null
    }
}
