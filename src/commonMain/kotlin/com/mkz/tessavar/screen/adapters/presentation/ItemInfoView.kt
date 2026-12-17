package com.mkz.tessavar.screen.adapters.presentation

import com.mkz.tessavar.shared.adapters.presentation.HudFonts
import com.mkz.tessavar.shared.adapters.presentation.HudStyle
import com.mkz.tessavar.shared.adapters.presentation.HudStyle.panel
import com.mkz.tessavar.shared.adapters.presentation.RoundedRect
import com.mkz.tessavar.shared.adapters.presentation.roundedRect
import korlibs.korge.input.onClick
import korlibs.korge.view.Container
import korlibs.korge.view.Text
import korlibs.korge.view.container
import korlibs.korge.view.image
import korlibs.korge.view.text
import korlibs.korge.view.xy
import korlibs.math.geom.Size

open class ItemInfoView(
    private val panelWidth: Double,
    private val resourcesLoader: GameSceneResourcesLoader,
    private val messages: Messages,
) : Container() {
    companion object {
        const val MAXIMUM_HEIGHT = 130.0

        private const val PADDING = 10.0
        private const val SECTION_SPACING = 4.0
        private const val TEXT_SIZE = HudStyle.CAPTION
        private const val LINE_SPACING = 3.0
        private const val ICON_SCALE = 2.0
        private const val ICON_SLOT_SIZE = 40.0
        private const val TEXT_X = PADDING + ICON_SLOT_SIZE + 8
        private const val SENTENCES_Y = PADDING + 24
        private const val TYPE_SPACING = 8.0

        private const val BANNER_HEIGHT = 22.0
        private const val BANNER_RADIUS = 6.0

        private const val ROW_HEIGHT = 40.0
        private const val ROW_PADDING = 4.0
        private const val ROW_ICON_SIZE = ROW_HEIGHT - 2 * ROW_PADDING
        private const val ROW_TEXT_X = ROW_PADDING + ROW_ICON_SIZE + 8
        private const val ROW_TARGETING_Y = 20.0
        private const val ROW_PILL_Y = 2.0
        private const val PILL_SPACING = 4.0
    }

    data class ItemInfo(
        val lootableItemId: String,
        val type: Type,
        val gold: Int?,
        val sentences: List<Sentence>,
        val taughtAbility: AbilityInfoView.AbilityInfo? = null,
        val reason: Reason? = null,
    ) {
        enum class Type(
            internal val text: UiMessage,
        ) {
            CONSUMABLE(UiMessage.ITEM_INFO_TYPE_CONSUMABLE),
            INGREDIENT(UiMessage.ITEM_INFO_TYPE_INGREDIENT),
            HEAD(UiMessage.ITEM_INFO_TYPE_HEAD),
            BODY(UiMessage.ITEM_INFO_TYPE_BODY),
            ARMS(UiMessage.ITEM_INFO_TYPE_ARMS),
            LEGS(UiMessage.ITEM_INFO_TYPE_LEGS),
            WEAPON(UiMessage.ITEM_INFO_TYPE_WEAPON),
        }

        sealed interface Sentence {
            data class Heal(
                val healing: Int,
            ) : Sentence

            data class RestoreMana(
                val mana: Int,
            ) : Sentence

            data class LearnAbility(
                val abilityId: String,
            ) : Sentence

            data class IncreaseMaximumHealth(
                val amount: Int,
            ) : Sentence

            data class IncreaseMaximumMana(
                val amount: Int,
            ) : Sentence
        }

        sealed interface Reason {
            data class AbilityKnown(
                val unitId: String,
                val abilityId: String,
            ) : Reason

            data class MaximumAbilitiesKnown(
                val unitId: String,
                val count: Int,
            ) : Reason
        }
    }

    private val background: RoundedRect = panel(Size(panelWidth, ICON_SLOT_SIZE + 2 * PADDING))
    private val content: Container = container()

    internal lateinit var nameText: Text
    internal lateinit var typeText: Text
    internal lateinit var sentenceWords: List<List<Text>>
    internal var goldPill: PillView? = null
    internal var reasonText: Text? = null
    internal var taughtAbilityRow: Container? = null
    internal var taughtAbilityNameText: Text? = null
    internal var taughtAbilityTargetingText: Text? = null
    internal var taughtAbilityPills: List<PillView> = emptyList()

    internal var itemInfo: ItemInfo? = null
        private set

    private var onTapped: (() -> Unit)? = null
    private var onTaughtAbilityTapped: ((AbilityInfoView.AbilityInfo) -> Unit)? = null

    val infoHeight: Double get() = background.height

    init {
        visible = false
        onClick { event ->
            val taughtAbility = itemInfo?.taughtAbility
            val row = taughtAbilityRow
            if (taughtAbility != null && row != null && event.currentPosLocal.y in row.y..(row.y + ROW_HEIGHT)) {
                onTaughtAbilityTapped?.invoke(taughtAbility)
            } else {
                onTapped?.invoke()
            }
        }
    }

    fun setOnTapped(onTapped: () -> Unit) {
        this.onTapped = onTapped
    }

    fun setOnTaughtAbilityTapped(onTaughtAbilityTapped: (AbilityInfoView.AbilityInfo) -> Unit) {
        this.onTaughtAbilityTapped = onTaughtAbilityTapped
    }

    open fun display(itemInfo: ItemInfo) {
        this.itemInfo = itemInfo
        content.removeChildren()
        displayIcon(itemInfo.lootableItemId)
        nameText = content.text(messages.lootableItemName(itemInfo.lootableItemId), font = HudFonts.TITLE, textSize = HudStyle.BODY, color = HudStyle.TEXT) { xy(TEXT_X, PADDING + 2) }
        displayGold(itemInfo.gold)
        typeText = content.text(messages[itemInfo.type.text], font = HudFonts.BODY, textSize = TEXT_SIZE, color = HudStyle.MUTED)
        typeText.xy(panelWidth - PADDING - typeText.width, SENTENCES_Y)

        var bottom = maxOf(displaySentences(itemInfo.sentences), PADDING + ICON_SLOT_SIZE)
        bottom = displayReason(itemInfo.reason, bottom)
        bottom = displayTaughtAbility(itemInfo.taughtAbility, bottom)
        background.size = Size(panelWidth, bottom + PADDING)
        visible = true
    }

    open fun hide() {
        itemInfo = null
        visible = false
    }

    private fun displayIcon(lootableItemId: String) {
        content.panel(Size(ICON_SLOT_SIZE, ICON_SLOT_SIZE), fill = HudStyle.PANEL_RAISED, radius = HudStyle.SLOT_RADIUS).xy(PADDING, PADDING)
        resourcesLoader.bitmapOrNull("lootableItem/$lootableItemId.png")?.let { bitmap ->
            content.image(bitmap) {
                smoothing = false
                scale = ICON_SCALE
                xy(PADDING + (ICON_SLOT_SIZE - bitmap.width * ICON_SCALE) / 2, PADDING + (ICON_SLOT_SIZE - bitmap.height * ICON_SCALE) / 2)
            }
        }
    }

    private fun displayGold(gold: Int?) {
        goldPill =
            gold?.let {
                PillView(color = HudStyle.SELECTION, glyph = PillView.Glyph.GOLD).also { pill ->
                    pill.display(messages.gold(gold))
                    content.addChild(pill)
                    pill.xy(panelWidth - PADDING - pill.width, PADDING)
                }
            }
    }

    private fun displaySentences(sentences: List<ItemInfo.Sentence>): Double {
        var top = SENTENCES_Y
        sentenceWords =
            sentences.map { sentence ->
                val (words, height) = content.sentenceWords(sentence(sentence), left = TEXT_X, top = top, right = typeText.x - TYPE_SPACING)
                top += height + LINE_SPACING
                words
            }
        return top - LINE_SPACING
    }

    private fun displayReason(
        reason: ItemInfo.Reason?,
        bottom: Double,
    ): Double {
        reasonText = null
        if (reason == null) return bottom
        val top = bottom + SECTION_SPACING
        val color = HudStyle.SELECTION
        content.roundedRect(Size(panelWidth - 2 * PADDING, BANNER_HEIGHT), BANNER_RADIUS, fill = color.withAd(0.16), stroke = color.withAd(0.6), strokeThickness = 1.0) { xy(PADDING, top) }
        reasonText = content.text(reason(reason), font = HudFonts.BODY, textSize = TEXT_SIZE, color = color) { xy(PADDING + 10, top + (BANNER_HEIGHT - TEXT_SIZE) / 2 - 1) }
        return top + BANNER_HEIGHT
    }

    private fun displayTaughtAbility(
        ability: AbilityInfoView.AbilityInfo?,
        bottom: Double,
    ): Double {
        taughtAbilityRow = null
        taughtAbilityNameText = null
        taughtAbilityTargetingText = null
        taughtAbilityPills = emptyList()
        if (ability == null) return bottom
        val top = bottom + SECTION_SPACING
        val rowWidth = panelWidth - 2 * PADDING
        taughtAbilityRow =
            content.container {
                xy(PADDING, top)
                panel(Size(rowWidth, ROW_HEIGHT), fill = HudStyle.PANEL_RAISED, radius = HudStyle.SLOT_RADIUS)
                addChild(AbilityIconView(ROW_ICON_SIZE, 1.0, resourcesLoader).also { view -> view.display(ability.abilityId, ability.theme) }.xy(ROW_PADDING, ROW_PADDING))
                taughtAbilityNameText = text(messages.abilityName(ability.abilityId), font = HudFonts.TITLE, textSize = TEXT_SIZE, color = HudStyle.TEXT) { xy(ROW_TEXT_X, ROW_PADDING) }
                taughtAbilityTargetingText = text(messages.targeting(ability), font = HudFonts.BODY, textSize = TEXT_SIZE, color = HudStyle.MUTED) { xy(ROW_TEXT_X, ROW_TARGETING_Y) }
                taughtAbilityPills = costPills(ability)
                var right = rowWidth - PILL_SPACING
                taughtAbilityPills.reversed().forEach { pill ->
                    addChild(pill)
                    pill.xy(right - pill.width, ROW_PILL_Y)
                    right -= pill.width + PILL_SPACING
                }
            }
        return top + ROW_HEIGHT
    }

    private fun costPills(ability: AbilityInfoView.AbilityInfo): List<PillView> =
        listOfNotNull(
            PillView(color = AbilityInfoView.MANA_COLOR, ink = HudStyle.MANA_INK, glyph = PillView.Glyph.MANA).also { pill -> pill.display("${ability.manaCost}") },
            PillView(color = AbilityInfoView.COOLDOWN_COLOR, ink = AbilityInfoView.COOLDOWN_INK, glyph = PillView.Glyph.COOLDOWN)
                .takeIf { ability.cooldown > 0 }
                ?.also { pill -> pill.display("${ability.cooldown}") },
        )

    private fun sentence(sentence: ItemInfo.Sentence): String =
        when (sentence) {
            is ItemInfo.Sentence.Heal -> messages[UiMessage.COOKING_HEALS, "heal" to sentence.healing]
            is ItemInfo.Sentence.RestoreMana -> messages[UiMessage.ITEM_INFO_RESTORE_MANA, "mana" to sentence.mana]
            is ItemInfo.Sentence.LearnAbility -> messages[UiMessage.ITEM_INFO_LEARN_ABILITY, "ability" to messages.abilityName(sentence.abilityId)]
            is ItemInfo.Sentence.IncreaseMaximumHealth -> messages[UiMessage.EFFECT_INFO_INCREASE_MAXIMUM_HEALTH, "amount" to sentence.amount]
            is ItemInfo.Sentence.IncreaseMaximumMana -> messages[UiMessage.EFFECT_INFO_INCREASE_MAXIMUM_MANA, "amount" to sentence.amount]
        }

    private fun reason(reason: ItemInfo.Reason): String =
        when (reason) {
            is ItemInfo.Reason.AbilityKnown ->
                messages[UiMessage.ITEM_INFO_ABILITY_KNOWN, "name" to messages.unitName(reason.unitId), "ability" to messages.abilityName(reason.abilityId)]
            is ItemInfo.Reason.MaximumAbilitiesKnown ->
                messages.plural(UiMessage.ITEM_INFO_MAXIMUM_ABILITIES_KNOWN, reason.count, "name" to messages.unitName(reason.unitId), "count" to reason.count)
        }
}
