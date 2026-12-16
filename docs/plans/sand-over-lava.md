# Plan: Sand over lava, the burnt edge of the lava of the campaign

> **Status:** to do.
>
> **Summary:** Today sand meets lava in a straight brown line, 1 px of `#AE6C37` with its corners cut. E.g.: the pool of
> one tile at 41,8 looks like a red sticker on the sand, while the ponds have had a shore since
> [sand over water](sand-over-water.md). Instead, a new decoration, `sand-over-lava`, lies on the lava and draws it
> creeping over the sand: a band of burnt sand and a glowing lip, with no dark line. It is the third decoration that
> covers a terrain transition, after [grass over sand](grass-over-sand.md) and sand over water, and is built as those
> were, on [the decorations](decorations.md) and [the dual grid](dual-grid-terrain.md).

## Decisions

| Topic            | Decision                                                                                                                                                                                                                                                                                                                                                                                                         |
|------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Scope            | The decoration `sand-over-lava`, placed in the campaign, its story, and the terrain style guide. The drawing is used as it was approved, draft C of the [review](https://claude.ai/artifact/51BcPBdFsyoAH4n3rDnVMW). The drawing, the story and their tests are already drafted: the draw order, the tiles of the campaign and the style guide are left.                                                         |
| A decoration     | It follows the pattern of [sand over water](sand-over-water.md): a decoration per pair of terrains, placed by hand, with no new rule in the game and no change to the terrain sheets.                                                                                                                                                                                                                            |
| Look             | From the sand inwards: 4 px of burnt sand, a 3 px glowing lip with a broken brighter streak in it, and the lava, which creeps over the sand in fat tongues. It has no dark line. Chosen over draft A, scorched sand with a dark line and a glowing rim, as it looks the least dangerous, and over draft B, a crust of cooled rock, as it is the busiest and a lone pool looks like the stones around a campfire. |
| Lone pool        | It stays as drawn, although the four of the campaign show the same shape, as each uses the same four pieces. Chosen over a rounder one, which hides the repeat better but looks less like lava creeping.                                                                                                                                                                                                         |
| Id               | `sand-over-lava`, which says which terrain lies over which, as `sand-over-water` does.                                                                                                                                                                                                                                                                                                                           |
| Where it lies    | On the 4 tiles of lava of the campaign, all of them lone pools in one clearing. Lava only touches sand there, so it shows on all their terrain transitions and nowhere else. Chosen over placing it in Ashen Pass too, whose 12 tiles of lava keep their straight line: that world has no decorations, and its other terrain transitions would stay straight beside it.                                          |
| Draw order       | Grass over sand 0, sand over water 1, sand over lava 2, grass tufts 3 and flowers 4, so the edge that warns of damage is never cut. Chosen over sand over lava under sand over water, as the shore then cuts through the glow where they meet, and over keeping the 4 of the draft, as the burnt sand then covers the plants beside it. No pixel of the worlds of the game changes either way.                   |
| What burns       | Only the tile of lava, as today. Around a lone pool, the lava and its lip reach 4 px over the sand, and the burnt sand 8 px. Chosen over drawing the pool inside its tile, as the shore of the water reaches over the sand too.                                                                                                                                                                                  |
| Decor tab        | It shows sand over lava as on a lone tile of the selected terrain, like every decoration, third of five. Grass over sand stays the first one selected.                                                                                                                                                                                                                                                           |
| Saves            | They don't hold the decorations, so `Save.SAVE_VERSION` stays 13, and a game saved before shows the new edge once loaded.                                                                                                                                                                                                                                                                                        |
| Glossary and ADR | None. It is a decoration that covers a terrain transition, and both terms are in the glossary. Burnt sand, lip and glow are words about the drawing.                                                                                                                                                                                                                                                             |
| Style guide      | Its section **Edges between two terrains** becomes **Terrain transitions**, the term of the glossary, which lists edge as a word to avoid. It gains what the lava taught, as it says every one has a thin line and foam, which is only true of water.                                                                                                                                                            |
| Architecture     | No production code changes but the stories, in `storybook.adapters.presentation`. `decoration`, `world`, `worldBuilder` and `screen` read the new files with no change.                                                                                                                                                                                                                                          |
| Storybook        | A new **Screen / Battlefield › Sand over lava** story, with its own map, as approved.                                                                                                                                                                                                                                                                                                                            |
| Tests            | Only the tests that list the decorations and the stories change. None checks that every pool of the campaign has its burnt edge: how a world looks is up to whoever builds it.                                                                                                                                                                                                                                   |
| Screenshots      | None to approve, as the drawing and the story already are.                                                                                                                                                                                                                                                                                                                                                       |
| Out of scope     | Ashen Pass, `grass-over-water`, places where lava touches water, grass or void, and any change to what lava does to a battle unit.                                                                                                                                                                                                                                                                               |

For example, a pool beside water, which no world of the game has but a world built by a player can:

| Draw order                          | Where the lava touches the water                              |
|-------------------------------------|---------------------------------------------------------------|
| Sand over lava over sand over water | A whole glowing lip, with a strip of wet sand inside the lava |
| Sand over water over sand over lava | A whole shore, with a strip of glow inside the water          |

## Art and resources

- `art/decoration/sand-over-lava.aseprite` is the approved drawing, on the layers `glow`, `lip`, `burnt-sand` and
  `lava`. `tools/pixel-art/pixel export` writes `resources/decoration/sand-over-lava.png`, 512x32.
- Its pieces are keyed to the tiles holding it, the lava side. Pieces 0 and 15 are empty, and the other 14 draw the
  edge, opaque on both sides of the old line: burnt sand `#AD4E1A`, the lip `#F68F37`, its streak `#FFBB31`, and lava
  `#E03C28` where it creeps over the sand.
- `resources/decoration/sand-over-lava.toml` has `drawOrder = 2`, in place of the 4 of the draft. `grass-over-sand.toml`
  keeps 0 and `sand-over-water.toml` 1, `grass-tufts.toml` goes from 2 to 3 and `flowers.toml` from 3 to 4.
- `resources/world/tessavar.toml` gains a `[[decorations]]` table with the `decorationId` `"sand-over-lava"`, between
  the grass tufts and sand over water, as the world builder sorts the tables by id:

```toml
[[decorations]]
decorationId = "sand-over-lava"
tiles = [
    [41, 8], [41, 17],
    [44, 8], [44, 17],
]
```

## Storybook

- `BattlefieldViewStories`: the **Sand over lava** story (`screen-battlefield--sand-over-lava`), with the new value
  `SAND_OVER_LAVA` of its `map` control. It draws this map, with sand over lava on its 11 tiles of lava, grass over sand
  on its 30 tiles that aren't grass, and the battle unit on 3,2:

```text
GGGGGG
SSSSSS
SLSLLL
SSSLSL
SLLLLL
SSSSSS
```

- `StoryContext.SAMPLE_DECORATION_DRAW_ORDER` is `grass-over-sand`, `sand-over-water`, `sand-over-lava`, `grass-tufts`,
  `flowers`. The **Screen / World builder HUD › Decorations tab** story shows the five of them with no change.
- `StorySmokeTest` lists the new story.

## Docs

- [The world file reference](../contributing/world-file.md): `sand-over-lava` joins the accepted values of
  `decorationId`.
- [The terrain style guide](../art/alttp-terrain-style.md): the section **Edges between two terrains** becomes
  **Terrain transitions**, learned on sand over lava too, and the link of its checklist follows. Its rules say terrain
  transition in place of edge, and change so:
  - What separates the two terrains depends on the lower one. Water has a thin dark line and foam. Lava has no dark
    line: a bright lip does it, so the outline of the units is the only dark line around.
  - The colours of the lava join the ones of the water: burnt sand `x` `#AD4E1A`, the lip `y` `#F68F37` and its streak
    `A` `#FFBB31`.
  - The curves tell what the lower terrain is: water laps in swells, lava creeps in fat tongues.
  - The swells of facing sides don't line up, as a strip of one tile then looks like a caterpillar.
  - Small marks inside the band, such as cracks or embers, look like stitching at this size.
  - A strip is judged at 1x, as a zoom hides its rhythm.

## Tests

- `ResourcesCatalogTest`
  - Its only test expects grass over sand with the draw order 0, sand over water with 1, sand over lava with 2, grass
    tufts with 3 and flowers with 4.
- `StorySmokeTest` expects the new story.
- `TomlWorldFileCodecTest`
  - `TomlWorldFileCodec should write the campaign exactly as its world file when it is decoded and encoded again` keeps
    passing, which checks how the new table is written.
- `DecorationSheetImageResourcesTest`, `AssetPaletteArchitectureTest` and `WorldResourcesTest` check the new files with
  no change.

## Clean-up

- Once all of it is on `main`, the worktree `agent-a2877a2d5266dcef0`, its branch and the temporary files of both
  drawings, in `/tmp/sw` and `/tmp/sl`, are removed. The drafts A and B and the scripts that drew them exist only there,
  and go with them. The two older worktrees stay.

## Known limitations

- Sand over lava doesn't follow the terrain. Lava painted later in the campaign has the straight line until it is placed
  there too, and sand painted over a pool keeps the burnt edge until it is erased.
- Where lava touches water, grass or void, it still draws its burnt sand there, and beside water a strip of wet sand
  shows inside the lava. No world of the game has such a place.
- A battle unit on the sand beside a pool can stand on burnt sand, and takes no damage.
- Two tiles of lava that touch only at a corner look like two pools, with burnt sand between them. Today their lava
  joins.
- A long straight side repeats every 32 px, so its tongues keep an even rhythm.
- In the **Decor** tab, over sand or grass, it shows that terrain inside a ring of lava, as the middle of the tile is
  empty. Selecting lava first shows it well.
