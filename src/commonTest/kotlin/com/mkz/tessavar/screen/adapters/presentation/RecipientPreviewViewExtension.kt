package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.shared.adapters.presentation.barWidth

fun RecipientPreviewView.unitName(): String = nameText.text

fun RecipientPreviewView.isKnockedOut(): Boolean = koPill.visible && koPill.labelText() == "KO"

fun RecipientPreviewView.healthChange(): String = changeText.text

fun RecipientPreviewView.healthChangeColor() = changeText.color

fun RecipientPreviewView.portraitRingColor() = unitPortraitView.ringColor()

fun RecipientPreviewView.barWidths(): List<Double> = listOf(healthBarView.barWidth, manaBarView.barWidth())
