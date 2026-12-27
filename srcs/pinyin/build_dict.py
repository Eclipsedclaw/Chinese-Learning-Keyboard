#!/usr/bin/env python3

# Generate assets/pinyin.dict, the dictionary used by the Pinyin input method.
# See README.md for where the input files come from and how to run this script.
#
#   python3 build_dict.py RIME_ICE_DIR LIBPINYIN_DIR OUTPUT
#
# The format is described in [write_dict] and is read by PinyinDictionary.java.

import array, collections, glob, math, os, re, struct, sys

VERSION = 1

# Words longer than this are not included, they are typed as several words.
MAX_WORD_LEN = 8

# Words of rime-ice that are not known to the language model are only kept when
# their weight is at least this. The weight is not a real word count.
MIN_RIME_WEIGHT = 500

# Highest count given to a word that is not known to the language model. The
# weights of rime-ice contain arbitrary values that must not be trusted.
MAX_ESTIMATED_COUNT = 300

# Number of word pairs to keep, the most useful ones are kept.
MAX_PAIRS = 600000
MIN_PAIR_COUNT = 3

# The parameters below were chosen by measuring the accuracy of the conversion
# on sentences from Tatoeba.

# Cost added to every words, this favors long words.
WORD_COST = 25

# How much to trust the word pairs, the lower the more they are trusted.
SMOOTHING = 4

# The corpus used by libpinyin is formal. Give more weight to the characters
# often used on their own in conversations by adding the character frequencies
# from rime-ice. This is relative to the total number of words.
CHAR_FREQ_WEIGHT = 0.5

# Costs are [-log(probability)] in tenths of a nat, stored on a byte.
COST_SCALE = 10

# ID of words that are not known to the language model
LM_NONE = 0

def cost(p):
    return -math.log(p) * COST_SCALE

def to_byte(c):
    return max(0, min(255, round(c)))

# Yield [word, list of syllables, weight]
def read_rime(fname):
    in_body = False
    with open(fname, encoding="utf-8") as f:
        for line in f:
            line = line.rstrip("\n")
            if line == "...":
                in_body = True
            elif in_body and line and not line.startswith("#"):
                word, pinyin, weight = line.split("\t")
                yield word, tuple(pinyin.split()), int(weight)

# Yield [word, list of syllables, frequency of the pronunciation]
def read_libpinyin_table(fname):
    with open(fname, encoding="utf-8") as f:
        for line in f:
            p = line.split()
            if len(p) == 4:
                yield p[1], tuple(p[0].split("'")), int(p[3])

# Return the word counts and an iterator over the pair counts.
def read_language_model(fname):
    counts = collections.Counter()
    pairs = collections.Counter()
    section = None
    with open(fname, encoding="utf-8") as f:
        for line in f:
            p = line.split()
            if p[0] in ("\\1-gram", "\\2-gram"):
                section = p[0]
            elif section == "\\1-gram" and len(p) == 5:
                counts[p[2]] += int(p[4])
            elif section == "\\2-gram" and len(p) == 7:
                pairs[(p[2], p[4])] += int(p[6])
    return counts, pairs

# Libpinyin and rime-ice agree on the spelling of 'ü' after 'n' and 'l' (nv,
# lv, nve, lve). Rime has a few readings that are only variants of others.
def valid_syllables(chars):
    return set(( s for _, (s,), _ in chars ))

# Estimate the count of the words that are in rime-ice but not in the language
# model by looking at the words that are in both.
def estimate_count(weight):
    points = [ (0, 1), (3, 3), (4, 12), (5, 100), (5.5, 300) ]
    x = math.log10(max(weight, 1))
    for (x0, y0), (x1, y1) in zip(points, points[1:]):
        if x <= x1:
            t = (x - x0) / (x1 - x0)
            return math.exp(math.log(y0) * (1 - t) + math.log(y1) * t)
    return MAX_ESTIMATED_COUNT

# Return a dict from words to a dict of their pronunciations to the probability
# of that pronunciation.
def pronunciations(rime, libpinyin, chars, is_word):
    prons = {}
    def add(word, pinyin, w):
        d = prons.setdefault(word, {})
        d[pinyin] = d.get(pinyin, 0) + w
    for word, pinyin, freq in libpinyin:
        if is_word(word, pinyin):
            add(word, pinyin, max(freq, 1))
    in_libpinyin = { w: sum(d.values()) for w, d in prons.items() }
    # The pronunciations of the characters in rime-ice are the reference.
    for word, pinyin, weight in chars:
        total = in_libpinyin.get(word, 0)
        if total == 0:
            add(word, pinyin, max(weight, 1))
        elif pinyin not in prons[word]:
            add(word, pinyin, max(1, total * 0.001))
    for word, pinyin, weight in rime:
        if word not in in_libpinyin:
            add(word, pinyin, 1)
        elif pinyin not in prons[word]:
            add(word, pinyin, in_libpinyin[word] * 0.05)
    # Normalize and remove bogus alternatives
    for word, d in prons.items():
        total = sum(d.values())
        limit = 0.05 if len(word) > 1 else 0
        prons[word] = { p: w / total for p, w in d.items() if w / total >= limit }
    return prons

