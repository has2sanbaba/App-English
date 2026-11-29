#!/usr/bin/env python3
"""
Generates complete high-craft brand assets for زبانینو (Zabanino):
- design/icons/zabanino_icon.svg (clean standalone SVG emblem)
- design/icons/zabanino_icon_512.png (512x512 Play Store / README emblem, 4x supersampled)
- design/brand/zabanino_logo.png (1280x440 bilingual brand banner with tagline)
- app/src/main/res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png & ic_launcher_round.png
"""
from __future__ import annotations

import math
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

try:
    import arabic_reshaper
    from bidi.algorithm import get_display
    HAS_BIDI = True
except Exception:
    HAS_BIDI = False

ROOT = Path(__file__).resolve().parent.parent
RES_DIR = ROOT / "app" / "src" / "main" / "res"
FONT_DIR = RES_DIR / "font"
DESIGN_ICONS = ROOT / "design" / "icons"
DESIGN_BRAND = ROOT / "design" / "brand"


def shape_fa(text: str) -> str:
    if HAS_BIDI:
        return get_display(arabic_reshaper.reshape(text))
    return text


def lerp_color(c1, c2, t: float):
    t = max(0.0, min(1.0, t))
    return tuple(int(round(a + (b - a) * t)) for a, b in zip(c1, c2))


def composite_layer(base: Image.Image, draw_fn):
    """Draws translucent shapes onto a clean transparent layer and properly alpha-composites onto base."""
    overlay = Image.new("RGBA", base.size, (0, 0, 0, 0))
    odraw = ImageDraw.Draw(overlay, "RGBA")
    draw_fn(odraw)
    base.alpha_composite(overlay)


def draw_star(draw: ImageDraw.ImageDraw, cx: float, cy: float, r_outer: float, r_inner: float, fill, points: int = 5):
    coords = []
    for i in range(points * 2):
        angle = -math.pi / 2 + i * math.pi / points
        r = r_outer if i % 2 == 0 else r_inner
        coords.append((cx + r * math.cos(angle), cy + r * math.sin(angle)))
    draw.polygon(coords, fill=fill)


def draw_sparkle4(draw: ImageDraw.ImageDraw, cx: float, cy: float, r: float, fill):
    ri = r * 0.28
    pts = [
        (cx, cy - r), (cx + ri, cy - ri),
        (cx + r, cy), (cx + ri, cy + ri),
        (cx, cy + r), (cx - ri, cy + ri),
        (cx - r, cy), (cx - ri, cy - ri),
    ]
    draw.polygon(pts, fill=fill)


