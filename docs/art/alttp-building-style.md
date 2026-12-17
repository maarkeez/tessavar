# The building style of A Link to the Past

> **Summary:** How *A Link to the Past* (SNES) draws a house, measured pixel by pixel on a sheet of its house tiles, and
> how the game's buildings follow it. Read it before drawing a building that is not a tree: a house, a hut, a shop, a
> shrine, a fortress; the [`draw-building` skill](../../.claude/skills/draw-building/SKILL.md) walks through drawing one.

In short: a roof seen from above on about three quarters of the height, framed by a thick beam of wood; a short front
wall under it, in the shadow of the eave; one thin dark outline around and between the parts, none between the planes
of the roof; two tones for a roof and three for the wood, lit from above; a mirror, built from 8x8 tiles that repeat.

Sections say whether a rule was **measured** on the reference sheet, **inferred** from it for the game, or **learned**
by drawing for the game: the [fortress](../../resources/building/fortress.png), in three rounds, taught the last.

## The reference sheet

A sheet of the house tiles of *A Link to the Past*, 344x210, in 21 colours on white, at their original size. It is not
in the repository, as its pixels are Nintendo's; the measures below are taken from it. Each piece has a number:

| #  | Size  | Piece                                                                  |
|----|-------|------------------------------------------------------------------------|
| 0  | 96x48 | Blue roof, the roof of `#8` recoloured, its corners apart              |
| 1  | 32x16 | Plaque with letters, on the blue roof                                  |
| 2  | 96x48 | Mint roof with five knobs, a perfect mirror                            |
| 3  | 50x50 | Leafy roof in 16x16 blocks, over a teal stone wall with a door         |
| 4  | 16x24 | Narrow window of two panes                                             |
| 5  | 32x24 | Red brick panel with a dark opening, between two posts                 |
| 6  | 32x24 | Plank wall between two posts, its middle missing                       |
| 7  | 64x96 | Red house with a star and a skull, on a raised base with steps         |
| 8  | 64x64 | Red house, the most complete: roof, eaves, wall, window                |
| 9  | 32x32 | Door in an arch, between two posts                                     |
| 10 | 32x24 | Sign of a quill on a book, on a red roof                               |
| 11 | 32x40 | Open archway, its right half missing                                   |
| 12 | 32x16 | Dark red panel with a post                                             |
| 13 | 32x16 | Crest with a red gem                                                   |
| 14 | 16x24 | Skull on a post                                                        |
| 15 | 32x16 | Tan slab, dark at its right end                                        |
| 16 | 8x16  | A sliver of the slab                                                   |

`#8` at its full size, its bands from the top: an eave beam with a rafter end every 8 px (rows 0–3), the back slope,
the deck and its chimney (4–19), the front slope (20–39), the front eave (40–45), its shadow (46–47), the wall and its
window (48–60), the sill (61–63).

**It is a tileset, not a picture of whole houses.** The white holes are tiles it leaves out because they repeat: the
other half of a mirror, more of a fill. Only the red house `#8` shows a building edge to edge on its four sides, and
most numbers below are measured on it. The names (plaque, crest, archway, ...) are a reading of the pictures: the sheet
names nothing.

Rows and columns below count from the top left corner of a piece.

## What makes the family

Inferred from what the pieces share, and what they do not.

| Keep                                                                     | Free                                                       |
|--------------------------------------------------------------------------|------------------------------------------------------------|
| A roof seen from above on about 70% of the height, a front wall on 25%   | The roof: planes in a frame of wood, cloth with knobs, leaves |
| A frame around the roof, thickest at the front eave                      | Its colour, a pair of tones of one hue                     |
| A shadow under the front eave, across the top of the wall                | The wall: plaster, planks, bricks or stone                 |
| The top of the roof high, its back slope thin and its front slope tall   | The emblem: a chimney, a star, a skull, a sign             |
| A 1 px outline around and between the parts, none between roof planes    | The width, in steps of 16 px                               |
| Two tones a roof, three and a pale highlight for the wood, from above    | Windows, and where the door stands                         |
| Corners cut on the diagonal, flat sides, no curve in the silhouette      | A raised base with steps                                   |
| A mirror, details repeating every 8 px, no texture and no dithering      |                                                            |

