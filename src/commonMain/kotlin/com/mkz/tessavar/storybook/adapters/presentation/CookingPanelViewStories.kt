package com.mkz.tessavar.storybook.adapters.presentation

import com.mkz.tessavar.screen.adapters.presentation.ButtonRowView
import com.mkz.tessavar.screen.adapters.presentation.CookingPanelView
import com.mkz.tessavar.screen.adapters.presentation.PrimaryButton
import com.mkz.tessavar.screen.adapters.presentation.UiMessage
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ComponentDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ControlDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.StoryDto
import com.mkz.tessavar.storybook.domain.Storybook.Dto.ValueDto
import korlibs.korge.view.Container
import korlibs.korge.view.View
import korlibs.korge.view.xy

object CookingPanelViewStories : StoryBinding {
    private const val OWNER = "owner"
    private const val BAT_WINGS = "batWings"
    private const val RAT_MEAT = "ratMeat"
    private const val SELECTED_DISH = "selectedDish"
    private const val NO_DISH = "none"
    private const val INGREDIENT_LIMIT = 4
    private const val PARTY_INDEX = 1
    private const val PARTY_SIZE = 2

    // The call to action sits under the HUD, as in the game.
    private const val CALL_TO_ACTION_Y = 315.0

    private class Recipe(
        val dishId: String,
        val heal: Int,
        val ingredientId: String,
        val arg: String,
    )

    private val recipes =
        listOf(
            Recipe("bat-wing-skewer", heal = 20, ingredientId = "bat-wing", arg = BAT_WINGS),
            Recipe("rat-stew", heal = 50, ingredientId = "rat-meat", arg = RAT_MEAT),
        )
    private const val NEEDED = 2

    private val canCook =
        StoryDto(
            id = "screen-cooking-panel--can-cook",
            name = "Can cook",
            description = "Every recipe, the party member storing the two bat wings of Bat Wing Skewer but no rat meat: Rat Stew is faded, its 0/2 in red.",
            args = emptyMap(),
        )
    private val missing =
        StoryDto(
            id = "screen-cooking-panel--missing",
            name = "Missing",
            description = "One bat wing only: Bat Wing Skewer is faded too, its 1/2 in red.",
            args = mapOf(BAT_WINGS to ValueDto.int(1)),
        )
    private val dishSelected =
        StoryDto(
            id = "screen-cooking-panel--dish-selected",
            name = "Dish selected",
            description = "Bat Wing Skewer tapped, framed in dark gold: Back and Cook in the call to action. Missing, faded, when an ingredient is missing.",
            args = mapOf(SELECTED_DISH to ValueDto.text("0")),
        )

    override fun component(context: StoryContext) =
        ComponentDto(
            id = "screen-cooking-panel",
            group = "Screen",
            title = "Cooking panel",
            description =
                "The panel where a party member cooks a dish from its own ingredients, next to a campfire, in the HUD: the owner stepper, " +
                    "then every recipe with what the party member stores of each ingredient. Tap a dish to select it, and the call to action shows Back and Cook. " +
                    "batWings, ratMeat: what the party member stores.",
            controls =
                listOf(
                    ControlDto.text(OWNER),
                    ControlDto.int(BAT_WINGS, minimum = 0, maximum = INGREDIENT_LIMIT),
                    ControlDto.int(RAT_MEAT, minimum = 0, maximum = INGREDIENT_LIMIT),
                    ControlDto.pick(SELECTED_DISH, listOf(NO_DISH) + recipes.indices.map(Int::toString)),
                ),
            args =
                mapOf(
                    OWNER to ValueDto.text("Viking"),
                    BAT_WINGS to ValueDto.int(2),
                    RAT_MEAT to ValueDto.int(0),
                    SELECTED_DISH to ValueDto.text(NO_DISH),
                ),
            stories = listOf(canCook, missing, dishSelected),
        )

    override fun render(
        args: Args,
        context: StoryContext,
    ): View {
        val dishes =
            recipes.map { recipe ->
                val stored = args.int(recipe.arg)
                CookingPanelView.Dish(
                    dishId = recipe.dishId,
                    name = context.messages.lootableItemName(recipe.dishId),
                    heal = recipe.heal,
                    ingredients = listOf(CookingPanelView.Ingredient(recipe.ingredientId, stored = stored, count = NEEDED)),
                    isCookable = stored >= NEEDED,
                )
            }
        val selected = args.text(SELECTED_DISH).toIntOrNull()?.takeIf { index -> index in dishes.indices }
        val cookingPanelView =
            CookingPanelView(context.resourcesLoader, context.messages).apply {
                setDelegate(
                    object : CookingPanelView.Delegate {
                        override fun cookingDishSelected(index: Int) = context.action("cookingDishSelected", index, setArg = SELECTED_DISH to ValueDto.text(index.toString()))

                        override fun cookingOwnerStepped(step: Int) = context.action("cookingOwnerStepped", step)
                    },
                )
                display(CookingPanelView.Owner(args.text(OWNER), partyIndex = PARTY_INDEX, partySize = PARTY_SIZE), dishes)
                selectDish(selected)
            }
        val back = ButtonRowView.Action(context.messages[UiMessage.COOKING_BACK]) { context.action("onBack", setArg = SELECTED_DISH to ValueDto.text(NO_DISH)) }
        val actions =
            when {
                selected == null -> listOf(back)
                dishes[selected].isCookable ->
                    listOf(
                        back,
                        ButtonRowView.Action(context.messages[UiMessage.COOKING_COOK], PrimaryButton.COLOR, PrimaryButton.PRESSED_COLOR) { context.action("onCook") },
                    )
                else -> listOf(back, ButtonRowView.Action(context.messages[UiMessage.COOKING_MISSING], isEnabled = false) { context.action("onCook") })
            }
        return Container().apply {
            addChild(cookingPanelView)
            addChild(ButtonRowView(actions).xy(0.0, CALL_TO_ACTION_Y))
        }
    }
}
