# Decorations are their own subdomain, with no placing rules

A decoration, such as grass tufts or flowers, lies on a tile only for its looks. The `decoration` subdomain knows which
ones lie on which tiles of a world, and depends only on `shared`. The screen is the only place where they meet the
terrain: it draws both into one picture per tile, each decoration from a sheet of 16 pieces on the dual grid of [ADR
0025](0025-terrain-transitions-drawn-by-the-screen-on-a-dual-grid.md). Nothing in the game says which terrain a
decoration belongs on, so flowers can lie on water, lava or void: what looks right is for whoever builds the world to
decide, not for the code to enforce.

## Considered Options

- **Decorated terrains**, such as a `grass-flowers` terrain: rejected as every mix of decorations on every terrain is
  one more terrain, each repeating the effects of the terrain it copies, with an outline around every patch.
- **Buildings that don't occupy their tiles**: rejected as occupying tiles is what a building does, so decorations would
  be an exception in placing, erasing and importing, and a meadow would take one table of the world file per tile.
- **A part of the battlefield**: rejected as the battlefield holds the rules of where occupants stand, which a
  decoration never changes.
- **Scattered by the screen** from the terrain and position of each tile: rejected as whoever builds the world could not
  choose where they lie.
- **A list of the terrains each decoration can lie on**: rejected as a matter of taste, not a rule of the game.

## Consequences

- Painting another terrain under a decoration leaves the decoration there.
- The world builder only refuses a world file naming a decoration the game doesn't have, or a tile outside the world.
- A decoration can never block the way or have an effect: what blocks the way is a building, and what has an effect is a
  terrain.
