---
name: draw-building
description: Draws a building that is not a tree (a house, a hut, a shop, a shrine, a fortress), new or a redraw, in the style of A Link to the Past. A drawing agent draws it from the ALttP building style; the user reviews it up close, on the grass with the hero, in the game and beside the references, round after round; on approval it is kept as a draft or put in the game. Also folds what the rounds taught into the style guide.
argument-hint: "<idea, e.g. 'a smithy with a forge' or 'redraw the fortress'>"
---

# Draw a building

The user comes with an idea, often a short one ("a smithy"), sometimes with a reference image. You turn it into a
design, have a drawing agent draw it, show its images to the user, pass on their feedback, and keep the approved
building.

Buildings that are not plants only. For a tree or another big plant in the way, use the
[`draw-tree` skill](../draw-tree/SKILL.md); for what units walk on, the [`draw-terrain` skill](../draw-terrain/SKILL.md);
for a person, the [`draw-character` skill](../draw-character/SKILL.md).

## 1. Learn the style

Read the [ALttP building style](../../../docs/art/alttp-building-style.md) in full, and the
[`pixel-art` skill](../pixel-art/SKILL.md) for the tool and the asset rules. Look at the buildings there are under
`resources/building/`, the [fortress](../../../resources/building/fortress.png) first: the guide's learned rules come
from it.

The reference sheet the guide measures is not in the repository, as its pixels are Nintendo's. When the user gives it,
or another reference, measure it before any drawing, from its pixels, as the guide did: sizes, colours with their
lightness and hue, the box of every piece, outline, light, mirror, tiles. Show what you found, telling what you measured
from what you infer, and once they agree, add the findings to the guide, never the image. Ask before committing any
reference image: the repository is public.

## 2. Settle the design

From the idea, settle, asking the user only what it leaves open (one round, the recommended option first):

- **What it is:** a new building, or a redraw, whose current image is then shown beside the drafts. Its id.
- **Size:** whole tiles of 32x32 at the hero's pixel size, every tile of its block taken. A redraw keeps its block, so
  the worlds that place it still work.
- **Look:** from what the guide calls free: roof, walls, emblem, width, a base; and what must make it read as what it
  is (a fortress as defended, a shop as a shop).
