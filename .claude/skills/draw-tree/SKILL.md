---
name: draw-tree
description: Draws a tree, or another big plant that stands in the way of the units, in the style of A Link to the Past. A drawing agent draws it from the ALttP tree style; the user reviews it up close and on fields with the hero, round after round with the same agent; on approval it is kept as a draft or put in the game as a building. Also measures a new reference tree the user brings, and adds what it shows to the style guide.
argument-hint: "<idea, e.g. 'an autumn tree in red' or 'a pine, like the woodland tree but taller'>"
---

# Draw a tree

The user comes with an idea, often a short one ("an autumn tree"), sometimes with a reference image. You turn it into a
design, have a drawing agent draw it, show its images to the user, pass on their feedback to the same agent, and keep
the approved tree.

Trees and big plants that units can not walk through only. For what grows on the ground and units walk on (flowers,
tufts), use the [`draw-terrain` skill](../draw-terrain/SKILL.md); for a person, the
[`draw-character` skill](../draw-character/SKILL.md). For anything else (a house, an item, a creature), say the style
guide does not cover it, and offer to draw it with the [`pixel-art` skill](../pixel-art/SKILL.md).

## 1. Learn the style

Read the [ALttP tree style](../../../docs/art/alttp-tree-style.md) in full, and the
[`pixel-art` skill](../pixel-art/SKILL.md) for the tool and the asset rules. Look at the
[index of the reference sheet](../../../docs/art/alttp-tree-reference-index.png), and at the trees there are: the
[woodland tree](../../../art/drafts/woodland-tree.png), and any other under `art/drafts/` or `art/building/`.

**When the user brings a new reference image**, measure it before any drawing. Work from its pixels, not from how it
looks: its size, its colours with their lightness and hue, the box of every tree, the silhouette row by row, the centre
and the width of every tier of leaves, the outline, the roots, the shadow, the symmetry. Check it is at its original
size, not upscaled or smoothed, and whether its trees are one drawing recoloured. Show the user what you found, telling
what you measured from what you infer. Once they agree, add it to the repository:

- its sprites and their boxes, as `art/drafts/tree-reference.png` and `art/drafts/tree-reference-sprites.csv` have, and
  its index, with `tree_sheet.py index --sheet ... --sprites ... --out ...`;
- its findings in the style guide. A second kind of tree also corrects what the guide calls the family.

The repository is public: ask before committing a reference image.

## 2. Settle the design

From the idea, settle, asking the user only what it leaves open (one round, with the AskUserQuestion tool when
available, the recommended option first):

- **What it is:** a new tree, or a redraw of one, whose current drawing is then shown beside the drafts. Its id.
- **Size:** 2x2 tiles, 64x64 px, unless the idea asks for another. Always whole tiles of 32x32 px, at the hero's pixel
  size: every tile of the block is taken, so an empty one looks like a bug.
- **Look:** its silhouette, its leaves and their colours, its base, from what the guide calls free. Only the colours may
  change too: the trees of the original are one drawing recoloured.
- **References:** the trees it follows, and how it must differ ("similar, not a copy").

Say the design in a few lines before drawing. Wait for the user's go only when the idea was vague.

## 3. Start the drawing agent

Start a fresh agent with the Agent tool: not a fork, so it learns the style from the guide and not from this
conversation, in its own worktree (`isolation: "worktree"`), so it leaves the user's files alone. Give it the model and
effort the user asks for; when they ask for none, leave both out, so it runs with this session's. Keep its id: every
later round goes to the same agent with SendMessage, so it keeps its own notes, scripts and worktree.

A worktree only has what is committed. When the style guide, this skill or a reference has changes that are not, give
the agent their absolute paths in the main checkout.

Its prompt, filled in:

```text
You are drawing a tree for Tessavar, a top-down tactical game whose pixel art follows A Link to the Past (SNES). Your
working directory is your own git worktree of the repository: change files in it freely, but do not commit, push or
touch the main checkout at <absolute path>, except to read it.

The design: <id>. <The design, in full: its silhouette, leaves, base and colours.> It is <64x64 px, for 2x2 tiles>, at
the hero's pixel size, on a transparent background. It must be obvious at a glance that units can not walk through it.
It belongs to the same family as <the reference trees; the trees of the game>, but is not a copy: <how it differs>.

Read first:
1. docs/art/alttp-tree-style.md, in full, and follow it. It ends with a checklist.
2. docs/art/alttp-tree-reference-index.png and art/drafts/tree-reference.png, the reference trees, and
   <art/drafts/woodland-tree.png, ...>, the trees it stands beside. Compare with them, but do not import, trace or
   recolour their pixels<, except: ...>.
3. .claude/skills/pixel-art/SKILL.md, and draw with tools/pixel-art/pixel (--help on it and on each command).
4. .claude/skills/draw-tree/tree_sheet.py --help: it checks the asset rules, and draws the review sheets.

Draw it in art/drafts/<id>.aseprite, on layers that can be recoloured and redrawn on their own: outline, leaves-light,
leaves-shade, wood-light, wood-mid, wood-dark, shadow. Let each shade go on under the light above it, so redrawing a
light leaves no hole. Export it to art/drafts/<id>.png with `pixel export ... -o ...`: drafts are not exported by
themselves.

Put every image and temporary file in <a scratchpad folder>/<id>/. Deliver <id>-v1.png, with `tree_sheet.py sheet`, and
keep a copy of every version you show, <id>-v1.aseprite. Add at most one variant, when there is a real choice to make.

Read your own images and keep improving before you report. Does it read as a tree at once at 1x and 2x? As round, and
not as a shrub, a mushroom or a ball on legs? As in the way? Does a row of them look good, and does the hero stand out
beside them? Does its base look like a face, or its roots like legs? Then run `tree_sheet.py check`.

Report back, as your final message is all I receive:
1. The absolute paths of the images, of the .aseprite and of the .png, and of your scripts.
2. The `pixel grid` of the left half.
3. The design choices: silhouette, leaves, base, light, shadow, colours and their FamiCube characters, how it differs
   from the trees it follows, what makes it read as impassable, and what the variant changes and which you recommend.
4. Where the style guide helped, and where it was unclear, missing or wrong, concretely enough to correct it.
5. The results of the checks, and anything you could not do or had to work around.
6. What you are least happy with.

You will get the user's feedback and be asked for more rounds on the same draft: keep your worktree, notes and scripts.
Name the next images <id>-v2, <id>-v3, ...
```

It runs in the background: tell the user it started, and wait for its report.

## 4. Show the images

Read the images yourself first, and judge them: the agent has looked at its own tree for long. Check its claims too:
`git -C <worktree> status --short` shows that only the draft changed, and `tree_sheet.py check` that it follows the
rules.

Then show them to the user with SendUserFile. When it cannot deliver them (a session that is not on a project thread),
publish them on a private artifact instead, the PNGs embedded as `data:` URIs with `image-rendering: pixelated`. With no
artifact tool either, make a private Claude Doc, one per round, with a widget per image that returns an SVG: the rows of
the left half as run lengths, the right half mirrored, a path per colour, `shapeRendering='crispEdges'`, and whole
numbers as scales. Take a screenshot of each widget and compare it with the PNG: a run length copied wrong is easy to
miss.

Show the tree up close with the hero at the same scale, the field, and from the second round on, the version before it
beside it. Tell the user, briefly: what the tree is, the variant and the agent's recommendation, your own view with its
weak points, and the questions left for them.

## 5. Another round

Send the user's feedback to the same agent with SendMessage:

- **their words**, quoted, then your reading of them, marked as yours: "more of a semicircle" became "the tips on an
  arc, widest under the crown";
- **what to keep**, layer by layer. When they like the crown and not the base, the crown stays pixel for pixel, checked
  with `tree_sheet.py check <new> --before <old> --keep leaves-light --keep leaves-shade`;
- only what they asked for. Your own wishes go to the user, not into the round;
- a sheet with the earlier version as a `--variant`, at most one variant of what changes, and the name of the next
  images.

Then back to step 4. The user may prefer the variant to the agent's recommendation: the guide then follows the user.

## 6. Keep the approved tree

Ask which one when the user has not said:

- **As a draft**, for later: copy the `.aseprite` of the version they chose, which may be a variant, to
  `art/drafts/<id>.aseprite`, and export it to `art/drafts/<id>.png` with `pixel export ... -o ...`. The game does not
  change.
- **In the game**, as a building: copy the source to `art/building/<id>.aseprite`, then `tools/pixel-art/pixel export
  art/building/<id>.aseprite`, which writes `resources/building/<id>.png`. A new one also needs
  `resources/building/<id>.toml`, with its `rows` and `columns`, its place in `ResourcesCatalogTest`, and its id in the
  accepted values of the [world file reference](../../../docs/contributing/world-file.md). It stands in no world until
  somebody places it in the world builder.

  Check first that buildings are drawn at 32 px per tile. While `TILE_PIXEL_SIZE` is 16 in `BattlefieldView` and in
  `BuildingImageResourcesTest`, a 64x64 tree covers 4x4 tiles at twice the hero's pixel size. Changing it to 32 means
  scaling the images of the other buildings by 2, so they look the same, and correcting the size the [`pixel-art`
  skill](../pixel-art/SKILL.md) and [CONTRIBUTING](../../../CONTRIBUTING.md) give: tell the user before doing it.

Then:

1. Fold what this tree taught into the [style guide](../../../docs/art/alttp-tree-style.md): the gaps the agent reported
   that the user agrees with, and what their choices settled.
2. Run `tree_sheet.py check` on the kept file, and `./gradlew jvmTest` when `resources/` or the code changed. Fix
   anything red.
3. Commit the art, and the guide's changes, with a message that describes the tree. The pre-commit hook runs
   `git add -u`: set aside any other modified tracked file first. Push only when the user asks.
4. Offer to remove the agent's worktree: until then, the same agent can draw another round.
