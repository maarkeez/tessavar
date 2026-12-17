# Plan: Health and mana bars of one width

> **Status:** done, in 55c81c46.
>
> **Summary:** A bar takes the width its value leaves free, so its length depends on the digits after it. In the battle
> unit info, the hero's health bar, at 100/100, is 185 px, and its mana bar right below, at 30/30, is 196 px. Selecting
> a bat, at 10/10 and 0/0, makes them 197 px and 206 px. The rows of the formation differ in the same way, and so do the
> recipients of a cast preview. It is a tiny detail, but the player sees it all the time, and it makes the game feel
> unpolished. Instead, every bar of a view has the same width, as it always keeps room for a value of three digits, with
> the value at the right edge.

## Cause

`BarView.display` measures `"$maximum/$maximum"` and gives the bar the rest of the width. `PreviewBarView.display` does
the same with the value it shows, such as 30 → 18. The digits of Alegreya SC also differ in width, from 4.3 px for a 1 to
6.0 px for a 0 at 12 px, so even 30/30 and 40/40 leave bars of different widths. The Storybook hid it, as its battle unit
info and formation stories only have maximums of two digits: 30 and 20, and 20 and 10.

Widths computed from the font, in px:

| View                          | 100/100 | 30/30 | 10/10 | 0/0 | Once built |
|-------------------------------|---------|-------|-------|-----|------------|
| Battle unit info              | 185     | 196   | 197   | 206 | 182        |
| Strip of the battle unit info | 111     | 122   | 123   | 132 | 108        |
| Formation                     | 111     | 122   | 123   | 132 | 108        |

| View         | 150 → 138 | 100 → 88 | 30 → 18 | 10 → 0 | Once built |
|--------------|-----------|----------|---------|--------|------------|
| Cast preview | 206       | 209      | 216     | 221    | 201        |

## Decisions

| Topic               | Decision                                                                                                                                                                                                                                                                                                |
|---------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Scope               | The health and mana bars of the battle unit info, of its strip and of the formation, and the preview bar and mana bar of each recipient in the cast preview.                                                                                                                                            |
| Width               | In each view, every bar has one fixed width, whatever the battle unit and its values. Chosen over matching only the health and mana of one battle unit, as the bars would still jump when another one is selected and differ between the rows of the formation.                                         |
| Space for the value | As wide as `000/000` in the HUD font, or `000 → 000` in a preview bar, as 0 is its widest digit. Chosen over four digits, which would take about 12 px more from the 108 px bars of the strip and the formation, when the largest maximum today is 190 health: the viking-warrior with the iron hammer. |
| Value               | At the right edge, as today, so the maximum stays still while the remaining value changes. Chosen over right after the bar, which leaves a ragged right edge and moves the maximum when the remaining value loses a digit. A short value, such as 0/0, has a wider gap after its bar.                   |
| Limit               | A test on the game data fails when a unit with its best equipment has more than 999 health or mana, so a value never overlaps its bar unnoticed.                                                                                                                                                        |
| Architecture        | The fix is in `BarView` and `PreviewBarView`, in `shared.adapters.presentation`, so every view gets it with no change of its own. Besides them, only `storybook.adapters.presentation` changes.                                                                                                         |
| Glossary            | No change: bar, preview bar and formation already say what they are. No ADR either, as it is easy to reverse.                                                                                                                                                                                           |
| Storybook           | Stories with values of different lengths, which would have shown the problem: **Screen / Battle unit info › Long values** and **› Short values**, **Screen / Formation › Mixed party** and **Screen / Cast preview › Mixed recipients**.                                                                |
| Tests               | View tests on `BarView`, `PreviewBarView`, `BattleUnitInfoView`, `FormationView` and `RecipientPreviewView`, a test of the digits on `HudFonts`, and one on the game data. No screenshots to approve.                                                                                                   |
| Out of scope        | The blinking preview bar over a tile, which shows no value and so has a fixed width already, and the width of the digits, which differs from one to another in Alegreya SC.                                                                                                                             |

## BarView

- `WIDEST_VALUE` is `"000/000"`. `display(remaining, maximum)` measures it in place of `"$maximum/$maximum"`, so the
  track has the same width for any value. E.g.: in the battle unit info, the hero's 100/100 and 30/30 and the bat's 0/0
  all follow a track of 182 px.
