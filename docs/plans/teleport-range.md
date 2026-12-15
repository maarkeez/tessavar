# Plan: A range for Teleport

> **Status:** built on `main` in bff93fb3, the screenshots of the Teleport story still to be approved.
>
> **Summary:** Today Teleport can be cast on a vacant tile adjacent to any other battle unit in the world, in the battle
> or not. Below half health, the Goat Wizard's Sword is worth no more than the minimum utility gain against a hero with
> all its health, so the CPU battle brain falls back to Teleport, on a random tile. E.g.: the goat, fought in its lair in
> the south, lands next to a bat on the other side of the world, leaves the battle and recovers, so it can hardly be
> defeated. Instead, Teleport has a range of 4: it still lands next to another battle unit, but at most 4 tiles apart
> from its caster, for the party and the CPU alike. It builds on
> [the utility AI of the CPU](../adr/0012-greedy-utility-ai-for-cpu-battle-units.md), which doesn't change.

## Decisions

| Topic              | Decision                                                                                                                                                                                                                                                                                                         |
|--------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Scope              | The range of an ability, set to 4 for Teleport, where it can be cast, and the text of the ability info. It binds the party and the CPU alike, as an ability is defined once and shared by every battle unit that knows it. Chosen over holding back only the CPU.                                                |
| Limit              | The targeted tile is at most the range away from the caster **and** still adjacent to another battle unit, ally or enemy. Chosen over the range alone, a stronger escape that can land in the open, and over only the battle units in the battle, as the goat could still cross a spread-out battle in one cast. |
| Number             | 4. In a simulation of the goat at home with the hero beside it, none of the 12 landing tiles is out of reach, and the hero, with 3 steps, can hit it again from 11 of them. With 5, 1 of 16 is out of reach; today, 36 of 53 are.                                                                                |
| Counting           | In tiles apart: rows plus columns, whatever stands between. Chosen over the walking distance, as a teleport goes to a tile without walking there, so it still crosses trees, water and battle units.                                                                                                             |
| Leaving the battle | A teleport is a retreat the party can chase. No rule forbids landing out of reach, so a battle may still break off now and then. Chosen over a strict rule, which players would have to be told about.                                                                                                           |
| Which abilities    | The range is required for the targeting `VACANT_TILE_ADJACENT_TO_ANOTHER_BATTLE_UNIT` and not allowed for the others, as they are cast on the caster or next to it. Chosen over an optional range, so no ability reaches the whole world by mistake again.                                                       |
| CPU                | The CPU battle brain keeps casting Teleport at random when nothing else is worth it, now only within the range. Chosen over weighing the landing tile as it weighs a walk, to change one thing and play it first.                                                                                                |
| Balance            | The mana cost (5), the cooldown (1) and the price of the teleport essence (100 G) stay, to be tuned after playing.                                                                                                                                                                                               |
| Player text        | "An empty tile next to another unit, up to 4 tiles away", with the number from the ability. The battlefield highlights only the tiles in range with no change, as it already shows what `WhereCanCast` returns.                                                                                                  |
| Glossary           | Done in 27516b50: **Range** added to Ability, **Tiles apart** moved to Battlefield. No ADR: a number in a data file is easy to change.                                                                                                                                                                           |
| Architecture       | The range and its rules live in `ability.domain`, the tiles apart in `battlefield.usecases.queries`, and the limit in `battleUnit.usecases.queries`. No new dependency between subdomains.                                                                                                                       |
| Storybook          | A new **Screen / Ability info › Teleport** story.                                                                                                                                                                                                                                                                |
| Tests              | Unit tests of the domain, the queries and the loader, and view tests of the text. A screenshot of the new story, in English and in Spanish, is approved at the end.                                                                                                                                              |
| Out of scope       | How the CPU chooses a teleport, ranged attacks, and any other change to the goat.                                                                                                                                                                                                                                |

## ability

- `Ability` has a `range: Range?`, a value class from 1 to 99, and `Ability.Dto` a `range: Int?`.
- `Ability.create(dto)` fails with a new `AbilityError`: `AbilityRangeBelowMinimum` and `AbilityRangeAboveLimit` out of
  1 to 99, `AbilityRangeMissing` when the targeting is `VACANT_TILE_ADJACENT_TO_ANOTHER_BATTLE_UNIT` with no range, and
  `AbilityRangeNotAllowed` when any other targeting has one. They are checked in the domain, not in `AbilityCreation` as
  the summon duration, as they need no effect.
- `ResourcesAbilityLoader.AbilityDefinition` reads an optional `range`.
- `resources/ability/teleport.toml` has `range = 4`. No other ability changes.

## battlefield

