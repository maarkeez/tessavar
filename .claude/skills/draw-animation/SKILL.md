---
name: draw-animation
description: Draws an animation of a character, today the walk to the right of a humanoid battle unit or npc, following A Link to the Past's animations, its timing included. A drawing agent draws the 8 frames from the animation guide; each round is shown on a GitHub review page with GIFs and numbered frames, and on a Claude Doc with the frames still; the user's feedback goes to the same agent, round after round; on approval the draft is committed to main. Also measures a new animation from a reference sheet of Link that the user brings, and adds it to the guide.
argument-hint: "<unit and animation, e.g. 'the viking-warrior walking to the right'>"
---

# Draw an animation

The user names a character and an animation, e.g. "the herbalist walking to the right". You settle the design, have a
drawing agent draw it, show each round where the user can watch it move, pass their feedback on to the same agent, and
commit the approved draft.

The [animation guide](../../../docs/art/alttp-character-animation.md) covers the walk to the right of a humanoid, and so
the walk to the left, its mirror. For another animation (an attack, a cast, a walk up or down), measure it first
([Measuring a new animation](#measuring-a-new-animation)). For a creature (a bat, a bee), say the guide does not cover
it, and offer to measure a reference of one first.

The helper script is [`animation_sheet.py`](animation_sheet.py) (`--help`): `reference` rebuilds Link's walk from the
guide's grids, `review` makes the review sheet and GIFs, `frames` the numbered frames, and `widget` a Claude Docs module.
Run it from the repository root with `python3 -I`.

## 1. Learn the animation and the character

Read the [animation guide](../../../docs/art/alttp-character-animation.md) and the
[ALttP character style](../../../docs/art/alttp-character-style.md) in full, and the
[`pixel-art` skill](../pixel-art/SKILL.md) for the tool and the asset rules.

Analyse the character's front sprite: `tools/pixel-art/pixel grid art/unit/<id>.aseprite` (or `art/npc/`), and read its
PNG enlarged. Note its size and rows, its colours, its parts (headwear, hair, face, clothes, feet) and what it holds,
in which hand. Facing right, we see its left side: its left arm is the near one, its right hand the far one.

### Measuring a new animation

When the guide lacks the animation, the user brings a reference sheet, e.g. Link's from The Spriters Resource, and names
its rows.

1. Copy the sheet into a new, empty folder under `/tmp`, and read it only with `python3 -I`. It is not committed: the
   guide keeps the measurements and the pixel grids, not the images.
2. Cut the frames of the rows the user names, enlarge them, and leave out what they say to leave out.
3. The sheet gives no order nor timing. Take them from the [zelda3 decompilation](https://github.com/snesrev/zelda3).
   In `src/player_oam.c`, `kPlayerOamOtherOffs[direction * 40 + animation] + step` indexes
   `kLinkDmaGraphicsIndices`, whose value indexes `kLinkSpriteBodys`: the head sprite's offset from the body sprite. In
   `src/player.c`, the animation's handler gives the steps and the 60 Hz frames per step. On the sheet, the box of each
   frame is the union of its two 16x16 sprites, so its shape gives the head offset: match the frames to the steps by it,
   as the walk's section of the guide explains.
4. Align the frames on the body sprite, which stays over the ground, and measure them step by step: the cycle table, the
   rules, the light and colours, and the pixel grids. Show the user the analysis before writing it down.
5. On their go, add it to the guide as its own section, and teach `animation_sheet.py reference` to read its grids.
   Commit and push the guide when they ask.

## 2. Settle the design

From the analysis, settle with the user, asking only what it leaves open (one round, with the AskUserQuestion tool when
available, the recommended option first):

- **The heads:** one drawing for each position of what swings (hair, a hat tip, a hood, a plume, a cape), 1–3 in all.
- **The arms:** the near arm swings against the near leg. Say what the far hand does, and where a prop goes.
- **The clothes and feet:** what shows of the legs, what swings with the steps.
- **The open choices,** e.g. where the prop goes: the agent draws step 1 in up to three variants, recommends one and
  draws all 8 steps with it.

Say the design in a few lines before drawing. Wait for the user's go only when the idea was vague.

## 3. Start the drawing agent

Make a scratch folder, `/tmp/<id>-walk/`, and Link's reference in it:

```shell
python3 -I .claude/skills/draw-animation/animation_sheet.py reference --out /tmp/<id>-walk/alttp-walk-right.png
```

Start a fresh agent with the Agent tool: not a fork, so it learns from the guides and not from this conversation, and
with no model or effort, so it runs with this session's. Keep its id: every later round goes to the same agent with
SendMessage, so it keeps its own notes and scripts.

Its prompt, filled in:

```text
You are drawing an animation of Tessavar, a top-down tactical game whose characters follow A Link to the Past (SNES):
<the character>'s walk to the right. The repository is at <absolute path of the repository>.

The user wants to follow A Link to the Past's standards as much as possible, its timing included. The animation guide,
measured on Link's own walk, is the main reference; the character's front sprite is the one to turn sideways.

## Read first

1. docs/art/alttp-character-animation.md, in full. It measures Link's walk pixel by pixel and ends with "Drawing a walk
   for Tessavar" and "What the hero's walk taught", which you follow.
2. docs/art/alttp-character-style.md, in full. It covers front views; the animation guide adds the profile.
3. .claude/skills/pixel-art/SKILL.md, and draw with tools/pixel-art/pixel (--help on it and on each command). It draws
   single frame sprites only, so the walk is one 256x32 sprite holding 8 frames of 32x32.
4. Link's walk, placed as the character's should be: /tmp/<id>-walk/alttp-walk-right.png, 256x32, the bottom outline of
   step 1 on row 27 and the figure on x 8-23.
5. The character: <art/unit/<id>.aseprite> (print it with `tools/pixel-art/pixel grid`) and <resources/unit/<id>.png>.
6. An approved walk, as an example: art/drafts/hero-walk-right.aseprite.

## The character today (front view)

<The analysis: its size and rows, its colours with their FamiCube characters, its parts, what it holds and in which hand.>

## The walk to design

<The design: what stays, the heads, the near arm, the far hand and the prop, the clothes and feet. The open choices,
as variants (A), (B), (C) of step 1: recommend one, and draw all 8 steps with it.>
- Follow the guide's 8 steps exactly: the ground on one row, step 1's bottom outline on <the front sprite's bottom row>,
  the head moved by the offsets, both feet off the ground on steps 3 and 7, the far foot in shade and a row higher.
- No ground shadow. Only FamiCube colours; add a shade or a light only where the profile needs one, and say which.

## Files

Draw it in art/drafts/<id>-walk-right.aseprite, 256x32, with the layers of the pixel-art skill. Change nothing else in
the repository, and do not commit. Put your temporary files in /tmp/<id>-walk/agent/.

For review sheets, export the draft and run the review script:

  tools/pixel-art/pixel export art/drafts/<id>-walk-right.aseprite -o /tmp/<id>-walk/agent/<id>-walk-right-v1.png
  python3 -I .claude/skills/draw-animation/animation_sheet.py review /tmp/<id>-walk/agent/<id>-walk-right-v1.png \
      --out /tmp/<id>-walk/agent --name <id>-walk-right-v1 --ref /tmp/<id>-walk/alttp-walk-right.png \
      --front <resources/unit/<id>.png>

It writes <name>-sheet.png (the 8 steps at 6x with a pixel grid, Link's under them, then 1x and 2x on grass beside the
front sprite) and GIFs. You can not watch a GIF: judge the motion step by step on the sheet, against Link's row and the
guide's cycle table. Save the variants of step 1 side by side as a strip, <id>-walk-right-v1-variants-strip.png (32x32
each, transparent), and as a PNG of your own at 1x, 2x and 8x on grass. Iterate until the character reads well at 1x and
2x and every step matches its phase, before reporting.

## Report back

Your final message is all I receive:
1. The absolute paths of the .aseprite, the export, the sheet, the GIFs and the variants.
2. The `pixel grid` of step 1 (region 0,0,32x32).
3. The design choices: the size and rows, the heads, how each part moves step by step, the colours and any you added,
   the variants and which you recommend.
4. Where the guides helped, and where they were unclear, missing or wrong, with the steps that show it.

You will get the user's feedback and be asked for more rounds on the same draft: keep your notes and scripts. Name the
next exports and sheets <id>-walk-right-v2, -v3, ...
```

It runs in the background: tell the user it started, and wait for its report.

## 4. Show the round

The user is often away from the computer and watches on a phone: show every round in two places, the newest round on top.

1. **Read the agent's sheets yourself first.**
2. **The numbered frames,** for feedback frame by frame:
   `animation_sheet.py frames /tmp/<id>-walk/agent/<id>-walk-right-vN.png --out <round folder> --name <id>-walk-right-vN`.
3. **The GitHub review page,** where the GIFs move:
   - On a branch `review/<id>-walk-right` from main, commit the draft and, in `review/<id>-walk-right/round-N/`, the
     export, the sheet, the four GIFs, the numbered frames and the variants. Push it.
   - Its `review/<id>-walk-right/README.md`, with relative image paths, shows a section per round: the GIFs at the
     game's speed and 4 times slower side by side, the moving GIFs, the numbered frames in two tables of 4 with their
     phases as headers, what changed, the variants, and the sheet against Link's. GitHub animates the GIFs in it.
   - Link the user to `https://github.com/<owner>/<repo>/tree/review/<id>-walk-right/review/<id>-walk-right`.
   - A pull request description shows the same, but `gh` may be signed in as an account that can not write to the
     repository. Then the README is the review page; the user can open a pull request from the branch.
   - The `review/` folder never goes to main.
4. **The Claude Doc,** for the frames still: one private doc per animation with the Claude Docs tools, the character's
   front sprite and Link's steps at the bottom, a section per round on top. Make each widget with
   `animation_sheet.py widget` (`--cols 4 --scale 6` for 8 steps, `--labels "A ...|B ...|C ..."` for the variants
   strip), and check it with a `screenshot` read. A doc can not move: `<animate>`, `<style>`, `<foreignObject>` and
   video are refused, so link the GitHub page for the motion.
5. **Tell the user,** briefly: what changed, the variants and the agent's recommendation, your own view in a line or
   two, and the questions left for them.

## 5. Another round

Send the user's feedback to the same agent with SendMessage: point by point, in their words, with what you understand
each point to ask, what to keep, and the name of the next exports (`-v2`, ...). Ask for an alternative as an extra
256x32 strip only where a choice is open. Then back to step 4, as round N+1.

## 6. On approval

1. **The draft to main,** without the review previews, when the user asks:
   `git switch main`, `git checkout review/<id>-walk-right -- art/drafts/<id>-walk-right.aseprite`, a commit that
   describes the walk, and a push. The pre-commit hook runs `git add -u`: set aside any other modified tracked file
   first.
2. **Fold what the rounds taught into the guides:** the feedback the user gave, and the gaps the agent reported that
   the user agrees with, as rules in the animation guide's "What ... taught" and in the style guide. Commit and push.
3. **The review branch** stays until the user says to delete it.
4. **Putting the walk in the game** comes in its own change: the sheet under `art/unit/`, a view that plays it, and a
   Storybook story, captured with the [`storybook` skill](../storybook/SKILL.md)'s `--animation` at `--fps 60`.
