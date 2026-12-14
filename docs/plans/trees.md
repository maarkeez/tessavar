# Plan: Trees stand alone or share tiles as a forest

> **Status:** built on `main`, the screenshots of M2 and M3 still to be approved.
>
> **Summary:** Today the only buildings are the fortress and the campfire, and the woodland tree drawn under
> `art/drafts` has no place in the game. Two buildings can't share a tile, so 2x2 trees placed side by side leave holes:
> on a forest of 29 tiles, 5 trees fit and 9 tiles stay open to walk on. Instead, a tree is a building that can share its
> tiles with other trees: one stands alone as any other building, and many, in staggered rows that overlap, cover those 29
> tiles with 13 trees and look like a forest, with the same image. The world builder places them one by one or fills an
> area with them. Buildings also stay off the tiles a quest uses, as today a fortress placed on one makes the game fail
> when it starts. The options it was picked from are in the doc
> [Trees and forests on the battlefield](https://claude.ai/artifact/XQBH8wJxpj1HwhAYB4L2hM), and it builds on the plan
> [Decorations lie on the tiles of a world](decorations.md).

## Decisions

| Topic            | Decision                                                                                                                                                                                                                                                                                               |
|------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Scope            | Trees in the game and in the world builder, the `woodland-tree`, buildings drawn at 32 pixels per tile, and quest tiles kept free.                                                                                                                                                                     |
| Concept          | Tree is the only new term: a building whose toml says `tree = true`, as the campfire's says `campfire = true`. Chosen over a forest, as a lone tree is not one, and one table could hold trees scattered over the world.                                                                               |
| Sharing tiles    | Trees of any kind share tiles with each other, never with another building, a battle unit or an npc. Two trees can't have the same top-left tile, as one would hide the other.                                                                                                                         |
| Occupant         | A tile keeps at most one occupant: the first tree on it, from the top row down and from left to right. The others only cover it. Chosen over several occupants per tile, as trees never leave, so nothing in play would change.                                                                        |
| Drawing          | Each tree draws a building piece on each of its tiles, from back to front: by row, then by column. No new art. Chosen over a sheet of 16 pieces per forest, which repeats every tile, reads as a hedge, and has to be drawn for every kind of tree.                                                    |
| Image size       | 32 pixels per tile for every building, the hero's pixel size. The fortress and the campfire are scaled by 2, so they look the same.                                                                                                                                                                    |
| World file       | An optional `[[trees]]` table per kind, with its `buildingId` and its `tiles`, the top-left tile of each tree. World version 2 stays. Chosen over a `[[buildings]]` table per tree, as a filled area of 10x10 tiles holds 41 trees: about 250 lines.                                                   |
| One way to write | A tree goes in `[[trees]]` and any other building in `[[buildings]]`. The world builder rejects an import that mixes them, and the game fails to load it. Chosen over accepting both, so sharing tiles is checked in one place.                                                                        |
| Place            | The tapped tile is the tree's top-left tile, as for any building, also over other trees.                                                                                                                                                                                                               |
| Erase            | Takes the front tree off the tapped tile: the one with the lowest top-left tile, or the rightmost of two on the same row. One tree per tap. Chosen over erasing every tree on the tile, as what is seen in front is what goes.                                                                         |
| Fill             | Enabled on the Buildings tab only while a tree is selected. It places trees over the connected area of one terrain as one edit, around battle units, npcs, other buildings and quest tiles, and keeps the trees already there. Where no tree fits, such as a strip 1 tile wide, nothing happens.       |
| Quest tiles      | The start tiles of a quest and the tiles of its visit tasks are in the world, occupiable, and hold no building. Placing a building, painting or filling terrain, picking a quest tile and importing are rejected with a message when they would break it. Battle units and npcs can still stand there. |
| Architecture     | `building` places trees, `battlefield` occupies a list of tiles, `screen` draws, `worldBuilder` edits. No new subdomain and no new dependency. No ADR: the reasons are here.                                                                                                                           |
| Storybook        | Two new stories: **Screen / Battlefield › Trees** and **Screen / World builder HUD › Tree selected**.                                                                                                                                                                                                  |
| Tests            | Unit tests per class, view tests, resource tests, one acceptance test, and end-to-end tests of placing and filling trees and playtesting them.                                                                                                                                                         |
| Screenshots      | All at the end of M3, approved once, as for decorations.                                                                                                                                                                                                                                               |
| Out of scope     | Trees in the shipped worlds, which the user places in the world builder, a tree for sand, more kinds of trees, a check for a hero shut in by trees, and saves that survive a world gaining buildings.                                                                                                  |
| Delivery         | 3 milestones, each green on CI. See [Milestones](#milestones).                                                                                                                                                                                                                                         |

For example, Fill with the woodland tree on an area of 3 rows and 4 columns, with its top-left tile on 0,0. It first
tries the top-left tiles whose row and column add up to an even number, then the others, and places a tree only where
it covers a bare tile:

| Order | Top-left tile | Bare tiles it covers | Tiles it occupies in the game |
|-------|---------------|----------------------|-------------------------------|
| 1     | 0,0           | 0,0 0,1 1,0 1,1      | 0,0 0,1 1,0 1,1               |
| 2     | 0,2           | 0,2 0,3 1,2 1,3      | 0,2 0,3 1,2 1,3               |
| 3     | 1,1           | 2,1 2,2              | 2,2                           |
| -     | 0,1           | none, so no tree     |                               |
| 4     | 1,0           | 2,0                  | 2,0 2,1                       |
| 5     | 1,2           | 2,3                  | 2,3                           |

The game places them by row and column instead, so the tree on 1,0 occupies 2,1 before the one on 1,1 does.

## Milestones

Each milestone is a few commits straight on `main`, green on CI.

| #  | Milestone                      | Done when                                                                                                                       | Status | Done in  |
|----|--------------------------------|---------------------------------------------------------------------------------------------------------------------------------|--------|----------|
| M1 | Quest tiles stay free          | The world builder rejects the four ways to block a quest tile, each with its message.                                           | ✅      | 7f5124cb |
| M2 | The game draws trees           | A world file with `[[trees]]` shows its trees in the game, sharing tiles and blocking them, and the **Trees** story shows them. | ✅      | 4ba189e2 |
| M3 | The world builder places trees | Trees are placed, filled, erased, undone, resized, imported, exported and playtested, and the screenshots are approved.         | ✅      | 5addade5 |

### M1 commits

1. Reject placing a building, painting and filling on a quest tile, with their message.
2. Reject picking a blocked quest tile, and importing a world with one, with their messages.

### M2 commits

1. Draw buildings at 32 pixels per tile: `BattlefieldView`, `BuildingImageResourcesTest`, and the fortress and the campfire scaled by 2.
2. Let the battlefield occupy a list of tiles instead of a rectangle.
3. Put the woodland tree in the game: its source, its PNG and its toml, `Building` and `PlaceBuildings` with trees, and `ResourcesBuildingLoader` reading `[[trees]]`. `ResourcesCatalog` leaves trees out until M3, so the world builder can't write one under `[[buildings]]`, and keeps `[[trees]]` as it does any table it doesn't know.
4. Draw trees that share a tile from back to front, with the **Trees** story, and document `[[trees]]`.

### M3 commits

1. The world builder holds trees: its domain, its catalog, its world file codec and the import message.
2. Fill with trees: `WorldBuilder.fillTrees` and the `FillTrees` use case.
3. Place, fill and erase them on the **Buildings** tab: `WorldBuilderHudView`, `WorldBuilderPresenter`, the **Tree selected** story and the end-to-end tests.
4. Take the screenshots, share them for approval, and fix what they show.

## Reference

### battlefield

- `RequestOccupyTiles(occupantId, tiles: List<PositionDto>)` replaces its `row`, `column`, `rows` and `columns`, and so do `OccupyTiles` and `Battlefield.occupyTiles(positions, occupantId)`. It still fails, occupying none, when a tile is occupied.

### building

- `Building.Dto` gains `tree: Boolean`, and `Building.isTree()` tells it.
- `Building.place(dto, tilesOfTrees: Set<TileDto> = emptySet())` requests to occupy only the tiles that aren't in `tilesOfTrees`, row by row, and requests nothing when none is left. `BuildingPlaced` doesn't change.
- `PlaceBuildings` places the buildings first, then the trees by row and column. It gives each tree the tiles of the trees placed before it. A tree on the tile of a fortress fails as two buildings do today.
- `ResourcesBuildingLoader` reads `[[trees]]` too, and `tree` in `BuildingDefinition`, `false` by default. Each tree gets the id `<buildingId>-<row>-<column>`, e.g.: `woodland-tree-2-5`. It fails, naming the world file, when a `buildingId` of `[[trees]]` is not a tree, when one of `[[buildings]]` is, or when a tile is not `[row, column]`.

### screen

- `BattlefieldView.TILE_PIXEL_SIZE` is 32.
- `BattlefieldView.displayBuilding` adds its building piece above the ones already on the tile, and still under dropped items and battle units. It crops each piece of an image once and keeps it. `BattlefieldPresenter` doesn't change, as `BuildingPlaced` events arrive from back to front.
- `WorldBuilderHudView.displayBuildings(buildings, fillableIds: Set<String>)`: Fill is enabled on the **Buildings** tab while the building selected is one of `fillableIds`, the trees. `selectBuilding` updates it.
- `WorldBuilderPresenter`:
  - `fill` on the **Buildings** tab calls `fillTrees`. Selecting a building that isn't a tree, or a tab that can't be filled, takes Paint back.
  - `displayWorld` displays the trees after the buildings. `TreesFilled` draws the whole world again, as `OccupantPlaced` does.
  - The new rejections display the messages below.

### worldBuilder

M1:

- `WorldBuilder` finds the tiles of its quests: the `startTiles` and the `tiles` of every task.
  - `placeBuilding` is rejected with the new `OccupantPlaceRejected.Reason.QUEST_TILE`.
  - `paint` and `fill` publish the new `QuestTilePaintRejected(row, column, terrainId)` when the terrain can't be occupied and a tile painted is a quest's.
  - `editQuest(edited, isOccupiable)` is rejected with the new `QuestRejected.Reason.BLOCKED_TILE` when a tile it adds holds a building or can't be occupied. The `EditQuest` use case gains `SearchTerrainById`.
  - `import` is rejected with the new `WorldImportRejected.Reason.BLOCKED_QUEST_TILE` and its `questId`, also when the tile is out of the world.

M3:

- `Occupants` holds its trees beside its buildings. `Dto` and `WorldFileDto` gain `trees: List<TreeDto>`, `TreeDto(buildingId, row, column)`, by row and column. `CatalogBuildingDto` gains `tree: Boolean`, which `ResourcesCatalog` reads, and no longer leaves trees out.
- `placeBuilding` places a tree when the catalog says it is one, also on tiles of other trees. It does nothing when the same tree is already there, and is rejected with `NOT_VACANT` when one of another kind has that top-left tile.
- `fillTrees(buildingId, row, column, catalog, isOccupiable)` takes as candidates the top-left tiles whose tree lies whole in `Tiles.connectedArea`, off every other occupant and quest tile. It goes over them by row and column, first those whose row and column add up to an even number, then the rest, and places a tree where it covers a tile no tree does. It publishes `TreesFilled(buildingId, row, column, treeCount)`, or nothing when it places none. On a terrain nothing can stand on, it is rejected with `NOT_OCCUPIABLE`. Its use case is `FillTrees`.
- `erase` takes the front tree when no battle unit, npc or other building is on the tile, before any decoration.
- `resize` drops the trees that no longer fit, and `restore` those the catalog no longer has.
- `import` is rejected with the new `Reason.WRONG_TABLE` for a tree in `[[buildings]]` or another building in `[[trees]]`, with `DUPLICATE_OCCUPANT` for a tree listed twice, and with `MISPLACED_OCCUPANT` for two kinds on one top-left tile, or a tree on a tile it can't share.
- `TomlWorldFileCodec` reads and writes `[[trees]]` after the buildings, one table per kind in the order of their ids, with one line of text per row of the world. `[[trees]]` joins `editedTables`. E.g.:

```toml
[[trees]]
buildingId = "woodland-tree"
tiles = [
    [1, 1], [1, 3], [1, 5],
    [2, 2], [2, 4],
    [9, 12],
]
```

### Resources and player text

- `art/drafts/woodland-tree.aseprite` moves to `art/building/`, exported to `resources/building/woodland-tree.png`, 64x64. Its draft PNG is deleted.
- `resources/building/woodland-tree.toml`: `rows = 2`, `columns = 2`, `tree = true`.
- `fortress.png` becomes 128x128 and `campfire.png` 32x32, with every layer of their sources scaled by 2, each pixel becoming 2x2.
- `messages.pot` and `es.po` gain:

| Key                                | English                                                                                   | Spanish                                                                                                     | Milestone |
|------------------------------------|-------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------|-----------|
| `ui.worldBuilder.questTile`        | A quest uses this tile, so it must stay free                                              | Una misión usa esta casilla, así que debe quedar libre                                                      | M1        |
| `ui.worldBuilder.blockedTile`      | The party can't step on this tile                                                         | El grupo no puede pisar esta casilla                                                                        | M1        |
| `ui.worldBuilder.blockedQuestTile` | The quest {quest} uses a tile the party can't step on                                     | La misión {quest} usa una casilla que el grupo no puede pisar                                               | M1        |
| `ui.worldBuilder.wrongTable`       | {occupant} is in the wrong table: trees go in [[trees]], other buildings in [[buildings]] | {occupant} está en la tabla equivocada: los árboles van en [[trees]] y los demás edificios en [[buildings]] | M3        |

### Storybook

- `BattlefieldViewStories`: the **Trees** story (`screen-battlefield--trees`), on a map of its own, all grass: a lone tree, a forest, and the hero between them. A new `map` control (`enum`: `TINY`, `WOODLAND`) picks the map; the other stories keep `TINY`.
- `WorldBuilderHudViewStories`: the **Tree selected** story (`screen-world-builder-hud--tree-selected`), the card open on the **Buildings** tab with the tree framed and Fill enabled, through a new `selectedBuilding` control (`pick`). **Buildings tab** gains the tree, and keeps the fortress selected and Fill disabled.
- `StorySmokeTest` lists the two new stories.

### Docs

- `GLOSSARY.md` already has Tree, and the wider Fill and Rejected.
- [The world file reference](../contributing/world-file.md): the `[[trees]]` table, trees sharing tiles under *Occupied tiles*, and the tiles of a quest being free. It also says that a commit adding trees or other buildings to a shipped world raises `Save.SAVE_VERSION`.
- [The ALttP tree style](../art/alttp-tree-style.md) and the `draw-tree` skill: the woodland tree is in the game, with its links moved, a new tree's toml says `tree = true`, and buildings are 32 pixels per tile.
- The `pixel-art` skill and [CONTRIBUTING](../../CONTRIBUTING.md): buildings are 32 pixels per tile.

### Tests

M1:

- `WorldBuilderTest`
  - `WorldBuilder should reject placing a building when it would stand on a tile a quest uses`
  - `WorldBuilder should place a battle unit when its tile is one a quest uses`
  - `WorldBuilder should reject painting or filling a terrain nothing can stand on when a quest uses one of the tiles`
  - `WorldBuilder should reject the quest edited when a tile it adds holds a building or can not be occupied`
  - `WorldBuilder should reject the import with the quest when one of its tiles holds a building, can not be occupied or is out of the world`
- `WorldBuilderPresenterTest`
  - `OccupantPlaceRejected should display why when a quest uses the tile`
  - `QuestTilePaintRejected should display why when void is painted on a tile a quest uses`
  - `QuestRejected should display why when the tile picked holds a building`
  - `Import should display the quest when one of its tiles is blocked`

M2:

- `BattlefieldTest`, `OnRequestOccupyTilesTest`, `BuildingTest` and `PlaceBuildingsTest`: their tests take the list of tiles.
- `BuildingTest`
  - `Place should request to occupy only the tiles no other tree is on when the building is a tree`
  - `Place should request to occupy nothing when other trees are on all its tiles`
- `PlaceBuildingsTest`
  - `should place the trees after the buildings, from back to front, each occupying the tiles no tree occupies yet`
- `ResourcesBuildingLoaderTest`
  - `ResourcesBuildingLoader should decode the trees of a world file, each named after its kind and its top-left tile`
  - `ResourcesBuildingLoader should fail with the world file when a tree is in the buildings or another building is in the trees`
  - `ResourcesBuildingLoader should fail with the world file when the tile of a tree is not a row and a column`
- `BuildingImageResourcesTest`
  - `should find the image of every building of the catalog in the resources, of 32 pixels per tile` (replaces the one of 16 pixels per tile)
- `BattlefieldViewTest`
  - `DisplayBuilding should draw the later tree over the earlier one when they share a tile`
- `TreeAcceptanceTest`
  - `should not let the party step onto any tile of trees that share tiles`
- `PlaytestEndToEndTest`
  - `should draw the trees of the world when it is playtested`

M3:

- `WorldBuilderTest`
  - `PlaceBuilding should place a tree on the tiles of other trees, of any kind`
  - `PlaceBuilding should reject a tree when another building, a battle unit or an npc stands on one of its tiles`
  - `PlaceBuilding should reject a tree when one of another kind has the same top-left tile`
  - `FillTrees should cover the connected area of one terrain with trees in staggered rows, as one edit`
  - `FillTrees should place trees around the occupants and the tiles a quest uses, keeping the trees already there`
  - `FillTrees should announce nothing when no tree fits or the area is full of trees`
  - `WorldBuilder should erase the front tree first when trees share the tile erased, and undo bring it back`
  - `WorldBuilder should take away what no longer fits when it is resized` also checks the trees
  - `WorldBuilder should import the trees of a world file, sharing tiles`
  - `WorldBuilder should reject the import when a tree is in the buildings or another building is in the trees`
  - `WorldBuilder should reject the import with the tree when it is listed twice or stands on a tile it can not share`
- `FillTreesTest`: saves and publishes, and fails when the world has not been created.
- `TomlWorldFileCodecTest`
  - `TomlWorldFileCodec should write the trees by kind, their tiles sorted with a line per row, and read them back`
- `ResourcesCatalogTest`: its test also lists the woodland tree, as a tree.
- `WorldBuilderHudViewTest`
  - `SelectBuilding should enable Fill only when the building selected can be filled with`
- `WorldBuilderPresenterTest`
  - `TileSelected should fill the area with trees when Fill is selected on the Buildings tab with a tree`
  - `BuildingSelected should take Paint back from Fill when the building selected is not a tree`
  - `Import should display the building when it is in the wrong table`
- `WorldBuilderEndToEndTest`
  - `should fill the area with trees when a tile is tapped with a tree and the fill tool`

## Known limitations

- The same crown repeats over a whole forest until a second kind of tree is drawn.
- The shadow of the tree is green, so on sand it looks like a patch of grass. The shipped worlds have 4, 14 and 21 grass tiles: paint grass under the trees.
- Trees can shut the hero in, or cut off an npc or a quest tile, as water, void and buildings already can.
- A save keeps which tiles are occupied. One made before its world gained trees would show them and let units walk through, so the commit adding them raises `Save.SAVE_VERSION`, which makes every earlier save incompatible ([ADR 0011](../adr/0011-no-save-migrations.md)).
- A world already kept in the world builder with a building on a quest tile stays broken until the building is erased.
- The world builder draws the whole world again after placing, erasing or filling, as today, so a tap may feel slow in a big world with thousands of trees.

## Changes while building

- `Building.isTree()` was not added, as nothing asks for it: `PlaceBuildings` tells the trees by their `Dto.tree`. `Building.tiles()` was, to gather the tiles of the trees placed, so `tilesOfTrees` is a `Set<PositionDto>`.
- The `layer` control of `BattlefieldViewStories` became a `pick`, on one row: with the new `map` control, its five options pushed the controls over the actions, which `StorySmokeTest` forbids.
- An import is rejected naming the tree by its kind and its top-left tile, e.g.: `woodland-tree-2-5 does not stand on a free tile it can stand on`, as the kind alone would not tell which of hundreds it is.
- The world builder draws its trees since the first commit of M3, not the third, so no commit places trees that can't be seen. M3 has three commits, as the screenshots showed nothing to fix.
- The world file reference has a new section, *Changing a world of the game*, for raising `Save.SAVE_VERSION`.
- Three more tests: `FillTrees` on a terrain nothing can stand on, placing anything else where a tree stands, and a tree's tile that is not a row and a column in the world builder.
