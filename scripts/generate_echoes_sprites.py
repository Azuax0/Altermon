"""Original Echoes pixel sprites. Run with Python 3 + Pillow.

All designs are drawn here from simple pixel clusters; no downloaded artwork,
image model, palette swaps or derivative sprites are used. Front and back views
are authored separately. Outputs are 288px RGBA, from a crisp 96px master.
"""
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "src/main/resources/images"
INK = "#222839"


class Sprite:
    def __init__(self):
        self.image = Image.new("RGBA", (96, 96))
        self.d = ImageDraw.Draw(self.image)

    def poly(self, points, color, outline=True):
        self.d.polygon(points, fill=color)
        if outline:
            self.d.line(points + [points[0]], fill=INK, width=2, joint="curve")

    def oval(self, box, color, outline=True):
        self.d.ellipse(box, fill=color, outline=INK if outline else None, width=2)

    def line(self, points, color=INK, width=2):
        self.d.line(points, fill=color, width=width, joint="curve")

    def rect(self, box, color):
        self.d.rectangle(box, fill=color)

    def eye(self, x, y, color="#ffefb6"):
        self.rect((x, y, x+5, y+7), INK)
        self.rect((x+1, y+1, x+3, y+4), color)
        self.rect((x+1, y, x+2, y+1), "#ffffff")

    def diamond(self, x, y, size, color):
        self.poly([(x, y-size), (x+size, y), (x, y+size), (x-size, y)], color)


def sylvram(back=False):
    s = Sprite()
    bark, gold, cream = "#845b40", "#d4a56b", "#ffe0a2"
    dark, green, light = "#28604a", "#56a063", "#b2d878"
    # Far legs, then leafy tail and the main moss cloak.
    s.poly([(35,61),(44,63),(40,80),(32,80)], bark)
    s.poly([(57,58),(65,62),(66,77),(58,77)], bark)
    s.poly([(28,57),(12,53),(8,39),(18,42),(20,31),(30,43),(33,53)], green)
    s.line([(13,41),(25,51)], dark)
    s.oval((23,43,69,72), gold)
    s.poly([(24,47),(34,39),(52,40),(64,45),(67,58),(60,56),(53,64),(48,59),(38,66),(33,59),(24,61)], green)
    s.poly([(27,47),(38,43),(47,44),(43,52),(35,54)], light, False)
    s.poly([(28,64),(38,64),(38,83),(28,83)], gold)
    s.poly([(52,63),(61,62),(63,82),(54,82)], gold)
    s.rect((28,80,37,84), INK)
    s.rect((54,79,63,83), INK)
    if back:
        s.poly([(34,46),(31,34),(36,25),(50,25),(55,36),(55,48),(45,56)], bark)
        s.poly([(34,34),(22,26),(21,17),(34,24),(38,30)], green)
        s.poly([(48,29),(57,18),(64,20),(59,31),(51,35)], green)
        s.line([(39,29),(35,16),(26,12),(29,6)], bark, 4)
        s.line([(49,27),(52,14),(60,9),(61,4)], bark, 4)
        s.poly([(25,13),(18,10),(23,4),(29,9)], light)
        s.poly([(52,17),(43,13),(47,7),(55,12)], light)
        s.poly([(34,42),(42,37),(51,41),(50,49),(42,54)], green, False)
        s.line([(38,46),(44,48),(48,45)], light)
        s.poly([(30,52),(22,57),(24,69),(34,73),(40,66),(37,57)], dark)
        s.line([(27,59),(31,66),(34,67)], light)
    else:
        s.poly([(51,49),(48,34),(53,25),(67,26),(74,35),(76,49),(67,59),(58,56)], gold)
        s.poly([(65,43),(79,44),(81,50),(73,55),(64,54)], cream)
        s.poly([(53,32),(39,27),(39,20),(50,22),(57,29)], green)
        s.poly([(67,29),(74,18),(82,18),(78,29),(71,33)], green)
        s.line([(57,26),(53,16),(48,12),(49,5)], bark, 4)
        s.line([(67,27),(67,15),(73,10),(73,4)], bark, 4)
        s.line([(52,16),(43,15),(41,9)], bark, 3)
        s.poly([(46,13),(37,9),(40,4),(49,9)], light)
        s.poly([(69,13),(77,9),(81,13),(74,18)], light)
        s.poly([(50,31),(58,26),(67,28),(65,35),(58,37)], green, False)
        s.eye(65,36, "#fff0b6")
        s.rect((78,46,80,48), INK)
        s.line([(72,51),(76,51)], bark, 1)
        s.rect((29,55,32,57), cream)
        s.rect((40,53,43,55), cream)
    return s.image


