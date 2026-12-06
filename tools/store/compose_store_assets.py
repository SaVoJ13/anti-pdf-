#!/usr/bin/env python3
"""Компонування графіки Google Play для Anti PDF (R3, v3): 8 скриншотів 1080x1920 і банер 1024x500, 5 мов.

Лише Python 3 + Pillow (Pillow у проєкт не додається: це утиліта на комп'ютері Власника) і системний шрифт Windows (Segoe UI).
Сирі знімки з телефона НЕ комітяться: лежать поза репозиторієм. Використання:
    python tools/store/compose_store_assets.py <raw_dir> <out_dir>
raw_dir має містити s1.png, s2.png, s3.png, s4.png, s5.png, s6.png, s7n.png, s7s.png, s8.png (1440x3120 з S24 Ultra).
out_dir/<мова>/01.png ... 08.png і out_dir/<мова>/banner.png; мови: uk, en-US, de-DE, ru-RU, es-ES.
Підписи й підтвердження кожного в коді: docs/store/STORE_ASSETS_DRAFT.md розд. 2.2.
"""
import os
import sys

from PIL import Image, ImageDraw, ImageFont

W, H = 1080, 1920
BAND_H = 250
INDIGO = (57, 73, 171)       # #3949AB
INDIGO_DARK = (40, 53, 147)  # #283593
PAGE_BG = (232, 234, 246)    # #E8EAF6
WHITE = (255, 255, 255)
FONT_BOLD = "C:/Windows/Fonts/segoeuib.ttf"
FONT_REG = "C:/Windows/Fonts/segoeui.ttf"
LANGS = ["uk", "en-US", "de-DE", "ru-RU", "es-ES"]

# Підписи до 5 слів, без «№1», «найкращий», «безкоштовно», «офлайн», «без реклами», без OCR.
CAPTIONS = {
    1: {"uk": "Збережіть до 3 підписів", "en-US": "Save up to 3 signatures",
        "de-DE": "Bis zu 3 Unterschriften speichern", "ru-RU": "Сохраняйте до 3 подписей",
        "es-ES": "Guarda hasta 3 firmas"},
    2: {"uk": "Текст, галочки й хрестики", "en-US": "Text, check marks, crosses",
        "de-DE": "Text, Häkchen und Kreuze", "ru-RU": "Текст, галочки и крестики",
        "es-ES": "Texto, marcas y cruces"},
    3: {"uk": "11 інструментів для PDF", "en-US": "11 PDF tools",
        "de-DE": "11 PDF-Werkzeuge", "ru-RU": "11 инструментов для PDF",
        "es-ES": "11 herramientas PDF"},
    4: {"uk": "Змінюйте порядок сторінок", "en-US": "Reorder pages",
        "de-DE": "Seiten neu anordnen", "ru-RU": "Меняйте порядок страниц",
        "es-ES": "Reordena las páginas"},
    5: {"uk": "Стискайте PDF: три рівні", "en-US": "Compress PDFs, three levels",
        "de-DE": "PDF komprimieren, drei Stufen", "ru-RU": "Сжимайте PDF: три уровня",
        "es-ES": "Comprime PDF en tres niveles"},
    6: {"uk": "Читання без відволікань", "en-US": "Distraction-free reading",
        "de-DE": "Lesen ohne Ablenkung", "ru-RU": "Чтение без отвлечений",
        "es-ES": "Lectura sin distracciones"},
    7: {"uk": "Тема: денна, нічна, сепія", "en-US": "Day, night and sepia themes",
        "de-DE": "Tag-, Nacht- und Sepia-Modus", "ru-RU": "Дневная, ночная, сепия",
        "es-ES": "Tema día, noche y sepia"},
    8: {"uk": "Без акаунта, файли на телефоні", "en-US": "No account, files on-device",
        "de-DE": "Kein Konto, Dateien lokal", "ru-RU": "Без аккаунта, файлы на телефоне",
        "es-ES": "Sin cuenta, archivos locales"},
}

BANNER = {
    "uk": "PDF: читати, підписувати, заповнювати — без облікового запису",
    "en-US": "PDF: read, sign, fill in — no account needed",
    "de-DE": "PDF: lesen, unterschreiben, ausfüllen – ohne Konto",
    "ru-RU": "PDF: читать, подписывать, заполнять — без учётной записи",
    "es-ES": "PDF: leer, firmar y rellenar — sin cuenta",
}

# Кадрування сирого знімка 1440x3120: без статус-бару (зверху) і системної навігації (знизу).
CROP_TOP, CROP_BOTTOM = 110, 2935


def wrap_fit(draw, text, font_path, max_w, max_h, start=84, minimum=52):
    """Підбирає найбільший шрифт, за якого текст у <= 2 рядки вміщується в max_w x max_h."""
    for size in range(start, minimum - 1, -2):
        font = ImageFont.truetype(font_path, size)
        words, lines, cur = text.split(), [], ""
        for w in words:
            trial = (cur + " " + w).strip()
            if draw.textlength(trial, font=font) <= max_w:
                cur = trial
            else:
                lines.append(cur)
                cur = w
        lines.append(cur)
        if len(lines) <= 2 and all(draw.textlength(l, font=font) <= max_w for l in lines):
            height = len(lines) * int(size * 1.2)
            if height <= max_h:
                return font, lines
    raise ValueError("Підпис не вміщується: " + text)


