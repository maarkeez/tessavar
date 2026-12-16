# Plan: The campfire redrawn as a ring of stones

> **Status:** built on `main` in 62b1703a, its screenshots still to be approved.
>
> **Summary:** Today the campfire is a placeholder: 16x16 art scaled up by 2, seen straight from the side. E.g.: in the
> meadow nest of Tessavar, its pixels are twice as big as those of the hero who cooks beside it, and its logs look like
> a wooden bowl. Instead, it is a ring of stones around two logs and a flame, drawn at the hero's pixel size, seen and
> lit from above as the characters and the [trees](trees.md). Only its image changes: where it stands, how the party
> cooks next to it and every rule stay the same.

## Decisions

| Topic        | Decision                                                                                                                                                                                                                                                                                                                 |
|--------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Scope        | The image of the campfire, `art/building/campfire.aseprite` and the `resources/building/campfire.png` it exports. Its id, its toml and its place in the campaign, row 14 and column 4, stay the same.                                                                                                                    |
| Look         | Draft A of the [review](https://claude.ai/artifact/7sMUU4eNLrXmDBXeZgQTfd): a ring of eight stones seen from above, two crossed logs on a black bed, and a flame leaning to the right. Chosen over a star of logs and a log cone, with no stones around the fire, and over a cooking pot, the busiest of the four at 1x. |
| Outline      | `#151515` around the whole, the flame included. Chosen over a flame edged in red, which stands out less on sand, where the campfire of the campaign is.                                                                                                                                                                  |
| Flame        | The third version: yellow in the centre, orange around it and red outside, each thin beside the logs and opening towards the tip. Chosen over the first, whose bands were the same width all around, as that is pillow shading, and over the second, whose yellow lay in a flat line along the log.                      |
| As approved  | The drawing is used pixel for pixel. The left tip of the flame stays 1 px wide and the second log a stub, as the approved drawing has them.                                                                                                                                                                              |
| Other drafts | B, the star of logs, C, the log cone, and D, the cooking pot, are deleted, and `art/drafts` holds only the reference sheets again. They were never committed, so they can't be recovered; the review keeps a picture of each.                                                                                            |
| Style guide  | None changes, and the campfire gets no guide of its own. Chosen over a new guide for buildings and over a section in the [tree style](../art/alttp-tree-style.md).                                                                                                                                                       |
| Saves        | They don't hold images, and no building moves, so `Save.SAVE_VERSION` stays 13. A game saved before shows the new campfire once loaded.                                                                                                                                                                                  |
| Architecture | No code changes. `BattlefieldView.displayBuilding` and the world builder read `building/campfire.png` as before.                                                                                                                                                                                                         |
| Storybook    | No new story. The **Screen / World builder HUD › Buildings tab** story shows the new campfire with no change. Chosen over a **Campfire** story of the battlefield, as only an image changes.                                                                                                                             |
| Tests        | No test changes: the ones that check every image of a building already cover it.                                                                                                                                                                                                                                         |
| Screenshots  | Two, to approve before the plan is done: the campaign around the campfire, with the hero beside it, and the **Buildings tab** story.                                                                                                                                                                                     |
| Out of scope | Moving flames, a glow on the ground around the fire, a campfire that is out, the fortress, whose image is still 16x16 art per tile scaled up by 2, and any change to cooking.                                                                                                                                            |

Before and after:

|           | Before                          | After                                               |
|-----------|---------------------------------|-----------------------------------------------------|
| Drawn at  | 16x16, each pixel scaled to 2x2 | 32x32, the hero's pixel size                        |
| Seen from | The side, on a flat line        | Above and in front, as the characters and the trees |
| Holds     | A bowl of wood under a flame    | Eight stones, two logs and a flame                  |
| Size      | 28x28, columns 2–29, rows 2–29  | 28x27, columns 2–29, rows 2–28                      |
| Colours   | 7                               | 10                                                  |
| Layers    | `base`                          | `stones-front`, `logs`, `flame`, `stones-back`      |

## Art and resources

- `art/drafts/campfire-a-stone-ring.aseprite` moves to `art/building/campfire.aseprite`, in place of the placeholder.
- `tools/pixel-art/pixel export art/building/campfire.aseprite` writes `resources/building/campfire.png`, 32x32 for its
  one tile.
- Its colours are the stones `#D7D7D7`, `#A8A8A8` and `#415D66`, the logs `#C59782`, `#AE6C37` and `#5C3C0D`, the flame
  `#FFE737`, `#F68F37` and `#E03C28`, and the outline `#151515`. It has no shadow on the ground, as the hero and the
  npcs have none, so it looks right on sand and on grass.
- `resources/building/campfire.toml` and `resources/world/tessavar.toml` don't change.
- The source and its PNG go in one commit.

## Tests

No test is added or changed. These check the new image:

- `BuildingImageResourcesTest`
  - `should find the image of every building of the catalog in the resources, of 32 pixels per tile`
- `AssetPaletteArchitectureTest`
  - `should only use colours of the palette when is a game asset`
  - `should only use fully transparent or fully opaque pixels when is a game asset`
- `AssetOutlineArchitectureTest`
  - `should outline with #151515 when is a game asset`

## Clean-up

- `art/drafts/campfire-b-log-star.aseprite`, `campfire-c-log-cone.aseprite` and `campfire-d-cooking-pot.aseprite` are
  deleted.
- Once the image is on `main` and its screenshots are approved, the temporary files of the drawing, in
  `/tmp/campfire.YsTf`, are removed. The first two flames, the red edge and the scripts that drew them exist only there,
  and go with them.

## Known limitations

- The flame doesn't move: the `pixel` tool and the battlefield only draw buildings of a single frame.
- At 1x the second log is hard to tell from the first, and beside the logs the red and the orange are both 1 px wide for
  two or three rows.
- The rules the flame taught are written in no style guide, so the next fire drawn starts without them.
