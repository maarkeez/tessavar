package com.mkz.tessavar.storybook.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.AbilityIconView
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ComponentDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ControlDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.StoryDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ValueDto
import korlibs.korge.view.View

object AbilityIconViewStories : StoryBinding {
    private const val SIZE = 54.0
    private const val ICON_SCALE = 3.0

    private const val ABILITY = "ability"
    private const val STATE = "state"

    private val blade = story(id = "blade", name = "Blade", description = "A brown tile: a hit with a weapon, e.g.: Sword and Cleave.", abilityId = "sword")
    private val fire = story(id = "fire", name = "Fire", description = "An orange tile, e.g.: Fireball and Fire Punch.", abilityId = "fireball")
    private val water = story(id = "water", name = "Water", description = "A blue tile, e.g.: Splash and Water Punch.", abilityId = "splash")
    private val thunder = story(id = "thunder", name = "Thunder", description = "A dark gold tile, e.g.: Thunder and Thunder Punch.", abilityId = "thunder")
    private val venom = story(id = "venom", name = "Venom", description = "A green tile, e.g.: Venom Strike.", abilityId = "venom-strike")
    private val healing = story(id = "healing", name = "Healing", description = "A red tile, e.g.: Heal and Mending.", abilityId = "heal")
    private val arcane = story(id = "arcane", name = "Arcane", description = "A violet tile: summoning and teleporting, e.g.: Bat, Bee and Teleport.", abilityId = "bat")

    private fun story(
        id: String,
        name: String,
        description: String,
        abilityId: String,
    ) = StoryDto(id = "screen-ability-icon--$id", name = name, description = description, args = mapOf(ABILITY to ValueDto.text(abilityId)))

    override fun component(context: StoryContext) =
        ComponentDto(
            id = "screen-ability-icon",
            group = "Screen",
            title = "Ability icon",
            description =
                "The icon of an ability on a tile in the colour of its theme, as on its button, its info and the cast preview. " +
                    "state: in cooldown, both are darkened; without enough mana, the tile is greyed and the icon turns blue.",
            controls =
                listOf(
                    ControlDto.pick(ABILITY, context.abilityIds()),
                    ControlDto.pick(STATE, AbilityIconView.State.values().map { state -> state.name }),
                ),
            args = mapOf(ABILITY to ValueDto.text("sword"), STATE to ValueDto.text(AbilityIconView.State.READY.name)),
            stories = listOf(blade, fire, water, thunder, venom, healing, arcane),
        )

    override fun render(
        args: Args,
        context: StoryContext,
    ): View =
        AbilityIconView(SIZE, ICON_SCALE, context.resourcesLoader).apply {
            display(abilityId = args.text(ABILITY), theme = context.abilityTheme(args.text(ABILITY)), state = AbilityIconView.State.valueOf(args.text(STATE)))
        }
}
