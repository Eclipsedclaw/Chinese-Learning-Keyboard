package juloo.keyboard2.pinyin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import juloo.keyboard2.pinyin.JapaneseGrammar.Text;

/** Finds the people that are named in a line: 汤姆, 王老师, 小李. Some are in
    [JapaneseDictionary], others are made of a family name and a title. The rules
    of [JapaneseGrammar] see a single character in place of each name. */
final class JapaneseNames
{
  /** In place of the first name of a line, the next characters are for the
      others. It isn't used in any language. */
  static final char FIRST = '\uE000';
  static final int MAX_NAMES = 4;
  /** In the dictionary. */
  static final int MAX_LENGTH = 7;

  static final Map<String, Text> SURNAMES = new HashMap<String, Text>();
  static final Map<String, Text> TITLES = new HashMap<String, Text>();
  /** Only after a family name. */
  static final Map<String, Text> POLITE_TITLES = new HashMap<String, Text>();
  static final int MAX_TITLE = 3;
  static
  {
    for (String s : JapaneseGrammar.split(JapaneseRules.SURNAMES, ' '))
      SURNAMES.put(s.substring(0, 1), new Text(s.substring(1, 2), s.substring(2), 'n', false));
    JapaneseGrammar.add(TITLES, JapaneseRules.TITLES, 'n');
    JapaneseGrammar.add(POLITE_TITLES, JapaneseRules.TITLES, 'n');
    JapaneseGrammar.add(POLITE_TITLES, JapaneseRules.POLITE_TITLES, 'n');
  }

  /** A line with characters in place of the names. */
  static final class Line
  {
    final String text;
    final List<Text> names;
    /** All the names are in the dictionary. */
    final boolean known;

    Line(String t, List<Text> n, boolean k)
    {
      text = t;
      names = n;
      known = k;
    }

    /** Write the names in the translation. */
    Text put_back(Text t)
    {
      String w = t.writing;
      String r = t.reading;
      for (int i = 0; i < names.size(); i++)
      {
        String c = String.valueOf((char)(FIRST + i));
        w = w.replace(c, names.get(i).writing);
        r = r.replace(c, names.get(i).reading);
      }
      return new Text(w, r, t.kind, t.asks);
    }
  }

  static final class Name
  {
    /** Position in the line of what comes after it. */
    final int end;
    final Text japanese;
    final boolean known;

    Name(int e, Text j, boolean k)
    {
      end = e;
      japanese = j;
      known = k;
    }
  }

  final JapaneseDictionary _dict;

  JapaneseNames(JapaneseDictionary dict)
  {
    _dict = dict;
  }

  static boolean is_name(char c) { return c >= FIRST && c < FIRST + MAX_NAMES; }
  static boolean is_name(String t) { return t.length() == 1 && is_name(t.charAt(0)); }

  /** Returns [null] if nobody is named. */
  Line find(String line)
  {
    StringBuilder b = null;
    List<Text> names = new ArrayList<Text>();
    boolean known = true;
    for (int i = 0; i < line.length();)
    {
      Name name = name_at(line, i);
      if (name == null)
      {
        if (b != null)
          b.append(line.charAt(i));
        i++;
        continue;
      }
      if (names.size() == MAX_NAMES)
        return null;
      if (b == null)
        b = new StringBuilder(line.substring(0, i));
      b.append((char)(FIRST + names.size()));
      names.add(name.japanese);
      known = known && name.known;
      i = name.end;
    }
    return (b == null) ? null : new Line(b.toString(), names, known);
  }

  Name name_at(String line, int i)
  {
    Name r = with_title(line, i);
    if (r == null)
      r = known_name(line, i);
    return (r == null) ? nickname(line, i) : r;
  }

