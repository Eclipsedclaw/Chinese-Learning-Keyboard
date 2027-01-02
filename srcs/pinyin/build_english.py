#!/usr/bin/env python3

# Generate assets/english.dict, the English words that are proposed on the 9-key
# Pinyin layout. See README.md for where the input files come from.
#
#   python3 build_english.py AOSP_WORDLIST FREQUENCY_WORDS OUTPUT
#
# The format is described in EnglishDictionary.java.

import math, re, sys

# Costs are [-log(probability)] in tenths of a nat, like in pinyin.dict.
COST_SCALE = 10

# Highest cost in an English text of the words that are included, for each number
# of letters. Many short words are typed with the same keys, only the common ones
# are included.
MAX_COST = {
    3: 112, 4: 125, 5: 132, 6: 137, 7: 140, 8: 142, 9: 145, 10: 146, 11: 146,
    12: 147, 13: 148, 14: 148, 15: 148,
}

# Names and abbreviations must be more common than that.
CAPITALS_PENALTY = 8
ABBREVIATION_PENALTY = 15

# A word like 'apple' is preferred to 'Apple' unless the latter is much more
# common. The unit is the frequencies of AOSP.
LOWER_CASE_BONUS = 12

# 's is not part of the word, except in these.
CONTRACTIONS = set("""
it's that's what's he's she's let's there's here's who's where's how's
""".split())

# How common a word is in English says little about how common it is in the middle
# of a Chinese text, where 'the' is rarely needed. Differences are reduced in a
# way that the sum of the probabilities stays below 1/2.
def cost_in_chinese(cost):
    return 37 + cost * 0.6

# The other half goes to these words, which are often used in a Chinese text, and
# to short phrases. They are added if they are missing from the sources.
def cost_if_common(cost):
    return 55 + cost * 0.1

MISSING_COST = 120
COMMON_WORDS = """
app apps WiFi iPhone iPad iOS Mac MacBook AirPods Android Windows Google YouTube
TikTok WeChat Instagram Facebook Twitter Telegram WhatsApp Netflix Spotify
Bilibili ChatGPT OpenAI Claude Gemini DeepSeek Gmail Outlook Excel PowerPoint
PPT PDF Word Zoom Slack VPN USB GPS CPU GPU SSD HDMI Bluetooth Python Java
JavaScript GitHub Linux API bug debug code coding demo online offline server
link file data video email password download update
meeting offer deadline project report schedule review feedback team leader
manager boss intern interview resume bonus base case plan budget sales marketing
agenda call check confirm cancel book order follow push support issue task
ticket release feature design draft copy KPI CEO CFO CTO
homework assignment quiz midterm final exam paper essay lecture seminar
professor presentation group lab GPA major minor campus credit course class club
freshman sophomore junior senior PhD MBA master dorm roommate library due submit
syllabus transcript TOEFL IELTS GRE
party happy birthday cake coffee latte mocha espresso cappuccino pizza burger
sushi ramen brunch lunch dinner buffet hotpot boba tofu bar pub KTV VIP SPA BBQ
gym yoga hiking camping shopping sale mall outlet brand logo size style fashion
cool nice cute sexy high low down emo crazy chill relax enjoy sorry thanks thank
bye hello okay yes yeah wow please love baby honey dear single crush date dating
vlog vlogger blog blogger podcast live show talk solo rap rapper band fans idol
cosplay anime manga emoji selfie NBA MVP NPC PVP DLC RPG FPS AFK Switch Xbox
PlayStation Steam DIY LOL OMG BTW FYI ASAP DDL COVID
visa apartment lease deposit tax insurance downtown highway parking flight hotel
passport Uber Airbnb Costco Walmart Amazon eBay PayPal Starbucks IKEA Uniqlo Nike
Adidas Tesla BMW
""".split()
COMMON_PHRASES = """
hello world, hi there, hey guys, how are you, nice to meet you, long time no see,
good morning, good afternoon, good evening, good night, good luck, good job,
good idea, well done, see you, see you later, see you soon, see you tomorrow,
take care, bye bye, have fun, have a nice day, have a good day, thank you,
thank you so much, thank you very much, thanks a lot, you're welcome, no problem,
no worries, never mind, of course, sounds good, not bad, so good, so cute, so cool,
very good, excuse me, I'm sorry, so sorry, my bad, I love you, love you, miss you,
I miss you, happy birthday, happy new year, merry christmas, oh my god, come on,
let's go, let me know, let me see, I see, I know, I think, I don't know, no way,
all right, by the way, as soon as possible, in case, to be honest, to do list,
best friend, girl friend, boy friend, final exam, machine learning, deep learning,
big data, face time, part time, full time, check in, check out, happy hour,
office hour, small talk, high school, credit card, gift card, black friday,
work from home, road trip, room tour, no zuo no die, what's up, why not,
you know, I got it, got it, good game, game over, follow up, one on one, show off,
""".replace("\n", " ").split(",")