def coralune(back=False):
    s = Sprite()
    teal, aqua, pale = "#247b94", "#4bc9c6", "#b0f1dc"
    rose, cream, coral = "#aa587c", "#ffe1ac", "#ef9e9f"
    for x, sign in [(22,-1),(67,1)]:
        s.poly([(x,63),(x+sign*11,71),(x+sign*7,77),(x+8,68)], teal)
        s.poly([(x+3,69),(x+sign*4,83),(x+sign*10,84),(x-1,69)], aqua)
    s.poly([(53,12),(37,13),(27,24),(24,41),(30,57),(48,65),(64,56),(70,43),(69,30),
            (63,42),(56,46),(43,42),(37,34),(39,24)], cream)
    s.poly([(27,35),(29,48),(39,57),(52,59),(63,51),(65,45),(54,50),(40,45)], coral, False)
    s.line([(34,24),(31,35),(35,43)], "#fff3d6", 3)
    s.oval((25,47,71,77), teal)
    s.oval((31,48,66,70), aqua, False)
    s.poly([(26,55),(15,50),(10,54),(17,65),(28,65)], aqua)
    s.poly([(66,55),(78,50),(85,55),(78,66),(66,65)], aqua)
    # Open crab pincers, not just round hands.
    s.poly([(17,53),(8,54),(4,47),(5,37),(11,34),(12,44),(17,43),(16,33),(23,37),(25,46)], coral)
    s.poly([(78,53),(88,53),(93,45),(90,35),(83,34),(85,43),(79,42),(78,33),(72,38),(71,46)], coral)
    s.line([(7,40),(7,46),(11,49)], cream, 2)
    s.line([(87,38),(90,44),(86,49)], cream, 2)
    if back:
        s.oval((31,37,66,71), cream)
        s.oval((36,42,63,67), coral, False)
        s.line([(58,48),(48,44),(40,49),(40,58),(49,63),(56,58),(54,52),(48,51),(46,55)], rose, 3)
        s.poly([(43,31),(51,24),(58,28),(60,40),(53,43)], cream)
        s.line([(43,70),(48,73),(55,70)], teal)
    else:
        s.line([(37,56),(34,43)], INK, 5)
        s.line([(57,55),(61,43)], INK, 5)
        s.oval((29,36,39,48), aqua)
        s.oval((57,36,67,48), aqua)
        s.eye(32,39, "#ffeabe")
        s.eye(59,39, "#ffeabe")
        s.oval((38,57,56,69), pale, False)
        s.line([(41,59),(46,62),(51,59)], teal, 2)
        s.rect((31,55,34,56), pale)
        s.rect((59,55,62,56), pale)
    s.oval((13,21,18,26), pale)
    s.oval((76,18,83,25), aqua)
    return s.image