- The label stays at `width - label.width`, and a bar with `showValue` off still takes the whole width.
- `HealthBarView`, `ManaBarView`, `BattleUnitInfoView` and `FormationRowView` don't change.

## PreviewBarView

- `display(remainingBefore, remainingAfter, maximum)` keeps the room of `000 → 000`: twice the width of `"000"`, plus the
  arrow and its margins, which `displayValue` already draws in 19 px. The value stays at the right edge.
- `RecipientPreviewView` doesn't change: its mana bar already takes `healthBarView.barWidth`, so both bars of every
  recipient are 201 px. E.g.: a cast that leaves the viking-warrior at 150 → 138 and a bat at 10 → 0 shows two bars
  of the same width.

## Storybook

- `BattleUnitInfoViewStories`: new `maximumHealth` (int, 1 to 999, 30 by default) and `maximumMana` (int, 0 to 999, 20 by
  default) controls, in place of the fixed maximums. `health` and `mana` go up to 999.
  - **Screen / Battle unit info › Long values** (`screen-battle-unit-info--long-values`): the hero at 100/100 and 30/30.
  - **Screen / Battle unit info › Short values** (`screen-battle-unit-info--short-values`): the bat at 10/10 and 0/0.
- `FormationViewStories`: a new `mixed` control (boolean, off by default) gives the rows the units and maximums of the
  hero (100 and 30), the viking-warrior (150 and 30), the herbalist (80 and 40), the rat (20 and 10) and the bat
  (10 and 0).
  - **Screen / Formation › Mixed party** (`screen-formation--mixed-party`): the five of them, with `mixed` on.
- `CastPreviewViewStories`: a new `mixed` control (boolean, off by default) gives the recipients healths of 150 → 138,
  30 → 18 and 10 → 0, over and over, in place of `recipientHealthAfter`.
  - **Screen / Cast preview › Mixed recipients** (`screen-cast-preview--mixed-recipients`): three recipients, with
    `mixed` on, the last one KO.
- `StorySmokeTest` lists the four new stories.

## Tests

- `BarViewTest`
  - `Display should draw the bar with the same width when the value has one, two or three digits`
  - `Display should keep the value at the right edge when it is shorter than the room it has`
  - `Display should fill the whole width when it shows no value`
- `PreviewBarViewTest`
  - `Display should draw the bar with the same width when the values have one, two or three digits`
- `HudFontsTest`
  - `Title should have no digit wider than 0 when it is loaded`
- `BattleUnitInfoViewTest`
  - `Display should draw the health and mana bars with the same width when their maximums have different digits`, in the header and in
    the strip
  - `Display should keep the width of the bars when another battle unit is displayed`
- `FormationViewTest`
  - `Display should draw the bars of every row with the same width when the party members have different maximums`
- `RecipientPreviewViewTest`
  - `Display should draw the health and mana bars with the same width when the recipients have different health`
- `BattleUnitInfoResourcesTest`
  - `Every unit should have at most 999 health and mana when it wears its best equipment`: the base maximum of each unit
    in `resources/unit`, plus the highest bonus of a lootable item in each equipment zone. Its clue says to lower them or to
    make more room in `BarView`.

## Known limitations

- A value of four digits would overlap its bar. No unit can reach one today, and the test on the game data warns before
  one does.
- The widths in this plan are computed from the font, not measured on the screen.

## Changes while building

- **The controls of two stories.** The Controls panel of the Storybook holds 9 rows, and the battle unit info and the cast
  preview already had 9, so neither got a control of its own:
  - `BattleUnitInfoViewStories` has no `maximumHealth` nor `maximumMana`. Its `health` and `mana` are picks of the
    remaining value out of its maximum, e.g.: `8/30`, `100/100` or `0/0`. A link shared with `health:8` shows the value of
    its story instead.
  - `CastPreviewViewStories` has no `mixed` control. Its `recipient` pick has a `mixed` option.
- **The recipients of Mixed recipients** are the viking-warrior at 150 → 138, the rat at 20 → 8 and the bat at 10 → 0, as
  no unit has 30 health.
- **`HudFontsTest`** reads the width of the digits from the glyphs of the font, as a view test may not import a view.