# Keys that type a word. Anything that is not a letter is not typed.
def phone_keys(word):
    keys = ""
    for c in word.lower():
        if c.isalpha():
            keys += "22233344455566677778889999"[ord(c) - ord("a")]
    return keys

# Yield [word, frequency, flags]. Frequencies are between 0 and 255 on a
# logarithmic scale.
def read_aosp(fname):
    with open(fname, encoding="utf-8") as f:
        for line in f:
            m = re.match(r" word=([^,]*),f=(\d+),flags=([^,]*)"
                         r"(?:,originalFreq=(\d+))?(.*)", line.rstrip("\n"))
            if m is not None:
                word, freq, flags, original, rest = m.groups()
                if "possibly_offensive=true" in rest:
                    flags += ":offensive"
                yield word, max(int(freq), int(original or 0)), flags.split(":")

# Cost that corresponds to the frequency of a word in AOSP. This is the median of
# the costs in FrequencyWords.
def cost_of_freq(freq):
    if freq > 160:
        return 86 - (freq - 160) * 0.85
    return 131 + (100 - freq) * 0.75

# Probability of each word, in lower case.
def read_frequency_words(fname):
    counts = {}
    with open(fname, encoding="utf-8") as f:
        for line in f:
            word, count = line.split()
            counts[word] = int(count)
    total = sum(counts.values())
    return { w: c / total for w, c in counts.items() }

def is_word(word):
    return (re.fullmatch("[A-Za-z]+('[A-Za-z]+)?", word) is not None
            and (not word.endswith("'s") or word in CONTRACTIONS))

# Cost of each word in an English text.
def read_words(aosp_file, freq_file):
    spoken = read_frequency_words(freq_file)
    spellings = {}
    for word, freq, flags in read_aosp(aosp_file):
        if is_word(word) and "offensive" not in flags and "nonword" not in flags:
            spellings.setdefault(word.lower(), []).append((word, freq, flags))
    costs = {}
    for lower, l in spellings.items():
        word, _, flags = max(l, key = lambda s:
                s[1] + (LOWER_CASE_BONUS if s[0] == lower else 0))
        written = math.exp(-cost_of_freq(max( s[1] for s in l )) / COST_SCALE)
        cost = -math.log((written + spoken.get(lower, 0)) / 2) * COST_SCALE
        max_cost = MAX_COST.get(len(phone_keys(word)), 0)
        if word != lower:
            max_cost -= CAPITALS_PENALTY
        if "abbreviation" in flags:
            max_cost -= ABBREVIATION_PENALTY
        if cost <= max_cost:
            costs[word] = cost
    return costs

def main(aosp_file, freq_file, out_file):
    costs = read_words(aosp_file, freq_file)
    common = {}
    for word in COMMON_WORDS:
        cost = MISSING_COST
        for other in [ w for w in costs if w.lower() == word.lower() ]:
            cost = min(cost, costs.pop(other))
        common[word] = cost_if_common(cost)
    for phrase in COMMON_PHRASES:
        if phrase.strip() != "":
            common[phrase.strip()] = cost_if_common(MISSING_COST)
    final = { w: cost_in_chinese(c) for w, c in costs.items() }
    final.update(common)
    # The same word would be proposed twice
    assert len(set( w.lower() for w in final )) == len(final)
    lines = sorted( (phone_keys(w), round(c), w) for w, c in final.items() )
    with open(out_file, "w", encoding="utf-8", newline="\n") as out:
        for _, cost, word in lines:
            out.write("%s\t%d\n" % (word, cost))
    print("%d words, %d typed with the same keys as an other one" % (
        len(lines), len(lines) - len(set( k for k, _, _ in lines ))))
    print("Sum of the probabilities: %.2f, %.2f for the common words" % tuple(
        sum( math.exp(-c / COST_SCALE) for c in l )
        for l in (final.values(), common.values())))

main(*sys.argv[1:])
