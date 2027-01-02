#!/usr/bin/env python3

# Sort and check assets/japanese.dict after it was edited by hand. The format is
# described in README.md. Nothing is written if there is a mistake.
#
#   python3 srcs/pinyin/sort_japanese.py [FILE]
#   python3 srcs/pinyin/sort_japanese.py --check [FILE]
#
# With --check, the file is not changed and it must already be sorted.

import re, sys

DEFAULT_FILE = "assets/japanese.dict"

# The class of a word and how it ends. The verbs and the adjectives are conjugated
# by JapaneseGrammar.java, which relies on this.
KINDS = {
    "1": "る", "5": "[うくぐすつぬぶむる]", "s": "する", "k": "くる|来る",
    "z": "", "y": "", "i": "い", "a": "", "n": "", "l": "", "p": "",
    "h": "", "c": "",
}

HIRAGANA_KATAKANA = re.compile("[ぁ-ゖァ-ヺー・、]+")
KANJI = re.compile("[一-鿿]")

def check_line(line):
    """Return what is wrong with a line or None."""
    cols = line.split("\t")
    if len(cols) not in (3, 4):
        return "%d columns instead of 3 or 4, they are separated by tabs" % len(cols)
    chinese, writing, reading = cols[:3]
    if chinese == "" or re.search(r"\s", chinese):
        return "the first column must be a Chinese word without spaces"
    if any(c != c.strip() for c in cols):
        return "space at the beginning or at the end of a column"
    if reading == "":
        if writing != "" or len(cols) == 4:
            return "the reading is missing"
        return None
    if not HIRAGANA_KATAKANA.fullmatch(reading):
        return "the reading '%s' must be written with kana only" % reading
    if writing == reading:
        return "the second column must be empty when it is the same as the reading"
    if writing.startswith("=") and not KANJI.search(writing):
        return "'=' is for words written with the same kanji as in Chinese"
    if len(cols) == 4:
        kind = cols[3]
        if kind not in KINDS:
            return "unknown kind '%s'" % kind
        for text in (reading, writing.removeprefix("=") or reading):
            if not re.search("(%s)$" % KINDS[kind], text):
                return "'%s' can't be of kind '%s'" % (text, kind)
        if kind in ("1", "5") and writing != "" and writing[-1] != reading[-1]:
            return "'%s' and '%s' must end in the same way" % (writing, reading)
    return None

def read(path):
    """Return the lines and the list of mistakes."""
    with open(path, encoding="utf-8", newline="") as inp:
        text = inp.read()
    # Some editors add these
    text = text.removeprefix("\ufeff").replace("\r\n", "\n")
    lines = {}
    mistakes = []
    for i, line in enumerate(text.split("\n"), 1):
        if line == "":
            continue
        mistake = check_line(line)
        word = line.split("\t")[0]
        if mistake is None and word in lines:
            mistake = "already on line %d" % lines[word][0]
        if mistake is None:
            lines[word] = (i, line)
        else:
            mistakes.append("line %d: %s: %s" % (i, word, mistake))
    return [ line for _, line in lines.values() ], mistakes

def main(args):
    only_check = "--check" in args
    files = [ a for a in args if a != "--check" ]
    path = files[0] if files else DEFAULT_FILE
    lines, mistakes = read(path)
    if mistakes:
        print("\n".join(mistakes))
        print("%s: %d mistakes, not changed" % (path, len(mistakes)))
        return 1
    # JapaneseDictionary.java compares the bytes of the first column. Tabs are
    # smaller than any other character so it's the same as comparing the lines.
    result = b"".join(sorted( (l + "\n").encode("utf-8") for l in lines ))
    with open(path, "rb") as inp:
        changed = inp.read() != result
    if changed and only_check:
        print("%s: not sorted" % path)
        return 1
    if changed:
        with open(path, "wb") as out:
            out.write(result)
    translated = sum( l.split("\t")[2] != "" for l in lines )
    print("%s: %d translations and %d words without translation, %s" % (
        path, translated, len(lines) - translated,
        "sorted" if changed else "nothing to change"))
    return 0

sys.exit(main(sys.argv[1:]))
