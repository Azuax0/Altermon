"""Build the three 2D Echoes maps from the game's original Tiled atlas.

Run with Python 3. Optional --preview requires Pillow and writes to target/maps.
The generator is deterministic; it never touches saves or the original maps.
"""
import json
from pathlib import Path
import random
import sys

ROOT = Path(__file__).resolve().parents[1]
MAPS = ROOT / 'src/main/resources/maps'
SOURCES = {n: json.loads((MAPS / f'{n}.json').read_text(encoding='utf-8'))
           for n in ('Rheine', 'Epitown')}


class Map:
    def __init__(self, name, width, height, floor):
        self.name, self.w, self.h = name, width, height
        self.layers = {n: [0] * (width * height) for n in
                       ('Sol', 'Eau', 'Chemins', 'Vegetation', 'Batiments', 'Details',
                        'HAUTE_HERBE', 'COLLISION')}
        self.rect('Sol', 0, 0, width - 1, height - 1, floor)
        self.rect('COLLISION', 0, 0, width - 1, 0, 1)
        self.rect('COLLISION', 0, height - 1, width - 1, height - 1, 1)
        self.rect('COLLISION', 0, 0, 0, height - 1, 1)
        self.rect('COLLISION', width - 1, 0, width - 1, height - 1, 1)

    def rect(self, layer, x0, y0, x1, y1, gid):
        data = self.layers.setdefault(layer, [0] * (self.w * self.h))
        for y in range(max(0, y0), min(self.h - 1, y1) + 1):
            for x in range(max(0, x0), min(self.w - 1, x1) + 1):
                data[y * self.w + x] = gid

    def copy(self, source, names, region, dest, layer='Batiments', solid=True):
        src = SOURCES[source]
        x0, y0, x1, y1 = region
        dx, dy = dest
        for name in names:
            tiles = next(l['data'] for l in src['layers'] if l['name'] == name)
            for y in range(y0, y1 + 1):
                for x in range(x0, x1 + 1):
                    gid = tiles[y * src['width'] + x]
                    if gid:
                        self.rect(layer, dx + x - x0, dy + y - y0,
                                  dx + x - x0, dy + y - y0, gid)
        if solid:
            self.rect('COLLISION', dx, dy, dx + x1 - x0, dy + y1 - y0, 1)

    def tree(self, x, y):
        self.copy('Epitown', ['ARBRES'], (11, 16, 13, 19), (x, y), 'Vegetation')

    def path(self, points, gid=2243, radius=1):
        for (ax, ay), (bx, by) in zip(points, points[1:]):
            self.rect('Chemins', min(ax, bx) - radius, min(ay, by) - radius,
                      max(ax, bx) + radius, max(ay, by) + radius, gid)

    def grass(self, x0, y0, x1, y1):
        self.rect('Sol', x0, y0, x1, y1, 2802)
        self.rect('Vegetation', x0, y0, x1, y1, 2944)
        self.rect('HAUTE_HERBE', x0, y0, x1, y1, 2944)

    def trigger(self, name, rect):
        self.rect(name, *rect, 1)
        self.rect('COLLISION', *rect, 0)

    def flowers(self, rect, seed):
        rng = random.Random(seed)
        x0, y0, x1, y1 = rect
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                i = y * self.w + x
                if not any(self.layers[l][i] for l in ('Chemins', 'Vegetation', 'Batiments', 'COLLISION')) and rng.random() < .18:
                    self.rect('Details', x, y, x, y, rng.choice([2803, 2812]))

    def write(self):
        layers = []
        for i, (name, data) in enumerate(self.layers.items(), 1):
            layers.append(dict(id=i, name=name, type='tilelayer', width=self.w,
                               height=self.h, x=0, y=0, opacity=1,
                               visible=not (name == 'COLLISION' or name.startswith('TP_')),
                               properties=[dict(name='overlay', type='bool', value=False)], data=data))
        doc = dict(type='map', version='1.10', tiledversion='1.11.2', orientation='orthogonal',
                   renderorder='right-down', infinite=False, width=self.w, height=self.h,
                   tilewidth=16, tileheight=16, nextlayerid=len(layers) + 1, nextobjectid=1,
                   layers=layers, tilesets=[dict(firstgid=1, source='BigTileset.tsx')])
        (MAPS / f'{self.name}.json').write_text(json.dumps(doc, ensure_ascii=False, indent=1) + '\n', encoding='utf-8')
        if '--preview' in sys.argv:
            self.preview(layers)

    def preview(self, layers):
        from PIL import Image
        atlas = Image.open(MAPS / 'BigTileset.png').convert('RGBA')
        out = Image.new('RGBA', (self.w * 16, self.h * 16))
        for layer in layers:
            if not layer['visible'] or layer['name'] == 'HAUTE_HERBE':
                continue
            for i, gid in enumerate(layer['data']):
                if gid:
                    tx, ty = (gid - 1) % 140 * 16, (gid - 1) // 140 * 16
                    out.alpha_composite(atlas.crop((tx, ty, tx + 16, ty + 16)), (i % self.w * 16, i // self.w * 16))
        folder = ROOT / 'target/maps'
        folder.mkdir(parents=True, exist_ok=True)
        out.resize((self.w * 24, self.h * 24), Image.Resampling.NEAREST).save(folder / f'{self.name}.png')


def port():
    m = Map('PortBoucle', 40, 30, 2255)
    m.rect('Eau', 0, 22, 39, 29, 3652)
    m.rect('Eau', 0, 0, 2, 29, 3652)
    m.rect('COLLISION', 0, 22, 39, 29, 1)
    m.rect('COLLISION', 0, 0, 2, 29, 1)
    m.path([(20, 0), (20, 21)], 2305)
    m.path([(4, 15), (39, 15)], 2305)
    m.path([(10, 11), (10, 15)], 2305)
    m.path([(29, 11), (29, 15)], 2305)
    # The port's healer and supplier stand just outside the familiar red/blue buildings.
    m.copy('Rheine', ['Batiments'], (41, 18, 45, 23), (8, 6))
    m.copy('Rheine', ['Batiments'], (34, 18, 38, 23), (27, 6))
    m.copy('Rheine', ['Batiments'], (37, 7, 40, 12), (5, 1))
    m.copy('Rheine', ['Batiments'], (44, 7, 47, 12), (32, 1))
    m.rect('Chemins', 18, 21, 22, 27, 8160)
    m.rect('COLLISION', 18, 21, 22, 27, 0)
    m.rect('Details', 18, 22, 18, 27, 7879)
    m.rect('Details', 22, 22, 22, 27, 7881)
    m.rect('COLLISION', 18, 22, 18, 27, 1)
    m.rect('COLLISION', 22, 22, 22, 27, 1)
    m.tree(14, 5)
    m.tree(23, 5)
    m.grass(5, 18, 11, 20)
    m.grass(29, 18, 35, 20)
    m.flowers((4, 7, 36, 20), 14)
    m.trigger('TP_RHEINE', (39, 14, 39, 15))
    m.trigger('TP_BOIS_MEMOIRE', (19, 0, 20, 0))
    return m


def woods():
    m = Map('BoisMemoire', 42, 36, 2802)
    m.path([(20, 35), (20, 27), (14, 27), (14, 18), (25, 18), (25, 10), (20, 10), (20, 0)])
    m.path([(25, 9), (33, 9)])
    m.path([(14, 24), (7, 24)])
    for x in range(0, 42, 3):
        if x not in (18, 21):
            m.tree(x, 0)
            m.tree(x, 32)
    for y in range(4, 32, 4):
        m.tree(0, y)
        m.tree(39, y)
    for x, y in [(5, 4), (10, 5), (14, 4), (24, 2), (29, 1), (34, 2),
                 (4, 18), (8, 17), (5, 27), (9, 29), (25, 24), (29, 22),
                 (33, 25), (26, 29), (32, 30), (33, 14), (29, 16)]:
        m.tree(x, y)
    m.rect('Sol', 4, 10, 10, 16, 2243)
    m.rect('Eau', 5, 11, 9, 15, 3681)
    m.rect('COLLISION', 5, 11, 9, 15, 1)
    m.grass(5, 20, 10, 22)
    m.grass(17, 13, 22, 16)
    m.grass(24, 20, 29, 22)
    m.grass(28, 11, 35, 13)
    # A clearing of old stones marks the roots guardian's camp.
    m.rect('Chemins', 29, 6, 35, 9, 2243)
    for x in (29, 35):
        m.rect('Details', x, 6, x, 6, 9396)
        m.rect('COLLISION', x, 6, x, 6, 1)
    m.flowers((3, 4, 38, 31), 43)
    m.trigger('TP_PORT_BOUCLE', (19, 35, 21, 35))
    m.trigger('TP_CLAIRVAL', (19, 0, 21, 0))
    return m


def town():
    m = Map('Clairval', 40, 32, 2802)
    m.path([(20, 31), (20, 9)], 2305, 2)
    m.path([(6, 20), (34, 20)], 2305)
    m.path([(9, 10), (9, 20)], 2305)
    m.path([(30, 10), (30, 20)], 2305)
    m.path([(9, 11), (30, 11)], 2305)
    m.copy('Rheine', ['Batiments'], (40, 45, 47, 53), (16, 0))
    m.copy('Rheine', ['Batiments'], (37, 7, 40, 12), (6, 4))
    m.copy('Rheine', ['Batiments'], (44, 7, 47, 12), (29, 4))
    m.copy('Rheine', ['Batiments'], (41, 18, 45, 23), (7, 12))
    m.copy('Rheine', ['Batiments'], (34, 18, 38, 23), (28, 12))
    for x, y in [(1, 1), (11, 1), (25, 1), (35, 1), (1, 8), (36, 8),
                 (1, 15), (36, 15), (2, 23), (7, 26), (29, 26), (35, 23)]:
        m.tree(x, y)
    m.rect('Sol', 12, 14, 16, 17, 2243)
    m.rect('Eau', 13, 15, 15, 16, 3681)
    m.rect('COLLISION', 13, 15, 15, 16, 1)
    m.grass(10, 23, 15, 26)
    m.grass(24, 23, 29, 25)
    m.flowers((4, 4, 35, 28), 81)
    m.trigger('TP_BOIS_MEMOIRE', (19, 31, 21, 31))
    return m


if __name__ == '__main__':
    for map_ in (port(), woods(), town()):
        map_.write()
        print(f'{map_.name}: {map_.w} x {map_.h}')