## Dimensions

Measured. Every piece is a whole number of 8x8 tiles, and nearly all of 16x16 blocks.

| Piece                       | Size  | Made of                                                                       |
|-----------------------------|-------|-------------------------------------------------------------------------------|
| Red house `#8`              | 64x64 | Roof and eaves on rows 0–45, the eave's shadow on 46–47, wall and sill on 48–63 |
| Red house on a base `#7`    | 64x96 | Roof on rows 0–53, a raised base on 54–79, steps 16 wide down to row 91         |
| Mint roof `#2`              | 96x48 | A roof alone, with no wall                                                    |
| Blue roof `#0`              | 96x48 | `#8`'s roof, its corners set 32 px apart                                      |
| Door in an arch `#9`        | 32x32 | An arch on rows 7–15, a leaf of 16x15 under it, a post of 6 px on each side    |
| Open archway `#11`          | 32x40 | An arch, and an opening of 16x16                                              |
| Window of `#8`              | 16x13 | A frame, a lattice of 14x6, a lit sill                                        |
| Narrow window `#4`          | 16x24 | A frame, two panes of 4x3                                                     |
| Chimney of `#8`             | 8x8   | A ring                                                                        |
| Star of `#7`                | 24x24 |                                                                               |
| Plaque `#1`, crest `#13`    | 32x16 |                                                                               |

- **Against a person** (16x24, see the [character style](alttp-character-style.md)): `#8` is 4 times as wide and 2.7
  times as tall. Its door is one person wide, and door and arch together are 24 rows, a person's height: the leaf
  alone is 15.
- **The roof is 72% of `#8`'s height**, the eave's shadow 3% and the wall 25%: 46, 2 and 16 rows.
- **Widths go in steps of 16 or 32:** 32 for a door, a sign or a window panel, 64 for a small house, 96 for a big roof.

## Perspective

Measured.

- **From above and in front, tilted**, as the characters and the trees. A plane that faces up is drawn at its full
  size, a plane that faces the camera is squashed, and a side wall is not drawn at all: the sides of a house are the
  side beams of its roof.
- **No vanishing point.** Horizontals stay horizontal and verticals vertical. The slants are few, and on simple ratios:
  the hips of `#8`, 1 column every 2 rows, the seams of the mint roof, 2 columns every row, the cut corners, 1 every
  row.
- **The top of the roof sits high.** On `#8`, the flat deck on top of the roof covers rows 5–19 of a roof of 46: its
  centre is a quarter of the way down. The back slope behind it is 1 to 4 rows, the front slope in front of it 20, from
  the deck to the eave. As on the tree, that difference gives the roof its depth.
- **A beam shows its top, its front and its underside**, from light to dark, and an arch shows the thickness of its top:
  on `#9`, a pale row runs along the top of the arch, then two darker rows curve down into the doorway.
- **Bigger is wider, not deeper:** `#0` is `#8`'s roof with more of its middle tiles between the corners. The roof keeps
  its height.

## Shapes

Measured on `#8` unless said.

- **The silhouette is a rectangle with cut corners:** 3 steps of 1x1 at the top corners, 5 at the bottom ones. Its sides
  are straight. Only ornaments break it: the curls on top of `#7`'s corners, its base and its steps. Learned: battlements
are the other case, cut into the outline on the walls' rhythm of 8 px, at least 2 rows deep, on straight edges only.
- **A frame of wood around the roof.** At the top, a beam of 2 rows with a rafter end every 8 px, 5 px of wood between 3
  of outline. At the sides, beams 3–4 px wide whose inner edge waves every 8 rows. At the front, the eave, 6 rows of
  wood that curl up into the side beams at the corners.
- **A hip roof under it.** The flat deck is a rectangle 32 wide, half the roof, with a rim of 1–2 px of wood and no
  outline: with one, the deck looks like a framed picture. Four planes
  slope away from it; the hips between them are lines of the light tone, 2–3 px wide, that run from the deck's lower
  corners towards the eave corners, thin to 1 px and stop 2 rows short of the eave. The back plane is a single light row
  with dark sides; the front one starts with 2 light rows under the deck, then is dark.
