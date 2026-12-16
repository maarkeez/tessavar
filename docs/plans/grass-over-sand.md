# Plan: Grass over sand, a decoration on every transition of the campaign

> **Status:** done, in 6c78428a.
>
> **Summary:** Today grass meets sand in a straight dark line, 1 px of `#00604B` with its corners cut, on the 326
> terrain transitions of the campaign between the two. E.g.: the sand where the hero starts looks like a sticker on the
> meadow around it. Instead, a new decoration, `grass-over-sand`, lies there: a wavy band of darker green, `#139D08`, 3
> to 5 px thick, that reaches up to 3 px over the sand and hides the dark line. It is placed as the grass tufts and the
> flowers are, on [the decorations](decorations.md) and [the dual grid](dual-grid-terrain.md), so the game needs no new
> rule, and only the pictures of the **Decor** tab of the world builder change in the code.

## Decisions

| Topic            | Decision                                                                                                                                                                                                                                                                                                                                         |
|------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Scope            | A new decoration, `grass-over-sand`, placed in the campaign, its picture in the **Decor** tab of the world builder, and a story. The art is used as it was approved, the wave of the [review](https://claude.ai/artifact/7gvueDYunttDnK97LPTny9).                                                                                                |
| A decoration     | Grass over sand is a decoration, and the terrain sheets don't change. Chosen over drawing the wave as the border in `terrain/grass.png`, which needs no placing, as each pair of terrains can then have its own look: water and grass get another one later.                                                                                     |
| Id               | `grass-over-sand`, which says which terrain lies over which, and gives the next one its name, `grass-over-water`. Chosen over the draft's `grass-sand-edge`, as the glossary avoids "edge" for a terrain transition, and world files name decorations by id, so it is hard to rename later.                                                      |
| Where it lies    | On the 529 tiles of the campaign that aren't grass: 515 of sand, 10 of water and 4 of lava. A decoration draws its edge where its tiles end, and water and lava only touch sand there, so it shows on the 326 places where grass meets sand and nowhere else. Chosen over the sand alone, which puts a green band around the ponds and the lava. |
| Draw order       | Grass over sand 0, grass tufts 1 and flowers 2, as plants stand on the ground. Chosen over 2 for grass over sand, which needs no renumbering. No tuft or flower of the campaign loses a pixel either way.                                                                                                                                        |
| Decor tab        | Every decoration shows as it looks on a tile holding it alone, as the middle of grass over sand is empty and its picture would be blank. Tufts show 3 tufts and flowers 2 flowers, fewer than today. Chosen over a rule for grass over sand only, which has to tell it apart.                                                                    |
| First selected   | Grass over sand, as the tab keeps listing the decorations by draw order and starting with the first one selected. Chosen over starting with the grass tufts, which names one decoration in the code.                                                                                                                                             |
| Saves            | They don't hold the decorations, so `Save.SAVE_VERSION` stays 13, and a game saved before shows the wave once loaded.                                                                                                                                                                                                                            |
| Glossary and ADR | None. Grass over sand is a decoration like any other, and this plan records why it isn't the border of the grass.                                                                                                                                                                                                                                |
| Architecture     | Only `screen` changes, in `adapters.presentation`, with the stories. `decoration`, `world` and `worldBuilder` read the new files with no change.                                                                                                                                                                                                 |
| Storybook        | A new **Screen / Battlefield › Grass over sand** story, with its own map. Chosen over a story of **Screen / Terrain tile**, which places the decoration on the tiles around too, so it can't show grass around decorated sand.                                                                                                                   |
| Tests            | Unit and view tests of the pictures, and the tests listing the decorations and the stories. No test checks that the campaign has grass over sand on every transition: how a world looks is up to whoever builds it (see [ADR 0026](../adr/0026-decorations-are-their-own-subdomain-with-no-placing-rules.md)).                                   |
| Screenshots      | None to approve, as the art already is.                                                                                                                                                                                                                                                                                                          |
| Out of scope     | `grass-over-water`, places where grass, sand and water all meet, The Drowned Mill and Ashen Pass, advice on where to place it in the world file reference, the findings on edges in the terrain style guide, and the blades, the other drawing of the review.                                                                                    |

For example, the pond of the new story, one tile of water at 2,3 with sand all around it:

| Grass over sand lies on | Where the grass meets the sand | Around the water                     |
|-------------------------|--------------------------------|--------------------------------------|
| The sand and the water  | The wave                       | Its brown shore, as today            |
| The sand alone          | The wave                       | A green band, as if grass were there |

## Art and resources

- `art/decoration/grass-over-sand.aseprite` is the approved drawing, copied from
  `.claude/worktrees/agent-a91c8a0e3dedff8f0/art/decoration/grass-sand-edge.aseprite`, the only copy there is.
  `tools/pixel-art/pixel export` writes `resources/decoration/grass-over-sand.png`, 512x32.
- Its pieces are keyed to the tiles holding it, the sand side. Pieces 0 and 15 are empty, and the other 14 draw the
  band, with sand `#F5B784` in the hollows where the band leaves the dark line uncovered.
- `resources/decoration/grass-over-sand.toml` has `drawOrder = 0`, `grass-tufts.toml` has `drawOrder = 1` and
  `flowers.toml` has `drawOrder = 2`.
- `resources/world/tessavar.toml` gains a `[[decorations]]` table with the `decorationId` `"grass-over-sand"` and its
  529 tiles, between the flowers and the grass tufts, sorted and with one line per row, as the world builder writes it.
  A script writes it from the terrain of the tiles, and isn't kept.

## screen

- `DecorationPieces.lone(decorationId)` replaces `DecorationPieces.whole(decorationId)`, which only that picture and a
  test use. It gives the pieces of a tile holding the decoration with none around: at each corner, the one with the bit
  of the opposite corner, as the tile is there. E.g.: at its north west corner, the tile is the south east one, so the
  piece is 4.
- `DecorationPieces.FULL` goes with it.
- `BattlefieldView.decorationTileBitmap(decorationId, terrainId)` draws `DecorationPieces.lone` over the whole terrain.
  The **Decor** tab and its story follow with no other change.

## Storybook

- `BattlefieldViewStories`: the **Grass over sand** story (`screen-battlefield--grass-over-sand`), with the new value
  `GRASS_OVER_SAND` of its `map` control. It draws this map, with grass over sand on its 16 tiles that aren't grass, and
  the battle unit on 3,2. Its pond only touches sand, so its shore stays as it is:

```text
GGGGGG
SSSSSG
SGSWSG
SSSSSG
GGGSGG
GGGSGG
```

- `BattlefieldViewStories.terrain` takes the tiles of each decoration, in place of `grassTuftsTiles`, and the
  description of the component tells of the new map.
- `WorldBuilderHudViewStories`: the description of **Decorations tab** says each decoration is shown as on a lone tile.
- `StoryContext.SAMPLE_DECORATION_DRAW_ORDER` is `grass-over-sand`, `grass-tufts`, `flowers`.
- `StorySmokeTest` lists the new story.

## Docs

- [The world file reference](../contributing/world-file.md): `grass-over-sand` joins the accepted values of
  `decorationId`.

## Tests

- `DecorationPiecesTest`
  - `Lone should give the piece of the tile alone at each corner`
- `BattlefieldViewTest`
  - `DecorationTileBitmap should draw the decoration over the terrain when its middle is empty`, with grass over sand
- `TerrainBitmapsTest`
  - `Tile should give another bitmap when the same terrain has another decoration` takes the pieces from `lone`.
- `ResourcesCatalogTest`
  - Its only test expects grass over sand with the draw order 0, grass tufts with 1 and flowers with 2.
- `PlaytestEndToEndTest`
  - `should draw the decorations of the world when it is playtested` expects grass over sand and grass tufts on the tile
    where the hero starts, 4,2, as it is of sand.
- `TomlWorldFileCodecTest`
  - `TomlWorldFileCodec should write the campaign exactly as its world file when it is decoded and encoded again` keeps
    passing, which checks how the new table is written.
- `DecorationSheetImageResourcesTest`, `AssetPaletteArchitectureTest` and `WorldResourcesTest` check the new files with
  no change.

## Clean-up

- Once all of it is on `main`, the worktree `agent-a91c8a0e3dedff8f0`, its branch and the temporary files of the drawing
  are removed. The blades and the scripts that drew both exist only there, and go with them. The two older worktrees
  stay.

## Known limitations

- Grass over sand doesn't follow the terrain. Sand painted later in the campaign has the dark line until it is placed
  there too, and grass painted over sand keeps it until it is erased.
- Fill covers one terrain at a time, so in the world builder the sand takes one tap, and each pond or patch of lava
  another.
- Where grass touches water, lava or void beside decorated tiles, the hollows of the band show bits of sand. The
  campaign has no such place.
- A long straight side repeats every 32 px, and the corners are smoother than the sides, so a lone tile of grass looks
  like a ring. The art was approved so.
