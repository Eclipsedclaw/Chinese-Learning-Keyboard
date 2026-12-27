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
  PinyinDecoder _decoder = null;
  /** Letters that are not converted yet. */
  final StringBuilder _input = new StringBuilder();
  /** Candidates chosen so far, corresponding to letters removed from the
      beginning of [_input]. */
  final List<Choice> _choices = new ArrayList<Choice>();
  /** Whether the last action was to choose a candidate. */
  boolean _just_chosen = false;
  /** Conversion of [_input]. [null] when it needs to be computed again. */
  PinyinDecoder.Result _result = null;

  public void set_dictionary(PinyinDictionary dict)
  {
    _decoder = (dict == null) ? null : new PinyinDecoder(dict);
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

  /** Add a letter for which [accepts] returns [true]. */
  public void type(char c)
  {
    if (_input.length() >= MAX_LENGTH)
      return;
    _input.append(c);
    changed(false);
  }

  /** Remove the last letter or cancel the last choice if that's the last thing
      that happened. */
  public void backspace()
  {
    if (_just_chosen || _input.length() <= 1)
    {
      if (_choices.size() == 0)
      {
        reset();
        return;
      }
      if (!_just_chosen)
        _input.setLength(0);
      Choice c = _choices.remove(_choices.size() - 1);
      _input.insert(0, c.input);
      changed(false);
      return;
    }
    _input.setLength(_input.length() - 1);
    changed(false);
  }

  public List<PinyinDecoder.Candidate> candidates()
  {
    return result().candidates;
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
    return chosen_text() + _input;
  }

  /** Choose a candidate. Returns the text to commit if the entire input is
      converted. Returns [null] if there's more to convert. [c] must come from
      the last call to [candidates()]. */
  public String choose(PinyinDecoder.Candidate c)
  {
    _choices.add(new Choice(c, _input.substring(0, c.length)));
    _input.delete(0, c.length);
    changed(true);
    if (is_composing())
      return null;
    String text = chosen_text();
    reset();
    return text;
  }

  /** Convert the entire input at once and return the text to commit. */
  public String choose_best()
  {
    List<PinyinDecoder.Candidate> cs = candidates();
    String text =
      (cs.size() == 0) ? raw_text() : chosen_text() + cs.get(0).text;
    reset();
    return text;
  }

  public void reset()
  {
    _input.setLength(0);
    _choices.clear();
    changed(false);
  }

  void changed(boolean just_chosen)
  {
    _just_chosen = just_chosen;
    _result = null;
  }

  String chosen_text()
  {
    StringBuilder b = new StringBuilder();
    for (Choice c : _choices)
      b.append(c.candidate.text);
    return b.toString();
  }

  PinyinDecoder.Result result()
  {
    if (_result == null)
    {
      int n = _choices.size();
      int context = (n == 0) ? PinyinDictionary.LM_NONE :
        _choices.get(n - 1).candidate.lm_id;
      _result = (_decoder == null) ?
        new PinyinDecoder.Result(
            Collections.<PinyinDecoder.Candidate>emptyList(),
            _input.toString()) :
        _decoder.decode(_input.toString(), context);
    }
    return _result;
  }

  static final class Choice
  {
    final PinyinDecoder.Candidate candidate;
    /** Part of the input that was replaced. */
    final String input;

    Choice(PinyinDecoder.Candidate c, String i) { candidate = c; input = i; }
  }
}
