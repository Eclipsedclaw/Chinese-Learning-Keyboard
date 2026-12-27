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
  are drawn by `CandidatesListView`.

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
