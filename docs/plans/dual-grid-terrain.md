# Plan: Terrain transitions drawn on a dual grid

> **Status:** built on `main`, the playtest of the three shipped worlds in M3 still to do.
>
> **Summary:** Today the battlefield computes a Wang index for every tile, a 4-bit mask of the adjacent tiles of
> another terrain, picks a strip from four `sand_to_<terrain>.png` files with it, and decides occupancy from it. In
> Ashen Pass, the sand tile at row 1, column 1 has void to its north and west: its Wang index is 9, not one of
> `OCCUPIABLE_TERRAIN_TRANSITION_WANG_INDICES`, so nothing can stand on it, because of the shape of its picture. Diagonal
> tiles are ignored, a tile draws a border to one other terrain only, grass can't be next to water as no strip exists,
> and every new terrain needs a strip per terrain it may touch. Instead, the battlefield knows only terrains, a tile is
> occupiable when its terrain can be occupied, and any terrain can be next to any other. The screen draws each tile as
> four quarters of the terrain pieces at its corners, each piece picked from the four tiles that meet there, with one
> sheet of 16 pieces and a draw order per terrain. See [ADR 0025](../adr/0025-terrain-transitions-drawn-by-the-screen-on-a-dual-grid.md)
> and the doc that compared it with the A Link to the Past alternatives,
> [Tile system alternatives](https://claude.ai/artifact/JiaR4z3kZpjWk4f7ANMxCB).

## Decisions

| Topic           | Decision                                                                                                                                                                                                                                                                       |
|-----------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Scope           | The terrain sheets and draw order, the screen drawing the dual grid, and the battlefield and world builder dropping terrain transitions, terrain pairs and the corner rule, with their player text. World files don't change.                                                       |
| Occupancy       | A tile is occupiable when its terrain can be occupied. Chosen over a neighbour rule kept apart from the art, as the corner rule only existed because of the shape of the Wang tiles. Sand tiles in a corner of void become occupiable in the three shipped worlds.                    |
| Terrain pairs   | Any terrain can be next to any other. Paint, Fill, Import and battlefield creation no longer reject a pair. Chosen over a list of forbidden pairs, as the art no longer needs one.                                                                                                   |
| Draw order      | A required `drawOrder` in each terrain's toml, unique across terrains: void 0, water 1, lava 2, sand 3, grass 4. Where terrains meet, the higher one draws its border over the lower ones. Chosen over sand on top of everything, so grass lips over sand.                           |
| Terrain sheet   | One 512x32 strip of 16 terrain pieces per terrain, `resources/terrain/<id>.png` beside its toml, drawn in `art/terrain/<id>.aseprite`. Piece n is the one where the tiles in n's bits have this terrain or a higher one: NW 1, NE 2, SE 4, SW 8. Piece 0 is empty, piece 15 is the full terrain. One border per terrain: no pair art. |
| Drawing         | `TerrainTileView` draws its 32x32 tile as four 16x16 quarters, each cut from the terrain pieces at one of its corners, lowest draw order first. Chosen over a separate grid of whole pieces shifted half a tile, as tiles stay created lazily in the tile window, dimmed with their button, and cut at the edge for free. |
| Edge            | Outside the battlefield counts as the terrain of the nearest tile, so no border is drawn along the edge, as today.                                                                                                                                                                 |
| Art             | The five sheets keep today's flat colours. Terrain art in the A Link to the Past style is a later change.                                                                                                                                                                          |
| Architecture    | `terrain.domain` and `terrain.adapters.resources` gain the draw order. `screen.adapters.presentation` picks and draws the pieces, reading draw orders through `BattlefieldMapper.terrain(battlefield, terrains)`. `battlefield` and `worldBuilder` lose every transition.         |
| Storybook       | **Screen / Terrain tile** becomes **Screen / Terrain piece**, with a `terrain` pick and a `corners` int. **Screen / Battlefield** draws through the real dual-grid code and gains **Screen / Battlefield › Three terrains**.                                                       |
| Tests           | Table tests on `TerrainPieces`, view tests on `TerrainTileView`, resource tests on the sheets and the draw orders, and the Wang, pair and corner tests rewritten or deleted.                                                                                                       |
| Screenshots     | Before and after screenshots of the battlefield and terrain piece stories, on a private Artifact page, approved before M3.                                                                                                                                                       |
| Out of scope    | Pair-specific borders, a detail layer over the terrain, new terrain art, and edits to the shipped worlds unless the playtest finds something broken.                                                                                                                              |
| Delivery        | 3 milestones, each green on CI. See [Milestones](#milestones).                                                                                                                                                                                                                    |

For example, the Ashen Pass sand tile at row 1, column 1, with void along row 0 and column 0:

| Corner of the tile | Tiles meeting there (NW, NE, SE, SW) | Pieces drawn, lowest first | Quarter drawn in the tile |
|--------------------|--------------------------------------|----------------------------|---------------------------|
| NW                 | void, void, sand, void               | void 15, sand 4            | the SE quarter of each    |
| NE                 | void, void, sand, sand               | void 15, sand 12           | the SW quarter of each    |
| SE                 | sand, sand, sand, sand               | sand 15                    | the NW quarter            |
| SW                 | void, sand, sand, void               | void 15, sand 6            | the NE quarter of each    |

Today the tile can't be occupied. Once built, it can.

## Milestones

Each milestone is a few commits straight on `main`, green on CI.

| #  | Milestone                     | Done when                                                                                                       | Status | Done in |
|----|-------------------------------|-----------------------------------------------------------------------------------------------------------------|--------|---------|
| M1 | Draw order and terrain sheets | Every terrain has a unique draw order and a sheet of 16 pieces, checked by tests; nothing draws them yet.       | ✅      | d9981015 |
| M2 | The screen draws a dual grid  | The battlefield and the world builder draw the sheets on a dual grid, and the screenshots are approved.         | ✅      | af849a9b |
| M3 | Terrains alone                | The battlefield and the world builder have no transitions, pairs or corner rule, and each shipped world is playtested. | ✅      | 5a7d1297 |

### M1 commits

1. Add `drawOrder` to `TerrainDefinition`, `Terrain` and `Terrain.Dto`, and to the five terrain tomls. `ResourcesTerrainLoader.loadTerrains` fails with `TerrainDrawOrderNotUnique` when two terrains share one.
2. Draw the five sheets in `art/terrain/<id>.aseprite` with the `pixel` tool, in today's colours, and export them to `resources/terrain/<id>.png`.
3. Add `TerrainSheetImageResourcesTest`, checking every terrain has a 512x32 sheet.

### M2 commits

1. Add `TerrainPieces` and `TerrainBitmaps.piece`, with their tests.
2. `BattlefieldMapper.terrain` takes the terrains; `BattlefieldTerrain` carries the draw orders and no transition; `TerrainTileView` draws four quarters; `BattlefieldPresenter` gains a `TerrainApi`; the world builder redraws the 3x3 tiles around a paint.
3. Rework the stories: **Screen / Terrain piece**, the battlefield map through `TerrainPieces`, and **Screen / Battlefield › Three terrains**.
4. Take before and after screenshots and share them for approval.

### M3 commits

1. The battlefield drops transitions and occupancy from the Wang index.
2. The terrain subdomain drops `transitionsTo` and `HasTerrainTransition`, and `resources/terrain/transitions/` and `art/terrain/transitions/` are deleted.
3. The world builder drops the pair check and the corner rule, with their events, messages and player text.
4. Playtest the campaign, Ashen Pass and The Drowned Mill once each, and fix a world only if a newly occupiable tile breaks a path, a territory or a quest.

## Reference

### terrain

- `Terrain.Dto(id, canBeOccupied, drawOrder, effectIds)`. `TerrainDefinition` reads `drawOrder: Int` with no default, so a toml without it fails to load.
- `TerrainError.TerrainDrawOrderNotUnique(drawOrder, terrainIds)` is thrown by `ResourcesTerrainLoader.loadTerrains` when two terrains share a draw order. E.g.: sand and grass both at 3.
- In M3, `Terrain.transitionsTo`, `Terrain.hasTransitionTo`, `Terrain.Dto.transitionsTo`, `HasTerrainTransition`, `TerrainApi.hasTerrainTransition`, `ResourcesTerrainLoader.loadTransitions`, `transitionsTo` and `TRANSITIONS_FOLDER` are deleted.

### screen

- `TerrainPieces.of(terrain: BattlefieldTerrain, position: TilePosition): Map<Corner, List<TerrainPiece>>` gives, for each `Corner` of the tile (`NORTH_WEST`, `NORTH_EAST`, `SOUTH_EAST`, `SOUTH_WEST`), a `TerrainPiece(terrainId, corners)` per terrain among the four tiles meeting there, lowest draw order first. A piece's `corners` sets the bits of the tiles with that terrain or a higher one (NW 1, NE 2, SE 4, SW 8), so the lowest is always 15. A tile outside the battlefield takes the terrain of the nearest tile. E.g.: void, sand, grass and sand meeting at a corner give void 15, sand 14, grass 4.
- `TerrainBitmaps.piece(terrainId, corners): Bitmap` crops piece `corners` from `terrain/<id>.png`. `TerrainBitmaps.bitmap(terrainId)` is piece 15. The strip lookup by `<from>_to_<to>` and `TRANSITION_NAME_SEPARATOR` are deleted.
- `TerrainTileView.display(pieces: Map<Corner, List<TerrainPiece>>)` draws, for each corner, the quarter of each piece that falls inside the tile, at 16x16 tile pixels scaled like today by `BattlefieldView.tileFillingScale`, without smoothing.
- `BattlefieldTerrain(rows, columns, tiles, drawOrders: Map<String, Int>)`, `BattlefieldTerrain.Tile(terrainId)`. The screen's `TerrainTransition` is deleted.
- `BattlefieldMapper.terrain(battlefield, terrains: List<Terrain.Dto>)` fills `drawOrders` from the terrains. `BattlefieldPresenter` and `WorldBuilderPresenter` pass `terrainApi.searchTerrains()`.
- `BattlefieldView.createTile` and `updateTerrain` display `TerrainPieces.of(battlefield, position)`. `terrainTileBitmap(terrainId)` loses its transition and gives piece 15, for the world builder's terrain picker.
- `WorldBuilderPresenter.displayPaintedTile` redraws the painted tile and the 8 around it inside the world, as the diagonal tiles share a corner with it.
- In M3, `WorldBuilderPresenter` drops its `TilePaintRejected` subscription, `forbiddenAdjacentTerrainsMessage` and the `CORNERED` and `FORBIDDEN_ADJACENT_TERRAINS` branches, and `UiMessage` drops `WORLD_BUILDER_FORBIDDEN_ADJACENT_TERRAINS` and `WORLD_BUILDER_CORNERED`.

### battlefield (M3)

- `Battlefield.create(rows, columns, tiles, terrainCanBeOccupied)` loses `terrainTransitionRules`. A tile is occupiable when `terrainCanBeOccupied[terrainId]` is true.
- `Tiles.create` loses `validateTileTerrainTransitions`, `terrainTransition`, `terrainTransitionWangIndex`, `hasNonOccupiableAdjacentTerrain`, the Wang weights and `OCCUPIABLE_TERRAIN_TRANSITION_WANG_INDICES`. `Tile` and `TileDto` lose `terrainTransition`; `TerrainTransitionDto`, `TerrainTransitionRuleDto` and `BattlefieldError.TileTerrainTransitionNotAllowed` are deleted.
- `BattlefieldCreation` loses `terrainTransitionRules`.

### worldBuilder (M3)

- `WorldBuilder.paint`, `fill` and `import` lose `canBeAdjacent`. `TilePaintRejected`, `ImportRejected.Reason.FORBIDDEN_ADJACENT_TERRAINS`, `OccupantPlaceRejected.Reason.CORNERED`, `forbiddenAdjacentTerrains` and `Tiles.corneringTerrainId` are deleted. `Tiles.isOccupiable` checks the terrain alone.
- `PaintTile`, `FillTile` and `ImportWorld` lose `HasTerrainTransition`.

### Resources and player text

- `resources/terrain/<id>.toml` gains `drawOrder`: void 0, water 1, lava 2, sand 3, grass 4.
- `resources/terrain/<id>.png` and `art/terrain/<id>.aseprite` for the five terrains. In M3, `resources/terrain/transitions/` and `art/terrain/transitions/` are deleted.
- `messages.pot` and `es.po` lose `ui.worldBuilder.forbiddenAdjacentTerrains` and `ui.worldBuilder.cornered`. `ui.worldBuilder.occupiedTile` reads "Something stands on this tile: {terrain} would leave it nowhere to stand", in Spanish "Algo está en esta casilla: {terrain} lo dejaría sin sitio donde estar", and its comment drops "or next to".

### Storybook

- `TerrainTileViewStories` becomes `TerrainPieceViewStories`, **Screen / Terrain piece** (`screen-terrain-piece`), with a `terrain` pick and a `corners` int (0–15). Its stories: **Sand** (`screen-terrain-piece--sand`, corners 15), **Sand corner** (`screen-terrain-piece--sand-corner`, corners 4, the sand rounding into the empty corners) and **Grass edge** (`screen-terrain-piece--grass-edge`, corners 12, grass along the bottom).
- `BattlefieldViewStories.terrain` builds `BattlefieldTerrain` with draw orders and no Wang code, so **Screen / Battlefield › Map** draws the real borders. **Screen / Battlefield › Three terrains** (`screen-battlefield--three-terrains`) shows void, sand and grass meeting at one corner.
- `StoryContext.terrainIds()` lists the sheets in `terrain/`; `terrainTransitionIds()` and `TERRAIN_TRANSITIONS_DIRECTORY` are deleted. `WorldBuilderHudViewStories` calls `terrainTileBitmap(terrainId)`.
- `StorySmokeTest` lists the renamed and the new stories.

### Docs

- [ADR 0025](../adr/0025-terrain-transitions-drawn-by-the-screen-on-a-dual-grid.md) is already written. `GLOSSARY.md` already has Draw order, Terrain piece, Terrain transition and Occupiable as built.

### Tests

- `TerrainPiecesTest`
  - `Of should give the full piece of the terrain at every corner when the tile and its neighbours share one terrain`
  - `Of should draw the higher terrain over the lower one when two terrains meet at a corner`
  - `Of should give a piece per terrain in draw order when three terrains meet at a corner`
  - `Of should take the nearest tile's terrain when a corner is on the edge of the battlefield`
- `TerrainBitmapsTest` (replaces every strip test)
  - `Piece should crop the piece of the corners from the terrain sheet`
  - `Bitmap should return the full piece when a terrain is drawn alone`
  - `Bitmap should throw when the terrain has no sheet`
- `TerrainTileViewTest`
  - `Display should draw a quarter of each piece at each corner when a tile is displayed` (replaces `Display should draw the transition tile when the terrain has a transition`)
  - `Display should draw the lower piece under the higher one when two terrains meet at a corner`
  - `Display should replace the pieces drawn when other pieces are displayed`
  - `Display should draw the terrain without smoothing when a terrain is displayed`
- `ResourcesTerrainLoaderTest`
  - `LoadTerrains should give each terrain its draw order when it is loaded`
  - `LoadTerrains should fail when two terrains share a draw order`
  - `LoadTerrains should fail when a terrain has no draw order`
  - the five transition tests are deleted in M3.
- `TerrainSheetImageResourcesTest` (replaces `TerrainTransitionImageResourcesTest`)
  - `should find a sheet of 16 terrain pieces of 32x32 pixels for every terrain`
- `BattlefieldMapperTest`
  - `Terrain should keep the draw order of each terrain when the battlefield is mapped` (replaces `Terrain should map the transition of a tile when it is next to another terrain`)
- `BattlefieldViewTest`
  - `DisplayBattlefield should draw the void pieces under the sand on a tile next to void when the battlefield is displayed` (replaces the terrain transition tile test)
  - `UpdateTerrain should draw again the pieces of the tiles when the terrain is updated`
- `WorldBuilderPresenterTest`
  - `TilePainted should draw again the painted tile and the tiles around it inside the world when a corner tile is painted` (replaces the adjacent tiles test)
- `BattlefieldTest`
  - `IsVacant should be true when the tile terrain can be occupied and void is on two adjacent sides` (replaces `IsVacant should be false when the terrain transition leaves the tile not occupiable`)
  - `Create should create the battlefield when two adjacent tiles have any two terrains` (replaces the seven transition tests)
- `WorldBuilderTest`
  - `should paint the tile with the selected terrain whatever its adjacent tiles are` (replaces the two paint pair tests)
  - `should fill the connected area of one terrain whatever the tiles around it are` (replaces the two fill pair tests)
  - `should place a battle unit in a corner of void when its tile can be occupied` (replaces the two corner tests)
  - the import pair test is deleted.
- `PaintTileTest`, `FillTileTest`, `ImportWorldTest`, `RequestBattlefieldCreationTest`, `IsTileVacantTest`, `TerrainTest` and `HasTerrainTransitionTest` lose their transition tests, and `HasTerrainTransitionTest` is deleted.
- `BattlefieldTerrainTransitionsAcceptanceTest` and `TerrainTransitionsAcceptanceTest` are deleted; a `TerrainDrawOrderAcceptanceTest` checks `should draw grass over sand over water over lava over void when the game is set up`.

## Known limitations

- Every terrain draws the same border whatever it meets: sand meets water and lava with the same edge.
- The sheets keep today's flat colours until the terrain art is redrawn.
- Newly occupiable sand tiles in corners of void may change a CPU battle unit's territory or a path in a shipped world; only the playtest checks them.

## Changes while building

- M1: each terrain's 1 px dark edge is drawn on its own border, inside its own pieces, as a terrain can't know what lies
  under it. Today the edge belongs to the terrain under the sand (dark red around lava, indigo around water); once the
  screen draws the sheets, sand's brown edge lines lava, water and void instead, and the edges of water and lava show
  only over void. Chosen over pair art, which the plan leaves out.
- M1: the pixel-art skill's size rule names the terrain sheets, 512x32, next to the transition strips until M3 deletes
  them.
- M2: the code, the tests and the stories are one commit, as removing the screen's `TerrainTransition` broke the
  views, the presenters and the stories at once.
- M2: `TerrainTileView` still shows one image. `TerrainBitmaps.tile(pieces)` draws the four quarters into one 32x32
  bitmap, once per set of pieces. Repeated tiles share a bitmap, and a tile shows one image instead of up to 16.
- M2: the story binding stays `TerrainTileViewStories`, **Screen / Terrain tile**, as `StoryCoverageArchitectureTest`
  asks for a binding per view and there is no piece view. A straight border lies on the edge of a tile, so a lone tile
  shows nothing of it. The story shows the tile among its 8 neighbours instead, with `terrain`, `around` and
  `neighbours` (N 1, NE 2, E 4, SE 8, S 16, SW 32, W 64, NW 128) controls. Its stories are **Sand**, **Water**,
  **Sand in a corner of void**, **Water beside sand** and **Sand under grass**.
- M2: **Screen / Battlefield › Three terrains** has no `map` control, as one more control covers the actions of the
  Battlefield component. The story map's top left tile is void instead, so void, grass and sand meet at the north west
  corner of tile 1,1, which the story frames.
- M2: the storybook may not import the terrain loader (`StorybookDependencyArchitectureTest`), so
  `StoryContext.terrainDrawOrders()` orders the terrain sheets by a sample order, void, water, lava, sand, grass, and
  puts any other terrain last.
- M2: `WorldBuilderEndToEndTest` checks the terrains drawn on a tile with `terrainIdsAt`. A lava tile painted among
  sand is now drawn with the sand around it, not as the whole lava piece.
- M3: the battlefield, terrain and world builder changes are one commit, as they share the test mothers
  (`BattlefieldMother`, `TerrainMother`) that lost the transitions.
- M3: no `TerrainDrawOrderAcceptanceTest`. `ResourcesTerrainLoaderTest` already loads the default resources: its
  test now checks that the terrains load in draw order, void, water, lava, sand, grass, instead of their transitions.
- M3: `TerrainError.TerrainNotFound`, `WorldImportRejected.adjacentTerrainId` and the world builder's
  `Tiles.adjacentTerrainIds` are deleted too: only the transitions and the pair check used them.
- M3: the world builder tests that rejected a battle unit, a paint or an import because of a corner of void now
  place, paint and import. The test of a battle unit between void above and below is deleted, as no rule is left for
  it to check.
- M3: `.claude/skills/draw-character/compare_sheet.py` takes its plain grass from piece 15 of
  `resources/terrain/grass.png`, at the same place as in the old strip.
- M3: the playtest is left to the user. The tiles that become occupiable, all sand next to void: 32 in the campaign,
  19 in Ashen Pass (e.g. 1,1 and 1,5) and 4 in The Drowned Mill (1,1, 1,14, 18,1 and 18,14).
