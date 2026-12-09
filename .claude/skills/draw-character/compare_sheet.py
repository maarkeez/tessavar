#!/usr/bin/env python3
"""Draws the images used to review a new character in the style of A Link to the Past. See SKILL.md.

Run from the repository root, with Pillow installed (python3 -m pip install pillow):

  # The numbered index of the reference sheet, docs/art/alttp-reference-index.png
  python3 -I .claude/skills/draw-character/compare_sheet.py index

  # A review sheet: the character enlarged with its rows marked, then at 2x (its size in the game), 1x and 4x on grass,
  # beside the hero, the alchemist and the reference sprites given by their number
  python3 -I .claude/skills/draw-character/compare_sheet.py sheet --main princess=art/drafts/princess.aseprite \
      --ref 35 --bands "crown 7-11, face 12-17, body 18-27" --title "Princess v1" --out /path/to/princess-v1.png

  # The same, with variants side by side at 4x and 2x under it
  python3 -I .claude/skills/draw-character/compare_sheet.py sheet --main A=a.png --variant D1=d1.png --ref 35 --out ...

A sprite is a 32x32 PNG or an .aseprite source (exported with tools/pixel-art/pixel). A reference sprite is cut from
art/drafts/reference.png at the box art/drafts/reference-sprites.csv gives for its number.
"""
import argparse
import csv
import os
import subprocess
import tempfile

from PIL import Image, ImageDraw, ImageFont

SHEET = 'art/drafts/reference.png'
SPRITES = 'art/drafts/reference-sprites.csv'
INDEX = 'docs/art/alttp-reference-index.png'
GRASS = 'resources/terrain/transitions/sand_to_grass.png'
GRASS_TILE = (480, 0, 512, 32)  # Tile 15 of the strip: plain grass.
BESIDE = ['resources/unit/hero.png', 'resources/npc/alchemist.png']
INK, MUTED, PAPER, MEASURE = (25, 25, 25), (90, 90, 90), (248, 248, 246), (200, 150, 0)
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


def references():
    with open(SPRITES, newline='') as file:
        return {int(row['number']): row for row in csv.DictReader(file)}


