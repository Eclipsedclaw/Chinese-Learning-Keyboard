package juloo.keyboard2.pinyin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** The words that were just typed before the cursor, from which [LearnedWords]
    learns. They are learned right away but are forgotten if they are deleted
    because they were not what the user wanted.

    Words that are typed one after an other are also learned as a whole. A name
    typed one character at a time is proposed when it is typed at once later.
    This is called a run. */
final class TypedText
{
  static final int MAX_ENTRIES = 32;

  /** [null] until it is loaded. */
  PinyinDictionary _dict = null;
  /** Nothing is learned if this is [null]. */
  LearnedWords _learned = null;
  final List<Entry> _entries = new ArrayList<Entry>();
  /** The runs that were learned so far. They are not updated when something is
      deleted until something else is typed. */
  List<int[]> _runs = new ArrayList<int[]>();
  /** Number of characters that were deleted from the last entry. */
  int _deleted = 0;
  /** The entry that was just deleted, if what it contains is still learned. */
  Entry _removed = null;

  /** What was typed and converted at once. */
  static final class Entry
  {
    /** The word before this entry or [NO_WORD]. */
    final int prev;
    /** The words of each candidate that was chosen. */
    final List<int[]> choices;
    /** The words of all the candidates. */
    final int[] words;
    /** Whether the user chose something else than the first candidate. */
    final boolean chosen;

    Entry(int p, List<int[]> cs, boolean c)
    {
      prev = p;
      choices = cs;
      words = concat(cs);
      chosen = c;
    }

    List<int[]> phrases()
    {
      List<int[]> res = new ArrayList<int[]>();
      add_phrase(res, words);
      for (int[] c : choices)
        add_phrase(res, c);
      return res;
    }
  }

  void set_dictionary(PinyinDictionary dict)
  {
    clear();
    _dict = dict;
  }

  /** [learned] might be [null] to not learn anything. */
  void set_learned_words(LearnedWords learned)
  {
    clear();
    _learned = learned;
  }

  /** The word before the cursor or [NO_WORD] if it is not known. */
  int last_word()
  {
    if (_entries.size() == 0)
      return PinyinDictionary.NO_WORD;
    Entry last = _entries.get(_entries.size() - 1);
    List<int[]> choices = remaining_choices(last);
    if (choices == null)
      return PinyinDictionary.NO_WORD;
    int[] words = choices.get(choices.size() - 1);
    return words[words.length - 1];
  }

  /** Something was typed. [chosen] is whether the user chose something else
      than the first candidate. */
  void enter(List<int[]> choices, boolean chosen)
  {
    for (int w : concat(choices))
      if (w == PinyinDictionary.NO_WORD) // Letters that couldn't be converted
      {
        clear();
        return;
      }
    // What comes after an English word is not the continuation of what is before
    List<int[]> consecutive = new ArrayList<int[]>();
    for (int[] c : choices)
    {
      int start = 0;
      for (int i = 0; i <= c.length; i++)
      {
        if (i < c.length && PinyinDictionary.is_word(c[i]))
          continue;
        if (i > start)
          consecutive.add(Arrays.copyOfRange(c, start, i));
        start = i + 1;
        if (i == c.length)
          break;
        enter_words(consecutive, chosen);
        clear();
        consecutive = new ArrayList<int[]>();
      }
    }
    enter_words(consecutive, chosen);
  }

  void enter_words(List<int[]> choices, boolean chosen)
  {
    if (choices.size() == 0)
      return;
    int[] words = concat(choices);
    if (_removed != null && is_replaced(_removed.words, words))
      learn(_removed, -1);
    _removed = null;
    if (_entries.size() == 0) // Everything was deleted
    {
      for (int[] r : _runs)
        if (is_replaced(r, words))
          learn_run(r, -1);
      _runs.clear();
    }
    List<int[]> remaining = remove_deleted();
    if (remaining == null)
      clear();
    else if (remaining.size() > 0)
    {
      // The end of the last entry was replaced
      remaining.addAll(choices);
      choices = remaining;
      chosen = true;
    }
    add(choices, chosen);
  }

  /** The character before the cursor was deleted. */
  void backspace()
  {
    if (_entries.size() == 0)
      return;
    _deleted++;
    Entry last = _entries.get(_entries.size() - 1);
    if (_deleted < PinyinDictionary.length(last.words))
      return;
    _deleted = 0;
    remove_last();
    // The first candidate was probably wrong. On the other hand, something that
    // was chosen on purpose is only wrong if it is replaced.
    if (last.chosen)
      _removed = last;
    else
      learn(last, -1);
  }

  /** What is before the cursor is no longer known. What was learned so far
      becomes definitive. */
  void clear()
  {
    List<int[]> remaining = remove_deleted();
    if (remaining != null && remaining.size() > 0)
      add(remaining, true);
    else if (_entries.size() > 0)
      refresh_runs();
    _entries.clear();
    _runs.clear();
    _removed = null;
  }

