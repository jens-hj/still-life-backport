"""Original pixel art. Each character is exactly one cell of a 16x16 grid."""
from pathlib import Path
from PIL import Image
from compat_symbol import compose

root = Path(__file__).resolve().parents[1]
# A poplar and a bush on a strip of ground: a small piece of landscape.
ART = (
    '................',
    '....L...........',
    '...LLL..........',
    '...LDL..........',
    '..LLDLL.........',
    '..LDLDL.........',
    '..LLDLL.........',
    '...LDL..........',
    '...LTL.B........',
    '....T.BLB.......',
    '....T.BBB.......',
    '.GGGGGGG........',
    '.EEEEEEE........',
    '.ESEEESE........',
    '................',
    '................',
)
COLORS = {'L': '#84c77a', 'D': '#4f9a5f', 'T': '#997251', 'B': '#a9c46a', 'G': '#84c77a', 'E': '#997251', 'S': '#687f8c'}
image = compose(ART, COLORS)
for path, size in ((root / "icon.png", 256), (root / "docs/icon.png", 512)):
    path.parent.mkdir(parents=True, exist_ok=True)
    image.resize((size, size), Image.Resampling.NEAREST).save(path)
