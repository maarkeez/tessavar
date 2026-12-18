#!/usr/bin/env python3
"""Helps to draw a walk of a character in the style of A Link to the Past, and to review it. See SKILL.md.

A walk is a 256x32 sheet: 8 frames of 32x32, step 1 on the left. SHEET below is a PNG, or an .aseprite source
(exported with tools/pixel-art/pixel). Run from the repository root, with Pillow installed
(python3 -m pip install pillow):

  # Link's walk to the right, rebuilt from the grids of docs/art/alttp-character-animation.md, each step placed as the
  # game's characters stand: the bottom outline of step 1 on row 27, the figure on x 8-23
  python3 -I .claude/skills/draw-animation/animation_sheet.py reference --out /tmp/<id>-walk/alttp-walk-right.png

  # A review sheet (the 8 steps at 6x with a pixel grid, Link's under them, then 1x and 2x on grass beside the front
  # sprite) and GIFs: at the game's timing, 4 times slower, and moving 1.5 px a 60 Hz frame over 32-px tiles
  python3 -I .claude/skills/draw-animation/animation_sheet.py review art/drafts/<id>-walk-right.aseprite \
      --out /tmp/<id>-walk --name <id>-walk-right-v1 --ref /tmp/<id>-walk/alttp-walk-right.png \
      --front resources/unit/<id>.png

  # One numbered image per frame, for feedback frame by frame: <name>-frame-1.png .. -8.png
  python3 -I .claude/skills/draw-animation/animation_sheet.py frames SHEET --out DIR --name <id>-walk-right-v1

  # A Claude Docs widget module showing the frames still, every pixel a run of one colour (a doc can't animate)
  python3 -I .claude/skills/draw-animation/animation_sheet.py widget SHEET --title "Round 1: ..." --slug walk-v1 \
      --cols 4 --scale 6 > module.jsx
"""
import argparse
import json
import os
import re
import string
import subprocess
import sys
import tempfile

from PIL import Image, ImageDraw, ImageFont

GUIDE = 'docs/art/alttp-character-animation.md'
PIXEL = 'tools/pixel-art/pixel'
DURATIONS = [2, 3, 2, 2, 2, 3, 2, 1]  # 60 Hz frames per step, from the guide
HEADS = ['-1,0', '-1,-1', '0,-1', '-1,0', '-1,0', '-1,-1', '0,-1', '0,0']
PHASES = ['passing', 'push-off', 'flight', 'landing', 'passing', 'push-off', 'flight', 'landing']
GRASS = (104, 168, 48, 255)


def load_sheet(path):
    """The sheet as RGBA, exporting an .aseprite source first."""
    if path.endswith('.aseprite'):
        with tempfile.TemporaryDirectory() as tmp:
            png = os.path.join(tmp, 'sheet.png')
            subprocess.run([PIXEL, 'export', path, '-o', png], check=True, stdout=subprocess.DEVNULL)
            image = Image.open(png).convert('RGBA')
            image.load()
            return image
    return Image.open(path).convert('RGBA')


