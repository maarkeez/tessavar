# Plan: cooking dishes from bat wings and rat meat at a campfire

> **Status:** built on `main`, the screenshots of M2, M3 and M5 still to be approved.
>
> **Summary:** Today a defeated bat or rat only drops potions or a hammer, and the only way to heal while exploring is
> to buy or loot a potion. E.g.: the hero, at 40/100 health after a fight with three bats, has to walk back to the
> Tessavar alchemist for a 25 gold health elixir. Nothing in the game is ever made from other items. Instead, every
> bat drops bat wings and rats drop rat meat, two **ingredients**, a third loot type. A party member cooks a **dish**
> from its own stored ingredients by following a **recipe**, while the party explores with its leader next to a
> **campfire**, a building. Two recipes ship: 2 bat wings cook a Bat Wing Skewer that heals 20, and 2 rat meat cook a
> Rat Stew that heals 50. Cooking lives in a new `recipe` subdomain, which nothing but `screen` and `world` depends on.
> It changes an inventory only through a generic request to replace stored items, so `inventory` never learns about
> recipes. The terms are in [`GLOSSARY.md`](../../GLOSSARY.md) (Recipe section, Ingredient, Campfire, Replace). To let
> a world hold any number of campfires, every placed building gets its own id and names its definition with
> `buildingId`, which amends [ADR 0020](../adr/0020-the-campaign-is-a-world-like-any-other.md). This plan builds the
> domain and its architecture. The cooking panel, the final art and the numbers come in later visuals and gameplay
> plans.

## Decisions