- **References:** the pieces of the sheet and the buildings of the game it follows, and how it must differ ("similar,
  not a copy").

Say the design in a few lines before drawing. Wait for the user's go only when the idea was vague.

## 3. Start the drawing agent

Start a fresh agent, not a fork, so it learns the style from the guide and not from this conversation, with the model
and effort the user asks for. Give it a git worktree of its own (`isolation: "worktree"`, or one you make with
`git worktree add`), so it leaves the user's files alone. A worktree only has what is committed: give the absolute paths
in the main checkout of anything that is not.

Its prompt, filled in:

```text
You are drawing a building for Tessavar, a top-down tactical game whose pixel art follows A Link to the Past (SNES).
Your working directory is your own git worktree at <path>: change files in it freely, but do not commit, push or touch
the main checkout at <absolute path>, except to read it.

The design: <id>. <The design, in full.> It is <W>x<H> px, <columns>x<rows> tiles of 32x32, at the hero's pixel size,
on a transparent background, every tile of its block taken. It must read at a glance as <what it is>. It belongs to the
family of the reference houses and of <the game's buildings>, but is not a copy: <how it differs>.

Read first:
1. docs/art/alttp-building-style.md, in full, and follow it. It ends with a checklist.
2. resources/building/*.png, the buildings it stands beside, and resources/unit/hero.png. <The reference sheet, if the
   user gave it: path.> Compare with them, but do not import, trace or recolour their pixels.
3. .claude/skills/pixel-art/SKILL.md, and draw with tools/pixel-art/pixel (--help on it and on each command).
4. .claude/skills/draw-tree/tree_sheet.py: `check` checks the asset rules on any building; `sheet` shows how a review
   sheet is composed (ground(), field(), closeup()). Copy and adapt it into your scratch folder; do not edit it.

Draw it in art/drafts/<id>.aseprite, a ramp of layers per material, light to dark, each shade going on under the light
above it, plus outline, shadow and emblem. Draw the left half, then mirror it. Export it to art/drafts/<id>.png with
`pixel export ... -o ...`: drafts are not exported by themselves.

Put scratch work in <scratch>/ and every deliverable in <shared folder>/v<N>/:
- <id>-v<N>.png and .aseprite;
- <id>-v<N>-closeup.png: at 4x on grass with the hero beside it, and <the previous version | the current image> beside it;
- <id>-v<N>-field.png: grass with its tufts, trees and the campfire, the hero beside it, at 2x and 1x;
- <id>-v<N>-references.png: beside <the reference pieces>, the woodland tree and the hero, at the same scale;
- <id>-v<N>-storybook.png: in the game. Export the draft over resources/building/<an existing building of the same
  block>.png IN YOUR WORKTREE ONLY, and screenshot the Battlefield / Map story and the world builder's Buildings tab
  (.claude/skills/storybook/SKILL.md). Stop any server you start;
- an 8x close-up of any part the feedback is about, the previous version beside it;
- at most one variant, when there is a real choice.

You may not be resumed: keep <shared folder>/NOTES.md up to date, so a successor can continue pixel for pixel: the
design and why, the layers, the FamiCube character of every colour per part, what you tried and dropped, the exact
commands to rebuild every image, the user's standing requests, and what you would do next.

Read your own images and keep improving before you report. At 1x, 2x and up close beside the hero: does it read as
<what it is>, its roof and any tower as seen from above and in front, its joins as one building, its bottom rows inside
its silhouette, and no face anywhere? Then run `tree_sheet.py check`, and, with the draft exported over the building in
the worktree, ./gradlew jvmTest --tests '*AssetPaletteArchitectureTest' --tests '*AssetOutlineArchitectureTest'
--tests '*BuildingImageResourcesTest'.

Report back, as your final message is all I receive:
1. The absolute paths of the images, the .aseprite, the .png, NOTES.md and your scripts.
2. The design choices, with rows, columns and FamiCube characters, and the variant and which you recommend.
3. Where the style guide helped, and where it was unclear, missing or wrong, concretely enough to correct it.
4. The results of the checks, and anything you could not do or had to work around.
5. What you are least happy with.
```

## 4. Show the images

Read the images yourself first, and judge them: the agent has looked at its own drawing for long. Check its claims:
`git -C <worktree> status --short` shows what changed, and `tree_sheet.py check` that it follows the rules.

Show them on one private artifact page that you update every round: the newest version first, up close with the hero
and the version before it, in the game, beside the references, on the grass, the variant, and the earlier versions
folded away. Tell the user, briefly: what changed, the variant and the agent's recommendation, your own view with its
weak points, and the questions left for them.

## 5. Another round

Send the agent the user's feedback: **their words**, quoted, then your reading of them, marked as yours, measured on the
image where you can ("the sill runs past the cut corner at rows 125–127"); **what to keep**; the version to iterate on,
which may be a variant; and the name of the next images. Only what they asked for: your own wishes go to the user.

When the agent can be resumed, send the round to it. When it can not, start a new one with the same prompt, pointing it
to NOTES.md and the version to continue from. Then back to step 4.

## 6. Keep the approved building

Ask which one when the user has not said:

- **As a draft**, for later: copy the `.aseprite` of the version they chose to `art/drafts/<id>.aseprite`, and export it
  with `pixel export ... -o ...`. The game does not change.
- **In the game**: copy the source to `art/building/<id>.aseprite`, then `tools/pixel-art/pixel export
  art/building/<id>.aseprite`, which writes `resources/building/<id>.png`. A redraw changes nothing else. A new one also
  needs `resources/building/<id>.toml`, with its `rows` and `columns`, its place in `ResourcesCatalogTest`, and its id in
  the accepted values of the [world file reference](../../../docs/contributing/world-file.md).

Then:

1. Fold what the rounds taught into the [style guide](../../../docs/art/alttp-building-style.md), marked **learned**: the
   gaps the agents reported that the user agrees with, and what the user's choices settled.
2. Delete the other drafts and keep the agents' scripts out of the repository, unless the user says otherwise.
3. Run `tree_sheet.py check` on the kept file, and the tests. Commit the art and the guide's changes with a message that
   describes the building.
4. Remove the agent's worktree.