- **The chimney is a ring of 8x8** on the deck, 4 px right of its centre: a dark middle, a lit lip at its bottom.
- **The front wall is a band:** 13 rows of light wood between the eave's shadow and the sill, posts at its corners, a
  window or a door in it. Learned: draw it in the light tone of its material with joints in the mid one; a wall in the
  mid tone hid the fortress's gate. The sill is one dark row and one light row over the outline.
- **The door leaf is 16 wide**, of planks, with a small window (a heart on `#9`) and a lock; an arch as wide as two
  leaves stands over it and rises into the eave. An open door is the outline colour inside, over a strip of floor.
- **The other roofs** follow the same frame of outline, rim and planes, in their own material:
  - the mint roof `#2` has no wood: a rim of the mid tone, broad light areas, seams of the mid tone from the knob at the
    top centre towards the corners, 2 columns every row, and 5 round knobs of about 8x8;
  - the leafy roof `#3` is the [terrain style](alttp-terrain-style.md)'s bush made big: clumps of two greens
    with scalloped edges of 3–5 px, in blocks of 16x16, in the greens of the grass and of its tuft;
  - the blue roof `#0` is `#8`'s.
- **One emblem says what the building is:** a chimney, a star and a skull on `#7`, a plaque with letters `#1`, a quill
  on a book `#10`, a crest `#13`. Each is 8 to 32 px, on the roof or over the eave.
- **A mirror.** The mint roof, the archway and the windows are perfect mirrors. `#8` breaks it twice: the chimney, and
  the corners of its wall, the left one light and the right one dark. The door breaks it only with its lock, and `#7`
  with 26 pixels at the top of its steps.
- **Tiles repeat:** the assembled half of the sheet holds 309 whole tiles of 8x8, of which 168 are distinct once a
  mirrored tile counts as the same. Details repeat with the tiles: the rafter ends and the waves of the side beams every
  8 px, the blocks of the arch and the bands of the door's posts every 4.

## Light

Measured.

- **From above, never from a side**, as the characters and the trees. What faces up is light (the deck, the top row of
  the back slope, the tops of beams, arches and sills), what faces the camera is in the mid tones, what faces down is
  dark. One exception: the wall of `#8` is light at its left corner and dark at its right one.
- **The roof is mostly shade.** Its slopes are the dark tone; only the deck, the hips and the top row are the light one.
  On the mint roof, the light tones fill the middle and the edges darken, most at the bottom: light, mid, dark, then the
  outline, over 5 rows.
- **The front eave casts a shadow:** 2 rows of the outline colour across the whole top of the wall, under 6 rows of a
  beam lit on top and dark below.
- **Openings are dark with a lit bottom edge:** the inside of the archway, the heart in the door, the chimney.
- **The pale highlight is rare:** 3% of `#8`, on edges that face up: the top of an arch, a window's frame and sill.
- **A shadow on the ground only beside a raised base:** `#7`'s base and steps have 1–3 px of the tree's two shadow greens
  beside them. `#8` casts none: the grass in its cut corners is plain.

## Colours

Measured. Lightness is CIE L*, 0 to 100; hue is in degrees of CIE Lab.

| Material                       | Colours, dark to light                     | Lightness        | Hue     |
|--------------------------------|--------------------------------------------|------------------|---------|
| Outline                        | `#283028`                                  | 19               | 144     |
| Outline of `#1`, `#4`, `#15`, `#7`'s base | `#282828`                       | 16               |         |
| Wood                           | `#705840` `#987850` `#b89868`, pale `#b8b088` | 39 / 53 / 65 / 72 | 70–80, the pale 99 |
| Red roof                       | `#683838` `#905050`                        | 30 / 42          | 24      |
| Blue roof                      | `#284860` `#406888`                        | 29 / 42          | 258     |
| Mint roof                      | `#508070` `#78b890` `#b0e8b8`, shine `#d0f0d0` | 50 / 70 / 87 / 92 | 147–170 |
| Leafy roof                     | `#307030` `#489848`                        | 42 / 56          | 140     |
| Wood of `#7`'s base            | `#605030` `#887040` `#a89060`              | 35 / 48 / 61     | 85      |
| Shadow on the ground           | `#285830` `#286840`                        | 33 / 39          | 145–151 |

