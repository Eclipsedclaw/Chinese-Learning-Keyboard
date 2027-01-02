package juloo.keyboard2.pinyin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** The English words that are proposed while typing Pinyin on the keys of a
    phone. These are the common words from [EnglishDictionary] and those that the
    user typed before. This doesn't depend on Android. */
public final class EnglishWords
{
  /** Words are proposed once this number of keys have been typed. Shorter words
      would match almost everything that is typed. */
  static final int MIN_LENGTH = 3;
  /** Same but for the words that are not typed until the end. */
  static final int MIN_COMPLETED_LENGTH = 4;
  /** Number of words that are typed with the same keys or that start with them
      after which words are not completed. */
  static final int MAX_COMPLETED = 3;

  /** Cost of using an English word in a Chinese text. */
  static final int COST_ENGLISH = 60;
  /** Penalties for the words that are not typed until the end. */
  static final int COST_COMPLETED = 30;
  static final int COST_MISSING_LETTER = 5;

  final EnglishDictionary _dict;
  /** Might be [null]. */
  final LearnedEnglish _learned;

  /** A word that is present in the input. */
  static final class Match
  {
    final String text;
    /** Number of keys that were typed. */
    final int typed;
    /** Position in the input after the word and the separators. */
    final int end;
    /** Cost for building sentences, see [PinyinDictionary]. */
    final int cost;
    /** Cost for sorting candidates. */
    final int rank_cost;
    /** Whether the user entered this word in place of Pinyin before. */
    final boolean chosen;

    Match(String text_, int typed_, int end_, int cost_, int rank_cost_,
        boolean chosen_)
    {
      text = text_;
      typed = typed_;
      end = end_;
      cost = cost_;
      rank_cost = rank_cost_;
      chosen = chosen_;
    }

    /** The beginning of the word if it is not typed until the end. */
    String typed_text()
    {
      int end = 0;
      for (int letters = 0; letters < typed; end++)
        if (EnglishDictionary.is_typed(text.charAt(end)))
          letters++;
      return text.substring(0, end);
    }

    @Override
    public String toString() { return text + "/" + end + ":" + cost; }
  }

  public EnglishWords(EnglishDictionary dict, LearnedEnglish learned)
  {
    _dict = dict;
    _learned = learned;
  }

  /** Whether the constructor was called with these arguments. */
  public boolean is_made_of(EnglishDictionary dict, LearnedEnglish learned)
  {
    return dict == _dict && learned == _learned;
  }

  /** Learn a word if it is one. [chosen] is whether it was typed on the keys of
      a phone. [times] is negative to forget. */
  public void learn(String text, boolean chosen, int times)
  {
    if (_learned == null || !LearnedEnglish.is_word(text))
      return;
    // The case is often wrong, especially at the beginning of a sentence
    int line = _dict.find(text);
    _learned.learn(line == -1 ? text : _dict.word(line), chosen, times);
  }

  /** Whether this is a common word. */
  boolean contains(String text) { return _dict.find(text) != -1; }

  /** Find the words that start at [start] in the input, which is made of digits
      and letters. [complete] is whether to also add the most likely words that
      are longer than the input. */
  List<Match> find(String input, int start, boolean complete)
  {
    List<Match> matches = new ArrayList<Match>();
    StringBuilder keys = new StringBuilder();
    int lo = 0;
    int hi = _dict.size();
    int end = start;
    while (end < input.length()
        && input.charAt(end) != PinyinDecoder.SEPARATOR)
    {
      char key = PinyinDecoder.phone_key(input.charAt(end++));
      lo = _dict.lower_bound(lo, hi, keys.length(), key);
      hi = _dict.lower_bound(lo, hi, keys.length(), key + 1);
      keys.append(key);
      if (keys.length() >= MIN_LENGTH)
        add_matches(matches, input.substring(start, end), keys.toString(),
            skip_separators(input, end), lo, hi);
    }
    if (complete && end == input.length()
        && keys.length() >= MIN_COMPLETED_LENGTH)
      add_completions(matches, input.substring(start), keys.toString(), end,
          lo, hi);
    return matches;
  }

