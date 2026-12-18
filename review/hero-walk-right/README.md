# Hero walk to the right: review

A draft of the hero's walk to the right, drawn to [the animation guide](../../docs/art/alttp-character-animation.md):
Link's 8 steps from *A Link to the Past*, with his head offsets and his timing. The draft source is
`art/drafts/hero-walk-right.aseprite`. This folder only exists on the `review/hero-walk-right` branch, to review it.
Once approved, the walk moves into the game in its own change.

Give feedback frame by frame, for example "frame 3: the robe looks crouched".

## Round 1

| The game's speed | 4 times slower |
|---|---|
| ![The hero walking at the game's speed](round-1/hero-walk-right-v1.gif) | ![The hero walking 4 times slower](round-1/hero-walk-right-v1-slow.gif) |

Moving at the game's pace, 1.5 px a frame, over 32-px tiles:

![The hero walking across tiles](round-1/hero-walk-right-v1-moving.gif)

4 times slower:

![The hero walking across tiles, 4 times slower](round-1/hero-walk-right-v1-moving-slow.gif)

### Frame by frame

| 1 passing | 2 push-off | 3 flight | 4 landing |
|---|---|---|---|
| ![Frame 1](round-1/hero-walk-right-v1-frame-1.png) | ![Frame 2](round-1/hero-walk-right-v1-frame-2.png) | ![Frame 3](round-1/hero-walk-right-v1-frame-3.png) | ![Frame 4](round-1/hero-walk-right-v1-frame-4.png) |

| 5 passing | 6 push-off | 7 flight | 8 landing |
|---|---|---|---|
| ![Frame 5](round-1/hero-walk-right-v1-frame-5.png) | ![Frame 6](round-1/hero-walk-right-v1-frame-6.png) | ![Frame 7](round-1/hero-walk-right-v1-frame-7.png) | ![Frame 8](round-1/hero-walk-right-v1-frame-8.png) |

The cyan line marks the top of the head at rest. The yellow line marks the ground.

### Against Link's walk

![The 8 steps at 6x over Link's, then at 2x and 1x on grass beside the front sprite](round-1/hero-walk-right-v1-sheet.png)

### The staff

![Step 1 with the staff upright, slanted and tall](round-1/hero-walk-right-v1-variants.png)

- **A, upright, the orb at the brim:** the one drawn in all 8 steps. It keeps the orb beside the hat, as on the front
  sprite, and stays clear of the feet.
- **B, slanted forward:** the most dynamic, but it widens the figure to x 29.
- **C, tall, the orb above the hat:** the orb becomes the highest point and competes with the hat tip.

### How it is drawn

- **Size:** 24 rows at rest, rows 4 to 27, as tall as the front sprite. The bottom outline stays on row 27, and the
  head moves by Link's offsets.
- **Hat:** three drawings. The tip hangs back on steps 1, 2, 5 and 6, flicks up on 3 and 7, and sweeps back on 4 and 8.
  The face and the brim stay the same.
- **Near arm:** the orange-brown sleeve swings against the near leg, from the hip on steps 1 and 5 to furthest forward
  on 4 and furthest back on 8.
- **Robe:** its hem swings back over the back shoe, and it lifts 2 rows on the flight steps. The pink sash tilts with
  the hips.
- **Shoes:** the near shoe is `j` pink. The far one is `i` (#871646), a step darker and the only colour added.
- **Staff:** the far hand holds it, and both stay still in all 8 steps, as Link's far hand does. Its foot is 3 rows off
  the ground, so it does not slide as the hero moves.

### To look at

- **The still staff:** in the moving GIF, does the hero carry it, or does it look stuck while the body bobs? It could
  bob 1 px with the head on steps 2, 3, 6 and 7.
- **Flight, frames 3 and 7:** the robe lifts 2 rows where Link's feet rise 3, as 3 squashed it into a crouch. Frames 3,
  4 and 7 sit a row lower than Link's.
- **The hat tip** flicks up to row 1 on frames 3 and 7, 3 rows above the front sprite's top.
- **The arm swing** rises 2 rows at its ends, where Link's rises 3 to 5, as the bigger head leaves less room under the
  chin.