- **The outline is a near black tinted green**, `#283028`, not the characters' `#282828`, which only outlines plaques, a
  window and `#7`'s base. To the eye they are the same.
- **A roof is two tones 12–13 apart, and a recolour keeps their lightness:** red and blue are 30 / 42 and 29 / 42. Only the
  mint roof, the brightest piece, has four tones.
- **The wood steps by 12–14**, then 7 more to the pale highlight, which is greyer and yellower than the rest.
- **Muted and shared.** Every colour but the grass is greyer than it. Learned: an emblem may still have one saturated
  accent, as the fortress's red shield, or it does not read. The red is the light tone of the red tree, the
  base's wood is the tree's roots, the shadow is the tree's, and the leafy roof is the grass and the tuft of the
  [terrain style](alttp-terrain-style.md).
- **A piece uses 5 to 8 colours**, `#7` 14 with its base. `#8` is 43% roof (23% dark, 20% light), 40% wood and 18% outline.

## Outline

Measured.

- **1 px around the silhouette and between the parts:** around every beam, rafter end, ornament, door, window and post.
- **None between the planes of a roof:** colour parts them, and the hips are light lines, not dark ones.
- **Some dark areas are not outline but shade:** the eave's shadow, the inside of an open door, the panes.
- **Its share follows the detail:** 12% of the mint roof, 18% of `#8`, as much as the tree, 26% of the door, 29% of the
  ornate `#7`.

## Level of detail

Measured.

- **Flat fills, hard edges.** No dithering, no anti-aliasing against the grass, no gradient but the stepped bands of the
  mint roof. The dark red panel `#12` is the one piece with a scatter of pixels.
- **Calm roofs, busy edges.** The planes of a roof are big areas of one tone; the detail is in the frame, the eave, the
  door, the windows and the emblem.
- **Materials by their joints, not by texture:** planks are dark lines every 4–5 px, beams their rafter ends and waves,
  bricks staggered blocks, an arch blocks every 4 px, leaves scalloped clumps. No wood grain, no shingles.
- **Small symbols instead of words:** a heart, a quill and a book, a skull, a star. Letters only on a plaque.

## Beside the trees and the characters

Measured.

|                   | [Tree](alttp-tree-style.md) | Building                          | [Character](alttp-character-style.md) |
|-------------------|-----------------------------|-----------------------------------|---------------------------------------|
| Outline           | 2 px, 18% of it             | 1 px, 12–29% of it                | 1 px, about half                      |
| Its colour        | `#282828`                   | `#283028`                         | `#282828`                             |
| Tones             | 2 leaves, 3 wood            | 2 roof, 3 wood and a pale one     | 2 and a shine                         |
| Lightness step    | 6–15                        | 12–14                             | Big                                   |
| Top, in the height | The crown, 70%             | The roof, 72%                     | The head, about half                  |
| Shadow on the ground | Between the roots        | Beside a raised base only         | Under the feet                        |
| Mirror            | Perfect                     | All but one-off details           |                                       |

## A building for the game

Inferred from the sheet, then learned on the [fortress](../../resources/building/fortress.png): 128x128, four round
towers, a flat roof, drawn in three rounds with the user.

### Size

- **The hero's pixels:** one SNES pixel is one pixel here, as for the characters and the trees. A tile of the game, 32x32
  shown at 2x, is 2x2 blocks of the original. `#8` would take 2x2 tiles, the woodland tree's block, and the mint roof is
  3 tiles wide.
- **Whole tiles, every one taken:** 64x64 for a small house, 96x64 or 96x96 for a big one, 128x128 as the fortress.
  Buildings are drawn at 32 px per tile; `BuildingImageResourcesTest` checks it. On 64 rows, the original's proportions
  give 46 rows of roof, 2 of shadow and 16 of wall.
