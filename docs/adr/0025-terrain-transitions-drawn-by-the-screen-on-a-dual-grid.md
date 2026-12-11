# Terrain transitions are drawn by the screen on a dual grid

The battlefield knows only the terrain of each tile, and a tile is occupiable when its terrain can be occupied. The
screen draws terrain pieces on a second grid, shifted half a tile. The terrains of the four tiles that meet under a
terrain piece pick it, so every terrain transition falls between tiles. Each terrain has one sheet of 16 terrain pieces
and a draw order. Where terrains meet, the one with the higher draw order draws its border over the others. This
reverses devlog 008, which put Wang indices into the battlefield. A Wang index points into a picture, and it made
occupancy depend on the shape of a border. Terrain pairs end too: any terrain can be next to any other, as no pair needs
its own art.

## Considered Options

- **Wang tiles per pair, as before**: the art grew with every pair of terrains, and borders ignored diagonals. A tile
  drew a border to one neighbour terrain only.
- **Quarter tiles**: each tile drawn as four 16x16 quarters. Rejected as the border stays inside the tile, which brings
  back the question of whether a tile half drawn as shore can be occupied.
- **Hand-placed metatiles**, as the overworld of A Link to the Past: a piece id per tile in the world file. Rejected for
  longer world files, which community authors edit by hand and on a phone. The SNES needed metatiles for memory, not
  for design.
- **Placed terrain features**, as its dungeons: lakes and rivers as shapes. Rejected as every new shape is code, not
  content.
- **Pair-specific borders** over the terrain's own sheet: left out until a pair needs one.
