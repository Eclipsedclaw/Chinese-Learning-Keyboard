package juloo.keyboard2.pinyin;

import java.io.UnsupportedEncodingException;
import java.util.BitSet;

/** Japanese translations of Chinese words and of common lines. The file is made
    of lines sorted by their UTF-8 bytes. [srcs/pinyin/README.md] documents
    where they come from and how to change them. The columns are separated by
    tabs:
    - The Chinese text.
    - How it is written in Japanese, empty if it is the same as the third
      column. Starts with '=' if it is written with the same characters as in
      Chinese.
    - How it is read. Empty for words that are not translated and that must not
      be divided into smaller words.
    - The class of the word, see [Word.kind]. Might be missing. */
public final class JapaneseDictionary
{
  public static final class Word
  {
    public final String chinese;
    /** How it is usually written. */
    public final String writing;
    /** The same as [writing] if there are no kanji. */
    public final String reading;
    /** Whether it is written with the same characters as in Chinese, although
        they might be simplified differently. */
    public final boolean same_writing;
    /** '1', '5', 's', 'k': verbs that are conjugated like 食べる, 行く, する and
        来る; 'z': noun that becomes a verb with する; 'y': the same but it is
        only a verb in Chinese; 'i', 'a': adjectives like 寒い and 静か; 'n':
        noun; 'l': noun that is a place; 'h': name of a person; 'p': complete
        line; 'c': several words that [JapaneseGrammar] translates by itself;
        ' ': anything else. */
    final char kind;

    Word(String c, String w, String r, char k)
    {
      chinese = c;
      reading = r;
      same_writing = w.startsWith("=");
      if (same_writing)
        w = w.substring(1);
      writing = (w.length() == 0) ? r : w;
      kind = k;
    }
  }

  final byte[] _data;
  /** Position of each line. */
  final int[] _lines;
  /** The first characters of the names of people. */
  final BitSet _name_starts = new BitSet();

  /** Raises [IllegalArgumentException] if a line doesn't have the right number of
      columns. */
  public JapaneseDictionary(byte[] data)
  {
    _data = data;
    int n = 0;
    for (byte b : data)
      if (b == '\n')
        n++;
    _lines = new int[n];
    int line = 0;
    int start = 0;
    int tabs = 0;
    for (int i = 0; i < data.length; i++)
      if (data[i] == '\t')
        tabs++;
      else if (data[i] == '\n')
      {
        if (tabs != 2 && tabs != 3)
          throw new IllegalArgumentException("Wrong number of columns: "
              + text(start, i));
        _lines[line++] = start;
        if (tabs == 3 && data[i - 1] == 'h')
          _name_starts.set(text(start, Math.min(i, start + 4)).charAt(0));
        start = i + 1;
        tabs = 0;
      }
  }

  public int size() { return _lines.length; }

  /** Whether the name of a person might start with [c]. */
  boolean starts_name(char c) { return _name_starts.get(c); }

  /** Returns [null] if there's no translation. */
  public Word find(String chinese)
  {
    byte[] key = bytes(chinese);
    int line = find_line(key);
    if (line == -1)
      return null;
    Word w = read(chinese, line + key.length + 1);
    return (w.reading.length() == 0) ? null : w;
  }

  /** Whether it is in the dictionary, even if it is not translated. */
  public boolean contains(String chinese)
  {
    return find_line(bytes(chinese)) != -1;
  }

  /** Position of the line that starts with [key] or [-1]. */
  int find_line(byte[] key)
  {
    int lo = 0;
    int hi = _lines.length;
    while (lo < hi)
    {
      int mid = (lo + hi) >>> 1;
      int c = compare(_lines[mid], key);
      if (c == 0)
        return _lines[mid];
      if (c < 0)
        lo = mid + 1;
      else
        hi = mid;
    }
    return -1;
  }

  /** Compare the first column of a line with [key]. */
  int compare(int line, byte[] key)
  {
    for (int i = 0; i < key.length; i++)
    {
      int d = (_data[line + i] & 0xFF) - (key[i] & 0xFF);
      if (d != 0)
        return d; // Also at the end of the column
    }
    return (_data[line + key.length] & 0xFF) - '\t';
  }

  /** Read the columns that start at [pos]. */
  Word read(String chinese, int pos)
  {
    int tab = pos;
    while (_data[tab] != '\t')
      tab++;
    int end = tab + 1;
    while (_data[end] != '\n' && _data[end] != '\t')
      end++;
    char kind = (_data[end] == '\t') ? (char)_data[end + 1] : ' ';
    return new Word(chinese, text(pos, tab), text(tab + 1, end), kind);
  }

  String text(int start, int end)
  {
    try { return new String(_data, start, end - start, "UTF-8"); }
    catch (UnsupportedEncodingException e) { throw new RuntimeException(e); }
  }

  static byte[] bytes(String s)
  {
    try { return s.getBytes("UTF-8"); }
    catch (UnsupportedEncodingException e) { throw new RuntimeException(e); }
  }
}