def build(rime_dir, libpinyin_dir):
    def rime_file(name):
        return read_rime(os.path.join(rime_dir, name + ".dict.yaml"))
    chars = list(rime_file("8105"))
    # Characters of simplified Chinese
    simplified = set(( c for c, _, _ in chars ))
    syllables = sorted(valid_syllables(chars))
    syllables_set = set(syllables)
    def is_word(word, pinyin):
        return len(word) == len(pinyin) <= MAX_WORD_LEN \
            and all(( c in simplified for c in word )) \
            and all(( s in syllables_set for s in pinyin ))
    counts, pairs = read_language_model(
        os.path.join(libpinyin_dir, "interpolation2.text"))
    # Rime-ice, words not in the language model might be ignored
    rime = [ e for e in rime_file("base")
            if is_word(e[0], e[1]) and (e[2] >= MIN_RIME_WEIGHT or e[0] in counts) ]
    libpinyin = [ e for f in sorted(glob.glob(os.path.join(libpinyin_dir, "*.table")))
                 if os.path.basename(f) != "punct.table"
                 for e in read_libpinyin_table(f) ]
    prons = pronunciations(rime, libpinyin, chars, is_word)
    # Word probabilities
    rime_weight = {}
    for word, _, weight in rime:
        rime_weight[word] = max(weight, rime_weight.get(word, 0))
    known = { w: c for w, c in counts.items() if w in prons }
    word_count = {
            w: known.get(w) or (0.3 if len(w) == 1 else
                                estimate_count(rime_weight.get(w, 0)))
            for w in prons }
    total = sum(word_count.values())
    total_chars = sum(( weight for _, _, weight in chars ))
    char_weight = {}
    for c, _, weight in chars:
        char_weight[c] = max(weight, char_weight.get(c, 0))
    for c, weight in char_weight.items():
        word_count[c] += CHAR_FREQ_WEIGHT * total * weight / total_chars
    total = sum(word_count.values())
    p1 = { w: c / total for w, c in word_count.items() }
    # Language model. Word pairs use Witten-Bell smoothing: seeing [w] after [v]
    # has the probability [(c(v,w) + t(v) * p(w)) / (n(v) + t(v))].
    lm_words = [ None ] + sorted(known, key=lambda w: (-known[w], w))
    lm_ids = { w: i for i, w in enumerate(lm_words) if w is not None }
    assert len(lm_words) < 65536
    n, t = collections.Counter(), collections.Counter()
    for (v, w), c in pairs.items():
        n[v] += c
        t[v] += SMOOTHING
    # Cost of a word following [v] when the pair is not in the dictionary.
    backoff = [ to_byte(cost(t[v] / (n[v] + t[v]))) if n[v] > 0 else 0
               for v in lm_words ]
    kept = []
    for (v, w), c in pairs.items():
        if c < MIN_PAIR_COUNT or v not in lm_ids or w not in known:
            continue
        # How much cheaper [w] is after [v] compared to an unknown pair.
        gain = math.log(1 + c / (t[v] * p1[w])) * COST_SCALE
        if gain >= 5:
            kept.append((c * gain, lm_ids[v], lm_ids[w], to_byte(gain)))
    kept.sort(reverse=True)
    kept = sorted(( e[1:] for e in kept[:MAX_PAIRS] ))
    # Tables of words, one for each word length
    syllable_ids = { s: i for i, s in enumerate(syllables) }
    char_list = sorted(simplified)
    char_ids = { c: i for i, c in enumerate(char_list) }
    tables = [ [] for _ in range(MAX_WORD_LEN) ]
    for word, ps in prons.items():
        for pinyin, share in ps.items():
            tables[len(word) - 1].append((
                [ syllable_ids[s] for s in pinyin ],
                cost(p1[word] * share) + WORD_COST,
                [ char_ids[c] for c in word ],
                lm_ids.get(word, LM_NONE)))
    for t_ in tables:
        t_.sort()
    return syllables, char_list, tables, backoff, kept

# All the numbers are big-endian. Characters and syllables are represented as
# the index in the corresponding list. The words in each table are sorted by
# syllables first then by cost.
def write_dict(out, syllables, char_list, tables, backoff, pairs):
    def u8s(xs): out.write(bytes(xs))
    def u16s(xs):
        a = array.array("H", xs)
        if sys.byteorder == "little": a.byteswap()
        out.write(a.tobytes())
    def u32s(xs):
        for x in xs: out.write(struct.pack(">I", x))
    out.write(b"UKPINYIN")
    u8s([ VERSION ])
    u16s([ len(syllables) ])
    for s in syllables:
        u8s([ len(s) ])
        out.write(s.encode("ascii"))
    u16s([ len(char_list) ])
    u32s(map(ord, char_list))
    u8s([ len(tables) ])
    for t in tables:
        u32s([ len(t) ])
        u16s(( s for row in t for s in row[0] ))
        u16s(( c for row in t for c in row[2] ))
        u8s(( to_byte(row[1]) for row in t ))
        u16s(( row[3] for row in t ))
    # Word pairs, grouped by the first word
    u16s([ len(backoff) ])
    u8s(backoff)
    u32s([ len(pairs) ])
    starts = [ 0 ] * (len(backoff) + 1)
    for v, _, _ in pairs:
        starts[v + 1] += 1
    for i in range(len(backoff)):
        starts[i + 1] += starts[i]
    u32s(starts)
    u16s(( w for _, w, _ in pairs ))
    u8s(( g for _, _, g in pairs ))

if __name__ == "__main__":
    if len(sys.argv) != 4:
        sys.exit("Usage: build_dict.py RIME_ICE_DIR LIBPINYIN_DIR OUTPUT")
    d = build(sys.argv[1], sys.argv[2])
    with open(sys.argv[3], "wb") as out:
        write_dict(out, *d)
    print("words per length:", [ len(t) for t in d[2] ], "pairs:", len(d[4]))
