---
date: 30th November 2026
commit:
---

# 026 — Cooking Bat Wings at a Campfire

## Hook

The hero walks out of a fight with three bats at 40/100 health.

Unless a potion happened to drop, there's one way to heal while exploring: walk all the way back to the Tessavar
alchemist and pay 25 gold for a health elixir.

> What did I get from those bats, anyway?

Nothing useful, most of the time. And nothing in the game was ever made from anything else.

**I wanted the bats you just fought to become the dinner that keeps you going.**

## Context

[Loot](012-add-loot-mechanic.md) gave enemies something to drop, and [the economy](015-game-economy.md) gave items a
price. But a defeated bat or rat only dropped potions or a hammer.

Cooking ties those together:

- Bats drop **bat wings** and rats drop **rat meat**, two ingredients.
- A party member cooks a **dish** from them by following a **recipe**.
- It happens while exploring, with the leader next to a **campfire**.

Two recipes ship, with placeholder art and numbers:

```text
2 bat wings  →  Bat Wing Skewer, heals 20
2 rat meat   →  Rat Stew, heals 50
```

I split it in two. First the rules, with no way to cook except from the tests. Then the screen: a panel to cook from,
and a campfire the player can actually reach.

No cooking in battles. The CPU never cooks. And every recipe is known from the start.

## Main Story — Rules First, Then a Way In You Can Feel

### Keeping the inventory ignorant

The tempting place for cooking is the inventory. That's where the ingredients are.

But a recipe needs a campfire, and a campfire is a building on the battlefield. Cooking in the inventory would make it
depend on buildings and hold the campfire rule. After [untangling the cycles](016-architecture-redesign.md), I didn't
want to tie them back up.

So cooking lives in its own `recipe` subdomain, and only the screen and the world depend on it. It changes an inventory
through one generic request:

> Replace these stored items with those.

Use up two bat wings, store one skewer. It's all-or-nothing: if an item isn't there, or the result wouldn't fit, nothing
changes. **The inventory never learns the word "cook".** An architecture test keeps it that way.

The words mattered too. I picked recipe, dish and cook over craft and crafting material, because the mechanic only makes
food.

A few more decisions fell out of the rules:

- **Ingredients** are a third loot type. They're stored, given, sold and dropped like any item, but never consumed or
  equipped.
- **Any party member** cooks from its own inventory, while the leader stands next to the campfire. Give already moves
  items between them.
- **Every recipe is known from the start.** Learned recipes would need to be saved, and every old save would break.

One surprise: a world could only hold one building of each kind. Every building's id was its definition. So every placed
building got its own id, like `fortress-1`, and the world files went to version 2.

### Three ways in, judged on video

With the rules done, only the tests could cook. The hero could loot two wings and do nothing with them.

The cooking panel itself was clear: every recipe, each ingredient with have/need, `1/2` in red when missing. One dish
per tap of Cook, and the cook blinks.

How to open it was not. Three candidates:

- **A** next to the campfire.
- **Cook** as the primary button of a stored ingredient.
- **A pot button** on the inventory's title line.

Screenshots don't show a press, a blink or a walk to the campfire. So I taught the [Storybook](017-storybook.md)
screenshot script to record video. Chrome encodes its own screencast, so no ffmpeg was needed, and an `.mp4` version
plays on an iPhone.

I watched all three, recorded on a portrait phone screen. **A next to the campfire won.** It's where the player already
is, and it reads like talking to an npc. If an npc stands next to the leader, A still means talk.

Then a campfire went into the middle of the meadow nest in Tessavar, where the bats wander. You cook the wings right
where they drop.

The tradeoff: time keeps running while the panel is open, as in the inventory. A battle that starts closes it. Stopping
time would have needed a new party mode.

What's unfinished: the art is placeholder, the numbers aren't tuned, and the cooking panel's screenshots and the videos
of the way in still wait for my approval.

## Key Takeaways

- **Build the rules before the screen.** Cooking worked in tests first, so the panel only had to show it.
- **Teach a subdomain a generic verb, not your feature.** "Replace stored items" serves cooking without the inventory
  knowing about it.
- **Judge motion on video.** A screenshot can't show how a way in feels.
- **Reuse the buttons the player already knows.** A next to a campfire beat a new button.
- **Put the reward where the fight is.** A campfire in the bats' nest closes the loop.

## What's Next

Cooking works end to end, but it still looks like a placeholder. Next come the real art for the dishes, the ingredients
and the campfire, and a gameplay pass on the numbers: how often wings drop, how much a skewer heals, and where campfires
stand.

**A new mechanic feels real only once the player can find it, try it and see it work, all in one place.**