  void add(List<int[]> choices, boolean chosen)
  {
    if (_entries.size() == MAX_ENTRIES)
      clear();
    Entry e = new Entry(last_word(), choices, chosen);
    _entries.add(e);
    learn(e, 1);
    refresh_runs();
  }

  Entry remove_last() { return _entries.remove(_entries.size() - 1); }

  /** Remove the last entry if a part of it was deleted. Returns what is left of
      it, see [remaining_choices]. */
  List<int[]> remove_deleted()
  {
    if (_deleted == 0)
      return new ArrayList<int[]>();
    Entry last = remove_last();
    List<int[]> remaining = remaining_choices(last);
    _deleted = 0;
    learn(last, -1);
    return remaining;
  }

  void learn(Entry e, int times)
  {
    if (_learned == null)
      return;
    _learned.learn(e.prev, e.words, times);
    for (int[] p : e.phrases())
      _learned.learn_phrase(p, times);
  }

  void learn_run(int[] words, int times)
  {
    if (_learned != null)
      _learned.learn_phrase(words, times);
  }

  /** What is left in the last entry after some characters were deleted. [null]
      if it is not made of words. */
  List<int[]> remaining_choices(Entry last)
  {
    List<int[]> res = new ArrayList<int[]>();
    int length = PinyinDictionary.length(last.words) - _deleted;
    for (int[] c : last.choices)
    {
      int n = Math.min(length, PinyinDictionary.length(c));
      if (n == 0)
        break;
      // A word might be partially deleted
      if (n < PinyinDictionary.length(c))
        c = beginning(c, n);
      if (c == null)
        return null;
      res.add(c);
      length -= n;
    }
    return res;
  }

  /** The words made of the first [length] characters. */
  int[] beginning(int[] words, int length)
  {
    String text = _dict.text(words);
    return _dict.find_words(
        text.substring(0, text.offsetByCodePoints(0, length)),
        Arrays.copyOf(_dict.syllables(words), length));
  }

  /** Whether the same keys were converted to something else. */
  boolean is_replaced(int[] before, int[] after)
  {
    return !_dict.text(before).equals(_dict.text(after))
      && phone_keys(before).equals(phone_keys(after));
  }

  String phone_keys(int[] words)
  {
    StringBuilder b = new StringBuilder();
    for (int s : _dict.syllables(words))
      for (char c : _dict._syllables[s].toCharArray())
        b.append(PinyinDecoder.phone_key(c));
    return b.toString();
  }

  /** Learn the runs that are before the cursor. A run grows each time something
      is typed, the shorter one is forgotten. */
  void refresh_runs()
  {
    List<int[]> runs = new ArrayList<int[]>();
    find_runs(runs, LearnedWords.MAX_PHRASE_LENGTH);
    find_runs(runs, 1);
    for (Entry e : _entries)
      for (int[] p : e.phrases())
        remove(runs, p); // Already learned
    for (int[] r : _runs)
      if (!contains(runs, r))
        learn_run(r, -1);
    for (int[] r : runs)
      if (!contains(_runs, r))
        learn_run(r, 1);
    _runs = runs;
  }

  /** Find consecutive choices that are a single word of at most [max_length]
      characters. */
  void find_runs(List<int[]> dst, int max_length)
  {
    List<int[]> run = new ArrayList<int[]>();
    int run_length = 0;
    for (Entry e : _entries)
      for (int[] c : e.choices)
      {
        int length = PinyinDictionary.length(c);
        boolean matches = c.length == 1 && length <= max_length;
        if (!matches || run_length + length > LearnedWords.MAX_PHRASE_LENGTH)
        {
          add_phrase(dst, concat(run));
          run.clear();
          run_length = 0;
        }
        if (matches)
        {
          run.add(c);
          run_length += length;
        }
      }
    add_phrase(dst, concat(run));
  }

  /** Add [words] to [dst] if it can be learned as a phrase. */
  static void add_phrase(List<int[]> dst, int[] words)
  {
    if (words.length > 1
        && PinyinDictionary.length(words) <= LearnedWords.MAX_PHRASE_LENGTH
        && !contains(dst, words))
      dst.add(words);
  }

  static boolean contains(List<int[]> l, int[] words)
  {
    for (int[] a : l)
      if (Arrays.equals(a, words))
        return true;
    return false;
  }

  static void remove(List<int[]> l, int[] words)
  {
    for (int i = l.size() - 1; i >= 0; i--)
      if (Arrays.equals(l.get(i), words))
        l.remove(i);
  }

  static int[] concat(List<int[]> l)
  {
    int n = 0;
    for (int[] a : l)
      n += a.length;
    int[] res = new int[n];
    n = 0;
    for (int[] a : l)
      for (int w : a)
        res[n++] = w;
    return res;
  }
}
