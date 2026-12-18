# The character style of A Link to the Past

> **Summary:** How *A Link to the Past* (SNES) draws people, measured pixel by pixel on its reference sheet, and how
> the game's 32x32 npcs and units follow it. Read it before drawing a character, the sprite of a humanoid npc or unit;
> the [`draw-character` skill](../../.claude/skills/draw-character/SKILL.md) walks through drawing one. Its animations,
> the walk first, follow [How A Link to the Past animates a character](alttp-character-animation.md).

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

- The hero is 16x24 (x 8–23, rows 4–27). The alchemist, the blacksmith, the elder and the princess are 16x22 (rows
  7–28). The farmer is 16x24 (rows 5–28), its brimmed hat 16 wide over a 14-wide body. The viking-warrior is 22x27, as
  the soldier #33.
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

- **The head is half the figure or more**, as wide as the shoulders: 14–16 px. Under an 11-row head, keep the body to
  7–8 rows, 22 rows in all: the elder's first draft, 11 of 23, looked small-headed over a long chest. Shorten the
  chest rather than add a row to the crown: on black or close hair, an extra row reads as a taller helmet.
- **The silhouette is an egg**, its top the crown. Long straight hair or a straight hem turns it into a box.
- **No neck**: the chin row sits on the shoulders, with an outline row or a collar between them.
- **Arms hang at the sides**, the hands 2x2 (light over shade) at belt height, or **rest on the hips** (#19, the
  elder): vary the pose between characters, as the farmer's arms hang and the elder's do not. On the hips, the
  shoulder steps in a pixel, so the elbow is the widest point; the upper arm is lit outside and shaded inside; a 1-px
  elbow stands off the body behind a 2-px gap of `W`; the forearm stays lit on its outer side, or a sleeve breaks into
  two colours; the 2x2 hand rests on the belt one column in, and the torso narrows a column at the waist.
- **Facing the camera and symmetric**: draw the left half and mirror it. A held prop (a sword, a shield, a staff, a pot)
  breaks the symmetry on one side, and may reach out of the figure's width.