| Topic            | Decision                                                                                                                                                                                                                                                                                                                                                                                      |
|------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Scope            | The ingredient loot type, 4 lootable items (`bat-wing`, `rat-meat`, `bat-wing-skewer`, `rat-stew`), 2 heal effects, 2 loot tables and 3 loot drops, the `campfire` building, placed buildings with their own id, the inventory's replace, the `recipe` subdomain with 2 recipes, and a `DISH_COOKED` product event. Cooking happens only in tests: no view can cook yet.                      |
| Words            | Recipe, dish and cook, for food only. Chosen over craft, crafting material and product, as the mechanic only makes food. Dish over food or meal, as a dish is countable and only ever cooked.                                                                                                                                                                                                 |
| Ingredient       | A third `LootTypeDto.TypeDto`, `INGREDIENT`, with no section of its own in the item's TOML. An ingredient is stored, given, sold, discarded and dropped like any item, but never consumed or equipped.                                                                                                                                                                                       |
| Dishes           | Consumables like the potions, with dish-specific heals (`bat-wing-skewer-heal` 20, `rat-stew-heal` 50) rather than `low-damage-heal`, so the Heal ability and the dish can be tuned apart. The names, counts and prices are provisional until the visuals and gameplay plans.                                                                                                                 |
| Who cooks        | Any party member, from its own inventory only, while the party explores (`Party.Dto.isExploring`), with its leader adjacent to a campfire. Never in a battle. The CPU never cooks. Chosen over the whole party's inventories, as Give already pools items, and over the cook itself standing next to the campfire, as only the leader is steered.                                         |
| Known recipes    | Every recipe can be cooked from the start. Recipes are game data, so no snapshot changes and the save version stays the same. Chosen over learned recipes, which would need a snapshot and make every save incompatible ([ADR 0011](../adr/0011-no-save-migrations.md)).                                                                                                                     |
| Recipe identity  | One recipe per dish, in `resources/recipe/<dish id>.toml`, identified by its dish id.                                                                                                                                                                                                                                                                                                         |
| Architecture     | A new `recipe` subdomain holds the catalog and `CookDish`, and depends on `shared`, `lootableItem`, `inventory`, `party`, `building` and `telemetry`. Only `screen` and `world` depend on it. Chosen, on the [architecture comparison](https://claude.ai/artifact/BbJ2HV24HD5kRcjZTqQgJ6), over a catalog-only `recipe` with the cooking in `inventory` (B), and over a `[recipe]` block in the dish's own TOML (C), as both make `inventory` depend on `building` and hold the campfire rule. |
| Replace          | `recipe` changes an inventory only through `InventoryEvent.RequestReplaceStoredItems(battleUnitId, lootableItemIdsToUseUp, lootableItemIdsToStore)`, answered by `StoredItemsReplaced`. The request is all-or-nothing. Chosen over a `RequestCook` in `inventory`, which would teach the inventory the word.                                                                              |
| Announcing       | `CookDish` publishes its own `DishCooked(battleUnitId, dishId)` and `TelemetryEvent.RequestRecordDishCooked(lootableItemId)`, the way the screen publishes `RequestRecordGameSaved`. Chosen over telemetry listening to `StoredItemsReplaced`, which loses the meaning, and over `telemetry` depending on `recipe`.                                                                       |
| Refusal          | A query, `SearchCookRefusal`, with `NOT_EXPLORING`, `NOT_AT_A_CAMPFIRE` and `MISSING_INGREDIENTS`, like `SearchBuyRefusal`. `CookDish` throws the matching `RecipeError`. There's no "cook refused" event.                                                                                                                                                                                   |
| Campfire         | A building whose definition says `campfire = true`. `building` answers `IsAdjacentToCampfire(occupantId)`, looking the occupant's tile up with `battlefield`'s `SearchPosition`, so `recipe` needs no `battlefield`. Chosen over the id `campfire` written in the code, and over each recipe listing the buildings it is cooked at.                                                       |
| Placed buildings | Every `[[buildings]]` table names its definition with a required `buildingId`, and its `id` is the placed building's own, e.g. `id = "fortress-1"`, `buildingId = "fortress"`. Any number of buildings of one definition can stand in a world. `World.CURRENT_VERSION` goes to 2. Chosen over defaulting `buildingId` to `id`, to keep the files explicit.                             |
| Campfires placed | None in this plan. The gameplay plan decides where campfires stand.                                                                                                                                                                                                                                                                                                                          |
| Loot             | Provisional: `bat-wing` (weight 10) is added to the bat's `tier-1` drop, a 10 in 35 chance. `rat-meat` (weight 10) is added to the rat's `tier-2`, 10 in 38. The fire, storm and water bats get loot drops listing only `bat-wing`, so they drop a wing on every defeat. The gameplay plan tunes the weights.                                                                          |
| Art              | 16x16 placeholders drawn with the pixel tool ([ADR 0006](../adr/0006-aseprite-sources-drawn-with-the-pixel-tool.md)) for the four items and the campfire, redrawn in the visuals plan.                                                                                                                                                                                                       |
| Storybook        | No new story. **Screen / World Builder HUD › Buildings tab** lists `campfire` after `fortress`. **Screen / Inventory › Full** shows the four new items, as its 12 storage spaces take the first item ids in alphabetical order.                                                                                                                                                             |
| Review           | Not waiting for approval. After M5, screenshots of those two stories and of the five images at 4x go on one private Artifact page.                                                                                                                                                                                                                                                         |
| Tests            | Unit tests for every new domain class, command, query and loader. `SubdomainDependencyArchitectureTest` restricts `recipe` and checks that only `screen` and `world` depend on it. `CookAcceptanceTest` cooks both dishes from looted ingredients.                                                                                                                                        |
| Out of scope     | Any view or button to cook, campfires in the worlds, final names and art, tuned numbers, recipes with several dishes, and cooking in a battle. No ADR: the architecture test guards the boundary.                                                                                                                                                                                            |
| Delivery         | 5 milestones, each green on CI. See [Milestones](#milestones).                                                                                                                                                                                                                                                                                                                              |

For example, the hero at 40/100 health, with the leader next to a campfire:

| Step                                     | Hero's stored items      | Cook refusal          | Hero's health |
|------------------------------------------|--------------------------|-----------------------|---------------|
| Loots two wings from two defeated bats   | `bat-wing`, `bat-wing`   | none                  | 40/100        |
| Cooks a Bat Wing Skewer                  | `bat-wing-skewer`        | none                  | 40/100        |
| Consumes the skewer                      | none                     | none                  | 60/100        |
| Loots one more wing and tries to cook    | `bat-wing`               | `MISSING_INGREDIENTS` | 60/100        |

## Milestones

Each milestone is a few commits straight on `main`, green on CI.

| #  | Milestone        | Done when                                                                                                                                             | Status | Done in  |
|----|------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------|--------|----------|
| M1 | Placed buildings | Every world file is version 2 with a `buildingId` per building, and the world builder places a second fortress beside the first instead of moving it. | ✅      | 3427f2bb |
| M2 | Campfire         | `building/campfire.toml` loads with `campfire = true`, and `IsAdjacentToCampfire` answers for a battle unit next to it.                               | ✅      | c79d9b0c |
| M3 | Ingredients      | Bats drop bat wings and rats drop rat meat, which can be given, sold and discarded but never consumed or equipped.                                    | ✅      | 2013c2d1 |
| M4 | Replace          | `RequestReplaceStoredItems` uses up and stores items in one inventory, or changes nothing.                                                            | ✅      | 3f3ceb69 |
| M5 | Recipes          | `CookAcceptanceTest` cooks both dishes, the product event is recorded, and the architecture test guards `recipe`.                                     | ✅      | db7cc3bb |

### M1 commits

1. `building`: `Building.Dto` and `ResourcesBuildingLoader.BuildingPlacement` gain `buildingId`. The loader reads the
   definition from `catalog[placement.buildingId]`, and `BuildingPlaced` carries both ids. `BattlefieldPresenter` draws
   `building/<buildingId>.png`.
2. `worldBuilder`: `BuildingDto` and `PlacedBuilding` gain `buildingId`, `placeBuilding` places a new building named
   `<buildingId>-<n>` each time, `unknownOccupant` checks `buildingId` against the catalog, `TomlWorldFileCodec` reads
   and writes it, and `WorldBuilderPresenter` draws from it.
3. `world`: `World.CURRENT_VERSION` becomes 2. `tessavar.toml` and `the-drowned-mill.toml` get
   `id = "fortress-1"` and `buildingId = "fortress"`, and every world file gets `version = 2`.
   `docs/contributing/world-file.md` documents `buildingId` and version 2.

### M2 commits

1. `building`: `BuildingDefinition` gains `campfire: Boolean = false`, carried into `Building.Dto.campfire`, and
   `Building.isAdjacentTo(row, column)`.
2. `building`: `IsAdjacentToCampfire(occupantId)` in `building.usecases.queries`, exposed by `BuildingApi`, with
   `SearchPosition` passed from `BattlefieldApi`.
3. Resources: `resources/building/campfire.toml`, plus its art source and a 16x16 placeholder `campfire.png`. The
   **Screen / World Builder HUD › Buildings tab** story lists it.

### M3 commits

1. `lootableItem`: `TypeDto.INGREDIENT`, `LootTypeDto.ingredient()`, `LootType.Ingredient`, and the loader reading
   `type = "INGREDIENT"`. `InventoryPresenter` offers no primary action for an ingredient.
2. Resources: `bat-wing` and `rat-meat` (TOML, art source, placeholder PNG, English and Spanish names), the `bat-wing`
   and `rat-meat` loot tables, the bat's and rat's drops gaining them, and new `fire-bat`, `storm-bat` and `water-bat`
   loot drops.

### M4 commits

1. `inventory.domain`: `Inventory.canReplace` and `Inventory.replace`, `StoredItemsReplaced`,
   `RequestReplaceStoredItems` and `EquippedItemCanNotBeUsedUp`.
2. `inventory`: `ReplaceStoredItems`, `CanReplaceStoredItems`, `OnRequestReplaceStoredItems`, wired in `InventoryApi`.

### M5 commits

1. `recipe.domain`: `Recipe`, `RecipeEvent`, `RecipeError` and `RecipeRepository`.
2. `recipe.usecases` and `recipe.adapters`: `InitialiseRecipes`, `CookDish`, the three queries, `CookRule`,
   `RecipeLoader`, `ResourcesRecipeLoader`, `InMemoryRecipeRepository`, `OnRequestInitialiseRecipes` and `RecipeApi`,
   wired in `GameScene` and `SubdomainApis`. `SetUpGame` requests the recipes.
3. `telemetry`: `RequestRecordDishCooked`, `RecordDishCooked`, `OnRequestRecordDishCooked` and `Name.DISH_COOKED`, in
   the game, `telemetry-collector/src/productEvents.ts` and the contract fixture.
4. Resources: the two dishes, their heals and their two recipes. Then `CookAcceptanceTest` and the architecture test.
5. Screenshots of the stories and the images, on a private Artifact page.

## Reference

### building

- `ResourcesBuildingLoader.BuildingPlacement(id, buildingId, row, column)`: `buildingId` is required. A placement
  whose `buildingId` is not in `resources/building/` fails with the world file:
  `'buildings.buildingId' must be a building of the game, but was 'tower'`.
- `ResourcesBuildingLoader.BuildingDefinition(rows, columns, campfire = false)`.
- `Building.Dto(id, buildingId, row, column, rows, columns, campfire)`: `id` is the placed building's own, the occupant
  id the battlefield knows it by. `buildingId` is its definition.
- `BuildingEvent.BuildingPlaced(id, buildingId, row, column)`. `RequestOccupyTiles` keeps `occupantId = id`.
- `Building.isAdjacentTo(row, column)`: whether the tile is outside the building's area and shares a side with one of
  its tiles. E.g.: a campfire at row 12, column 8 is adjacent to (11, 8), (13, 8), (12, 7) and (12, 9), not to (11, 9).
- `IsAdjacentToCampfire(occupantId)`: true when the occupant stands on a tile adjacent to a building with
  `campfire = true`. It's false when the occupant isn't on the battlefield.
- `PlaceBuildings` keeps skipping a building already in the repository, now by its placed id, so two `campfire`
  buildings both stand.
- `resources/building/campfire.toml`: `rows = 1`, `columns = 1`, `campfire = true`.
- `art/building/campfire.aseprite` and `resources/building/campfire.png`: a 16x16 placeholder, a few logs under a flame.

### worldBuilder

- `WorldBuilder.Dto.BuildingDto(id, buildingId, row, column)` and `PlacedBuilding(id, buildingId, row, column, rows,
  columns)`.
- `placeBuilding(buildingId, ...)` no longer removes the building already placed with that definition. It names the
  new one `<buildingId>-<n>` with the lowest free number, as `placeBattleUnit` does. E.g.: placing two campfires on an
  empty world gives `campfire-1` and `campfire-2`. Placing a building on the top-left tile of one of the same
  definition still does nothing.
- `unknownOccupant` checks each `buildingId` against the catalog. `DUPLICATE_OCCUPANT` keeps checking the placed ids.
- `TomlWorldFileCodec` writes `id`, `buildingId`, `row` and `column` for each `[[buildings]]` table, and reads them
  back.
- `WorldBuilderPresenter` draws each building from `building/<buildingId>.png`.

### world

- `World.CURRENT_VERSION = 2`. A world file of version 1, an exported one or a world builder draft kept by
  `NativeStorageWorldBuilderRepository`, is refused with `OtherWorldVersion`.
- `SetUpGame` publishes `RecipeEvent.RequestInitialiseRecipes` right after
  `LootableItemEvent.RequestInitialiseLootableItems`.
- `resources/world/tessavar.toml` and `the-drowned-mill.toml`: `id = "fortress-1"`, `buildingId = "fortress"`.
  `ashen-pass.toml` has no building. All three are `version = 2`.

### lootableItem

- `LootableItem.Dto.LootTypeDto.TypeDto.INGREDIENT` and `LootTypeDto.ingredient()`, with both `consumable` and
  `equippable` null.
- `LootableItem.LootType.Ingredient`, with no effects.
- `ResourcesLootableItemLoader` reads `type = "INGREDIENT"` with no section.
- `ConsumeItem` and `EquipItem` refuse an ingredient as they refuse any other item of the wrong type
  (`LootableItemNotConsumable`, `LootableItemNotEquippable`).

### Resources

| File                                    | Content                                                                         |
|-----------------------------------------|---------------------------------------------------------------------------------|
| `lootableItem/bat-wing.toml`            | `price = 2`, `type = "INGREDIENT"`                                              |
| `lootableItem/rat-meat.toml`            | `price = 3`, `type = "INGREDIENT"`                                              |
| `lootableItem/bat-wing-skewer.toml`     | `price = 8`, `type = "CONSUMABLE"`, `effectIds = ["bat-wing-skewer-heal"]`      |
| `lootableItem/rat-stew.toml`            | `price = 20`, `type = "CONSUMABLE"`, `effectIds = ["rat-stew-heal"]`            |
| `effect/bat-wing-skewer-heal.toml`      | `HEAL`, `healing = 20`, `IMMEDIATELY`                                           |
| `effect/rat-stew-heal.toml`             | `HEAL`, `healing = 50`, `IMMEDIATELY`                                           |
| `lootTable/bat-wing.toml`               | `bat-wing`, weight 10                                                           |
| `lootTable/rat-meat.toml`               | `rat-meat`, weight 10                                                           |
| `lootDrop/bat.toml`                     | `lootTableIds = ["tier-1", "bat-wing"]`                                         |
| `lootDrop/rat.toml`                     | `lootTableIds = ["tier-2", "rat-meat"]`                                         |
| `lootDrop/fire-bat.toml`                | `lootTableIds = ["bat-wing"]`                                                   |
| `lootDrop/storm-bat.toml`               | `lootTableIds = ["bat-wing"]`                                                   |
| `lootDrop/water-bat.toml`               | `lootTableIds = ["bat-wing"]`                                                   |
| `recipe/bat-wing-skewer.toml`           | `[[ingredients]]` `lootableItemId = "bat-wing"`, `count = 2`                    |
| `recipe/rat-stew.toml`                  | `[[ingredients]]` `lootableItemId = "rat-meat"`, `count = 2`                    |

- Four 16x16 placeholders under `art/lootableItem/` and `resources/lootableItem/`, in the Famicube palette with its
  outline ([ADR 0005](../adr/0005-famicube-palette-and-outline.md)): a wing, a slab of meat, a wing on a stick and a
  bowl.
- `messages.pot` and `es.po` gain:

| Key                                  | English         | Spanish                       |
|--------------------------------------|-----------------|-------------------------------|
| `lootableItem.bat-wing.name`         | Bat Wing        | Ala de murciélago             |
| `lootableItem.rat-meat.name`         | Rat Meat        | Carne de rata                 |
| `lootableItem.bat-wing-skewer.name`  | Bat Wing Skewer | Brocheta de ala de murciélago |
| `lootableItem.rat-stew.name`         | Rat Stew        | Estofado de rata              |

### inventory

- `Inventory.canReplace(lootableItemIdsToUseUp, lootableItemIdsToStore)`: true when every item to use up is stored
  (counting copies, so two `bat-wing` need two stored), none is the last stored copy of an equipped item, and the
  stored items still fit `maximumStorageSpace` afterwards.
- `Inventory.replace(lootableItemIdsToUseUp, lootableItemIdsToStore)`: removes one copy per id to use up, then stores
  the others, and records `StoredItemsReplaced`. It throws `ItemNotStored`, `EquippedItemCanNotBeUsedUp` or
  `NoStorageSpaceLeft` and changes nothing otherwise. Unlike `store`, it never requests the loot drop to take an item
  off a tile.
- `InventoryEvent.RequestReplaceStoredItems(battleUnitId, lootableItemIdsToUseUp, lootableItemIdsToStore)`, handled by
  `OnRequestReplaceStoredItems`, which calls `ReplaceStoredItems`.
- `InventoryEvent.StoredItemsReplaced(battleUnitId, usedUpLootableItemIds, storedLootableItemIds)`. `InventoryPresenter`
  refreshes on it, as on `ItemConsumed`.
- `ReplaceStoredItems(battleUnitId, lootableItemIdsToUseUp, lootableItemIdsToStore)` fails with
  `InventoryLootableItemDoesNotExist` when an id to store is no lootable item.
- `CanReplaceStoredItems(battleUnitId, lootableItemIdsToUseUp, lootableItemIdsToStore)`: false when the battle unit
  has no inventory.
- `InventoryPresenter.selectStorageSpace` offers Give, Sell (in the shop) and Discard for an ingredient, with no
  primary action (`INGREDIENT -> Unit`).

### recipe

#### Domain

- `Recipe(dishId, ingredients)`: `ingredients` maps each ingredient's lootable item id to its count, at least 1.
  `Recipe.create(dto)` records `RecipeCreated(dishId)`. `lootableItemIdsToUseUp()` lists each ingredient once per
  count, e.g.: `["bat-wing", "bat-wing"]`.
- `RecipeEvent`: `RequestInitialiseRecipes`, `RecipeCreated(dishId)` and `DishCooked(battleUnitId, dishId)`.
- `RecipeError`: `RecipeDoesNotExist`, `RecipeLootableItemDoesNotExist`, `DishNotConsumable`, `NotAnIngredient`,
  `IngredientCountNotPositive`, `NotAPartyMember`, `NotExploringTheParty`, `NotAtACampfire` and `MissingIngredients`.
- `Recipe.Dto.CookRefusalDto`: `NOT_EXPLORING`, `NOT_AT_A_CAMPFIRE`, `MISSING_INGREDIENTS`, in that order of checking.

#### Use cases

- `InitialiseRecipes` loads every recipe. It fails when a dish is not a consumable (`DishNotConsumable`), when an
  ingredient is not an `INGREDIENT` (`NotAnIngredient`), or when either is no lootable item.
- `CookRule.refusal(battleUnitId, recipe)` returns `NOT_EXPLORING` unless `SearchParty` shows the party exploring with
  the battle unit in it, `NOT_AT_A_CAMPFIRE` unless `IsAdjacentToCampfire(leaderBattleUnitId)`, and
  `MISSING_INGREDIENTS` unless `CanReplaceStoredItems(battleUnitId, recipe.lootableItemIdsToUseUp(), [dishId])`.
- `CookDish(battleUnitId, dishId)` throws `RecipeDoesNotExist`, `NotAPartyMember` or the error of its refusal.
  Otherwise it publishes, in this order, `RequestReplaceStoredItems(battleUnitId, ["bat-wing", "bat-wing"],
  ["bat-wing-skewer"])`, `DishCooked(battleUnitId, "bat-wing-skewer")` and
  `RequestRecordDishCooked("bat-wing-skewer")`. The refusal is checked first, so the replace can't be refused.
- `SearchRecipeByDishId(dishId)`, `SearchCookableRecipes(battleUnitId)` (the recipes with no refusal, ordered by dish
  id), and `SearchCookRefusal(battleUnitId, dishId)`.

#### Adapters

- `ResourcesRecipeLoader` reads `resources/recipe/<dish id>.toml`, a list of `[[ingredients]]` with `lootableItemId`
  and `count`, and fails with the file when a key is missing.
- `InMemoryRecipeRepository`, `OnRequestInitialiseRecipes`, and `RecipeApi(lootableItemApi, inventoryApi, partyApi,
  buildingApi, eventBus, recipeLoader)`, created in `GameScene` after `InventoryApi` and in `SubdomainApis`.

### telemetry

- `TelemetryEvent.RequestRecordDishCooked(lootableItemId)`, handled by `OnRequestRecordDishCooked`, which calls
  `RecordDishCooked`.
- `ProductEventRecorded.Name.DISH_COOKED`, with `lootableItemId` set to the dish.
- `telemetry-collector/src/productEvents.ts` lists `DISH_COOKED`, and `src/jvmTest/fixtures/telemetry/product-events.json`
  holds one. The collector is deployed before a game build that records it, as a manual step.

### Architecture

- `SubdomainDependencyArchitectureTest.allowedDependencies` gains `"recipe" to setOf("shared", "lootableItem",
  "inventory", "party", "building", "telemetry")`.
- A new `allowedDependents` map, `"recipe" to setOf("screen", "world")`, with a test that fails when any other
  subdomain imports `recipe`.

## Storybook

- `WorldBuilderHudViewStories`: the buildings tab lists `FORTRESS` and a new `CAMPFIRE` (`"campfire"`).
- No new story. **Screen / Inventory › Full** shows `bat-wing`, `bat-wing-skewer`, `rat-meat` and `rat-stew` among its
  12 items.

## Docs

- [ADR 0020](../adr/0020-the-campaign-is-a-world-like-any-other.md) already says a building can stand any number of
  times, each under its own id with its `buildingId`.
- `docs/contributing/world-file.md`: `[[buildings]]` gains the required `buildingId` (accepted values `campfire` and
  `fortress`), `id` becomes the placed building's own id, the line "A building stands at most once in a world" goes,
  and the accepted version becomes `2`.

## Tests

- `ResourcesBuildingLoaderTest`
  - `ResourcesBuildingLoader should decode its section when given a world file, with the size of each building of the catalog` (now with `buildingId`)
  - `ResourcesBuildingLoader should fail with the world file when a building's buildingId is not in the catalog` (replaces `ResourcesBuildingLoader should fail with the world file when a building is not in the catalog`)
  - `ResourcesBuildingLoader should read campfire as false when the definition does not say`
- `BuildingTest`
  - `IsAdjacentTo should be true when the tile shares a side with one of the building's tiles`
  - `IsAdjacentTo should be false when the tile is diagonal to the building or inside it`
- `IsAdjacentToCampfireTest`
  - `IsAdjacentToCampfire should be true when the occupant stands next to a campfire`
  - `IsAdjacentToCampfire should be false when the occupant stands next to a building that is not a campfire`
  - `IsAdjacentToCampfire should be false when the occupant is not on the battlefield`
- `PlaceBuildingsTest`
  - `should place two buildings of the same definition when their ids differ`
- `WorldBuilderTest`
  - `PlaceBuilding should place another building of the same definition, named with the next free number`
  - `Import should reject a world file whose building names no building of the catalog`
- `TomlWorldFileCodecTest`
  - `should write and read back the buildingId of every building`
- `WorldResourcesTest`
  - `Every world file should be of world version 2` (replaces `Every world file should be of world version 1`)
- `ResourcesLootableItemLoaderTest`
  - `should load an ingredient when the type is INGREDIENT, with no section`
- `InventoryTest`
  - `Replace should use up the items and store the others when every item to use up is stored`
  - `Replace should fail and change nothing when an item to use up is not stored as many times as asked`
  - `Replace should fail when it would use up the last copy of an equipped item`
  - `Replace should fail when the stored items would not fit the maximum storage space`
- `ReplaceStoredItemsTest`, `CanReplaceStoredItemsTest` and `OnRequestReplaceStoredItemsTest`
- `RecipeTest`, `InitialiseRecipesTest`, `ResourcesRecipeLoaderTest`, `InMemoryRecipeRepositoryTest` and
  `OnRequestInitialiseRecipesTest`
  - `InitialiseRecipes should fail when the dish is not a consumable`
  - `InitialiseRecipes should fail when an ingredient is not an ingredient`
- `CookDishTest`
  - `CookDish should request the replace, then publish dish cooked and request the product event, when the party member can cook`
  - `CookDish should fail with NotAtACampfire when the leader is not next to a campfire`
  - `CookDish should fail with NotExploringTheParty when the party is in a battle`
  - `CookDish should fail with MissingIngredients when the party member stores one bat wing of the two`
- `SearchCookRefusalTest` and `SearchCookableRecipesTest`
- `InventoryPresenterTest`
  - `SelectStorageSpace should offer no primary action when the item is an ingredient`
- `SubdomainDependencyArchitectureTest`
  - `should only be depended on by the allowed subdomains when they are restricted`
- `CookAcceptanceTest`
  - `should heal the hero by 20 when the hero cooks two looted bat wings at a campfire and consumes the skewer`
  - `should heal the hero by 50 when the hero cooks two rat meat at a campfire and consumes the stew`
- `ProductEventBatchFixtureTest` and the collector's `collector.test.ts` accept `DISH_COOKED`.

## Known limitations

- No view cooks yet: the cooking panel and where it opens belong to the visuals plan.
- No world has a campfire yet, so nobody can cook in a real game until the gameplay plan places them.
- The names, the art, the counts, the prices, the heals and the loot weights are provisional. The elemental bats drop
  a wing on every defeat, and a 50 heal is more than the health elixir's 30.
- Every world builder draft and exported world file of version 1 is refused once M1 lands.

## Changes while building

- M1: a world file of version 1 that holds a building can't be read, as its `[[buildings]]` table has no `buildingId`.
  `TomlWorldFileCodec.decode` then keeps only the file's version, so the import still refuses it with
  `OTHER_WORLD_VERSION` instead of calling it no world. A world builder draft is restored without checking its
  version, as before: a version 1 draft with no building carries over and is saved as version 2. One with a building
  can't be read, so the world builder starts a new world.
- M2: `Building.Dto.campfire` has no default, as an aggregate root's dto declares none. `BuildingImageResourcesTest`
  now checks the image of every building of the catalog rather than of the buildings the campaign places, as no world
  places a campfire yet.
- M3: `LootDropResourcesTest` checks that every bat drops bat wings and the rat rat meat, and `ConsumeItemTest` and
  `EquipItemTest` refuse an ingredient.
- M4: `ReplaceStoredItems` fails with `ItemNotStored` when the battle unit has no inventory, as `DiscardItem` does,
  which the plan left open. `InventoryPresenterTest` gains `RefreshInventory should display the stored items again
  when the battle unit's stored items are replaced while its inventory is displayed`.
- M5: the telemetry commit comes before the use cases, as `CookDish` publishes `RequestRecordDishCooked`.
  `SetUpGame` requests the recipes right after the loot tables. `SearchCookRefusal` fails with `RecipeDoesNotExist`
  when no recipe cooks the dish. `DomainArchitectureTest` now counts 25 aggregate roots, and
  `SnapshotCoverageArchitectureTest` lists `recipe` as read from the resources. `SubdomainApis` takes `recipes`, with
  a `FakeRecipeLoader`, and the use case tests share a `CookMother`. `CookAcceptanceTest` plays the campaign with a
  campfire placed by a `FakeBuildingLoader` next to the hero, as no world has one yet. `TelemetryAcceptanceTest`
  records a `DISH_COOKED`, and the collector's test keeps 14 rows. The dishes cost 12 and 30 gold, which the plan
  left open.
