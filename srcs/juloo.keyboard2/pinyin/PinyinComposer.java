package juloo.keyboard2.pinyin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Keep track of the Pinyin being typed and of the choices made so far. This
    doesn't depend on Android.

    Choosing a candidate that replaces only the beginning of the input leaves
    the rest of the input to be converted. Nothing should be committed to the
    editor until the entire input is converted. */
public final class PinyinComposer
{
  /** Avoid slowing down as the input gets longer. That's around 20 Chinese
      characters. */
  static final int MAX_LENGTH = 64;

  /** What can be entered when a candidate is chosen. */
  public static enum Form
  {
    CHINESE,
    /** A translation of the candidate. */
    JAPANESE,
    /** How the candidate is read. */
    PINYIN
  }

  /** Might be [null] until the dictionary is loaded. */
  PinyinDictionary _dict = null;
  /** Might be [null]. */
  LearnedWords _learned = null;
  /** Might be [null]. */
  EnglishWords _english = null;
  boolean _should_learn_english = false;
  /** [null] if [_dict] is [null]. */
  PinyinDecoder _decoder = null;
  /** Letters and digits that are not converted yet. */
  final StringBuilder _input = new StringBuilder();
  /** Syllables at the beginning of [_input] that were chosen by the user. */
  final List<String> _syllables = new ArrayList<String>();
  /** Candidates chosen so far, corresponding to letters removed from the
      beginning of [_input]. */
  final List<Choice> _choices = new ArrayList<Choice>();
  /** If the last action was to choose something, the state before that. */
  State _before_choice = null;
  /** Conversion of [_input]. [null] when it needs to be computed again. */
  PinyinDecoder.Result _result = null;
  /** What was entered so far, before what is being typed. */
  final TypedText _typed = new TypedText();
  /** See [entered]. */
  PinyinDecoder.Candidate _entered = null;
  /** The English word that was just entered. [null] after something else is typed
      or if nothing is learned. */
  String _entered_english = null;
  /** Number of characters that were deleted from it. */
  int _deleted_english = 0;

  public void set_dictionary(PinyinDictionary dict)
  {
    _dict = dict;
    _typed.set_dictionary(dict);
    refresh_decoder();
  }

  /** Set the words that the user already typed and whether to learn from what
      is typed next. [learned] might be [null]. */
  public void set_learned_words(LearnedWords learned, boolean should_learn)
  {
    _typed.set_learned_words(should_learn ? learned : null);
    if (learned == _learned)
      return;
    _learned = learned;
    refresh_decoder();
  }

  /** Set the English words that are proposed when typing with digits and whether
      to learn from those that are chosen. [english] might be [null]. */
  public void set_english(EnglishWords english, boolean should_learn)
  {
    _should_learn_english = should_learn;
    if (english == _english)
      return;
    _english = english;
    refresh_decoder();
  }

  void refresh_decoder()
  {
    _decoder = (_dict == null) ? null :
      new PinyinDecoder(_dict, _learned, _english);
    _result = null;
  }

  public boolean is_composing()
  {
    return _input.length() > 0;
  }

  /** Whether [c] can be passed to [type]. */
  public boolean accepts(char c)
  {
    return (c >= 'a' && c <= 'z')
      || (c == PinyinDecoder.SEPARATOR && is_composing());
  }

  /** Add a letter for which [accepts] returns [true] or a digit between ['2']
      and ['9'], which stands for the letters written on a phone key. */
  public void type(char c)
  {
    if (_input.length() >= MAX_LENGTH)
      return;
    _entered = null;
    _entered_english = null;
    _input.append(c);
    changed(null);
  }

  /** Remove the last letter or cancel the last choice if that's the last thing
      that happened. */
  public void backspace()
  {
    if (_before_choice != null)
    {
      restore(_before_choice);
      return;
    }
    if (_input.length() <= 1)
    {
      if (_choices.size() == 0)
        clear();
      else
        restore(_choices.get(_choices.size() - 1).before_without_rest());
      return;
    }
    _input.setLength(_input.length() - 1);
    // The syllables that lost a letter are not chosen anymore
    while (syllables_end(_syllables.size()) > _input.length())
      _syllables.remove(_syllables.size() - 1);
    changed(null);
  }

  public List<PinyinDecoder.Candidate> candidates()
  {
    return result().candidates;
  }