def render_zabanino_icon(size: int, round_mask: bool = False) -> Image.Image:
    """Renders Zabanino's luminous Persian-turquoise + saffron-gold mascot emblem at 4x supersampling."""
    ss = 4
    S = size * ss
    img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img, "RGBA")

    # 1. Radiant Persian Turquoise -> Ocean Teal -> Vivid Sky Blue gradient
    c_top = (34, 211, 238, 255)      # #22D3EE bright Iranian turquoise
    c_mid = (8, 145, 178, 255)       # #0891B2 Persian turquoise
    c_bot = (29, 78, 216, 255)       # #1D4ED8 vivid royal sky
    for y in range(S):
        t = y / max(1, S - 1)
        col = lerp_color(c_top, c_mid, t / 0.52) if t < 0.52 else lerp_color(c_mid, c_bot, (t - 0.52) / 0.48)
        draw.line([(0, y), (S, y)], fill=col)

    # Properly alpha-composited luminous radial glows & sparkles
    composite_layer(img, lambda d: (
        d.ellipse([S * -0.14, S * -0.14, S * 0.60, S * 0.60], fill=(255, 255, 255, 42)),
        d.ellipse([S * 0.52, S * 0.58, S * 1.16, S * 1.22], fill=(253, 224, 71, 40)),
        draw_sparkle4(d, S * 0.16, S * 0.21, S * 0.044, (254, 240, 138, 220)),
        draw_sparkle4(d, S * 0.85, S * 0.78, S * 0.036, (255, 255, 255, 195)),
        d.ellipse([S * 0.13, S * 0.72, S * 0.175, S * 0.765], fill=(255, 255, 255, 130)),
        d.ellipse([S * 0.23, S * 0.785, S * 0.77, S * 0.875], fill=(12, 74, 110, 62)),
    ))

    draw = ImageDraw.Draw(img, "RGBA")

    # 2. Crisp White Speech Bubble Emblem (Language + Discovery)
    bx0, by0, bx1, by1 = S * 0.165, S * 0.175, S * 0.835, S * 0.815
    draw.ellipse([bx0, by0, bx1, by1], fill=(255, 255, 255, 255))
    tail = [(S * 0.275, S * 0.655), (S * 0.185, S * 0.825), (S * 0.395, S * 0.755)]
    draw.polygon(tail, fill=(255, 255, 255, 255))

    # Inner fresh sky-mint halo inside speech bubble
    pad = S * 0.042
    draw.ellipse([bx0 + pad, by0 + pad, bx1 - pad, by1 - pad], fill=(236, 254, 255, 255))

    cx, cy = S * 0.50, S * 0.515

    # 3. Joyful 3-feather explorer crest (Mint, Coral, Saffron)
    draw.ellipse([cx - S * 0.105, cy - S * 0.305, cx - S * 0.035, cy - S * 0.155], fill=(16, 185, 129, 255))
    draw.ellipse([cx - S * 0.040, cy - S * 0.330, cx + S * 0.040, cy - S * 0.160], fill=(244, 63, 94, 255))
    draw.ellipse([cx + S * 0.035, cy - S * 0.305, cx + S * 0.105, cy - S * 0.155], fill=(245, 158, 11, 255))

    # 4. Fluttering Persian-Turquoise Wings
    draw.ellipse([cx - S * 0.280, cy - S * 0.045, cx - S * 0.140, cy + S * 0.115], fill=(6, 182, 212, 255))
    draw.ellipse([cx + S * 0.140, cy - S * 0.045, cx + S * 0.280, cy + S * 0.115], fill=(6, 182, 212, 255))

    # 5. Zino's Radiant Saffron-Gold Body
    r_body = S * 0.222
    draw.ellipse([cx - r_body, cy - r_body * 0.96, cx + r_body, cy + r_body * 0.96], fill=(251, 191, 36, 255))
    # Properly composited sunny top sheen
    composite_layer(img, lambda d: d.ellipse(
        [cx - r_body * 0.78, cy - r_body * 0.88, cx + r_body * 0.78, cy + r_body * 0.10],
        fill=(254, 240, 138, 125),
    ))
    draw = ImageDraw.Draw(img, "RGBA")

    # Warm cream belly
    draw.ellipse([cx - r_body * 0.66, cy - r_body * 0.06, cx + r_body * 0.66, cy + r_body * 0.86], fill=(255, 251, 235, 255))

    # 6. Signature Persian Turquoise Explorer Scarf around Zino's neck!
    draw.pieslice(
        [cx - r_body * 0.95, cy + r_body * 0.14, cx + r_body * 0.95, cy + r_body * 0.86],
        start=18, end=162, fill=(8, 145, 178, 255),
    )
    draw.ellipse([cx - r_body * 0.73, cy + r_body * 0.04, cx + r_body * 0.73, cy + r_body * 0.58], fill=(255, 251, 235, 255))
    scarf_tail = [
        (cx + S * 0.064, cy + S * 0.122),
        (cx + S * 0.144, cy + S * 0.102),
        (cx + S * 0.176, cy + S * 0.222),
        (cx + S * 0.098, cy + S * 0.240),
    ]
    draw.polygon(scarf_tail, fill=(34, 211, 238, 255))
    draw.ellipse([cx + S * 0.082, cy + S * 0.118, cx + S * 0.130, cy + S * 0.166], fill=(253, 224, 71, 255))

    # 7. Big Expressive Sparkling Eyes
    eye_dx = S * 0.094
    eye_y = cy - S * 0.046
    eye_r = S * 0.071
    pupil_r = S * 0.046
    for sign in (-1, 1):
        ex = cx + sign * eye_dx
        draw.ellipse([ex - eye_r, eye_y - eye_r, ex + eye_r, eye_y + eye_r], fill=(255, 255, 255, 255))
        px = ex - sign * S * 0.008
        draw.ellipse([px - pupil_r, eye_y - pupil_r + S * 0.004, px + pupil_r, eye_y + pupil_r + S * 0.004], fill=(15, 23, 42, 255))
        gr1 = S * 0.019
        draw.ellipse([px - S * 0.028, eye_y - S * 0.028, px - S * 0.028 + 2 * gr1, eye_y - S * 0.028 + 2 * gr1], fill=(255, 255, 255, 255))
        gr2 = S * 0.009
        draw.ellipse([px + S * 0.012, eye_y + S * 0.012, px + S * 0.012 + 2 * gr2, eye_y + S * 0.012 + 2 * gr2], fill=(255, 255, 255, 255))

    # 8. Soft Rosy Cheeks (properly alpha-composited!)
    composite_layer(img, lambda d: (
        d.ellipse([cx - S * 0.205, cy - S * 0.002, cx - S * 0.125, cy + S * 0.046], fill=(251, 113, 133, 145)),
        d.ellipse([cx + S * 0.125, cy - S * 0.002, cx + S * 0.205, cy + S * 0.046], fill=(251, 113, 133, 145)),
    ))
    draw = ImageDraw.Draw(img, "RGBA")

    # 9. Cheerful Smiling Beak
    beak_outer = [(cx - S * 0.046, cy + S * 0.006), (cx + S * 0.046, cy + S * 0.006), (cx, cy + S * 0.080)]
    beak_inner = [(cx - S * 0.032, cy + S * 0.012), (cx + S * 0.032, cy + S * 0.012), (cx, cy + S * 0.052)]
    draw.polygon(beak_outer, fill=(234, 88, 12, 255))
    draw.polygon(beak_inner, fill=(251, 146, 60, 255))

    # 10. Orbiting Golden Discovery Star (top-right corner of speech bubble)
    draw_star(draw, S * 0.805, S * 0.215, S * 0.098, S * 0.045, (250, 204, 21, 255))
    draw_star(draw, S * 0.805, S * 0.215, S * 0.050, S * 0.022, (255, 255, 255, 255))

    # Apply crisp squircle or circular mask
    mask = Image.new("L", (S, S), 0)
    mdraw = ImageDraw.Draw(mask)
    if round_mask:
        mdraw.ellipse([0, 0, S - 1, S - 1], fill=255)
    else:
        mdraw.rounded_rectangle([0, 0, S - 1, S - 1], radius=int(S * 0.22), fill=255)

    out = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    out.paste(img, (0, 0), mask)
    return out.resize((size, size), Image.Resampling.LANCZOS)


