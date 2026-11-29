#!/usr/bin/env python3
"""
Generates high-craft brand icons, Android legacy mipmaps (mdpi..xxxhdpi),
SVG vector master, and bilingual logo lockup for شادزبان (JoyWord Kids).
Uses proper RGBA layer compositing with 4x supersampling for crisp anti-aliasing.
"""

import math
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import arabic_reshaper
from bidi.algorithm import get_display

ROOT = Path(__file__).resolve().parent.parent
FONT_DIR = ROOT / "app" / "src" / "main" / "res" / "font"
RES_DIR = ROOT / "app" / "src" / "main" / "res"
DESIGN_ICONS = ROOT / "design" / "icons"
DESIGN_BRAND = ROOT / "design" / "brand"


def lerp_color(c1, c2, t):
    return tuple(int(c1[i] + (c2[i] - c1[i]) * t) for i in range(len(c1)))


def composite_shape(base: Image.Image, draw_fn) -> Image.Image:
    layer = Image.new("RGBA", base.size, (0, 0, 0, 0))
    draw_fn(ImageDraw.Draw(layer, "RGBA"))
    return Image.alpha_composite(base, layer)


def draw_star(draw, cx, cy, outer_r, inner_r, fill):
    pts = []
    for i in range(10):
        ang = math.radians(-90 + i * 36)
        r = outer_r if i % 2 == 0 else inner_r
        pts.append((cx + r * math.cos(ang), cy + r * math.sin(ang)))
    draw.polygon(pts, fill=fill)


def draw_four_sparkle(draw, cx, cy, r, fill):
    pts = [
        (cx, cy - r),
        (cx + r * 0.28, cy - r * 0.28),
        (cx + r, cy),
        (cx + r * 0.28, cy + r * 0.28),
        (cx, cy + r),
        (cx - r * 0.28, cy + r * 0.28),
        (cx - r, cy),
        (cx - r * 0.28, cy - r * 0.28),
    ]
    draw.polygon(pts, fill=fill)


def draw_tilted_feather(base: Image.Image, cx, cy, rx, ry, angle_deg, fill) -> Image.Image:
    layer = Image.new("RGBA", base.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer, "RGBA")
    pts = []
    rad = math.radians(angle_deg)
    ca, sa = math.cos(rad), math.sin(rad)
    for i in range(36):
        th = 2.0 * math.pi * i / 36.0
        lx = rx * math.cos(th)
        ly = ry * math.sin(th)
        # Slightly taper bottom to look like a real feather tuft
        if ly > 0:
            lx *= (1.0 - 0.35 * (ly / ry))
        gx = cx + lx * ca - ly * sa
        gy = cy + lx * sa + ly * ca
        pts.append((gx, gy))
    d.polygon(pts, fill=fill)
    return Image.alpha_composite(base, layer)


