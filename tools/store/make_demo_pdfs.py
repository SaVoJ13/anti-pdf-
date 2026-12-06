#!/usr/bin/env python3
"""Генератор вигаданих демо-PDF для знімків магазину (Python 3 + Pillow, шрифт Segoe UI з Windows).

Усе вигадане: без реальних імен, людей, брендів і кодів. Сторінки растрові (для скриншотів цього достатньо).
    python tools/store/make_demo_pdfs.py <out_dir>
Створює у <out_dir>/<мова>/ : reading-demo.pdf (2 стор.), form-demo.pdf (1 стор.), а також <out_dir>/organizer-demo.pdf (8 стор., без тексту мовою).
Мови: uk, en, de, es, ru. Файли НЕ комітяться (лише цей скрипт).
"""
import math
import os
import sys

from PIL import Image, ImageDraw, ImageFont

PW, PH = 1240, 1754  # A4 при 150 dpi
INK = (28, 27, 31)
FONT = "C:/Windows/Fonts/segoeui.ttf"
FONT_B = "C:/Windows/Fonts/segoeuib.ttf"

TEXT = {
    "uk": {
        "title": "Ранок над озером",
        "p1": ["Туман повільно здіймався над водою, і перші промені сонця торкалися вершин. Стежка вела вздовж берега, де росли високі сосни.",
               "Вигадана історія про недільну мандрівку: теплий чай у термосі, плед на камені й година тиші без поспіху."],
        "cap": "Малюнок: гори, озеро й сонце (намальовано, не фото).",
        "h2": "Стежка до перевалу",
        "p2": ["Далі дорога піднімалася лугами. Вітер ніс запах трав, а далеко внизу блищала вузька смужка річки.",
               "На перевалі мандрівники зупинилися, щоб помилуватися долиною. Звідси здавалося, що весь світ тихий і широкий."],
        "form_title": "Заява (зразок)", "f1": "Згоден з умовами", "f2": "Потрібна копія", "f3": "Надіслати поштою",
        "name": "Ім'я:", "city": "Місто:", "sign": "Підпис:",
    },
    "en": {
        "title": "Morning by the Lake",
        "p1": ["Mist rose slowly from the water as the first rays of sun touched the peaks. The path followed the shore, lined with tall pines.",
               "A made-up story about a Sunday walk: warm tea in a flask, a blanket on a rock and an unhurried hour of quiet."],
        "cap": "Picture: mountains, lake and sun (drawn, not a photo).",
        "h2": "The Path to the Pass",
        "p2": ["Further on, the road climbed through meadows. The wind carried the scent of grass, and far below a thin ribbon of river glittered.",
               "At the pass the walkers stopped to admire the valley. From here the whole world seemed quiet and wide."],
        "form_title": "Application (sample)", "f1": "I agree to the terms", "f2": "A copy is needed", "f3": "Send by post",
        "name": "Name:", "city": "City:", "sign": "Signature:",
    },
    "de": {
        "title": "Morgen am See",
        "p1": ["Nebel stieg langsam über dem Wasser auf, und die ersten Sonnenstrahlen berührten die Gipfel. Der Pfad folgte dem Ufer, gesäumt von hohen Kiefern.",
               "Eine erfundene Geschichte über einen Sonntagsspaziergang: warmer Tee in der Thermoskanne, eine Decke auf dem Fels und eine ruhige Stunde ohne Eile."],
        "cap": "Bild: Berge, See und Sonne (gezeichnet, kein Foto).",
        "h2": "Der Weg zum Pass",
        "p2": ["Weiter oben stieg die Straße durch Wiesen an. Der Wind trug den Duft von Gras, und tief unten glitzerte ein schmales Flussband.",
               "Auf dem Pass hielten die Wanderer an, um das Tal zu bewundern. Von hier schien die ganze Welt still und weit."],
        "form_title": "Antrag (Muster)", "f1": "Ich stimme den Bedingungen zu", "f2": "Eine Kopie ist nötig", "f3": "Per Post senden",
        "name": "Name:", "city": "Stadt:", "sign": "Unterschrift:",
    },
    "es": {
        "title": "Mañana junto al lago",
        "p1": ["La niebla subía despacio sobre el agua y los primeros rayos del sol tocaban las cumbres. El sendero seguía la orilla, entre altos pinos.",
               "Una historia inventada sobre un paseo de domingo: té caliente en el termo, una manta sobre una roca y una hora de calma sin prisa."],
        "cap": "Imagen: montañas, lago y sol (dibujado, no es una foto).",
        "h2": "El camino al puerto",
        "p2": ["Más adelante, el camino subía entre prados. El viento traía olor a hierba y, muy abajo, brillaba una fina cinta de río.",
               "En el puerto los caminantes se detuvieron a admirar el valle. Desde allí todo el mundo parecía callado y ancho."],
        "form_title": "Solicitud (modelo)", "f1": "Acepto las condiciones", "f2": "Se necesita una copia", "f3": "Enviar por correo",
        "name": "Nombre:", "city": "Ciudad:", "sign": "Firma:",
    },
    "ru": {
        "title": "Утро над озером",
        "p1": ["Туман медленно поднимался над водой, и первые лучи солнца касались вершин. Тропа вела вдоль берега, где росли высокие сосны.",
               "Придуманная история о воскресной прогулке: горячий чай в термосе, плед на камне и час тишины без спешки."],
        "cap": "Рисунок: горы, озеро и солнце (нарисовано, не фото).",
        "h2": "Тропа к перевалу",
        "p2": ["Дальше дорога поднималась по лугам. Ветер нёс запах трав, а далеко внизу блестела узкая полоска реки.",
               "На перевале путники остановились, чтобы полюбоваться долиной. Отсюда казалось, что весь мир тихий и широкий."],
        "form_title": "Заявление (образец)", "f1": "Согласен с условиями", "f2": "Нужна копия", "f3": "Отправить по почте",
        "name": "Имя:", "city": "Город:", "sign": "Подпись:",
    },
}


