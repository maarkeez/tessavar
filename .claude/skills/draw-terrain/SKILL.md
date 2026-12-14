---
name: draw-terrain
description: Draws a terrain texture (grass, sand, water, lava, ...) or a terrain decoration (flowers, bushes, tufts, ...) in the style of A Link to the Past. A drawing agent draws it from the ALttP terrain style; the user reviews it on fields with the hero, round after round with the same agent; on approval it is kept as a draft or put in the game. Also measures a new reference sheet the user brings, and adds what it shows to the style guide.
argument-hint: "<idea, e.g. 'a sand with ripples' or 'a small flower, like #5'>"
---

# Draw a terrain

The user comes with an idea, often a short one ("a sand you can walk on"), sometimes with a reference image. You turn it
into a design, have a drawing agent draw it, show its sheets to the user, pass on their feedback to the same agent, and
keep the approved art.

Terrains and what grows or lies on them only. For a person, use the
[`draw-character` skill](../draw-character/SKILL.md); for a tree, the [`draw-tree` skill](../draw-tree/SKILL.md). For
anything else (another building, an item, a creature), say the style guide does not cover it, and offer to draw it with
the [`pixel-art` skill](../pixel-art/SKILL.md).

## 1. Learn the style

Read the [ALttP terrain style](../../../docs/art/alttp-terrain-style.md) in full, and the
[`pixel-art` skill](../pixel-art/SKILL.md) for the tool and the asset rules. Look at the
[index of the reference sheet](../../../docs/art/alttp-terrain-reference-index.png), and at the terrain as it is today:
`tools/pixel-art/pixel preview` it and read the PNG.

**When the user brings a new reference image**, measure it before any drawing. Work from its pixels, not from how it
looks: its size, its colours with their lightness and hue, the box of every sprite, each one's tones, stroke widths,
symmetry, coverage, shadow and empty space. Check it is at its original size, not upscaled or smoothed. Show the user
what you found, telling what you measured from what you infer. Once they agree, add it to the repository:

- `art/drafts/<topic>-reference.png` and its boxes in `art/drafts/<topic>-reference-sprites.csv`, as
  `terrain-reference` has, and its index, with `terrain_sheet.py index --sheet ... --sprites ... --out ...`;
- its findings in the style guide, in their own sections when they differ from the grass.

The repository is public: ask before committing a reference image.

## 2. Settle the design

From the idea, settle, asking the user only what it leaves open (one round, with the AskUserQuestion tool when
available, the recommended option first):

- **What it is:** a terrain texture, on every tile of that terrain, or a decoration, on the tiles whoever builds a world
  places it on, over any terrain. A redraw of one of the game (`resources/terrain/<id>.png`,
  `resources/decoration/<id>.png`), or a new one.
- **How it plays:** whether units walk on it, as its art must tell. Its toml's `canBeOccupied` says so for a terrain of
  the game. Units always walk on a decoration: what stands in the way, such as a tree, is a building.
- **Look:** what is on it, how busy, its colours from the style guide.
- **References:** the sprites it follows, by number, if any, and how it must differ ("similar, not a copy").

Say the design in a few lines before drawing. Wait for the user's go only when the idea was vague.

## 3. Start the drawing agent

Start a fresh agent with the Agent tool: not a fork, so it learns the style from the guide and not from this
conversation, in its own worktree (`isolation: "worktree"`), so it can build the game with the new art and leave the
user's files alone. Give it the model and effort the user asks for; when they ask for none, leave both out, so it runs
with this session's. Keep its id: every later round goes to the same agent with SendMessage, so it keeps its own notes
and its worktree.

A worktree only has what is committed. When the style guide, this skill or a reference has changes that are not, give
the agent their absolute paths in the main checkout.

Its prompt, filled in:

