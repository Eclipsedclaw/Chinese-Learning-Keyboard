package juloo.keyboard2.pinyin;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Locale;
import java.util.TreeMap;

/** Remember the English words that the user typed. This is to [EnglishWords]
    what [LearnedWords] is to [PinyinDictionary].

    What was typed with a layout that has a key for each letter is known to be
    wanted again but says nothing about how often English is typed in place of
    Pinyin. It is counted apart. */
public final class LearnedEnglish implements LearnedData
{
  static final String HEADER = "unexpected-keyboard learned english words 1";

  /** Bound the memory used and the size of the file. */
  static final int MAX_WORDS = 5000;
  /** Longer words are probably not words. */
  static final int MAX_LENGTH = 24;

  static final class Word extends LearnedWords.Usage
  {
    String text;
    /** How many of [count] were typed on the keys of a phone. */
    int chosen = 0;

    Word(String t) { text = t; }
  }

  /** Keys are given by [map_key()]. */
  final TreeMap<String, Word> _words = new TreeMap<String, Word>();
  /** Sum of the counts in [_words]. */
  int _total = 0;
  /** Incremented each time something is learned. */
  int _clock = 0;
  boolean _modified = false;

  /** Whether a text can be learned. Short phrases are allowed. */
  static boolean is_word(String text)
  {
    int letters = 0;
    for (int i = 0; i < text.length(); i++)
    {
      char c = text.charAt(i);
      if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'))
        letters++;
      else if ((c != '\'' && c != ' ') || i == 0 || i == text.length() - 1)
        return false;
    }
    return letters >= EnglishWords.MIN_LENGTH && text.length() <= MAX_LENGTH;
  }

  /** [times] is added to the count and can be negative to forget. [chosen] is
      whether the word was typed on the keys of a phone. */
  synchronized void learn(String text, boolean chosen, int times)
  {
    String key = map_key(text);
    Word w = _words.get(key);
    if (times > 0)
      _clock++;
    if (w == null)
    {
      if (times <= 0)
        return;
      w = new Word(text);
      _words.put(key, w);
    }
    // The first letter might have been capitalized automatically
    else if (times > 0 && !(w.text.equals(lower_case(w.text))
          && text.substring(1).equals(w.text.substring(1))))
      w.text = text;
    add_usage(key, w, times, chosen ? times : 0, _clock);
    if (_words.size() > MAX_WORDS)
      forget_rare_words();
  }

  void add_usage(String key, Word w, int count, int chosen, int last)
  {
    _modified = true;
    _total -= w.count;
    w.count += count;
    w.chosen = Math.max(0, w.chosen + chosen);
    if (count > 0)
      w.last = Math.max(w.last, last);
    if (w.count > 0)
      _total += w.count;
    else
      _words.remove(key);
  }

  void forget_rare_words()
  {
    LearnedWords.remove_rarest(_words, MAX_WORDS);
    _total = 0;
    for (Word w : _words.values())
      _total += w.count;
  }

  /** Words that are typed with the same keys are next to each other, before the
      words that start with the same keys. */
  static String map_key(String text)
  {
    return EnglishDictionary.keys(text) + " " + lower_case(text);
  }

  /** Doesn't depend on the language of the device. */
  static String lower_case(String text) { return text.toLowerCase(Locale.ROOT); }

  /** Returns [null] if the word is not learned. */
  Word get(String text) { return _words.get(map_key(text)); }

  /** The words that are typed with [keys]. */
  Iterable<Word> find(String keys)
  {
    return _words.subMap(keys + " ", keys + "!").values();
  }

  /** The words that are typed with [keys] followed by other keys. */
  Iterable<Word> find_longer(String keys)
  {
    return _words.subMap(keys + "0", keys + ":").values();
  }

  @Override
  public synchronized void clear()
  {
    _words.clear();
    _total = 0;
    _modified = true;
  }

  @Override
  public synchronized boolean is_modified() { return _modified; }

  /** The format is a line for each word: The count, how many of these were typed
      on the keys of a phone, the word and a number that tells the order in which
      they were last used. Fields are separated by tabs. */
  @Override
  public synchronized void write(Appendable out) throws IOException
  {
    out.append(HEADER).append('\n');
    for (Word w : _words.values())
      out.append(w.count + "\t" + w.chosen + "\t" + w.text + "\t" + w.last
          + "\n");
    _modified = false;
  }

  /** Add what was written by [write]. Lines that can't be understood are
      ignored. */
  @Override
  public synchronized void read(BufferedReader in) throws IOException
  {
    if (!HEADER.equals(in.readLine()))
      return; // Not a file of learned words
    boolean modified = _modified;
    String line;
    while ((line = in.readLine()) != null)
      read_word(line.split("\t"));
    // What was just read doesn't need to be written again
    _modified = modified;
  }

  void read_word(String[] fields)
  {
    if (fields.length != 4 || !is_word(fields[2]))
      return;
    int count = LearnedWords.parse_number(fields[0]);
    int chosen = LearnedWords.parse_number(fields[1]);
    int last = LearnedWords.parse_number(fields[3]);
    if (count <= 0 || chosen < 0 || chosen > count || last < 0)
      return;
    _clock = Math.max(_clock, last);
    String key = map_key(fields[2]);
    Word w = _words.get(key);
    if (w == null)
    {
      w = new Word(fields[2]);
      _words.put(key, w);
    }
    add_usage(key, w, count, chosen, last);
  }
}