  static int skip_separators(String input, int pos)
  {
    while (pos < input.length() && input.charAt(pos) == PinyinDecoder.SEPARATOR)
      pos++;
    return pos;
  }

  /** Add the words typed with [keys]. They are at the beginning of the lines
      between [lo] and [hi]. */
  void add_matches(List<Match> dst, String typed, String keys, int end, int lo,
      int hi)
  {
    for (; lo < hi && _dict.key(lo, keys.length()) == 0; lo++)
      add_match(dst, typed, end, _dict.word(lo), _dict.cost(lo), 0);
    if (_learned != null)
      for (LearnedEnglish.Word w : _learned.find(keys))
        if (!contains(w.text))
          add_match(dst, typed, end, w.text, -1, 0);
  }

  /** Add the best words that start with [keys]. */
  void add_completions(List<Match> dst, String typed, String keys, int end,
      int lo, int hi)
  {
    List<Match> matches = new ArrayList<Match>();
    for (; lo < hi; lo++)
      if (_dict.key(lo, keys.length()) != 0)
        add_match(matches, typed, end, _dict.word(lo), _dict.cost(lo),
            COST_COMPLETED);
    if (_learned != null)
      for (LearnedEnglish.Word w : _learned.find_longer(keys))
        if (!contains(w.text))
          add_match(matches, typed, end, w.text, -1, COST_COMPLETED);
    sort(matches);
    int count = MAX_COMPLETED;
    for (Match m : dst)
      if (m.end == end)
        count--;
    for (int i = 0; i < count && i < matches.size(); i++)
      dst.add(matches.get(i));
  }

  /** [cost] is the cost in the dictionary or [-1]. */
  void add_match(List<Match> dst, String typed, int end, String word, int cost,
      int extra_cost)
  {
    if (!starts_with(word, typed))
      return;
    LearnedEnglish.Word learned =
      (_learned == null) ? null : _learned.get(word);
    double p = (cost == -1) ? 0 :
      LearnedWords.probability(PinyinDictionary.COST_PER_WORD + cost);
    if (learned != null)
      p += learned.count / (_learned._total + LearnedWords.WORDS_PRIOR);
    if (extra_cost > 0)
      extra_cost += COST_MISSING_LETTER * (word.length() - typed.length());
    extra_cost += COST_ENGLISH;
    cost = LearnedWords.cost_of_probability(p);
    boolean chosen = learned != null && learned.chosen > 0;
    // Comparable to the words that are chosen in Chinese. This doesn't depend on
    // how recent it is, which would hide common Chinese words after a single use.
    int rank_cost = !chosen ? cost : Math.min(cost, -COST_ENGLISH
        + LearnedWords.cost_of_probability(
          learned.chosen / LearnedWords.RANK_SCALE));
    dst.add(new Match(word, typed.length(), end, cost + extra_cost,
          rank_cost + extra_cost, chosen));
  }

  /** Whether the first letters of a word are those that were typed. Digits stand
      for several letters. */
  static boolean starts_with(String word, String typed)
  {
    int pos = 0;
    for (int i = 0; i < word.length() && pos < typed.length(); i++)
    {
      char letter = Character.toLowerCase(word.charAt(i));
      if (!EnglishDictionary.is_typed(letter))
        continue;
      char c = typed.charAt(pos++);
      if (c != letter && c != PinyinDecoder.phone_key(letter))
        return false;
    }
    return pos == typed.length();
  }

  static void sort(List<Match> matches)
  {
    Collections.sort(matches, new Comparator<Match>()
        {
          @Override
          public int compare(Match a, Match b)
          {
            return a.rank_cost - b.rank_cost;
          }
        });
  }
}
