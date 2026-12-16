# The terrain style of A Link to the Past

> **Summary:** How *A Link to the Past* (SNES) draws grass and the decorations on it, measured pixel by pixel on a small
> reference sheet, and how the game's terrains follow it. Read it before drawing a terrain or a terrain decoration; the
> [`draw-terrain` skill](../../.claude/skills/draw-terrain/SKILL.md) walks through drawing one.

In short: a flat ground; marks and plants in slightly darker tones of that same ground, without an outline; blades that
fan out from a low centre, tips up; one tone for a mark, two for a plant, three for a flower; and a lot of empty ground.

Sections say whether a rule was **measured** on the reference sheet or **learned** by drawing for the game. The sheet
only shows grass: for sand, water or lava, take the rules as a starting point, not as measured.

## The reference sheet

[`art/drafts/terrain-reference.png`](../../art/drafts/terrain-reference.png) holds 9 sprites of *A Link to the Past* on
a 64x64 sheet, in 7 colours on white, at their original size. Each has a number: refer to a sprite as `#1`.
[`art/drafts/terrain-reference-sprites.csv`](../../art/drafts/terrain-reference-sprites.csv) gives the box of every
number, and the index shows them:

![The reference sheet at 12x, each sprite with its number](alttp-terrain-reference-index.png)

The names (tuft, bush, stubble, ...) are a reading of the pictures: the sheet names nothing. The index is drawn by
`python3 -I .claude/skills/draw-terrain/terrain_sheet.py index`.

## Contrast with the characters

Measured. Characters have a near-black outline around and between every part, and strong colours (see the
[character style](alttp-character-style.md)). Plants have **no outline at all** and stay within a narrow band of green.
That gap is what makes a character stand out on the ground. Only the flowers are brighter than the grass.

## Colours

Measured. Lightness is CIE L*, 0 to 100; hue is in degrees of CIE Lab.

| Colour    | Role                                          | Lightness | Against the grass | Hue |
|-----------|-----------------------------------------------|-----------|-------------------|-----|
| `#489848` | The grass, completely flat                    | 56        |                   | 140 |
| `#408848` | Light tone of the bush and the tall grass     | 51        | -5                | 143 |
| `#287838` | Dark tone of the bush, tall grass and stubble | 44        | -12               | 144 |
| `#307030` | The tuft                                      | 42        | -14               | 140 |
| `#285828` | The dark patch, the shadow of a flower        | 33        | -23               | 140 |
| `#508070` | The centre of a flower, greyer                | 50        | -6                | 170 |
| `#b0e8b8` | Petals: a pale mint, not white                | 87        | +31               | 147 |

The hue barely moves: the greens differ in lightness alone.

### In FamiCube

FamiCube has no greens this close together. Matching the lightness steps of the original does not work; judge by eye.

| Part                  | FamiCube      | Lightness | Hue | Status                                                              |
|-----------------------|---------------|-----------|-----|---------------------------------------------------------------------|
| Grass                 | `N` `#20b562` | 65        | 150 | In the game.                                                        |
| Its border            | `O` `#00604b` | 36        | 170 | In the game.                                                        |
| Marks on the grass    | `L` `#139d08` | 56        | 136 | Approved on the grass tufts. Yellower than `N`, so the marks show by their hue more than by their lightness. |
| Light leaves          | `L`           | 56        | 136 | Not drawn yet.                                                      |
| Dark leaves           | `O`           | 36        | 170 | Not drawn yet.                                                      |
| Shadows               | `K` `#004e00` | 28        | 136 | Not drawn yet.                                                      |
| Petals                | `=` `#ffffff` | 100       |     | Drawn on the flowers. `S`, the closest to the original's mint, looks grey and dull on `N`. |
| Flower centre         | `A` `#ffbb31` | 80        | 79  | Drawn on the flowers. `T`, the closest to the original, looks grey and dull too. |
| Shadow of a flower    | `O`           | 36        | 170 | Drawn on the flowers.                                               |

Learned, on the grass tufts:

- `I` or `O` marks on `N` look dark and peppery, and compete with the units.
- `I` marks on an `L` ground nearly match the original's lightness (56 and 41), but look heavy and brownish, and the
  black outline of the units stands out less.

## Sizes and shapes

Measured. Everything is built from 8x8 blocks, mostly grouped into 16x16. A person is about 16x24 on the same scale.

