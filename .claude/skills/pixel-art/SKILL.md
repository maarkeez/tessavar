---
name: pixel-art
description: Draws and edits the game's pixel art (units, npcs, portraits, items, abilities, effects, buildings, terrain, decorations) with the `pixel` command line tool, in the layered Aseprite sources under art/. Use it whenever an asset under resources/ is to be drawn, redrawn, recoloured, fixed or reviewed, or a design brief is to be followed.
---

# Pixel art

Every image of the game has a layered Aseprite source under `art/`, mirroring `resources/`:
`art/unit/hero.aseprite` is exported to `resources/unit/hero.png`. Draw on the sources with
`tools/pixel-art/pixel`, never on the PNGs: every command that saves a source also exports its PNG. Drafts under
`art/drafts/` are the exception: they are never exported.

Run `tools/pixel-art/pixel --help`, and `--help` on any command, for the exact options.

## The rules every asset follows

These are enforced by the architecture tests (see [ADR 0005](../../../docs/adr/0005-famicube-palette-and-outline.md)):

- Only the 64 FamiCube colours, fully opaque, or fully transparent. The tool can not write anything else.
- Battle units, npcs, their portraits, lootable items, buildings and the chest are outlined with `W` (`#151515`): the
  dark pixels of the silhouette, diagonals included, must be `W`. Light or saturated trims on the silhouette are fine.
- Sizes: units and npcs are 16x16 or 32x32; items, abilities and effects are 16x16; portraits and the chest are 32x32
  (`<id>_portrait`); the world builder's tool icons under `art/ui/` (`tool-<name>`) are 16x16, on a transparent background; buildings are 32 pixels per tile; terrain sheets (`art/terrain/<id>`) are 512x32, 16 terrain pieces of 32x32, and decoration sheets (`art/decoration/<id>`) are 512x32 too, 16 decoration pieces of 32x32 on a transparent background.

No test enforces this one: an ability is only its icon, on a transparent background, with no frame nor background, as the
HUD draws a rounded tile behind it, in the colour of the `theme` of its `resources/ability/<id>.toml`. The icon must read
on that tile, and darkened or in blues when the ability can not be cast: look at it in the **Screen / Ability icon**
stories.

## Colours

Every colour has a fixed character, the same in every file; `.` is transparent. When painting, `-` keeps a pixel as it
is. The ramps, from dark to light:

| Ramp | Colours |
|------|---------|
| Greys | `0` #000000 `W` #151515 `X` #343434 `Y` #7b7b7b `Z` #a8a8a8 `+` #d7d7d7 `=` #ffffff |
| Blues | `1` #00177d `2` #024aca `3` #0084ff `4` #5ba8ff `5` #98dcff |
| Indigos | `9` #211640 `8` #3d34a5 `7` #6264dc `6` #9ba0ef |
| Violets | `a` #5a1991 `b` #6a31ca `c` #a675fe `d` #e2c9ff |
| Magentas | `i` #871646 `h` #a328b3 `g` #cc69e4 `f` #d59cfc `e` #fec9ed |
| Pinks | `j` #cf3c71 `k` #ff82ce |
| Skins and reds | `q` #4f1507 `p` #823c3d `r` #e03c28 `o` #da655e `n` #e18289 `m` #f5b784 `l` #ffe9c5 |
| Browns | `w` #231712 `v` #5c3c0d `u` #ae6c37 `t` #c59782 `s` #e2d7b5 |
| Oranges and yellows | `x` #ad4e1a `B` #cc8f15 `y` #f68f37 `A` #ffbb31 `z` #ffe737 |
| Yellow greens | `J` #172808 `I` #376d03 `C` #939717 `H` #6ab417 `D` #b6c121 `G` #8cd612 `F` #beeb71 `E` #eeffa9 |
| Greens | `K` #004e00 `O` #00604b `L` #139d08 `N` #20b562 `M` #58d332 |
| Teals and blue greys | `V` #0d2030 `P` #005280 `U` #415d66 `Q` #0a98ac `T` #71a6a1 `R` #25e2cd `S` #bdffca |