  /** Possible readings of the first syllable that is not chosen yet, the most
      likely first. */
  public List<PinyinDecoder.Choice> syllable_choices()
  {
    return result().choices();
  }

  /** Text to show to the user in place of what is being typed: The choices made
      so far and the input separated into syllables. */
  public String reading()
  {
    return chosen_text(result().reading);
  }

  /** The choices made so far followed by the letters not converted yet. */
  public String raw_text()
  {
    return chosen_text(result().letters);
  }

  /** Whether what will be entered starts with an English word if the best
      candidate is chosen. */
  public boolean starts_with_english()
  {
    PinyinDecoder.Candidate first = (_choices.size() > 0) ?
      _choices.get(0).candidate :
      (candidates().size() > 0) ? candidates().get(0) : null;
    return first != null && first.words[0] == PinyinDictionary.ENGLISH_WORD;
  }

  /** The candidates that were just entered, as a single one. Its text is in
      Chinese, see [Form]. [null] after something else is typed. */
  public PinyinDecoder.Candidate entered() { return _entered; }

  /** Choose a candidate. Returns the text to commit if the entire input is
      converted. Returns [null] if there's more to convert. [c] must come from
      the last call to [candidates()]. */
  public String choose(PinyinDecoder.Candidate c)
  {
    return choose(c, Form.CHINESE, c.text);
  }

  /** Like [choose(c)] but enter [text] in place of the candidate. [form] is what
      [text] is. */
  public String choose(PinyinDecoder.Candidate c, Form form, String text)
  {
    State before = new State();
    boolean is_first = c == candidates().get(0) && _syllables.size() == 0;
    int syllables = 0;
    while (syllables < _syllables.size()
        && syllables_end(syllables + 1) <= c.length)
      syllables++;
    _choices.add(new Choice(c, form, text, before, syllables, is_first));
    _input.delete(0, c.length);
    _syllables.subList(0, syllables).clear();
    changed(before);
    return is_composing() ? null : enter_choices();
  }

  /** Choose how the next syllable is read. [c] must come from the last call to
      [syllable_choices()]. */
  public void choose_syllable(PinyinDecoder.Choice c)
  {
    State before = new State();
    if (c.complete)
      _syllables.add(c.letters);
    else
      _input.replace(c.start, c.start + c.letters.length(), c.letters);
    changed(before);
  }

  /** Convert the entire input at once and return the text to commit. */
  public String choose_best()
  {
    List<PinyinDecoder.Candidate> cs = candidates();
    if (cs.size() > 0)
      return choose(cs.get(0));
    String text = raw_text();
    reset();
    return text;
  }

  public void reset()
  {
    _entered = null;
    clear();
    text_changed();
  }

  /** Must be called before [reset] when the letters are entered without converting
      them, which is a way to type English. */
  public void letters_entered()
  {
    String text = raw_text();
    if (_dict != null && !_dict.is_pinyin(text))
      learn_english(text, 1);
  }

  /** Must be called when the character before the cursor is deleted while not
      composing. */
  public void character_deleted()
  {
    _typed.backspace();
    if (_entered_english != null
        && ++_deleted_english == _entered_english.length())
    {
      // That was not what the user wanted
      learn_english(_entered_english, -1);
      _entered_english = null;
    }
  }

  /** Must be called when the text before the cursor changes for an other reason
      or when the cursor moves. What is typed next is not the continuation of
      what was typed before. */
  public void text_changed()
  {
    _typed.clear();
    _entered_english = null;
  }

  void learn_english(String word, int times)
  {
    if (_english != null && _should_learn_english)
      _english.learn(word, true, times);
  }

  /** The entire input is converted. Returns the text to commit. */
  String enter_choices()
  {
    String text = chosen_text("");
    StringBuilder chinese = new StringBuilder();
    List<int[]> words = new ArrayList<int[]>();
    List<String> english = new ArrayList<String>();
    boolean all_first = true;
    boolean is_chinese = true;
    boolean has_pinyin = false;
    for (Choice c : _choices)
    {
      append(chinese, c.candidate.text);
      words.add(c.candidate.words);
      english.addAll(c.candidate.english);
      all_first = all_first && c.is_first;
      is_chinese = is_chinese && c.form == Form.CHINESE;
      has_pinyin = has_pinyin || c.form == Form.PINYIN;
    }
    // Many words are read the same way, this doesn't say which one is meant
    if (!has_pinyin)
      _typed.enter(words, !all_first);
    // The words are not what is before the cursor
    if (!is_chinese)
      _typed.clear();
    for (String w : english)
      learn_english(w, 1);
    int[] all = TypedText.concat(words);
    _entered = new PinyinDecoder.Candidate(chinese.toString(), 0, all, english,
        _dict);
    _entered_english =
      (all[all.length - 1] == PinyinDictionary.ENGLISH_WORD) ?
      english.get(english.size() - 1) : null;
    _deleted_english = 0;
    clear();
    return text;
  }