- **Bigger: the areas grow, the details keep their size.** Learned. On 128 rows the fortress keeps about 70% of top and
  30% of wall, but its rhythms stay 8 px, its outline 1 px, its eave's shadow 2 rows, its rims 2 px and its stone courses
  6 rows. "Bigger is wider, not deeper" holds for a house made wider; a building on a bigger block grows both ways.
- **Corners, then fill.** Draw the corner tiles and the middle ones, keeping the 8 px periods, so that a wider house
  repeats its middle as `#0` does.
- **Transparent where the original shows grass:** the cut corners, beside a base, under a wall set back between two
  towers. A ground shadow, when there is one, is green, as the tree's.

### Roofs

- **A flat roof is fine where a hip roof is not needed.** Learned: the user preferred it on the fortress. It is one plane
  seen from above, calm, in a mid-dark tone (`P` on the fortress), darker only where walls shade it: 2–3 rows under the
  back wall, 2 columns beside the side walls, 2 rows under a tower's base.
- **A light, saturated flat plane inside a rim reads as a pool**, and a large deep blue one can read as water on the
  grass. Lines every 8 px read as slats or steps; seams every 16 px read as sheets of metal.
- **On a hip roof, keep the light tone to small areas:** `o` is 22 lighter than `p`, against the original's 12, and a deck
  of `o` bigger than about 30x12 reads as a pink panel.

### Round towers

Learned. The sheet has no tower; these rules come from the fortress, where the user found the first towers seen
straight down, "just top view", and their courses straight.

- **One ellipse for every circle of a tower:** its crown, its courses and its base, about 2:1 (30x16 for a tower 30 wide).
  The front arc rises from the middle to the sides, with long flat steps in the middle and short ones at the edges: 0 to
  6 rows on the fortress. A 30x18 ellipse already looks like a barrel.
- **The crown is a foreshortened ring, from back to front:** a thin back of 3 rows (outline, a pale row, a light row);
  the hole high, its inner face 2 rows, then a dark floor; a front top of 3 rows; the front merlons' faces, 5 rows,
  following the arc down and round. Draw it by hand, the left half then mirrored: rings computed from a formula give
  ragged crenels.
- **Crenels keep the walls' rhythm** of 8 px round the ring (12 round a 30-px tower), leaving out the two seen edge on
  at the sides. Front crenels open into the dark hole: drawn as black squares, they read as eyes.
- **The body is a cylinder:** lit in the middle (about 40% of the width), mid on each side, dark at the edges. Courses
  follow the arc; vertical joints every 30° of the plan, staggered by 15°, so the blocks narrow towards the sides on
  their own. Joints are one tone darker than their band, and none on the darkest one.
- **A tower reads round only if it stands proud** of the walls: it rises above them (4 rows on the fortress), and the
  wall between two front towers ends where their bases have risen at the sides.
- **Faces.** Two front crenels with a curved shadow under the ring make a face; so do arrow slits over a gate, as the tree
  guide warns. A one-off that breaks the mirror must not look like a game object: a trapdoor on a roof read as a chest.

### Joins

Learned. On the second fortress the walls slid out from under the back towers, which seemed to pop up; the user asked
for them to look built together.

- **A tower rises above the walls it joins.** A wall's top meets the tower on its body, under the rim. A wall starting
  right under the crown's outline makes the tower look set on top of it.
- **Whichever part is in front decides the join.** A wall coming towards the camera ends on the tower's body, never with
  the tower's base outline across it. A wall going away or sideways passes behind the tower, whose outline is the join.
- **Straight meets round on the round part's arc**, each layer at its own height: the walk on the arc, the merlons 2 rows
  higher.
- **One material joins with its dark tone, not the outline:** one row of `U` as the seam, the near part's side outlines
  running up to it, as `#8`'s frame turns its corners with no line across. `W` stays for the silhouette and where one
  part hides another.
- **Put the join on a course joint**, so it carries the wall's line round the tower, and give the far part enough body to
  be met: the crown's shadow and at least one course above the wall.
- **Touching parts share one ramp and one course height.**

### Clean corners

Learned: on the first fortress, the sill and the bottom outline ran past the cut corners. Compute every bottom row
(plinth, sill, outline) from its column's silhouette, then check that the bottom rows hold only the columns inside the
shape.

