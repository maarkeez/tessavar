---
date: 30th November 2026
commit:
---

# 025 — From Dark Navy to Parchment

## Hook

Open the game on a phone, and look past the battlefield.

The pixel art looked like a game. The HUD around it looked like a settings screen.

Dark navy panels. A dark grey background. White text in KorGE's default sans-serif. And on a phone, some of it was
simply too small: the stack count on an effect badge was 9 px.

> Would anyone pick this up in a store and think it's a fantasy game?

**The HUD is the first thing a player sees, and mine was saying "prototype".**

## Context

The HUD grew one view at a time, like everything else. [Exploring UI design with AI](010-explore-ui-design-with-ai.md)
gave me the first panels, the [Storybook](017-storybook.md) let me check each one alone, and
[one place for the thumb](020-one-place-for-the-thumb.md) put their buttons in one row.

But the look itself was never designed. It was whatever came first:

```text
Panel        #171725, stroke #363650
Name         white, default font, 18 px
HP and MP    #6C6C88, default font, 10 px
Finish turn  #0088FF, white label
Background   #2b2b2b
```

Colours lived in a dozen places: some in `HudStyle`, others as constants of their own views. 15 text sizes were under
12 px.

The goal: a HUD that looks like a fantasy game and reads on a phone.

The scope was every screen's chrome: the menu, the dialogs, the HUD, the talk panel, the shop, the quests, the pause, the
save slots, the virtual pad and the world builder. Not the pixel art, not the health and mana bars, and not the black
void around the battlefield.

## Main Story — One Look, Then Everything It Exposed

### Three directions on a branch

I didn't want to argue about colours in the abstract. So I built three themes on a prototype branch and compared every
view on screenshots:

- **Tavern**: warm mid-tone wood and brass, with a pixel font.
- **Arcade**: saturated teal and violet, with a rounded display font.
- **Parchment**: cream panels, dark ink, brown buttons and a deep red accent.

Parchment won. It was the most readable, and it fit a fantasy world best.

The prototype had a theme switch. I threw it away. **A second look doubles every screenshot to check**, and nobody had
asked to pick one.

### Readable on paper

A light HUD changes every highlight. The old yellow selection, `#FFD84A`, vanishes on cream, so it became a dark amber,
`#8A5300`. The green for gains darkened too.

The rule is simple: every text colour reaches at least 4.5:1 on the panel it sits on. Text on the panel is 12.6:1, and
the faintest grey is 5.0:1. A test checks every pair, so a future colour can't quietly break it.

The fonts are Alegreya: **Alegreya SC Bold** for titles, names and buttons, and **Alegreya Medium** for running text.
The prototype used small caps everywhere, which looked great on a button and made a quest description slow to read.

The prototype also drew the font 1.2× bigger than asked, to dodge resizing the layouts. It made quest lines and long
names cramped. Instead, a type scale replaced each view's own sizes:

```text
CAPTION 12 · BODY 15 · NAME 18 · TITLE 22 · DISPLAY 40
```

Nothing goes under 12 px, and another test fails if a view tries.

The tradeoff: a light HUD around a black battlefield void, and no dark mode.

### What the parchment exposed

The new look landed, and then the small problems showed up, one after another. None of them were new. The dark HUD had
hidden them.

**Low labels.** Every button drew its label low, 3.5 px under the middle on the main menu. Alegreya keeps room above its
capitals for accents, and KorGE centres that whole box. The fix lifts each label by an amount worked out from the font,
so the capitals sit on the middle at any size. A fixed 3 px nudge would have been wrong at every other size.

**Clipped shadows.** The inventory, the shop and the call to action were exactly 390 px wide, edge to edge. Six boxes of
60 px and five gaps of 6 px. So the screen cut off the outer half of every edge button's shadow. On navy you couldn't
see it; on parchment you could. Now there's a 12 px margin, and the boxes are 56 px.

**Two reds.** The primary button was the new deep red. The destructive button kept the old red. On the pause screen,
Resume and the Quit that loses your progress looked the same. A second prototype compared five primary colours with three
destructive styles. The primary kept its deep red. The destructive button became a filled light orange, `#F7A440`, with
a dark ink label. And Abandon on the quest detail, which only asks, became an ordinary brown button. **Only the button
that loses something looks dangerous.**

What's still unfinished: the world builder's forms still touch the screen edges, and the Storybook's own chrome stays
dark.

## Key Takeaways

- **Compare on screenshots, not in your head.** Three real themes on real views settled it faster than any discussion.
- **One look is cheaper than two.** A theme setting nobody asked for doubles every check.
- **Put the rules in tests.** Contrast and minimum text size are now checked, not remembered.
- **A restyle is never one change.** A new background reveals every shortcut the old one was hiding.
- **Colour should mean something.** Primary and destructive must be told apart at a glance.

## What's Next

Every new view now starts on parchment, in Alegreya, from the type scale. The first one to be born that way is the
cooking panel.

The world builder, its own full-screen HUD, still waits for its margins.

**A look isn't a coat of paint. It's a set of rules, and every view has to follow them.**
