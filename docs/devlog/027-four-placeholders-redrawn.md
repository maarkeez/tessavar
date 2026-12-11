---
date: 11th December 2026
commit: f64f3366a436139ed0c53c221e564fa2bbb5bc88
---

# 027 — Four Placeholders, Redrawn

## Hook

Walk into Tessavar and talk to the farmer. Then walk over and talk to the elder.

It's the same man.

Same bald head, same dark glasses, same brown apron. The farmer and the elder had shared one free sprite since npcs arrived in
the [open world](014-open-world.md). Nobody noticed, because nobody looked twice.

> If the village is the first thing a player sees, why does it look like a temp folder?

**Placeholder art is fine until it starts telling the player the game isn't finished.**

## Context

Four characters carry the start of the game:

- The **farmer**, who sends you after the bats in his meadow.
- The **elder**, who tells you about the goat wizard.
- The **goat wizard**, the boss of [the main quest](019-quests-rules-then-one-then-many.md).
- The **princess**, waiting in the village.

None of them was drawn for Tessavar. Some were mine, drawn in a hurry. Others came from
[Kenney's Tiny Battle](https://kenney.nl/assets/tiny-battle), free CC0 assets that let me build mechanics before art.

They didn't even agree on a size:

```text
farmer, elder   16x16, drawn at 2x  →  a whole 32 px tile, chunky pixels
goat wizard     16x16, drawn at 2x  →  the same
princess        32x32, drawn at 1x  →  20x26, ginger hair to the waist
the hero        32x32, drawn at 1x  →  16x24
```

The hero was drawn at half the pixel size of the people it talked to. Side by side, they looked like two games.

The goal: four characters that stand next to the hero as if one person drew them. Sprites and portraits only: no
animations, no new characters.

## Main Story — Measure the Style Before You Draw It

### "In the style of" isn't a spec

The [design brief](../art/design-brief.md) already said *top-down pixel art inspired by A Link to the Past*. That
sentence is where the old princess came from.

She was a fine drawing. She just wasn't that style. Too tall, too many colours (15), hair to the waist, a face drawn
straight-on.

"Inspired by" leaves every real question open:

> How wide is a person? How many rows is the head? How many tones does a red dress get?

So before redrawing anything, I measured. I numbered 37 humanoid sprites of the SNES reference sheet and wrote down
what they share, pixel by pixel, in an [ALttP character style](../art/alttp-character-style.md) guide:

- **A head as big as the body**, seen from above: an 11-row head over a short body.
- **People are 14–16 px wide** and 21–24 tall.
- **Two tones per material, lit from above, plus a shine.** About 7 colours a sprite.
- **Flat fills.** No dithering, no anti-aliasing.
- Every colour mapped to the nearest one in FamiCube, the game's palette.

### Drawing in rounds

With the guide written, drawing a character became a loop. A drawing agent reads the guide and the reference sprites I
name ("like #35"), draws a draft and builds a review sheet: the sprite enlarged with its rows marked, and at 1x, 2x and
4x on the game's grass, next to the hero.

I review the sheet, say what's off, and the same agent draws the next round.

**The sheet at 2x on grass decided more than the enlarged sprite ever did.** On the princess, dithering read as lace at
4x and as noise at 2x. On the farmer's first draft, a ring of shade around the brim looked fine big and like a pillow
in the game.

The princess is now 16x22, with a blonde bob under a white crown and a red bodice. The farmer is 16x24, an old man in a
straw hat with a white beard. The elder is 16x22, a middle-aged villager with a black moustache and his hands on his
hips.

**Finally, the farmer and the elder are two different people.**

### Each character teaches the guide something

The guide wasn't finished when the princess was. Every character hit a gap:

- The farmer taught brimmed hats, eyes under headwear, and beards casting a shade.
- The elder taught black hair, a moustache and the skin around it, and hands on the hips.

So the last step of every character is folding what it taught back into the guide. It grew from 162 lines to 228 in
three characters. The next villager starts from a better guide than the last one did.

The goat wizard was the exception. A goat is not a person, and the guide only covers humanoids. So I redrew it by hand
in Aseprite, from the same rules: the 16x16 placeholder became a 19x28 wizard in purple robes.

The portraits followed the same rule for all four: a 16x16 crop of the new sprite's head, scaled 2x. No separately
painted portrait to drift out of sync with the sprite.

### What's still placeholder

The tradeoff is time: every character took several rounds. The merchant and most enemies are still placeholders, and
nothing animates yet.

## Key Takeaways

- **Measure a style before you ask anyone to draw in it.** "Inspired by" isn't a spec; a width in pixels is.
- **Review pixel art at the size the player sees it.** 4x flatters; 2x on grass tells the truth.
- **Let each piece improve the rules.** Folding every lesson back into the guide makes the next character cheaper.
- **Derive what you can.** A portrait cropped from the sprite can't disagree with it.
- **Placeholders are a debt you can see.** Two villagers sharing one face was the reminder I needed.

## What's Next

The village is redrawn; the rest of the cast isn't. Next come the merchant and the enemies, then the dishes and the
campfire still waiting from [cooking](026-cooking-bat-wings-at-a-campfire.md).

**A consistent look isn't talent applied once. It's a set of rules you keep writing down.**