def render_brand_banner() -> Image.Image:
    """Renders crisp 1280x440 Zabanino | زبانینو bilingual brand banner."""
    W, H = 1280, 440
    img = Image.new("RGBA", (W, H), (248, 252, 254, 255))
    draw = ImageDraw.Draw(img, "RGBA")

    # Soft light turquoise-to-warm-cream horizon gradient
    c_left = (224, 247, 250, 255)
    c_mid = (248, 252, 255, 255)
    c_right = (254, 249, 231, 255)
    for x in range(W):
        t = x / max(1, W - 1)
        col = lerp_color(c_left, c_mid, t / 0.5) if t < 0.5 else lerp_color(c_mid, c_right, (t - 0.5) / 0.5)
        draw.line([(x, 0), (x, H)], fill=col)

    # Soft border & clean decorative sparkles (properly alpha-composited, zero text overlap!)
    composite_layer(img, lambda d: (
        d.rounded_rectangle([14, 14, W - 15, H - 15], radius=44, outline=(8, 145, 178, 70), width=4),
        draw_sparkle4(d, 1188, 86, 22, (245, 158, 11, 180)),
        draw_sparkle4(d, 1142, 134, 13, (8, 145, 178, 150)),
        draw_sparkle4(d, 1205, 156, 10, (244, 63, 94, 150)),
    ))

    # Emblem on the left
    icon = render_zabanino_icon(304, round_mask=False)
    img.alpha_composite(icon, (76, 68))

    draw = ImageDraw.Draw(img, "RGBA")
    fa_bold = ImageFont.truetype(str(FONT_DIR / "vazirmatn_extrabold.ttf"), 92)
    fa_sub = ImageFont.truetype(str(FONT_DIR / "vazirmatn_bold.ttf"), 34)
    en_bold = ImageFont.truetype(str(FONT_DIR / "nunito_extrabold.ttf"), 56)
    en_sub = ImageFont.truetype(str(FONT_DIR / "nunito_bold.ttf"), 25)

    tx = 432
    # Main Persian Title: زبانینو
    draw.text((tx, 52), shape_fa("زبانینو"), font=fa_bold, fill=(8, 145, 178, 255))

    # English Brand Name: Zabanino
    draw.text((tx + 4, 180), "Zabanino", font=en_bold, fill=(124, 58, 237, 255))

    # Soft pastel turquoise pill for Tagline FA (solid crisp pastel fill!)
    draw.rounded_rectangle(
        [tx, 266, tx + 640, 334],
        radius=24,
        fill=(224, 242, 254, 255),
        outline=(56, 189, 248, 255),
        width=2,
    )
    draw.text((tx + 34, 274), shape_fa("زبان یاد بگیر، دنیای تازه کشف کن!"), font=fa_sub, fill=(12, 74, 110, 255))

    # Tagline EN
    draw.text((tx + 6, 356), "Learn a Language, Discover a New World!  •  Pre-A1 Kids Companion", font=en_sub, fill=(71, 85, 105, 255))

    return img