def rounded(img, radius):
    mask = Image.new("L", img.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, img.size[0] - 1, img.size[1] - 1], radius, fill=255)
    out = img.convert("RGBA")
    out.putalpha(mask)
    return out


def paste_with_frame(canvas, shot, x, y, radius=40):
    framed = rounded(shot, radius)
    shadow = Image.new("RGBA", (shot.width + 40, shot.height + 40), (0, 0, 0, 0))
    ImageDraw.Draw(shadow).rounded_rectangle(
        [20, 28, shot.width + 20, shot.height + 28], radius, fill=(26, 35, 126, 60))
    canvas.alpha_composite(shadow, (x - 20, y - 20))
    ImageDraw.Draw(canvas).rounded_rectangle(
        [x - 3, y - 3, x + shot.width + 2, y + shot.height + 2], radius + 3, outline=INDIGO, width=3)
    canvas.alpha_composite(framed, (x, y))


def draw_band(canvas, text):
    d = ImageDraw.Draw(canvas)
    d.rectangle([0, 0, W, BAND_H], fill=INDIGO)
    font, lines = wrap_fit(d, text, FONT_BOLD, W - 120, BAND_H - 50)
    line_h = int(font.size * 1.2)
    y = (BAND_H - line_h * len(lines)) // 2
    for line in lines:
        d.text((W // 2, y), line, font=font, fill=WHITE, anchor="mt")
        y += line_h


def load_crop(path):
    img = Image.open(path).convert("RGB")
    if img.size != (1440, 3120):
        raise ValueError(f"{path}: очікується 1440x3120, а є {img.size}")
    return img.crop((0, CROP_TOP, 1440, CROP_BOTTOM))


def single_scene(raw_dir, name):
    crop = load_crop(os.path.join(raw_dir, name))
    avail = H - BAND_H - 80
    scale = avail / crop.height
    return crop.resize((int(crop.width * scale), avail), Image.LANCZOS)


def theme_collage(raw_dir):
    """Сцена 7: три панелі того самого фрагмента екрана: денна, нічна, сепія (кожна з окремого справжнього знімка)."""
    box = (0, 360, 1110, 975)
    names = ("s6.png", "s7n.png", "s7s.png")
    gap = 14
    panel_h = (H - BAND_H - 80 - gap * 2) // 3
    panel_w = int((box[2] - box[0]) * panel_h / (box[3] - box[1]))
    out = Image.new("RGB", (panel_w, panel_h * 3 + gap * 2), WHITE)
    for i, n in enumerate(names):
        part = Image.open(os.path.join(raw_dir, n)).convert("RGB").crop(box)
        out.paste(part.resize((panel_w, panel_h), Image.LANCZOS), (0, i * (panel_h + gap)))
    return out


def compose_scene(raw_dir, idx, lang):
    canvas = Image.new("RGBA", (W, H), PAGE_BG + (255,))
    draw_band(canvas, CAPTIONS[idx][lang])
    if idx == 7:
        shot = theme_collage(raw_dir)
    else:
        shot = single_scene(raw_dir, f"s{idx}.png" if idx < 7 else "s8.png")
    x = (W - shot.width) // 2
    y = BAND_H + (H - BAND_H - shot.height) // 2
    paste_with_frame(canvas, shot, x, y)
    return canvas.convert("RGB")


def compose_banner(lang):
    bw, bh = 1024, 500
    img = Image.new("RGB", (bw, bh))
    px = img.load()
    for yy in range(bh):  # суцільна плавна заливка #3949AB -> #283593
        t = yy / (bh - 1)
        c = tuple(int(INDIGO[i] + (INDIGO_DARK[i] - INDIGO[i]) * t) for i in range(3))
        for xx in range(bw):
            px[xx, yy] = c
    d = ImageDraw.Draw(img)
    title = ImageFont.truetype(FONT_BOLD, 120)
    d.text((bw // 2, 150), "Anti PDF", font=title, fill=WHITE, anchor="mm")
    d.line([(bw // 2 - 70, 235), (bw // 2 + 70, 235)], fill=(197, 202, 233), width=4)
    font, lines = wrap_fit(d, BANNER[lang], FONT_REG, bw - 200, 160, start=44, minimum=30)
    y = 270
    for line in lines:
        d.text((bw // 2, y), line, font=font, fill=WHITE, anchor="mt")
        y += int(font.size * 1.25)
    return img


def main():
    if len(sys.argv) != 3:
        print(__doc__)
        return 2
    raw_dir, out_dir = sys.argv[1], sys.argv[2]
    for lang in LANGS:
        folder = os.path.join(out_dir, lang)
        os.makedirs(folder, exist_ok=True)
        for idx in range(1, 9):
            compose_scene(raw_dir, idx, lang).save(os.path.join(folder, f"{idx:02d}.png"), optimize=True)
        compose_banner(lang).save(os.path.join(folder, "banner.png"), optimize=True)
        print("ok", lang)
    return 0


if __name__ == "__main__":
    sys.exit(main())
