# The character style of A Link to the Past

> **Summary:** How *A Link to the Past* (SNES) draws people, measured pixel by pixel on its reference sheet, and how
> the game's 32x32 npcs and units follow it. Read it before drawing a character, the sprite of a humanoid npc or unit;
> the [`draw-character` skill](../../.claude/skills/draw-character/SKILL.md) walks through drawing one.

In short: a head as big as the body, seen from above and in front; one dark outline around and between every part; two
tones per material, lit from above, plus a shine; a few pixels per feature, so the character is recognised by its hair
or headwear and the colours of its clothes.

## The reference sheet

[`art/drafts/reference.png`](../../art/drafts/reference.png) holds 37 humanoid sprites of *A Link to the Past*, on a
254x254 sheet in 59 colours, every pixel fully opaque or fully transparent. Its `.aseprite` is the same sheet in RGBA,
which the `pixel` tool can not read.

Each sprite has a number, in reading order from 0: refer to a sprite as `#35`.
[`art/drafts/reference-sprites.csv`](../../art/drafts/reference-sprites.csv) gives the box and a description of every
number, and the index shows them:

![The reference sheet at 3x, each sprite with its number](alttp-reference-index.png)

The index is drawn from the sheet and the CSV by
`python3 -I .claude/skills/draw-character/compare_sheet.py index`.

## Sizes

*A Link to the Past* draws on 16 px tiles. A person is one tile wide and about a tile and a half tall. Soldiers grow
wider, not taller: shoulders and weapons stick out.

| Kind                                    | Width | Height, with the ground shadow | Sprites                         |
|-----------------------------------------|-------|--------------------------------|---------------------------------|
| People                                  | 14–16 | 21–29, mostly 23–25            | #15, #17–#25, #27–#31, #35, #36 |
| Soldiers, guards, monsters              | 16–27 | 25–33                          | #0–#2, #4–#6, #8–#12, #26, #33, #34 |
| Big: the king, the ogre, the fairy, ... | 24–35 | 30–48                          | #3, #7, #13, #16, #32           |

The game draws them 1:1 in a 32x32 canvas, shown at 2x on 64 px tiles:

- The hero is 16x24 (x 8–23, rows 4–27). The alchemist, the blacksmith and the princess are 16x22 (rows 7–28). The
  viking-warrior is 22x27, as the soldier #33.
- A new character is 14–16 wide and 21–24 tall without a ground shadow, centred on x 15.5, its bottom outline on row 27
  or 28. A soldier's build fits up to 22x27. The big sprites do not fit.

**The ground shadow.** *A Link to the Past* draws 3 rows of `W` under the feet, about 12, 10 and 6 wide, merged into
the outline, and its heights above count them: #35 is 16x23 with its shadow and 16x20 without. Only the viking-warrior
has one in the game; the hero and the npcs have none, and the game draws none under them. Leave it out unless the user
asks for it.

## Perspective and proportions

The camera looks down at about 45°, from the front. A character is never drawn straight-on: the top of the head is its
biggest surface, and its body is foreshortened.

