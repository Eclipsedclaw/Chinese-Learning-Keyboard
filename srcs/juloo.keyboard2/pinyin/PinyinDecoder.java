package juloo.keyboard2.pinyin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Convert Pinyin into Chinese characters.

    The input is a sequence of lower case letters that is not divided into
    syllables or words. It is divided in every possible ways and the most likely
    sequence of words is searched using the costs from [PinyinDictionary].

    Syllables can be abbreviated to their initial consonant ("zg" for "zhong
    guo") and the last syllable can be incomplete ("zhongg"). The apostrophe
    separates syllables explicitly ("xi'an"). */
public final class PinyinDecoder
{
  public static final char SEPARATOR = '\'';

  /** Penalties make sure that abbreviations and incomplete syllables are not
      preferred over fully typed syllables. */
  static final int COST_INCOMPLETE = 30;
  static final int COST_ABBREVIATED = 40;
  /** Letters that are not Pinyin are copied to the output. */
  static final int COST_LITERAL = 400;

  /** Number of sequences of words that are considered for each position. */
  static final int BEAM_SIZE = 12;
  /** Number of homophones considered when searching for the best sentence. */
  static final int MAX_HOMOPHONES = 24;
  /** Max number of candidates with the same number of letters. */
  static final int MAX_CANDIDATES_EXACT = 200;
  static final int MAX_CANDIDATES_INCOMPLETE = 40;

  public static final class Candidate
  {
    public final String text;
    /** Number of characters from the input that are replaced by [text]. */
    public final int length;
    /** ID of the last word of [text], used as context for the next words. */
    public final int lm_id;

    Candidate(String text_, int length_, int lm_id_)
    {
      text = text_;
      length = length_;
      lm_id = lm_id_;
    }

    @Override
    public String toString() { return text + "/" + length; }
  }

  public static final class Result
  {
    /** The first candidate always replaces the entire input. Other candidates
        might only replace the beginning of the input. Empty if the input is
        empty. */
    public final List<Candidate> candidates;
    /** The input separated into syllables, for showing to the user. */
    public final String reading;

    Result(List<Candidate> c, String r) { candidates = c; reading = r; }

    static final Result EMPTY =
      new Result(Collections.<Candidate>emptyList(), "");
  }

  final PinyinDictionary _dict;

  public PinyinDecoder(PinyinDictionary dict) { _dict = dict; }

  /** [context] is the ID of the word before the input. */
  public Result decode(String input, int context)
  {
    int len = input.length();
    if (len == 0)
      return Result.EMPTY;
    List<List<Syllable>> syllables = find_syllables(input);
    List<List<Word>> words = new ArrayList<List<Word>>();
    for (int i = 0; i < len; i++)
      words.add(find_words(syllables, i));
    State best = find_sentence(input, words, context);
    List<Candidate> candidates = new ArrayList<Candidate>();
    Set<String> seen = new HashSet<String>();
    Candidate sentence = new Candidate(best.text(), len, best.lm_id);
    candidates.add(sentence);
    seen.add(sentence.text);
    add_word_candidates(candidates, seen, words.get(0), context);
    return new Result(candidates, best.reading(input));
  }

  /** Syllables that start at each position. */
  List<List<Syllable>> find_syllables(String input)
  {
    int len = input.length();
    List<List<Syllable>> res = new ArrayList<List<Syllable>>();
    for (int i = 0; i < len; i++)
    {
      List<Syllable> l = new ArrayList<Syllable>();
      res.add(l);
      int max = Math.min(PinyinDictionary.MAX_SYLLABLE_LEN, len - i);
      for (int n = 1; n <= max && input.charAt(i + n - 1) != SEPARATOR; n++)
      {
        String s = input.substring(i, i + n);
        int end = i + n;
        // Skip the separators
        int next = end;
        while (next < len && input.charAt(next) == SEPARATOR)
          next++;
        int r = _dict.find_syllable(s);
        if (r != -1)
        {
          l.add(new Syllable(next, r, 0));
          continue;
        }
        r = _dict.find_prefix(s);
        if (r == -1)
          break;
        if (end == len)
          l.add(new Syllable(next, r, COST_INCOMPLETE));
        else if (is_initial(s) && !is_vowel(input.charAt(end)))
          l.add(new Syllable(next, r, COST_ABBREVIATED));
      }
    }
    return res;
  }

  static boolean is_vowel(char c)
  {
    return c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u' || c == 'v';
  }

  static boolean is_initial(String s)
  {
    return !is_vowel(s.charAt(0))
      && (s.length() == 1 || (s.length() == 2 && s.charAt(1) == 'h'));
  }

  /** Words that start at position [start]. */
  List<Word> find_words(List<List<Syllable>> syllables, int start)
  {
    List<Word> res = new ArrayList<Word>();
    find_words(syllables, start, start, 0, 0, true,
        new int[_dict.max_word_len], new int[_dict.max_word_len], res);
    return res;
  }

  /** Enumerate the sequences of consecutive syllables. [path] and [ends]
      contains the range and the end of the [n] first syllables. */
  void find_words(List<List<Syllable>> syllables, int start, int pos, int n,
      int cost, boolean exact, int[] path, int[] ends, List<Word> res)
  {
    if (n == _dict.max_word_len || pos >= syllables.size())
      return;
    for (Syllable s : syllables.get(pos))
    {
      path[n] = s.range;
      ends[n] = s.end;
      int c = cost + s.cost;
      boolean e = exact && s.cost == 0;
      add_words(n + 1, path, ends, c, e, start == 0, res);
      find_words(syllables, start, s.end, n + 1, c, e, path, ends, res);
    }
  }

  /** Find words of length [n]. [first] is whether these words will be used as
      candidates. */
  void add_words(final int n, int[] path, int[] ends, final int cost,
      final boolean exact, boolean first, final List<Word> res)
  {
    final int max = !first ? MAX_HOMOPHONES :
      exact ? MAX_CANDIDATES_EXACT : MAX_CANDIDATES_INCOMPLETE;
    // Rows of the best words sorted by cost.
    final int[] rows = new int[max];
    final int[] costs = new int[max];
    final int[] count = new int[]{ 0 };
    _dict.match(n, path, new PinyinDictionary.Matcher()
        {
          @Override
          public boolean matched(int row)
          {
            int c = _dict.cost(n, row);
            int i = count[0];
            if (i == max)
            {
              if (costs[i - 1] <= c)
                return !exact; // Next words have a higher cost
              i--;
            }
            else
              count[0]++;
            for (; i > 0 && costs[i - 1] > c; i--)
            {
              costs[i] = costs[i - 1];
              rows[i] = rows[i - 1];
            }
            costs[i] = c;
            rows[i] = row;
            return true;
          }
        });
    if (count[0] == 0)
      return;
    int[] ends_ = Arrays.copyOf(ends, n);
    for (int i = 0; i < count[0]; i++)
      res.add(new Word(n, rows[i], costs[i] + cost, _dict.lm_id(n, rows[i]),
            ends_, i < MAX_HOMOPHONES));
  }

  /** Viterbi search for the best sequence of words. */
  State find_sentence(String input, List<List<Word>> words, int context)
  {
    int len = input.length();
    List<List<State>> states = new ArrayList<List<State>>();
    for (int i = 0; i <= len; i++)
      states.add(new ArrayList<State>());
    states.get(0).add(new State(null, null, null, 0, context));
    for (int i = 0; i < len; i++)
    {
      for (State s : states.get(i))
      {
        for (Word w : words.get(i))
        {
          if (!w.in_sentence)
            continue;
          int cost = s.cost + w.cost + _dict.pair_cost(s.lm_id, w.lm_id);
          add_state(states.get(w.end()), s, w, null, cost, w.lm_id);
        }
        char c = input.charAt(i);
        add_state(states.get(i + 1), s, null,
            (c == SEPARATOR) ? "" : String.valueOf(c), s.cost + COST_LITERAL,
            PinyinDictionary.LM_NONE);
      }
    }
    return states.get(len).get(0);
  }

  /** Keep the [BEAM_SIZE] best states sorted by cost. Only the best state is
      kept for each last word. */
  void add_state(List<State> states, State prev, Word w, String literal,
      int cost, int lm_id)
  {
    int i = states.size();
    if (i == BEAM_SIZE && states.get(i - 1).cost <= cost)
      return;
    while (i > 0 && states.get(i - 1).cost > cost)
      i--;
    for (int j = 0; j < i; j++)
      if (states.get(j).lm_id == lm_id)
        return;
    states.add(i, new State(prev, w, literal, cost, lm_id));
    for (int j = states.size() - 1; j > i; j--)
      if (states.get(j).lm_id == lm_id)
        states.remove(j);
    if (states.size() > BEAM_SIZE)
      states.remove(states.size() - 1);
  }

  /** Words that match the most letters come first. */
  void add_word_candidates(List<Candidate> dst, Set<String> seen,
      List<Word> words, int context)
  {
    // Copy the costs to take the context into account
    final int[] costs = new int[words.size()];
    List<Integer> order = new ArrayList<Integer>();
    for (int i = 0; i < costs.length; i++)
    {
      Word w = words.get(i);
      costs[i] = w.cost + _dict.pair_cost(context, w.lm_id);
      order.add(i);
    }
    final List<Word> words_ = words;
    Collections.sort(order, new Comparator<Integer>()
        {
          @Override
          public int compare(Integer a, Integer b)
          {
            int end_a = words_.get(a).end();
            int end_b = words_.get(b).end();
            return (end_a != end_b) ? end_b - end_a : costs[a] - costs[b];
          }
        });
    for (int i : order)
    {
      Word w = words.get(i);
      String text = _dict.word(w.length, w.row);
      if (seen.add(text))
        dst.add(new Candidate(text, w.end(), w.lm_id));
    }
  }

  /** A syllable at some position in the input. */
  static final class Syllable
  {
    /** Position of the next syllable. */
    final int end;
    /** Range of syllable IDs. */
    final int range;
    final int cost;

    Syllable(int e, int r, int c) { end = e; range = r; cost = c; }
  }

  /** A word at some position in the input. */
  final class Word
  {
    /** Designate a word in the dictionary. */
    final int length;
    final int row;
    final int cost;
    final int lm_id;
    /** End of each syllables in the input. */
    final int[] ends;
    /** Whether to consider this word when building sentences. */
    final boolean in_sentence;

    Word(int n, int r, int c, int id, int[] e, boolean s)
    {
      length = n;
      row = r;
      cost = c;
      lm_id = id;
      ends = e;
      in_sentence = s;
    }

    /** Position of the next word in the input. */
    int end() { return ends[length - 1]; }
  }

  /** A sequence of words that starts at the beginning of the input. */
  final class State
  {
    /** The words before the last one. [null] at the beginning. */
    final State prev;
    /** The last word. [null] if [literal] is not. */
    final Word word;
    final String literal;
    final int cost;
    final int lm_id;

    State(State p, Word w, String l, int c, int id)
    {
      prev = p;
      word = w;
      literal = l;
      cost = c;
      lm_id = id;
    }

    String text()
    {
      StringBuilder b = new StringBuilder();
      for (State s = this; s.prev != null; s = s.prev)
        b.insert(0, s.literal != null ? s.literal :
            _dict.word(s.word.length, s.word.row));
      return b.toString();
    }

    /** Insert a space at the end of each syllable in [input]. */
    String reading(String input)
    {
      boolean[] is_end = new boolean[input.length() + 1];
      for (State s = this; s.prev != null; s = s.prev)
        if (s.word != null)
          for (int e : s.word.ends)
            is_end[e] = true;
      StringBuilder b = new StringBuilder();
      for (int i = 0; i < input.length(); i++)
      {
        if (i > 0 && is_end[i])
          b.append(' ');
        if (input.charAt(i) != SEPARATOR)
          b.append(input.charAt(i));
      }
      return b.toString();
    }
  }
}
