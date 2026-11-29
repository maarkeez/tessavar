# Plan: cook a dish from the screen, in a cooking panel picked from a prototype of three ways in

> **Status:** in progress: M1 done.
>
> **Summary:** Since the [cooking plan](cooking.md), a party member can cook a dish from its own ingredients while
> the party is at a campfire, but only the tests can do it: no view cooks, and no world places a campfire. E.g.: the
> hero loots two bat wings from the bats of the farmer's meadow and can only consume, give, sell or discard them, as an
> ingredient has no primary item button. Instead, a **cooking panel** in the HUD lists every recipe with what the party
> member is missing, and cooks one dish per tap of Cook. A Storybook prototype compares three ways to open it: A next
> to the campfire, Cook on a stored ingredient, and Cook on the inventory's title line. It's recorded as videos so the
> look and feel can be judged, and only the ways picked are built. A campfire stands in the middle of the meadow nest
> in Tessavar, so cooking can be played in the real game. The terms are in [`GLOSSARY.md`](../../GLOSSARY.md)
> (Cooking panel, Recipe section, Campfire). It builds on [ADR 0008](../adr/0008-in-game-storybook.md).

## Decisions

| Topic           | Decision                                                                                                                                                                                                                                                                                              |
|-----------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Scope           | A `--video` option for the Storybook screenshot script, a prototype of three ways into a cooking panel, the cooking panel, the ways in picked from the prototype, and a campfire in Tessavar.                                                                                                       |
| What is picked  | The player picks a dish, and its recipe uses up the ingredients, as `CookDish(battleUnitId, dishId)` does. Chosen over picking the ingredients and finding the dish they make, which needs a new query and hides what can be cooked.                                                               |
| Who cooks       | Any party member, from its own inventory, while the leader is next to the campfire, as the glossary's **At a campfire** says. Unchanged from the cooking plan.                                                                                                                                       |
| Cooking panel   | In the HUD, in place of the battle unit info, like the shop, with Back and Cook in the call to action. It lists every recipe, ordered by dish id: dish icon, name, "Heals 20 HP.", and each ingredient's icon with have/need, e.g. `1/2` in red. Chosen over only the cookable dishes, so the player learns the recipes, and over a full-screen panel like the journal, which hides the cook's blink. |
| Owner           | It opens on the leader after A, and on the inventory's party member from the inventory, with the ◀ ▶ owner stepper of the inventory. Chosen over listing every party member per dish, which takes more room in the HUD.                                                                         |
| Cook            | The player taps a dish to select it, and Back and Cook (primary) show in the call to action. Cook reads Missing and is faded while the dish's recipe is refused. One dish per tap. The panel stays open, the counts update, and the cook blinks, the way a receiver blinks after Give. Chosen over a Cook button on every row, and over a count to cook several dishes at once. |
| Back            | Back goes back to where the panel was opened: the virtual pad after A, the inventory of the same party member after Cook on an ingredient or on the title line.                                                                                                                                     |
| Time            | Time goes on while the panel is open, as in the inventory, so the party stays `EXPLORING` and `CookRule` needs no change. A battle that starts closes the panel. Chosen over stopping time like a talk, which needs a new party mode.                                                              |
| Way in (a)      | A next to the campfire opens the panel. An npc next to the leader wins, so A keeps meaning talk.                                                                                                                                                                                                     |
| Way in (b)      | Cook is the primary item button of a stored ingredient while exploring, and opens the panel with only the dishes that use it. It reads No campfire and is faded away from a campfire. Hidden in a battle, like Give. Chosen over cooking the dish at once, so the player sees what it gets first. |
| Way in (c)      | A pot button on the inventory's title line, left of the gold, while exploring, opens the panel. Away from a campfire, it is faded, and tapping it reads "Not at a campfire.", like the faded gold button. Hidden in a battle.                                                                      |
| Prototype       | On the local branch `prototype/cooking`, never pushed or merged, as `prototype/give-gold` was. One story per way in, on the whole game screen with the hero, a follower and a campfire, and only the two real dishes. Chosen over the panel alone, which hides the A press, the campfire and the blink. |
| Recording       | `tools/storybook/screenshot.cjs` gains `--video <webm>`, recording the whole run of a story's steps with Playwright, on main. The prototype's videos, on a portrait phone, go on a private Artifact page. Chosen over a script on the prototype branch only, so later approvals can show motion too. |
| Campfire placed | `campfire-1` at row 10, column 4 of `tessavar.toml`, in the middle of the meadow nest where `meadow-bat-1` and `meadow-bat-2` wander, so the player cooks the wings where they drop. The gameplay plan may move it.                                                                                     |
| Texts           | English and Spanish: Campfire / Hoguera (the panel's title), Cook / Cocinar, Missing / Faltan, No campfire / Sin hoguera, "Not at a campfire." / "No estás junto a una hoguera.", and "Heals {heal} HP." / "Cura {heal} PV.".                                                                     |
| Architecture    | `screen.adapters.presentation` holds `CookingPanelView` and `CookingPresenter`, and the ways in in `ExplorationPresenter`, `InventoryPresenter` and `InventoryView`. `recipe.usecases.queries` gains `SearchRecipes`. No domain changes.                                                       |
| Storybook       | **Screen / Cooking panel** with the stories Can cook, Missing, Dish selected and From an ingredient. The prototype's **Prototype / Cooking** stays on its branch.                                                                                                                                   |
| Tests           | View tests for `CookingPanelView`, presenter tests for `CookingPresenter` and each way in built, `SearchRecipesTest`, `WorldResourcesTest` for the campfire, and `StorySmokeTest`.                                                                                                                  |
| Out of scope    | Final art for the dishes, the ingredients and the campfire, tuned numbers, more recipes, campfires in the other worlds, a hint on the campfire or the A button, cooking several dishes at once, and cooking in a battle. No ADR: every decision is easy to change.                                    |
| Delivery        | 4 milestones, each green on CI but M2. See [Milestones](#milestones).                                                                                                                                                                                                                                |

For example, the hero and the viking in the meadow nest, the hero leading next to the campfire, the hero storing one bat
wing and the viking two:

| Step                                  | Cooking panel                                                             | Call to action | Stored items                   |
|---------------------------------------|---------------------------------------------------------------------------|----------------|--------------------------------|
| The player presses A                  | Hero: Bat Wing Skewer, Bat Wing 1/2 in red; Rat Stew, Rat Meat 0/2 in red | None           | Hero: `bat-wing`               |
| Selects Bat Wing Skewer               | Bat Wing Skewer selected, faded                                           | Back, Missing  | Hero: `bat-wing`               |
| Steps ▶ to the viking                 | Viking: Bat Wing Skewer, Bat Wing 2/2                                     | None           | Viking: `bat-wing`, `bat-wing` |
| Selects Bat Wing Skewer and taps Cook | Bat Wing Skewer, Bat Wing 0/2 in red, the viking blinks                   | Back, Missing  | Viking: `bat-wing-skewer`      |
| Taps Back                             | Closed, the virtual pad shows                                             | None           | Viking: `bat-wing-skewer`      |

## Milestones

Each milestone is a few commits straight on `main`, green on CI, but M2, which stays on its local branch.

| #  | Milestone      | Done when                                                                                                                                                  | Status | Done in |
|----|----------------|------------------------------------------------------------------------------------------------------------------------------------------------------------|--------|---------|
| M1 | Video          | `screenshot.cjs --video` records a story's steps as a webm, and the storybook skill documents it.                                                          | ✅      | a0bdb770|
| M2 | Prototype      | The three ways in are stories on `prototype/cooking`, their videos are on an Artifact page, and the user has picked the ways in to build.                   | ⬜      |         |
| M3 | Cooking panel  | **Screen / Cooking panel** shows its four stories, and `CookingPresenter` cooks one dish per tap of Cook and blinks the cook.                               | ⬜      |         |
| M4 | Ways in        | The ways in picked in M2 open the cooking panel, the campfire stands in the meadow nest, and the videos of the stories are approved.                       | ⬜      |         |

### M1 commits

1. `tools/storybook/screenshot.cjs`: `--video <webm>` opens the page in a context recording a video at the screen's
   size, and saves it to the path given once the last step has run. It works with `--screen` and `--touch`.
   `.claude/skills/storybook/SKILL.md` gains a step on recording, e.g.: `node tools/storybook/screenshot.cjs
   'story=screen-shop--sell' --screen 390x844 --touch --zoom phone --click 200,600 --wait 800 --video
   build/storybook/shop.webm`.

### M2 commits

1. On `prototype/cooking`, `CookingPrototypeViews` in `screen.adapters.presentation` and `CookingPrototypeStories` in
   `storybook.adapters.presentation`: **Prototype / Cooking** with the stories `a-campfire`, `b-ingredient` and
   `c-inventory`. Each draws the whole game screen with the hero, the viking and a campfire next to the hero, the hero
   storing one bat wing and the viking two, and plays the example above through its own way in. `StorySmokeTest` lists
   them.
2. Videos of the three stories, recorded with `--video` on a 390x844 touch screen, on a private Artifact page, and the
   pick recorded in this plan's Decisions. The ways in not picked go from M4 and the Reference.

### M3 commits

1. `recipe`: `SearchRecipes()` in `recipe.usecases.queries`, exposed by `RecipeApi`.
2. `screen`: `UiMessage.COOKING_TITLE`, `COOKING_COOK`, `COOKING_MISSING`, `COOKING_HEALS`, `ITEM_BUTTONS_COOK`,
   `ITEM_BUTTONS_NO_CAMPFIRE` and `INVENTORY_NOT_AT_A_CAMPFIRE`, in `messages.pot` and `es.po`.
3. `screen`: `CookingPanelView` and its **Screen / Cooking panel** stories.
4. `screen`: `CookingPresenter`, created in `GameScene` after the `ShopPresenter`.

### M4 commits

1. Way in (a): `ExplorationPresenter` opens the cooking panel on A.
2. Way in (b): `InventoryPresenter` offers Cook for an ingredient.
3. Way in (c): `InventoryView` and `InventoryPresenter` show the pot button on the title line.
4. Resources: `campfire-1` in `tessavar.toml`.
5. Videos of the **Screen / Cooking panel** stories and of each way in built, on a private Artifact page.

## Reference

### recipe

- `SearchRecipes()`: every recipe, ordered by dish id, e.g.: `bat-wing-skewer`, then `rat-stew`.

### CookingPanelView

- `CookingPanelView(size, resourcesLoader)`, in the HUD, `HudStyle.CONTENT_WIDTH` wide at `HudStyle.SCREEN_MARGIN`,
  as `ShopView` is. Its header is the owner stepper: ◀, the party member's name, ▶, as in `InventoryView`, swiped
  past `SWIPE_THRESHOLD` too. Under it, one 56 px row per dish.
- `CookingPanelView.Dish(dishId, name, heal, ingredients, isCookable)` and `Ingredient(lootableItemId, stored, count)`.
  A row draws `lootableItem/<dishId>.png` at 2x, the name in `HudFonts.TITLE`, "Heals 20 HP." under it, and on the
  right each ingredient's icon with `stored/count`, in `HudStyle.LOSS` while `stored < count`. A dish that is not
  cookable is drawn faded, its name in `HudStyle.DISABLED_LABEL` and its icons at half alpha, as the faded gold button
  draws its coin.
- `display(owner, dishes)`, `selectDish(index)` and the `Delegate` with `cookingDishSelected(index)` and
  `cookingOwnerStepped(step)`.

### CookingPresenter

- `CookingPresenter(cookingPanelView, battlefieldView, callToActionView, partyApi, inventoryApi, lootableItemApi,
  recipeApi, battleUnitApi, battlefieldApi, effectApi, messages, timeline, eventBus)`.
- `open(battleUnitId, ingredientId = null, onBack)` displays the dishes of `SearchRecipes()`, only those using the
  ingredient when one is given, for the party member's stored items. The heal is the `healing` of the dish's
  `IMMEDIATELY` `HEAL` effect. A dish with no such effect shows no heal line.
- Selecting a dish shows Back and Cook in the call to action. Cook reads Missing and is faded when
  `SearchCookRefusal(battleUnitId, dishId)` is not null.
- Cook calls `cookDish(battleUnitId, dishId)`. On `StoredItemsReplaced` for the displayed party member, the panel
  displays again with the dish still selected, and the cook blinks with `BattlefieldView.blinkBattleUnit`.
- Back closes the panel and calls `onBack`. On `BattleStarted`, the panel closes.

### Way in (a): ExplorationPresenter

- On A, when `SearchAdjacentNpc` finds no npc next to the leader and `IsAdjacentToCampfire(leaderBattleUnitId)`, the
  presenter hides the virtual pad, shows the HUD and the call to action, and opens the cooking panel on the leader.
  Back shows the virtual pad again. An npc next to the leader is still talked to.

### Way in (b): InventoryPresenter

- `selectItem` gives an `INGREDIENT` a primary Cook while exploring, which opens the cooking panel on the inventory's
  party member with that ingredient. Away from a campfire, it reads No campfire and is faded. Back displays the
  inventory again.

### Way in (c): InventoryView and InventoryPresenter

- `InventoryView.Owner` gains `canCook`, and the title line draws a 32 px pot button left of the gold button, faded
  when `canCook` is false, hidden in a battle. `Delegate.cookSelected()` opens the cooking panel on the party member
  displayed. When faded, tapping it reads "Not at a campfire." in the call to action, as `displayGiveGoldRefusal`
  does.

### Resources

- `resources/world/tessavar.toml`: a `[[buildings]]` table `id = "campfire-1"`, `buildingId = "campfire"`, `row = 10`,
  `column = 4`.
- `messages.pot` and `es.po`:

| Key                                    | English                | Spanish                          |
|----------------------------------------|------------------------|----------------------------------|
| `ui.cooking.title`                     | Campfire               | Hoguera                          |
| `ui.cooking.cook`                      | Cook                   | Cocinar                          |
| `ui.cooking.missing`                   | Missing                | Faltan                           |
| `ui.cooking.heals`                     | Heals {heal} HP.       | Cura {heal} PV.                  |
| `ui.itemButtons.cook`                  | Cook                   | Cocinar                          |
| `ui.itemButtons.noCampfire`            | No campfire            | Sin hoguera                      |
| `ui.inventory.notAtACampfire`          | Not at a campfire.     | No estás junto a una hoguera.    |

### Storybook

- `CookingPanelViewStories`: **Screen / Cooking panel** with the stories Can cook (`screen-cooking-panel--can-cook`,
  two bat wings stored), Missing (`--missing`, one bat wing), Dish selected (`--dish-selected`, Back and Cook in the
  call to action) and From an ingredient (`--from-an-ingredient`, only Bat Wing Skewer). Controls: `owner` (text),
  `batWings` and `ratMeat` (int, 0 to 4).
- `StorySmokeTest` lists the new stories.

### Tests

- `SearchRecipesTest`
  - `SearchRecipes should list every recipe ordered by dish id`
- `CookingPanelViewTest`
  - `Display should draw a row per dish with each ingredient's stored and needed count`
  - `Display should draw a dish that can not be cooked faded`
  - `Swipe should step the owner when it passes the threshold`
- `CookingPresenterTest`
  - `Open should list every recipe when no ingredient is given`
  - `Open should list only the dishes using the ingredient when one is given`
  - `SelectDish should show Cook faded and reading Missing when the party member misses an ingredient`
  - `Cook should cook the dish, display the panel again and blink the cook when the party member can cook`
  - `Back should close the panel and go back to where it was opened`
  - `BattleStarted should close the panel when a battle starts while it is open`
- `ExplorationPresenterTest`
  - `PressA should open the cooking panel on the leader when the leader is next to a campfire`
  - `PressA should talk to the npc when the leader is next to both an npc and a campfire`
- `InventoryPresenterTest`
  - `SelectStorageSpace should offer Cook as the primary action when the item is an ingredient and the party is at a campfire`
  - `SelectStorageSpace should offer Cook faded and reading No campfire when the party is not at a campfire` (replaces `SelectStorageSpace should offer no primary action when the item is an ingredient`)
  - `CookSelected should read not at a campfire when the party is not at a campfire`
- `WorldResourcesTest`
  - `Tessavar should place a campfire in the meadow nest`

## Known limitations

- The ways in not picked in M2 are never built, and their sections leave this plan.
- Only Tessavar has a campfire, and the art, the names and the numbers are still the cooking plan's placeholders.
- Nothing tells the player that A cooks next to the campfire, or that the meadow's campfire is one.
- The videos are recorded in the Storybook's software renderer, so the text shows small dots around some letters.

## Changes while building

- **M1, how the video is recorded.** Recording the game's canvas with `captureStream` makes KorGE miss every tap, so
  the video is Chrome's screencast, as Playwright's own videos are, replayed on a blank page into Chrome's webm encoder:
  no ffmpeg is needed. The screencast is at most the screen's size in points, e.g.: 390x844, so on a touch screen the
  page is drawn at one pixel a point while recording, where the game renders 17 frames a second in software, not 5 at
  three.
- **M1, `--record`.** A `--record` step starts the video, e.g.: after `--zoom phone`, so the zoom is left out of it.
- **M1, waits.** The Storybook misses a tap for about a second after the story renders and after a zoom, so the script
  waits 1.5 seconds then, and `--zoom phone` straight after the story renders now works.
