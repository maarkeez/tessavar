# Plan: Ability icons on a tile in the colour of their theme

> **Status:** built on `main`, its screenshots still to be approved.
>
> **Summary:** Today the image of an ability is a full 16x16 square of pixel art: a coloured frame with a highlight in
> its corner, a two-tone background, and the icon over it. The HUD then puts that square in a cream slot, so a button
> has two frames. The colour says nothing: Bat, Bee and Teleport are as green as Venom Strike, the Viking Warrior's
> Sword and Cleave are the same image, and an icon in cooldown or without mana is blurred by its filter. Instead, the
> image holds only the icon, and the HUD draws a smooth rounded tile behind it in the colour of the ability's
> **theme**: blade, fire, water, thunder, venom, healing or arcane. E.g.: Fireball is its flame on an orange tile. The
> look was picked from a prototype of three. It builds on
> [vector chrome around pixel art](../adr/0007-vector-hud-chrome-around-pixel-art.md) and
> [the parchment HUD](../adr/0024-parchment-hud-with-alegreya.md), which don't change.

## Decisions

| Topic        | Decision                                                                                                                                                                                                                                                                            |
|--------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Scope        | The icon of the 17 abilities in the three places that show it: the ability buttons, the ability info and the cast preview. Poisoned Sword, Mushroom and Skull, which only tests use, are included, so every ability has one style.                                                  |
| Look         | A rounded tile filled with the colour of the theme, in place of the cream slot. Chosen over a parchment slot, which loses the colour and looks like an inventory item, and over a round medallion, whose ring the wide icons run over.                                              |
| Theme        | What an ability is about, told only by the colour: it has no effect on the rules and is never written as text. Chosen over "element", which hints at rules such as fire beating venom, and over a colour per kind of effect, as fire, water and thunder would share one.            |
| Arcane       | Bat, Bee and Teleport turn violet. Chosen over keeping them green, as green then means venom only, and the bee and the teleport no longer sit green on green.                                                                                                                       |
| Where it is  | `theme` is a required line of the ability's file, so no ability can be added without one, as the draw order of a terrain. `HudStyle` holds the colours. Chosen over a list by ability in the screen code.                                                                           |
| Art          | The icons are cut out of today's images, with nothing redrawn for now. Sword and Cleave can't be cut, as their image is a close-up cropped by the square: both reuse the blade of Venom Strike without its specks, mirrored for Cleave, so the Viking Warrior's two buttons differ. |
| Outlines     | Only the icons with no outline get one, in `#151515`. The others keep theirs, black or navy. No rule and no test for now, so [ADR 0005](../adr/0005-famicube-palette-and-outline.md) and `AssetOutlineArchitectureTest` don't change.                                               |
| States       | As on the prototype: the dark band and cream ring when selected, a darkened tile under the turns left in cooldown, and a blue icon on a greyed tile with the mana cost badge without mana. A cooldown still wins over a lack of mana.                                               |
| Sharp icons  | The icon is recoloured pixel by pixel in cooldown and without mana. Chosen over today's `ColorMatrixFilter`, which draws the icon at one pixel a point and smooths it, so it is blurred on a phone with three.                                                                      |
| Shades       | The six of the prototype, and a new violet. They are approved on the screenshots, where healing, venom and arcane may still get a little lighter or darker, as their icons have the least contrast.                                                                                 |
| Glossary     | Done in 955d2d87: **Theme** added to Ability. No term for the icon, and no ADR, as ADR 0007 already decides it.                                                                                                                                                                     |
| Architecture | The theme lives in `ability.domain`, and the tile in a new view of `screen.adapters.presentation`. As a view can't import a domain, it has its own `Theme`, mapped by the presenters. No new dependency between subdomains.                                                         |
| Storybook    | A new **Screen / Ability icon** component, with one story per theme.                                                                                                                                                                                                                |
| Tests        | Unit tests of the domain, the loader and the mappers, and view tests of the icon and the button. Screenshots are approved at the end.                                                                                                                                               |
| Out of scope | Redrawing any icon, telling Heal from Mending, which share an image, deleting the abilities only tests use, the effect icons, which have no square already, and the essences.                                                                                                       |

The seven themes:

| Theme     | Tile      | Abilities                                     |
|-----------|-----------|-----------------------------------------------|
| `BLADE`   | `#8B5E34` | Sword, Cleave                                 |
| `FIRE`    | `#C25E1E` | Fireball, Fire Punch                          |
| `WATER`   | `#1F62B8` | Splash, Water Punch                           |
| `THUNDER` | `#8A6214` | Thunder, Thunder Punch                        |
| `VENOM`   | `#4C7F1F` | Venom Strike, Poisoned Sword, Mushroom, Skull |
| `HEALING` | `#A8322D` | Heal, Mending                                 |
| `ARCANE`  | `#6B3FA0` | Bat, Bee, Teleport                            |