def frames_of(path):
    sheet = load_sheet(path)
    if sheet.size[1] != 32 or sheet.size[0] % 32:
        sys.exit(f'{path} is {sheet.size[0]}x{sheet.size[1]}, not frames of 32x32 side by side')
    return [sheet.crop((32 * k, 0, 32 * k + 32, 32)) for k in range(sheet.size[0] // 32)]


def font(size):
    return ImageFont.load_default(size=size)


# reference


def guide_grids():
    """Link's 8 steps and their colours, read from the guide's grids and colours table."""
    text = open(GUIDE, encoding='utf-8').read()
    colours = {}
    for letters, hexes in re.findall(r'^\| (`\w`(?: / `\w`)?)\s*\| (`#\w{6}`(?: / `#\w{6}`)?)', text, re.M):
        for letter, hex_ in zip(re.findall(r'`(\w)`', letters), re.findall(r'`(#\w{6})`', hexes)):
            colours[letter] = hex_
    grids = text[text.index('### The grids'):]
    steps = []
    for block in re.findall(r'```text\n(.*?)```', grids, re.S)[:2]:
        lines = block.splitlines()[2:]
        columns = None
        for line in lines:
            parts = line[4:].split('   ')
            if columns is None:
                columns = [[] for _ in parts]
            for k, part in enumerate(parts):
                columns[k].append((int(line[:2]), part))
        steps += columns
    if len(steps) != 8:
        sys.exit(f'found {len(steps)} steps in the grids of {GUIDE}, not 8')
    return steps, colours


def reference(args):
    steps, colours = guide_grids()
    strip = Image.new('RGBA', (256, 32), (0, 0, 0, 0))
    px = strip.load()
    for k, rows in enumerate(steps):
        for row, line in rows:
            for x, letter in enumerate(line):
                if letter != '.':
                    hex_ = colours[letter]
                    px[32 * k + 8 + x, row + 4] = tuple(int(hex_[i:i + 2], 16) for i in (1, 3, 5)) + (255,)
    os.makedirs(os.path.dirname(os.path.abspath(args.out)), exist_ok=True)
    strip.save(args.out)
    print(args.out)


# review


def review(args):
    steps = frames_of(args.sheet)
    ref = frames_of(args.ref) if args.ref else None
    front = Image.open(args.front).convert('RGBA') if args.front else None
    box = steps[0].getbbox()
    rest_top, rest_bottom = box[1], box[3] - 1
    scale, gap = 6, 14
    cell = 32 * scale
    width = 8 * cell + 9 * gap
    height = 40 + (2 if ref else 1) * (cell + 52) + 64 + 40
    image = Image.new('RGBA', (width, height), (30, 30, 30, 255))
    draw = ImageDraw.Draw(image)
    draw.text((gap, 10), f'{args.name}: 8 steps at {scale}x. Cyan: top of step 1. Yellow: under the feet of step 1.',
              font=font(18), fill=(235, 235, 235))

    def strip_row(frames, y0, label):
        for k, frame in enumerate(frames):
            x0 = gap + k * (cell + gap)
            draw.rectangle([x0, y0, x0 + cell - 1, y0 + cell - 1], fill=(0, 64, 64, 255))
            image.alpha_composite(frame.resize((cell, cell), Image.NEAREST), (x0, y0))
            overlay = Image.new('RGBA', image.size, (0, 0, 0, 0))
            lines = ImageDraw.Draw(overlay)
            for i in range(33):
                lines.line([x0 + i * scale, y0, x0 + i * scale, y0 + cell], fill=(0, 0, 0, 45))
                lines.line([x0, y0 + i * scale, x0 + cell, y0 + i * scale], fill=(0, 0, 0, 45))
            lines.line([x0, y0 + rest_top * scale, x0 + cell, y0 + rest_top * scale], fill=(90, 200, 255, 220), width=2)
            lines.line([x0, y0 + (rest_bottom + 1) * scale, x0 + cell, y0 + (rest_bottom + 1) * scale],
                       fill=(255, 220, 60, 220), width=2)
            image.alpha_composite(overlay)
            draw.text((x0, y0 + cell + 4), f'{label} {k + 1}: {PHASES[k]}', font=font(14), fill=(235, 235, 235))
            draw.text((x0, y0 + cell + 22), f'{DURATIONS[k]}/60 s, head {HEADS[k]}', font=font(12), fill=(190, 190, 190))

    y = 40
    strip_row(steps, y, 'step')
    y += cell + 52
    if ref:
        strip_row(ref, y, 'ref')
        y += cell + 52
    draw.rectangle([0, y, width, height], fill=GRASS)
    x = gap
    for frame in steps:
        image.alpha_composite(frame.resize((64, 64), Image.NEAREST), (x, y + 8))
        x += 70
    x += 10
    for frame in steps:
        image.alpha_composite(frame, (x, y + 24))
        x += 36
    if front:
        x += 20
        image.alpha_composite(front.resize((64, 64), Image.NEAREST), (x, y + 8))
        image.alpha_composite(front, (x + 70, y + 24))
    os.makedirs(args.out, exist_ok=True)
    image.save(os.path.join(args.out, f'{args.name}-sheet.png'))

    def gif(name, frames, delays, zoom, size=None, offsets=None):
        out = []
        for i, frame in enumerate(frames):
            canvas = Image.new('RGBA', size or (32 * zoom, 32 * zoom), GRASS)
            if offsets:
                ticks = ImageDraw.Draw(canvas)
                for tx in range(0, size[0] // zoom + 32, 32):
                    ticks.line([tx * zoom, 0, tx * zoom, size[1]], fill=(88, 150, 40, 255))
            canvas.alpha_composite(frame.resize((32 * zoom, 32 * zoom), Image.NEAREST),
                                   (offsets[i] * zoom if offsets else 0, 0))
            out.append(canvas.convert('RGB').convert('P', palette=Image.ADAPTIVE, colors=64))
        out[0].save(os.path.join(args.out, f'{args.name}{name}.gif'), save_all=True, append_images=out[1:],
                    duration=delays, loop=0, disposal=1)

    # GIF delays are in hundredths of a second: the 60 Hz frames are rounded to them
    gif('', steps, [30, 50, 30, 30, 30, 50, 30, 20], 4)
    gif('-slow', steps, [133, 200, 133, 133, 133, 200, 133, 67], 4)
    ticks = [k for k, n in enumerate(DURATIONS) for _ in range(n)] * 4
    offsets = [int(t * 1.5) for t in range(len(ticks))]
    size = ((offsets[-1] + 32) * 3, 32 * 3)
    gif('-moving', [steps[k] for k in ticks], 20, 3, size, offsets)
    gif('-moving-slow', [steps[k] for k in ticks], 67, 3, size, offsets)
    print(os.path.join(args.out, f'{args.name}-sheet.png'))


# frames


def frames(args):
    steps = frames_of(args.sheet)
    box = steps[0].getbbox()
    rest_top, rest_bottom = box[1], box[3] - 1
    scale, head = args.scale, 44
    os.makedirs(args.out, exist_ok=True)
    for k, frame in enumerate(steps):
        image = Image.new('RGBA', (32 * scale, 32 * scale + head), (30, 30, 30, 255))
        draw = ImageDraw.Draw(image)
        draw.text((10, 7), f'{k + 1}', font=font(26), fill=(255, 220, 60))
        draw.text((44, 13), f'{PHASES[k % 8]} · {DURATIONS[k % 8]}/60 s', font=font(18), fill=(235, 235, 235))
        image.paste(Image.new('RGBA', (32 * scale, 32 * scale), GRASS), (0, head))
        image.alpha_composite(frame.resize((32 * scale, 32 * scale), Image.NEAREST), (0, head))
        overlay = Image.new('RGBA', image.size, (0, 0, 0, 0))
        lines = ImageDraw.Draw(overlay)
        for i in range(33):
            lines.line([i * scale, head, i * scale, head + 32 * scale], fill=(0, 0, 0, 28))
            lines.line([0, head + i * scale, 32 * scale, head + i * scale], fill=(0, 0, 0, 28))
        lines.line([0, head + rest_top * scale, 32 * scale, head + rest_top * scale], fill=(90, 200, 255, 160), width=2)
        lines.line([0, head + (rest_bottom + 1) * scale, 32 * scale, head + (rest_bottom + 1) * scale],
                   fill=(255, 220, 60, 160), width=2)
        image.alpha_composite(overlay)
        image.save(os.path.join(args.out, f'{args.name}-frame-{k + 1}.png'))
    print(f'{len(steps)} frames in {args.out}')


# widget


def widget(args):
    images = frames_of(args.sheet)
    if args.still:
        images.append(Image.open(args.still).convert('RGBA'))
    boxes = [image.getbbox() for image in images if image.getbbox()]
    x0 = max(0, min(b[0] for b in boxes) - 1)
    y0 = max(0, min(b[1] for b in boxes) - 1)
    x1 = min(32, max(b[2] for b in boxes) + 1)
    y1 = min(32, max(b[3] for b in boxes) + 1)
    fw, fh = x1 - x0, y1 - y0
    letters = iter(string.ascii_letters + string.digits)
    palette = {}

    def rows(image):
        px = image.load()
        out = []
        for y in range(y0, y1):
            line = ''
            for x in range(x0, x1):
                c = px[x, y]
                if c[3] == 0:
                    line += '.'
                    continue
                hex_ = '#%02x%02x%02x' % c[:3]
                if hex_ not in palette:
                    palette[hex_] = next(letters)
                line += palette[hex_]
            out.append(line)
        return out

    grids = [rows(image) for image in images]
    pairs = [[letter, hex_] for hex_, letter in palette.items()]
    cells, gap = len(grids), 8
    cols = args.cols or cells
    nrows = -(-cells // cols)
    scale = args.scale or max(2, min(6, (712 - (cols - 1) * gap) // (cols * fw)))
    cw = fw * scale
    row_h = fh * scale + 50
    width, top = 760, 44
    height = top + nrows * row_h + 8
    labels = [f'{k + 1} {PHASES[k % 8]}' for k in range(len(images) - (1 if args.still else 0))]
    if args.still:
        labels.append(args.still_label)
    if args.labels:
        labels = args.labels.split('|')
    for text in [args.title] + labels:
        if "'" in text:
            sys.exit(f'no apostrophes in a title or label, they end the JSX string: {text}')
    code = ("export default () => { "
            f"const F = {json.dumps(grids)}; const P = new Map({json.dumps(pairs)}); "
            "const ink = 'var(--cds-text-primary)', quiet = 'var(--cds-text-secondary)', grass = '#68a830'; "
            "const runs = r => r.split('').reduce((acc, c, x) => { const last = acc.at(-1); "
            "if (last && last.c === c) { last.n += 1; } else { acc.push({c, x, n: 1}); } return acc; }, []); "
            "const pix = (f, x, y, s) => <g transform={`translate(${x} ${y}) scale(${s})`} shapeRendering='crispEdges'>"
            "{f.map((r, j) => runs(r).filter(u => u.c !== '.').map(u => <path key={`${j}-${u.x}`} "
            "d={`M${u.x} ${j}h${u.n}v1h-${u.n}z`} fill={P.get(u.c)}/>))}</g>; "
            f"return <svg viewBox='0 0 {width} {height}' role='img' aria-label='{args.title}' fontSize='13'>"
            f"<text data-claude-text-id='title' x='24' y='26' fontSize='15' fontWeight='600' fill={{ink}}>{args.title}</text>")
    for r in range(nrows):
        y = top + r * row_h
        k0, k1 = r * cols, min(cells, r * cols + cols)
        code += (f"<g data-claude-anchor='{args.slug}-row-{r + 1}'><rect x='16' y='{y - 8}' "
                 f"width='{(k1 - k0) * cw + (k1 - k0 - 1) * gap + 16}' height='{fh * scale + 16}' rx='8' fill={{grass}}/>"
                 "{F.slice(" + str(k0) + ", " + str(k1) + ").map((f, k) => <g key={k}>{pix(f, 24 + k * "
                 + str(cw + gap) + ", " + str(y) + ", " + str(scale) + ")}</g>)}</g>")
    for k, label in enumerate(labels):
        r, c = divmod(k, cols)
        code += (f"<text data-claude-text-id='{args.slug}-label-{k + 1}' x='{24 + c * (cw + gap) + cw // 2}' "
                 f"y='{top + r * row_h + fh * scale + 30}' textAnchor='middle' fontSize='12' fill={{quiet}}>{label}</text>")
    print(code + "</svg>; };")


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    commands = parser.add_subparsers(dest='command', required=True)
    p = commands.add_parser('reference', help="Link's walk to the right, from the guide's grids, as a 256x32 sheet")
    p.add_argument('--out', required=True, help='the PNG to write')
    p.set_defaults(run=reference)
    p = commands.add_parser('review', help='a review sheet and GIFs of a walk')
    p.add_argument('sheet')
    p.add_argument('--out', required=True, help='the folder to write to')
    p.add_argument('--name', required=True, help='the prefix of the files, e.g. hero-walk-right-v1')
    p.add_argument('--ref', help="a reference walk to show under it, e.g. Link's from 'reference'")
    p.add_argument('--front', help="the unit's front sprite, to compare at 1x and 2x")
    p.set_defaults(run=review)
    p = commands.add_parser('frames', help='one numbered image per frame')
    p.add_argument('sheet')
    p.add_argument('--out', required=True, help='the folder to write to')
    p.add_argument('--name', required=True, help='the prefix of the files')
    p.add_argument('--scale', type=int, default=8)
    p.set_defaults(run=frames)
    p = commands.add_parser('widget', help='a Claude Docs widget module showing the frames still')
    p.add_argument('sheet')
    p.add_argument('--title', required=True, help='the finding, e.g. "Round 2: a softer hat" (no apostrophes)')
    p.add_argument('--slug', required=True, help='a short id for the anchors and labels, e.g. walk-v2')
    p.add_argument('--still', help='a 32x32 sprite to add after the frames, e.g. the front sprite')
    p.add_argument('--still-label', default='front')
    p.add_argument('--labels', help='labels separated by |, in place of "1 passing", ...')
    p.add_argument('--cols', type=int, default=0, help='frames per row (default: all in one row)')
    p.add_argument('--scale', type=int, default=0, help='pixels per sprite pixel (default: the biggest that fits)')
    p.set_defaults(run=widget)
    args = parser.parse_args()
    args.run(args)


if __name__ == '__main__':
    main()
