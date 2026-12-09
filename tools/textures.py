#!/usr/bin/env python3
"""Generates the mod's textures. Everything is drawn from code with a fixed seed, so the art is original, easy to
tweak and reproducible. Run from the repository root:  python3 tools/textures.py

Entity textures follow the box layouts in client/model/ResonantQuadrupedModel.java: each box is unwrapped the
vanilla way (top and bottom above, then the four sides in a strip), and each face is painted on its own.
"""
import math
import os
import random

from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'common', 'src', 'main', 'resources', 'assets',
                    'elemental_resonance', 'textures')

ELEMENTS = {
    'ember': [(74, 22, 10), (168, 52, 14), (255, 106, 26), (255, 186, 80), (255, 240, 190)],
    'terra': [(52, 38, 20), (101, 76, 38), (156, 122, 60), (204, 172, 104), (240, 222, 170)],
    'tide': [(14, 34, 80), (24, 74, 150), (46, 134, 222), (120, 196, 250), (220, 244, 255)],
    'frost': [(40, 78, 110), (88, 150, 190), (159, 227, 255), (206, 244, 255), (250, 255, 255)],
    'gale': [(52, 96, 72), (110, 170, 130), (170, 226, 186), (210, 247, 220), (250, 255, 250)],
    'volt': [(90, 70, 10), (170, 140, 20), (247, 224, 60), (255, 244, 150), (255, 255, 235)],
}
RESONITE = [(40, 24, 64), (82, 50, 124), (140, 92, 200), (197, 155, 255), (240, 225, 255)]
STONE = [(88, 88, 88), (106, 106, 106), (122, 122, 122), (138, 138, 138)]
DEEPSLATE = [(44, 44, 50), (58, 58, 64), (72, 72, 78), (86, 86, 92)]


def clamp(v):
    return max(0, min(255, int(v)))


def shade(c, f):
    return tuple(clamp(x * f) for x in c[:3])


def mix(a, b, t):
    return tuple(clamp(a[i] + (b[i] - a[i]) * t) for i in range(3))


