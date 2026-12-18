# How A Link to the Past animates a character

> **Summary:** How *A Link to the Past* (SNES) animates Link, and how the game's characters follow it. The measurements
> come pixel by pixel from a sheet of his sprites, and the order and timing come from the game's code. It starts with
> the walk to the right. Read it with the [character style](alttp-character-style.md) before drawing an animation of a
> character. The [`draw-animation` skill](../../.claude/skills/draw-animation/SKILL.md) walks through drawing one.

In short: 8 drawings make two steps. The body is redrawn on every step, but the head is drawn only 3 times and moved
1 px. The walk is a bouncy trot: both feet leave the ground at the top of each step.

The near arm swings against the
near leg, and the hat tail follows a step behind the head. A cycle is 17 frames at 60 Hz, 0.28 s. Walking left is
walking right mirrored. The game keeps all of it, the timing included.

## The walk to the right

### The reference sheet

The sheet is Link's sheet from The Spriters Resource, ripped by Mister Man, 688x365. It is not in the repository. Each
sprite sits on a dark teal box, the union of its two 16x16 hardware sprites, and the boxes of a row share their bottom.
Rows 3 and 4 face right, with 25 and 35 frames. A frame is named by row and column: `3.1` is the first frame of row 3.

The sheet gives neither the order nor the timing. The game's code gives both. The
[zelda3 decompilation](https://github.com/snesrev/zelda3) holds it in `src/player.c` and `src/player_oam.c`.

For each step of an animation, a table moves Link's head sprite away from his body sprite. Facing right, steps 1–8 of
the walk move the head by these (x, y):

(−1, 0), (−1, −1), (0, −1), (−1, 0), (−1, 0), (−1, −1), (0, −1), (0, 0)

The boxes of 3.1–3.8 have exactly these shapes, in this order, and no other run on the two rows does. So 3.1–3.8 are
the walk, steps 1 to 8.

| Frames               | What they are                                                                                       |
|----------------------|-----------------------------------------------------------------------------------------------------|
| 3.1–3.8              | **The walk**, steps 1–8. Step 1 is also the standing pose: the walk starts on it and stops on it.    |
| 3.9–3.12             | Walks with the head 1–2 px lower. The game uses such 3-drawing cycles in tall grass, in shallow water and with the sword held out. 3.9 repeats as 4.11. |
| 3.13–3.25, 4.1–4.27  | Other actions. The arm is held forward, raised or thrust (sword, shield, item, throw). The head turns to the camera (3.16, 4.15) or away from it (3.17–3.24, 4.18, 4.22). 3.25 is a fall. 4.10 appears 6 times. |
| 4.28–4.35            | Wading and swimming, in a splash.                                                                   |

### How a frame is built

- **Two 16x16 sprites: the head over the body.** The body sprite stays in one place over the ground, 8 px below Link's
  position, with his shadow under it. The head sprite moves by the table's offset: 1 px up, or 1 px back. The body
  sprite itself never bobs. Inside it, the torso and the legs are redrawn on every step.
- **The figure is 16 wide and 20–23 tall.** At rest (step 1) it is 16x22, rows 2–23 of the grids. The head takes 11
  rows (2–12), the body 8 (13–20), the feet 2, then the bottom outline. These are the proportions the
  [style guide](alttp-character-style.md#perspective-and-proportions) measured on the people of the reference sheet.
- **Walking left is walking right mirrored.** The game flips both sprites. Walking up and walking down have their own
  drawings.

### The cycle

Positions are in the grids below. `x` is a column of the grids, from the back (0) to the front (16): they are 17 wide,
as the head moves back 1 px. In a 32x32 frame, the hero's draft adds 8 to `x` and 4 to the row.

| Step | Phase    | 60 Hz frames | Head x, y | Hat tail | Near hand                        | Near foot                          | Far foot                        | Bottom outline |
|------|----------|--------------|-----------|----------|----------------------------------|------------------------------------|---------------------------------|----------------|
| 1    | passing  | 2            | −1, 0     | down     | at the hip (x8–10, y18–20)       | under the body (x7–10, y22)        | 1 px ahead, 1 row up (x11, y21) | 23             |
| 2    | push-off | 3            | −1, −1    | down     | forward (x10–12, y16–17)         | behind, on the ground (x3–5, y20–22) | hidden under the tunic        | 23             |
| 3    | flight   | 2            | 0, −1     | up       | forward and up (x13–14, y15–16)  | kicked up behind (x2–3, y16–18)    | forward, in the air (x14–15, y17–18) | 20        |
| 4    | landing  | 2            | −1, 0     | back     | furthest forward (x13–14, y14–15) | toe behind (x4, y19)              | landing in front (x14–15, y18–19) | 21           |
| 5    | passing  | 2            | −1, 0     | down     | at the hip (x8–9, y18–19)        | hidden under the tunic             | under the body (x8–9, y21)      | 22             |
| 6    | push-off | 3            | −1, −1    | down     | back (x7–8, y17–18)              | hidden under the tunic             | behind, on the ground (x4–6, y19–21) | 22        |
| 7    | flight   | 2            | 0, −1     | up       | back and up (x6–7, y15–16)       | forward, in the air (x12–15, y18–19) | kicked up behind (x4–5, y17–19) | 20           |
| 8    | landing  | 1            | 0, 0      | back     | furthest back (x4–5, y16–17)     | landing in front (x12–15, y19–21)  | toe behind (x4, y19)            | 22             |

### Rules of the walk

- **8 drawings, two steps.** Each step runs passing, push-off, flight, landing. The far foot lands on step 4 and the
  near foot on step 8.
- **Both feet leave the ground.** On the flight steps (3 and 7), the bottom outline rises from row 23 to row 20. The
  legs spread to the full width of the body, the back foot at x2–4 and the front foot at x12–15. This makes the walk of
  *A Link to the Past* a bouncy trot.
- **The head bobs by 1 px, and nothing else bobs.** The head rises on push-off and flight (steps 2, 3, 6, 7). It drops
  for landing and passing (4, 5, 8, 1). It moves 1 px forward in flight (3, 7) and on the last landing (8). The body
  sprite never moves.
- **The hat tail and the front lock of hair follow a step behind.** They hang down while the head rises (1, 2, 5, 6).
  They flick up when the head peaks (3, 7), and sweep back as it drops (4, 8). The 8 steps use only 3 head drawings,
  and the face is the same in all of them.
- **The arm swings against the legs.** The near hand is a 2x2 or 3x3 of hand colour. It arcs 10 px, from x4 behind
  (step 8) to x14 in front (step 4), and rises 3–5 rows at both ends. The brown sleeve follows it from the shoulder.
  - The hand is forward while the near foot is behind (steps 2–4).
  - The hand is back while the near foot is in front (6–8).
  - The hand is at the hip when passing (1, 5).
  - The far arm stays behind the body. Only its hand shows, 1x2 px at the front of the chest (x14, rows 12–14), and
    it does not move.
- **Feet are 2–4 px wide and 1–3 rows tall, toes to the front.** The near foot shows its light tone, orange on the toe.
  The far foot is red only, in shade: depth by value. In the same pose, the far foot sits a row higher. So while the
  far foot carries the figure (steps 5–6), the figure stands a row higher. A foot swinging forward hides under the tunic
  for 2 steps: the near foot on 5–6, the far foot on 1–2, where only its toe peeks out, 1 px ahead, on step 1.
- **The body is redrawn every step.** The tunic swings back over the back leg on push-off and flight. The belt tilts
  with the hips, a row higher at its front or its back. It rides a row higher in flight (step 3).
- **Timing: 2, 3, 2, 2 | 2, 3, 2, 1 frames at 60 Hz.** That is 33, 50, 33, 33, 33, 50, 33 and 17 ms. A cycle is 17
  frames, 0.28 s. The game holds push-off longest (3 frames) and the last landing shortest (1).
- **Speed:** walking straight, Link moves 1.5 px a frame. That is 25.5 px per cycle, about 13 px per step, under a
  tile. On a diagonal, he moves 1 px a frame on each axis.

### Light, detail and colours in profile

- **Light from above, as from the front.** For each material, the light pixels sit 0.8–1.6 rows above its shade. They
  sit on no side in particular: towards the front on the face, towards the back on the cap and the tunic. So the
  mirrored walk to the left is lit just as well.
- **The tunic is mostly shade in profile.** It has 4 light pixels a frame against 18 of shade. The light is on the
  chest under the chin and on the front of the skirt. The cap has 12 light pixels to 18 of shade, the light on its
  crown.
- **14 colours a frame**, with the outline and the white of the eye. The hands have their own mid skin, between the
  two skin tones. Orange serves twice: the light of the shoes and the band where the cap meets the hair.
- **The outline is one colour, 1 px, closed on every frame**, around the silhouette and between every part. It makes
  up 45–50% of the pixels, as on the reference sheet's people.
- **Flat fills**, no dithering, no anti-aliasing.
- **Small parts:** the eye is a white 1x2 with a 1x2 pupil. A hand is 2x2–3x3, a foot 2–4 by 1–3, the belt 1 row.

| Letter  | *A Link to the Past* | Part                                                     |
|---------|----------------------|----------------------------------------------------------|
| `O`     | `#282828`            | Outline, pupil                                           |
| `d` / `b` | `#78b820` / `#509010` | Cap, light / shade                                   |
| `c`     | `#e860b0`            | Hair                                                     |
| `f`     | `#f87800`            | Band between the cap and the hair, light of the shoes    |
| `h` / `e` | `#f0a068` / `#b86820` | Skin, light / shade                                  |
| `n`     | `#e09050`            | Hands, a mid skin                                        |
| `g`     | `#f8f8f8`            | White of the eye                                         |
| `k` / `a` | `#40d870` / `#389068` | Tunic, light / shade                                 |
| `i`     | `#f0d840`            | Belt                                                     |
| `j`     | `#885828`            | Sleeves                                                  |
| `l`     | `#c01820`            | Shoes, the only colour of the far foot                   |

A new character takes its colours from the style guide's [FamiCube table](alttp-character-style.md#colours-in-famicube),
not these.

### The head in profile

- **16 wide and 11 rows, the crown of the cap its biggest surface.** Even from the side, the head is seen from above.
- **From the back to the front:**
  1. The hat tail.
  2. The ear, 2x2–2x3 of skin at x6–7, light over shade.
  3. A 1-px lock of hair framed by outline (x9).
  4. The eye, a white 1x2 behind a 1x2 pupil of outline (x11–12). The white is behind the pupil, not an L as on a
     front view.
  5. The front edge of the face, at x14–15.
- **The nose is a 1-px bump** on the front edge, on the lower row of the pupil. Under it, a row alternates skin light
  and shade for the mouth and chin. Then the chin's outline sits on the shoulders, with no neck.
- **No forehead:** the fringe covers it down to the eye.

### Perspective in profile

- **The camera still looks down at about 45°.** The top of the cap is the biggest surface. The body is foreshortened to
  8 rows. The feet are flat blobs.
- **Depth runs up the screen:** the far foot is a row higher, and the far arm hides behind the body.
- **The figure leans into the walk only through its head**, 1 px forward. The body does not tilt.

### The grids

Steps 1–8, aligned on the body sprite, rows 1–23. Row 0 and row 24 are empty. `.` is transparent, and the letters are
the colours table above.

```text
    step 1              step 2              step 3              step 4
    01234567890123456   01234567890123456   01234567890123456   01234567890123456
 1  .................   .......OOOO......   .......OOOO......   .................
 2  .......OOOO......   .....OOddbbO.....   ......ObddbO...O.   ........OOO......
 3  .....OOddbbO.....   ....ObdddbffOO...   ..O..ObdddbbOOOcO   .OOO..OOdbbO.....
 4  ....ObdddbffOO...   ..OOOdddbbffOcO..   .OdOOOdddbbffOccO   ObdbOObddbfbOOO..
 5  ..OOOdddbbffOcO..   .OdbObbbfffOcccO.   .OddbObbbfffOcccO   .OddObddbbffOccO.
 6  .OdbObbbfffOcccO.   OddbbbOffOOccccO.   .ObddbbOffOOccccO   .ObddbbbffffOccO.
 7  OddbbbOffOOccccO.   OdbbbOhOOccccOO..   ..ObbbOhOOccccOO.   ..ObdbOfffOOccO..
 8  OdbbbOhOOccccOO..   OdbbOOhhOcOOOeO..   ...OOOOhhOccOOeO.   ..ObbOhOOOcccOO..
 9  OdbbOOhhOcOOOeO..   .ObOOOehOcOgOhO..   ....OOOehOcOgOhO.   ...OOOheOccOOeO..
10  .ObOOOehOcOgOhO..   ..O.OOeeOcOgOhhO.   ...OccOeOccOgOhhO   ....OOeOccOgOhO..
11  ..O.OOeeOcOgOhhO.   ....OcOeeOheheO..   ....OOcOeOOheheO.   ...OcOeeOOOgOhhO.
12  ....OcOeeOheheO..   .....OOOeeeeOOnO.   ......OOOeeeeOOO.   ....OcOeehheheOO.
13  .....OOOeeeeOOhO.   ......OaOOOOaOnO.   ......OaaOOOOOeO.   .....OOOeeeeOOOO.
14  .....OaaOOOOaOeO.   .....OkaaOOOaaO..   ......OkaOjOaOO..   ......OaOOOOOnnO.
15  .....OkaOOaakaO..   .....OkkOjjOOaO..   ...OOOOkaOjjOnnO.   .....OkkaOjjOnnO.
16  .....OkOjjOkaOO..   ....OOakOjOnnOO..   ..OfOiOkaOjjOnnOO   ....OOkkaOOjjOO..
17  ....OiOOjjOaOiO..   ...OaiOaaOnnnOaO.   .OflOaiiaaOOOOOlO   ...OaiOkaaOOOOOO.
18  ....OaiOnnnOiaO..   ...OOaiiaaOOOaaO.   .OflOOaaiiiaaOlOO   ...OOaiaaaaiaOOlO
19  .....OaOnnnOaO...   ...OOOaaiiaOaOO..   ..OO.OOaaaaOOOOO.   ...OfOaiiiiaaOllO
20  ......OOnnOOO....   ..OllOOOaaaOOO...   .......OOOOO.....   ....OOOaaaaOOOOOO
21  ......OOOOOlO....   ..OlffO.OOO......   .................   .......OOOOO.....
22  ......OllffO.....   ..OOffO..........   .................   .................
23  .......OOOO......   ...OOO...........   .................   .................
```

```text
    step 5              step 6              step 7              step 8
    01234567890123456   01234567890123456   01234567890123456   01234567890123456
 1  .................   .......OOOO......   .......OOOO......   .................
 2  .......OOOO......   .....OOddbbO.....   ......ObddbO...O.   .........OOO.....
 3  .....OOddbbO.....   ....ObdddbffOO...   ..O..ObdddbbOOOcO   ..OOO..OOdbbO....
 4  ....ObdddbffOO...   ..OOOdddbbffOcO..   .OdOOOdddbbffOccO   .ObdbOObddbfbOOO.
 5  ..OOOdddbbffOcO..   .OdbObbbfffOcccO.   .OddbObbbfffOcccO   ..OddObddbbffOccO
 6  .OdbObbbfffOcccO.   OddbbbOffOOccccO.   .ObddbbOffOOccccO   ..ObddbbbffffOccO
 7  OddbbbOffOOccccO.   OdbbbOhOOccccOO..   ..ObbbOhOOccccOO.   ...ObdbOfffOOccO.
 8  OdbbbOhOOccccOO..   OdbbOOhhOcOOOeO..   ...OOOOhhOccOOeO.   ...ObbOhOOOcccOO.
 9  OdbbOOhhOcOOOeO..   .ObOOOehOcOgOhO..   ....OOOehOcOgOhO.   ....OOOheOccOOeO.
10  .ObOOOehOcOgOhO..   ..O.OOeeOcOgOhhO.   ...OccOeOccOgOhhO   .....OOeOccOgOhO.
11  ..O.OOeeOcOgOhhO.   ....OcOeeOheheO..   ....OOcOeOOheheO.   ....OcOeeOOOgOhhO
12  ....OcOeeOheheO..   .....OOOeeeeOOnO.   ......OOOeeeeOO..   .....OcOeehheheO.
13  .....OOOeeeeOOnO.   ......OaOOOOaOnO.   .....OjjjOOOOOeO.   .....OOOOeeeeOOO.
14  ......OaOOOOaOnO.   ......OOjOaaaaOO.   ....OjOOjOaaaOO..   ....OjjjOOOOOOnO.
15  .....OkOjjOaaOO..   ......OjjjOkkaO..   ....OOnnOakkaaaO.   ....OOjjOaaaaOO..
16  .....OkOjjOkkaO..   .....OOOOOakkkaO.   ....OOnnOakkOaaO.   ...OnnOOaakkaO...
17  ....OiaOOOOkaiO..   ....OaOnnOakaiaO.   ...OlOOOakaiaOOOO   ...OnnOaakkkOiO..
18  ....OaiOnnOaiiO..   ....OaOnnOiiOaaO.   ...OlOaaiiiaOlffO   ...OOOiiakkaiaOO.
19  .....OaOnnOiaaO..   ...OlOaOOaaaaOO..   ...OllOaaaaOlffO.   ...OlOaaiiiiaOefO
20  ......OOOOaaOO...   ...OllOaaaOOOO...   ....OOOOOOO.OOO..   ....OOOOaaaaOelfO
21  .......OllOOO....   ...OlllOOO.......   .................   ........OOOOlllO.
22  ........OOO......   ....OOO..........   .................   ............OOO..
23  .................   .................   .................   .................
```

## Drawing a walk for Tessavar

The game follows *A Link to the Past* as closely as it can: the same 8 steps, the same head offsets and the same
timing.

- **One sheet per walk.** The `pixel` tool draws single frame sprites, so a walk is one sprite of 256x32. It holds 8
  frames of 32x32, step 1 on the left, as a terrain sheet holds its pieces. A draft is
  `art/drafts/<id>-walk-right.aseprite`, with the layers of the [`pixel-art` skill](../../.claude/skills/pixel-art/SKILL.md).
- **1:1, the body fixed.** Each frame is drawn 1:1, as in the [style guide](alttp-character-style.md#sizes). The
  ground stays on the same row in all 8 frames. Step 1, the rest pose, stands on the bottom row of the unit's front
  sprite (row 27 or 28), centred on x 15.5. Row 23 of the grids above becomes that row.
- **8 bodies, 1–3 heads.** Move the heads by the head offsets of [the cycle](#the-cycle). Draw one head for each
  position of whatever swings: hair, a hat tip, a hood, a plume or a cape. A helmet needs only one.
- **The rules of the walk stay.** Both feet leave the ground on steps 3 and 7. The near arm swings against the near
  leg. The far foot is in shade and a row higher. A swinging foot hides for 2 steps. Only the head bobs, and a prop
  carried with it (below).
- **The game's timing:** 33, 50, 33, 33, 33, 50, 33 and 17 ms, the 2, 3, 2, 2, 2, 3, 2, 1 frames of 60 Hz. Capture it
  in the Storybook with `--fps 60`, as the default 25 frames a second skip the 17 ms step.
- **The game's pace** is 1.5 px a frame. At that pace, a 32-px tile takes 21 frames, or 1.25 cycles.
- **Walking left is the sheet mirrored frame by frame.** Flip each 32x32 frame in its place. A flip of the whole sheet
  also reverses the order of the steps.
- **A profile of the unit.** Tessavar's units face the camera, so a walk to the right needs each unit's profile. The
  style guide covers front views only. This page's [head in profile](#the-head-in-profile) and
  [perspective in profile](#perspective-in-profile) are the start.

### What the hero's walk taught

The hero, a mage in a tall pointed hat and a robe with a staff, took two rounds of review. Its draft is
[`art/drafts/hero-walk-right.aseprite`](../../art/drafts/hero-walk-right.aseprite). Each rule below comes from what
round 1 got wrong.

- **No wider in profile than from the front.** The hero's chest is 10 px wide in profile, as its robe is from the
  front. Round 1's was 12, and the hero looked fat.
- **A swinging part moves 2–4 px, and what it hangs from bends with it.** The hat's tip first swung 4–5 px, as far
  as Link's short cap tail. The tall cone under it then looked rigid. In round 2 the tip moves less, and the top of
  the cone bends a pixel with it. The hat also squashes a row on landing (steps 4 and 8), so it moves as one shape.
- **A prop in the far hand bobs with the head.** Held still, as Link's empty far hand is, the staff looked stuck. It
  rises 1 px with the head on steps 2, 3, 6 and 7. Its foot stays 3 rows off the ground, clear of the front feet, so
  it does not slide as the unit moves.
- **A brim in profile has a `W` row under it, then a row of its shade.** Without the outline, the hat did not read as
  a shape over the head. The row under it is in shade: the skin in `u`, the hair in `q` under the hero's `x`. The
  eye's white stays white, as the style guide's eyes under headwear.
- **A robe to the ankles shows only the shoes.** They peek out where the cycle puts the feet, and may all hide on a
  passing step. The hem swings back 1 px over the back foot. In flight the robe lifts 2 rows: lifted 3, it read as a
  crouch.
- **A taller head leaves the arm less room.** Under the hero's 15-row head, the near hand rises 2 rows at the ends of
  its swing. Link's rises 3–5.
