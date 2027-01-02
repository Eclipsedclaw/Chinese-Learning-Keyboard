package juloo.keyboard2.pinyin;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Remember what the user typed to make it easier to type again.

    This contains words, pairs of consecutive words and phrases. Phrases are
    words that were typed together, like names and expressions that are not in
    the dictionary. They are short, longer texts are only remembered as pairs of
    words. Each of them has a count and is ordered by when it was last used. The
    ones that are used the least are forgotten when there are too many.

    Words are designated by their ID in [PinyinDictionary]. This is modified and
    read from the main thread. [write] can be called from an other thread. This
    doesn't depend on Android. */
public final class LearnedWords implements LearnedData
{
  static final String HEADER = "unexpected-keyboard learned pinyin words 2";

  /** Bound the memory used and the size of the file. */
  static final int MAX_WORDS = 10000;
  static final int MAX_PAIRS = 20000;
  static final int MAX_PHRASES = 5000;

  /** Number of characters in the longest phrases. */
  static final int MAX_PHRASE_LENGTH = 8;

  /** When sorting candidates, using something increases its frequency by
      [1/RANK_SCALE]. What was just used counts as [RECENT_USES] more uses. This
      is divided by two after [RECENT_DURATION] other uses.
      What was used once must be placed before most of the words that are typed
      the same way but must not hide the most common words. */
  static final double RANK_SCALE = 1000;
  static final double RECENT_USES = 9;
  static final double RECENT_DURATION = 200;

  /** Used to estimate probabilities. The confidence in the counts is lower
      until this number of words have been typed. */
  static final double WORDS_PRIOR = 300;
  static final double PAIRS_PRIOR = 3;

  final PinyinDictionary _dict;
  final Map<Integer, Usage> _words = new HashMap<Integer, Usage>();
  /** Keys are encoded with [pair_id()]. */
  final Map<Long, Usage> _pairs = new HashMap<Long, Usage>();
  /** Keys are given by [phrase_key()]. */
  final Map<String, Phrase> _phrases = new HashMap<String, Phrase>();
  /** The phrases that start with each syllable. */
  final List<List<Phrase>> _phrases_by_syllable =
    new ArrayList<List<Phrase>>();
  /** Rows of the learned words for each word length. This avoids searching
      [_words] in most cases. */
  final BitSet[] _rows;
  /** Sum of the counts in [_words]. */
  int _total = 0;
  /** Incremented each time something is learned. */
  int _clock = 0;
  /** Whether something was learned or forgotten since the last call to
      [write]. */
  boolean _modified = false;

  static class Usage
  {
    int count = 0;
    /** Value of [_clock] when it was last used. */
    int last = 0;
  }

  static final class Phrase extends Usage
  {
    final int[] words;
    /** The syllables of all the words. */
    final int[] syllables;

    Phrase(int[] w, int[] s)
    {
      words = w;
      syllables = s;
    }
  }

  public LearnedWords(PinyinDictionary dict)
  {
    _dict = dict;
    _rows = new BitSet[dict.max_word_len + 1];
    for (int n = 0; n < _rows.length; n++)
      _rows[n] = new BitSet();
    for (int i = 0; i < dict._syllables.length; i++)
      _phrases_by_syllable.add(new ArrayList<Phrase>());
  }

  /** Learn consecutive words. [prev] is the word before them or [NO_WORD].
      [times] is added to the counts and can be negative to forget. */
  public synchronized void learn(int prev, int[] words, int times)
  {
    if (times > 0)
      _clock++;
    for (int w : words)
    {
      add_word(w, times, _clock);
      if (prev != PinyinDictionary.NO_WORD)
        add_pair(pair_id(prev, w), times, _clock);
      prev = w;
    }
    if (_words.size() > MAX_WORDS || _pairs.size() > MAX_PAIRS)
      forget_rare_words();
  }

  /** Learn that consecutive words form a phrase. The words must also be passed
      to [learn]. */
  public synchronized void learn_phrase(int[] words, int times)
  {
    int[] syllables = _dict.syllables(words);
    int word = _dict.find_word(_dict.text(words), syllables);
    if (word != PinyinDictionary.NO_WORD) // Typed in several parts
      add_word(word, times, _clock);
    else
      add_phrase(words, syllables, times, _clock);
    if (_phrases.size() > MAX_PHRASES)
      forget_rare_phrases();
  }

  @Override
  public synchronized void clear()
  {
    _words.clear();
    _pairs.clear();
    _phrases.clear();
    refresh_indexes();
    _modified = true;
  }

  @Override
  public synchronized boolean is_modified() { return _modified; }

  public int count(int word) { return count(_words.get(word)); }

  static int count(Usage u) { return (u == null) ? 0 : u.count; }

  /** The phrases that start with a syllable. */
  List<Phrase> phrases(int syllable)
  {
    return _phrases_by_syllable.get(syllable);
  }

  /** Cost of a word for sorting candidates. The influence of a choice doesn't
      depend on how many words were learned. */
  int rank_cost(int n, int row, int cost)
  {
    if (!_rows[n].get(row))
      return cost;
    return cost_of_probability(probability(cost)
        + rank_probability(_words.get(PinyinDictionary.word_id(n, row))));
  }

