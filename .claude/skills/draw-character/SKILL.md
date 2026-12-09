---
name: draw-character
description: Draws a character, the 32x32 sprite of a humanoid npc or unit (a new one, or a redraw), in the style of A Link to the Past. A drawing agent draws it from the ALttP character style and the reference sprites the user names (e.g. "like #35"); the user reviews it on comparison sheets, round after round with the same agent; on approval it goes into art/ and resources/ and is committed.
argument-hint: "<idea, e.g. 'a princess in a white and red dress, like #35' or 'redraw the elder'>"
---

# Draw a character

The user comes with an idea, often a short one ("a fisherman in a straw hat, like #18"). You turn it into a design, have
a drawing agent draw it, show its sheets to the user, pass on their feedback to the same agent, and put the approved
character in the game.

Humanoids only: people, soldiers, elves and the like, as on the reference sheet. For a creature (a bat, a slime), say
the style guide does not cover it and stop.

## 1. Learn the style

Read the [ALttP character style](../../../docs/art/alttp-character-style.md) in full, and the
[`pixel-art` skill](../pixel-art/SKILL.md) for the tool and the asset rules. Look at the
[index of the reference sheet](../../../docs/art/alttp-reference-index.png) and at the reference sprites the user named,
and at the characters it will stand beside: `tools/pixel-art/pixel preview` them and read the PNGs.

## 2. Settle the design

From the idea, settle, asking the user only what it leaves open (one round, with the AskUserQuestion tool when
available, the recommended option first):

- **Role and id:** an npc (`art/npc/<id>.aseprite`) or a unit (`art/unit/<id>.aseprite`); a new character, or a redraw
  of one, whose current sprite is then shown beside the drafts.
- **Look:** hair or headwear, clothes and their colours, from the style guide's colours table; what it holds, on which
  side.
- **References:** the reference sprites it follows, by number, and how it must differ from them ("similar, not a
  copy").

Say the design in a few lines before drawing. Wait for the user's go only when the idea was vague.

## 3. Start the drawing agent

Start a fresh agent with the Agent tool: not a fork, so it learns the style from the guide and not from this
conversation, and with no model or effort, so it runs with this session's. Keep its id: every later round goes to the
same agent with SendMessage, so it keeps its own notes and grids.

Its prompt, filled in:

```text
You are drawing a character for Tessavar, a top-down tactical game whose characters follow A Link to the Past (SNES).
The repository is at <absolute path of the repository>.

The character: <id>, an <npc|unit>. <The design, in full.> It follows the reference sprites <#N, ...>, but is not a
copy: <how it differs>.

Read first:
1. docs/art/alttp-character-style.md, in full, and follow it. It ends with a checklist.
2. The reference sprites, cut from art/drafts/reference.png at the boxes art/drafts/reference-sprites.csv gives;
   docs/art/alttp-reference-index.png shows their numbers.
3. .claude/skills/pixel-art/SKILL.md, and draw with tools/pixel-art/pixel (--help on it and on each command).
4. The characters it stands beside: <resources/unit/hero.png, resources/npc/alchemist.png, ...>; print them with
   `tools/pixel-art/pixel grid <their .aseprite>`.

Draw it in art/drafts/<id>.aseprite, 32x32, with the layers of the pixel-art skill. Change nothing else in the
repository, do not commit. Put your temporary files in <a scratchpad folder>/<id>/.

Make the review sheets with .claude/skills/draw-character/compare_sheet.py (see its --help): `sheet --main` with --ref
for each reference sprite and --bands for the rows of the head and the body, saved as <id>-v1.png; when there is a real
choice to make (two treatments of the hair, of a hem), draw the variants and add them with --variant. Read your own
sheets and iterate until the character reads well at 1x and 2x on the grass, before reporting.

Report back, as your final message is all I receive:
1. The absolute paths of the sheets and of the .aseprite.
2. The `pixel grid` of the character.
3. The design choices: size and rows, colours and their FamiCube characters, how it differs from the references, and
   what each variant changes and which you recommend.
4. Where the style guide helped, and where it was unclear, missing or wrong when drawing, with the sprite numbers that
   show it.

You will get the user's feedback and be asked for more rounds on the same draft: keep your notes and grids. Name the
next sheets <id>-v2.png, <id>-v3.png, ...
```

It runs in the background: tell the user it started, and wait for its report.

## 4. Show the sheets

Read the sheets yourself first. Then show them to the user with SendUserFile. When it cannot deliver them (a session
that is not on a project thread), publish them on a private artifact instead (call the artifacts `guide` first): one
review page per character, republished each round with the new sheets on top and the earlier rounds below, the PNGs
embedded as `data:` URIs with `image-rendering: pixelated`.

Tell the user, briefly: what changed, the variants and the agent's recommendation, your own view in a line or two, and
the questions left for them.

## 5. Another round

Send the user's feedback to the same agent with SendMessage, point by point and in their words, with what to keep, what
to change, whether to show variants, and the name of the next sheets. Then back to step 4.

## 6. Put it in the game

When the user approves:

1. Move the draft into the game: `mv art/drafts/<id>.aseprite art/npc/<id>.aseprite` (or `art/unit/`), then
   `tools/pixel-art/pixel export art/npc/<id>.aseprite`, which writes `resources/npc/<id>.png`.
2. A new npc also needs `resources/npc/<id>.toml` (the game lists npcs from those files: copy one of the others) and a
   portrait, `art/npc/<id>_portrait.aseprite`, 32x32: a 16x16 crop of the sprite's head scaled 2x, as the elf's and the
   alchemist's, where dark pixels left on the bottom cut edge are lightened a step or closed with outline, for the
   outline rule. A new unit needs its `.toml` (its stats and abilities: ask the user) and its portrait the same way. For
   a redraw, ask whether its portrait is redrawn too.
3. Fold what this character taught into the [style guide](../../../docs/art/alttp-character-style.md): the gaps the
   agent reported that the user agrees with.
4. Run `./gradlew jvmTest`, the asset rules included (`AssetPaletteArchitectureTest`, `AssetOutlineArchitectureTest`),
   and fix anything red.
5. Commit the source under `art/` with its PNG under `resources/`, and the guide's changes, with a message that
   describes the character. The pre-commit hook runs `git add -u`: set aside any other modified tracked file first.
   Push only when the user asks.
