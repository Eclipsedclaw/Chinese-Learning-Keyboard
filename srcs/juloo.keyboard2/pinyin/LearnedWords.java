package juloo.keyboard2.pinyin;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Count how many times the user chose each word and each pair of consecutive
    words. This makes the words that are used often easier to type.

    This contains nothing more than the counts. What was typed and when is not
    remembered. Words are designated by their ID in [PinyinDictionary].

    The words are modified and read from the main thread. [write] can be called
    from an other thread. This doesn't depend on Android. */
public final class LearnedWords
{
  static final String HEADER = "unexpected-keyboard learned pinyin words 1";

  /** Bound the memory used and the size of the file. */
  static final int MAX_WORDS = 10000;
  static final int MAX_PAIRS = 20000;

  /** Choosing a word increases its frequency by [1/RANK_SCALE] when sorting
      candidates. It must be high enough for a word chosen once to be placed
      before most of the words that are typed the same way but low enough to not
      hide the most common words. */
  static final double RANK_SCALE = 1000;
  /** Used to estimate probabilities. The confidence in the counts is lower
      until this number of words have been typed. */
  static final double WORDS_PRIOR = 300;
  static final double PAIRS_PRIOR = 3;

  final PinyinDictionary _dict;
  final Map<Integer, Integer> _words = new HashMap<Integer, Integer>();
  /** Keys are encoded with [pair_id()]. */
  final Map<Long, Integer> _pairs = new HashMap<Long, Integer>();
  /** Rows of the learned words for each word length. This avoids searching
      [_words] in most cases. */
  final BitSet[] _rows;
  /** Sum of the counts in [_words]. */
  int _total = 0;
  /** Whether some words were learned or forgotten since the last call to
      [write]. */
  boolean _modified = false;

  public LearnedWords(PinyinDictionary dict)
  {
    _dict = dict;
    _rows = new BitSet[dict.max_word_len + 1];
    for (int n = 0; n < _rows.length; n++)
      _rows[n] = new BitSet();
  }

  /** Learn a sequence of words. [NO_WORD] can be used to separate words that
      are not consecutive. */
  public synchronized void learn(int[] words)
  {
    int prev = PinyinDictionary.NO_WORD;
    for (int w : words)
    {
      if (w != PinyinDictionary.NO_WORD)
      {
        add_word(w, 1);
        if (prev != PinyinDictionary.NO_WORD)
          add_pair(pair_id(prev, w), 1);
      }
      prev = w;
    }
    if (_words.size() > MAX_WORDS || _pairs.size() > MAX_PAIRS)
      forget_rare_words();
  }

  public synchronized void clear()
  {
    _words.clear();
    _pairs.clear();
    for (BitSet b : _rows)
      b.clear();
    _total = 0;
    _modified = true;
  }

  public synchronized boolean is_modified() { return _modified; }

  public int count(int word)
  {
    Integer c = _words.get(word);
    return (c == null) ? 0 : c;
  }

  /** Cost of a word for sorting candidates. The influence of a choice doesn't
      depend on how many words were learned. */
  int rank_cost(int n, int row, int cost)
  {
    if (!_rows[n].get(row))
      return cost;
    int count = _words.get(PinyinDictionary.word_id(n, row));
    return cost_of_probability(probability(cost) + count / RANK_SCALE);
  }

  /** Cost of a word for building sentences. This must be comparable to the
      costs in the dictionary. */
  int cost(int n, int row, int cost)
  {
    if (!_rows[n].get(row))
      return cost;
    int count = _words.get(PinyinDictionary.word_id(n, row));
    return cost_of_probability(
        probability(cost) + count / (_total + WORDS_PRIOR));
  }

  /** Cost of the word [next] when it comes after the word [prev]. Returns
      [cost] if this pair of words was not learned. */
  int pair_cost(int prev, int next, int cost)
  {
    if (!is_learned(prev) || !is_learned(next))
      return cost;
    Integer count = _pairs.get(pair_id(prev, next));
    if (count == null)
      return cost;
    return Math.min(cost,
        cost_of_probability(count / (_words.get(prev) + PAIRS_PRIOR)));
  }

