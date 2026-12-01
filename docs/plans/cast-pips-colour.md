# Plan: Cast pips, the cooldown pill and the selected ability frame readable on parchment

> **Status:** done, in c730be8b.
>
> **Summary:** Since the [parchment HUD](../adr/0024-parchment-hud-with-alegreya.md), the Cast pips of the battle unit
> info are still the yellow `#FFBB31` picked for the old dark navy panels. On the parchment panel `#F3E7C9` they have a
> contrast of 1.4:1, so the Mage's one cast nearly vanishes next to its five dark Move pips, and a spent cast, the yellow
> at 14%, can't be seen at all. The cooldown pill of the ability info shares the yellow and reads just as badly. The
> frame around the selected ability button, a 2 px dark amber `#8A5300` ring with a faint glow, disappears on the green
> Bat and the orange crown icons. Instead, the Cast pips are the destructive button's orange `#F7A440` outlined in the
> button border brown `#5A3B1E`, the cooldown pill is the same orange with no outline, and the selected ability is
> framed by a cream ring inside a solid dark brown band. All three were picked from a prototype, on before and after
> screenshots.

## Decisions

| Topic                   | Decision                                                                                                                                                                                                                                 |
|-------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Scope                   | The Cast pips in the header and in the strip of the battle unit info, the cooldown pill of the ability info, and the frame of the selected ability button. The Move pips, the mana pill and every other use of `HudStyle.SELECTION` stay as they are. |
| Cast pips               | Destructive orange `#F7A440` with a 1 px `#5A3B1E` outline, for a filled and a spent pip alike. Chosen over the plain orange, as at 1.65:1 it is hardly stronger than the yellow, while the outline is at 8.2:1 and reads like the Move pips. |
| Cooldown pill           | Plain destructive orange, tinted at 16% with its stroke at 45% as today, its ink staying `HudStyle.SELECTION`. Chosen over the outlined orange, so it keeps the style of the mana pill beside it.                                       |
| Selected ability frame  | A 2 px cream `HudStyle.PANEL_RAISED` ring inside a solid 3 px `HudStyle.BUTTON_BORDER` band, with no glow. Chosen over a destructive orange ring, weak on the orange crown, and a primary red ring, weak on the orange and red icons, as it has no hue to clash with any icon. |
| Colours                 | `BattleUnitInfoView.CAST_POINTS_COLOR` becomes `HudStyle.DESTRUCTIVE`, and a new `CAST_POINTS_OUTLINE` is `HudStyle.BUTTON_BORDER`. `AbilityInfoView.COOLDOWN_COLOR` keeps following `CAST_POINTS_COLOR`. Chosen over new `HudStyle` tokens, as no other view uses them. |
| Glossary                | No term for the pips, and no ADR: it is a colour change, easy to reverse.                                                                                                                                                                |
| Architecture            | Only `screen.adapters.presentation` and `storybook.adapters.presentation` change.                                                                                                                                                       |
| Storybook               | **Screen / Points** gains an `outlined` boolean control, on in its **Casts** story. **Screen / Points › Casts** and **Screen / Pill › Cooldown** are orange. **Screen / Ability button › Selected** says the ability is framed in a dark band. |
| Tests                   | View tests on `PointsView`, `BattleUnitInfoView` and `AbilityButtonView`. No new screenshots to approve: the prototype's are enough.                                                                                          |
| Out of scope            | Any other colour left from the dark HUD, and the outline of the Move pips, which are already dark.                                                                                                                                       |

## PointsView

- `PointsView(color, outline: RGBA? = null)` takes an optional outline. With one, a filled pip is stroked 1 px in it and
  a spent pip is stroked 1.5 px in it instead of in `color`. Without one, it draws as today. E.g.: the Mage's one cast
  is an orange pip with a dark brown edge, and once spent, a 14% orange pip with the same edge.

## BattleUnitInfoView

- `CAST_POINTS_COLOR` is `HudStyle.DESTRUCTIVE`, and the new `CAST_POINTS_OUTLINE` is `HudStyle.BUTTON_BORDER`.
- `castPointsView` and `stripCastPointsView` are `PointsView(CAST_POINTS_COLOR, CAST_POINTS_OUTLINE)`.
- `MOVEMENT_POINTS_COLOR` stays `HudStyle.TEXT`, with no outline.

## AbilityInfoView

- `COOLDOWN_COLOR` stays `BattleUnitInfoView.CAST_POINTS_COLOR`, so the cooldown pill turns orange with no other change.
  E.g.: Mending, in cooldown for 2 turns, shows its clock and 2 in dark amber on a pale orange pill.

## AbilityButtonView

- `select()` draws a solid `SELECTION_BAND`, `HudStyle.BUTTON_BORDER`, `BAND_THICKNESS` 3 px around the button, then a
  `SELECTION_RING` of `HudStyle.PANEL_RAISED`, `SELECTION_THICKNESS` 2 px, on its edge. `GLOW_THICKNESS` is renamed
  `BAND_THICKNESS`, and `GLOW_ALPHA` is removed.

## Storybook

- `PointsViewStories`: an `outlined` control (boolean, off by default) passes `BattleUnitInfoView.CAST_POINTS_OUTLINE`
  when on. The **Screen / Points › Casts** story (`screen-points--casts`) is `F7A440` with `outlined` on, and its
  description says the casts are orange, outlined in dark brown.
- `PillViewStories`: `COOLDOWN_COLOR` is `F7A440`, so **Screen / Pill › Cooldown** (`screen-pill--cooldown`) still
  takes `AbilityInfoView.COOLDOWN_INK`.
- `AbilityButtonViewStories`: **Screen / Ability button › Selected** (`screen-ability-button--selected`) reads "The
  ability tapped last, framed in a dark band." in place of "ringed in gold".

## Tests

- `PointsViewTest`
  - `Display should outline every point when it has an outline`
  - `Display should outline the spent points when it has an outline and some have been spent`
  - `Display should draw every point with its colour when points are displayed` keeps passing with no outline.
- `BattleUnitInfoViewTest`
  - `Display should display the steps in dark ink and the casts in orange outlined in brown when is displayed`
    (replaces `Display should display the steps in white and the casts in gold when is displayed`)
- `AbilityButtonViewTest`
  - `Select should frame the ability in a dark band around a cream ring when it is selected`
- `AbilityInfoViewTest`
  - `AbilityInfoView should display the mana cost and cooldown as pills when it displays an ability` keeps passing, with
    the cooldown pill in `HudStyle.DESTRUCTIVE`.

## Known limitations

- The prototype on the local branch `prototype/cast-pips-colour` is the reference for the look; it isn't merged.
- None of it is played in the real game: the screenshots are from the Storybook only.