def pyrolink(back=False):
    s = Sprite()
    red, orange, gold = "#a54043", "#f27d47", "#ffd174"
    dark, soot = "#674452", "#443748"
    # Curling tail, glowing sail and rear feet.
    s.poly([(53,67),(68,72),(80,65),(85,51),(80,42),(76,43),(77,54),(72,61),(61,59)], red)
    s.poly([(75,57),(78,45),(75,36),(81,39),(86,32),(91,43),(90,53),(84,62)], orange)
    s.poly([(81,50),(82,43),(86,40),(88,48),(85,55)], gold, False)
    s.poly([(40,43),(38,28),(46,32),(49,16),(58,30),(64,21),(67,45)], red)
    s.poly([(43,35),(48,37),(50,25),(57,37),(62,32),(62,44),(46,46)], gold, False)
    s.poly([(34,64),(23,71),(23,79),(41,78),(46,67)], dark)
    s.poly([(56,66),(64,74),(69,75),(69,82),(54,82),(50,70)], dark)
    s.oval((33,42,63,75), red)
    s.oval((35,43,58,67), orange, False)
    s.poly([(36,49),(27,53),(19,50),(17,57),(23,62),(38,59)], orange)
    s.poly([(58,48),(68,52),(73,47),(78,51),(74,60),(59,58)], orange)
    if back:
        s.oval((32,30,62,52), red)
        s.poly([(36,33),(26,28),(29,41),(37,45)], soot)
        s.poly([(56,33),(65,27),(65,40),(58,45)], soot)
        s.poly([(47,30),(54,35),(51,44),(56,47),(52,57),(55,62),(49,71),(43,64),(44,53),(40,46)], soot)
        s.poly([(48,33),(51,37),(47,44),(51,49),(48,56),(51,62),(47,66),(46,54),(44,47)], gold, False)
        s.line([(38,53),(38,61),(41,65)], orange, 3)
    else:
        s.oval((34,50,56,71), gold, False)
        s.poly([(31,35),(37,28),(56,28),(66,38),(65,49),(56,57),(39,54),(30,46)], orange)
        s.poly([(33,39),(27,28),(37,32),(41,37)], red)
        s.poly([(57,36),(64,26),(69,30),(66,42)], red)
        s.poly([(34,43),(58,42),(65,48),(56,54),(39,52)], gold, False)
        s.eye(37,37, "#aeefd4")
        s.eye(57,37, "#aeefd4")
        s.line([(44,48),(48,50),(54,48)], red)
        s.rect((31,72,39,74), orange)
        s.rect((58,74,63,77), orange)
        s.rect((44,61,50,62), "#fff0a8")
    s.oval((11,37,14,40), gold, False)
    s.rect((70,17,72,21), orange)
    return s.image


def lumindice(back=False):
    s = Sprite()
    dark, purple, pink = "#4d437b", "#8d72bd", "#dcace9"
    blue, ice, gold = "#4c92b7", "#b0f1ef", "#ffe1a4"
    s.poly([(44,44),(29,22),(10,15),(8,31),(16,48),(33,59),(44,56)], purple)
    s.poly([(52,43),(68,22),(86,15),(88,32),(80,49),(62,59),(52,56)], purple)
    s.poly([(40,52),(24,55),(14,69),(20,80),(36,76),(46,64)], dark)
    s.poly([(54,52),(72,55),(82,69),(77,80),(61,76),(50,64)], dark)
    s.poly([(13,22),(26,28),(37,45),(30,49),(21,42),(15,31)], pink, False)
    s.poly([(83,22),(70,28),(59,45),(65,49),(75,42),(81,31)], pink, False)
    if back:
        s.line([(13,23),(26,37),(40,49)], blue, 4)
        s.line([(83,23),(71,37),(55,49)], blue, 4)
        s.line([(25,59),(30,67),(40,60)], pink, 3)
        s.line([(70,59),(66,67),(56,60)], pink, 3)
        s.diamond(25,36,4,ice)
        s.diamond(71,36,4,ice)
    else:
        s.diamond(25,36,7,blue)
        s.diamond(25,36,3,ice)
        s.diamond(71,36,7,blue)
        s.diamond(71,36,3,ice)
        s.poly([(23,69),(29,61),(37,64),(31,71)], gold)
        s.poly([(59,64),(67,61),(74,69),(64,71)], gold)
        s.line([(14,47),(26,52),(34,54)], ice, 2)
        s.line([(81,47),(71,52),(62,54)], ice, 2)
    s.poly([(44,42),(51,42),(56,57),(52,72),(48,78),(42,69),(39,55)], dark)
    s.poly([(44,48),(48,44),(52,51),(50,65),(46,71),(43,62)], pink, False)
    s.line([(42,31),(38,20),(31,15)], INK, 3)
    s.line([(53,31),(57,20),(65,15)], INK, 3)
    s.diamond(31,15,3,gold)
    s.diamond(65,15,3,gold)
    s.oval((37,29,58,48), dark)
    if back:
        s.diamond(48,39,5,pink)
        s.line([(42,55),(48,58),(53,54)], gold)
    else:
        s.eye(39,35,ice)
        s.eye(51,35,ice)
        s.rect((46,44,49,45), gold)
        s.diamond(48,32,3,gold)
    s.diamond(7,60,2,ice)
    s.diamond(86,65,2,pink)
    return s.image


