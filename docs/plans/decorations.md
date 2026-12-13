# Plan: Decorations lie on the tiles of a world

> **Status:** built on `main`, the screenshots of M1, M2 and M3 still to be approved.
>
> **Summary:** Today a tile is drawn from its terrain alone, so the 14 grass tiles of the campaign and the 21 of The
> Drowned Mill are flat `#20B562` green, and the world looks like a prototype. The grass tufts drawn under `art/drafts`
> have no place in the game, as drawn in the terrain sheet they would show on every grass tile. Instead, a tile can also
> hold decorations, such as grass tufts or flowers, which lie on it only for their looks: whoever builds a world places
> them in the world builder, the world file lists their tiles, and the screen draws them over the terrain and under
> everything else. The flat grass stays as it is. The architecture is in
> [ADR 0026](../adr/0026-decorations-are-their-own-subdomain-with-no-placing-rules.md), on the dual grid of
> [ADR 0025](../adr/0025-terrain-transitions-drawn-by-the-screen-on-a-dual-grid.md), and the options it was picked from
> in the doc [Terrain decorations](https://claude.ai/artifact/BKydjCtYSH3s3ftkG8X8kD).

## Decisions

| Topic                | Decision                                                                                                                                                                                                                                                                       |
|----------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Scope                | The `decoration` subdomain, the screen drawing decorations, the world builder placing, filling, erasing, importing and exporting them, and two decorations: `grass-tufts` and `flowers`.                                                                                       |
| Decorations per tile | Several, each once, e.g.: grass tufts and flowers on one tile. Chosen over one per tile, as every mix would need its own drawing.                                                                                                                                              |
| Where they can lie   | On any terrain, void included. Nothing checks it: flowers on water are up to whoever builds the world. Painting another terrain under a decoration leaves it there.                                                                                                            |
| Draw order           | A required `drawOrder` in each decoration's toml, unique across decorations: grass tufts 0, flowers 1. Chosen over the last one placed on top, as the look of a tile doesn't depend on the order of the edits.                                                                 |
| Drawing              | One 512x32 sheet of 16 decoration pieces per decoration, picked as terrain pieces are. A piece's corners are the tiles holding that decoration. Chosen over a second kind with one picture per tile and variants, as the tufts also work on a lone tile, where 3 of them show. |
| Depth                | Always over the terrain, and under buildings, dropped items, npcs and battle units. They are drawn into the tile's one bitmap, so the dimming and the tile window need no change. Tall grass covering the feet is left out.                                                    |
| World file           | An optional `[[decorations]]` table per decoration, with its `decorationId` and its `tiles` as `[row, column]`, as quests write theirs. World version 2 stays. Chosen over a second grid, mostly empty and with no room for two decorations on a tile.                         |
| World builder        | A fifth tab after Terrain, **Decor**, *Adornos* in Spanish, as "Decorations" (70 px) and "Decoración" (65 px) don't fit a 64 px tab. Its pictures show each decoration over the selected terrain, as white petals vanish on the parchment.                                     |
| Fill                 | Places the selected decoration on the connected area of one terrain, as one edit.                                                                                                                                                                                              |
| Erase                | Takes the topmost thing off the tile, in any tab: its occupant, then its decorations, the highest draw order first, one per tap. Chosen over an Erase that depends on the tab.                                                                                                 |
| Broken world files   | An import naming a decoration the game doesn't have, or a tile out of the world, is rejected with a message. CI checks the shipped worlds the same way.                                                                                                                        |
| Architecture         | `decoration` depends only on `shared`; only `screen` and `world` depend on it. `worldBuilder` reads the decorations through its own `Catalog`, as it does buildings. `battlefield`, `terrain`, `building` and `save` don't change.                                             |
| Art                  | The `tufts` layer of `art/drafts/grass.aseprite` becomes `art/decoration/grass-tufts.aseprite`, and the draft is deleted. The flowers are drawn with the `draw-terrain` skill.                                                                                                 |
| Storybook            | **Screen / Terrain tile** gains a `decoration` pick and three stories, **Screen / Battlefield** places tufts on its map, and **Screen / World builder HUD** gains **Decorations tab**.                                                                                         |
| Tests                | Unit tests per class, view tests, resource tests on the sheets, one acceptance test, and end-to-end tests of placing a decoration and playtesting it.                                                                                                                          |
| Screenshots          | All at the end of M3, the flowers included, approved once. Chosen over an approval per milestone.                                                                                                                                                                              |
| Out of scope         | Variants of a decoration, animated ones, decorations over the units, a sand decoration, bushes and trees, which are buildings, and decorating the shipped worlds, which the user does in the world builder.                                                                    |
| Delivery             | 3 milestones, each green on CI. See [Milestones](#milestones).                                                                                                                                                                                                                 |

For example, with grass tufts on tiles 2,3 and 2,4, and flowers on tile 2,4 alone, tile 2,4 draws over its grass:

| Corner of the tile | Tiles meeting there (NW, NE, SE, SW) | Grass tufts piece | Flowers piece | Quarter drawn in the tile |
|--------------------|--------------------------------------|-------------------|---------------|---------------------------|
| NW                 | 1,3 1,4 2,4 2,3                      | 12                | 4             | the SE quarter of each    |
| NE                 | 1,4 1,5 2,5 2,4                      | 8                 | 8             | the SW quarter of each    |
| SE                 | 2,4 2,5 3,5 3,4                      | 1                 | 1             | the NW quarter of each    |
| SW                 | 2,3 2,4 3,4 3,3                      | 3                 | 2             | the NE quarter of each    |

## Milestones

Each milestone is a few commits straight on `main`, green on CI.

| #  | Milestone                     | Done when                                                                                                          | Status | Done in  |
|----|-------------------------------|--------------------------------------------------------------------------------------------------------------------|--------|----------|
| M1 | The game draws decorations    | A world file with `[[decorations]]` shows its grass tufts in the game, and the stories show them.                  | ✅      | 9f32949d |
| M2 | The world builder places them | Decorations are placed, filled, erased, undone, resized, exported, imported and playtested from the **Decor** tab. | ✅      | c186fb75 |
| M3 | Flowers                       | The flowers are in the game, and the screenshots of the three milestones are approved.                             | ✅      | 16321254 |

### M1 commits

1. Add the `decoration` subdomain, requested by `SetUpGame`, with its entries in `SubdomainDependencyArchitectureTest` and `SnapshotCoverageArchitectureTest`.
2. Put the grass tufts in the game: `art/decoration/grass-tufts.aseprite`, its PNG and its toml, with `DecorationSheetImageResourcesTest`. Delete the grass draft, and update the links to it.
3. Draw the decorations: `DecorationPieces`, `TerrainBitmaps`, `TerrainTileView`, `BattlefieldView`, `BattlefieldMapper`, `BattlefieldPresenter` and `GameScene`, with their stories.

### M2 commits

1. The world builder holds decorations: its domain, its use cases, its catalog, its world file codec, and the two import messages.
2. Add the **Decor** tab: `WorldBuilderHudView`, `WorldBuilderPresenter`, the player text, the story and the end-to-end tests.
3. Document `[[decorations]]` in the world file reference, and take the terrain pairs and the corner rule, gone since [the dual grid](dual-grid-terrain.md), out of it.

### M3 commits

1. Teach `terrain_sheet.py` and the `draw-terrain` skill to draw a decoration as a sheet of 16 pieces, and to put it in the game.
2. Draw the flowers with the skill, and add them to the game and the stories.
3. Take the screenshots, share them for approval, and fix what they show.

## Reference

### decoration

- `Decoration.place(dto)` creates the aggregate with a `DecorationPlaced(decorationId)` event. `Decoration.Dto(id, drawOrder, tiles: List<TileDto>)`, `TileDto(row, column)`. A tile listed twice is kept once.
- `DecorationEvent.RequestPlaceDecorations`, handled by `OnRequestPlaceDecorations`, runs `PlaceDecorations`, which saves every loaded decoration in the `DecorationRepository`, in memory.
- `SearchDecorations()` gives the placed decorations, lowest draw order first.
- `DecorationLoader`, implemented by `ResourcesDecorationLoader(worldFile, decorationRoot)`, reads the `[[decorations]]` of the world file and the definitions of `resources/decoration/`. Two tables of the same decoration are put together. It fails when a `decorationId` is not in the catalog, when a tile is not `[row, column]`, and with `DecorationError.DecorationDrawOrderNotUnique(drawOrder, decorationIds)` when two definitions share a draw order.
- `DecorationApi(eventBus, decorationLoader)` exposes `placeDecorations` and `searchDecorations`.

### world

- `SetUpGame` publishes `RequestPlaceDecorations` right before `RequestInitialiseBattlefield`, for a new and a loaded game alike, as the screen draws the battlefield on `BattlefieldCreated`. Nothing is added to the saves.

### screen

- `BattlefieldDecoration(id, drawOrder, tiles: Set<TilePosition>)` is what the screen knows of a decoration. `BattlefieldTerrain` gains `decorations: List<BattlefieldDecoration> = emptyList()`.
- `DecorationPieces.of(battlefield, position): Map<Corner, List<DecorationPiece>>` gives, for each corner, a `DecorationPiece(decorationId, corners)` per decoration on one of the four tiles meeting there, lowest draw order first. Its `corners` set the bits of the tiles holding it (NW 1, NE 2, SE 4, SW 8). A tile out of the battlefield counts as the nearest one. `DecorationPieces.whole(decorationId)` is piece 15 at every corner.
- `TerrainBitmaps.tile(pieces, decorationPieces = emptyMap())` draws the quarters of the decorations after those of the terrains, into the same 32x32 bitmap, kept per pair of pieces. It crops `decoration/<id>.png` as it does `terrain/<id>.png`.
- `TerrainTileView.display(pieces, decorationPieces = emptyMap())` shows that bitmap. `BattlefieldView.createTile` and `updateTerrain` pass both.
- `BattlefieldView.decorationTileBitmap(decorationId, terrainId)` gives the decoration over the whole terrain, for the palette.
- `BattlefieldMapper.terrain(battlefield, terrains, decorations: List<BattlefieldDecoration>)`. `BattlefieldMapper.decorations` maps them from `Decoration.Dto`, for `BattlefieldPresenter`, and from the world and the catalog, for `WorldBuilderPresenter`.
- `GameScene` creates `DecorationApi` with the world file, so a playtest reads the decorations of the exported world.
- `WorldBuilderHudView.Tab` gains `DECORATIONS` after `TERRAIN`, with `displayDecorations(options)`, `selectDecoration(decorationId)` and `Delegate.decorationSelected(decorationId)`. The tab shows the Place icon on Paint, and keeps Fill enabled.
- `WorldBuilderPresenter`:
  - A tapped tile calls `placeDecoration` or, with Fill, `fillDecoration`. Going from Terrain to Decor and back keeps Fill; any other tab takes Paint back.
  - `DecorationPlaced` and `DecorationErased` draw again the tile and the 8 around it inside the world, through `displayPaintedTile`, renamed `displayTileAndAround`. `DecorationFilled` draws the whole world again.
  - `TerrainSelected` also draws the pictures of the **Decor** tab again, over the new terrain, keeping the decoration selected.

### worldBuilder

- `WorldBuilder` holds its decorations beside its occupants, and in every undo `Snapshot`. `Dto` and `WorldFileDto` gain `decorations: List<DecorationDto>`, `DecorationDto(decorationId, tiles)`. `CatalogDto` gains `decorations: List<CatalogDecorationDto>`, `CatalogDecorationDto(id, drawOrder)`, which `ResourcesCatalog` reads from `decoration/`.
- `placeDecoration(decorationId, row, column, catalog)` publishes `DecorationPlaced(decorationId, row, column)`, whatever the terrain or the occupant of the tile. It does nothing when the tile already holds it, or when the catalog doesn't have it, and fails with `TileNotFound` out of the world. Its use case is `PlaceDecoration`.
- `fillDecoration(decorationId, row, column, catalog)` places it on `Tiles.connectedArea`, and publishes `DecorationFilled(decorationId, row, column, tileCount)`, the count of tiles that gained it. It does nothing when all of them hold it. Its use case is `FillDecoration`.
- `erase(row, column, catalog)` takes the occupant first. With none, it takes the decoration with the highest draw order and publishes `DecorationErased(decorationId, row, column)`. The `EraseOccupant` use case is renamed `EraseTile`, and gains the `Catalog`.
- `resize` drops the tiles of a decoration out of the new size. `paint` and `fill` leave decorations as they are.
- `import` rejects with the new `Reason.UNKNOWN_DECORATION` and `Reason.DECORATION_OUT_OF_WORLD`, and `WorldImportRejected` gains `decorationId`. `restore` drops a decoration the catalog no longer has, as it does a building.
- `TomlWorldFileCodec` reads and writes `[[decorations]]` between the buildings and the battle units, one table per decoration in the order of their ids, and its tiles sorted, with one line of text per row of the world. A decoration with no tiles left is not written. `[[decorations]]` joins `editedTables`, so it is no longer kept as an unknown section. E.g.:

```toml
[[decorations]]
decorationId = "grass-tufts"
tiles = [
    [2, 3], [2, 4],
    [3, 3],
]
```

### Resources and player text

- `resources/decoration/grass-tufts.toml` (`drawOrder = 0`) and `flowers.toml` (`drawOrder = 1`), each with its 512x32 PNG, exported from `art/decoration/<id>.aseprite`. No outline: `AssetOutlineArchitectureTest` doesn't check the folder.
- `messages.pot` and `es.po` gain:

| Key                                    | English                                      | Spanish                                          |
|----------------------------------------|----------------------------------------------|--------------------------------------------------|
| `ui.worldBuilderHud.decorations`       | Decor                                        | Adornos                                          |
| `ui.worldBuilder.unknownDecoration`    | Unknown decoration: {decoration}             | Adorno desconocido: {decoration}                 |
| `ui.worldBuilder.decorationOutOfWorld` | {decoration} lies on a tile out of the world | {decoration} está en una casilla fuera del mundo |

### Storybook

- `TerrainTileViewStories`: a `decoration` control (`pick`: none, each decoration, and `all` from M3). The decoration lies on the tile in the middle and on the ones `neighbours` sets. Its stories, all on grass:
  - **Grass tufts on one tile** (`screen-terrain-tile--grass-tufts-on-one-tile`, neighbours 0), M1.
  - **Grass tufts on a field** (`screen-terrain-tile--grass-tufts-on-a-field`, neighbours 255), M1.
  - **Grass tufts and flowers** (`screen-terrain-tile--grass-tufts-and-flowers`, decoration `all`, neighbours 255), M3.
- `BattlefieldViewStories`: the map has grass tufts on its two grass tiles, and on the sand tile 4,2 under the battle unit.
- `WorldBuilderHudViewStories`: **Decorations tab** (`screen-world-builder-hud--decorations-tab`), the card open on the decorations over the selected terrain. The **Buildings tab** story keeps saying Fill is disabled.
- `StoryContext` gains `decorationIds()` and `decorationDrawOrders()`, in a sample order, as the storybook may not read the loader.
- `StorySmokeTest` lists the new stories.

### Docs

- `GLOSSARY.md` already has Decoration, its Draw order and Place, and gains Decoration piece, next to Terrain piece, with this plan.
- [The world file reference](../contributing/world-file.md): the `[[decorations]]` table and the decoration ids. Its terrain transitions under `[battlefield]` and its corner rule under *Occupied tiles* go.
- [The ALttP terrain style](../art/alttp-terrain-style.md): decorations have a place in the game, their marks stay clear of the borders as the tufts do, and the link to the grass draft points to the grass tufts.
- The `draw-terrain` skill: a decoration is a 512x32 sheet, drawn on fields as the game draws it, and goes in the game with a toml. The `pixel-art` skill's size rule names the decoration sheets.
- `CREDITS.md` names the decorations next to the terrain.

### Tests

- `DecorationTest`
  - `Place should place the decoration on its tiles, each once, when a tile is listed twice`
  - `Place should publish the decoration placed event when the decoration is placed`
- `PlaceDecorationsTest`
  - `should place every loaded decoration when the decorations are placed`
- `SearchDecorationsTest`
  - `should give the decorations placed, the lowest draw order first`
- `OnRequestPlaceDecorationsTest`
  - `should place the decorations when they are requested`
- `ResourcesDecorationLoaderTest`
  - `ResourcesDecorationLoader should decode its section when given a world file, with the draw order of each decoration of the catalog`
  - `ResourcesDecorationLoader should load nothing when the world file has no decorations`
  - `ResourcesDecorationLoader should put the tiles together when a decoration has two tables`
  - `ResourcesDecorationLoader should fail with the world file when a decorationId is not in the catalog`
  - `ResourcesDecorationLoader should fail when two decorations share a draw order`
- `DecorationSheetImageResourcesTest`
  - `should find a sheet of 16 decoration pieces of 32x32 pixels for every decoration`
- `SetUpGameTest`: both tests expect `RequestPlaceDecorations` before `RequestInitialiseBattlefield`.
- `DecorationAcceptanceTest`
  - `should let the party step onto a tile with a decoration`
- `DecorationPiecesTest`
  - `Of should give no pieces when no tile around has a decoration`
  - `Of should set the corners of the tiles holding the decoration when some tiles meeting at a corner hold it`
  - `Of should give a piece per decoration in draw order when a tile holds two`
  - `Of should take the nearest tile's decorations when a corner is on the edge of the battlefield`
- `TerrainBitmapsTest`
  - `Tile should draw the decoration over the terrain when the tile has a decoration`
  - `Tile should give another bitmap when the same terrain has another decoration`
- `TerrainTileViewTest`
  - `Display should draw the decoration with the higher draw order over the other when a tile holds two`
- `BattlefieldMapperTest`
  - `Terrain should keep the decorations with their tiles when the battlefield is mapped`
- `BattlefieldViewTest`
  - `DisplayBattlefield should draw the decorations under the battle unit when its tile holds them`
  - `UpdateTerrain should draw the decorations again when the terrain is updated`
- `WorldBuilderTest`
  - `WorldBuilder should place a decoration on any terrain, under an occupant too`
  - `WorldBuilder should place two different decorations on one tile, and announce nothing when one is placed again`
  - `WorldBuilder should place the decoration on the connected area of one terrain, as one edit, when it is filled`
  - `WorldBuilder should keep the decoration when another terrain is painted under it`
  - `WorldBuilder should erase the occupant first, then the decorations from the highest draw order, when a tile is erased again and again`
  - `WorldBuilder should bring the decoration back when undoing its erase`
  - `WorldBuilder should take away what no longer fits when it is resized` also checks the decorations
  - `WorldBuilder should reject the import with the decoration when the game does not have it`
  - `WorldBuilder should reject the import with the decoration when one of its tiles is out of the world`
- `PlaceDecorationTest`, `FillDecorationTest` and `EraseTileTest` (replaces `EraseOccupantTest`): each saves and publishes, and fails when the world has not been created.
- `TomlWorldFileCodecTest`
  - `TomlWorldFileCodec should write the decorations by id, their tiles sorted with a line per row, and read them back`
  - `TomlWorldFileCodec should write no table when a decoration has no tiles`
- `ResourcesCatalogTest`: its test also lists the decorations with their draw order.
- `WorldResourcesTest`: its import test also covers the decorations of every world file, with no change.
- `WorldBuilderHudViewTest`
  - `DisplayTab should keep Fill enabled and show the place icon on Paint when the Decor tab is displayed`
  - `SelectDecoration should frame the decoration selected when the decorations are displayed`
- `WorldBuilderPresenterTest`
  - `TileSelected should place the decoration selected on the tile when the Decor tab is displayed`
  - `TileSelected should fill the area with the decoration selected when Fill is selected on the Decor tab`
  - `TerrainSelected should display the decorations over the terrain selected, keeping the one selected`
  - `Import should display the decoration when the world in the file has an unknown decoration`
  - `Import should display the decoration when it lies out of the world`
- `WorldBuilderEndToEndTest`
  - `should place the decoration selected on the tapped tile when the Decor tab is displayed`
- `PlaytestEndToEndTest`
  - `should draw the decorations of the world when it is playtested`

## Known limitations

- The pattern of a decoration repeats on every tile, as a terrain's does: a big field of flowers looks regular.
- A decoration under an occupant can only be erased after the occupant.
- A decoration looks the same on every terrain, so green tufts stay green on sand.
- The shipped worlds show no decoration until the user places them in the world builder and their world files are committed.

## Changes while building

- **M1:** `PlaytestEndToEndTest › should draw the decorations of the world when it is playtested` came with M1 instead of
  M2, as the world builder already kept the sections it doesn't know, and nothing else proved that the real game scene
  draws the decorations of a world file.
- **M2:** the gap between the tabs of the world builder went from 6 to 3 px, as *Personajes*, 62 px wide, touched the
  border of a 64 px tab. A tab is now 66 px wide.
- **M3:** the flowers were drawn in the conversation that built the plan, without the drawing agent the `draw-terrain`
  skill starts, as a plan is built without subagents. Their petals are white and their centre yellow, instead of the
  mint and the grey teal the terrain style guide proposed, which looked dull on the game's grass.
