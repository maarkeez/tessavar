#!/usr/bin/env python3
"""Helps to draw a terrain, or decorations on it, in the style of A Link to the Past. See SKILL.md.

Run from the repository root, with Pillow installed (python3 -m pip install pillow):

  # The numbered index of the reference sheet, docs/art/alttp-terrain-reference-index.png
  python3 -I .claude/skills/draw-terrain/terrain_sheet.py index

  # The marks of terrain piece 15, the full terrain, put in pieces 1 to 14 too, as a script for 'pixel apply'
  python3 -I .claude/skills/draw-terrain/terrain_sheet.py marks art/terrain/<id>.aseprite --layer marks \
      | tools/pixel-art/pixel apply art/terrain/<id>.aseprite --quiet

  # The same for a decoration, which has no base nor border: they are read from a terrain
  python3 -I .claude/skills/draw-terrain/terrain_sheet.py marks art/decoration/grass-tufts.aseprite --layer tufts \
      --ground art/terrain/grass.aseprite | tools/pixel-art/pixel apply art/decoration/grass-tufts.aseprite --quiet

  # A review sheet: the tile enlarged, then fields of it at 2x (its size in the game) and 1x with the hero on them,
  # beside today's terrain and the variants, and its borders with other terrains
  python3 -I .claude/skills/draw-terrain/terrain_sheet.py sheet --terrain sand --main v1=art/terrain/sand.aseprite \
      --variant B=/path/to/b.png --title "Sand v1" --out /path/to/sand-v1.png

  # The same for a decoration over today's terrain: whole fields of it, and tiles of it here and there. With several, each
  # lies over the ones before it, and a variant takes the place of the last one
  python3 -I .claude/skills/draw-terrain/terrain_sheet.py sheet --terrain grass \
      --decoration tufts=art/decoration/grass-tufts.aseprite --decoration flowers=art/decoration/flowers.aseprite \
      --variant B=/path/to/b.png --out /path/to/flowers-v1.png

A terrain is a 512x32 sheet of 16 terrain pieces, and a decoration one of 16 decoration pieces on a transparent
background: a PNG, or an .aseprite source (exported with tools/pixel-art/pixel).
"""
import argparse
import csv
import os
import re
import subprocess
import sys
import tempfile
from collections import Counter

from PIL import Image, ImageDraw, ImageFont

SHEET = 'art/drafts/terrain-reference.png'
SPRITES = 'art/drafts/terrain-reference-sprites.csv'
INDEX = 'docs/art/alttp-terrain-reference-index.png'
TERRAINS = 'resources/terrain'
HERO = 'resources/unit/hero.png'
PIXEL = 'tools/pixel-art/pixel'
TILE, PIECES, FULL = 32, 16, 15
NEAR = 2  # Pixels this close belong to the same mark, e.g. the blades of a tuft, 1 px apart.
# The terrain drawn (#) with its borders: A, B and C are other terrains.
BORDERS = ['###AAA', '####AA', '######', '######', 'B#####', 'BB##CC']
FIELD = 7
# The tiles holding the decorations (#) here and there: alone, side by side, across a corner, and under the hero, on 3, 3.
PLACED = ['#......', '...##..', '.....#.', '.#.#...', '.##..#.', '.......', '#...###']
INK, MUTED, PAPER = (25, 25, 25), (90, 90, 90), (248, 248, 246)
PAD = 24


def font(size, bold=False):
    names = (['Arial Bold.ttf', 'DejaVuSans-Bold.ttf'] if bold else []) + ['Arial.ttf', 'Helvetica.ttc', 'DejaVuSans.ttf']
    folders = ['/System/Library/Fonts/Supplemental', '/System/Library/Fonts', '/usr/share/fonts/truetype/dejavu']
    for name in names:
        for folder in folders:
            try:
                return ImageFont.truetype(os.path.join(folder, name), size)
            except OSError:
                pass
    return ImageFont.load_default(size=size)