def voltige(back=False):
    s = Sprite()
    ochre, gold, pale = "#b7743d", "#f6c65d", "#fff0ae"
    teal, blue = "#58d9cf", "#34839b"
    # Coiled lightning tail gives an immediately identifiable silhouette.
    tail = [(57,64),(70,68),(80,62),(79,50),(72,45),(66,49),(68,56),(74,56)]
    s.line(tail, INK, 8)
    s.line(tail, ochre, 4)
    s.poly([(73,49),(76,37),(86,40),(83,29),(91,37),(91,47),(82,46),(78,57)], teal)
    s.poly([(30,37),(23,23),(22,8),(28,5),(36,20),(38,35)], gold)
    s.poly([(49,34),(53,17),(62,8),(67,11),(65,26),(56,40)], gold)
    s.poly([(27,11),(27,23),(32,31),(31,18)], ochre, False)
    s.poly([(62,13),(57,21),(55,30),(60,25)], ochre, False)
    s.poly([(23,8),(28,5),(31,11),(26,15)], INK, False)
    s.poly([(62,8),(67,11),(66,17),(61,16)], INK, False)
    s.oval((28,47,61,76), ochre)
    s.oval((31,46,58,71), gold, False)
    s.poly([(31,63),(22,69),(20,82),(36,84),(39,76),(41,69)], gold)
    s.poly([(51,64),(60,69),(64,81),(51,84),(46,74)], gold)
    s.line([(22,81),(32,80)], ochre)
    s.line([(54,80),(62,79)], ochre)
    s.poly([(31,50),(23,55),(24,64),(30,62),(35,56)], gold)
    s.poly([(55,48),(62,52),(65,59),(61,63),(53,56)], gold)
    s.oval((24,28,61,54), gold)
    if back:
        s.poly([(32,38),(39,33),(48,36),(48,46),(43,50),(34,47)], ochre, False)
        s.line([(35,54),(44,56),(53,52)], INK, 3)
        s.line([(38,61),(47,63),(55,60)], INK, 3)
        s.oval((38,69,51,80), pale)
    else:
        s.oval((30,43,56,56), pale, False)
        s.oval((35,54,51,69), pale, False)
        s.eye(29,35,pale)
        s.eye(49,35,pale)
        s.poly([(40,44),(45,44),(43,47)], INK, False)
        s.line([(39,49),(42,50),(46,48)], ochre, 1)
        s.rect((27,45,31,47), teal)
        s.rect((53,45,57,47), teal)
        s.line([(23,53),(26,56)], blue)
        s.line([(58,52),(61,55)], blue)
    s.poly([(8,48),(13,41),(16,42),(13,48),(18,48),(10,59),(12,50)], teal, False)
    return s.image