## ability

### Domain

- `Ability` has a `theme: Theme`, a private enum with the seven themes, and `Ability.Dto` a `theme: ThemeDto`, mapped
  both ways like `Targeting`. Nothing in the domain reads it.

### Adapters

- `ResourcesAbilityLoader.AbilityDefinition` reads a required `theme`, with `enumOf<ThemeDto>("theme", theme)`. A file
  with no theme, or an unknown one, fails the load naming the file.

### Resources

- The 17 files under `resources/ability` have their `theme`. E.g.: `fireball.toml` has `theme = "FIRE"`.

## The art

- The 17 sources under `art/ability` hold only the icon, on a transparent background, still 16x16. They are drawn with
  `tools/pixel-art/pixel`, which exports them to the same `resources/ability/<id>.png`.
- The frame and the background go. Background colours inside an icon stay, e.g. the eyes of Skull.

| Abilities                                         | Icon                                                                                                               |
|---------------------------------------------------|--------------------------------------------------------------------------------------------------------------------|
| Fireball, Splash, Thunder, the three punches, Bee | Cut out, with their own outline. It is closed with `#151515` where the frame cut it, e.g. at the wrist of a punch. |
| Bat, Mushroom, Skull, Heal, Mending               | Cut out, with a new `#151515` outline. The dark disc behind Bat goes too.                                          |
| Teleport                                          | Its figure is cut out with a new outline. The dashes of its trail are all `#6AB417`, with no outline.              |
| Venom Strike, Poisoned Sword                      | Cut out. The open side of the blade is closed with `#151515`, and the green specks have no outline.                |
| Sword                                             | The blade of Venom Strike with no specks, one pixel to the right, so it is centred.                                |
| Cleave                                            | Sword's icon, mirrored left to right.                                                                              |

## screen

### HudStyle

- `HudStyle` has the seven tile colours: `THEME_BLADE`, `THEME_FIRE`, `THEME_WATER`, `THEME_THUNDER`, `THEME_VENOM`,
  `THEME_HEALING` and `THEME_ARCANE`.

### AbilityIconView

- `AbilityIconView(size: Double, iconScale: Double, resourcesLoader)` is a new view: the tile, then the icon centred
  over it at a whole scale.
- `display(abilityId, theme, state = State.READY)` draws both. `Theme` is its own enum, each with its `HudStyle` colour,
  and `State` is `READY`, `COOLDOWN` or `NOT_ENOUGH_MANA`.
- The tile has the radius `HudStyle.SLOT_RADIUS`, a 1.5 px edge of its colour mixed 45% with black, a 1.5 px highlight
  along its top mixed 28% with white, and no gradient.
- In `COOLDOWN`, the tile is mixed 65% with `#4A4038` and the icon is at half its brightness, as `DARK_MATRIX` does
  today. In `NOT_ENOUGH_MANA`, the tile is mixed 75% with `#8FA3B8` and the icon is in the blues of `BLUE_MATRIX`.
- The icon is a recoloured copy of the bitmap, drawn with no smoothing and no filter. The copy is made again only when
  the ability or the state changes.
- `inset` shrinks the tile by that many points on each side and leaves the icon as it is, so the button can show its
  cream ring around the tile.

### AbilityButtonView

- It shows an `AbilityIconView` of its own size at scale 3. Its cream slot, `DARK_MATRIX`, `BLUE_MATRIX` and the filters
  go. The overlay with the turns left and the mana cost badge stay.
- `display(...)` takes the `theme`.
- `select()` draws the 3 px dark band and the cream ring under the icon, and insets the tile 2 px. `unselect()` removes
  them and the inset. Displaying a selected ability again keeps its inset.

### AbilityInfoView and CastPreviewView

- Both show an `AbilityIconView` of 40 px at scale 2, in place of the cream slot and the image. It is always `READY`, as
  the banner of the ability info already tells why an ability can't be cast.
- `AbilityInfoView.AbilityInfo` has a `theme`, and `CastPreviewView.display(...)` takes one.

### Mappers and presenters

- `AbilityInfoMapper.theme(theme: ThemeDto)` gives the `AbilityIconView.Theme`, and `abilityInfo(...)` fills it.
- `BattleUnitInfoView.Ability` has a `theme`. `BattleUnitInfoMapper.abilities(abilityAvailabilities, searchAbility)`
  looks it up. Chosen over adding it to `AbilityAvailability`, as `battleUnit` has no use for a look.
- `InventoryPresenter` takes the `AbilityApi`, which `GameScene` gives it, as it displays the battle unit info again when
  the inventory closes. `BattlefieldPresenter` already has it, and passes the theme to the cast preview too.

## Storybook

