package juloo.keyboard2.pinyin;

import juloo.keyboard2.pinyin.JapaneseGrammar.Text;

/** Numbers written in Chinese and what is counted with them: 三百, 二十分钟,
    下午三点二十, 五月一号, 三天后. What [JapaneseRules] has for one to ten, like
    二人 and 三日, is found first. */
final class JapaneseNumbers
{
  static final String DIGITS = "一二三四五六七八九";
  static final String[] READINGS =
    { "", "いち", "に", "さん", "よん", "ご", "ろく", "なな", "はち", "きゅう" };
  static final int MAX = 100000000;

  /** 二百五十 is 250 and 一百五 is 150. [-1] if it isn't a number. */
  static int parse(String t)
  {
    int thousands = 0; // What is before 万
    int sum = 0;
    int digit = 0; // Its unit isn't known yet
    int last = 10000; // The units get smaller
    boolean zero = false;
    for (int i = 0; i < t.length(); i++)
    {
      char c = t.charAt(i);
      int d = (c == '两') ? 2 : DIGITS.indexOf(c) + 1;
      int unit = (c == '十') ? 10 : (c == '百') ? 100 : (c == '千') ? 1000 : (c == '万') ? 10000 : 0;
      if (d > 0 && digit == 0)
        digit = d;
      else if (c == '零' && i > 0 && digit == 0 && !zero)
        zero = true;
      else if (unit == 10000 && thousands == 0 && sum + digit > 0)
      {
        thousands = sum + digit;
        sum = 0;
        digit = 0;
        last = unit;
        zero = false;
      }
      else if (unit > 0 && unit < last && (digit > 0 || (unit == 10 && !zero)))
      {
        sum += Math.max(1, digit) * unit;
        digit = 0;
        last = unit;
        zero = false;
      }
      else
        return -1;
    }
    if (zero && digit == 0)
      return -1;
    if (digit > 0 && !zero && last > 10 && sum + thousands > 0) // 一万二
      digit *= last / 10;
    int n = thousands * 10000 + sum + digit;
    return (n > 0 && n < MAX) ? n : -1;
  }

  /** 百五十, 一万二千 */
  static Text number(int n)
  {
    int m = n / 10000;
    boolean one = m / 1000 == 1; // 一千万
    return new Text((m == 0) ? below_10000(n, false)
        : (one ? "一" : "") + below_10000(m, false) + "万" + below_10000(n % 10000, false),
        reading(n), 'n', false);
  }

  static String reading(int n)
  {
    int m = n / 10000;
    return (m == 0) ? below_10000(n, true)
      : (m / 1000 == 1 ? "いっ" : "") + below_10000(m, true) + "まん" + below_10000(n % 10000, true);
  }

  static String below_10000(int n, boolean reading)
  {
    StringBuilder b = new StringBuilder();
    int unit = 1000;
    for (int i = 0; i < 4; i++, unit /= 10)
    {
      int d = n / unit % 10;
      if (d == 0)
        continue;
      if (!reading)
        b.append((d == 1 && unit > 1) ? "" : DIGITS.substring(d - 1, d)).append("千百十 ".charAt(i));
      else if (unit == 1)
        b.append(READINGS[d]);
      else if (unit == 10)
        b.append(d == 1 ? "" : READINGS[d]).append("じゅう");
      else if (unit == 100)
        b.append(d == 1 ? "ひゃく" : d == 3 ? "さんびゃく" : d == 6 ? "ろっぴゃく"
            : d == 8 ? "はっぴゃく" : READINGS[d] + "ひゃく");
      else
        b.append(d == 1 ? "せん" : d == 3 ? "さんぜん" : d == 8 ? "はっせん" : READINGS[d] + "せん");
    }
    return b.toString().trim();
  }

  /** [readings] are from one to ten, [hundred] comes after ひゃ and [thousand]
      after せん and まん. */
  static Text with_unit(int n, String unit, String readings, String hundred, String thousand)
  {
    String[] r = readings.split(" ");
    String reading;
    if (n % 10 > 0)
      reading = reading(n - n % 10) + r[n % 10 - 1];
    else if (n % 100 > 0)
      reading = reading(n - n % 100) + (n / 10 % 10 == 1 ? "" : READINGS[n / 10 % 10]) + r[9];
    else if (n % 1000 > 0)
      reading = reading(n).substring(0, reading(n).length() - 1) + hundred;
    else
      reading = reading(n) + thousand;
    return new Text(number(n).writing + unit, reading, 'n', false);
  }

