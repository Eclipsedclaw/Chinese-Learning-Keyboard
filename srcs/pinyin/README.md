# Pinyin input

The input method is made of these classes, in `srcs/juloo.keyboard2/pinyin`:

- `PinyinDictionary` reads the words, their pronunciation and how likely they are
  from `assets/pinyin.dict`.
- `PinyinDecoder` converts letters into a list of candidates. Digits stand for
  the letters of a phone key, which is how the 9-key layout works.
- `PinyinComposer` remembers what is being typed and what was already chosen.
- `LearnedWords` remembers how many times and in which order words, pairs of
  consecutive words and phrases of up to 8 characters were typed. They are
  proposed first when the same letters are typed again. `TypedText` decides what
  to learn from what is typed, deleted and typed again. Nothing is learned from
  passwords and from text fields that ask for it. `LearnedWordsStorage` saves it
  in a file named `learned_pinyin_words` in the private storage of the app, which
  is excluded from backups.
- `PinyinCandidatesView` shows the letters being typed and the first candidates.
  `PinyinCandidatesPanel` covers the keys to show all of them. The candidates
  are drawn by `CandidatesListView`. After holding a candidate, moving the finger
  down enters its translation and moving it up enters its Pinyin. This can be
  turned off in the settings (`pinyin_swipe`).
- `PinyinReadingsView` is the list of the possible readings of the next syllable.
  It takes the place of the keys on the left of the 9-key layout while typing.