def rocobus(back=False):
    s = Sprite()
    dark, slate, grey = "#45566c", "#6c8195", "#a6b9c2"
    soil, sand, gem = "#8e7764", "#d4bc90", "#92e3d3"
    s.poly([(62,62),(74,69),(84,65),(88,70),(81,77),(67,76),(57,70)], soil)
    s.line([(72,69),(72,75)], dark)
    s.line([(80,68),(81,74)], dark)
    s.poly([(29,62),(24,74),(25,80),(39,80),(41,66)], soil)
    s.poly([(58,64),(55,79),(70,80),(71,74),(65,63)], soil)
    s.rect((27,77,31,81), sand)
    s.rect((34,77,38,81), sand)
    s.rect((59,77,63,81), sand)
    s.rect((66,77,70,81), sand)
    s.poly([(24,51),(28,35),(41,24),(57,22),(73,31),(79,47),(74,64),(64,72),(38,72),(25,63)], dark)
    s.poly([(28,48),(32,35),(45,28),(42,46),(38,64),(28,60)], slate)
    s.poly([(45,28),(57,25),(62,31),(55,46),(52,67),(39,68),(43,47)], grey)
    s.poly([(63,31),(72,34),(76,47),(70,65),(56,69),(59,48)], slate)
    s.line([(29,48),(42,49),(57,48),(75,47)], dark, 2)
    s.line([(43,34),(58,34),(70,39)], "#d5d7c8", 2)
    s.poly([(47,38),(53,36),(57,41),(52,45),(47,43)], gem)
    s.poly([(63,54),(68,51),(70,56),(67,61),(62,60)], gem)
    if back:
        s.poly([(31,31),(28,19),(34,20),(40,28)], soil)
        s.poly([(58,25),(64,16),(68,20),(65,30)], soil)
        s.poly([(36,67),(45,61),(57,63),(62,73),(59,80),(47,84),(39,78)], soil)
        s.line([(43,71),(54,73)], dark)
        s.line([(46,78),(55,77)], dark)
        s.line([(29,54),(34,57)], grey)
    else:
        s.poly([(21,40),(18,28),(24,27),(30,39)], sand)
        s.poly([(36,39),(39,28),(46,27),(43,42)], sand)
        s.poly([(22,38),(36,37),(45,45),(42,61),(33,69),(20,65),(14,56),(15,45)], soil)
        s.poly([(17,53),(30,49),(39,53),(37,62),(28,68),(18,63)], sand, False)
        s.eye(19,44,gem)
        s.eye(35,45,gem)
        s.poly([(16,57),(23,55),(25,60),(20,63),(15,61)], INK, False)
        s.line([(26,64),(31,64)], soil)
        s.line([(20,30),(22,36)], dark)
    return s.image


def nodevolt(back=False):
    """Restore the original electric beetle's previously missing artwork."""
    s = Sprite()
    blue, cyan, pale = "#375979", "#46b3c0", "#aff3df"
    copper, gold = "#a46f4e", "#f7d16e"
    for y in (43, 55, 66):
        s.line([(32,y),(20,y-5),(13,y+5)], INK, 5)
        s.line([(32,y),(20,y-5),(13,y+5)], copper, 2)
        s.line([(62,y),(75,y-5),(83,y+5)], INK, 5)
        s.line([(62,y),(75,y-5),(83,y+5)], copper, 2)
    s.oval((27,35,68,78), blue)
    s.poly([(30,46),(34,36),(45,31),(46,74),(34,69),(28,58)], cyan)
    s.poly([(49,32),(61,37),(66,47),(66,59),(58,71),(49,76)], blue)
    s.line([(35,40),(32,52),(36,62)], pale, 2)
    s.line([(58,43),(61,52),(58,62)], cyan, 2)
    s.line([(39,32),(29,20),(25,11)], INK, 4)
    s.line([(54,32),(66,20),(70,11)], INK, 4)
    s.diamond(24,11,4,gold)
    s.diamond(71,11,4,gold)
    s.oval((31,25,62,43), blue)
    if back:
        s.line([(35,32),(46,35),(58,31)], cyan)
        s.poly([(47,47),(42,57),(47,57),(44,68),(54,53),(49,53),(51,46)], gold, False)
    else:
        s.eye(35,30,gold)
        s.eye(52,30,gold)
        s.line([(41,40),(46,43),(51,40)], gold)
        s.poly([(31,50),(38,45),(41,53),(36,59),(31,56)], gold)
        s.poly([(53,49),(59,46),(63,51),(59,58),(54,56)], gold)
    return s.image