  /** 二十分钟, 三百块, 三十岁, 百分之五十 */
  static Text amount(String t)
  {
    if (t.startsWith("百分之"))
    {
      int n = parse(t.substring(3));
      return (n == -1) ? null : number(n).append("パーセント");
    }
    for (int i = t.length() - 1; i > 0 && i >= t.length() - 3; i--)
    {
      int n = parse(t.substring(0, i));
      if (n == -1)
        continue;
      String unit = " " + t.substring(i) + " ";
      if (n == 20 && unit.equals(" 岁 "))
        return new Text("二十歳", "はたち", 'n', false);
      if (n == 20 && unit.equals(" 天 "))
        return new Text("二十日間", "はつかかん", 'n', false);
      for (int j = 0; j < JapaneseRules.LARGE_UNITS.length; j += 5)
        if (JapaneseRules.LARGE_UNITS[j].contains(unit)
            && (n > 10 || JapaneseRules.LARGE_UNITS[j].startsWith("  "))) // Not in UNITS
          return with_unit(n, JapaneseRules.LARGE_UNITS[j + 1], JapaneseRules.LARGE_UNITS[j + 2],
              JapaneseRules.LARGE_UNITS[j + 3], JapaneseRules.LARGE_UNITS[j + 4]);
      return null;
    }
    return null;
  }

  /** 三百, 二十楼, 十号线, 第三天: what is used like a noun. */
  static Text noun(String t)
  {
    int n = parse(t);
    if (n > 10)
      return number(n);
    boolean first = t.startsWith("第");
    for (int i = 0; i < JapaneseRules.ORDER.length; i += 3)
    {
      String unit = JapaneseRules.ORDER[i];
      if (!t.endsWith(unit) || first == (unit.equals("楼") || unit.equals("号线")))
        continue;
      n = parse(t.substring(first ? 1 : 0, t.length() - unit.length()));
      return (n < 1 || n > 99) ? null
        : with_unit(n, JapaneseRules.ORDER[i + 1], JapaneseRules.ORDER[i + 2], "", "");
    }
    return null;
  }

  /** [counter] is the writing and the readings from one to ten, for more than
      ten: 十五人, 二十冊. */
  static Text counted(int n, String[] counter)
  {
    String unit = counter[0].equals("つ") ? "個" : counter[0];
    for (int i = 0; i < JapaneseRules.LARGE_UNITS.length; i += 5)
      if (JapaneseRules.LARGE_UNITS[i + 1].equals(unit))
        return with_unit(n, unit, JapaneseRules.LARGE_UNITS[i + 2],
            JapaneseRules.LARGE_UNITS[i + 3], JapaneseRules.LARGE_UNITS[i + 4]);
    return (n > 99) ? null : with_unit(n, unit, counter[1], "", "");
  }

  /** 三点, 下午三点二十, 晚上八点半: 午後三時二十分. */
  static Text clock(String t)
  {
    int i = t.indexOf('点');
    if (i < 1)
      return null;
    Text day = null;
    for (int j = 0; j < JapaneseRules.DAY_PARTS.length; j += 2)
      for (String s : JapaneseGrammar.names(JapaneseRules.DAY_PARTS[j]))
        if (day == null && t.startsWith(s))
        {
          day = JapaneseGrammar.text(JapaneseRules.DAY_PARTS[j + 1], 'n');
          t = t.substring(s.length());
          i -= s.length();
        }
    int hour = (i < 1) ? -1 : parse(t.substring(0, i));
    if (hour < 1 || hour > 24 || t.startsWith("二点"))
      return null;
    String minutes = t.substring(i + 1);
    Text about = null; // 三点左右
    for (String s : new String[]{ "左右", "多", "钟", "整" })
      if (minutes.endsWith(s))
      {
        minutes = minutes.substring(0, minutes.length() - s.length());
        about = s.equals("左右") ? new Text("ごろ", "ごろ", 'n', false)
          : s.equals("多") ? new Text("過ぎ", "すぎ", 'n', false) : about;
      }
    Text r = with_unit(hour, "時", "いちじ にじ さんじ よじ ごじ ろくじ しちじ はちじ くじ じゅうじ", "", "");
    if (minutes.equals("半"))
      r = r.append(JapaneseGrammar.text("半[はん]", 'n'));
    else if (minutes.length() > 0)
    {
      boolean unit = minutes.endsWith("分");
      String s = unit ? minutes.substring(0, minutes.length() - 1) : minutes;
      boolean zero = s.startsWith("零"); // 三点零五
      int m = s.equals("一刻") ? 15 : s.equals("三刻") ? 45 : parse(zero ? s.substring(1) : s);
      if (m < 1 || m > 59 || (m < 10 && !unit && !zero))
        return null;
      r = r.append(amount_of_minutes(m));
    }
    r = (day == null) ? r : day.append(r);
    return ((about == null) ? r : r.append(about)).with_kind('n');
  }

