"""Generate the flat HyperGesture Fixed launcher icon and density assets."""
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "app/src/main/res"
S = 1024
im = Image.new("RGBA", (S, S), (23, 107, 135, 255))  # solid teal, no wordmark
# Keep the white navigation glyph comfortably inside Android's adaptive safe zone.
d = ImageDraw.Draw(im)
white = (255, 255, 255, 255)
w = 38
# Stylized device frame
d.rounded_rectangle((330, 165, 694, 810), radius=76, outline=white, width=w)
# left edge inward arrow = Back
d.line((100, 490, 284, 490), fill=white, width=w)
d.line((284, 490, 232, 438), fill=white, width=w)
d.line((284, 490, 232, 542), fill=white, width=w)
for x, y in [(100,490),(284,490),(232,438),(232,542)]:
    d.ellipse((x-w//2,y-w//2,x+w//2,y+w//2),fill=white)
# bottom upward gesture = Home
d.line((512, 938, 512, 850), fill=white, width=w)
d.line((512, 850, 462, 900), fill=white, width=w)
d.line((512, 850, 562, 900), fill=white, width=w)
for x, y in [(512,938),(512,850),(462,900),(562,900)]:
    d.ellipse((x-w//2,y-w//2,x+w//2,y+w//2),fill=white)
# Center navigation handle
d.rounded_rectangle((470, 748, 554, 764), radius=8, fill=white)
# store master asset
(ROOT / "assets/icon.png").parent.mkdir(parents=True, exist_ok=True)
im.save(ROOT / "assets/icon.png")
for density, size in (("mdpi",48),("hdpi",72),("xhdpi",96),("xxhdpi",144),("xxxhdpi",192)):
    target = RES / f"mipmap-{density}"
    target.mkdir(parents=True, exist_ok=True)
    out = im.resize((size,size), Image.Resampling.LANCZOS)
    out.save(target / "ic_launcher.png")
    out.save(target / "ic_launcher_round.png")