  /** 王老师, 小李老师. */
  Name with_title(String line, int i)
  {
    int s = i;
    if ("小老".indexOf(line.charAt(i)) != -1 && i + 1 < line.length())
    {
      JapaneseDictionary.Word w = _dict.find(line.substring(i, i + 2));
      if (w == null || w.kind != 'h' || w.writing.endsWith("さん")) // 小林 is not 林
        s++;
    }
    Text surname = SURNAMES.get(line.substring(s, s + 1));
    if (surname == null || is_word_before(line, i))
      return null;
    // 我姓王
    if (i > 0 && line.charAt(i - 1) == '姓' && (i + 1 == line.length() || line.charAt(i + 1) == '吗'))
      return new Name(i + 1, surname, false);
    String title = title(line, s + 1, POLITE_TITLES);
    // 曾经理解 is not about somebody
    if (title == null || (is_word(line, s, s + 2) && starts_word(line, s + 2)))
      return null;
    Text t = POLITE_TITLES.get(title);
    boolean polite = t.writing.equals("さん") || t.writing.equals("先生");
    return new Name(s + 1 + title.length(), !is_me(line, i) ? surname.append(t) : polite ? surname
        : t.append("の").append(surname), false); // マネージャーの李です
  }

  /** People don't call themselves さん. */
  static boolean is_me(String line, int i)
  {
    String before = line.substring(0, i);
    return before.endsWith("我是") || before.endsWith("我叫") || before.endsWith("我就是");
  }

  /** 汤姆, 汤姆先生, 李白. */
  Name known_name(String line, int i)
  {
    if (!_dict.starts_name(line.charAt(i)))
      return null;
    for (int end = Math.min(line.length(), i + MAX_LENGTH); end > i + 1; end--)
    {
      String s = line.substring(i, end);
      if (!_dict.contains(s))
        continue;
      JapaneseDictionary.Word w = _dict.find(s);
      if (w == null || w.kind != 'h' || cuts_words(line, i, end))
        return null; // 牛顿定律
      Text name = new Text(w.writing, w.reading, 'n', false);
      boolean polite = w.writing.endsWith("さん"); // 小王
      String title = polite ? null : title(line, end, TITLES);
      if (title == null)
        return new Name(end, (polite && is_me(line, i)) ? name.drop(2) : name, true);
      return new Name(end + title.length(), name.append(TITLES.get(title)), true);
    }
    return null;
  }

  /** 小李 */
  Name nickname(String line, int i)
  {
    if (!is_nickname(line, i) || is_word_before(line, i)
        || (starts_word(line, i + 1) && line.charAt(i + 2) != '家')) // 王家
      return null;
    for (int end = i + 3; end <= Math.min(line.length(), i + 5); end++)
      if (is_word(line, i, end))
        return null; // 小范围
    Text surname = SURNAMES.get(line.substring(i + 1, i + 2));
    return new Name(i + 2, is_me(line, i) ? surname : surname.append("さん"), false);
  }

  static boolean is_nickname(String line, int i)
  {
    return i + 1 < line.length() && "小老".indexOf(line.charAt(i)) != -1
      && JapaneseRules.NICKNAMES.indexOf(line.charAt(i + 1)) != -1;
  }

  /** The longest title that starts at [i]. */
  String title(String line, int i, Map<String, Text> titles)
  {
    for (int end = Math.min(line.length(), i + MAX_TITLE); end > i; end--)
      if (titles.containsKey(line.substring(i, end)))
        return (end == i + 1 && starts_word(line, i)) ? null // 李总是
            : line.substring(i, end);
    return null;
  }

  boolean is_word(String line, int start, int end)
  {
    return start >= 0 && end <= line.length() && (_dict.contains(line.substring(start, end))
        || JapaneseGrammar.BEGINNINGS.containsKey(line.substring(start, end)));
  }

  /** Whether a word of two or three characters starts at [i]. */
  boolean starts_word(String line, int i)
  {
    return is_word(line, i, i + 2) || is_word(line, i, i + 3);
  }

  /** Whether the character at [i] is the end of a word: 语文老师, 这周老师. */
  boolean is_word_before(String line, int i)
  {
    return is_word(line, i - 1, i + 1) || is_word(line, i - 2, i + 1);
  }

  /** Whether the characters of a name belong to other words: 维特 in 思维特点, 罗斯
      in 俄罗斯. */
  boolean cuts_words(String line, int start, int end)
  {
    for (int i = Math.max(0, start - 3); i < start; i++)
      for (int j = end; j <= Math.min(line.length(), end + 1); j++)
        if (is_word(line, i, j))
          return true;
    return end == start + 2 && starts_word(line, end - 1)
      && (is_word_before(line, start) || !starts_word(line, end));
  }
}