  int rank_cost(Phrase p)
  {
    return cost_of_probability(rank_probability(p));
  }

  double rank_probability(Usage u)
  {
    double recent = RECENT_USES / (1 + (_clock - u.last) / RECENT_DURATION);
    return (u.count + recent) / RANK_SCALE;
  }

  /** Cost of a word for building sentences. This must be comparable to the
      costs in the dictionary. */
  int cost(int n, int row, int cost)
  {
    if (!_rows[n].get(row))
      return cost;
    return cost_of_probability(probability(cost)
        + count(PinyinDictionary.word_id(n, row)) / (_total + WORDS_PRIOR));
  }

  int cost(Phrase p)
  {
    return cost_of_probability(p.count / (_total + WORDS_PRIOR));
  }

  /** Cost of the word [next] when it comes after the word [prev]. Returns
      [cost] if this pair of words was not learned. */
  int pair_cost(int prev, int next, int cost)
  {
    if (!is_learned(prev) || !is_learned(next))
      return cost;
    Usage pair = _pairs.get(pair_id(prev, next));
    if (pair == null)
      return cost;
    return Math.min(cost,
        cost_of_probability(pair.count / (count(prev) + PAIRS_PRIOR)));
  }

  boolean is_learned(int word)
  {
    return PinyinDictionary.is_word(word)
      && _rows[PinyinDictionary.word_length(word)]
        .get(PinyinDictionary.word_row(word));
  }

  /** Convert between costs and probabilities, see [PinyinDictionary]. */
  static final double[] PROBABILITIES = new double[256];
  static
  {
    for (int i = 0; i < PROBABILITIES.length; i++)
      PROBABILITIES[i] = Math.exp((PinyinDictionary.COST_PER_WORD - i) / 10.);
  }

  static double probability(int cost) { return PROBABILITIES[cost]; }

  static int cost_of_probability(double p)
  {
    return PinyinDictionary.COST_PER_WORD + (int)Math.round(-10 * Math.log(p));
  }

  static long pair_id(int prev, int next)
  {
    return ((long)prev << 32) | next;
  }

  static int pair_prev(long pair) { return (int)(pair >>> 32); }
  static int pair_next(long pair) { return (int)pair; }

  /** Doesn't depend on how the phrase is divided into words. */
  String phrase_key(int[] words, int[] syllables)
  {
    StringBuilder b = new StringBuilder();
    for (int s : syllables)
      b.append((char)s);
    return b.append(_dict.text(words)).toString();
  }

  void add_word(int word, int count, int last)
  {
    if (count > 0 && !_words.containsKey(word))
      _words.put(word, new Usage());
    BitSet rows = _rows[PinyinDictionary.word_length(word)];
    int row = PinyinDictionary.word_row(word);
    _total -= count(word);
    rows.set(row, add_usage(_words, word, count, last));
    _total += count(word);
  }

  void add_pair(long pair, int count, int last)
  {
    if (count > 0 && !_pairs.containsKey(pair))
      _pairs.put(pair, new Usage());
    add_usage(_pairs, pair, count, last);
  }

  void add_phrase(int[] words, int[] syllables, int count, int last)
  {
    String key = phrase_key(words, syllables);
    Phrase p = _phrases.get(key);
    if (count > 0 && p == null)
    {
      p = new Phrase(words, syllables);
      _phrases.put(key, p);
      phrases(syllables[0]).add(p);
    }
    if (!add_usage(_phrases, key, count, last))
      phrases(syllables[0]).remove(p);
  }

  /** Returns whether it is still present. */
  <K> boolean add_usage(Map<K, ? extends Usage> m, K key, int count, int last)
  {
    Usage u = m.get(key);
    if (u == null)
      return false;
    _modified = true;
    u.count += count;
    if (count > 0)
      u.last = Math.max(u.last, last);
    if (u.count > 0)
      return true;
    m.remove(key);
    return false;
  }

  void forget_rare_words()
  {
    remove_rarest(_words, MAX_WORDS);
    remove_rarest(_pairs, MAX_PAIRS);
    refresh_indexes();
    Iterator<Long> it = _pairs.keySet().iterator();
    while (it.hasNext())
    {
      long p = it.next();
      if (!is_learned(pair_prev(p)) || !is_learned(pair_next(p)))
        it.remove();
    }
  }

  void forget_rare_phrases()
  {
    remove_rarest(_phrases, MAX_PHRASES);
    refresh_indexes();
  }

  /** Make some room by removing what was used the fewest times, starting with
      what was not used for the longest time. */
  static <K, U extends Usage> void remove_rarest(Map<K, U> m, int max)
  {
    if (m.size() <= max)
      return;
    List<Map.Entry<K, U>> l = new ArrayList<Map.Entry<K, U>>(m.entrySet());
    Collections.sort(l, new Comparator<Map.Entry<K, U>>()
        {
          @Override
          public int compare(Map.Entry<K, U> a, Map.Entry<K, U> b)
          {
            Usage x = a.getValue();
            Usage y = b.getValue();
            return (x.count != y.count) ? Integer.compare(x.count, y.count)
              : Integer.compare(x.last, y.last);
          }
        });
    // Remove more than needed to not do this every time something is learned
    for (Map.Entry<K, U> e : l.subList(0, l.size() - max * 3 / 4))
      m.remove(e.getKey());
  }

