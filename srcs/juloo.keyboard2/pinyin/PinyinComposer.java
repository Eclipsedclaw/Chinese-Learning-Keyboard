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

  /** Might be [null] until the dictionary is loaded. */
  PinyinDictionary _dict = null;
  /** Might be [null]. */
  LearnedWords _learned = null;
  /** Whether to add to [_learned]. */
  boolean _should_learn = false;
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
  /** Words that were just entered and might be deleted right away. */
  int[] _entered_words = null;

  public void set_dictionary(PinyinDictionary dict)
  {
    _dict = dict;
    refresh_decoder();
  }

  /** Set the words that the user already typed and whether to learn from what
      is typed next. [learned] might be [null]. */
  public void set_learned_words(LearnedWords learned, boolean should_learn)
  {
    learn_entered_words();
    _should_learn = should_learn;
    if (learned == _learned)
      return;
    _learned = learned;
    refresh_decoder();
  }

  void refresh_decoder()
  {
    _decoder = (_dict == null) ? null : new PinyinDecoder(_dict, _learned);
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
    learn_entered_words();
    if (_input.length() >= MAX_LENGTH)
      return;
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
        reset();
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
    return chosen_text() + result().reading;
  }

  /** The choices made so far followed by the letters not converted yet. */
  public String raw_text()
  {
    return chosen_text() + result().letters;
  }

  /** Choose a candidate. Returns the text to commit if the entire input is
      converted. Returns [null] if there's more to convert. [c] must come from
      the last call to [candidates()]. */
  public String choose(PinyinDecoder.Candidate c)
  {
    State before = new State();
    int syllables = 0;
    while (syllables < _syllables.size()
        && syllables_end(syllables + 1) <= c.length)
      syllables++;
    _choices.add(new Choice(c, before, syllables));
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
    learn_entered_words();
    clear();
  }

  /** Must be called when a key that is not handled by this class is pressed
      while not composing. The words that were just entered are not learned if
      they are deleted right away. */
  public void other_key_pressed(boolean is_backspace)
  {
    if (is_backspace)
      _entered_words = null;
    learn_entered_words();
  }

  void learn_entered_words()
  {
    if (_entered_words != null && _learned != null)
      _learned.learn(_entered_words);
    _entered_words = null;
  }

  /** The entire input is converted. Returns the text to commit. */
  String enter_choices()
  {
    String text = chosen_text();
    if (_should_learn)
    {
      int count = 0;
      for (Choice c : _choices)
        count += c.candidate.words.length;
      _entered_words = new int[count];
      int i = 0;
      for (Choice c : _choices)
        for (int w : c.candidate.words)
          _entered_words[i++] = w;
    }
    clear();
    return text;
  }

  void clear()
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

  String chosen_text()
  {
    StringBuilder b = new StringBuilder();
    for (Choice c : _choices)
      b.append(c.candidate.text);
    return b.toString();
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

  /** The last word that was chosen, which is not entered yet. */
  int previous_word()
  {
    if (_choices.size() == 0)
      return PinyinDictionary.NO_WORD;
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
    final State before;
    /** Number of syllables from [before] that were replaced. */
    final int syllables;

    Choice(PinyinDecoder.Candidate c, State b, int s)
    {
      candidate = c;
      before = b;
      syllables = s;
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