| Sprite            | Size             | How it is drawn                                                                                        |
|-------------------|------------------|--------------------------------------------------------------------------------------------------------|
| #0 Tuft           | 14x5             | One tone. Four separate blades curving outwards from a 2 px gap, 2–3 px thick and 1–2 px at the root.  |
| #1 Bush           | 16x15            | Two tones. A near circle with a few 1 px notches near its top, filled with nested leaf strokes 1–2 px wide. |
| #2 Tall grass     | 16x16            | Two tones, half and half. Fills its tile with strokes 1–2 px wide leaning into a V. Its 4 corner pixels are grass, so a field of it shows small gaps where four tiles meet. |
| #3 Stubble        | 16x16            | One tone. Tiny marks of 2–3 px, mostly L-shaped, spread evenly over about 30% of the tile.             |
| #4 Dark patch     | 24x24            | One tone, nine 8x8 pieces. A flat blob: only its top edge has blade tips, 1 px tall and 1–2 px apart; its sides and bottom are plain steps. |
| #5–#8 Flower      | 7 wide, 7–8 tall | Three tones. A plus sign of chunky blocks: a 3x2 centre, petals 2–3 px wide, a shadow.                 |

- **Shared motif:** the tuft, the bush and the tall grass are all blades fanning out from a low centre.
- **Symmetry:** the tuft, the bush and the stubble are exact left-right mirrors. The tall grass keeps the same plan on
  both sides, but only 67% of its pixels mirror, so a field of it looks less mechanical.
- **Animation:** the four flower tiles are three drawings, #6 and #8 being the same: probably a sway. The flower moves
  1 px, its side petals lift, and its shadow grows from 1 to 2 rows.

## Light and perspective

Measured.

- **Plants have no light direction:** no highlight, no lit side.
- **A plant gets its volume from tone alone:** the bush has a dark core at the top, its lightest area low in the front,
  and a dark rim at the base.
- **Only flowers cast a shadow**, straight down, 1–2 px, never diagonally: the same light as the characters'.
- **Seen from above, tilted.** Upright things point up the screen, blade tips at the top and roots at the bottom. The
  flower is a flat view from above, and only its shadow lifts it off the ground.

## Level of detail

Measured.

- **Tones:** one for a mark on the ground, two for a plant, three for a flower.
- **Flat fills:** no dithering, no anti-aliasing, almost no single stray pixels.
- **The ground itself is empty.** Detail sits in separate objects, never as noise over the ground.

## A terrain that repeats

Learned, on the [grass tufts](../../resources/decoration/grass-tufts.png). The sheet does not show how the original
spreads its objects over a field, and the game draws one full terrain piece on every tile, so a texture repeats every
32 px.

