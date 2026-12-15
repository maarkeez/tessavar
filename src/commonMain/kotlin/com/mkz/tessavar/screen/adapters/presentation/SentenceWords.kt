package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.shared.adapters.presentation.HudFonts
import com.mkz.tessavar.shared.adapters.presentation.HudStyle
import korlibs.korge.view.Container
import korlibs.korge.view.Text
import korlibs.korge.view.text
import korlibs.korge.view.xy

private const val TEXT_SIZE = HudStyle.CAPTION
private const val LINE_SPACING = 3.0

internal fun Container.sentenceWords(
    sentence: String,
    left: Double,
    top: Double,
    right: Double,
): Pair<List<Text>, Double> {
    val space = Text(" ", font = HudFonts.BODY, textSize = TEXT_SIZE).width
    var x = left
    var y = top
    val words =
        sentence.split(" ").map { word ->
            val isNumber = word.any(Char::isDigit)
            text(word, font = HudFonts.BODY, textSize = TEXT_SIZE, color = if (isNumber) HudStyle.SELECTION else HudStyle.TEXT).also { text ->
                if (x > left && x + text.width > right) {
                    x = left
                    y += TEXT_SIZE + LINE_SPACING
                }
                text.xy(x, y)
                x += text.width + space
            }
        }
    return words to (y + TEXT_SIZE - top)
}