- `JapaneseTranslator` translates the first candidates and what was just entered
  into Japanese, see [below](#japanese-translations). `JapaneseCardView` shows
  the translation of what was just entered, until something else is typed.

The keys that are specific to the 9-key layout are described in
[Possible-key-values.md](../../doc/Possible-key-values.md#pinyin).

## Dictionary

`build_dict.py` generates `assets/pinyin.dict`, which is used by the Pinyin
input method (`srcs/juloo.keyboard2/pinyin`). It is not run during the build.

### Sources

- [rime-ice](https://github.com/iDvel/rime-ice), commit
  `1b6b7d8f02889df9a7fb17e6597bcb4b3835c8f9`, GPL-3.0.
  `cn_dicts/8105.dict.yaml` and `cn_dicts/base.dict.yaml` are used for the
  characters of simplified Chinese, their frequencies, and for recent words.

- [libpinyin](https://github.com/libpinyin/libpinyin), GPL-3.0. The words, the
  word counts and the word pairs come from
  [model20.text.tar.gz](https://downloads.sourceforge.net/libpinyin/models/model20.text.tar.gz).
  Its `opengram.table` contains entries from android-pinyin-ime, which is
  licensed under the Apache License 2.0.

### Updating

Download the files listed above into two directories, then from the root of the
repository:

    python3 srcs/pinyin/build_dict.py RIME_ICE_DIR LIBPINYIN_DIR assets/pinyin.dict

The tests in `test/juloo.keyboard2/pinyin` use the generated dictionary.

## Japanese translations

They are meant for learning vocabulary while typing and can be turned off in the
settings (`pinyin_japanese`). The first five candidates are translated. What was
just entered is shown with its reading in place of the candidates until the next
letter is typed.

`JapaneseTranslator` looks for a translation in this order:

1. The whole text in `assets/japanese.dict`, which is read by
   `JapaneseDictionary`. It contains words and common lines like 晚安.
2. The whole text with `JapaneseGrammar`, which translates short lines like
   我想吃拉面 with simple rules. The rules are in `JapaneseRules`: each one is a
   pattern in Chinese and its translation, the words come from the same file.
   There is no translation if a part of the line is not understood. The result
   is shown with `≈` in front because it is sometimes wrong. A line that ends
   with 把 is translated as if it ended with 吧, `PinyinDecoder` often proposes
   the wrong one.
3. The words that the text is made of, one by one. Complete lines are not used
   inside of a longer text, except for greetings: 好的 is 分かりました but not in
   很好的朋友.

### Format

`assets/japanese.dict` is a UTF-8 text file with one word or common line in each
row, sorted by the bytes of the first column. The columns are separated by tabs:

1. In Chinese, with simplified characters and without punctuation.
2. How it is written in Japanese. This is empty when it is the same as the third
   column. It starts with `=` when the characters are the same as in Chinese,
   even if they are simplified differently. The reading is then shown instead.
3. How it is read, in hiragana and katakana. This is empty for words that have no
   translation. They are listed because they must not be divided into smaller
   words that mean something else.
4. What kind of word it is, for the rules. They don't use the word if this is
   missing. For expressions, this is about the last word: 写真を撮る is `5`.
   Leave it out for a number with a noun like 一个朋友: the rules count by
   themselves and would translate 我的一个朋友 wrongly with it.

| Kind | Meaning | Example |
| :--- | :--- | :--- |
| `1` | Verb, ichidan | 食べる |
| `5` | Verb, godan | 行く |
| `s` | Verb ending with する | 勉強する |
| `k` | Verb ending with くる | 帰ってくる |
| `z` | Noun that becomes a verb with する | 面接 |
| `y` | The same, but it is only a verb in Chinese | 妊娠 (怀孕) |
| `i` | Adjective ending with い | 安い |
| `a` | Adjective followed by な | 便利 |
| `n` | Noun | 給料 |
| `l` | Noun that is a place, where one can go | 銀行 |
| `p` | Complete line, never changed by the rules | おやすみなさい |

### Correcting or adding a word

Change the row of the word with a text editor that keeps the tabs or add a row
anywhere in the file, for example:

    工资	給料	きゅうりょう	n

Then from the root of the repository:

    python3 srcs/pinyin/sort_japanese.py

This tells which rows are not written correctly. If there are none, it sorts the
file.

### Sources

The words were matched by comparing the English definitions of CC-CEDICT and
JMdict, and with the translations found in Wiktionary and in the wordnets. All of
them were then reviewed and corrected with AI assistance, not by a native speaker.
Some of them are still wrong.

- [JMdict](https://www.edrdg.org/wiki/index.php/JMdict-EDICT_Dictionary_Project)
  of 2026-12-28. It is the property of the
  [Electronic Dictionary Research and Development Group](https://www.edrdg.org/)
  and is used in conformance with the Group's
  [licence](https://www.edrdg.org/edrdg/licence.html), which is CC BY-SA 4.0 with
  additional conditions: it must be mentioned in the app and the data must be
  updated regularly.
- [CC-CEDICT](https://cc-cedict.org/wiki/) of 2026-12-28, CC BY-SA 4.0.
- The [Japanese](https://ja.wiktionary.org/) and
  [Chinese](https://zh.wiktionary.org/) editions of Wiktionary, extracted by
  [kaikki.org](https://kaikki.org/), CC BY-SA 4.0.
- [Japanese WordNet](https://bond-lab.github.io/wnja/) and
  [Chinese Open WordNet](https://bond-lab.github.io/cow/). Their licences must be
  included in every copy.
- [OpenCC](https://github.com/BYVoid/OpenCC), Apache License 2.0, to find out
  which words are written with the same characters.
- The word list of [jieba](https://github.com/fxsjy/jieba), MIT License, to find
  out which words are nouns, verbs or places in Chinese.
- To find out which words and lines are common, but not included:
  [FrequencyWords](https://github.com/hermitdave/FrequencyWords), CC BY-SA 4.0,
  the [OpenSubtitles corpus](https://opus.nlpl.eu/datasets/OpenSubtitles) v2018
  made from [www.opensubtitles.org](https://www.opensubtitles.org/), and the
  sentences of [Tatoeba](https://tatoeba.org/), CC BY 2.0 FR.

These sources are shown in the app by `PinyinSourcesPreference`, the text is in
`res/raw/pinyin_sources.html`. `assets/japanese.dict` is available under CC BY-SA
4.0.