- `SearchTilesApart(fromRow, fromColumn, toRow, toColumn)` is a new query that returns the rows plus the columns between
  two tiles, whatever stands between them. E.g.: from (44, 12) to (43, 10) are 3 tiles apart. It is a query, as a `Dto`
  can't declare methods, and it sits beside `SearchWalkingDistance`.
- `BattlefieldApi` creates it and gives it to the other subdomains.

## battleUnit

- `WhereCanCast` takes `SearchTilesApart`. For `VACANT_TILE_ADJACENT_TO_ANOTHER_BATTLE_UNIT`, it keeps only the tiles at
  most the ability's range apart from the caster. E.g.: the goat at (44, 12) can land on (43, 11), next to the rat at
  (43, 10), but not next to the bat at (4, 13).
- `CastAbility`, the highlighted tiles and `WhatShouldCast` follow with no change, as they all take the tiles from
  `WhereCanCast`.
- With no such tile in range, Teleport has nowhere to be cast, like Sword with no adjacent enemy.

## cpuBattleBrain

- `WhereShouldWalk` takes `SearchTilesApart` in place of its private `tilesApart`, and `WhatShouldCast` in place of the
  sum in `summonUtility`. What the CPU decides doesn't change.

## screen

- `AbilityInfoView.AbilityInfo` has a `range: Int? = null`, which `AbilityInfoMapper` fills from the ability.
- `AbilityInfoView` shows the range in the targeting line. It stays on one line: at 12 px it takes 254 px in English and
  278 px in Spanish, of the 302 px it has.
- `UiMessage.ABILITY_INFO_TARGETING_VACANT_TILE_ADJACENT_TO_ANOTHER_BATTLE_UNIT` becomes plural, with the same key:

| Language | One                                                              | Other                                                             |
|----------|------------------------------------------------------------------|-------------------------------------------------------------------|
| English  | An empty tile next to another unit, up to {range} tile away      | An empty tile next to another unit, up to {range} tiles away      |
| Spanish  | Una casilla vacía junto a otra unidad, a {range} casilla o menos | Una casilla vacía junto a otra unidad, a {range} casillas o menos |

- `messages.pot` and `es.po` have both forms, and their comment explains `{range}`.

## Storybook

- `AbilityInfoViewStories`: `teleport` has `range = 4`, and the new **Screen / Ability info › Teleport** story
  (`screen-ability-info--teleport`) shows it: "A tile next to another unit, with how far it can be."
- `StorySmokeTest` lists the new story.

## Tests

- `AbilityMother.ability` takes a `range`, by default 4 for `VACANT_TILE_ADJACENT_TO_ANOTHER_BATTLE_UNIT` and none for
  the others, so the tests with a random targeting keep passing. `SimpleBattleAcceptanceTest`, which creates an
  `Ability.Dto` by hand, passes `range = null`.
- `AbilityTest`
  - `Create should create ability when the range is at the minimum`
  - `Create should create ability when the range is at the limit`
  - `Create should fail when the range is below the minimum`
  - `Create should fail when the range is above the limit`
  - `Create should fail when the targeting needs a range and there is none`
  - `Create should fail when there is a range and the targeting does not allow it`
- `ResourcesAbilityLoaderTest`
  - `should load the range of an ability cast next to another battle unit`
- `SearchTilesApartTest`
  - `should return the rows plus the columns between two tiles`
  - `should return zero when both tiles are the same`
- `WhereCanCastTest`
  - `should return only the vacant tiles within the range when the ability targets vacant tiles adjacent to other battle units`
  - `should return a tile exactly at the range when the ability targets vacant tiles adjacent to other battle units`
  - `should return empty list when every other battle unit is out of range`
  - `should return vacant tiles adjacent to other battle units when the ability targets vacant adjacent tiles` keeps
    passing.
- `WhatShouldCastTest`
  - `should not teleport when no tile is within the range`
- `WhereShouldWalkTest` and the summons of `WhatShouldCastTest` keep passing, with the query in place of the private sum.
- `AbilityInfoMapperTest`
  - `AbilityInfoMapper should give the range when the ability has one`
- `AbilityInfoViewTest`
  - `AbilityInfoView should tell how far the tile can be when the ability has a range`
  - `AbilityInfoView should keep the range inside the card when the language is Spanish`

## Known limitations

- The goat can still walk its 2 steps after landing, so it may end further away than the simulation counts.
- A teleport over trees may land where walking takes more than the CPU's reach of 5, so the goat may still leave the
  battle now and then.
- Below half health, the goat may still teleport at random instead of using Sword. If the fight still feels wrong once
  played, weighing the landing tile as a walk is the first thing to try, then a longer cooldown.
- The party's Teleport gets weaker for the same 100 G.
