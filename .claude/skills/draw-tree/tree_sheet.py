#!/usr/bin/env python3
"""Helps to draw a tree in the style of A Link to the Past. See SKILL.md.

Run from the repository root, with Pillow installed (python3 -m pip install pillow):

  # The index of the reference sheet, docs/art/alttp-tree-reference-index.png
  python3 -I .claude/skills/draw-tree/tree_sheet.py index

  # The asset rules, the mirror and the shares of each colour. With --before, also what changed since another version, and
  # whether the layers to keep did: it fails when a rule is broken or one of them changed
  python3 -I .claude/skills/draw-tree/tree_sheet.py check art/drafts/<id>.aseprite --before /path/to/<id>-v1.aseprite \
      --keep leaves-light --keep leaves-shade

  # A review sheet: each tree enlarged with the hero, beside a reference tree, then a field of it at 2x (its size in the
  # game) and 1x, as a wall, in a pair and alone. Give an earlier version or a variant with --variant
  python3 -I .claude/skills/draw-tree/tree_sheet.py sheet --main v2=art/drafts/<id>.aseprite \
      --variant v1=/path/to/<id>-v1.aseprite --title "Oak v2" --out /path/to/oak-v2.png

A tree is a PNG, or an .aseprite source (exported with tools/pixel-art/pixel), on a transparent background. Its size is a
whole number of tiles of 32x32 pixels.
"""
import argparse
import csv
import os
import subprocess
import sys
import tempfile
from collections import Counter

from PIL import Image, ImageDraw, ImageFont

SHEET = 'art/drafts/tree-reference.png'
SPRITES = 'art/drafts/tree-reference-sprites.csv'
INDEX = 'docs/art/alttp-tree-reference-index.png'
PALETTE = 'resources/famicube-palette.png'
TERRAINS = 'resources/terrain'
TUFTS = 'resources/decoration/grass-tufts.png'
HERO = 'resources/unit/hero.png'
PIXEL = 'tools/pixel-art/pixel'
TILE, FULL = 32, 15
OUTLINE, DARK = (0x15, 0x15, 0x15), 60  # As AssetOutlineArchitectureTest.
REFERENCE_GROUND = {(255, 255, 255), (0x48, 0x98, 0x48)}  # The white of the reference sheet, and the grass on it.
AROUND = [(dx, dy) for dx in (-1, 0, 1) for dy in (-1, 0, 1) if dx or dy]
INK, PAPER = (25, 25, 25), (248, 248, 246)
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


def tree_image(path, *options):
    image = load(path, *options)
    if image.width % TILE or image.height % TILE:
        sys.exit(f'{path} is {image.width}x{image.height}, not a whole number of tiles of {TILE}x{TILE}')
    return image


def scaled(image, scale):
    return image.resize((image.width * scale, image.height * scale), Image.NEAREST)


def pixels(image):
    return {(x, y): image.getpixel((x, y)) for y in range(image.height) for x in range(image.width)}


def references(sheet_path, sprites_path):
    sheet = Image.open(sheet_path).convert('RGBA')
    with open(sprites_path, newline='') as file:
        for row in csv.DictReader(file):
            x, y, width, height = (int(row[key]) for key in ('x', 'y', 'width', 'height'))
            yield row['number'], sheet.crop((x, y, x + width, y + height))


# check

def changed(before, after):
    old, new = pixels(before), pixels(after)
    return [at for at in new if old.get(at) != new[at] and (new[at][3] or old.get(at, (0, 0, 0, 0))[3])]