def render_icon(size: int, round_mask: bool = False, rounded_rect: bool = True) -> Image.Image:
    ss = 4
    S = size * ss
    img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    px = img.load()

    # Vibrant sky-to-royal radiant gradient
    c0 = (56, 189, 248)   # #38BDF8
    c1 = (2, 132, 199)    # #0284C7
    c2 = (79, 70, 229)    # #4F46E5
    for y in range(S):
        for x in range(S):
            t = (x + y) / (2.0 * S)
            if t < 0.52:
                rgb = lerp_color(c0, c1, t / 0.52)
            else:
                rgb = lerp_color(c1, c2, (t - 0.52) / 0.48)
            px[x, y] = (*rgb, 255)

    u = S / 108.0

    # Soft properly alpha-composited background glows
    img = composite_shape(img, lambda d: d.ellipse([20 * u, 20 * u, 86 * u, 86 * u], fill=(255, 255, 255, 38)))
    img = composite_shape(img, lambda d: d.ellipse([4 * u, 4 * u, 36 * u, 36 * u], fill=(255, 255, 255, 28)))
    img = composite_shape(img, lambda d: d.ellipse([66 * u, 68 * u, 110 * u, 112 * u], fill=(253, 224, 71, 32)))

    # Crisp white speech bubble (top-right, cleanly separated from crest!)
    def draw_bubble(d):
        d.rounded_rectangle([65 * u, 16 * u, 92 * u, 37 * u], radius=6.5 * u, fill=(255, 255, 255, 255))
        d.polygon([(69 * u, 35 * u), (76 * u, 35 * u), (66 * u, 43 * u)], fill=(255, 255, 255, 255))
        draw_star(d, 78.5 * u, 26.5 * u, 6.4 * u, 2.8 * u, (245, 158, 11, 255))
        draw_four_sparkle(d, 23 * u, 28 * u, 5.2 * u, (253, 224, 71, 255))
        draw_four_sparkle(d, 17 * u, 40 * u, 2.5 * u, (255, 255, 255, 220))
    img = composite_shape(img, draw_bubble)

    # Playful sleek 3-feather crest on Pipo's head
    img = draw_tilted_feather(img, 42.5 * u, 31.5 * u, 4.2 * u, 7.6 * u, -28, (52, 211, 153, 255))   # Mint
    img = draw_tilted_feather(img, 49.5 * u, 28.0 * u, 4.6 * u, 8.8 * u, -4, (251, 113, 133, 255))   # Coral
    img = draw_tilted_feather(img, 56.5 * u, 30.5 * u, 4.2 * u, 7.8 * u, 22, (249, 115, 22, 255))    # Tangerine

    # Fluttering turquoise-sky wings (slightly angled joyfully outward)
    img = draw_tilted_feather(img, 27.5 * u, 56.5 * u, 7.5 * u, 11.5 * u, 18, (14, 165, 233, 255))
    img = draw_tilted_feather(img, 28.5 * u, 56.5 * u, 5.2 * u, 8.2 * u, 18, (56, 189, 248, 255))
    img = draw_tilted_feather(img, 73.5 * u, 56.5 * u, 7.5 * u, 11.5 * u, -18, (14, 165, 233, 255))
    img = draw_tilted_feather(img, 72.5 * u, 56.5 * u, 5.2 * u, 8.2 * u, -18, (56, 189, 248, 255))

    # Plump sunny-gold body (opaque warm amber-gold)
    def draw_body(d):
        d.ellipse([28 * u, 34 * u, 73 * u, 77 * u], fill=(245, 158, 11, 255))
        d.ellipse([29.5 * u, 34.5 * u, 71.5 * u, 74.5 * u], fill=(251, 191, 36, 255))
    img = composite_shape(img, draw_body)

    # Subtle bright sunny forehead sheen (properly composited over yellow!)
    img = composite_shape(img, lambda d: d.ellipse([34 * u, 36 * u, 67 * u, 58 * u], fill=(254, 240, 138, 110)))

    # Soft warm-cream belly
    img = composite_shape(img, lambda d: d.ellipse([37 * u, 55 * u, 64 * u, 75.5 * u], fill=(255, 251, 235, 255)))

    # Soft rosy coral cheeks (properly alpha-composited so they stay warm pink-peach!)
    img = composite_shape(img, lambda d: (
        d.ellipse([32 * u, 54.5 * u, 41.5 * u, 60.5 * u], fill=(251, 113, 133, 145)),
        d.ellipse([59.5 * u, 54.5 * u, 69 * u, 60.5 * u], fill=(251, 113, 133, 145)),
    ))

    # Big expressive bright eyes + cheerful orange beak
    def draw_face(d):
        for ex in (42.8, 58.2):
            d.ellipse([(ex - 6.6) * u, (49.8 - 6.6) * u, (ex + 6.6) * u, (49.8 + 6.6) * u], fill=(255, 255, 255, 255))
            px_shift = 0.7 if ex < 50 else -0.7
            d.ellipse([(ex + px_shift - 3.9) * u, (50.3 - 3.9) * u, (ex + px_shift + 3.9) * u, (50.3 + 3.9) * u], fill=(30, 27, 75, 255))
            d.ellipse([(ex + px_shift + 0.4) * u, (47.5) * u, (ex + px_shift + 3.0) * u, (50.1) * u], fill=(255, 255, 255, 255))
            d.ellipse([(ex + px_shift - 2.3) * u, (51.5) * u, (ex + px_shift - 0.9) * u, (52.9) * u], fill=(255, 255, 255, 210))

        # Smiling golden-orange beak
        d.polygon([(46.0 * u, 55.0 * u), (55.0 * u, 55.0 * u), (50.5 * u, 63.0 * u)], fill=(234, 88, 12, 255))
        d.polygon([(47.3 * u, 55.3 * u), (53.7 * u, 55.3 * u), (50.5 * u, 59.0 * u)], fill=(251, 146, 60, 255))

        # Open colorful picture book beneath Pipo
        d.polygon([(21 * u, 70.5 * u), (50.5 * u, 74.5 * u), (50.5 * u, 88.5 * u), (21 * u, 84.5 * u)], fill=(255, 255, 255, 255))
        d.polygon([(80 * u, 70.5 * u), (50.5 * u, 74.5 * u), (50.5 * u, 88.5 * u), (80 * u, 84.5 * u)], fill=(240, 249, 255, 255))
        # Coral book cover base
        d.polygon([
            (19 * u, 83.6 * u), (50.5 * u, 88.0 * u), (82 * u, 83.6 * u),
            (82 * u, 87.4 * u), (50.5 * u, 92.0 * u), (19 * u, 87.4 * u),
        ], fill=(251, 113, 133, 255))
        # Colorful page bars
        d.line([(27 * u, 75.4 * u), (44.5 * u, 77.7 * u)], fill=(14, 165, 233, 255), width=max(2, int(2.3 * u)))
        d.line([(27 * u, 80.0 * u), (41.5 * u, 81.9 * u)], fill=(168, 85, 247, 255), width=max(2, int(2.3 * u)))
        d.line([(56.5 * u, 77.7 * u), (74 * u, 75.4 * u)], fill=(16, 185, 129, 255), width=max(2, int(2.3 * u)))
        d.line([(59.5 * u, 81.9 * u), (74 * u, 80.0 * u)], fill=(245, 158, 11, 255), width=max(2, int(2.3 * u)))
    img = composite_shape(img, draw_face)

    # Shape mask
    mask = Image.new("L", (S, S), 0)
    md = ImageDraw.Draw(mask)
    if round_mask:
        md.ellipse([0, 0, S - 1, S - 1], fill=255)
    elif rounded_rect:
        md.rounded_rectangle([0, 0, S - 1, S - 1], radius=int(S * 0.22), fill=255)
    else:
        md.rectangle([0, 0, S - 1, S - 1], fill=255)

    out = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    out.paste(img, (0, 0), mask)
    return out.resize((size, size), Image.Resampling.LANCZOS)


