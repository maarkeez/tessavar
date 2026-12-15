# Plan: Item info, a card that tells what an item does

> **Status:** built on `main`, the screenshots of M1, M2 and M3 still to be approved.
>
> **Summary:** Today, tapping an item in the inventory or the shop only tells its name and its gold. E.g.: the Health
> Potion and the Health Elixir share the same picture, and nothing says that one heals 10 HP and the other 30. Consume is
> faded for a Fire Punch Essence the Mage can't learn from, with no reason, and the reward of a quest is a row of
> pictures with no name. Instead, an **item info** card tells what the item does, under the storage spaces of the
> inventory and the shop, and over the current task in the quest detail. The look was picked from a prototype of three.
> It builds on [vector chrome around pixel art](../adr/0007-vector-hud-chrome-around-pixel-art.md) and
> [the parchment HUD](../adr/0024-parchment-hud-with-alegreya.md), which don't change.

## Decisions

| Topic          | Decision                                                                                                                                                                                                                                                                                                                                                                      |
|----------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Scope          | The inventory, the shop when buying and selling, the choice when the inventory is full, and the reward in the quest detail.                                                                                                                                                                                                                                                   |
| Look           | A card built like the ability info and the effect info. Chosen over one sentence under the name, which has no room to explain an essence, and over a list in two columns telling every item, as the cooking panel does, which shrinks the pictures and cuts long effects.                                                                                                     |
| Content        | The picture, the name, the gold, the type and one sentence per effect. E.g.: "Hammer", "25 G", "Weapon", "+20 maximum health while equipped."                                                                                                                                                                                                                                 |
| Type           | Consumable, Ingredient, or the equipment zone of an equippable, as "Weapon" tells more than "Equippable". It is at the right end of the line under the name, below the gold. Chosen over next to the name, as on the prototype, where three Spanish names don't fit.                                                                                                          |
| Ingredients    | The type alone, with no sentence. Chosen over "Used to cook Rat Stew.", so the card doesn't reveal the recipes.                                                                                                                                                                                                                                                               |
| Gold           | The sell price in the inventory and when selling, the price when buying, and none on a reward, so it isn't mixed up with the gold of the reward.                                                                                                                                                                                                                              |
| Essences       | "Teaches Fire Punch." and a raised row with the ability's icon, name, mana cost, cooldown and where it is cast. Tapping the row opens the ability info in place of the storage spaces and the card, until it is tapped. The buttons stay. Chosen over the ability's effects on the card, which don't fit, and over a summary written by hand, which can drift from the rules. |
| Can't learn    | A banner in the inventory and the shop: "Mage already knows Fire Punch." or "Mage already knows 6 abilities." The first wins when both hold. In the shop it only warns: the essence can still be bought, e.g. to give it away.                                                                                                                                                |
| Inventory full | The card tells the found item first, then the stored item tapped, next to the question to discard it. Back tells the found item again.                                                                                                                                                                                                                                        |
| Reward         | Tapping an item of the reward opens its card right above the row, over the current task, and frames the item. Tapping the item or the card again closes it. No banner, as the reward isn't of one party member.                                                                                                                                                               |
| Enemy turn     | As today: an item can't be tapped in a battle while it isn't the player's turn.                                                                                                                                                                                                                                                                                               |
| Glossary       | Done in 16e0623f: **Item info** added to Screen, and **Refusal** covers consuming too. No ADR, as nothing here is hard to reverse.                                                                                                                                                                                                                                            |
| Architecture   | The reason comes from the rules: `battleUnit` tells why an ability can't be learned, `party` and `inventory` pass it on. The card and its mapper live in `screen.adapters.presentation`. No new dependency between the subdomains below `screen`.                                                                                                                             |
| Storybook      | A new **Screen / Item info** component, and new stories of the inventory, the shop and the quest detail.                                                                                                                                                                                                                                                                      |
| Tests          | Unit tests of the rules and the mapper, a test that maps every item of the game resources, and view and presenter tests.                                                                                                                                                                                                                                                      |
| Out of scope   | The quest announcement, the cooking panel, the world builder, the dropped items on the battlefield, and new pictures.                                                                                                                                                                                                                                                         |
| Delivery       | 3 milestones, each green on CI, with its screenshots approved. See [Milestones](#milestones).                                                                                                                                                                                                                                                                                 |

What the card tells, in the inventory of a Mage who already knows Fire Punch:

| Item               | Type       | Gold | Sentences                                                           | Taught ability                  | Banner                         |
|--------------------|------------|------|---------------------------------------------------------------------|---------------------------------|--------------------------------|
| Health Elixir      | Consumable | 12 G | Heals 30 HP.                                                        |                                 |                                |
| Mana Potion        | Consumable | 5 G  | Restores 10 mana.                                                   |                                 |                                |
| Hammer             | Weapon     | 25 G | +20 maximum health while equipped. +20 maximum mana while equipped. |                                 |                                |
| Rat Meat           | Ingredient | 1 G  |                                                                     |                                 |                                |
| Teleport Essence   | Consumable | 50 G | Teaches Teleport.                                                   | Teleport, 5 mana, cooldown 1    |                                |
| Fire Punch Essence | Consumable | 10 G | Teaches Fire Punch.                                                 | Fire Punch, 10 mana, cooldown 1 | Mage already knows Fire Punch. |

## Milestones

Each milestone is a few commits straight on `main`, green on CI.

| #  | Milestone    | Done when                                                                                                                              | Status | Done in  |
|----|--------------|----------------------------------------------------------------------------------------------------------------------------------------|--------|----------|
| M1 | Inventory    | Tapping an item in the inventory, or finding one with the inventory full, shows its card, with the reason an ability can't be learned. | ✅      | 9b129507 |
| M2 | Shop         | Tapping an item in the shop shows its card, with its price or its sell price.                                                          | ✅      | 45a3fec7 |
| M3 | Quest reward | Tapping an item of the reward in the quest detail shows its card.                                                                      | ✅      | 7796164e |

### M1 commits

1. Tell why a battle unit can't learn an ability, and so why an item can't be consumed, in place of a yes or no.
2. Add `ItemInfoView`, `ItemInfoMapper`, the messages and the **Screen / Item info** stories.
3. Show the card in the inventory and when it is full, and take the name and the sell price off the item buttons.

### M2 commits

1. Show the card in the shop, in place of the line with the name and the price.

### M3 commits

1. Show the card of a tapped item of the reward in the quest detail.

## Reference

### battleUnit

- `BattleUnit.learnRefusal(abilityId): LearnRefusalDto?` replaces `canLearnAbility`. It gives `ABILITY_KNOWN`, else
  `MAXIMUM_ABILITIES`, else null.
- `SearchLearnRefusal` replaces `CanLearnAbility`, and gives `NO_BATTLE_UNIT` when the battle unit doesn't exist.

### party

- `SearchMemberLearnRefusal` replaces `CanMemberLearnAbility`. It gives `Party.Dto.LearnRefusalDto`:
  `NOT_A_PARTY_MEMBER`, `ABILITY_KNOWN` or `MAXIMUM_ABILITIES`.

### inventory

- `Inventory.Dto.ConsumeRefusalDto` is `NOT_CONSUMABLE`, `NOT_A_PARTY_MEMBER`, `ABILITY_KNOWN`, `MAXIMUM_ABILITIES` or
  `NOT_STORED`.
- `ConsumptionRule.refusal(battleUnitId, consumable)` gives the first refusal among the effects of the consumable.
  `requireConsumable` still throws `AbilityCanNotBeLearned` when there is one.
- `SearchConsumeRefusal` replaces `CanConsumeItem`. It looks at `NOT_STORED` last, so the shop gets `ABILITY_KNOWN` for an
  essence the buyer doesn't have yet. An essence the buyer could learn gives `NOT_STORED`, which shows no banner.

### ItemInfoView

- `ItemInfoView(panelWidth, resourcesLoader, messages)` is a new view. `display(itemInfo)` draws it and `hide()` hides it.
- `ItemInfo` is the `lootableItemId`, the `type`, the `gold` (null on a reward), the `sentences`, the `taughtAbility`
  (an `AbilityInfoView.AbilityInfo`, or null) and the `reason` (or null).
- `Type` is `CONSUMABLE`, `INGREDIENT`, `HEAD`, `BODY`, `ARMS`, `LEGS` or `WEAPON`. `Sentence` is `Heal`, `RestoreMana`,
  `LearnAbility`, `IncreaseMaximumHealth` or `IncreaseMaximumMana`. `Reason` is `AbilityKnown` or `MaximumAbilitiesKnown`.
- It is a `HudStyle.PANEL` 366 px wide: the picture at scale 2 in a 40 px slot, the name in `BODY`, the gold as a
  `PillView` with the `GOLD` glyph, and the sentences in `CAPTION` with their numbers in `HudStyle.SELECTION`.
- The banner is 24 px high, in `HudStyle.SELECTION`, as the cooldown one of the ability info.
- The row of the taught ability is 36 px high on `HudStyle.PANEL_RAISED`, so it looks like it can be tapped, with an
  `AbilityIconView` at scale 1.
- The tallest card, an essence with a banner, is 130 px high.
- `setOnTapped` and `setOnTaughtAbilityTapped` tell the view that holds it. `AbilityInfoView` gains a `setOnTapped`, as
  `EffectInfoView` has.

### ItemInfoMapper

- `itemInfo(lootableItem, gold, reason, searchEffect, searchAbility, searchUnit)` gives the `ItemInfo`, with the taught
  ability from `AbilityInfoMapper.abilityInfo`.
- It fails naming the item when an effect has no sentence, as `AbilityInfoMapper` does.

### Inventory and full inventory

- `InventoryView` draws its two rows of storage spaces 6 px apart, as the shop does, instead of 16, so the tallest card
  ends at 300, the height of the HUD. The card is at y 170.
- `InventoryView.displayItemInfo(itemInfo)` and `hideItemInfo()` show and hide it. Tapping the taught ability hides the
  storage spaces and the card, and shows the `AbilityInfoView` under the title line. Selecting, displaying again or hiding
  closes it.
- `InventoryPresenter` takes the `UnitApi`, and shows the card in `selectItem`, `displayFoundItem` and `askToDiscardFor`.
  It stays while the player answers the question to discard or picks who to give the item to.
- `ItemButtonsView` and `CallToActionView.displayItemButtons` lose the name and the sell price, so the buttons start where
  Finish turn does. `InventoryFullView` doesn't change.

### Shop

- `ShopView` lays out as the inventory does: the buyer at y 0, the storage spaces at y 42, and the card, or the hint, at
  y 170. `displayItem(itemInfo)` replaces `displayItem(itemName, itemPrice)`. The hint, e.g. "Tap an item to buy", stays
  when nothing is selected.
- `ShopPresenter` takes the `EffectApi`, the `AbilityApi` and the `UnitApi`. After a purchase, the item stays selected and
  its card is read again.

### Quest detail

- `QuestInfo.RewardItem` gains its `itemInfo`, and `QuestMapper` fills it. `QuestPresenter` takes the `LootableItemApi`,
  the `EffectApi`, the `AbilityApi` and the `UnitApi`.
- `QuestDetailView` shows the card with its bottom 8 px above the reward row. The tapped item gets a frame in
  `HudStyle.SELECTION`. The slots stay 28 px wide, and the area to tap is 40 px high.
- Tapping the taught ability shows the ability info over the quest. Back and Abandon work as today.
- The quest announcement uses the same row, and its items can't be tapped.

### Messages

| Message                                      | English                                 | Spanish                               |
|----------------------------------------------|-----------------------------------------|---------------------------------------|
| `ui.itemInfo.restoreMana`                    | Restores {mana} mana.                   | Restaura {mana} de maná.              |
| `ui.itemInfo.learnAbility`                   | Teaches {ability}.                      | Enseña {ability}.                     |
| `ui.itemInfo.abilityKnown`                   | {name} already knows {ability}.         | {name} ya conoce {ability}.           |
| `ui.itemInfo.maximumAbilitiesKnown` (plural) | {name} already knows {count} abilities. | {name} ya conoce {count} habilidades. |
| `ui.itemInfo.type.consumable`                | Consumable                              | Consumible                            |
| `ui.itemInfo.type.ingredient`                | Ingredient                              | Ingrediente                           |
| `ui.itemInfo.type.head`                      | Head                                    | Cabeza                                |
| `ui.itemInfo.type.body`                      | Body                                    | Cuerpo                                |
| `ui.itemInfo.type.arms`                      | Arms                                    | Brazos                                |
| `ui.itemInfo.type.legs`                      | Legs                                    | Piernas                               |
| `ui.itemInfo.type.weapon`                    | Weapon                                  | Arma                                  |

"Heals {heal} HP." (`ui.cooking.heals`) and the two sentences of an equipped effect (`ui.effectInfo.increaseMaximumHealth`
and `ui.effectInfo.increaseMaximumMana`) are reused.

### Storybook

- `ItemInfoViewStories`: the new **Screen / Item info** component (`screen-item-info`), with the stories **Heal**,
  **Restore mana**, **Weapon**, **Ingredient**, **Essence**, **Ability known**, **Maximum abilities known**, **Reward**
  and **Long name**. Its controls are `item` (pick), `gold` (int) and `reason` (enum).
- `StoryContext.itemInfo(lootableItemId)` gives a sample, as the Storybook can't read the game data.
- `InventoryViewStories`: **Selected** shows a card, and the new **Ability info** (`screen-inventory--ability-info`) the
  ability info opened from an essence.
- `ShopViewStories`: the stories with an item selected show its card, and the new **Buy, ability known**
  (`screen-shop--buy-ability-known`) shows the banner.
- `QuestDetailViewStories`: the new **Reward item tapped** (`screen-quest-detail--reward-item-tapped`).
- `ItemButtonsViewStories` and `CallToActionViewStories` lose what they no longer show.
- `StorySmokeTest` lists the new component and stories.

### Tests

- `BattleUnitTest`
  - `LearnRefusal should be null when the battle unit does not know the ability and knows fewer than its maximum`
  - `LearnRefusal should be the ability known when the battle unit already knows the ability, even at its maximum`
  - `LearnRefusal should be the maximum abilities when the battle unit knows its maximum`
- `SearchLearnRefusalTest`, `SearchMemberLearnRefusalTest` and `SearchConsumeRefusalTest` replace `CanLearnAbilityTest`,
  `CanMemberLearnAbilityTest` and `CanConsumeItemTest`, case by case, with the refusal expected in each. New:
  - `SearchConsumeRefusal should be the ability known when the item is not stored and teaches a known ability`
- `ItemInfoMapperTest`
  - `ItemInfoMapper should give the heal when the consumable heals`
  - `ItemInfoMapper should give one sentence per effect when the equippable has several`
  - `ItemInfoMapper should give the equipment zone as the type when the item is an equippable`
  - `ItemInfoMapper should give no sentence when the item is an ingredient`
  - `ItemInfoMapper should give the taught ability when the consumable teaches one`
  - `ItemInfoMapper should fail naming the item when an effect has no sentence`
- `ItemInfoResourcesTest`
  - `ItemInfoMapper should map every item when it reads the game resources`
- `ItemInfoViewTest`
  - `Display should display the name, the type, the gold and the sentences when it is displayed`
  - `Display should display no gold when there is none`
  - `Display should display the reason when the ability can not be learned`
  - `Display should display the cost and the targeting of the taught ability when there is one`
  - `Display should be at most 130 px high when an essence has a reason`
  - `Display should keep the name clear of the gold when the name is the longest, in English and in Spanish`
  - `Click should tell the taught ability, and not the card, when its row is tapped`
- `InventoryViewTest`
  - `DisplayItemInfo should display the card under the storage spaces, within the HUD, when it is displayed`
  - `TaughtAbilityClick should display the ability info in place of the storage spaces, and a tap on it bring them back`
- `InventoryPresenterTest`
  - `SelectItem should display the item info with its sell price when an item is tapped`
  - `SelectItem should display why the ability can not be learned when the battle unit already knows it`
  - `CancelItem should hide the item info when cancel is clicked`
  - `InventoryFull should display the info of the found item, then of the tapped one, and the found one again on back`
- `ShopViewTest`
  - `DisplayItem should display the item info in place of the hint, and DisplayHint the hint` (replaces
    `DisplayItem should display the item's name and price, and DisplayHint the hint`)
- `ShopPresenterTest`
  - `ShopStorageSpaceSelected should display the item info with its price when buying, and its sell price when selling`
  - `ShopStorageSpaceSelected should display why the buyer can not learn the ability, with Buy enabled`
- `QuestDetailViewTest`
  - `RewardItemClick should display the item info above the reward and frame the item when an item is tapped`
  - `RewardItemClick should close the item info when the item or the card is tapped again`
- `QuestMapperTest`
  - `questInfo should give the item info of each item, with no gold, when the reward has items`
- Screenshots to approve, in English and in Spanish: the stories of each milestone.

## Known limitations

- Nine items share four pictures: the three hammers, the two health items, the two mana items, and the Bee and Teleport
  essences. The card tells them apart only once tapped. New pictures are a follow-up.
- The items of a reward are 28 px wide and 5 px apart, small for a thumb.
- A new item whose effect has no sentence fails `ItemInfoResourcesTest`, so it needs its sentence first.
- The prototype on the local branch `prototype/item-info` is the reference for the look. It isn't merged, its types are
  next to the names, and its sentences for the essences are made up.

## Changes while building

- The row of the taught ability is 40 px high instead of 36, as the text of its targeting touched its bottom edge. The
  banner is 22 px high instead of 24, and the spacing between them 4 px, so the tallest card is still 130 px.
- The split of a sentence in words, with its numbers in `HudStyle.SELECTION`, and the text of a targeting are now shared
  by the item info, the ability info and the effect info (`SentenceWords.kt`, `Messages.targeting`), instead of a third
  copy of each.
- `ItemInfoMapper.reason` maps the refusal to the reason, so the inventory and the shop tell it the same way.
- `ui.itemInfo.maximumAbilitiesKnown` also has its singular, "{name} already knows {count} ability.", as the catalogs need
  both forms.
- `TaughtAbilityToggle` shows the ability info in place of the card and the views it covers, and brings them back, so the
  inventory, the shop and the quest detail do it the same way.
- In the quest detail, the current task and the tasks done are hidden while a card is open, instead of staying behind it,
  as a short card left a strip of the task's panel above it. The card is 354 px wide, as the rest of the panel's content,
  and the ability info of an essence takes the place of the card, right above the reward.
- `QuestInfo.RewardItem.itemInfo` is null when the item doesn't exist, and tapping it does nothing, so a wrong reward can't
  break the tracker of the quests.