  static Text amount_of_minutes(int n)
  {
    String[] u = JapaneseRules.LARGE_UNITS;
    return with_unit(n, u[1], u[2], u[3], u[4]);
  }

  /** 五月一号: 五月一日, 十一月, 二十号. */
  static Text date(String t)
  {
    int i = t.indexOf('月');
    int month = (i < 1) ? -1 : parse(t.substring(0, i));
    if (i != -1 && (month < 1 || month > 12))
      return null;
    Text m = (i == -1) ? null : with_unit(month, "月",
        "いちがつ にがつ さんがつ しがつ ごがつ ろくがつ しちがつ はちがつ くがつ じゅうがつ", "", "");
    String day = t.substring(i + 1);
    if (day.length() == 0)
      return m;
    boolean is_day = day.endsWith("号") || (day.endsWith("日") && m != null);
    int d = is_day ? parse(day.substring(0, day.length() - 1)) : -1;
    if (d < 1 || d > 31)
      return null;
    String[] first = JapaneseRules.DAYS.split(" ");
    String r = (d <= 10) ? first[d - 1] : (d == 20) ? "はつか"
      : with_unit(d, "日", JapaneseRules.DAYS_AFTER_TEN, "", "").reading;
    Text date = new Text(number(d).writing + "日", r, 'n', false);
    return (m == null) ? date : m.append(date);
  }

  /** 三号 alone may be a size or the number of a room. */
  static boolean is_day(String t) { return t.endsWith("号") && t.indexOf('月') == -1; }

  /** 三天后, 十分钟后, 两年前: 三日後. */
  static Text later(String t)
  {
    for (String s : new String[]{ "之后", "以后", "后", "之前", "以前", "前" })
    {
      if (!t.endsWith(s))
        continue;
      String time = t.substring(0, t.length() - s.length());
      boolean after = s.endsWith("后");
      Text when = JapaneseGrammar.text(after ? "後[ご]" : "前[まえ]", 'n');
      for (int i = 0; i < JapaneseRules.SOME_TIME.length; i += 3)
        if (JapaneseRules.SOME_TIME[i].contains(" " + time + " "))
          return new Text(JapaneseRules.SOME_TIME[i + 1], JapaneseRules.SOME_TIME[i + 2], 'n',
              false).append(when);
      Text a = JapaneseGrammar.amount(time);
      if (a == null || a.asks || a.writing.startsWith("長")
          || "分間年月日秒".indexOf(a.writing.charAt(a.writing.length() - 1)) == -1)
        return null;
      if (a.writing.endsWith("日間")) // 三日後
        a = a.drop(1, 2);
      return a.append(when);
    }
    return null;
  }

  /** A time before the rest of a sentence, in the same form as
      [JapaneseGrammar.BEGINNINGS]: 午後三時に, 五月一日. */
  static Text beginning(String t)
  {
    int n = t.length();
    if (n < 2)
      return null;
    char end = t.charAt(n - 1);
    Text r = (end == '后' || end == '前') ? later(t) : clock(t);
    if (r != null)
      return r.append("に").with_kind('x');
    r = (end == '月' || end == '号' || end == '日') ? date(t) : null;
    return (r == null) ? null : r.with_kind('t');
  }
}