### Asset rules and layers

- **Outline `W`**, as on every building, for both of the original's near blacks; the eave's shadow can be `W` too.
- **Outlines on curves are 4-connected:** an 8-connected border doubles the outline on every step of an arc.
- **A ramp of layers per material**, light to dark, each shade going on under the light above it, so a recolour or a
  redraw of a light leaves no hole. The fortress has `emblem`, `outline`, `shadow`, `iron`, `wood-mid`, `wood-dark`,
  `roof-light`, `roof-shade`, `stone-pale`, `stone-light`, `stone-mid` and `stone-dark`.

### In FamiCube

Judge by eye, on the grass and beside the hero, as for the terrain and the trees.

| Part          | Original        | FamiCube                  | Lightness           | Status                                          |
|---------------|-----------------|---------------------------|---------------------|-------------------------------------------------|
| Outline       | 19              | `W`                       | 7                   | The asset rules.                                |
| Stone         |                 | `U` / `Y` / `Z` / `+`     | 38 / 52 / 69 / 86   | Approved on the fortress, as on the campfire's stones. `+` on edges that face up only. |
| Flat roof     |                 | `P`, shaded `V`           | 33, 11              | Approved on the fortress. `T` shaded `P` looked like a pool. |
| Wood          | 39 / 53 / 65    | `v` / `u` / `t`           | 28 / 52 / 66        | Approved on the woodland tree's roots. `u` turns orange in big areas. |
| Pale highlight | 72             | `s`                       | 86                  | Not drawn yet. Brighter than the original: keep it to edges. |
| Red roof      | 30 / 42         | `p` / `o`                 | 35 / 57             | Drawn on the first fortress; `o` only in small areas. `p` / `i` was muddy on the tree. |
| Blue hip roof | 29 / 42         | `P` / `T`                 | 33 / 64             | Drawn on the first fortress's variant. `V` / `P` reads as a hole, and `P` / `U`, 5 apart, hides the hips. |
| Mint roof     | 50 / 70 / 87    | `O` / `T` / `S`           | 36 / 64 / 95        | Not drawn yet. `O` turns teal in big areas.     |
| Leafy roof    | 42 / 56         | `K` / `I`                 | 28 / 41             | The woodland tree's leaves.                     |
| Emblem        |                 | `r`, `A`, `+`             |                     | Approved on the fortress's shield: one saturated accent. |
| Ground shadow | 33, rim 39      | `K`, rim `O`              | 28, 36              | Approved on the woodland tree.                  |

## Checklist

1. A canvas of whole tiles, 64x64 for 2x2: about 46 rows of roof, 2 of shadow and 16 of wall. Bigger, the areas grow
   and the details keep their pixel size.
2. The silhouette first: a rectangle with cut corners, 3 steps at the top and 5 at the bottom, its outline 1 px; or
   round towers on one ellipse.
3. The frame: a beam at the top with a rafter end every 8 px, side beams of 3–4 px, a front eave of 6 rows; or walls
   with battlements on the same rhythm.
4. The roof: a deck high up, a back slope of a few rows and a front one of about 20, light hips at 1 in 2, dark slopes,
   no outline between them; or a flat plane, calm, shaded only by the walls.
5. The eave's shadow, 2 rows, then the wall in the light tone with mid joints, its door, 16 wide under an arch (24 for a
   gate), and its windows; a lit sill.
6. One emblem: a chimney, a sign, a symbol, with one saturated accent at most.
7. Light from above: tops light, fronts mid, undersides dark, openings dark with a lit bottom edge, the pale tone rare.
8. Joins: what is in front decides; a tower rises above its walls; one material joins with its dark tone.
9. The left half, then mirrored; break the mirror only for a detail such as a chimney or a lock, and no faces.
10. Flat fills, no texture, no dithering; materials by their joints, repeating every 8 px; every bottom row inside the
    silhouette.
11. A look at 1x, 2x and up close on the grass beside the hero, and in the game: it reads as what it is, its roof and
    towers as seen from above and in front, and the hero stands out in front of it.