def load(path, *options):
    if path.endswith('.aseprite'):
        png = os.path.join(tempfile.mkdtemp(), 'sprite.png')
        subprocess.run([PIXEL, 'export', path, *options, '-o', png], check=True, stdout=subprocess.DEVNULL)
        path = png
    return Image.open(path).convert('RGBA')


def named(value):
    name, _, path = value.partition('=')
    return (name, path) if path else (os.path.splitext(os.path.basename(name))[0], name)


def terrain_sheet(path, *options):
    image = load(path, *options)
    if image.size != (TILE * PIECES, TILE):
        sys.exit(f'{path} is {image.width}x{image.height}, not a {TILE * PIECES}x{TILE} sheet of {PIECES} pieces')
    return image


def piece(sheet, number):
    return sheet.crop((number * TILE, 0, (number + 1) * TILE, TILE))


def opaque(image):
    return {(x, y) for y in range(image.height) for x in range(image.width) if image.getpixel((x, y))[3]}


def scaled(image, scale):
    return image.resize((image.width * scale, image.height * scale), Image.NEAREST)


# marks

def groups(cells):
    """The marks: the pixels at most NEAR apart from each other."""
    left, result = set(cells), []
    steps = [(dx, dy) for dx in range(-NEAR, NEAR + 1) for dy in range(-NEAR, NEAR + 1)]
    while left:
        todo, group = [left.pop()], set()
        while todo:
            x, y = todo.pop()
            group.add((x, y))
            for near in ((x + dx, y + dy) for dx, dy in steps):
                if near in left:
                    left.remove(near)
                    todo.append(near)
        result.append(group)
    return result


def palette():
    lines = subprocess.run([PIXEL, 'palette'], check=True, capture_output=True, text=True).stdout.splitlines()
    return {line.split()[1].lower(): line.split()[0] for line in lines if '#' in line}


def marks(args):
    """A mark that the border of a piece would cut, or touch, is left out of that piece whole."""
    characters = palette()
    texture = piece(terrain_sheet(args.sheet, '--layer', args.layer), FULL)
    base, border = (terrain_sheet(args.ground or args.sheet, '--layer', layer) for layer in (args.base, args.border))
    print(f'rect --layer {args.layer} 0,0,{FULL * TILE}x{TILE} . --filled')
    for number in range(1, FULL):
        ground = opaque(piece(base, number)) - opaque(piece(border, number))
        rows, left_out = [['-'] * TILE for _ in range(TILE)], 0
        for group in groups(opaque(texture)):
            around = {(x + dx, y + dy) for x, y in group for dx, dy in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1))}
            if any(0 <= x < TILE and 0 <= y < TILE and (x, y) not in ground for x, y in around):
                left_out += 1
                continue
            for x, y in group:
                rows[y][x] = characters['#%02x%02x%02x' % texture.getpixel((x, y))[:3]]
        print(f'# Piece {number}: {left_out} marks, or parts of one across the edge, left out')
        print(f'paint --layer {args.layer} --at {number * TILE},0')
        print('\n'.join(''.join(row) for row in rows))
        print('end')


# sheet

def draw_orders():
    orders = {}
    for name in sorted(os.listdir(TERRAINS)):
        if name.endswith('.toml'):
            with open(os.path.join(TERRAINS, name)) as file:
                orders[name[:-len('.toml')]] = int(re.search(r'^drawOrder\s*=\s*(\d+)', file.read(), re.M).group(1))
    return orders


