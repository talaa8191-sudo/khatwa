#!/usr/bin/env python3
"""يرسم لقطة محرر كود من ملف حقيقي، بنفس أسلوب لقطة اليوم الأول.

الاستخدام: render-devlog.py <file> <start> <end> <day-label> <output.png>
"""
import re
import sys

from PIL import Image, ImageDraw, ImageFont

W, H = 1600, 1000
BG = (30, 30, 30)
SIDEBAR = (37, 37, 38)
TOPBAR = (51, 51, 51)
STATUS = (0, 122, 204)
TEXT = (212, 212, 212)
MUTED = (150, 150, 150)
KEYWORD = (255, 107, 90)
TYPE = (0, 200, 190)
NUMBER = (181, 154, 255)
STRING = (152, 195, 121)
COMMENT = (140, 160, 140)

MONO = "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf"
SANS = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
# DejaVu يغطي العربي واللاتيني معاً، فلا تظهر مربعات في التعليقات المختلطة
ARABIC = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"

KEYWORDS = {
    "package", "import", "public", "private", "final", "class", "static",
    "void", "int", "float", "boolean", "return", "if", "else", "while",
    "for", "new", "null", "true", "false", "this", "switch", "case",
    "break", "long",
}

SIDEBAR_FILES = [
    "MainActivity.java", "Habit.java", "HabitStore.java",
    "HabitOrder.java", "Streaks.java", "Reminders.java",
    "ReminderTimes.java", "ReminderReceiver.java", "DEVLOG.md",
]


def font(path, size):
    return ImageFont.truetype(path, size)


def draw_code_line(draw, x, y, line, code_font, arabic_font):
    """تلوين بسيط: تعليقات، كلمات مفتاحية، أنواع، أرقام، نصوص."""
    stripped = line.lstrip()
    if stripped.startswith(("*", "//", "/*")):
        draw.text((x, y), line, font=arabic_font, fill=COMMENT)
        return
    tokens = re.findall(r'"(?:[^"\\]|\\.)*"|[A-Za-z_$][\w$]*|\d[\w.]*|\s+|.', line)
    cursor = x
    for token in tokens:
        if token.startswith('"'):
            color, f = STRING, arabic_font
        elif token in KEYWORDS:
            color, f = KEYWORD, code_font
        elif token[:1].isupper():
            color, f = TYPE, code_font
        elif token[:1].isdigit():
            color, f = NUMBER, code_font
        else:
            color, f = TEXT, code_font
        draw.text((cursor, y), token, font=f, fill=color)
        cursor += draw.textlength(token, font=f)


def main():
    path, start, end, day_label, output = (
        sys.argv[1], int(sys.argv[2]), int(sys.argv[3]), sys.argv[4], sys.argv[5])
    lines = open(path, encoding="utf-8").read().splitlines()[start - 1:end]
    name = path.rsplit("/", 1)[-1]

    img = Image.new("RGB", (W, H), BG)
    draw = ImageDraw.Draw(img)
    ui = font(SANS, 26)
    ui_ar = font(ARABIC, 26)
    code = font(MONO, 23)
    code_ar = font(ARABIC, 23)
    sidebar = font(SANS, 21)

    # الشريط العلوي وتبويب الملف
    draw.rectangle([0, 0, W, 64], fill=TOPBAR)
    for i, color in enumerate([(255, 95, 86), (255, 189, 46), (39, 201, 63)]):
        cx = 34 + i * 42
        draw.ellipse([cx - 13, 19, cx + 13, 45], fill=color)
    draw.rounded_rectangle([170, 10, 500, 64], radius=10, fill=BG)
    draw.text((196, 24), name, font=ui, fill=TEXT)
    draw.text((462, 24), "×", font=ui, fill=MUTED)

    # الشريط الجانبي
    draw.rectangle([0, 64, 320, H - 48], fill=SIDEBAR)
    draw.text((28, 92), "khatwa/", font=ui, fill=MUTED)
    y = 148
    for entry in SIDEBAR_FILES:
        if entry == name:
            draw.rectangle([0, y - 6, 320, y + 40], fill=STATUS)
            draw.text((28, y), "▸ " + entry, font=sidebar, fill=(255, 255, 255))
        else:
            draw.text((52, y), entry, font=sidebar, fill=MUTED)
        y += 56

    # الكود مع أرقام الأسطر الحقيقية
    y = 96
    for offset, line in enumerate(lines):
        draw.text((368, y), str(start + offset), font=code, fill=(110, 110, 110),
                  anchor="ra")
        draw_code_line(draw, 404, y, line.expandtabs(4), code, code_ar)
        y += 37

    # شريط الحالة
    draw.rectangle([0, H - 48, W, H], fill=STATUS)
    draw.text((24, H - 38), "Java  •  UTF-8  •", font=ui, fill=(255, 255, 255))
    draw.text((250, H - 40), "خطوة — " + day_label, font=ui_ar,
              fill=(255, 255, 255))

    img.save(output)
    print(output, img.size)


if __name__ == "__main__":
    main()