def check(args):
    image = tree_image(args.tree)
    palette = {colour[:3] for colour in pixels(Image.open(PALETTE).convert('RGBA')).values()}
    drawn = {at: colour for at, colour in pixels(image).items() if colour[3]}
    silhouette = [(x, y) for x, y in drawn if any((x + dx, y + dy) not in drawn for dx, dy in AROUND)]

    def luminance(colour):
        return 0.299 * colour[0] + 0.587 * colour[1] + 0.114 * colour[2]

    broken = {
        'off the palette': [at for at, colour in drawn.items() if colour[:3] not in palette],
        'semi-transparent': [at for at, colour in drawn.items() if colour[3] < 255],
        'dark on the silhouette, but not the outline': [at for at in silhouette if luminance(drawn[at]) < DARK and drawn[at][:3] != OUTLINE],
    }
    print(f'{args.tree}: {image.width}x{image.height}, {len(drawn)} px')
    for rule, at in broken.items():
        print(f'  {rule}: {sorted(at) or "none"}')
    unmatched = [(x, y) for (x, y), colour in pixels(image).items() if x < image.width // 2 and colour != image.getpixel((image.width - 1 - x, y))]
    print(f'  not mirrored: {unmatched or "none"}')
    shares = Counter('#%02x%02x%02x' % colour[:3] for colour in drawn.values())
    print('  colours: ' + ', '.join(f'{colour} {count} px ({100 * count / len(drawn):.0f}%)' for colour, count in shares.most_common()))
    failed = any(broken.values())
    if args.before:
        difference = changed(tree_image(args.before), image)
        rows = [y for _, y in difference]
        print(f'  changed since {args.before}: {len(difference)} px' + (f', on rows {min(rows)} to {max(rows)}' if rows else ''))
        for layer in args.keep:
            moved = changed(tree_image(args.before, '--layer', layer), tree_image(args.tree, '--layer', layer))
            failed = failed or bool(moved)
            print(f'  layer {layer}, to keep: {f"{len(moved)} px changed" if moved else "unchanged"}')
    if failed:
        sys.exit(1)


# sheet

def ground(terrain, columns, rows):
    full = (FULL * TILE, 0, (FULL + 1) * TILE, TILE)
    tile = load(os.path.join(TERRAINS, f'{terrain}.png')).crop(full)
    if terrain == 'grass':
        tile.alpha_composite(load(TUFTS).crop(full))
    image = Image.new('RGBA', (columns * TILE, rows * TILE))
    for row in range(rows):
        for column in range(columns):
            image.paste(tile, (column * TILE, row * TILE))
    return image


def field(terrain, tree, hero):
    """A wall two trees deep, a pair and lone ones, on whole tiles as in the game, with the hero beside them."""
    width, height = tree.width // TILE, tree.height // TILE
    low = 2 * height + 1
    trees = [(column * width, 0) for column in range(4)] + [(column * width, height) for column in range(3)]
    trees += [(5 * width + 1, 1), (1, low), (4 * width + 1, low), (5 * width + 1, low)]
    heroes = [(3 * width + 1, 2 * height - 1), (5 * width, height), (width + 1, low + height - 1), (4 * width + 1, low + height)]
    image = ground(terrain, 6 * width + 2, 3 * height + 2)
    for sprite, tiles in ((tree, trees), (hero, heroes)):
        for column, row in tiles:
            image.alpha_composite(sprite, (column * TILE, row * TILE))
    return image


def closeup(terrain, tree, hero):
    width, height = tree.width // TILE, tree.height // TILE
    image = ground(terrain, width + 2, height + 1)
    image.alpha_composite(tree, (TILE // 2, TILE // 2))
    image.alpha_composite(hero, (tree.width + TILE * 3 // 4, height * TILE - TILE // 2))
    return image


def sheet(args):
    hero = load(HERO)
    drawn = [(name, tree_image(path)) for name, path in map(named, [args.main] + args.variant)]
    numbered = dict(references(SHEET, SPRITES))
    if args.ref not in numbered:
        sys.exit(f'No reference tree {args.ref}: {", ".join(numbered)}')
    reference = numbered[args.ref]
    for at, colour in pixels(reference).items():
        if colour[:3] in REFERENCE_GROUND:
            reference.putpixel(at, (0, 0, 0, 0))
    beside = ground(args.terrain, 3, 3)
    beside.alpha_composite(reference, ((beside.width - reference.width) // 2, (beside.height - reference.height) // 2))
    blocks = [
        [(f'{name}, at 6x', scaled(closeup(args.terrain, tree, hero), 6)) for name, tree in drawn] + [(f'Reference #{args.ref}, at 6x', scaled(beside, 6))],
        [(f'{name}, at 2x, the size in the game', scaled(field(args.terrain, tree, hero), 2)) for name, tree in drawn],
        [(f'{name}, at 1x: squint', field(args.terrain, tree, hero)) for name, tree in drawn],
    ]
    title_font, text_font = font(20, True), font(16)
    width = max(PAD + sum(image.width + PAD for _, image in row) for row in blocks)
    height = PAD + 40 + sum(max(image.height for _, image in row) + 26 + PAD for row in blocks)
    result = Image.new('RGBA', (width, height), PAPER + (255,))
    draw = ImageDraw.Draw(result)
    draw.text((PAD, PAD - 6), args.title or drawn[0][0], fill=INK, font=title_font)
    y = PAD + 40
    for row in blocks:
        x = PAD
        for label, image in row:
            draw.text((x, y), label, fill=INK, font=text_font)
            result.alpha_composite(image, (x, y + 24))
            x += image.width + PAD
        y += max(image.height for _, image in row) + 26 + PAD
    result.convert('RGB').save(args.out)
    print(args.out)


# index

def index(args):
    """The last tree at 8x with its columns and rows, and all of them at 2x."""
    scale, small, step, margin = 8, 2, 8, 28
    trees = list(references(args.sheet, args.sprites))
    big = trees[-1][1]
    size = (margin + big.width * scale + PAD + sum(tree.width * small + 12 for _, tree in trees), margin + big.height * scale + step)
    image = Image.new('RGB', size, (255, 255, 255))
    draw, text_font = ImageDraw.Draw(image), font(12)
    image.paste(scaled(big, scale).convert('RGB'), (margin, margin))
    for column in range(0, big.width, step):
        x = margin + column * scale
        draw.line((x, margin - 6, x, margin), fill=INK)
        draw.text((x + 2, margin - 20), str(column), fill=INK, font=text_font)
    for row in range(0, big.height, step):
        y = margin + row * scale
        draw.line((margin - 6, y, margin, y), fill=INK)
        draw.text((4, y + 1), str(row), fill=INK, font=text_font)
    x = margin + big.width * scale + PAD
    for number, tree in trees:
        draw.text((x + tree.width * small // 2 - 8, margin - 4), f'#{number}', fill=INK, font=text_font)
        image.paste(scaled(tree, small).convert('RGB'), (x, margin + 14))
        x += tree.width * small + 12
    image.save(args.out)
    print(args.out)


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    commands = parser.add_subparsers(dest='command', required=True)
    index_parser = commands.add_parser('index', help='the index of the reference sheet')
    index_parser.add_argument('--sheet', default=SHEET, help=f'the reference sheet (default: {SHEET})')
    index_parser.add_argument('--sprites', default=SPRITES, help=f'the CSV with the box of each tree (default: {SPRITES})')
    index_parser.add_argument('--out', default=INDEX, help=f'the PNG to write (default: {INDEX})')
    index_parser.set_defaults(run=index)
    check_parser = commands.add_parser('check', help='the asset rules, and what changed since another version')
    check_parser.add_argument('tree', help='the tree, a PNG or an .aseprite source')
    check_parser.add_argument('--before', help='an earlier version, an .aseprite source when --keep is given')
    check_parser.add_argument('--keep', action='append', default=[], metavar='LAYER', help='a layer that must not have changed')
    check_parser.set_defaults(run=check)
    sheet_parser = commands.add_parser('sheet', help='a review sheet of a tree')
    sheet_parser.add_argument('--main', required=True, help='NAME=TREE, the tree to review')
    sheet_parser.add_argument('--variant', action='append', default=[], help='NAME=TREE, a variant or an earlier version to compare')
    sheet_parser.add_argument('--ref', default='2', help='the number of the reference tree to show beside it (default: 2, the green one)')
    sheet_parser.add_argument('--terrain', default='grass', help='the terrain it stands on (default: grass, with its tufts)')
    sheet_parser.add_argument('--title', help='the title of the sheet (default: the name of the tree)')
    sheet_parser.add_argument('--out', required=True, help='the PNG to write')
    sheet_parser.set_defaults(run=sheet)
    args = parser.parse_args()
    if args.command == 'check' and args.keep and not args.before:
        parser.error('--keep compares with another version: give --before')
    args.run(args)


if __name__ == '__main__':
    main()