def battlefield(world, sheets, orders, decorations=(), placed=None):
    """The tiles of world, rows of terrain ids, drawn as the game does (see ADR 0025): terrain pieces on a grid shifted
    half a tile, each terrain over the ones lower in the draw order, the edge taking the nearest tile. Then the sheets of
    the decorations, in their order, on the tiles placed marks with #, or on all of them."""
    height, width = len(world), len(world[0])
    image = Image.new('RGBA', ((width + 1) * TILE, (height + 1) * TILE))

    def at(rows, row, column):
        return rows[min(max(row, 0), height - 1)][min(max(column, 0), width - 1)]

    def around(rows, row, column):
        return [at(rows, row - 1, column - 1), at(rows, row - 1, column), at(rows, row, column), at(rows, row, column - 1)]

    for row in range(height + 1):
        for column in range(width + 1):
            corners = around(world, row, column)
            for terrain in sorted(set(corners), key=orders.get):
                number = sum(1 << bit for bit, corner in enumerate(corners) if orders[corner] >= orders[terrain])
                image.alpha_composite(piece(sheets[terrain], number), (column * TILE, row * TILE))
            held = around(placed or ['#' * width] * height, row, column)
            for decoration in decorations:
                number = sum(1 << bit for bit, corner in enumerate(held) if corner == '#')
                image.alpha_composite(piece(decoration, number), (column * TILE, row * TILE))
    half = TILE // 2
    return image.crop((half, half, half + width * TILE, half + height * TILE))