  boolean is_learned(int word)
  {
    return word != PinyinDictionary.NO_WORD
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

  void add_word(int word, int count)
  {
    _words.put(word, count(word) + count);
    _rows[PinyinDictionary.word_length(word)]
      .set(PinyinDictionary.word_row(word));
    _total += count;
    _modified = true;
  }

  void add_pair(long pair, int count)
  {
    Integer c = _pairs.get(pair);
    _pairs.put(pair, (c == null) ? count : c + count);
    _modified = true;
  }

  /** Make some room by removing the words and the pairs that have the lowest
      counts. */
  void forget_rare_words()
  {
    remove_lowest_counts(_words, MAX_WORDS);
    remove_lowest_counts(_pairs, MAX_PAIRS);
    _total = 0;
    for (BitSet b : _rows)
      b.clear();
    for (Map.Entry<Integer, Integer> e : _words.entrySet())
    {
      _rows[PinyinDictionary.word_length(e.getKey())]
        .set(PinyinDictionary.word_row(e.getKey()));
      _total += e.getValue();
    }
    Iterator<Long> it = _pairs.keySet().iterator();
    while (it.hasNext())
    {
      long p = it.next();
      if (!is_learned(pair_prev(p)) || !is_learned(pair_next(p)))
        it.remove();
    }
  }

  static <K> void remove_lowest_counts(Map<K, Integer> m, int max)
  {
    if (m.size() <= max)
      return;
    // Remove more than needed to not do this every time a word is learned
    for (int lowest = 1; m.size() > max * 3 / 4; lowest++)
    {
      Iterator<Integer> it = m.values().iterator();
      while (it.hasNext())
        if (it.next() <= lowest)
          it.remove();
    }
  }

  /** Words are saved in the order of the dictionary, which doesn't tell the
      order in which they were typed. The text of the words is saved instead of
      their ID because IDs are not the same in every version of the dictionary.
      The format is a line for each word, an empty line and a line for each
      pair of words. Fields are separated by tabs. Pairs refer to words by
      their position in the file. */
  public synchronized void write(Appendable out) throws IOException
  {
    out.append(HEADER).append('\n');
    int[] words = new int[_words.size()];
    int i = 0;
    for (int w : _words.keySet())
      words[i++] = w;
    Arrays.sort(words);
    for (int w : words)
    {
      out.append(String.valueOf(_words.get(w))).append('\t')
        .append(_dict.word(w)).append('\t');
      int n = PinyinDictionary.word_length(w);
      for (int col = 0; col < n; col++)
      {
        if (col > 0)
          out.append(' ');
        out.append(_dict._syllables[
            _dict.syllable(n, PinyinDictionary.word_row(w), col)]);
      }
      out.append('\n');
    }
    out.append('\n');
    long[] pairs = new long[_pairs.size()];
    i = 0;
    for (long p : _pairs.keySet())
      pairs[i++] = p;
    Arrays.sort(pairs);
    for (long p : pairs)
      out.append(String.valueOf(_pairs.get(p))).append('\t')
        .append(String.valueOf(Arrays.binarySearch(words, pair_prev(p))))
        .append('\t')
        .append(String.valueOf(Arrays.binarySearch(words, pair_next(p))))
        .append('\n');
    _modified = false;
  }

  /** Add the words written by [write]. Words that are no longer in the
      dictionary and lines that can't be understood are ignored. */
  public synchronized void read(BufferedReader in) throws IOException
  {
    if (!HEADER.equals(in.readLine()))
      return; // Not a file of learned words
    boolean modified = _modified;
    int[] words = new int[256];
    int words_count = 0;
    String line;
    while ((line = in.readLine()) != null && line.length() > 0)
    {
      if (words_count == words.length)
        words = Arrays.copyOf(words, words_count * 2);
      words[words_count++] = read_word(line.split("\t"));
    }
    while ((line = in.readLine()) != null)
      read_pair(line.split("\t"), words, words_count);
    // What was just read doesn't need to be written again
    _modified = modified;
  }

  int read_word(String[] fields)
  {
    int count = (fields.length == 3) ? parse_number(fields[0]) : -1;
    if (count <= 0)
      return PinyinDictionary.NO_WORD;
    int word = _dict.find_word(fields[1], fields[2].split(" "));
    if (word != PinyinDictionary.NO_WORD)
      add_word(word, count);
    return word;
  }

  void read_pair(String[] fields, int[] words, int words_count)
  {
    if (fields.length != 3)
      return;
    int count = parse_number(fields[0]);
    int prev = parse_number(fields[1]);
    int next = parse_number(fields[2]);
    if (count <= 0 || prev < 0 || prev >= words_count
        || next < 0 || next >= words_count
        || words[prev] == PinyinDictionary.NO_WORD
        || words[next] == PinyinDictionary.NO_WORD)
      return;
    add_pair(pair_id(words[prev], words[next]), count);
  }

  /** Returns [-1] if the string is not a number. */
  static int parse_number(String s)
  {
    try { return Integer.parseInt(s); }
    catch (NumberFormatException _e) { return -1; }
  }
}