- **The lower body may swing**: the head and the chest stay mirrored, but below the belt a hem may hang lower on one
  side, one foot may step forward with the other half hidden, or a single fold may run off-centre (#17, #18, #22, #23,
  #24, #28, #29, #31). The farmer steps forward on the viewer's left, its hem swinging right over the back foot as #23
  and #31.

## Face

- **6 px wide inside the outline**, with the hair or the ears on each side: white, pupil, two of nose, pupil, white.
- **Pupils**: 1 wide and 2 tall, `W`, 2 px apart, on rows 6–9 of the head.
- **The white of the eye is an L**, above and outside its pupil (#35), not a column beside it, which leaves the face
  blank at 2x. Shy or old faces have the pupils alone (#18, #23). Over a white beard, keep a row of skin between the
  eyes and the moustache, or the whites merge with the beard at 2x (the farmer).
- **Eyes under headwear**: the row under a cap or a brim is in its shadow. *A Link to the Past* shades only the skin
  there and keeps the whites white (#17 row 6, #35 row 13, #36 row 8). Right under a brim that shadow shows on 2 pixels
  only, so the farmer tints the tops of its L in `s` and keeps the side pixel white.
- **Nose**: the 2 light skin pixels between the pupils. **No mouth**: a white beard or moustache takes its place on old
  men (#18, #24).
- **Beards** are flat white, unshaded, the one white that takes no tint (#18, #24): wide with tips (#18) or a V down the
  chest (#24, the farmer). The shoulders start beside the beard, outlined from it, and it casts a 1-px shade on the
  clothes along its lower edge and under its tip, the light further out (#32 rows 15–19, #18 row 14). #24 is lit beside
  its beard, where a white sash runs down its chest.
- **A black moustache** (#26, the elder) is `W` under the nose, across the face: on the elder, peaked under the nose,
  8 wide and drooping into the jaw. It merges with the pupils and the outline unless skin surrounds it: a row of skin
  between it and the pupils, cheeks widening the face below the eyes up to 10 px (#19 row 8, #26 rows 10–11), and a
  chin of 4 px under it. A 2-px chin reads as an open mouth in a black beard.
- **Ears**: 1x2 or 1x3 skin pixels on the sides of the head at eye level, outside the hair (#17, #36). Big ears grow
  taller: #24's are 1x4–5, above its eyes; the farmer's are 2x3 beside them. Under headwear, their top row is in its
  shadow.
- **Chin**: 1–2 px of skin shade; 4 under a black moustache.
- **No forehead**: a brim, a fringe, a tiara or the front band of a crown sits right above the eyes.

## Hair and headwear

- **Hair is lit from above**: its top carries the light. Black hair shines white (#19); light hair shines in its own
  lightest tone, never white (#29); brown hair shines in skin light (#23, #35).
- **Black hair is the outline colour**, `W` (#19, #25): the silhouette alone gives its shape, and the shine lights it.
  On a head facing the camera, the shine is a 4-px arch on the front of the dome (the elder); #19's two strokes come
  from a turned head and read as frowning eyebrows on a mirrored one.
- **Grey temples** are 1x2 of `Z` in the lower edge of the hair, beside the eyes (the elder). A 1x3 column there reads
  as the arms of glasses. No reference sprite has grey hair: #22 and #30 are white.
- **Curls are lit on top** and shaded only underneath, where the hair turns out at the shoulders (#23, #35).
- **Locks hang in the light or base tone**, shaded only along their edges and under the head (#7), and are split into
  strands by `W` lines. A shade column down beside the face joined to a shade row under it reads as an "L": avoid it.
- **Headwear is seen from above.** Hats, hoods and helmets cover the top 4–5 rows (#17, #25, #27, #33). A crown is a ring
  seen from above whose front band sits right above the eyes (#32).
- **A brimmed hat takes 7–9 rows** (#31: 9 of its 22; the farmer: 8, and a 3-row face below it). The brim is the widest
  row of the figure. Its back shows only beside the dome, its front is a lit row over the brim's edge, right above the
  eyes, and its shade thickens towards its sides and bottom: 1, 2, then 3 px on the farmer.
- **Headwear has no shine dot.** Cloth caps, hoods and hats are two tones lit from the top (#17, #20, #21, #25, #31,
  #36). A dot of shine is for bald heads and metal (#18 and #24 rows 3–4). A third, lightest tone covers the whole lit
  top (#27, #30; `z` on the farmer's straw) or follows folds (#28).

## Clothes

- **An arm's shade falls downwards, not inwards.** The arm is lit at the shoulder, then lit on its outer side and
  shaded on its inner side, then in shade above the hand (#20 rows 12–16); the body right beside it stays light (#20,
  #27, #30); the shade on the clothes starts below the hands (#17, #18, #20, #30). The sides of a torso may darken
  towards the bottom, as the rims of its form (#36).
- **Belts, collars and hems** are 1-row bands, each with an outline line.
- **Lacing** across an open vest crosses the shirt in a mid-dark tone, `x==x` over `=xx=` (#19 rows 16–19, the elder).
  Cords in `W` make a skull on the chest; a single X reads as a badge.
- **A coat or skirt below the belt is one form**: lit in the middle under the belt, shaded on the sides that turn away
  and under the hands, its hem in shade. A fold is a pair, its shade beside its light, running from the belt to the
  hem (#18, #24), not stripes that change from row to row: those read as legs under the cloth.
- **Long garments fold.** Folds are 1-px stripes of light and shade (#7, #18); the garment narrows at the bottom; the hem
  of a gown is scalloped, each fold ending in a tip, with `W` notches between the tips (#7).
- **The lowest row of cloth is mostly shade** (#7, #17, #18, #20, #24, #30).
- **Shoes** are 1 px at the outer top over a 3-px toe row (#15, #19, #28, #29, #31, the herbalist), not a square. Under
  a garment that ends above them, the hem's last row narrows with rounded corners and the shoes tuck in beside it,
  within its width (#36 rows 17–19). Below a full outline row, they look detached from the body.

## Light and shading

- **Light from above and in front, never from a side.** Across 35 sprites, the light pixels of each colour sit 0.2 px to
  the side of its shade and half a pixel above it, on average. A mirrored character is lit the same on both halves.
- **Each form is shaded on its own**: the light tone in its middle and top, the shade along its lower rim and under
  whatever overhangs it: the brim over the forehead and the ears, the head over the shoulders, a beard over the chest,
  the hands over the skirt.
- **The head casts a shade on the body.** The first row under the chin is shade: skin shade at the neck (#19 rows
  13–14, #27, #28, #30 row 13), cloth shade beside it (#20, #28, #31, #36; the inner corners of #19's vest), then light.
  The shoulders are lit on the outer pixel and shaded on the inner one, beside the head (#18, #20, #30, #36). A white
  collar stays white (#17).
- **The upper body casts a shade on the legs.** The first row below the belt is shade, at least under the hands (#20,
  #21, #28, #29, #31); trousers turn light lower down, on the thighs (the elder) or the shins (#19).
- **The shade thickens towards the bottom**: #17's cap is shaded 1 px at its sides, then 2, then a full row. A uniform
  1-px ring of shade around a form is pillow shading: the farmer's first draft had one around its brim and arms.
- **Two tones per material**, one for small parts (shoes, belts, buttons), and a shine: white, or the material's
  lightest tone.
- **A shade is a big step darker, more saturated, and often shifts hue**: violet to blue, yellow-green to green, orange
  to red. Never grey, white cloth included: shade it with a tint (#35 shades white with violet).
- **Colours are shared**: every human has the same skin pair, and brown hair reuses it. A sprite has about 7 colours
  (3 to 14), outline included.
- **Flat fills: no dithering, no anti-aliasing.** Across the 37 sprites, area dithering is only on the fairy's gown (#7)
  and the knight's shield (#11); on people, the closest thing is the 1-px alternation of light and shade in the folds
  of lower skirts (#27, #30 rows 19–21) and one light ridge on #31's brim. On the princess, dithering read as lace at
  4x and as noise at 2x, and anti-aliasing could not be seen at 2x; on the farmer's brim and arms, it read as grain.
- **In the layers of the `pixel-art` skill**: `base` holds the light tones, `shade` the shades, `highlight` the shine.

## Colours in FamiCube

*A Link to the Past*'s colours are not FamiCube's. Each pair below is the nearest FamiCube colour (CIE Lab) that keeps
the step between light and shade.

| Material                  | ALttP light / shade   | FamiCube light / shade | Notes                                                  |
|---------------------------|-----------------------|------------------------|--------------------------------------------------------|
| Skin, every human         | `#f0a068` / `#b06028` | `m` / `u`              | The hero, the alchemist, the princess.                 |
| Brown hair                | `#b06028` / `#a85820` | `u` / `x`              | Shine with the skin light, `m`.                        |
| Orange-brown hair         |                       | `x` / `q`              | The hero; `q` in the shade of its brim, inside `W`.    |
| Black hair                |                       | `W`                    | Shine with `=`, an arch on the dome (the elder).       |
| Grey hair                 |                       | `Z`                    | 1x2 at the temples, framed by `W` (the elder).         |
| Blonde hair               |                       | `A` / `B`              | Shine with `z`, not white (the princess).              |
| Straw                     |                       | `A` / `B`              | `z` over the lit top, not a dot (the farmer's hat).    |
| Violet to blue            | `#b090f8` / `#5070c8` | `c` / `7`              | The hero's clothes.                                    |
| Sky blue                  |                       | `4` / `2`              | The farmer's coat; `2` may sit on the silhouette.      |
| Yellow-green to green     | `#88d830` / `#009838` | `G` / `N`              |                                                        |
| Pink                      | `#f07880` / `#b84048` | `n` / `j`              |                                                        |
| Red cloth                 |                       | `r` / `i`              | The princess's bodice and hem.                         |
| Orange to red             | `#f87800` / `#c01820` | `y` / `r`              |                                                        |
| Yellow to olive           | `#f0d840` / `#988818` | `z` / `C`              | Turns blonde hair green: use `A` / `B` for hair.       |
| White cloth               | `#f8f8f8` / tinted    | `=` / a tint           | `6` or `c` as #35, or a colour of the outfit: `n` on the princess. |
| White beard               | `#f8f8f8`             | `=`                    | Flat, no shade (#18, #24, the farmer).                 |
| Dark brown cloth          |                       | `v` / `q`              | The elder's trousers; `q` stays off the silhouette.    |
| Belt, shoes               |                       | `x`                    | One tone for small parts (the farmer).                 |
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
2. An 11-row head (crown 5, face 6; a brimmed hat 7–9 and the face below it), a body of 7–10 rows (7–8 under an
   11-row head), shoes tucked under the hem unless a gown covers them, the bottom outline.
3. The silhouette first: an egg, its crown carrying the idea of the character.
4. The left half, `mirror --from left`, then the prop on one side and, if wanted, a swing of the lower body.
5. `W` around and between every part.
6. Skin `m` / `u`, two tones per material from the colours table, a shine (none on cloth headwear); about 7–12 colours.
7. A 6-px face: pupils 1x2, 2 apart, on rows 6–9 of the head, each with its white L; no mouth; headwear shading the
   row under it, the ears included.
8. Light in the middle and top of each form, shade thickening towards its bottom, never a 1-px ring; shade under
   overhangs (a brim, a beard, the head over the shoulders, the upper body over the legs) and below the hands; hair lit
   on top.
9. A look at 1x and 2x on the grass, beside the hero, the alchemist and the reference sprites it follows.