def stand(image, sprite, column, row):
    """The sprite centred on a tile, one of 32x32 or bigger as a unit."""
    image.alpha_composite(sprite, (max(0, column * TILE + (TILE - sprite.width) // 2), max(0, row * TILE + (TILE - sprite.height) // 2)))


def sheet(args):
    orders = draw_orders()
    if args.terrain not in orders:
        sys.exit(f'No terrain {args.terrain}: {", ".join(orders)}')
    sheets = {terrain: terrain_sheet(os.path.join(TERRAINS, f'{terrain}.png')) for terrain in orders}
    if args.main and args.decoration:
        sys.exit('Review a terrain with --main or decorations with --decoration, not both')
    if not args.main and not args.decoration:
        sys.exit('Nothing to review: give --main or --decoration')
    ground = sheets[args.terrain]
    hero = load(HERO)
    variants = [(name, terrain_sheet(path)) for name, path in map(named, args.variant)]
    decorations = [(name, terrain_sheet(path)) for name, path in map(named, args.decoration)]
    # What is compared, side by side: a name, a terrain and the decorations over it.
    if decorations:
        under = [decoration for _, decoration in decorations[:-1]]
        drawn = [(', '.join(name for name, _ in decorations), ground, under + [decorations[-1][1]])]
        drawn += [(name, ground, under + [variant]) for name, variant in variants]
    else:
        name, path = named(args.main)
        drawn = [(name, terrain_sheet(path), [])] + [(name, variant, []) for name, variant in variants]
    panels = [("Today's " + args.terrain, ground, [])] + drawn

    def field(terrain, size, over, placed=None):
        image = battlefield([[args.terrain] * size] * size, {**sheets, args.terrain: terrain}, orders, over, placed)
        stand(image, hero, 3, 3)
        return image

    main_name, main, main_over = drawn[0]
    others = [terrain for terrain in ('sand', 'water', 'lava', 'grass') if terrain != args.terrain]
    letters = {'#': args.terrain, **dict(zip('ABC', others))}
    borders = battlefield([[letters[c] for c in row] for row in BORDERS], {**sheets, args.terrain: main}, orders, main_over, BORDERS)
    stand(borders, hero, 2, 3)

    title_font, text_font, small_font = font(20, True), font(16), font(13)
    blocks = []  # Rows of (label, image).
    zooms = []
    for name, terrain, over in drawn if decorations else drawn[:1]:
        tile = piece(terrain, FULL)
        for decoration in over:
            tile.alpha_composite(piece(decoration, FULL))
        colours = Counter('#%02x%02x%02x' % tile.getpixel((x, y))[:3] for x in range(TILE) for y in range(TILE))
        base, covered = colours.most_common(1)[0]
        zooms.append((f'{name}, piece {FULL} at 14x: {100 - 100 * covered // TILE ** 2}% over {base}', scaled(tile, 14)))
    zooms.append((f'{main_name}, its borders at 2x', scaled(borders, 2)))
    blocks.append(zooms)
    blocks.append([(f'{name}, at 2x, the size in the game', scaled(field(terrain, FIELD, over), 2)) for name, terrain, over in panels])
    if decorations:
        blocks.append([(f'{name}, on some tiles, at 2x', scaled(field(terrain, FIELD, over, PLACED), 2)) for name, terrain, over in panels])
    blocks.append([(f'{name}, at 1x: squint for a grid or stripes', field(terrain, FIELD * 2, over)) for name, terrain, over in panels])

    width = max(PAD + sum(image.width + PAD for _, image in row) for row in blocks)
    height = PAD + 40 + sum(max(image.height for _, image in row) + 26 + PAD for row in blocks)
    result = Image.new('RGBA', (width, height), PAPER + (255,))
    draw = ImageDraw.Draw(result)
    draw.text((PAD, PAD - 6), args.title or main_name, fill=INK, font=title_font)
    y = PAD + 40
    for row in blocks:
        x = PAD
        for label, image in row:
            fits = text_font if draw.textlength(label, font=text_font) <= image.width else small_font
            draw.text((x, y), label, fill=INK, font=fits)
            result.alpha_composite(image, (x, y + 24))
            x += image.width + PAD
        y += max(image.height for _, image in row) + 26 + PAD
    result.convert('RGB').save(args.out)
    print(args.out)


# index

def index(args):
    scale = 12
    source = Image.open(args.sheet).convert('RGBA')
    image = scaled(source, scale)
    draw, number_font = ImageDraw.Draw(image), font(28, True)
    with open(args.sprites, newline='') as file:
        for row in csv.DictReader(file):
            position = (int(row['x']) * scale + 2, int(row['y']) * scale - 30)
            draw.text(position, row['number'], fill=(200, 30, 30), font=number_font, stroke_width=3, stroke_fill=(255, 255, 255))
    image.convert('RGB').save(args.out)
    print(args.out)


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    commands = parser.add_subparsers(dest='command', required=True)
    index_parser = commands.add_parser('index', help='the numbered index of the reference sheet')
    index_parser.add_argument('--sheet', default=SHEET, help=f'the reference sheet (default: {SHEET})')
    index_parser.add_argument('--sprites', default=SPRITES, help=f'the CSV with the box of each sprite (default: {SPRITES})')
    index_parser.add_argument('--out', default=INDEX, help=f'the PNG to write (default: {INDEX})')
    index_parser.set_defaults(run=index)
    marks_parser = commands.add_parser('marks', help="the marks of the full terrain put in the other pieces, as a script for 'pixel apply'")
    marks_parser.add_argument('sheet', help='the .aseprite source of the terrain or the decoration')
    marks_parser.add_argument('--layer', required=True, help='the layer that holds only the marks, drawn in piece 15')
    marks_parser.add_argument('--ground', help='the .aseprite source of the terrain whose border the marks keep clear of (default: the sheet itself)')
    marks_parser.add_argument('--base', default='base', help='the layer of the flat colour (default: base)')
    marks_parser.add_argument('--border', default='outline', help='the layer of the border (default: outline)')
    marks_parser.set_defaults(run=marks)
    sheet_parser = commands.add_parser('sheet', help='a review sheet of a terrain or of a decoration')
    sheet_parser.add_argument('--terrain', required=True, help='the id of the terrain drawn, or the one decorated')
    sheet_parser.add_argument('--main', help='NAME=SHEET, the terrain to review')
    sheet_parser.add_argument('--variant', action='append', default=[], help='NAME=SHEET, a variant of the terrain, or of the last decoration, to compare')
    sheet_parser.add_argument('--decoration', action='append', default=[], help='NAME=SHEET, a decoration to review, over the ones before it')
    sheet_parser.add_argument('--title', help='the title of the sheet (default: the name of the terrain or decorations)')
    sheet_parser.add_argument('--out', required=True, help='the PNG to write')
    sheet_parser.set_defaults(run=sheet)
    args = parser.parse_args()
    args.run(args)


if __name__ == '__main__':
    main()