def render_brand_logo() -> Image.Image:
    W, H = 1280, 420
    img = Image.new("RGBA", (W, H), (240, 249, 255, 255))
    img = composite_shape(
        img,
        lambda d: d.rounded_rectangle([18, 18, W - 18, H - 18], radius=52, fill=(255, 255, 255, 255), outline=(186, 230, 253, 255), width=4),
    )
    # Soft pastel decorative accents properly alpha-composited inside card
    img = composite_shape(img, lambda d: d.ellipse([990, -50, 1290, 250], fill=(224, 242, 254, 155)))
    img = composite_shape(img, lambda d: d.ellipse([1080, 220, 1270, 410], fill=(254, 243, 199, 150)))

    icon = render_icon(296, round_mask=False, rounded_rect=True)
    img.paste(icon, (68, (H - 296) // 2), icon)

    vazir_eb = ImageFont.truetype(str(FONT_DIR / "vazirmatn_extrabold.ttf"), 92)
    vazir_md = ImageFont.truetype(str(FONT_DIR / "vazirmatn_medium.ttf"), 32)
    nunito_eb = ImageFont.truetype(str(FONT_DIR / "nunito_extrabold.ttf"), 62)

    fa_brand = get_display(arabic_reshaper.reshape("شادزبان"))
    fa_sub = get_display(arabic_reshaper.reshape("همراه شاد و کاملاً آفلاین یادگیری انگلیسی کودکان"))

    def draw_text(d):
        d.text((420, 72), fa_brand, font=vazir_eb, fill=(2, 132, 199, 255))
        d.text((422, 194), "JoyWord Kids", font=nunito_eb, fill=(79, 70, 229, 255))
        d.text((422, 286), fa_sub, font=vazir_md, fill=(71, 85, 105, 255))
    img = composite_shape(img, draw_text)

    return img


def write_master_svg():
    svg = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108" width="512" height="512">
  <defs>
    <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0%" stop-color="#38BDF8"/>
      <stop offset="52%" stop-color="#0284C7"/>
      <stop offset="100%" stop-color="#4F46E5"/>
    </linearGradient>
    <clipPath id="squircle">
      <rect x="0" y="0" width="108" height="108" rx="24"/>
    </clipPath>
  </defs>
  <g clip-path="url(#squircle)">
    <rect width="108" height="108" fill="url(#bg)"/>
    <circle cx="53" cy="53" r="33" fill="#FFFFFF" opacity="0.15"/>
    <circle cx="20" cy="20" r="16" fill="#FFFFFF" opacity="0.11"/>
    <circle cx="88" cy="90" r="22" fill="#FDE047" opacity="0.13"/>
    <!-- Speech bubble -->
    <path d="M71,16 L86,16 Q92,16 92,22 L92,31 Q92,37 86,37 L76,37 L66,43 L69,37 Q65,37 65,31 L65,22 Q65,16 71,16 Z" fill="#FFFFFF"/>
    <path d="M78.5,20.1 L80.1,23.9 L84.2,24.3 L81.1,27.0 L82.0,31.1 L78.5,28.9 L75.0,31.1 L75.9,27.0 L72.8,24.3 L76.9,23.9 Z" fill="#F59E0B"/>
    <path d="M23,22.8 L24.5,26.5 L28.2,28 L24.5,29.5 L23,33.2 L21.5,29.5 L17.8,28 L21.5,26.5 Z" fill="#FDE047"/>
    <!-- Rainbow feather crest -->
    <ellipse cx="42.5" cy="31.5" rx="4.2" ry="7.6" transform="rotate(-28 42.5 31.5)" fill="#34D399"/>
    <ellipse cx="49.5" cy="28" rx="4.6" ry="8.8" transform="rotate(-4 49.5 28)" fill="#FB7185"/>
    <ellipse cx="56.5" cy="30.5" rx="4.2" ry="7.8" transform="rotate(22 56.5 30.5)" fill="#F97316"/>
    <!-- Wings -->
    <ellipse cx="27.5" cy="56.5" rx="7.5" ry="11.5" transform="rotate(18 27.5 56.5)" fill="#0EA5E9"/>
    <ellipse cx="28.5" cy="56.5" rx="5.2" ry="8.2" transform="rotate(18 28.5 56.5)" fill="#38BDF8"/>
    <ellipse cx="73.5" cy="56.5" rx="7.5" ry="11.5" transform="rotate(-18 73.5 56.5)" fill="#0EA5E9"/>
    <ellipse cx="72.5" cy="56.5" rx="5.2" ry="8.2" transform="rotate(-18 72.5 56.5)" fill="#38BDF8"/>
    <!-- Body & cream belly -->
    <ellipse cx="50.5" cy="55.5" rx="22.5" ry="21.5" fill="#F59E0B"/>
    <ellipse cx="50.5" cy="54.5" rx="21.0" ry="20.0" fill="#FBBF24"/>
    <ellipse cx="50.5" cy="47" rx="16.5" ry="11" fill="#FEF08A" opacity="0.43"/>
    <ellipse cx="50.5" cy="65.2" rx="13.5" ry="10.2" fill="#FFFBEB"/>
    <!-- Cheeks & Eyes -->
    <ellipse cx="36.8" cy="57.5" rx="4.7" ry="3.0" fill="#FB7185" opacity="0.57"/>
    <ellipse cx="64.2" cy="57.5" rx="4.7" ry="3.0" fill="#FB7185" opacity="0.57"/>
    <circle cx="42.8" cy="49.8" r="6.6" fill="#FFFFFF"/>
    <circle cx="58.2" cy="49.8" r="6.6" fill="#FFFFFF"/>
    <circle cx="43.5" cy="50.3" r="3.9" fill="#1E1B4B"/>
    <circle cx="57.5" cy="50.3" r="3.9" fill="#1E1B4B"/>
    <circle cx="45.2" cy="48.8" r="1.3" fill="#FFFFFF"/>
    <circle cx="59.2" cy="48.8" r="1.3" fill="#FFFFFF"/>
    <!-- Beak -->
    <polygon points="46,55 55,55 50.5,63" fill="#EA580C"/>
    <polygon points="47.3,55.3 53.7,55.3 50.5,59" fill="#FB923C"/>
    <!-- Open book -->
    <polygon points="21,70.5 50.5,74.5 50.5,88.5 21,84.5" fill="#FFFFFF"/>
    <polygon points="80,70.5 50.5,74.5 50.5,88.5 80,84.5" fill="#F0F9FF"/>
    <polygon points="19,83.6 50.5,88 82,83.6 82,87.4 50.5,92 19,87.4" fill="#FB7185"/>
    <line x1="27" y1="75.4" x2="44.5" y2="77.7" stroke="#0EA5E9" stroke-width="2.3" stroke-linecap="round"/>
    <line x1="27" y1="80" x2="41.5" y2="81.9" stroke="#A855F7" stroke-width="2.3" stroke-linecap="round"/>
    <line x1="56.5" y1="77.7" x2="74" y2="75.4" stroke="#10B981" stroke-width="2.3" stroke-linecap="round"/>
    <line x1="59.5" y1="81.9" x2="74" y2="80" stroke="#F59E0B" stroke-width="2.3" stroke-linecap="round"/>
  </g>
</svg>
"""
    (DESIGN_ICONS / "joyword_icon.svg").write_text(svg, encoding="utf-8")


def main():
    DESIGN_ICONS.mkdir(parents=True, exist_ok=True)
    DESIGN_BRAND.mkdir(parents=True, exist_ok=True)

    for stale in [
        DESIGN_ICONS / "petalspeak_icon.svg",
        DESIGN_ICONS / "petalspeak_icon_512.png",
        DESIGN_BRAND / "petalspeak_logo.png",
    ]:
        if stale.exists():
            stale.unlink()

    densities = {
        "mipmap-mdpi": 48,
        "mipmap-hdpi": 72,
        "mipmap-xhdpi": 96,
        "mipmap-xxhdpi": 144,
        "mipmap-xxxhdpi": 192,
    }
    for folder, px_size in densities.items():
        d = RES_DIR / folder
        d.mkdir(parents=True, exist_ok=True)
        render_icon(px_size, round_mask=False, rounded_rect=True).save(d / "ic_launcher.png")
        render_icon(px_size, round_mask=True, rounded_rect=False).save(d / "ic_launcher_round.png")

    render_icon(512, round_mask=False, rounded_rect=True).save(DESIGN_ICONS / "joyword_icon_512.png")
    write_master_svg()
    render_brand_logo().save(DESIGN_BRAND / "joyword_logo.png")
    print("Regenerated crisp شادزبان (JoyWord Kids) launcher mipmaps, 512px icon, SVG, and brand logo!")


if __name__ == "__main__":
    main()
