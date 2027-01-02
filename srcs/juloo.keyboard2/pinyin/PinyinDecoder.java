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
    sequence of words is searched using the costs from [PinyinDictionary] and
    [LearnedWords].

    Digits stand for any of the letters that are written on the corresponding
    key of a phone, for example "64" is either "mi" or "ni". They can be mixed
    with letters.

    Syllables can be abbreviated to their initial consonant ("zg" for "zhong
    guo") and the last syllable can be incomplete ("zhongg"). Digits can't be
    abbreviated because it would match too many words. The apostrophe separates
    syllables explicitly ("xi'an").

    Digits might also be the keys of English words, see [EnglishWords]. These are
    proposed after the first Chinese words, which doesn't change what is typed by
    someone who ignores them. They only come first when what is typed makes no
    sense in Chinese. */
public final class PinyinDecoder
{
  public static final char SEPARATOR = '\'';

  /** Letters that each digit stands for. */
  static final String[] PHONE_KEYS = new String[]{
    "", "", "abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz"
  };
  /** The digit that stands for each letter. */
  static final String LETTER_KEYS = "22233344455566677778889999";

  /** Penalties make sure that abbreviations and incomplete syllables are not
      preferred over fully typed syllables. */
  static final int COST_INCOMPLETE = 30;
  static final int COST_ABBREVIATED = 40;
  /** Letters that are not Pinyin are copied to the output. */
  static final int COST_LITERAL = 400;

  /** Number of sequences of words that are considered for each position. */
  static final int BEAM_SIZE = 12;
  /** Number of words with the same start and end that are considered when
      searching for the best sentence. */
  static final int MAX_HOMOPHONES = 24;
  /** Max number of candidates with the same number of letters. */
  static final int MAX_CANDIDATES = 200;

  /** English comes before the best Chinese sentence if the difference between
      their costs is greater than that. */
  static final int COST_UNEXPECTED_ENGLISH = 40;
  /** A sentence that contains an English word is not proposed if it costs that
      much more than the best Chinese sentence. */
  static final int MAX_ENGLISH_DIFFERENCE = 20;
  /** Same but for the beginning of a sentence. The cost of the rest might depend
      on the word before it. */
  static final int MAX_ENGLISH_DIFFERENCE_BEFORE_END = 80;
  /** Number of Chinese candidates that come before the English words. */
  static final int CHINESE_BEFORE_ENGLISH = 3;
  /** Same but for the words that were already chosen by the user. */
  static final int CHINESE_BEFORE_CHOSEN = 1;
  /** Number of English words that are next to each other and number of Chinese
      candidates that come before the next ones. */
  static final int MAX_ENGLISH_TOGETHER = 2;
  static final int CHINESE_BETWEEN_ENGLISH = 5;

  final PinyinDictionary _dict;
  /** Might be [null]. */
  final LearnedWords _learned;
  /** Might be [null]. */
  final EnglishWords _english;

  public PinyinDecoder(PinyinDictionary dict, LearnedWords learned,
      EnglishWords english)
  {
    _dict = dict;
    _learned = learned;
    _english = english;
  }

  /** [syllables] are the syllables at the beginning of [input] that are already
      known. They must be present in [input]. [previous] is the ID of the word
      before the input or [NO_WORD]. */
  public Result decode(String input, List<String> syllables, int previous)
  {
    if (input.length() == 0)
      return Result.EMPTY;
    return this.new Search(input, syllables, previous).result();
  }

  public static final class Candidate
  {
    public final String text;
    /** Number of characters from the input that are replaced by [text]. */
    public final int length;
    /** IDs of the words that make up [text]. [NO_WORD] stands for something
        that is not a word and [ENGLISH_WORD] for each word in [english]. */
    public final int[] words;
    /** The English words that are part of [text]. */
    final List<String> english;
    final PinyinDictionary _dict;

    Candidate(String text_, int length_, int[] words_, List<String> english_,
        PinyinDictionary dict)
    {
      text = text_;
      length = length_;
      words = words_;
      english = english_;
      _dict = dict;
    }

    /** Its entire Pinyin, even if only some of the letters were typed. [null] if
        it contains something that is not a Chinese word. */
    public String pinyin()
    {
      for (int w : words)
        if (!PinyinDictionary.is_word(w))
          return null;
      return _dict.pinyin(words);
    }

    @Override
    public String toString() { return text + "/" + length; }
  }

  /** A possible reading of the next syllable. */
  public static final class Choice
  {
    public final String letters;
    /** Position in the input. */
    public final int start;
    /** Whether this is an entire syllable. Otherwise, more letters are expected
        after it. */
    public final boolean complete;
    final int cost;

    Choice(String l, int s, boolean complete_, int c)
    {
      letters = l;
      start = s;
      complete = complete_;
      cost = c;
    }

    @Override
    public String toString() { return letters; }
  }

  public static final class Result
  {
    /** The first candidate always replaces the entire input. Other candidates
        might only replace the beginning of the input. Empty if the input is
        empty. */
    public final List<Candidate> candidates;
    /** The input separated into syllables, for showing to the user. */
    public final String reading;
    /** The input with the digits replaced by the most likely letters. */
    public final String letters;
    final Search _search;
    List<Choice> _choices = null;

    Result(List<Candidate> c, String r, String l, Search s)
    {
      candidates = c;
      reading = r;
      letters = l;
      _search = s;
    }

    /** Possible readings of the first syllable that is not known yet, the most
        likely first. */
    public List<Choice> choices()
    {
      if (_choices == null)
        _choices = (_search == null) ? Collections.<Choice>emptyList()
          : _search.find_choices(reading);
      return _choices;
    }

    static final Result EMPTY = not_converted("");

    /** Used when there's no dictionary. */
    static Result not_converted(String input)
    {
      return new Result(Collections.<Candidate>emptyList(), input, input, null);
    }
  }

  static boolean is_digit(char c) { return c >= '2' && c <= '9'; }

  /** The digit that stands for a letter. */
  static char phone_key(char letter)
  {
    return (letter >= 'a' && letter <= 'z') ? LETTER_KEYS.charAt(letter - 'a')
      : letter;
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

  /** Letters that can follow [nodes] and that are typed with [c]. The order is
      alphabetical. */
  static List<PinyinDictionary.Node> next_letters(
      List<PinyinDictionary.Node> nodes, char c)
  {
    List<PinyinDictionary.Node> res = new ArrayList<PinyinDictionary.Node>();
    String letters = is_digit(c) ? PHONE_KEYS[c - '0'] : String.valueOf(c);
    for (PinyinDictionary.Node n : nodes)
      for (int i = 0; i < letters.length(); i++)
      {
        PinyinDictionary.Node next = n.next[letters.charAt(i) - 'a'];
        if (next != null)
          res.add(next);
      }
    return res;
  }

  /** The conversion of an input. */
  final class Search
  {
    final String _input;
    final int _len;
    /** Number of syllables that are known and position of the next one. */
    final int _known_syllables;
    final int _unknown_start;
    /** Syllables that start at each position. */
    final List<List<Syllable>> _syllables = new ArrayList<List<Syllable>>();
    /** Length of the longest sequence of syllables that start at each position.
        This avoids searching words that are too long. */
    final int[] _max_syllables;
    /** Words considered when searching for the best sentence. Indexed by the
        position of the first letter then by the position of the next word.
        Elements are [null] if there are no words. */
    final BestWords[][] _words;
    /** Like [_words] but for the words that will be shown to the user. These
        start at the beginning of the input. */
    final BestWords[] _candidates;
    /** Learned phrases at the beginning of the input, the lowest cost first.
        These will be shown to the user too. */
    final List<PhraseMatch> _phrase_candidates = new ArrayList<PhraseMatch>();
    /** Learned phrases that start at each position. */
    final List<List<PhraseMatch>> _phrases = new ArrayList<List<PhraseMatch>>();
    /** The best sequences of words that end at each position. */
    final List<List<State>> _states = new ArrayList<List<State>>();
    /** Like [_states] but for those that contain English words. They are kept
        apart to not take the place of the others. */
    final List<List<State>> _english_states = new ArrayList<List<State>>();
    /** English words at the beginning of the input. */
    List<EnglishWords.Match> _english_words = Collections.emptyList();

    /** Used by [find_words]. The rows that match the syllables found so far.
        Indexed by the number of syllables then by the length of the words. */
    final int[][] _rows_start;
    final int[][] _rows_end;

    Search(String input, List<String> syllables, int previous)
    {
      _input = input;
      _len = input.length();
      for (int i = 0; i <= _len; i++)
      {
        _syllables.add(new ArrayList<Syllable>());
        _phrases.add(Collections.<PhraseMatch>emptyList());
        _states.add(new ArrayList<State>());
        _english_states.add(new ArrayList<State>());
      }
      int pos = 0;
      for (String s : syllables)
      {
        int id = _dict.find_syllable(s);
        int end = skip_separators(pos + s.length());
        _syllables.get(pos).add(new Syllable(end, id, id, 0));
        pos = end;
      }
      _known_syllables = syllables.size();
      _unknown_start = pos;
      for (; pos < _len; pos++)
        find_syllables(pos, _syllables.get(pos));
      _max_syllables = new int[_len + 1];
      for (int i = _len - 1; i >= 0; i--)
        for (Syllable s : _syllables.get(i))
          _max_syllables[i] =
            Math.max(_max_syllables[i], 1 + _max_syllables[s.end]);
      _words = new BestWords[_len][_len + 1];
      _candidates = new BestWords[_len + 1];
      int max = _dict.max_word_len;
      _rows_start = new int[max + 1][max + 1];
      _rows_end = new int[max + 1][max + 1];
      _rows_end[0] = _dict._count;
      _states.get(0).add(new State(null, 0, previous, lm_id(previous), 0,
            null));
      for (int i = 0; i < _len; i++)
        if (_states.get(i).size() > 0)
        {
          find_words(i, i, 0, 0);
          if (_learned != null)
            _phrases.set(i, find_phrases(i));
          extend_sentences(i, _states);
        }
      if (_english != null && has_digits())
        find_english();
    }

    boolean has_digits()
    {
      for (int i = _unknown_start; i < _len; i++)
        if (is_digit(_input.charAt(i)))
          return true;
      return false;
    }

    int skip_separators(int pos)
    {
      while (pos < _len && _input.charAt(pos) == SEPARATOR)
        pos++;
      return pos;
    }

    void find_syllables(int start, List<Syllable> dst)
    {
      List<PinyinDictionary.Node> nodes =
        Collections.singletonList(_dict._tree);
      for (int i = start; i < _len && _input.charAt(i) != SEPARATOR; i++)
      {
        nodes = next_letters(nodes, _input.charAt(i));
        if (nodes.size() == 0)
          return;
        int end = skip_separators(i + 1);
        char next = (i + 1 < _len) ? _input.charAt(i + 1) : SEPARATOR;
        boolean can_abbreviate = !is_vowel(next) && !is_digit(next);
        for (PinyinDictionary.Node n : nodes)
        {
          if (n.id != -1)
            add_syllable(dst, end, n.id, n.id, 0);
          else if (end == _len)
            add_syllable(dst, end, n.first, n.last, COST_INCOMPLETE);
          else if (can_abbreviate && is_initial(n.letters))
            add_syllable(dst, end, n.first, n.last, COST_ABBREVIATED);
        }
      }
    }

    void add_syllable(List<Syllable> dst, int end, int first, int last,
        int cost)
    {
      for (int i = dst.size() - 1; i >= 0 && dst.get(i).end == end; i--)
      {
        Syllable s = dst.get(i);
        if (s.cost != cost)
          continue;
        // The same syllable with an alternative spelling
        if (s.first <= first && last <= s.last)
          return;
        // Merge the incomplete syllables that start with consecutive letters to
        // search them at once.
        if (cost != 0 && s.last + 1 == first)
        {
          dst.set(i, new Syllable(end, s.first, last, cost));
          return;
        }
      }
      dst.add(new Syllable(end, first, last, cost));
    }

    /** Find the sentences that contain English words. Words are completed only
        if what is typed can't be Pinyin. */
    void find_english()
    {
      boolean complete = _states.get(_len).get(0).has_literal();
      for (int pos = _unknown_start; pos < _len; pos++)
      {
        List<EnglishWords.Match> words = _english.find(_input, pos, complete);
        if (pos == 0)
          _english_words = words;
        for (EnglishWords.Match m : words)
        {
          add_english(_states.get(pos), m);
          add_english(_english_states.get(pos), m);
        }
        extend_sentences(pos, _english_states);
      }
    }

    /** Add an English word to the best of some sentences. The cost of the word
        doesn't depend on what is before it. */
    void add_english(List<State> sentences, EnglishWords.Match m)
    {
      if (sentences.size() > 0)
        add_state(_english_states, sentences.get(0), m.end,
            PinyinDictionary.ENGLISH_WORD, PinyinDictionary.LM_NONE,
            sentences.get(0).cost + m.cost, m);
    }

    /** Add every words and phrases that start at [pos] to the sentences that
        end there. [states] is either [_states] or [_english_states]. */
    void extend_sentences(int pos, List<List<State>> states)
    {
      List<State> sentences = states.get(pos);
      if (sentences.size() == 0)
        return;
      for (PhraseMatch m : _phrases.get(pos))
        for (State s : sentences)
          add_phrase(states, s, m);
      for (int end = pos + 1; end <= _len; end++)
      {
        BestWords words = _words[pos][end];
        if (words == null)
          continue;
        for (int i = 0; i < words.size; i++)
        {
          int w = words.words[i];
          int lm_id = lm_id(w);
          for (State s : sentences)
            add_state(states, s, end, w, lm_id,
                s.cost + cost_after(s, w, lm_id, words.costs[i]), null);
        }
      }
      for (State s : sentences)
        add_state(states, s, pos + 1, PinyinDictionary.NO_WORD,
            PinyinDictionary.LM_NONE, s.cost + COST_LITERAL, null);
    }

    /** Add a phrase to a sentence. */
    void add_phrase(List<List<State>> states, State s, PhraseMatch m)
    {
      int cost = s.cost + m.extra_cost + _learned.cost(m.phrase)
        + _dict.pair_cost(s.lm_id, lm_id(m.phrase.words[0]));
      List<State> others = states.get(m.end());
      if (others.size() == BEAM_SIZE
          && others.get(BEAM_SIZE - 1).cost <= cost)
        return;
      State last = phrase_state(s, m, cost);
      add_state(states, last.prev, last.end, last.word, last.lm_id, cost, null);
    }

    /** The words of a phrase after the last word of a sentence. */
    State phrase_state(State s, PhraseMatch m, int cost)
    {
      int syllables = 0;
      for (int w : m.phrase.words)
      {
        syllables += PinyinDictionary.word_length(w);
        s = new State(s, m.ends[syllables - 1], w, lm_id(w), cost, null);
      }
      return s;
    }

    /** Cost of a word when it comes after the last word of a sentence. */
    int cost_after(State s, int word, int lm_id, int cost)
    {
      cost += _dict.pair_cost(s.lm_id, lm_id);
      if (_learned != null)
        cost = _learned.pair_cost(s.word, word, cost);
      return cost;
    }

    int lm_id(int word)
    {
      if (!PinyinDictionary.is_word(word))
        return PinyinDictionary.LM_NONE;
      return _dict.lm_id(PinyinDictionary.word_length(word),
          PinyinDictionary.word_row(word));
    }

    /** Find the words that start at [start]. [n] is the number of syllables
        between [start] and [pos] and [cost] is their cost. */
    void find_words(int start, int pos, int n, int cost)
    {
      for (Syllable s : _syllables.get(pos))
      {
        int max_len =
          Math.min(_dict.max_word_len, n + 1 + _max_syllables[s.end]);
        boolean longer = false;
        for (int len = n + 1; len <= max_len; len++)
        {
          // Rows are sorted by the next syllable because the previous
          // syllables are the same in every rows.
          int row = _dict.lower_bound(len, n, _rows_start[n][len],
              _rows_end[n][len], s.first);
          int end = _dict.lower_bound(len, n, row, _rows_end[n][len],
              s.last + 1);
          _rows_start[n + 1][len] = row;
          _rows_end[n + 1][len] = end;
          if (s.first != s.last)
          {
            // That would no longer be true for the next syllables, which are
            // compared one by one instead.
            for (; row < end; row++)
              match_row(start, s.end, n + 1, len, row, cost + s.cost);
          }
          else if (len > n + 1)
            longer = longer || row < end;
          else
            for (; row < end; row++)
              add_word(start, s.end, len, row, cost);
        }
        if (longer)
          find_words(start, s.end, n + 1, cost);
      }
    }

    /** Add a word if its syllables match the input at [pos], starting from its
        [n]th syllable. */
    void match_row(int start, int pos, int n, int len, int row, int cost)
    {
      if (n == len)
      {
        add_word(start, pos, len, row, cost);
        return;
      }
      int id = _dict.syllable(len, row, n);
      List<Syllable> syllables = _syllables.get(pos);
      for (int i = 0; i < syllables.size(); i++)
      {
        Syllable s = syllables.get(i);
        if (s.contains(id))
          match_row(start, s.end, n + 1, len, row, cost + s.cost);
      }
    }

    /** Add a word to [_words] and [_candidates]. */
    void add_word(int start, int end, int n, int row, int extra_cost)
    {
      int word = PinyinDictionary.word_id(n, row);
      int cost = _dict.cost(n, row);
      if (_words[start][end] == null)
        _words[start][end] = new BestWords(MAX_HOMOPHONES);
      _words[start][end].add(word, extra_cost +
          (_learned == null ? cost : _learned.cost(n, row, cost)));
      if (start > 0)
        return;
      if (_candidates[end] == null)
        _candidates[end] = new BestWords(MAX_CANDIDATES);
      if (_learned != null)
        cost = _learned.rank_cost(n, row, cost);
      _candidates[end].add(word, extra_cost +
          cost_after(_states.get(0).get(0), word, _dict.lm_id(n, row), cost));
    }

    /** Find the learned phrases that start at [start]. They are also added to
        [_phrase_candidates]. */
    List<PhraseMatch> find_phrases(int start)
    {
      List<PhraseMatch> matches = new ArrayList<PhraseMatch>();
      int[] ends = new int[LearnedWords.MAX_PHRASE_LENGTH];
      for (Syllable s : _syllables.get(start))
        for (int id = s.first; id <= s.last; id++)
          for (LearnedWords.Phrase p : _learned.phrases(id))
            if (p.syllables.length <= _max_syllables[start])
            {
              ends[0] = s.end;
              match_phrase(p, 1, ends, s.cost, matches);
            }
      if (start > 0)
        return matches;
      int previous = _states.get(0).get(0).lm_id;
      for (PhraseMatch m : matches)
      {
        m.rank_cost = m.extra_cost + _learned.rank_cost(m.phrase)
          + _dict.pair_cost(previous, lm_id(m.phrase.words[0]));
        int i = _phrase_candidates.size();
        while (i > 0 && m.is_before(_phrase_candidates.get(i - 1)))
          i--;
        _phrase_candidates.add(i, m);
      }
      return matches;
    }

    /** Add a phrase to [dst] if its syllables match the input, starting from
        the [n]th. [ends] contains where the previous syllables end. */
    void match_phrase(LearnedWords.Phrase p, int n, int[] ends, int cost,
        List<PhraseMatch> dst)
    {
      if (n == p.syllables.length)
      {
        dst.add(new PhraseMatch(p, Arrays.copyOf(ends, n), cost));
        return;
      }
      for (Syllable s : _syllables.get(ends[n - 1]))
        if (s.contains(p.syllables[n]))
        {
          ends[n] = s.end;
          match_phrase(p, n + 1, ends, cost + s.cost, dst);
        }
    }

    /** Keep the [BEAM_SIZE] best states sorted by cost at each position. Only the
        best state is kept for each last word. */
    void add_state(List<List<State>> all_states, State prev, int end, int word,
        int lm_id, int cost, EnglishWords.Match english)
    {
      if (all_states == _english_states && cost > _states.get(end).get(0).cost
          + MAX_ENGLISH_DIFFERENCE_BEFORE_END)
        return;
      List<State> states = all_states.get(end);
      int i = states.size();
      if (i == BEAM_SIZE && states.get(i - 1).cost <= cost)
        return;
      while (i > 0 && states.get(i - 1).cost > cost)
        i--;
      for (int j = 0; j < i; j++)
        if (states.get(j).same_word(word, lm_id))
          return;
      states.add(i, new State(prev, end, word, lm_id, cost, english));
      for (int j = states.size() - 1; j > i; j--)
        if (states.get(j).same_word(word, lm_id))
          states.remove(j);
      if (states.size() > BEAM_SIZE)
        states.remove(states.size() - 1);
    }

    Result result()
    {
      State sentence = _states.get(_len).get(0);
      // Prefer the order of the candidates when the best sentence is made of a
      // single word or if there's a word or a phrase that the user chose often.
      BestWords words = _candidates[_len];
      if (words != null
          && (sentence.is_single_word() || words.costs[0] < sentence.cost))
        sentence = new State(_states.get(0).get(0), _len, words.words[0],
            PinyinDictionary.LM_NONE, words.costs[0], null);
      for (PhraseMatch m : _phrase_candidates)
        if (m.end() == _len && m.rank_cost < sentence.cost)
          sentence = phrase_state(_states.get(0).get(0), m, m.rank_cost);
      List<Candidate> candidates = new ArrayList<Candidate>();
      Set<String> seen = new HashSet<String>();
      candidates.add(sentence.candidate());
      seen.add(candidates.get(0).text);
      // What matches the most letters comes first.
      for (int end = _len; end > 0; end--)
      {
        words = _candidates[end];
        int size = (words == null) ? 0 : words.size;
        int i = 0;
        for (PhraseMatch m : _phrase_candidates)
        {
          if (m.end() != end)
            continue;
          for (; i < size && words.costs[i] <= m.rank_cost; i++)
            add_candidate(candidates, seen, end, words.words[i]);
          add_candidate(candidates, seen, end, m.phrase.words);
        }
        for (; i < size; i++)
          add_candidate(candidates, seen, end, words.words[i]);
        if (end == _len)
          sentence = insert_english(candidates, sentence);
        else
          for (EnglishWords.Match m : _english_words)
            if (m.end == end)
              candidates.add(english_state(m).candidate());
      }
      StringBuilder reading = new StringBuilder();
      StringBuilder letters = new StringBuilder();
      sentence.read(reading, letters);
      return new Result(candidates, reading.toString(), letters.toString(),
          this);
    }

    void add_candidate(List<Candidate> dst, Set<String> seen, int end,
        int... words)
    {
      StringBuilder b = new StringBuilder();
      for (int w : words)
        b.append(_dict.word(w));
      String text = b.toString();
      if (seen.add(text))
        dst.add(new Candidate(text, end, words,
              Collections.<String>emptyList(), _dict));
    }

    /** An English word at the beginning of the input. */
    State english_state(EnglishWords.Match m)
    {
      return new State(_states.get(0).get(0), m.end,
          PinyinDictionary.ENGLISH_WORD, PinyinDictionary.LM_NONE,
          m.rank_cost, m);
    }

    /** Insert the English words into the candidates that replace the entire
        input. [chinese] is the best sentence without them. Returns what comes
        first. */
    State insert_english(List<Candidate> dst, State chinese)
    {
      List<State> sentences = new ArrayList<State>();
      for (EnglishWords.Match m : _english_words)
        if (m.end == _len)
          sentences.add(english_state(m));
      // The best sentence that contains an English word and something else
      List<State> states = _english_states.get(_len);
      if (states.size() > 0 && states.get(0).prev.prev != null
          && states.get(0).cost < chinese.cost + MAX_ENGLISH_DIFFERENCE)
        sentences.add(states.get(0));
      Collections.sort(sentences, new Comparator<State>()
          {
            @Override
            public int compare(State a, State b) { return a.cost - b.cost; }
          });
      State best = chinese;
      int chinese_count = dst.size();
      // Number of candidates inserted in each place
      int first = 0;
      int chosen = 0;
      int others = 0;
      for (State s : sentences)
      {
        boolean is_word = s.prev.prev == null;
        // Having chosen a word before is not enough to come first
        int cost = is_word ? s.english.cost : s.cost;
        int i;
        if (cost + COST_UNEXPECTED_ENGLISH < chinese.cost)
        {
          if (first == 0)
            best = s;
          i = first++;
        }
        else if ((!is_word || s.english.chosen)
            && chosen < MAX_ENGLISH_TOGETHER)
          i = first + CHINESE_BEFORE_CHOSEN + chosen++;
        else
        {
          i = first + chosen + others + Math.min(chinese_count,
              CHINESE_BEFORE_ENGLISH
              + others / MAX_ENGLISH_TOGETHER * CHINESE_BETWEEN_ENGLISH);
          others++;
        }
        dst.add(i, s.candidate());
      }
      return best;
    }

    /** Find where each syllable of a word ends in the input. [ends] is filled
        from the index [n]. Return [false] if the word doesn't match. */
    boolean match_word(int word, int n, int pos, int end, int[] ends)
    {
      if (n == ends.length)
        return pos == end;
      if (pos >= end)
        return false;
      int id = _dict.syllable(ends.length, PinyinDictionary.word_row(word), n);
      for (Syllable s : _syllables.get(pos))
      {
        ends[n] = s.end;
        if (s.end <= end && s.contains(id)
            && match_word(word, n + 1, s.end, end, ends))
          return true;
      }
      return false;
    }

    /** See [Result.choices]. The first choice is what is present in [reading].
        */
    List<Choice> find_choices(String reading)
    {
      String[] syllables = reading.split(" ");
      final String current = (_known_syllables < syllables.length) ?
        syllables[_known_syllables] : null;
      List<Choice> choices = new ArrayList<Choice>();
      int start = _unknown_start;
      int[] costs_after = costs_after();
      List<PinyinDictionary.Node> nodes =
        Collections.singletonList(_dict._tree);
      for (int i = start; i < _len && _input.charAt(i) != SEPARATOR; i++)
      {
        nodes = next_letters(nodes, _input.charAt(i));
        for (PinyinDictionary.Node n : nodes)
        {
          boolean complete = n.id != -1;
          if (complete && is_other_spelling(n, nodes))
            continue;
          if (complete || i + 1 == _len)
            choices.add(new Choice(n.letters, start, complete,
                  complete ?
                  choice_cost(start, i + 1, n.id, n.id, costs_after) :
                  choice_cost(start, i + 1, n.first, n.last, costs_after)
                  + COST_INCOMPLETE));
        }
      }
      Collections.sort(choices, new Comparator<Choice>()
          {
            @Override
            public int compare(Choice a, Choice b)
            {
              if (a.letters.equals(current) != b.letters.equals(current))
                return a.letters.equals(current) ? -1 : 1;
              return a.cost - b.cost;
            }
          });
      return choices;
    }

    /** Whether [nodes] also contains the usual spelling of the syllable [n].
        For example, "lue" is an other spelling of "lve" and both are typed
        with the same digits. */
    boolean is_other_spelling(PinyinDictionary.Node n,
        List<PinyinDictionary.Node> nodes)
    {
      String usual = _dict._syllables[n.id];
      if (usual.equals(n.letters))
        return false;
      for (PinyinDictionary.Node m : nodes)
        if (m.letters.equals(usual))
          return true;
      return false;
    }

    /** Cost of the best sentence that starts with a syllable. The end of the
        sentence is approximated by [costs_after]. */
    int choice_cost(int start, int end, int first, int last, int[] costs_after)
    {
      int best = Integer.MAX_VALUE;
      for (int e = end; e <= _len; e++)
      {
        BestWords words = _words[start][e];
        for (int i = 0; words != null && i < words.size; i++)
        {
          int w = words.words[i];
          int id = _dict.syllable(PinyinDictionary.word_length(w),
              PinyinDictionary.word_row(w), 0);
          if (first <= id && id <= last)
          {
            best = Math.min(best, words.costs[i] + costs_after[e]);
            break; // Next words have a higher cost
          }
        }
      }
      // Rare syllables might not be in the best words
      int row = _dict.lower_bound(1, 0, 0, _dict._count[1], first);
      int rows_end = _dict.lower_bound(1, 0, row, _dict._count[1], last + 1);
      for (; row < rows_end; row++)
        best = Math.min(best,
            _dict.cost(1, row) + costs_after[skip_separators(end)]);
      return best;
    }

    /** Cost of the best sequence of words that starts at each position. Doesn't
        take the word pairs into account. */
    int[] costs_after()
    {
      int[] costs = new int[_len + 1];
      for (int start = _len - 1; start >= 0; start--)
      {
        costs[start] = COST_LITERAL + costs[start + 1];
        for (int end = start + 1; end <= _len; end++)
          if (_words[start][end] != null)
            costs[start] = Math.min(costs[start],
                _words[start][end].costs[0] + costs[end]);
      }
      return costs;
    }

    /** A sequence of words that starts at the beginning of the input. */
    final class State
    {
      /** The words before the last one. [null] at the beginning. */
      final State prev;
      /** Position after the last word. */
      final int end;
      /** ID of the last word, [NO_WORD] for a letter that is not converted or
          [ENGLISH_WORD]. */
      final int word;
      final int lm_id;
      final int cost;
      /** [null] if the last word is not English. */
      final EnglishWords.Match english;

      State(State p, int e, int w, int l, int c, EnglishWords.Match en)
      {
        prev = p;
        end = e;
        word = w;
        lm_id = l;
        cost = c;
        english = en;
      }

      boolean same_word(int word_, int lm_id_)
      {
        return lm_id == lm_id_
          && (lm_id != PinyinDictionary.LM_NONE || word == word_);
      }

      boolean is_single_word()
      {
        return prev != null && prev.prev == null
          && word != PinyinDictionary.NO_WORD;
      }

      /** Whether some letters are not converted. */
      boolean has_literal()
      {
        for (State s = this; s.prev != null; s = s.prev)
          if (s.word == PinyinDictionary.NO_WORD)
            return true;
        return false;
      }

      Candidate candidate()
      {
        int count = 0;
        for (State s = this; s.prev != null; s = s.prev)
          count++;
        int[] words = new int[count];
        List<String> english = new ArrayList<String>();
        StringBuilder text = new StringBuilder();
        for (State s = this; s.prev != null; s = s.prev)
        {
          words[--count] = s.word;
          text.insert(0, s.text());
          if (s.english != null)
            english.add(0, s.english.text);
          if (s.is_after_english())
            text.insert(0, ' ');
        }
        return new Candidate(text.toString(), end, words, english, _dict);
      }

      /** What the last word is converted to. */
      String text()
      {
        if (english != null)
          return english.text;
        return (word != PinyinDictionary.NO_WORD) ? _dict.word(word)
          : literal();
      }

      /** Whether the last two words are English, they must be separated. */
      boolean is_after_english()
      {
        return english != null && prev.english != null;
      }

      /** The letter that is not converted. */
      String literal()
      {
        char c = _input.charAt(prev.end);
        return (c == SEPARATOR) ? "" : String.valueOf(to_letter(c, null, 0));
      }

      /** Append the letters that make up this sentence. The syllables are
          separated by spaces in [reading]. Separators typed by the user are
          only present in [letters]. */
      void read(StringBuilder reading, StringBuilder letters)
      {
        if (prev == null)
          return;
        prev.read(reading, letters);
        int pos = prev.end;
        if (english != null)
        {
          read_english(reading, letters);
          return;
        }
        int[] ends = new int[]{ end };
        if (word != PinyinDictionary.NO_WORD)
        {
          ends = new int[PinyinDictionary.word_length(word)];
          match_word(word, 0, pos, end, ends);
        }
        for (int n = 0; n < ends.length; n++)
        {
          String syllable = (word == PinyinDictionary.NO_WORD) ? null :
            _dict._syllables[_dict.syllable(ends.length,
                PinyinDictionary.word_row(word), n)];
          for (int i = 0; pos < ends[n]; pos++)
          {
            char c = _input.charAt(pos);
            if (c != SEPARATOR)
            {
              c = to_letter(c, syllable, i++);
              reading.append(c);
            }
            letters.append(c);
          }
          if (syllable != null && pos < _len)
            reading.append(' ');
        }
      }

      void read_english(StringBuilder reading, StringBuilder letters)
      {
        String typed = english.typed_text();
        reading.append(typed);
        if (end < _len)
          reading.append(' ');
        if (is_after_english())
          letters.append(' ');
        letters.append(typed);
        for (int pos = prev.end; pos < end; pos++)
          if (_input.charAt(pos) == SEPARATOR)
            letters.append(SEPARATOR);
      }
    }
  }

  /** The letter typed with [c] at the position [i] of [syllable], which might be
      [null] if it is not known. */
  static char to_letter(char c, String syllable, int i)
  {
    if (!is_digit(c))
      return c;
    return (syllable != null) ? syllable.charAt(i) :
      PHONE_KEYS[c - '0'].charAt(0);
  }

  /** A syllable or a range of syllables at some position in the input. */
  static final class Syllable
  {
    /** Position of the next syllable. */
    final int end;
    /** Range of syllable IDs, both ends are included. */
    final int first;
    final int last;
    final int cost;

    Syllable(int e, int f, int l, int c)
    {
      end = e;
      first = f;
      last = l;
      cost = c;
    }

    boolean contains(int id) { return first <= id && id <= last; }
  }

  /** A learned phrase that is present in the input. */
  static final class PhraseMatch
  {
    final LearnedWords.Phrase phrase;
    /** Position in the input after each syllable. */
    final int[] ends;
    /** Cost of the syllables. */
    final int extra_cost;
    /** Cost for sorting candidates. */
    int rank_cost = 0;

    PhraseMatch(LearnedWords.Phrase p, int[] e, int c)
    {
      phrase = p;
      ends = e;
      extra_cost = c;
    }

    int end() { return ends[ends.length - 1]; }

    /** Used for sorting candidates. The most recent phrase comes first when
        several phrases were used as often. */
    boolean is_before(PhraseMatch m)
    {
      return rank_cost < m.rank_cost
        || (rank_cost == m.rank_cost && phrase.last > m.phrase.last);
    }
  }

  /** The words with the lowest costs, in order. */
  static final class BestWords
  {
    final int[] words;
    final int[] costs;
    int size = 0;

    BestWords(int max)
    {
      words = new int[max];
      costs = new int[max];
    }

    void add(int word, int cost)
    {
      int i = size;
      if (i == words.length)
      {
        if (costs[i - 1] <= cost)
          return;
        i--;
      }
      else
        size++;
      for (; i > 0 && costs[i - 1] > cost; i--)
      {
        costs[i] = costs[i - 1];
        words[i] = words[i - 1];
      }
      costs[i] = cost;
      words[i] = word;
    }
  }
}