def wrap(draw, text, font, max_w):
    lines, cur = [], ""
    for w in text.split():
        t = (cur + " " + w).strip()
        if draw.textlength(t, font=font) <= max_w:
            cur = t
        else:
            lines.append(cur)
            cur = w
    lines.append(cur)
    return lines


def paragraph(d, text, x, y, font, max_w, gap=14):
    for line in wrap(d, text, font, max_w):
        d.text((x, y), line, font=font, fill=INK)
        y += int(font.size * 1.45)
    return y + gap


def landscape(w, h):
    """Вигадана ілюстрація: небо, сонце, гори, озеро, сосни. Без людей і брендів."""
    img = Image.new("RGB", (w, h))
    d = ImageDraw.Draw(img)
    for y in range(h):
        t = y / h
        d.line([(0, y), (w, y)], fill=(int(70 + 150 * t), int(130 + 100 * t), int(210 + 30 * t)))
    d.ellipse([w * 0.70, h * 0.10, w * 0.70 + 110, h * 0.10 + 110], fill=(255, 214, 79))
    d.polygon([(0, h * 0.62), (w * 0.22, h * 0.25), (w * 0.42, h * 0.58), (w * 0.58, h * 0.30), (w * 0.80, h * 0.60), (w, h * 0.42), (w, h * 0.7), (0, h * 0.7)], fill=(92, 107, 150))
    d.polygon([(0, h * 0.70), (w * 0.30, h * 0.46), (w * 0.55, h * 0.70)], fill=(70, 120, 110))
    d.rectangle([0, h * 0.68, w, h], fill=(76, 130, 190))  # озеро
    d.rectangle([0, h * 0.88, w, h], fill=(110, 165, 90))  # берег
    for tx in (w * 0.08, w * 0.17, w * 0.90):
        d.polygon([(tx, h * 0.72), (tx - 34, h * 0.93), (tx + 34, h * 0.93)], fill=(40, 95, 60))
        d.rectangle([tx - 5, h * 0.93, tx + 5, h * 0.97], fill=(90, 60, 40))
    return img


