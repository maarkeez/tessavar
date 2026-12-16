# Plan: Sand over water, the shore of the ponds of the campaign

> **Status:** to do.
>
> **Summary:** Today sand meets water in a straight brown line, 1 px of `#AE6C37` with its corners cut. E.g.: the pond
> of two tiles at 24,18 and 25,18 looks like a blue sticker on the sand. Instead, a new decoration, `sand-over-water`,
> lies on the water and draws a shore over that line: a wavy band of wet sand, a thin dark line and broken foam. It is
> the second decoration that covers a terrain transition, after [grass over sand](grass-over-sand.md), and is built as
> that one was, on [the decorations](decorations.md) and [the dual grid](dual-grid-terrain.md).

## Decisions

| Topic            | Decision                                                                                                                                                                                                                                                                                                                                                                              |
|------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Scope            | The decoration `sand-over-water`, placed in the campaign, its story, and a section on edges in the terrain style guide. The drawing is used as it was approved, the 5 px band of the [review](https://claude.ai/artifact/7f4u6zn45iFvdSR5UmMrf9). The drawing, the story and their tests are already drafted: the draw order, the tiles of the campaign and the style guide are left. |
| A decoration     | It follows the pattern of [grass over sand](grass-over-sand.md): a decoration per pair of terrains, placed by hand, with no new rule in the game and no change to the terrain sheets.                                                                                                                                                                                                 |
| Look             | From the sand inwards: 5 px of wet sand, a thin brown line, broken foam, and the water. The water swells out in the middle of each tile side. Chosen over 8 px of wet sand, nearer to the reference, as it leaves almost no dry sand on an island of one tile, and over browner wet sand, as it looks like the rim of a hole.                                                         |
| Id               | `sand-over-water`, which says which terrain lies over which, as `grass-over-sand` does.                                                                                                                                                                                                                                                                                               |
| Where it lies    | On the 10 tiles of water of the campaign, in three ponds. Water only touches sand there, so it shows on all their 22 terrain transitions and nowhere else. Unlike grass over sand, it does not lie on every tile that isn't the upper terrain, as it would draw a shore around the grass and the lava too.                                                                            |
| Draw order       | Grass over sand 0, sand over water 1, grass tufts 2 and flowers 3: plants stand on the ground, and a shore covers the edge of the grass. Chosen over sand over water 0, which follows the terrains, as a green band then runs through the foam where grass touches water. No pixel of the campaign changes either way.                                                                |
| Decor tab        | It shows sand over water as on a lone tile of the selected terrain, like every decoration. Chosen over always showing it over water, as the world builder would have to know which terrain a decoration belongs to, which [ADR 0026](../adr/0026-decorations-are-their-own-subdomain-with-no-placing-rules.md) rules out. Grass over sand stays the first one selected.               |
| Saves            | They don't hold the decorations, so `Save.SAVE_VERSION` stays 13, and a game saved before shows the shore once loaded.                                                                                                                                                                                                                                                                |
| Glossary and ADR | None. It is a decoration that covers a terrain transition, and both terms are in the glossary. Shore, wet sand and foam are words about the drawing.                                                                                                                                                                                                                                  |
| Style guide      | A short section on edges between two terrains, as both drawings worked out the same rules and grass over water will need them.                                                                                                                                                                                                                                                        |
| Architecture     | No production code changes but the stories, in `storybook.adapters.presentation`. `decoration`, `world`, `worldBuilder` and `screen` read the new files with no change.                                                                                                                                                                                                               |
| Storybook        | A new **Screen / Battlefield › Sand over water** story, with its own map, as approved. Chosen over adding a pond that touches grass, as the campaign has none.                                                                                                                                                                                                                        |
| Tests            | Only the tests that list the decorations and the stories change. None checks that every pond of the campaign has a shore: how a world looks is up to whoever builds it.                                                                                                                                                                                                               |
| Screenshots      | None to approve, as the drawing and the story already are.                                                                                                                                                                                                                                                                                                                            |
| Out of scope     | The Drowned Mill, whose lake and stream keep their straight line, `grass-over-water`, places where water touches lava or void, and the reference image, which stays out of the repository.                                                                                                                                                                                            |

For example, a pond beside the grass, which the campaign doesn't have but a world built by a player can:

| Draw order                           | Where the grass touches the water                         | Where the grass only touches sand |
|--------------------------------------|-----------------------------------------------------------|-----------------------------------|
| Sand over water over grass over sand | A whole sandy shore, with a few green specks in the water | The wave of the grass             |
| Grass over sand over sand over water | A green band through the foam, with wet sand behind it    | The wave of the grass             |

## Art and resources

- `art/decoration/sand-over-water.aseprite` is the approved drawing, on the layers `foam`, `line`, `wet-sand` and
  `water`. `tools/pixel-art/pixel export` writes `resources/decoration/sand-over-water.png`, 512x32.
- Its pieces are keyed to the tiles holding it, the water side. Pieces 0 and 15 are empty, and the other 14 draw the
  shore, opaque on both sides of the old line: wet sand `#C59782`, the line `#5C3C0D`, foam `#FFFFFF`, and water
  `#5BA8FF` where it swells over the sand.
- `resources/decoration/sand-over-water.toml` has `drawOrder = 1`, in place of the 3 of the draft.
  `grass-over-sand.toml` keeps 0, `grass-tufts.toml` goes from 1 to 2 and `flowers.toml` from 2 to 3.
- `resources/world/tessavar.toml` gains a `[[decorations]]` table with the `decorationId` `"sand-over-water"`, after the
  grass tufts, as the world builder sorts the tables by id:

```toml
[[decorations]]
decorationId = "sand-over-water"
tiles = [
    [12, 18], [12, 19],
    [13, 18], [13, 19],
    [23, 12], [23, 13],
    [24, 12], [24, 13], [24, 18],
    [25, 18],
]
```

## Storybook

- `BattlefieldViewStories`: the **Sand over water** story (`screen-battlefield--sand-over-water`), with the new value
  `SAND_OVER_WATER` of its `map` control. It draws this map, with sand over water on its 11 tiles of water, grass over
  sand on its 30 tiles that aren't grass, and the battle unit on 3,2:

```text
GGGGGG
SSSSSS
SWSWWW
SSSWSW
SWWWWW
SSSSSS
```

- The `map` control is a `ControlDto.pick` in place of a `ControlDto.enum`, as the buttons of four maps wrap to a second
  row and the controls no longer fit. Links to the stories keep working.
- `BattlefieldViewStories.tiles(map, holds)` gives the tiles of a map whose letter holds a decoration, for this story
  and for **Grass over sand**.
- `StoryContext.SAMPLE_DECORATION_DRAW_ORDER` is `grass-over-sand`, `sand-over-water`, `grass-tufts`, `flowers`.
- `StorySmokeTest` lists the new story.

## Docs

- [The world file reference](../contributing/world-file.md): `sand-over-water` joins the accepted values of
  `decorationId`.
- [The terrain style guide](../art/alttp-terrain-style.md) gains a section, **Edges between two terrains**, before
  **In the game**, learned on grass over sand and sand over water:
  - The pieces are keyed to the lower terrain, and paint both sides of the edge, so the border under them never shows.
  - Pieces join in the middle of the tile sides, where the pixels must be the same for every pair of pieces that can be
    neighbours: check it with a script, not by eye.
  - A shore has a thin line and foam, brighter than the ground, although plants have neither. Its line is lighter than
    the outline of the units.
  - One blunt swell that leans to a side every 32 px, and a curve of its own for each of the four straight pieces. A
    sharp tooth per tile looks stamped.
  - A band of 3 to 7 px, so a strip of one tile between two edges keeps its own colour in the middle.
  - A unit may stand on the edge, so the empty strip under the feet only holds for full pieces.
- Its checklist points to that section for a drawing that covers a terrain transition.

## Tests

- `ResourcesCatalogTest`
  - Its only test expects grass over sand with the draw order 0, sand over water with 1, grass tufts with 2 and flowers
    with 3.
- `StorySmokeTest` expects the new story.
- `TomlWorldFileCodecTest`
  - `TomlWorldFileCodec should write the campaign exactly as its world file when it is decoded and encoded again` keeps
    passing, which checks how the new table is written.
- `DecorationSheetImageResourcesTest`, `AssetPaletteArchitectureTest` and `WorldResourcesTest` check the new files with
  no change.

## Clean-up

- Once all of it is on `main`, the worktree `agent-a2877a2d5266dcef0`, its branch and the temporary files of the drawing
  in `/tmp/sw` are removed. The wider and the browner versions and the scripts that drew them exist only there, and go
  with them. The two older worktrees stay.

## Known limitations

- Sand over water doesn't follow the terrain. Water painted later in the campaign has the straight line until it is
  placed there too, and sand painted over a pond keeps the shore until it is erased.
- Where water touches grass, lava or void, the shore still draws its wet sand there. Beside grass over sand, a few green
  specks of the grass edge show in the water. The campaign has no such place.
- Two tiles of water that touch only at a corner look like two ponds, with wet sand between them. Today their water
  joins.
- A long straight side repeats every 32 px, so its swells keep an even rhythm.
- In the **Decor** tab, over sand or grass, it shows four corners of wet sand with bits of blue. Selecting water first
  shows it well.