def write_standalone_svg(path: Path):
    svg = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512" width="512" height="512">
  <defs>
    <linearGradient id="bg" x1="10%" y1="5%" x2="90%" y2="95%">
      <stop offset="0%" stop-color="#22D3EE"/>
      <stop offset="50%" stop-color="#0891B2"/>
      <stop offset="100%" stop-color="#1D4ED8"/>
    </linearGradient>
    <linearGradient id="body" x1="50%" y1="0%" x2="50%" y2="100%">
      <stop offset="0%" stop-color="#FDE047"/>
      <stop offset="60%" stop-color="#FBBF24"/>
      <stop offset="100%" stop-color="#F59E0B"/>
    </linearGradient>
  </defs>
  <rect width="512" height="512" rx="112" fill="url(#bg)"/>
  <circle cx="110" cy="100" r="150" fill="#FFFFFF" fill-opacity="0.16"/>
  <circle cx="430" cy="435" r="130" fill="#FDE047" fill-opacity="0.15"/>
  <path d="M256 88 C354 88 430 158 430 250 C430 342 354 412 256 412 C220 412 186 402 158 385 L94 418 L116 354 C94 326 82 290 82 250 C82 158 158 88 256 88 Z" fill="#FFFFFF"/>
  <circle cx="256" cy="250" r="144" fill="#ECFEFF"/>
  <ellipse cx="220" cy="140" rx="18" ry="38" fill="#10B981"/>
  <ellipse cx="256" cy="130" rx="20" ry="44" fill="#F43F5E"/>
  <ellipse cx="292" cy="140" rx="18" ry="38" fill="#F59E0B"/>
  <ellipse cx="144" cy="272" rx="34" ry="42" fill="#06B6D4"/>
  <ellipse cx="368" cy="272" rx="34" ry="42" fill="#06B6D4"/>
  <ellipse cx="256" cy="264" rx="114" ry="110" fill="url(#body)"/>
  <ellipse cx="256" cy="306" rx="76" ry="58" fill="#FFFBEB"/>
  <path d="M158 312 Q256 352 354 312 L346 340 Q256 380 166 340 Z" fill="#0891B2"/>
  <polygon points="292,334 328,324 344,378 308,388" fill="#22D3EE"/>
  <circle cx="308" cy="338" r="12" fill="#FDE047"/>
  <circle cx="208" cy="238" r="36" fill="#FFFFFF"/>
  <circle cx="304" cy="238" r="36" fill="#FFFFFF"/>
  <circle cx="212" cy="240" r="24" fill="#0F172A"/>
  <circle cx="300" cy="240" r="24" fill="#0F172A"/>
  <circle cx="203" cy="230" r="9" fill="#FFFFFF"/>
  <circle cx="291" cy="230" r="9" fill="#FFFFFF"/>
  <ellipse cx="170" cy="272" rx="20" ry="12" fill="#FB7185" fill-opacity="0.55"/>
  <ellipse cx="342" cy="272" rx="20" ry="12" fill="#FB7185" fill-opacity="0.55"/>
  <polygon points="232,262 280,262 256,298" fill="#EA580C"/>
  <polygon points="240,265 272,265 256,286" fill="#FB923C"/>
  <polygon points="412,72 424,100 455,103 431,123 438,153 412,137 386,153 393,123 369,103 400,100" fill="#FACC15"/>
  <polygon points="412,92 418,105 433,107 421,117 425,131 412,123 399,131 403,117 391,107 406,105" fill="#FFFFFF"/>
</svg>
"""
    path.write_text(svg, encoding="utf-8")


def main():
    DESIGN_ICONS.mkdir(parents=True, exist_ok=True)
    DESIGN_BRAND.mkdir(parents=True, exist_ok=True)

    write_standalone_svg(DESIGN_ICONS / "zabanino_icon.svg")
    render_zabanino_icon(512, round_mask=False).save(DESIGN_ICONS / "zabanino_icon_512.png")
    render_brand_banner().save(DESIGN_BRAND / "zabanino_logo.png")

    densities = {
        "mipmap-mdpi": 48,
        "mipmap-hdpi": 72,
        "mipmap-xhdpi": 96,
        "mipmap-xxhdpi": 144,
        "mipmap-xxxhdpi": 192,
    }
    for folder, px in densities.items():
        out_dir = RES_DIR / folder
        out_dir.mkdir(parents=True, exist_ok=True)
        render_zabanino_icon(px, round_mask=False).save(out_dir / "ic_launcher.png")
        render_zabanino_icon(px, round_mask=True).save(out_dir / "ic_launcher_round.png")

    print("Successfully regenerated crisp Zabanino (زبانینو) brand assets!")


if __name__ == "__main__":
    main()
