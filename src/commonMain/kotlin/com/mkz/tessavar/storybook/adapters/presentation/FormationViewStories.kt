package com.mkz.tessavar.storybook.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.FormationView
import com.mkz.tessavar.screen.adapters.presentation.UiMessage
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ComponentDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ControlDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.StoryDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ValueDto
import korlibs.korge.view.View

object FormationViewStories : StoryBinding {
    private const val MAXIMUM_HEALTH = 20
    private const val MAXIMUM_MANA = 10

    private data class Member(
        val unitId: String,
        val maximumHealth: Int,
        val maximumMana: Int,
    )

    private val MIXED_MEMBERS =
        listOf(
            Member("hero", maximumHealth = 100, maximumMana = 30),
            Member("viking-warrior", maximumHealth = 150, maximumMana = 30),
            Member("herbalist", maximumHealth = 80, maximumMana = 40),
            Member("rat", maximumHealth = 20, maximumMana = 10),
            Member("bat", maximumHealth = 10, maximumMana = 0),
        )

    private const val NO_ROW = "none"

    private const val MEMBERS = "members"
    private const val SELECTED_ROW = "selectedRow"
    private const val HURT = "hurt"
    private const val MIXED = "mixed"

    private val party = StoryDto(id = "screen-formation--party", name = "Party", description = "Three party members, the first one the leader: the hint asks to tap one.", args = emptyMap())
    private val rowSelected =
        StoryDto(
            id = "screen-formation--row-selected",
            name = "Row selected",
            description = "A row tapped, in gold: the hint asks to tap another one to reorder them.",
            args =
                mapOf(
                    SELECTED_ROW to ValueDto.text("1"),
                ),
        )
    private val fullParty =
        StoryDto(
            id = "screen-formation--full-party",
            name = "Full party",
            description = "As many party members as rows fit in place of the pad.",
            args =
                mapOf(
                    MEMBERS to ValueDto.int(FormationView.ROWS),
                ),
        )
    private val hurtParty =
        StoryDto(id = "screen-formation--hurt-party", name = "Hurt party", description = "Party members who lost health and mana.", args = mapOf(HURT to ValueDto.boolean(true)))
    private val alone = StoryDto(id = "screen-formation--alone", name = "Alone", description = "A party of one: the leader only.", args = mapOf(MEMBERS to ValueDto.int(1)))

    private val mixedParty =
        StoryDto(
            id = "screen-formation--mixed-party",
            name = "Mixed party",
            description = "Party members from 10 to 150 health and from none to 40 mana: their bars line up, with the values at the right edge.",
            args = mapOf(MEMBERS to ValueDto.int(FormationView.ROWS), MIXED to ValueDto.boolean(true)),
        )

    override fun component(context: StoryContext) =
        ComponentDto(
            id = "screen-formation",
            group = "Screen",
            title = "Formation",
            description =
                "Where the pad is, while the player sets the party order: a row per party member and a hint, with Close in the row of the call to action. " +
                    "Tap a row, then another one, to reorder them. mixed: party members whose maximum health and mana differ.",
            controls =
                listOf(
                    ControlDto.int(MEMBERS, minimum = 1, maximum = FormationView.ROWS),
                    ControlDto.pick(SELECTED_ROW, listOf(NO_ROW) + (0 until FormationView.ROWS).map { index -> index.toString() }),
                    ControlDto.boolean(HURT),
                    ControlDto.boolean(MIXED),
                ),
            args = mapOf(MEMBERS to ValueDto.int(3), SELECTED_ROW to ValueDto.text(NO_ROW), HURT to ValueDto.boolean(false), MIXED to ValueDto.boolean(false)),
            stories = listOf(party, rowSelected, fullParty, hurtParty, alone, mixedParty),
        )

    override fun render(
        args: Args,
        context: StoryContext,
    ): View {
        val memberPool =
            if (args.boolean(MIXED)) MIXED_MEMBERS else context.unitIds().map { unitId -> Member(unitId, maximumHealth = MAXIMUM_HEALTH, maximumMana = MAXIMUM_MANA) }
        val members = args.int(MEMBERS)
        val selectedRow = args.text(SELECTED_ROW).toIntOrNull()?.takeIf { index -> index < members }
        val isHurt = args.boolean(HURT)
        val rows =
            List(members) { index ->
                val (unitId, maximumHealth, maximumMana) = memberPool[index % memberPool.size]
                FormationView.Row(
                    unitId = unitId,
                    name = context.messages.unitName(unitId),
                    remainingHealth = if (isHurt) maximumHealth / (index + 2) else maximumHealth,
                    maximumHealth = maximumHealth,
                    remainingMana = if (isHurt) maximumMana / (index + 2) else maximumMana,
                    maximumMana = maximumMana,
                    isLeader = index == 0,
                )
            }
        return FormationView(context.resourcesLoader).apply {
            setDelegate(
                object : FormationView.Delegate {
                    override fun formationRowSelected(index: Int) {
                        val selected = index.takeIf { index != selectedRow }
                        context.action("formationRowSelected", index, setArg = SELECTED_ROW to ValueDto.text(selected?.toString() ?: NO_ROW))
                    }
                },
            )
            display(rows)
            selectRow(selectedRow)
            displayHint(
                if (selectedRow == null) {
                    context.messages[UiMessage.FORMATION_TAP_TO_SELECT]
                } else {
                    context.messages[UiMessage.FORMATION_TAP_TO_REORDER, "name" to rows[selectedRow].name]
                },
            )
        }
    }
}