def save(img, path):
    full = os.path.join(ROOT, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    img.save(full)


def noise_fill(img, palette, rng, x0=0, y0=0, w=None, h=None, weights=None):
    w = w or img.width
    h = h or img.height
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            c = rng.choices(palette, weights=weights)[0] if weights else rng.choice(palette)
            img.putpixel((x, y), (*c, 255))


# ---------------------------------------------------------------- items

def shard(name, pal, seed):
    rng = random.Random(seed)
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    # A leaning crystal with a lit edge and a dark edge.
    for y in range(1, 15):
        t = (y - 1) / 13.0
        cx = 8 + (t - 0.5) * 3
        half = 1.2 + 2.6 * math.sin(math.pi * min(1.0, t * 1.15))
        for x in range(16):
            d = x - cx
            if abs(d) <= half:
                rel = (d + half) / (2 * half + 1e-6)
                idx = 1 if rel < 0.25 else 3 if rel > 0.7 else 2
                c = pal[idx]
                if rng.random() < 0.12:
                    c = pal[min(4, idx + 1)]
                img.putpixel((x, y), (*c, 255))
    for x, y in [(7, 3), (8, 5), (9, 8), (8, 10)]:
        if img.getpixel((x, y))[3]:
            img.putpixel((x, y), (*pal[4], 255))
    outline(img, pal[0])
    save(img, f'item/{name}.png')


def outline(img, colour):
    w, h = img.size
    src = img.copy()
    for y in range(h):
        for x in range(w):
            if src.getpixel((x, y))[3]:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < w and 0 <= ny < h and src.getpixel((nx, ny))[3]:
                    img.putpixel((x, y), (*colour, 255))
                    break


def blob(name, base, accent, seed, radius=5.5, sparkle=None):
    rng = random.Random(seed)
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    bumps = [(8 + rng.uniform(-2, 2), 8 + rng.uniform(-2, 2), radius * rng.uniform(0.6, 0.9)) for _ in range(4)]
    for y in range(16):
        for x in range(16):
            inside = any((x - bx) ** 2 + (y - by) ** 2 <= r * r for bx, by, r in bumps)
            if inside:
                light = 1.15 - (x + y) / 30.0
                c = shade(rng.choice(base[1:4]), light)
                if rng.random() < 0.15:
                    c = accent[rng.randrange(len(accent))]
                img.putpixel((x, y), (*c, 255))
    if sparkle:
        for _ in range(3):
            x, y = rng.randrange(5, 11), rng.randrange(5, 11)
            if img.getpixel((x, y))[3]:
                img.putpixel((x, y), (*sparkle, 255))
    outline(img, base[0])
    save(img, f'item/{name}.png')


def scale_item():
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    pal = ELEMENTS['ember']
    for y in range(2, 15):
        for x in range(2, 15):
            dx, dy = (x - 8) / 6.0, (y - 7) / 7.0
            if dx * dx + dy * dy <= 1.0 and y <= 13 - abs(x - 8) // 3:
                ring = int((dy + 1) * 3) % 2
                c = pal[1] if ring else pal[2]
                if abs(x - 8) <= 1 and y < 12:
                    c = pal[3]
                img.putpixel((x, y), (*c, 255))
    outline(img, (40, 14, 6))
    save(img, 'item/cinder_scale.png')


def fang():
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    pal = ELEMENTS['frost']
    for i in range(12):
        t = i / 11.0
        cx = 5 + 6 * t
        cy = 2 + 12 * t - 3 * math.sin(math.pi * t)
        width = 2.4 * (1 - t) + 0.6
        for y in range(16):
            for x in range(16):
                if (x - cx) ** 2 + (y - cy) ** 2 <= width * width:
                    c = pal[4] if x < cx else pal[3] if t < 0.7 else pal[2]
                    img.putpixel((x, y), (*c, 255))
    outline(img, pal[0])
    save(img, 'item/rime_fang.png')


def spawn_egg(name, base, spots, seed):
    rng = random.Random(seed)
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            dx = (x - 7.5) / 5.5
            dy = (y - 8.5) / 7.0 if y > 7 else (y - 8.5) / 7.8
            if dx * dx + dy * dy <= 1.0:
                c = shade(base, 1.15 - (x + y) / 32.0)
                img.putpixel((x, y), (*c, 255))
    for _ in range(7):
        x, y = rng.randrange(4, 12), rng.randrange(3, 14)
        for px, py in ((x, y), (x + 1, y), (x, y + 1)):
            if 0 <= px < 16 and 0 <= py < 16 and img.getpixel((px, py))[3]:
                img.putpixel((px, py), (*spots, 255))
    outline(img, shade(base, 0.35))
    save(img, f'item/{name}_spawn_egg.png')


# ---------------------------------------------------------------- blocks

def ore(name, ground, seed):
    rng = random.Random(seed)
    img = Image.new('RGBA', (16, 16))
    noise_fill(img, ground, rng)
    for _ in range(4):
        cx, cy = rng.randrange(2, 14), rng.randrange(2, 14)
        for dx, dy in ((0, 0), (1, 0), (0, 1), (-1, 0), (0, -1), (1, 1)):
            if rng.random() < 0.8:
                x, y = (cx + dx) % 16, (cy + dy) % 16
                img.putpixel((x, y), (*RESONITE[2 + (dx + dy > 0)], 255))
        img.putpixel((cx, cy), (*RESONITE[4], 255))
    save(img, f'block/{name}.png')


def rimewool():
    rng = random.Random(41)
    img = Image.new('RGBA', (16, 16))
    pal = [(214, 236, 245), (228, 244, 250), (240, 250, 255), (196, 222, 236)]
    for y in range(16):
        for x in range(16):
            c = pal[(x // 2 + y // 3 + rng.randrange(2)) % 4]
            img.putpixel((x, y), (*c, 255))
    save(img, 'block/rimewool.png')


# ---------------------------------------------------------------- biome blocks

def cinder_ash():
    rng = random.Random(81)
    img = Image.new('RGBA', (16, 16))
    noise_fill(img, [(70, 66, 64), (84, 78, 74), (96, 90, 86), (60, 56, 56)], rng, weights=[3, 4, 2, 2])
    for _ in range(5):
        x, y = rng.randrange(16), rng.randrange(16)
        img.putpixel((x, y), (*ELEMENTS['ember'][1 + rng.randrange(2)], 255))
    save(img, 'block/cinder_ash.png')


def smouldering_vent():
    rng = random.Random(82)
    pal = ELEMENTS['ember']
    side = Image.new('RGBA', (16, 16))
    noise_fill(side, [(40, 36, 38), (52, 46, 48), (30, 28, 30)], rng)
    for x in range(16):
        for y in range(16):
            if (x * 3 + y * 5 + rng.randrange(3)) % 11 == 0:
                side.putpixel((x, y), (*pal[1 + rng.randrange(2)], 255))
    save(side, 'block/smouldering_vent.png')
    top = Image.new('RGBA', (16, 16))
    noise_fill(top, [(40, 36, 38), (52, 46, 48), (30, 28, 30)], rng)
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 2.2:
                top.putpixel((x, y), (*pal[4 if d < 1 else 3], 255))
            elif d < 4.0:
                top.putpixel((x, y), (*pal[2 if rng.random() < 0.7 else 1], 255))
            elif d < 5.0 and rng.random() < 0.4:
                top.putpixel((x, y), (*pal[1], 255))
    save(top, 'block/smouldering_vent_top.png')


def flower(name, stem, petals, centre, seed):
    rng = random.Random(seed)
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(8, 16):
        img.putpixel((7 + (y % 3 == 0), y), (*stem, 255))
    for x, y in ((6, 12), (5, 11), (9, 13), (10, 12)):
        img.putpixel((x, y), (*stem, 255))
    for y in range(2, 9):
        for x in range(4, 12):
            d = math.hypot(x - 7.5, (y - 5) * 1.2)
            if d < 3.6 and rng.random() < 0.95:
                img.putpixel((x, y), (*petals[min(len(petals) - 1, int(d))], 255))
    img.putpixel((7, 5), (*centre, 255))
    img.putpixel((8, 5), (*centre, 255))
    save(img, f'block/{name}.png')


def rimeglass():
    rng = random.Random(83)
    pal = ELEMENTS['frost']
    img = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            c = pal[2] if (x + y) % 7 else pal[3]
            img.putpixel((x, y), (*c, 150 + rng.randrange(40)))
    for i in range(16):
        img.putpixel((i, 0), (*pal[4], 230))
        img.putpixel((0, i), (*pal[4], 230))
        img.putpixel((i, 15), (*pal[1], 230))
        img.putpixel((15, i), (*pal[1], 230))
    for i in range(3, 9):
        img.putpixel((i, 12 - i), (*pal[4], 220))
    save(img, 'block/rimeglass.png')


def rimeglass_cluster():
    pal = ELEMENTS['frost']
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for cx, top, half in ((4, 6, 1), (8, 1, 2), (12, 7, 1)):
        for y in range(top, 16):
            for x in range(cx - half, cx + half + 1):
                c = pal[4] if x == cx - half else pal[3] if x == cx else pal[2]
                img.putpixel((x, y), (*c, 255))
    save(img, 'block/rimeglass_cluster.png')


# ---------------------------------------------------------------- Heartstones and Lodestars

def heartstone(element, seed):
    """A faceted gem with a bright heart, glowing in its element's colours."""
    rng = random.Random(seed)
    pal = ELEMENTS[element]
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(2, 15):
        for x in range(2, 15):
            # A diamond (rhombus) with a flat top: |dx|/6 + |dy - 1|/6.5 <= 1
            dx, dy = x - 8, y - 8
            if abs(dx) / 6.0 + abs(dy) / 6.5 > 1.0:
                continue
            light = 1.2 - (x + y) / 26.0
            facet = 3 if (dx < 0) == (dy < 0) else 2
            c = shade(pal[facet], light)
            if abs(dx) + abs(dy) <= 2:
                c = pal[4]
            elif rng.random() < 0.08:
                c = pal[3]
            img.putpixel((x, y), (*c, 255))
    outline(img, pal[0])
    save(img, f'item/{element}_heartstone.png')


def lodestar(element, frames=32):
    """A compass face rimmed in the element's colours. Frame i's needle is turned i/frames of a full turn clockwise
    from straight up, matching the compass angle the item model selects it for."""
    pal = ELEMENTS[element]
    rim = [RESONITE[1], RESONITE[2]]
    for i in range(frames):
        img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - 7.5, y - 7.5)
                if d <= 6.6:
                    img.putpixel((x, y), (*(pal[0] if d > 5.4 else mix(pal[0], (20, 18, 26), 0.6)), 255))
                if 5.4 < d <= 6.6:
                    img.putpixel((x, y), (*rim[(x + y) % 2], 255))
        # Four tick marks.
        for tx, ty in ((7, 2), (8, 2), (7, 13), (8, 13), (2, 7), (2, 8), (13, 7), (13, 8)):
            img.putpixel((tx, ty), (*RESONITE[3], 255))
        angle = 2 * math.pi * i / frames
        sx, sy = math.sin(angle), -math.cos(angle)
        for step in range(0, 9):
            t = step / 2.0
            x, y = int(round(7.5 + sx * t)), int(round(7.5 + sy * t))
            img.putpixel((x, y), (*(pal[4] if step > 5 else pal[2]), 255))
            # The tail, dim.
            x, y = int(round(7.5 - sx * t * 0.6)), int(round(7.5 - sy * t * 0.6))
            if step <= 4:
                img.putpixel((x, y), (*pal[1], 255))
        img.putpixel((7, 7), (*RESONITE[4], 255))
        img.putpixel((8, 8), (*RESONITE[4], 255))
        save(img, f'item/{element}_lodestar_{i:02d}.png')


# ---------------------------------------------------------------- villagers and bounty boards

def entity_kin(name, skin, robe, trim, eye, hair, seed):
    """Villager-shaped people (vanilla's villager box layout), in their land's colours."""
    rng = random.Random(seed)
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))

    def face(img, x0, y0, fw, fh, rng):
        flat(skin)(img, x0, y0, fw, fh, rng)
        for x in range(x0, x0 + fw):
            for y in range(y0, y0 + 2):
                img.putpixel((x, y), (*rng.choice(hair), 255))
        for ex in (x0 + 1, x0 + fw - 2):
            img.putpixel((ex, y0 + 4), (*eye, 255))
            img.putpixel((ex + (1 if ex < x0 + 4 else -1), y0 + 4), (240, 240, 240, 255))

    def robe_face(img, x0, y0, fw, fh, rng):
        flat(robe)(img, x0, y0, fw, fh, rng)
        for x in range(x0, x0 + fw):
            img.putpixel((x, y0 + fh - 1), (*trim, 255))
        mid = x0 + fw // 2
        for y in range(y0, y0 + fh):
            if (y - y0) % 3 == 0:
                img.putpixel((mid, y), (*trim, 255))

    paint_box(img, 0, 0, 8, 10, 8, {'*': flat(skin), 'top': flat(hair), 'front': face}, rng)
    paint_box(img, 24, 0, 2, 4, 2, {'*': flat(skin, 0.9)}, rng)
    paint_box(img, 16, 20, 8, 12, 6, {'*': flat(robe), 'front': robe_face}, rng)
    paint_box(img, 0, 38, 8, 20, 6, {'*': robe_face}, rng)
    paint_box(img, 44, 22, 4, 8, 4, {'*': flat(robe, 0.9)}, rng)
    paint_box(img, 40, 38, 8, 4, 4, {'*': flat(robe, 0.85), 'front': flat([trim])}, rng)
    paint_box(img, 0, 22, 4, 12, 4, {'*': flat(robe, 0.75)}, rng)
    save(img, f'entity/{name}.png')


