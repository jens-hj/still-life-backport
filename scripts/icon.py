"""Orthographic diorama of a small Still Life landscape. Run in the project root using the Nix dev shell."""
from PIL import Image, ImageDraw
from math import sin, cos, pi, exp
from pathlib import Path

N = 160
S = N * 3
bg = Image.new("RGB", (S, S))
for j in range(S):
    for i in range(S):
        light = exp(-6 * ((i / S - .42) ** 2 + (j / S - .38) ** 2))
        bg.putpixel((i, j), (int(11 + 14 * light), int(18 + 38 * light), int(39 + 39 * light)))

grass = ("b5ef53", "6bc637", "309442")
dirt = ("b77646", "965038", "5e3340")
wood = ("ffa849", "c87232", "854033")
pale_wood = ("f4efe6", "c9c3bd", "8f8a93")
pale_leaf = ("d9e6cf", "a3b8a4", "6c8683")
lime = ("c2fb55", "7cdd30", "34ac40")
mid = ("9def4c", "45c84e", "199458")
dark = ("68de49", "22ac57", "11765b")
bush = ("ddff76", "a0db25", "6bbc35")
litter = ("f0a04a", "c9702f", "8e4a2c")
pink = ("ffd0ee", "ff8fd0", "c9559f")
white = ("ffffff", "dfe8f5", "a9b6d1")

def project(x, y, z):
    return (S * (.5 + k * (c * x - s * y)), S * (origin + k * (pitch * (s * x + c * y) - rise * z)))

def face(points, color):
    draw.polygon([project(*p) for p in points], "#" + color)

def box(x, y, z, w, d, h, colors):
    a, b = x - w / 2, x + w / 2
    u, v = y - d / 2, y + d / 2
    t = z + h
    top, left, right = colors
    face([(a, v, z), (b, v, z), (b, v, t), (a, v, t)], left)
    face([(b, u, z), (b, v, z), (b, v, t), (b, u, t)], right)
    face([(a, u, t), (b, u, t), (b, v, t), (a, v, t)], top)

def star(x, y, r):
    draw.polygon([(S * (x + r * cos(a * pi / 4) * (1 if a % 2 == 0 else .25)),
                   S * (y + r * sin(a * pi / 4) * (1 if a % 2 == 0 else .25))) for a in range(8)], "#fff8be")

def scene(t):
    box(0, 0, -.8, 2.52, 2.52, .46, dirt)
    box(0, 0, -.34, 2.55, 2.55, .34, grass)
    parts = []
    def add(*args):
        parts.append(args)
    # Leaf litter and worn ground, flat on the grass.
    add(-.5, -.3, 0, 1.3, 1.1, .012, ("78bf34",) * 3)
    for x, y, w, d in [(.25, .15, .42, .3), (-.1, .62, .3, .36), (.62, -.1, .3, .26), (-.95, .2, .26, .3)]:
        add(x, y, .012, w, d, .014, litter)
    # Poplar: a tall narrow crown that sways more the higher it gets.
    px, py = -.55, -.4
    add(px, py, .01, .46, .46, .2, wood)
    add(px, py, .2, .32, .32, .62, wood)
    for i, (z, w, h, color) in enumerate([(.72, .86, .62, dark), (1.28, 1.02, .66, mid), (1.88, .9, .62, dark),
                                           (2.44, .7, .56, mid), (2.94, .48, .46, lime), (3.34, .26, .3, lime)]):
        add(px + .05 * z * sin(t + .25 * z), py + .022 * z * cos(t), z + .02 * sin(2 * t + i), w, w, h, color)
    # Pale oak: backported wood, grey leaves hanging low.
    ox, oy = .72, -.72
    add(ox, oy, .01, .4, .4, .16, pale_wood)
    add(ox, oy, .16, .28, .28, .62, pale_wood)
    for i, (dx, dy, z, w, d, h) in enumerate([(-.12, .06, .7, .92, .8, .5), (.14, -.1, .98, .78, .9, .46), (0, 0, 1.36, .56, .56, .34)]):
        add(ox + dx + .035 * z * sin(t + 1 + .3 * z), oy + dy, z + .02 * sin(2 * t + i + 2), w, d, h, pale_leaf)
    add(ox - .34, oy + .36, .42 + .03 * sin(t + 1), .1, .1, .3, pale_leaf)
    # Fallen log with moss.
    add(.5, .72, .012, 1.02, .3, .27, wood)
    add(.3, .72, .28, .42, .32, .07, mid)
    add(1.04, .72, .05, .06, .2, .19, ("ffd08a", "e9a858", "b5703a"))
    # Bushes.
    for x, y, r in [(-.98, .82, .3), (-.72, 1.0, .2), (1.0, .12, .22)]:
        add(x, y, 0, r, r, r * 1.05, bush)
    # Wildflowers nodding.
    for i, (x, y, color) in enumerate([(-.2, .98, pink), (.02, .86, white), (-.38, .7, pink), (.2, 1.06, pink),
                                       (-.02, -.98, white), (.98, -.12, pink), (-1.05, -.2, white)]):
        add(x + .012 * sin(t + i), y, .012, .035, .035, .11, ("3aae3b",) * 3)
        add(x + .02 * sin(t + i), y, .12 + .012 * sin(2 * t + i), .11, .11, .07, color)
    # Leaves drifting down from the poplar.
    for i in range(3):
        f = (t / (2 * pi) + i / 3) % 1
        x = px + (-1 if i != 1 else 1) * (.62 + .3 * sin(f * pi)) + .1 * cos(3 * t + i)
        y = py + .55 + .25 * sin(t + 2 * i)
        r = .17 * sin(pi * f) ** .6
        add(x, y, 2.5 - 2.4 * f, r, .74 * r, .46 * r, ("fff789", "ffca34", "ee8434"))
    # Painter's order: far to near, low to high.
    for part in sorted(parts, key=lambda p: (s * p[0] + c * p[1]) + .28 * p[2]):
        box(*part)

frames = []
count = 40
for n in range(count):
    t = n * 2 * pi / count
    canvas = bg.copy()
    draw = ImageDraw.Draw(canvas)
    angle = .58 + .065 * sin(t)
    c, s = cos(angle), sin(angle)
    pitch = .39
    rise = (1 - pitch * pitch) ** .5
    k = .18
    origin = .715 + .009 * cos(t)
    scene(t)
    for i, (x, y) in enumerate([(.18, .24), (.83, .19), (.89, .42)]):
        star(x, y, .023 * (.55 + .45 * cos(t * 2 + i * 2)))
    frames.append(canvas.resize((N, N), Image.Resampling.LANCZOS))
Path("build").mkdir(exist_ok=True)
sheet = Image.new("RGB", (N * 4, N))
for i in range(4):
    sheet.paste(frames[i * 10], (i * N, 0))
sheet.save("build/preview.png")
palette = sheet.quantize(colors=128)
gif = [im.quantize(palette=palette, dither=Image.Dither.NONE) for im in frames]
gif[0].save("docs/icon.gif", save_all=True, append_images=gif[1:], duration=80, loop=0, disposal=1)
frames[0].save("icon.png")
print(Path("docs/icon.gif").stat().st_size)