```text
You are drawing a <terrain texture|terrain decoration> for Tessavar, a top-down tactical game whose pixel art follows
A Link to the Past (SNES). Your working directory is your own git worktree of the repository: change files in it freely,
but do not commit, push or touch the main checkout at <absolute path>, except to read it.

The design: <id>. <The design, in full: what it shows, whether units walk on it, how busy, its colours.> <It follows the
reference sprites <#N, ...>, but is not a copy: <how it differs>.>

Read first:
1. docs/art/alttp-terrain-style.md, in full, and follow it. It ends with a checklist.
2. .claude/skills/pixel-art/SKILL.md, and draw with tools/pixel-art/pixel (--help on it and on each command).
3. .claude/skills/draw-terrain/terrain_sheet.py --help: it puts a texture or a decoration in all 16 pieces, and draws the
   review sheets.
4. .claude/skills/storybook/SKILL.md, for screenshots of the game's own views.
<5. The reference sprites, cut from art/drafts/terrain-reference.png at the boxes
   art/drafts/terrain-reference-sprites.csv gives; docs/art/alttp-terrain-reference-index.png shows their numbers.>

<For a terrain texture:>
Draw it in art/terrain/<id>.aseprite, which exports to resources/terrain/<id>.png, so the game shows it. Draw the marks
in piece 15 (x 480 to 511), the full terrain, on a layer of their own between `outline` and `base`. Then
`terrain_sheet.py marks` puts them in the other pieces. Keep the shape and the colour of the borders.

<For a decoration:>
Draw it in art/decoration/<id>.aseprite, 512x32 on a transparent background, which exports to
resources/decoration/<id>.png, so the game has it. It is 16 decoration pieces, picked as terrain pieces are, by which of
the four tiles meeting at a corner hold it. Draw the marks in piece 15 (x 480 to 511), all on one layer. Then
`terrain_sheet.py marks --ground art/terrain/grass.aseprite` puts them in the other pieces, leaving out the ones the
border of a terrain would cut. The middle of a tile is the corner 0,0 of the piece, so a tile alone shows only the marks
clear of columns and rows 15 and 16: it must show whole marks, and at least two.
A new one also needs resources/decoration/<id>.toml, with the drawOrder <N>.

Put every image and temporary file in <a scratchpad folder>/<id>/. Deliver:
1. <id>-v1.png, with `terrain_sheet.py sheet`. Add at most two variants, when there is a real choice to make. For a
   decoration, a second sheet with it over the other decorations of the game, in their draw order.
2. <id>-v1-game.png, a Storybook screenshot. For a decoration: the story screen-terrain-tile--grass-tufts-on-a-field with
   args=decoration:<id>. For a terrain texture: the story screen-battlefield--map, showing the hero on it and its
   borders with other terrains. The map of the story is small: for the screenshot, change MAP in
   BattlefieldViewStories.kt to be mostly your terrain, and restore the file afterwards. Your worktree is fresh: the
   web bundle must be built and Playwright installed, as the storybook skill says. Stop the server you start.

Read your own images and keep improving before you report: squint at the 1x field for a grid, stripes or noise, and
check that the hero stands out and the art says whether it can be walked on. Then run
`./gradlew jvmTest --tests '*AssetPaletteArchitectureTest' --tests '*AssetOutlineArchitectureTest' --tests '*SheetImageResourcesTest'`.

Report back, as your final message is all I receive:
1. The absolute paths of the images and of the .aseprite and .png.
2. The `pixel grid` of piece 15.
3. The design choices: shapes, colours and their FamiCube characters, how much of the tile is covered, how the repeat is
   hidden, how it differs from the references, and what each variant changes and which you recommend.
4. Where the style guide helped, and where it was unclear, missing or wrong.
5. The test results, and anything you could not do or had to work around.

You will get the user's feedback and be asked for more rounds on the same draft: keep your worktree, notes and scripts.
Name the next images <id>-v2, <id>-v3, ...
```

It runs in the background: tell the user it started, and wait for its report.

## 4. Show the sheets

Read the images yourself first, and judge them: an agent that has looked at its own field for long misses a repeat.
Check with `git -C <worktree> status --short` that only the art changed.

Then show them to the user with SendUserFile. When it cannot deliver them (a session that is not on a project thread),
publish them on a private artifact instead: one review page per drawing, the newest round on top, the PNGs embedded as
`data:` URIs with `image-rendering: pixelated`. With no artifact tool either, a private Claude Doc can show a field: a
widget that returns an SVG, with a path per colour made from the pixels of the real PNG.

Tell the user, briefly: what the drawing is, the variants and the agent's recommendation, your own view in a line or
two, and the questions left for them.

## 5. Another round

Send the user's feedback to the same agent with SendMessage, point by point and in their words, with what to keep, what
to change, whether to show variants, and the name of the next images. Then back to step 4.

## 6. Keep the approved art

Ask which one when the user has not said:

- **As a draft**, for later: copy the `.aseprite` and its PNG from the worktree to `art/drafts/<id>.aseprite` and
  `art/drafts/<id>.png`. The pixel tool does not export drafts, so the game does not change.
- **In the game**, for a terrain: copy the source to `art/terrain/<id>.aseprite`, then
  `tools/pixel-art/pixel export art/terrain/<id>.aseprite`, which writes `resources/terrain/<id>.png`. A new terrain
  also needs `resources/terrain/<id>.toml`, with `canBeOccupied` and a `drawOrder` no other terrain has: ask the user
  for both.
- **In the game**, for a decoration: the same with `art/decoration/<id>.aseprite` and `resources/decoration/<id>.png`. A
  new one also needs `resources/decoration/<id>.toml`, with a `drawOrder` no other decoration has: ask the user what it
  lies over. Add its id to `SAMPLE_DECORATION_DRAW_ORDER` in `StoryContext.kt`, to `ResourcesCatalogTest`, and to the
  accepted values in the [world file reference](../../../docs/contributing/world-file.md). It shows in no world until
  somebody places it in the world builder.

Then:

1. Fold what this drawing taught into the [style guide](../../../docs/art/alttp-terrain-style.md): the gaps the agent
   reported that the user agrees with.
2. Run `./gradlew jvmTest` when `resources/` changed, and fix anything red.
3. Commit the art, and the guide's changes, with a message that describes the drawing. The pre-commit hook runs
   `git add -u`: set aside any other modified tracked file first. Push only when the user asks.
4. Offer to remove the agent's worktree: until then, the same agent can draw another round.