def bounty_board(element, wood, paper_tint, seed):
    rng = random.Random(seed)
    pal = ELEMENTS[element]
    img = Image.new('RGBA', (16, 16))
    noise_fill(img, wood, rng)
    for x in range(16):
        img.putpixel((x, 0), (*shade(wood[0], 0.7), 255))
        img.putpixel((x, 15), (*shade(wood[0], 0.7), 255))
    # Pinned notices.
    for (x0, y0, w, h) in ((2, 2, 5, 6), (9, 3, 5, 5), (4, 9, 6, 5)):
        for y in range(y0, y0 + h):
            for x in range(x0, x0 + w):
                c = mix(paper_tint, (255, 255, 255), 0.5 if (y - y0) % 2 else 0.2)
                if (y - y0) % 2 == 1 and x0 < x < x0 + w - 1 and rng.random() < 0.7:
                    c = (70, 60, 50)
                img.putpixel((x, y), (*c, 255))
        img.putpixel((x0 + w // 2, y0), (*pal[2], 255))
    save(img, f'block/{element}_bounty_board.png')


def bench():
    rng = random.Random(7)
    top = Image.new('RGBA', (16, 16))
    noise_fill(top, [(150, 150, 150), (160, 160, 160), (170, 170, 170)], rng)
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if 4.2 <= d <= 5.6:
                top.putpixel((x, y), (*RESONITE[3 if (x + y) % 3 else 2], 255))
            elif d < 2.0:
                top.putpixel((x, y), (*RESONITE[4], 255))
            if x in (0, 15) or y in (0, 15):
                top.putpixel((x, y), (184, 108, 72, 255))
    save(top, 'block/attunement_bench_top.png')
    side = Image.new('RGBA', (16, 16))
    noise_fill(side, STONE, rng)
    for x in range(16):
        for y in (4, 5):
            side.putpixel((x, y), (*((196, 118, 80) if y == 4 else (160, 90, 60)), 255))
        if x % 5 == 2:
            side.putpixel((x, 9), (*RESONITE[3], 255))
    save(side, 'block/attunement_bench_side.png')
    bottom = Image.new('RGBA', (16, 16))
    noise_fill(bottom, STONE, rng)
    save(bottom, 'block/attunement_bench_bottom.png')


def shrine(element, seed):
    pal = ELEMENTS[element]
    stone = DEEPSLATE if element == 'ember' else [(176, 196, 210), (190, 210, 222), (204, 222, 232), (216, 232, 240)]
    for active in (False, True):
        rng = random.Random(seed)
        side = Image.new('RGBA', (16, 16))
        noise_fill(side, stone, rng)
        for y in range(16):
            for x in (0, 15):
                side.putpixel((x, y), (*shade(stone[0], 0.8), 255))
        rune = [(7, 3), (8, 3), (6, 4), (9, 4), (7, 5), (8, 5), (7, 6), (8, 6), (7, 7), (8, 7), (5, 8), (10, 8),
                (6, 9), (9, 9), (7, 10), (8, 10), (7, 11), (8, 11), (7, 12), (8, 12)]
        for x, y in rune:
            c = pal[3] if active else pal[1]
            side.putpixel((x, y), (*c, 255))
        if active:
            for x, y in rune[::3]:
                side.putpixel((x, y), (*pal[4], 255))
        top = Image.new('RGBA', (16, 16))
        noise_fill(top, stone, rng)
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - 7.5, y - 7.5)
                if d < 3.5:
                    top.putpixel((x, y), (*(pal[3] if active else pal[1]), 255))
                if d < 1.5 and active:
                    top.putpixel((x, y), (*pal[4], 255))
        suffix = '_active' if active else ''
        save(side, f'block/{element}_shrine{suffix}.png')
        save(top, f'block/{element}_shrine_top{suffix}.png')


# ---------------------------------------------------------------- entities

def paint_box(img, u, v, w, h, d, faces, rng):
    """faces: dict face -> callable(img, x0, y0, fw, fh, rng)."""
    regions = {
        'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d),
        'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h),
        'left': (u + d + w, v + d, d, h), 'back': (u + d + w + d, v + d, w, h),
    }
    for face, (x0, y0, fw, fh) in regions.items():
        painter = faces.get(face, faces.get('*'))
        if painter and fw > 0 and fh > 0:
            painter(img, int(x0), int(y0), int(fw), int(fh), rng)


def flat(palette, factor=1.0):
    def p(img, x0, y0, fw, fh, rng):
        for y in range(y0, y0 + fh):
            for x in range(x0, x0 + fw):
                img.putpixel((x, y), (*shade(rng.choice(palette), factor), 255))
    return p


def with_eyes(base, eye, eye_y=None, gap=None):
    def p(img, x0, y0, fw, fh, rng):
        base(img, x0, y0, fw, fh, rng)
        ey = y0 + (eye_y if eye_y is not None else fh // 3)
        g = gap if gap is not None else max(1, fw // 4)
        for ex in (x0 + g, x0 + fw - 1 - g):
            img.putpixel((ex, ey), (*eye, 255))
    return p


def shell(img, x0, y0, fw, fh, rng):
    pal = ELEMENTS['ember']
    for y in range(y0, y0 + fh):
        for x in range(x0, x0 + fw):
            lx, ly = x - x0, y - y0
            plate = (lx // 4 + ly // 3) % 2
            c = (60, 40, 32) if plate else (84, 56, 40)
            if lx % 4 == 0 or ly % 3 == 0:
                c = pal[2] if rng.random() < 0.25 else pal[1]
            img.putpixel((x, y), (*c, 255))


def entity_tortoise():
    rng = random.Random(101)
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    skin = [(96, 78, 64), (110, 90, 72), (84, 66, 54)]
    paint_box(img, 0, 0, 12, 8, 14, {'*': shell, 'bottom': flat([(150, 120, 80), (140, 110, 74)])}, rng)
    paint_box(img, 0, 22, 8, 2, 10, {'*': shell}, rng)
    paint_box(img, 36, 22, 5, 5, 5, {'*': flat(skin), 'front': with_eyes(flat(skin), ELEMENTS['ember'][3], 1, 1)}, rng)
    paint_box(img, 0, 34, 4, 3, 4, {'*': flat(skin, 0.9)}, rng)
    save(img, 'entity/kilnback_tortoise.png')


def entity_frostfleece():
    rng = random.Random(202)
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    hide = [(120, 140, 156), (110, 130, 146), (130, 150, 164)]
    wool = [(220, 238, 246), (232, 246, 252), (206, 228, 240), (244, 252, 255)]
    paint_box(img, 0, 0, 8, 7, 14, {'*': flat(hide)}, rng)
    paint_box(img, 0, 21, 10, 10, 16, {'*': flat(wool)}, rng)
    paint_box(img, 0, 47, 6, 6, 6, {'*': flat(hide), 'front': with_eyes(flat(hide), (20, 30, 40), 2, 1)}, rng)
    paint_box(img, 24, 47, 1, 3, 1, {'*': flat([(200, 230, 245), (180, 220, 240)])}, rng)
    paint_box(img, 44, 0, 4, 8, 4, {'*': flat([(96, 112, 126), (106, 122, 136)])}, rng)
    save(img, 'entity/frostfleece.png')


def entity_slag_crawler():
    rng = random.Random(303)
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    pal = ELEMENTS['ember']
    crust = [(46, 34, 30), (58, 42, 36), (36, 28, 26)]

    def molten(img, x0, y0, fw, fh, rng):
        for y in range(y0, y0 + fh):
            for x in range(x0, x0 + fw):
                c = rng.choice(crust)
                if rng.random() < 0.22:
                    c = pal[2] if rng.random() < 0.7 else pal[3]
                img.putpixel((x, y), (*c, 255))
    paint_box(img, 0, 0, 8, 4, 16, {'*': molten}, rng)
    paint_box(img, 0, 20, 2, 2, 12, {'*': flat([pal[2], pal[3], pal[1]])}, rng)
    paint_box(img, 28, 20, 6, 4, 5, {'*': molten, 'front': with_eyes(molten, pal[4], 1, 1)}, rng)
    paint_box(img, 50, 20, 2, 3, 2, {'*': flat(crust)}, rng)
    save(img, 'entity/slag_crawler.png')


def entity_rime_stalker():
    rng = random.Random(404)
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    pal = ELEMENTS['frost']
    pelt = [(186, 214, 228), (170, 200, 218), (200, 226, 238)]
    paint_box(img, 0, 0, 7, 6, 16, {'*': flat(pelt), 'bottom': flat([(140, 170, 190)])}, rng)
    paint_box(img, 0, 22, 2, 3, 10, {'*': flat([pal[2], pal[3], pal[4]])}, rng)
    paint_box(img, 24, 22, 6, 6, 7, {'*': flat(pelt), 'front': with_eyes(flat(pelt), (40, 120, 220), 2, 1)}, rng)
    paint_box(img, 24, 35, 4, 3, 3, {'*': flat([(150, 180, 200), (160, 190, 210)])}, rng)
    paint_box(img, 0, 35, 3, 11, 3, {'*': flat([(150, 180, 200), (140, 170, 192)])}, rng)
    save(img, 'entity/rime_stalker.png')


def main():
    for i, (element, pal) in enumerate(ELEMENTS.items()):
        shard(f'{element}_shard', pal, 10 + i)
    blob('raw_resonite', RESONITE, [RESONITE[3]], 31, sparkle=RESONITE[4])
    blob('slag_core', [(30, 20, 18), (60, 40, 32), (80, 50, 36), (100, 60, 40)], [ELEMENTS['ember'][2], ELEMENTS['ember'][3]], 32,
         radius=5.0, sparkle=ELEMENTS['ember'][4])
    scale_item()
    fang()
    heartstone('ember', 91)
    heartstone('frost', 92)
    lodestar('ember')
    lodestar('frost')
    entity_kin('emberkin', [(120, 74, 52), (132, 82, 58), (110, 68, 48)], [(110, 32, 18), (124, 38, 20), (98, 28, 16)],
               ELEMENTS['ember'][3], ELEMENTS['ember'][2], [(30, 24, 22), (40, 30, 26)], 111)
    entity_kin('rimekin', [(214, 196, 184), (224, 206, 194), (204, 186, 176)], [(214, 232, 242), (226, 240, 248), (200, 222, 236)],
               ELEMENTS['frost'][1], (40, 120, 220), [(240, 248, 255), (220, 232, 242)], 112)
    bounty_board('ember', [(54, 40, 34), (62, 46, 38), (48, 36, 30)], (230, 200, 160), 113)
    bounty_board('frost', [(110, 84, 58), (120, 92, 64), (100, 78, 54)], (220, 236, 246), 114)
    cinder_ash()
    smouldering_vent()
    flower('emberbloom', (70, 52, 30), [ELEMENTS['ember'][4], ELEMENTS['ember'][3], ELEMENTS['ember'][2], ELEMENTS['ember'][1]],
           (255, 255, 220), 84)
    flower('frostbell', (90, 130, 140), [ELEMENTS['frost'][4], ELEMENTS['frost'][3], ELEMENTS['frost'][2], ELEMENTS['frost'][1]],
           (40, 120, 220), 85)
    rimeglass()
    rimeglass_cluster()
    ore('resonite_ore', STONE, 61)
    ore('deepslate_resonite_ore', DEEPSLATE, 62)
    rimewool()
    bench()
    shrine('ember', 71)
    shrine('frost', 72)
    entity_tortoise()
    entity_frostfleece()
    entity_slag_crawler()
    entity_rime_stalker()


if __name__ == '__main__':
    main()