Commands take a colour as its character, its hex (e.g. `#151515`) or `.`.

## Layers

Layer names are free. Unless the design brief says otherwise, keep from the top:

| Layer       | Holds                                                         |
|-------------|---------------------------------------------------------------|
| `outline`   | The `W` silhouette, and the inner lines.                      |
| `highlight` | The lit side of each shape.                                   |
| `shade`     | The side away from the light, and the cast shadows.           |
| `base`      | The flat colour of each shape.                                |
| `sketch`    | A hidden guide, e.g. an imported reference. Hide it when done. |

Separate layers let a shade be redrawn or recoloured (`pixel replace`) without touching the rest. Hidden layers are not
exported.

## Workflow

1. **Read the [design brief](../../../docs/art/design-brief.md)**, and look at the assets the new one must match:
   `pixel preview` them and read the PNG it prints. For a character, the sprite of a humanoid npc or unit, also read the
   [ALttP character style](../../../docs/art/alttp-character-style.md); the
   [`draw-character` skill](../draw-character/SKILL.md) draws one with the user from idea to commit. For an animation
   of a character, e.g. its walk, read the [ALttP animation guide](../../../docs/art/alttp-character-animation.md); the
   [`draw-animation` skill](../draw-animation/SKILL.md) draws one.
   For a terrain or a decoration on it, read the [ALttP terrain style](../../../docs/art/alttp-terrain-style.md); the
   [`draw-terrain` skill](../draw-terrain/SKILL.md) does the same for those.
   For a tree, read the [ALttP tree style](../../../docs/art/alttp-tree-style.md); the
   [`draw-tree` skill](../draw-tree/SKILL.md) draws one.
   For a house or another building that is not a tree, read the
   [ALttP building style](../../../docs/art/alttp-building-style.md); the
   [`draw-building` skill](../draw-building/SKILL.md) draws one.
2. **Start the source**: `pixel new art/unit/goblin.aseprite --size 16x16 --layer outline --layer shade --layer base`,
   or `pixel layer add` on an existing one. Its PNG is exported right away, so the game can display it.
3. **Draw** layer by layer, most of it in one `pixel apply` script, which saves once and only when every line
   succeeds:

   ```shell
   tools/pixel-art/pixel apply art/unit/goblin.aseprite <<'SCRIPT'
   # Body: the left half, then mirrored
   rect --layer base 5,6,6x7 H --filled
   paint --layer outline --at 4,2
   --WWWW
   -WHHHH
   WHH0HH
   end
   mirror --layer outline --from left
   SCRIPT
   ```

   - `paint` is the main tool: draw shapes as grids, `-` keeps what is under them, so a grid only changes its shape.
   - Draw a front facing character's left half, then `mirror --from left`. Break the symmetry afterwards, with `set`.
   - `fill`, `rect`, `line`, `replace`, `flip`, `shift` and `copy` (also from another sprite, with `--from`) save
     redrawing by hand.
4. **Look at it**: every change prints the layer drawn on. `pixel grid FILE` prints the composite, and
   `pixel preview FILE` writes an upscaled PNG: read it to judge the shapes, the readability at 1x, the contrast with
   the terrain and the consistency with the other assets. Repeat 3 and 4 until it reads well.
5. **Check it**: `pixel diff FILE` shows what changed since `HEAD`. Then run the asset rules:
   `./gradlew jvmTest --tests '*AssetPaletteArchitectureTest' --tests '*AssetOutlineArchitectureTest'`.
6. **Commit** the source under `art/` together with its PNG under `resources/`.

## Importing

`pixel import some.png art/x.aseprite --layer sketch` imports a PNG into a layer (creating the sprite when needed). A
PNG of a free asset pack fails when it uses other colours, listing each one with its closest FamiCube colour:
`--snap` replaces them. Prefer choosing the replacements of the main colours yourself (as the fortress did), then `pixel replace` the rest.

## What the tool does not support

Single frame sprites only, without layer groups, blend modes, tags or slices. Opening a source in Aseprite is fine, but
a file saved with any of those can not be read until they are removed.