def reference(number):
    row = references()[number]
    x, y, w, h = (int(row[key]) for key in ('x', 'y', 'width', 'height'))
    sprite = Image.open(SHEET).convert('RGBA').crop((x, y, x + w, y + h))
    # On a canvas of whole 32 px tiles, centred, its lowest row (the ground shadow) two rows above the bottom, so its
    # feet stand about where ours do (row 28 of 32).
    width, height = max(32, -(-w // 32) * 32), max(32, -(-(h + 2) // 32) * 32)
    canvas = Image.new('RGBA', (width, height))
    canvas.alpha_composite(sprite, ((width - w) // 2, height - 2 - h))
    return canvas


def load(path):
    if path.endswith('.aseprite'):
        png = os.path.join(tempfile.mkdtemp(), 'sprite.png')
        subprocess.run(['tools/pixel-art/pixel', 'export', path, '-o', png], check=True, stdout=subprocess.DEVNULL)
        path = png
    return Image.open(path).convert('RGBA')


def named(value):
    name, _, path = value.partition('=')
    return (name, path) if path else (os.path.splitext(os.path.basename(name))[0], name)


def on_grass(sprites, scale):
    """The sprites side by side, each on its own grass tiles, their bottoms aligned; returns the image and the slots."""
    tile = Image.open(GRASS).convert('RGBA').crop(GRASS_TILE)
    height = max(sprite.height for sprite in sprites)
    width = sum(sprite.width for sprite in sprites)
    row = Image.new('RGBA', (width * scale, height * scale))
    for x in range(0, width, 32):
        for y in range(0, height, 32):
            row.alpha_composite(tile.resize((32 * scale, 32 * scale), Image.NEAREST), (x * scale, y * scale))
    slots, x = [], 0
    for sprite in sprites:
        big = sprite.resize((sprite.width * scale, sprite.height * scale), Image.NEAREST)
        row.alpha_composite(big, (x * scale, (height - sprite.height) * scale))
        slots.append((x * scale, sprite.width * scale))
        x += sprite.width
    return row, slots


def enlarged(sprite, scale):
    image = Image.new('RGBA', (sprite.width * scale, sprite.height * scale))
    draw = ImageDraw.Draw(image)
    for y in range(sprite.height):
        for x in range(sprite.width):
            light = (x + y) % 2 == 0
            draw.rectangle([x * scale, y * scale, (x + 1) * scale - 1, (y + 1) * scale - 1],
                           fill=(236, 236, 236) if light else (214, 214, 214))
    image.alpha_composite(sprite.resize(image.size, Image.NEAREST))
    return image


def bands(text):
    """'crown 7-11, face 12-17' as [('crown 5', 7, 11), ('face 6', 12, 17)]."""
    result = []
    for part in filter(None, (part.strip() for part in (text or '').split(','))):
        label, _, rows = part.rpartition(' ')
        first, _, last = rows.partition('-')
        first, last = int(first), int(last or first)
        result.append((f'{label} {last - first + 1}', first, last))
    return result


def sheet(args):
    main_name, main_path = named(args.main)
    main = load(main_path)
    variants = [(name, load(path)) for name, path in map(named, args.variant)]
    beside = [(os.path.splitext(os.path.basename(path))[0], load(path)) for path in (args.beside or BESIDE)]
    refs = [(f'#{number}', reference(number)) for number in args.ref]
    row = beside + [(main_name, main)] + refs
    title_font, text_font, small_font = font(20, True), font(16), font(13)

    zoom = enlarged(main, args.zoom)
    rows = [(f'2x, the size in the game', 2), ('1x', 1), ('4x', 4)]
    strips = [(label, *on_grass([sprite for _, sprite in row], scale), scale) for label, scale in rows]
    right = PAD + zoom.width + 110
    width = max(right + max(strip.width for _, strip, _, _ in strips), PAD + zoom.width + 200) + PAD
    height = PAD + 40 + max(zoom.height + 30, sum(strip.height + 50 for _, strip, _, _ in strips))
    variant_strips = []
    if variants:
        vrow = beside + variants + refs
        variant_strips = [on_grass([sprite for _, sprite in vrow], scale) for scale in (4, 2)]
        width = max(width, PAD * 2 + variant_strips[0][0].width)
        height += 60 + sum(strip.height + 30 for strip, _ in variant_strips)

    image = Image.new('RGBA', (width, height), PAPER + (255,))
    draw = ImageDraw.Draw(image)
    draw.text((PAD, PAD - 6), args.title or main_name, fill=INK, font=title_font)
    top = PAD + 40
    image.alpha_composite(zoom, (PAD, top))
    for label, first, last in bands(args.bands):
        x, y1, y2 = PAD + zoom.width + 6, top + first * args.zoom + 2, top + (last + 1) * args.zoom - 2
        draw.line([(x, y1), (x + 5, y1), (x + 5, y2), (x, y2)], fill=MEASURE, width=2)
        draw.text((x + 10, (y1 + y2) // 2 - 8), label, fill=MUTED, font=small_font)
    box = main.getbbox()
    if box:
        x0, y0, x1, y1 = box
        caption = f'{args.zoom}x, figure {x1 - x0}x{y1 - y0} (x {x0}-{x1 - 1}, rows {y0}-{y1 - 1})'
        draw.text((PAD, top + zoom.height + 6), caption, fill=MUTED, font=small_font)
    y = top
    for label, strip, slots, scale in strips:
        draw.text((right, y), label, fill=INK, font=text_font)
        image.alpha_composite(strip, (right, y + 22))
        if scale == 2:
            for (name, _), (x, w) in zip(row, slots):
                draw.text((right + x + 2, y + 24 + strip.height), name, fill=MUTED, font=small_font)
            y += 20
        y += strip.height + 30
    if variants:
        y = max(y, top + zoom.height + 30) + 20
        draw.text((PAD, y), 'Variants at 4x and 2x', fill=INK, font=text_font)
        y += 26
        for (strip, slots), scale in zip(variant_strips, (4, 2)):
            if scale == 4:
                for (name, _), (x, w) in zip(vrow, slots):
                    draw.text((PAD + x + 2, y), name, fill=MUTED, font=small_font)
                y += 20
            image.alpha_composite(strip, (PAD, y))
            y += strip.height + 10
    image.crop((0, 0, width, y + PAD if variants else height)).convert('RGB').save(args.out)
    print(args.out)


def index(args):
    scale = 3
    source = Image.open(SHEET).convert('RGBA')
    image = Image.new('RGBA', (source.width * scale, source.height * scale), (214, 214, 214, 255))
    image.alpha_composite(source.resize(image.size, Image.NEAREST))
    draw, number_font = ImageDraw.Draw(image), font(18, True)
    for number, row in references().items():
        x, y = int(row['x']) * scale, int(row['y']) * scale
        draw.text((x, y - 4), str(number), fill=(200, 30, 30), font=number_font, stroke_width=2, stroke_fill=(255, 255, 255))
    image.convert('RGB').save(args.out or INDEX)
    print(args.out or INDEX)


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    commands = parser.add_subparsers(dest='command', required=True)
    index_parser = commands.add_parser('index', help='the numbered index of the reference sheet')
    index_parser.add_argument('--out', help=f'the PNG to write (default: {INDEX})')
    index_parser.set_defaults(run=index)
    sheet_parser = commands.add_parser('sheet', help='a review sheet of a character')
    sheet_parser.add_argument('--main', required=True, help='NAME=SPRITE, the character to review')
    sheet_parser.add_argument('--variant', action='append', default=[], help='NAME=SPRITE, a variant to compare')
    sheet_parser.add_argument('--ref', action='append', type=int, default=[], help='a reference sprite, by number')
    sheet_parser.add_argument('--beside', action='append', help=f'a sprite of the game to stand beside (default: {", ".join(BESIDE)})')
    sheet_parser.add_argument('--bands', help="rows to mark on the enlarged character, e.g. 'crown 7-11, face 12-17'")
    sheet_parser.add_argument('--zoom', type=int, default=10, help='the scale of the enlarged character (default: 10)')
    sheet_parser.add_argument('--title', help='the title of the sheet (default: the name of the character)')
    sheet_parser.add_argument('--out', required=True, help='the PNG to write')
    sheet_parser.set_defaults(run=sheet)
    args = parser.parse_args()
    args.run(args)


if __name__ == '__main__':
    main()