- `AbilityIconViewStories`: the new **Screen / Ability icon** component (`screen-ability-icon`), with the stories
  **Blade**, **Fire**, **Water**, **Thunder**, **Venom**, **Healing** and **Arcane** (`screen-ability-icon--blade`, ...),
  e.g. Fireball for **Fire**. Its controls are `ability` (pick) and `state` (pick).
- `StoryContext.abilityTheme(abilityId)` gives the theme of an ability from a sample, as the Storybook can't read the
  game data, like its sample draw order of the terrains. The stories that show an ability use it.
- `AbilityButtonViewStories`: the descriptions tell of a tile in the colour of the theme in place of a rounded slot, and
  of a greyed tile without mana.
- `StorySmokeTest` lists the new component and stories.

## Docs

- [Pixel art skill](../../.claude/skills/pixel-art/SKILL.md): an ability is an icon on a transparent background, with no
  frame, as the HUD draws its tile.
- [Design brief](../art/design-brief.md): the tile behind an ability icon is vector chrome, in the colour of its theme.

## Tests

- `AbilityMother.ability` takes a `theme`, random by default. `SimpleBattleAcceptanceTest`, which creates an
  `Ability.Dto` by hand, passes one.
- `AbilityTest`
  - `Create should keep the theme when the ability has one of the seven themes`
- `ResourcesAbilityLoaderTest`
  - `should load the theme of an ability`
  - `should fail with the file when the theme is unknown`
  - `should fail with the file when there is no theme`
  - The other tests keep passing, with a theme in their files.
- `HudStyleTest`
  - `HudStyle should give every theme its own colour`
- `AbilityIconViewTest`
  - `Display should draw the tile in the colour of the theme when the ability can be cast`
  - `Display should darken the tile and the icon when the ability is in cooldown`
  - `Display should grey the tile and turn the icon blue when there is not enough mana`
  - `Display should draw the icon without a filter nor smoothing when it is in any state`
  - `Display should replace the previous icon when it is displayed again`
- `AbilityButtonViewTest`
  - `Select should show the cream ring around the tile when it is selected`
  - `Unselect should fill the button with the tile when it is unselected`
  - `Display should keep the ring when a selected ability is displayed again`
  - `Select should frame the ability in a dark band around a cream ring when it is selected` expects two fills, as the
    cream slot is gone.
  - The tests of the darkened and the blue icon keep passing, with their page object reading the state of the icon in
    place of the filter.
- `AbilityInfoViewTest`
  - `AbilityInfoView should display the icon on the tile of its theme when it displays an ability`
- `CastPreviewViewTest`
  - `Display should display the icon on the tile of its theme when it is displayed`
- `AbilityInfoMapperTest`
  - `AbilityInfoMapper should give the theme of the ability`
- `BattleUnitInfoMapperTest`
  - `BattleUnitInfoMapper should give the theme of each ability`
- `InventoryPresenterTest`
  - `InventoryClosed should display the abilities with their themes when the inventory closes`
- `StoryContextTest`
  - `StoryContext should give every ability the theme of its file when it reads the game resources`
- `AssetPaletteArchitectureTest` keeps passing on the new images, as they only use FamiCube colours.
- Screenshots to approve, in English, as no text changes: the seven **Screen / Ability icon** stories, the four
  **Screen / Ability button** stories, **Screen / Battle unit info › Six abilities** and **› Ability selected**, and
  **Screen / Cast preview › One enemy**.

## Known limitations

- Heal and Mending still share one image, a dark red shape on a red tile, the weakest contrast of all.
- Sword and Cleave look like Venom Strike's blade until they get their own art.
- Venom Strike's specks and Mushroom are still green on green, told apart by their shape and outline.
- No test keeps a later icon from missing its outline.
- The prototype on the local branch `prototype/ability-icons` is the reference for the look; it isn't merged, and it
  shows Bat, Bee and Teleport in green and Cleave not mirrored.

## Changes while building

- **Displaying a selected ability again removes its ring and its inset**, instead of keeping them. `display(...)` already
  removed the ring, and has to: the six buttons are used again for the next battle unit selected, so a kept ring would
  stay on an ability of another battle unit. The test is
  `Display should fill the button with the tile again when a selected ability is displayed again`.
- **An ability that doesn't exist fails when its battle unit is displayed**, instead of showing a button with no icon, as
  it has no theme to look up. Tapping it failed already, and every ability the game data names exists. The test data of
  `BattlefieldPresenterTest`, `InventoryPresenterGiveTest` and `InventoryPresenterGiveGoldTest` had such abilities, random
  by default, and no longer does.
- **`AbilityInfoViewStories` builds its sample abilities with the `StoryContext`**, so their themes come from
  `StoryContext.abilityTheme` rather than from a second list.