  /** Update what is computed from [_words] and [_phrases]. */
  void refresh_indexes()
  {
    _total = 0;
    for (BitSet b : _rows)
      b.clear();
    for (Map.Entry<Integer, Usage> e : _words.entrySet())
    {
      _rows[PinyinDictionary.word_length(e.getKey())]
        .set(PinyinDictionary.word_row(e.getKey()));
      _total += e.getValue().count;
    }
    for (List<Phrase> l : _phrases_by_syllable)
      l.clear();
    for (Phrase p : _phrases.values())
      phrases(p.syllables[0]).add(p);
  }

  /** The format is a line for each word, an empty line, a line for each pair of
      words, an empty line and a line for each phrase. Fields are separated by
      tabs. The first one is the count and the last one tells the order in which
      they were last used. Words are not designated by their ID, which is not
      the same in every version of the dictionary. Pairs refer to words by their
      position in the file. */
  @Override
  public synchronized void write(Appendable out) throws IOException
  {
    out.append(HEADER).append('\n');
    List<Integer> words = new ArrayList<Integer>(_words.keySet());
    Collections.sort(words);
    for (int w : words)
      write_words(out, new int[]{ w }, _words.get(w));
    out.append('\n');
    List<Long> pairs = new ArrayList<Long>(_pairs.keySet());
    Collections.sort(pairs);
    for (long p : pairs)
    {
      Usage u = _pairs.get(p);
      out.append(u.count + "\t" + Collections.binarySearch(words, pair_prev(p))
          + "\t" + Collections.binarySearch(words, pair_next(p))
          + "\t" + u.last + "\n");
    }
    out.append('\n');
    List<String> phrases = new ArrayList<String>(_phrases.keySet());
    Collections.sort(phrases);
    for (String key : phrases)
      write_words(out, _phrases.get(key).words, _phrases.get(key));
    _modified = false;
  }

  void write_words(Appendable out, int[] words, Usage u) throws IOException
  {
    out.append(u.count + "\t" + _dict.text(words));
    char separator = '\t';
    for (int s : _dict.syllables(words))
    {
      out.append(separator).append(_dict._syllables[s]);
      separator = ' ';
    }
    out.append("\t" + u.last + "\n");
  }

  /** Add what was written by [write]. Words that are no longer in the
      dictionary and lines that can't be understood are ignored. */
  @Override
  public synchronized void read(BufferedReader in) throws IOException
  {
    if (!HEADER.equals(in.readLine()))
      return; // Not a file of learned words
    boolean modified = _modified;
    List<Integer> words = new ArrayList<Integer>();
    String line;
    while ((line = in.readLine()) != null && line.length() > 0)
      words.add(read_word(line.split("\t")));
    while ((line = in.readLine()) != null && line.length() > 0)
      read_pair(line.split("\t"), words);
    while ((line = in.readLine()) != null)
      read_phrase(line.split("\t"));
    // What was just read doesn't need to be written again
    _modified = modified;
  }

  int read_word(String[] fields)
  {
    if (!read_usage(fields))
      return PinyinDictionary.NO_WORD;
    int word = _dict.find_word(fields[1], fields[2].split(" "));
    if (word != PinyinDictionary.NO_WORD)
      add_word(word, parse_number(fields[0]), parse_number(fields[3]));
    return word;
  }

  void read_pair(String[] fields, List<Integer> words)
  {
    if (!read_usage(fields))
      return;
    int prev = parse_number(fields[1]);
    int next = parse_number(fields[2]);
    if (prev < 0 || prev >= words.size() || next < 0 || next >= words.size()
        || words.get(prev) == PinyinDictionary.NO_WORD
        || words.get(next) == PinyinDictionary.NO_WORD)
      return;
    add_pair(pair_id(words.get(prev), words.get(next)),
        parse_number(fields[0]), parse_number(fields[3]));
  }

  void read_phrase(String[] fields)
  {
    if (!read_usage(fields))
      return;
    int[] syllables = _dict.find_syllables(fields[2].split(" "));
    int[] words = _dict.find_words(fields[1], syllables);
    if (words != null && words.length > 1)
      add_phrase(words, syllables, parse_number(fields[0]),
          parse_number(fields[3]));
  }

  /** Read the first and the last fields. Returns [false] if the line is not
      valid. */
  boolean read_usage(String[] fields)
  {
    if (fields.length != 4 || parse_number(fields[0]) <= 0
        || parse_number(fields[3]) < 0)
      return false;
    _clock = Math.max(_clock, parse_number(fields[3]));
    return true;
  }

  /** Returns [-1] if the string is not a number. */
  static int parse_number(String s)
  {
    try { return Integer.parseInt(s); }
    catch (NumberFormatException _e) { return -1; }
  }
}