- **The closest model is the stubble (#3)**, small marks spread evenly, not a tuft or a flower standing alone: whatever
  stands out appears once on every tile.
- **Six marks per 32x32 tile, 9% of it.** With four, the repeat shows as staggered rows. With six, it still shows
  faintly as diagonals over a big field. Hiding it better takes several full pieces to choose from, which the game does
  not have.
- **Marks of about the same size, each of its own shape**, and not mirrored: 6–10 px wide, 4–5 px tall, two or three
  blades, 2 px thick and 1 px at the root. Thinner blades read as ticks. A mirrored or repeated shape reads as a stamp.
- **Spread them so no row, column or diagonal lines up**, the wrap over the edges included. Let a script propose
  placements, and choose by eye on the 1x field, squinting.

## Flowers

Learned, on the [flowers](../../resources/decoration/flowers.png).

- **A plus sign, smaller than the original's:** 6x6 with petals and centre 2 px wide, and a bud of 4x3, each with a 1 px
  shadow under its side petals and its lowest one. Two sizes read as a patch of flowers, one as a stamp.
- **Four per 32x32 tile, 8% of it:** two big and two small. They are the brightest thing on the ground, so a line of
  them shows more than a line of tufts: keep the two big ones far from a shared row, column or diagonal.
- **At least 1 empty pixel between them and every grass tuft**, so a tile can hold both and neither covers the other.
- **Over 5 px tall, yet walkable:** seen flat from above, with only a thin shadow, they don't read as in the way.

## Walkable ground

Learned, on the grass tufts.

- **Low and open:** marks, flowers aside, at most 5 px tall against the hero's 24, one tone, no shadow, no dark base.
  What has a shadow or a dark base stands up, and reads as something in the way.
- **No filled shapes:** flat patches with blade tips on top looked like bushes or lily pads.
- **Clear feet:** every unit stands on the same spot of the texture. Keep columns 25–31 and 0–6 of rows 10–12 of the
  full terrain piece empty, the 14x3 px under the feet of the hero.

## Terrain transitions

Learned, on [grass over sand](../../resources/decoration/grass-over-sand.png),
[sand over water](../../resources/decoration/sand-over-water.png) and
[sand over lava](../../resources/decoration/sand-over-lava.png), the decorations that cover a terrain transition. The
sheet shows no terrain transition.

- **Keyed to the lower terrain:** the decoration lies on the tiles of the terrain drawn below: the sand, the water or
  the lava. Its pieces are opaque and paint both sides of the terrain transition, so the straight border under them
  never shows. Pieces 0 and 15 are empty.
- **Pieces join in the middle of the tile sides.** The pixels there must be the same for every pair of pieces that can
  be neighbours: check it with a script, not by eye.
- **The lower terrain decides what separates the two:**
  - **Water has a thin dark line and foam**, brighter than the ground, although plants have neither: wet sand `t`
    `#c59782`, the line `v` `#5c3c0d`, broken foam `=` `#ffffff`. Its line is lighter than the outline of the units, so
    they still stand out on it.
  - **Lava has no dark line:** a bright lip does it, so the outline of the units is the only dark line around. Burnt
    sand `x` `#ad4e1a`, the lip `y` `#f68f37` and its broken streak `A` `#ffbb31`.
- **The curves tell what the lower terrain is:** water laps in swells, lava creeps in fat tongues.
- **One blunt swell every 32 px, leaning to a side**, and a curve of its own for each of the four straight pieces. A
  sharp tooth per tile looks stamped.
- **The swells of facing sides don't line up:** when they do, a strip of one tile looks like a caterpillar.
- **A band of 3 to 7 px**, so a strip of one tile between two terrain transitions keeps its own colour in the middle.
- **Nothing small inside the band:** cracks or embers look like stitching at this size.
- **Judge a strip at 1x:** a zoom hides its rhythm.
- **A unit may stand on a terrain transition:** the empty strip under the feet only holds for the full terrain piece.

## In the game

- **Scale:** one SNES pixel is one pixel here. A tile is 32x32, shown at 2x: a bush of the original fills a quarter of
  it.
- **Terrain pieces:** a terrain is a 512x32 sheet of 16 terrain pieces of 32x32 (see [ADR
  0025](../adr/0025-terrain-transitions-drawn-by-the-screen-on-a-dual-grid.md)). Draw the texture in piece 15, the full
  terrain, on its own layer. `terrain_sheet.py marks` puts it in the others, at the same coordinates, so the pattern
  continues across pieces.
- **Borders:** a mark the border would cut, or touch, is left out of that piece whole: cut marks look like stray pixels.
  The border keeps its shape and colour.
- **Decorations** (grass tufts, flowers) lie on the tiles whoever builds a world places them on, over any terrain (see
  [ADR 0026](../adr/0026-decorations-are-their-own-subdomain-with-no-placing-rules.md)). A decoration is a 512x32 sheet
  too, of 16 decoration pieces on a transparent background, with no base and no border. Its marks stay as clear of the
  border a terrain has in each piece as the grass tufts do, and none is cut: a lone tile still shows 3 whole tufts, or 2
  whole flowers.

## Checklist

1. The ground is flat, and stays the colour the game has unless a better one is shown beside it.
2. Marks and plants a step darker than the ground, in its own hue or near it; no outline; nothing brighter than the
   ground but flowers.
3. One tone for marks, two for plants, three for flowers; flat fills, no stray pixels.
4. Blades fan out from a low centre, tips up, 2 px thick, 1 px at the root.
5. No light direction; a shadow only under what stands up, straight down.
6. A repeated texture: about six marks of similar size and different shapes, no landmark, no line of marks.
7. Walkable ground: marks, flowers aside, at most 5 px tall, no filled shape, the strip under the feet empty.
8. The same texture in all 16 pieces, no mark cut by a border.
9. A look at the field at 1x and 2x, with the hero on it, beside today's terrain.
10. A drawing that covers a terrain transition follows [Terrain transitions](#terrain-transitions) instead where the two
    differ.