  /** Forget everything that is being typed, including the choices made so far.
      The text that was entered before is not affected. */
  public void clear()
  {
    _input.setLength(0);
    _syllables.clear();
    _choices.clear();
    changed(null);
  }

  void restore(State s)
  {
    _input.setLength(0);
    _input.append(s.input);
    _syllables.clear();
    _syllables.addAll(s.syllables);
    while (_choices.size() > s.choices_count)
      _choices.remove(_choices.size() - 1);
    changed(null);
  }

  void changed(State before_choice)
  {
    _before_choice = before_choice;
    _result = null;
  }

  /** The choices made so far followed by [rest]. */
  String chosen_text(String rest)
  {
    StringBuilder b = new StringBuilder();
    for (Choice c : _choices)
      append(b, c.text);
    append(b, rest);
    return b.toString();
  }

  /** Letters are separated from the letters that come before. */
  static void append(StringBuilder b, String text)
  {
    if (b.length() > 0 && is_latin(b.charAt(b.length() - 1))
        && text.length() > 0 && is_latin(text.charAt(0)))
      b.append(' ');
    b.append(text);
  }

  public static boolean is_latin(char c)
  {
    return Character.isLetter(c) && c <= 'ü';
  }

  /** Position in [_input] of the end of the [n] first syllables. Separators
      after the last syllable are not included. */
  int syllables_end(int n)
  {
    int pos = 0;
    for (int i = 0; i < n; i++)
    {
      while (pos < _input.length()
          && _input.charAt(pos) == PinyinDecoder.SEPARATOR)
        pos++;
      pos += _syllables.get(i).length();
    }
    return pos;
  }

  PinyinDecoder.Result result()
  {
    if (_result == null)
      _result = (_decoder == null) ?
        PinyinDecoder.Result.not_converted(_input.toString()) :
        _decoder.decode(input_with_syllables(), _syllables, previous_word());
    return _result;
  }

  /** The input with the digits replaced by letters in the syllables that were
      chosen. */
  String input_with_syllables()
  {
    StringBuilder b = new StringBuilder(_input);
    for (int i = 0; i < _syllables.size(); i++)
    {
      int end = syllables_end(i + 1);
      String s = _syllables.get(i);
      b.replace(end - s.length(), end, s);
    }
    return b.toString();
  }

  /** The word before [_input] or a value that doesn't designate a word. */
  int previous_word()
  {
    if (_choices.size() == 0)
      return _typed.last_word();
    int[] words = _choices.get(_choices.size() - 1).candidate.words;
    return words[words.length - 1];
  }

  final class State
  {
    final String input;
    final List<String> syllables;
    final int choices_count;

    State()
    {
      this(_input.toString(), new ArrayList<String>(_syllables),
          _choices.size());
    }

    State(String i, List<String> s, int c)
    {
      input = i;
      syllables = s;
      choices_count = c;
    }
  }

  final class Choice
  {
    final PinyinDecoder.Candidate candidate;
    final Form form;
    /** What is entered. */
    final String text;
    final State before;
    /** Number of syllables from [before] that were replaced. */
    final int syllables;
    /** Whether that's what would have been chosen automatically. */
    final boolean is_first;

    Choice(PinyinDecoder.Candidate c, Form form_, String text_, State b, int s,
        boolean f)
    {
      candidate = c;
      form = form_;
      text = text_;
      before = b;
      syllables = s;
      is_first = f;
    }

    /** The state before the choice with only the part of the input that was
        replaced. */
    State before_without_rest()
    {
      return new State(before.input.substring(0, candidate.length),
          before.syllables.subList(0, syllables), before.choices_count);
    }
  }
}