| Rows of a character | Holds                                                                                  |
|---------------------|----------------------------------------------------------------------------------------|
| 4–5                 | The crown: hair, hat, hood, helmet or crown, over the top of the head.                  |
| 6                   | The face, low on the head. Crown and face make an 11-row head.                         |
| 7–10                | The body: shoulders, arms, hands, belt and hem.                                         |
| 1                   | The toes, 2–3 px per foot under the hem. None under a gown or a long robe (#7, #18, #35). |
| 1                   | The bottom outline.                                                                    |

- **The head is more than half the figure**, as wide as the shoulders: 14–16 px.
- **The silhouette is an egg**, its top the crown. Long straight hair or a straight hem turns it into a box.
- **No neck**: the chin row sits on the shoulders, with an outline row or a collar between them.
- **Arms hang at the sides**, the hands 2x2 (light over shade) at belt height.
- **Facing the camera and symmetric**: draw the left half and mirror it. A held prop (a sword, a shield, a staff, a pot)
  breaks the symmetry on one side, and may reach out of the figure's width.

## Face

- **6 px wide inside the outline**, with the hair or the ears on each side: white, pupil, two of nose, pupil, white.
- **Pupils**: 1 wide and 2 tall, `W`, 2 px apart, on rows 6–9 of the head.
- **The white of the eye is an L**, above and outside its pupil (#35), not a column beside it, which leaves the face
  blank at 2x. Shy or old faces have the pupils alone (#18, #23).
- **Nose**: the 2 light skin pixels between the pupils. **No mouth**: a white beard or moustache takes its place on old
  men (#18, #24).
- **Ears**: 1x2 or 1x3 skin pixels on the sides of the head at eye level, outside the hair (#17, #24, #36).
- **Chin**: 1–2 px of skin shade.
- **No forehead**: a brim, a fringe, a tiara or the front band of a crown sits right above the eyes.

## Hair and headwear

- **Hair is lit from above**: its top carries the light. Black hair shines white (#19); light hair shines in its own
  lightest tone, never white (#29); brown hair shines in skin light (#23, #35).
- **Curls are lit on top** and shaded only underneath, where the hair turns out at the shoulders (#23, #35).
- **Locks hang in the light or base tone**, shaded only along their edges and under the head (#7), and are split into
  strands by `W` lines. A shade column down beside the face joined to a shade row under it reads as an "L": avoid it.
- **Headwear is seen from above.** Hats, hoods and helmets cover the top 4–5 rows (#17, #25, #27, #33). A crown is a ring
  seen from above whose front band sits right above the eyes (#32).

## Clothes

- **An arm's shade falls downwards, not inwards.** The arm is shaded on its inner side and lit on its outer side; the
  body right beside it stays light (#20, #27, #30); the shade on the clothes starts below the hands (#17, #18, #20,
  #30). The sides of a torso may darken towards the bottom, as the rims of its form (#36).
- **Belts, collars and hems** are 1-row bands, each with an outline line.
- **Long garments fold.** Folds are 1-px stripes of light and shade (#7, #18); the garment narrows at the bottom; the hem
  of a gown is scalloped, each fold ending in a tip, with `W` notches between the tips (#7).
- **The lowest row of cloth is mostly shade** (#7, #17, #18, #20, #24, #30).

## Light and shading

- **Light from above and in front, never from a side.** Across 35 sprites, the light pixels of each colour sit 0.2 px to
  the side of its shade and half a pixel above it, on average. A mirrored character is lit the same on both halves.
- **Each form is shaded on its own**: the light tone in its middle and top, the shade along its rim and under whatever
  overhangs it: the brim over the forehead, the head over the shoulders, the hands over the skirt.
- **Two tones per material**, one for small parts (shoes, belts, buttons), and a shine: white, or the material's
  lightest tone.
- **A shade is a big step darker, more saturated, and often shifts hue**: violet to blue, yellow-green to green, orange
  to red. Never grey, white cloth included: shade it with a tint (#35 shades white with violet).
- **Colours are shared**: every human has the same skin pair, and brown hair reuses it. A sprite has about 7 colours
  (3 to 14), outline included.
- **Flat fills: no dithering, no anti-aliasing.** The closest thing is the 1-px alternation of light and shade in the
  folds of lower skirts (#27, #30). On the princess, dithering read as lace at 4x and as noise at 2x, and
  anti-aliasing could not be seen at 2x.
- **In the layers of the `pixel-art` skill**: `base` holds the light tones, `shade` the shades, `highlight` the shine.

## Colours in FamiCube

*A Link to the Past*'s colours are not FamiCube's. Each pair below is the nearest FamiCube colour (CIE Lab) that keeps
the step between light and shade.

| Material                  | ALttP light / shade   | FamiCube light / shade | Notes                                                  |
|---------------------------|-----------------------|------------------------|--------------------------------------------------------|
| Skin, every human         | `#f0a068` / `#b06028` | `m` / `u`              | The hero, the alchemist, the princess.                 |
| Brown hair                | `#b06028` / `#a85820` | `u` / `x`              | Shine with the skin light, `m`.                        |
| Blonde hair               |                       | `A` / `B`              | Shine with `z`, not white (the princess).              |
| Violet to blue            | `#b090f8` / `#5070c8` | `c` / `7`              | The hero's clothes.                                    |
| Yellow-green to green     | `#88d830` / `#009838` | `G` / `N`              |                                                        |
| Pink                      | `#f07880` / `#b84048` | `n` / `j`              |                                                        |
| Red cloth                 |                       | `r` / `i`              | The princess's bodice and hem.                         |
| Orange to red             | `#f87800` / `#c01820` | `y` / `r`              |                                                        |
| Yellow to olive           | `#f0d840` / `#988818` | `z` / `C`              | Turns blonde hair green: use `A` / `B` for hair.       |
| White cloth               | `#f8f8f8` / tinted    | `=` / a tint           | `6` or `c` as #35, or a colour of the outfit: `n` on the princess. |
| Shine                     | `#f8f8f8`             | `=`                    |                                                        |
| Outline, ground shadow    | `#282828`             | `W`                    |                                                        |

A dark shade on the silhouette counts as outline for the asset rules: a pixel there darker than a luminance of 60 must
be `W`. `i` (#871646) passes, just.

## Outline

- **One colour**, `#282828` in *A Link to the Past*, `W` in the game.
- **One pixel thick**, around the silhouette and between every part: crown and face, face and shoulders, arms and body,
  belt, hem, toes. The pupils are outline pixels too.
- **Curves step one pixel at a time** on the diagonal; the corners of the head and the shadow double into 2-px runs.
- **About half the sprite is dark** (median 48%, from 32% to 59%), outline and ground shadow together: colour sits in
  small cells framed by black, so the characters read at 1x on bright grass.
- **Light trims may touch the edge** (white sleeves, a beard), as the asset rules allow.

## Checklist

1. A 32x32 canvas, the figure 14–16 wide and 21–24 tall, centred on x 15.5, the bottom outline on row 27 or 28, no
   ground shadow.
2. An 11-row head (crown 5, face 6), a body of 7–10 rows, toes unless a gown covers them, the bottom outline.
3. The silhouette first: an egg, its crown carrying the idea of the character.
4. The left half, `mirror --from left`, then the prop on one side.
5. `W` around and between every part.
6. Skin `m` / `u`, two tones per material from the colours table, a shine; about 7–10 colours.
7. A 6-px face: pupils 1x2, 2 apart, on rows 6–9 of the head, each with its white L; no mouth.
8. Light in the middle and top of each form, shade on its rims, under overhangs and below the hands; hair lit on top.
9. A look at 1x and 2x on the grass, beside the hero, the alchemist and the reference sprites it follows.