def reading_pages(t):
    f_title, f_h2 = ImageFont.truetype(FONT_B, 64), ImageFont.truetype(FONT_B, 46)
    f_body, f_cap = ImageFont.truetype(FONT, 36), ImageFont.truetype(FONT, 26)
    m = 110
    p1 = Image.new("RGB", (PW, PH), "white")
    d = ImageDraw.Draw(p1)
    d.text((m, 120), t["title"], font=f_title, fill=(57, 73, 171))
    y = 250
    for para in t["p1"]:
        y = paragraph(d, para, m, y, f_body, PW - 2 * m)
    pic = landscape(PW - 2 * m, 640)
    p1.paste(pic, (m, y + 20))
    d.text((m, y + 680), t["cap"], font=f_cap, fill=(90, 90, 100))
    p2 = Image.new("RGB", (PW, PH), "white")
    d = ImageDraw.Draw(p2)
    d.text((m, 120), t["h2"], font=f_h2, fill=(57, 73, 171))
    y = 230
    for para in t["p2"]:
        y = paragraph(d, para, m, y, f_body, PW - 2 * m)
    return [p1, p2]


def form_page(t):
    f_title, f_body = ImageFont.truetype(FONT_B, 60), ImageFont.truetype(FONT, 40)
    m = 130
    img = Image.new("RGB", (PW, PH), "white")
    d = ImageDraw.Draw(img)
    d.text((m, 130), t["form_title"], font=f_title, fill=(57, 73, 171))
    y = 330
    for key in ("f1", "f2", "f3"):
        d.rectangle([m, y, m + 56, y + 56], outline=INK, width=4)
        d.text((m + 100, y + 2), t[key], font=f_body, fill=INK)
        y += 130
    y += 90
    for key in ("name", "city"):
        d.text((m, y), t[key], font=f_body, fill=INK)
        d.line([(m + 330, y + 52), (PW - m, y + 52)], fill=INK, width=3)
        y += 130
    y += 60
    d.text((m, y), t["sign"], font=f_body, fill=INK)
    d.line([(m + 330, y + 52), (PW - m - 200, y + 52)], fill=INK, width=3)
    return [img]


def organizer_pages():
    pal = [(232, 245, 233), (227, 242, 253), (255, 243, 224), (243, 229, 245),
           (224, 242, 241), (255, 235, 238), (241, 248, 233), (232, 234, 246)]
    pages = []
    for i, c in enumerate(pal, 1):
        img = Image.new("RGB", (PW, PH), c)
        d = ImageDraw.Draw(img)
        d.text((PW // 2, 330), str(i), font=ImageFont.truetype(FONT_B, 360), fill=(57, 73, 171), anchor="mm")
        for k in range(7):
            d.rounded_rectangle([140, 640 + k * 120, PW - 140 - (k % 3) * 160, 680 + k * 120], 14, fill=(160, 168, 200))
        d.ellipse([PW // 2 - 170, 1480, PW // 2 + 170, 1700], fill=(197, 202, 233))
        pages.append(img)
    return pages


def save_pdf(pages, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    pages[0].save(path, "PDF", resolution=150.0, save_all=True, append_images=pages[1:])


def main():
    if len(sys.argv) != 2:
        print(__doc__)
        return 2
    out = sys.argv[1]
    for lang, t in TEXT.items():
        save_pdf(reading_pages(t), os.path.join(out, lang, "reading-demo.pdf"))
        save_pdf(form_page(t), os.path.join(out, lang, "form-demo.pdf"))
    save_pdf(organizer_pages(), os.path.join(out, "organizer-demo.pdf"))
    print("ok", out)
    return 0


if __name__ == "__main__":
    sys.exit(main())
