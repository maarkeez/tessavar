# The tree style of A Link to the Past

> **Summary:** How *A Link to the Past* (SNES) draws a tree, measured pixel by pixel on a small reference sheet, and how
> the game's trees follow it. Read it before drawing a tree or another big plant that stands in the way; the
> [`draw-tree` skill](../../.claude/skills/draw-tree/SKILL.md) walks through drawing one.

In short: a dome seen from above, its leaves in light tiers on a darker crown; a dark band under it, and chunky roots on
an arc; one thick dark outline; two tones for the leaves and three for the wood; a perfect mirror, with no texture at
all.

Sections say whether a rule was **measured** on the reference sheet or **learned** by drawing for the game. The sheet
shows one tree, so its numbers describe that tree: [what makes the family](#what-makes-the-family) says which ones to
keep.

## The reference sheet

[`art/drafts/tree-reference.png`](../../art/drafts/tree-reference.png) holds 3 trees of *A Link to the Past* on a
256x256 sheet, in 11 colours on white, each 64x80 at its original size. Each has a number: refer to a tree as `#2`.
[`art/drafts/tree-reference-sprites.csv`](../../art/drafts/tree-reference-sprites.csv) gives the box of every number,
and the index shows them:

![The green tree at 8x with its columns and rows, and the three trees at 2x](alttp-tree-reference-index.png)

The index is drawn by `python3 -I .claude/skills/draw-tree/tree_sheet.py index`.

**The three are one drawing.** Only the two colours of the crown change: the outline, the roots and the shadow are the
same, pixel by pixel. The sheet therefore shows how one tree is drawn, not how one kind of tree differs from another.

Rows and columns below count from the top left corner of a tree.

## What makes the family

Learned. A new tree keeps the left column and is free in the right one: the reference tree and the game's
[woodland tree](../../art/drafts/woodland-tree.png) share the first and differ in all of the second.

| Keep                                                                  | Free                                                                  |
|-----------------------------------------------------------------------|-----------------------------------------------------------------------|
| A crown seen from above, about three quarters of the height           | Its silhouette: a circle with small bumps, or big clumps with notches |
| Light tiers on a darker crown, their centres sliding up to a high apex | The tiers: smooth continuous rings, or scalloped clumps of leaves     |
| Two leaf tones of the same family of colour, flat, with no shine      | Which two                                                             |
| A black band where the crown hides and darkens the wood               | Whether a stump shows under it                                        |
| Roots that fan out on an arc, dark, light on the tips alone           | How many, and how many joints each has                                |
| A thick outline around the whole, and none between the leaves         |                                                                       |
| The mirror, and the shadow only between and just beside the roots     |                                                                       |

## Dimensions

Measured.

| Part                    | Size  | Rows  | Columns |
|-------------------------|-------|-------|---------|
| Whole tree              | 64x80 | 0–79  | 0–63    |
| Crown, with its outline | 64x57 | 0–56  | 0–63    |
| Roots below the crown   | 48x23 | 57–79 | 8–55    |

- **Against a person** (16x24): 4 times as wide and 3.3 times as tall.
- **The crown is 70% of the height** and the widest part. The roots stay within its width.
- **Wider than tall:** the crown is 0.9 as tall as it is wide.

## Perspective

Measured.

- **From above and in front, tilted**, as the characters. The top of the crown faces the camera, and it hides the trunk
  whole: only the roots show under it.
- **The apex sits high:** the innermost ring is centred on row 18, a third of the way down the crown, not in its middle.
- **The rings slide up as they shrink.** Their centres are on rows 28 (the crown), 25.5, 20 and 18. That slide, and
  nothing else, turns flat rings into a dome.
- **Bands are thin behind the apex and thick in front of it**, down the middle column:

| Band         | Behind the apex | In front of it |
|--------------|-----------------|----------------|
| Outer shade  | 1               | 6              |
| Outer light  | 3               | 7              |
| Middle shade | 4               | 11             |
| Middle light | 3               | 5              |
| Inner shade  | 3               | 5              |
| Inner light  | 7, the whole disc |              |

## Shapes

Measured.

- **The crown is a circle with small bumps.** Straight sides on rows 20–35; a curve that steps one pixel at a time; a
  ledge of 5 px on each side of the top (row 4), which makes a top lobe and two shoulders; a bottom lobe 16 px wide that
  hangs 2 rows lower. No leaf ever breaks the silhouette.
- **The leaves are rings, not leaves:** three light ones on the shade, of 52x48, 24x23 and a disc of 8x7.
- **The rings are wavy, not ovals.** The outer one is 5–6 px wide at its sides and swells to 11 at its two lower
  corners, then runs flat across the front and narrows into a small lobe. The bends follow the bumps of the silhouette:
  they suggest tiers of leaves.
- **Five roots fan out from under the crown:** one to the front, two on the diagonals, and two at the sides that only
  show their tip beside the crown.
- **Their tips lie on an arc:** the side ones end on row 54, the diagonal ones on row 71 and the front one on row 79.
  The base closes the circle the crown begins.
- **A root is a chain of three knuckles**, rounded blocks of 12x6 to 7x8, each with its own outline, the last one a
  blunt tip. The joints say "wood": there is no bark texture.
- **A perfect mirror:** not one pixel differs between the halves. The tree is 72 blocks of 8x8, of which only 36 are
  distinct.

## Light

Measured.

- **From above, never from a side**, as the characters.
- **The crown is shaded towards its bottom:** its outer shade is 1 row at the top, 4 px at the sides and 6 rows at the
  bottom. The rings themselves are not a highlight, and there is no shine.
- **The crown is mostly shade:** 64% shade, 36% light.
- **The crown darkens what is under it.** Between crown and roots, the outline thickens into a black band, up to 10 rows
  at columns 8–10. The first knuckles are almost all in the dark tone, the middle ones have a band of the mid tone along
  their ridge, and only the 5 tips have the light one, 26 px in total.
- **The shadow on the ground is contact only:** it fills the gaps between the roots, straight down, and never reaches
  past the crown's width. It has two greens, a dark core and a rim of 1–3 px in the lighter one.

## Colours

Measured. Lightness is CIE L*, 0 to 100; hue is in degrees of CIE Lab.

| Part        | Light          | Shade          | Lightness | Against the grass (56) | Hue     |
|-------------|----------------|----------------|-----------|------------------------|---------|
| Yellow #0   | `#989030`      | `#706828`      | 59 / 44   | +3 / -12               | 100     |
| Red #1      | `#905050`      | `#703838`      | 42 / 31   | -14 / -25              | 25      |
| Green #2    | `#286840`      | `#285830`      | 39 / 33   | -17 / -23              | 151/145 |
| Shadow      | `#286840`      | `#285830`      | 39 / 33   | -17 / -23              | 151/145 |

| Wood        | Dark           | Mid            | Light     | Lightness              | Hue     |
|-------------|----------------|----------------|-----------|------------------------|---------|
| Roots       | `#605030`      | `#887040`      | `#a89060` | 35 / 49 / 61           | 85      |

- **The outline is `#282828`**, the characters' own.
- **Light and shade share a hue** and differ by 6 to 15 in lightness: a much smaller step than on a character.
- **Muted:** the tree is greyer than the grass, and darker but for the light of the yellow one, so the units are still
  what stands out.
- **The green tree has 6 colours:** its two leaf greens are the two greens of the shadow.

## Outline

Measured.

- **2 px around the crown**, 1 px only at its very top; **1 px in the roots**, around and between the knuckles.
- **No outline between the rings:** colour alone parts them. Inner lines belong to the wood.
- **18% of the tree is outline**, against about half of a character: big calm areas of colour, not small cells.

## Level of detail

Measured.

- **Two tones for the leaves, three for the wood.** Flat fills: no dithering, no anti-aliasing, no stray pixels, no
  single leaves.
- **Detail grows towards the ground:** the crown is three rings on 70% of the height, and the roots hold nearly all the
  small shapes. The eye reads a quiet mass standing on something solid.

## Between a character and a plant

Measured.

A tree borrows from both the [characters](alttp-character-style.md) and the [plants on the
ground](alttp-terrain-style.md):

|                  | Plant on the ground | Tree                  | Character           |
|------------------|---------------------|-----------------------|---------------------|
| Outline          | None                | 2 px, 18% of it       | 1 px, about half    |
| Tones            | 1–2                 | 2 leaves, 3 wood      | 2 and a shine       |
| Lightness step   | Small               | Small                 | Big                 |
| Shadow           | None, flowers aside | Between the roots     | Under the feet      |
| Reads as         | Walkable            | In the way            | Someone             |

## A tree for the game

Learned, on the [woodland tree](../../art/drafts/woodland-tree.png), a draft the game does not use yet.

### Size

- **The hero's pixels:** one SNES pixel is one pixel here, on tiles of 32x32 shown at 2x. A tree is 64x64, on 2x2 tiles.
  The original's 64x80 would leave half a row of taken tiles empty.
- **49 rows of crown and 15 of base**, the crown the full 64 px wide. At that size the original's 70% and its 0.9 as
  tall as wide can not both hold, and a wide low crown leans towards a shrub.

### Crown

- **Bumps of 1–2 px look like contour lines on a map.** Eight clumps of 13–21 px, with notches of 2–4 px between them,
  read as leaves.
- **A crease of shade runs in from each notch** and parts the clumps. That is how leaves are suggested, with no outline
  and no single leaf. The clumps of a tier sit between those of the tier below, like scales.
- **Clumps take more light than rings:** 51% light, against the original's 36%. With less, they broke apart.
- **The bands of the original do not scale down:** the thin ones behind the apex vanish. Down the middle column, the
  woodland tree has shade 1, light 5, shade 2, light 1, shade 1, the cap 6, then in front of it shade 4, light 3, shade
  6, light 11 and shade 6.
- **The cap in its dark ring** can read as a target when many trees stand together.

### Base

- **The base decides the overall shape.** With all the tips on one flat line under a narrow neck, the first version was
  a pyramid under a ball. With the tips on an arc, widest right under the crown, the whole tree is round.
- **The arc, in numbers:** 54 px wide on rows 49–54, as wide as the lower clumps of the crown; the side tips end on row
  55 and the front ones on row 62.
- **No waist:** the black band is as wide as the side tips, or the crown looks set on something smaller.
- **Four roots, or five.** With four, nothing stands at the lowest point: the shadow closes the arc there, as on the
  woodland tree. With five, the front one does, as on the original; the base is busier, and the front root tends to look
  like a block.
- **Two segments a root, not three:** 15 rows hold no more. Each is narrower than the one before it: equal ones look
  like paws or shoes.
- **About three quarters of the wood is the dark tone**, a fifth the mid one and 5% the light one, on the tips. The mid
  tone is a short ridge running into a tip.
- **The mirror makes faces.** Two bright patches alone on a stump read as angry eyes, and a wide light root as a mouth.
  Keep the stump dark, and let every light lead into a root.
- **The shadow has an arc of its own**, 1–2 px beyond the tips at most. It smooths the steps between them.

### In the way

- **What makes it impassable:** the crown fills the width of its block, the base is dark and heavy, the outline is
  thick, and the tree is more than twice the hero's height. Nothing of it looks like the tufts and flowers units walk
  on.
- **Trees side by side:** the crowns touch and make the wall. A round base leaves grass between neighbours, which still
  does not look like a way through. A flat base as wide as the block closes that gap too, but brings the pyramid back.
- **A tree is a building:** units walk on decorations, and a building keeps them off its tiles. Every tile of its block
  is taken, so nobody walks behind a crown.
- **Buildings are still drawn at 16 px per tile** and shown at 4x, in `BattlefieldView` and checked by
  `BuildingImageResourcesTest`: both must take 32 px per tile before a tree is in the game.

### Asset rules

- **Outline `W`**, as on every building.
- **The rim of the shadow is `O`:** on the silhouette, the asset rules take any colour darker than a luminance of 60 for
  an outline. `O` (65) passes, `K` (46) does not. Diagonals count, so the rim also covers the corners of its steps.
- **The shadow is green**, as it lies on grass, and the palette has no transparency: on sand it reads as a patch of
  grass.

### In FamiCube

Looked at on the game's grass `N`, beside the hero.

| Part         | Colours             | Lightness    | Status                                                                     |
|--------------|---------------------|--------------|----------------------------------------------------------------------------|
| Green leaves | `I` / `K`           | 41 / 28      | Approved on the woodland tree. Calm, as the original; `I` looks olive beside `N`. |
|              | `L` / `K`           | 56 / 28      | Drawn, not chosen: brighter, and competes with the grass.                  |
|              | `L` / `I`           | 56 / 41      | Only seen on the recoloured reference: vibrant, its rings stand out more.  |
|              | `O` / `K`, `L` / `O` | 36 / 28, 56 / 36 | Nearest by numbers, but `O` turns teal in big areas. Avoid.            |
| Yellow       | `D` / `C`           | 75 / 60      | Only recoloured: the original's step and hue, but brighter than the grass. |
|              | `C` / `I`           | 60 / 41      | Only recoloured: nearer the original's darkness, olive rather than yellow. |
| Red          | `o` / `p`           | 57 / 35      | Only recoloured: reads well, with a bigger step than the original's.       |
|              | `p` / `i`           | 35 / 30      | Muddy, the rings barely show. Avoid.                                       |
| Wood         | `v` / `u` / `t`     | 28 / 52 / 66 | Approved on the woodland tree. `u` turns orange in big areas.              |
| Shadow       | `K`, rim `O`        | 28, 36       | Approved on the woodland tree.                                             |

## Checklist

1. A canvas of whole tiles, 64x64 for 2x2: about 49 rows of crown and 15 of base.
2. The silhouette first: a wide crown of big bumps, with 2 px of `W` around it.
3. Light tiers on the shade, their centres sliding up to a high apex, thin behind it and thick in front.
4. Creases of shade from the notches, instead of leaves or inner outlines. No shine, and the shade thickest at the
   bottom.
5. A black band under the crown, as wide as the base.
6. Roots on an arc, widest under the crown and lowest in front, tapering, dark, with the light on the tips alone.
7. The left half, then mirrored; no face in the lights of the base.
8. A shadow only between and just beside the roots, on an arc, its rim `O`.
9. The asset rules: `python3 -I .claude/skills/draw-tree/tree_sheet.py check <tree>`.
10. A look at 1x and 2x on the grass: alone, in a row and beside the hero. It reads as a tree, as round, and as in the
    way.