def leafletor(back=False):
    """Restore the original leaf glider's previously missing artwork."""
    s = Sprite()
    dark, green, lime = "#3a6550", "#78a857", "#c8d984"
    gold, cream = "#dab26d", "#fff1b4"
    s.poly([(36,66),(21,69),(11,63),(8,53),(16,56),(18,49),(26,56),(30,52),(37,59)], green)
    s.line([(13,59),(25,62),(34,63)], dark)
    s.poly([(40,42),(25,27),(12,25),(18,43),(28,47),(28,55),(43,61)], green)
    s.poly([(53,42),(69,27),(83,24),(77,41),(67,46),(66,54),(52,61)], green)
    s.poly([(17,29),(29,35),(35,45),(26,42)], lime, False)
    s.poly([(78,28),(66,35),(60,45),(69,41)], lime, False)
    s.line([(21,33),(34,46),(39,53)], dark)
    s.line([(74,33),(62,44),(56,52)], dark)
    s.poly([(34,63),(28,78),(35,81),(43,70)], dark)
    s.poly([(52,65),(61,78),(68,77),(58,63)], dark)
    s.oval((34,39,60,73), green)
    s.poly([(33,36),(35,23),(43,19),(55,22),(62,34),(58,46),(46,51),(35,45)], green)
    s.poly([(38,26),(34,14),(39,11),(44,22)], lime)
    s.poly([(51,24),(57,11),(62,12),(60,26)], lime)
    if back:
        s.poly([(41,30),(46,26),(54,31),(51,42),(44,44)], dark, False)
        s.line([(46,49),(46,62),(42,68)], dark, 3)
        s.poly([(42,50),(34,54),(41,60),(45,55)], lime, False)
        s.poly([(49,57),(56,60),(50,66),(46,62)], lime, False)
    else:
        s.poly([(37,38),(55,38),(58,43),(48,49),(39,46)], cream, False)
        s.eye(35,30,cream)
        s.eye(53,30,cream)
        s.line([(42,43),(47,45),(53,42)], dark)
        s.oval((40,49,54,68), gold, False)
        s.line([(43,54),(48,56),(52,53)], cream)
    return s.image


DESIGNS = {
    "Sylvram": sylvram, "Coralune": coralune, "Pyrolink": pyrolink,
    "Lumindice": lumindice, "Voltige": voltige, "Rocobus": rocobus,
}


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    contact = Image.new("RGB", (960, 420), "#182638")
    d = ImageDraw.Draw(contact)
    for i, (name, design) in enumerate(DESIGNS.items()):
        for back in (False, True):
            master = design(back)
            sprite = master.resize((288, 288), Image.Resampling.NEAREST)
            suffix = "Back" if back else "Front"
            sprite.save(OUT / f"{name}{suffix}.png", optimize=True)
            preview = master.resize((144, 144), Image.Resampling.NEAREST)
            x, y = 8 + i * 160, 32 + int(back) * 196
            contact.paste(preview, (x, y), preview)
            d.text((x + 22, y + 150), f"{name} / {'DOS' if back else 'FACE'}", fill="#d6e7e9")
    d.text((12, 10), "ALTERMON  /  LES ECHOS DU RESEAU  /  SIX ESPECES ORIGINALES", fill="#95ddc5")
    preview_path = ROOT / "docs/echoes-bestiary.png"
    preview_path.parent.mkdir(parents=True, exist_ok=True)
    contact.save(preview_path, optimize=True)
    for name, design in {"Nodevolt": nodevolt, "Leafletor": leafletor}.items():
        for back in (False, True):
            sprite = design(back).resize((288, 288), Image.Resampling.NEAREST)
            sprite.save(OUT / f"{name}{'Back' if back else 'Front'}.png", optimize=True)
    print(f"Generated {len(DESIGNS) * 2} new species sprites + 4 restored sprites + {preview_path.name}")


if __name__ == "__main__":
    main()
