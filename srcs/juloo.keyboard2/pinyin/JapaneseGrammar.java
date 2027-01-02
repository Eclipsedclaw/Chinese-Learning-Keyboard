package juloo.keyboard2.pinyin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Translates short lines, like 我想吃拉面 or 你几点下班, with simple rules. The
    words come from [JapaneseDictionary] and everything around them must match
    the tables of [JapaneseRules]. There is no translation if a part of the line
    is not understood: showing nothing is better than showing something wrong. */
final class JapaneseGrammar
{
  static final int MAX_LENGTH = 20;

  /** The class of a word tells how it is conjugated: '1', '5', 's', 'k' are
      verbs that end like 食べる, 行く, する and 来る; 'z' is a noun that becomes a
      verb with する, 'y' too but it's only used as a verb in Chinese; 'i' and 'a'
      are adjectives like 寒い and 静か; 'n' is a noun, 'l' too but it is a place;
      'p' is a complete sentence. Sentences made by the rules are 'v' when
      someone does something, 'w' when it can or must be done, 'd' when they end
      with です and 'e' when they tell that something exists. What is before a
      sentence has other kinds, see [BEGINNINGS]. */
  static final class Text
  {
    final String writing;
    final String reading;
    final char kind;
    /** Contains a word like 何: the sentence ends with か. */
    final boolean asks;

    Text(String w, String r, char k, boolean a)
    {
      writing = w;
      reading = r;
      kind = k;
      asks = a;
    }

    Text append(Text t)
    {
      return new Text(writing + t.writing, reading_before(t.writing) + t.reading, t.kind,
          asks || t.asks);
    }

    /** Append kana. */
    Text append(String kana)
    {
      return new Text(writing + kana, reading_before(kana) + kana, kind, asks);
    }

    /** 何 is read なん in 何ですか and 何の but not in 何を. */
    String reading_before(String next)
    {
      return (writing.endsWith("何") && reading.endsWith("なに") && next.length() > 0
          && "でだのとな".indexOf(next.charAt(0)) != -1)
        ? reading.substring(0, reading.length() - 1) + "ん" : reading;
    }

    /** Without the last [n] characters, which must be kana. */
    Text drop(int n)
    {
      return new Text(writing.substring(0, writing.length() - n),
          reading.substring(0, reading.length() - n), kind, asks);
    }

    Text drop(int w, int r)
    {
      return new Text(writing.substring(0, writing.length() - w),
          reading.substring(0, reading.length() - r), kind, asks);
    }

    Text with_kind(char k) { return new Text(writing, reading, k, asks); }
    Text asking() { return with_asks(true); }
    Text with_asks(boolean a) { return new Text(writing, reading, kind, a); }
    boolean is(String kinds) { return kinds.indexOf(kind) != -1; }
  }

  static final String VERB_KINDS = "15sk";

  /** See [names]. */
  private static final Map<String, String[]> NAMES = new ConcurrentHashMap<String, String[]>();
  static final java.util.regex.Pattern SOMETHING = java.util.regex.Pattern.compile("一?[点些]什么");
  /** The most precise patterns are first. */
  static final Pattern[] PATTERNS = patterns();
  /** The same for each first character, which most of the patterns have. 0 is for
      the other characters. */
  static final Map<Character, Pattern[]> PATTERNS_BY_START = patterns_by_start();

  /** What can be at the beginning of a sentence. The kind is 'm' for the person
      who talks, 'y' for the person who is listening, 's' for other subjects, 't'
      for times, 'x' for adverbs. */
  static final Map<String, Text> BEGINNINGS = new HashMap<String, Text>();
  static final int MAX_BEGINNING = 8;
  static
  {
    add(BEGINNINGS, JapaneseRules.SPEAKERS, 'm');
    add(BEGINNINGS, JapaneseRules.LISTENERS, 'y');
    add(BEGINNINGS, JapaneseRules.SUBJECTS, 's');
    add(BEGINNINGS, JapaneseRules.TIMES, 't');
    add(BEGINNINGS, JapaneseRules.ADVERBS, 'x');
    add_asking(BEGINNINGS, JapaneseRules.QUESTIONS, 'x');
    BEGINNINGS.put("谁", BEGINNINGS.get("谁").asking());
    String[] days = { "一", "月[げつ]", "二", "火[か]", "三", "水[すい]",
      "四", "木[もく]", "五", "金[きん]", "六", "土[ど]", "日", "日[にち]",
      "天", "日[にち]" };
    for (int i = 0; i < days.length; i += 2)
      for (String week : new String[]{ "周", "星期", "礼拜" })
      {
        String day = days[i + 1] + "曜日[ようび]";
        BEGINNINGS.put(week + days[i], text(day, 't'));
        BEGINNINGS.put("这" + week + days[i], text("今週[こんしゅう]の" + day, 't'));
        BEGINNINGS.put("下" + week + days[i], text("来週[らいしゅう]の" + day, 't'));
        BEGINNINGS.put("上" + week + days[i], text("先週[せんしゅう]の" + day, 't'));
      }
    String[] hours = { "一", "一時[いちじ]", "两", "二時[にじ]", "三", "三時[さんじ]",
      "四", "四時[よじ]", "五", "五時[ごじ]", "六", "六時[ろくじ]", "七", "七時[しちじ]",
      "八", "八時[はちじ]", "九", "九時[くじ]", "十", "十時[じゅうじ]",
      "十一", "十一時[じゅういちじ]", "十二", "十二時[じゅうにじ]" };
    for (int i = 0; i < hours.length; i += 2)
    {
      BEGINNINGS.put(hours[i] + "点", text(hours[i + 1] + "に", 'x'));
      BEGINNINGS.put(hours[i] + "点半", text(hours[i + 1] + "半[はん]に", 'x'));
    }
  }

  static final Map<String, Text> OBJECT_VERBS = verbs(JapaneseRules.OBJECT_VERBS);
  /** The keys are a verb and an object. */
  static final Map<String, Text> OBJECT_VERBS_WITH = with_objects(JapaneseRules.OBJECT_VERBS_WITH);
  static final Map<String, Text> GIVEN = verbs(JapaneseRules.GIVEN);
  static final Map<String, Text> GIVEN_WITH = with_objects(JapaneseRules.GIVEN_WITH);
  static final Map<String, Text> VERBS_IN_SENTENCES = verbs(JapaneseRules.VERBS_IN_SENTENCES);
  static final Map<String, Text> ADJECTIVES_IN_SENTENCES =
    verbs(JapaneseRules.ADJECTIVES_IN_SENTENCES);
  static final Map<String, Text> CONDITIONS = verbs(JapaneseRules.CONDITIONS);
  static final Map<String, Text> STARTING = new HashMap<String, Text>();
  static final Map<String, Text> NOUNS_IN_SENTENCES = new HashMap<String, Text>();
  static final Map<String, Text> FAMILY = new HashMap<String, Text>();
  static final Map<String, Text> OTHER_FAMILY = new HashMap<String, Text>();
  static final Map<String, Text> PLACES = new HashMap<String, Text>();
  static final Map<String, Text> COLORS = new HashMap<String, Text>();
  static final Map<String, Text> GREETINGS = new HashMap<String, Text>();
  static final Map<String, Text> BEING_THERE = new HashMap<String, Text>();
  static
  {
    add(STARTING, JapaneseRules.STARTING, 'd');
    add(NOUNS_IN_SENTENCES, JapaneseRules.NOUNS_IN_SENTENCES, 'n');
    add_asking(NOUNS_IN_SENTENCES, JapaneseRules.QUESTION_NOUNS, 'n');
    add(FAMILY, JapaneseRules.FAMILY, 'n');
    add(OTHER_FAMILY, JapaneseRules.OTHER_FAMILY, 'n');
    add(PLACES, JapaneseRules.PLACES, 'n');
    add(COLORS, JapaneseRules.COLORS, 'i');
    add(GREETINGS, JapaneseRules.GREETINGS, 'p');
    add(BEING_THERE, JapaneseRules.BEING_THERE, 'd');
  }

  /** In [BEGINNINGS], or a time like 下午三点. */
  static Text beginning(String t)
  {
    Text r = BEGINNINGS.get(t);
    r = (r == null) ? JapaneseNumbers.beginning(t) : r;
    return (r == null && t.endsWith("前")) ? until(t) : r;
  }

  /** 三点前, 周五之前 */
  static Text until(String t)
  {
    String s = t.endsWith("以前") ? "" : without_end(without_end(t, "前"), "之");
    Text when = (s.length() < 2) ? null : beginning(s);
    if (when == null || when.asks || !(when.kind == 't' || is_clock(when)))
      return null;
    return (is_clock(when) ? when.drop(1) : when).append("までに").with_kind('x');
  }

  static boolean is_beginning(String t) { return beginning(t) != null; }

  /** 八時に, 三日後に */
  static boolean is_clock(Text t)
  {
    if (t.kind != 'x')
      return false;
    for (String s : new String[]{ "時に", "半に", "分に", "ごろに", "過ぎに", "後に", "前に" })
      if (t.writing.endsWith(s))
        for (int i = 0; i < t.writing.length(); i++)
          if ("一二三四五六七八九十百千半数".indexOf(t.writing.charAt(i)) != -1)
            return true;
    return false;
  }

  final JapaneseDictionary _dict;
  final JapaneseNames _names;
  final JapaneseMessages _messages = new JapaneseMessages(this);
  final JapaneseChanges _changes = new JapaneseChanges(this, _messages);
  final JapaneseReports _reports = new JapaneseReports(this, _changes);
  final JapanesePlans _plans = new JapanesePlans(this, _messages, _reports);
  final JapaneseRequests _requests = new JapaneseRequests(this, _messages, _reports);
  final JapaneseActions _actions = new JapaneseActions(this, _messages, _plans);
  final JapaneseDaily _daily = new JapaneseDaily(this, _messages, _actions);
  final JapaneseTerse _terse = new JapaneseTerse(this, _messages);
  /** What was removed from the end of the line, 吗 is first if it is there. */
  String _end = "";
  boolean _question = false;
  /** Contains a word like 昨天. */
  boolean _past = false;
  /** 什么都, 几点都: whatever it is. */
  boolean _any = false;
  /** The subject is a person. */
  boolean _person = false;
  /** It starts with 有人. */
  boolean _someone = false;
  /** The main part of the sentence is about someone else than the clause. */
  boolean _other = false;
  String _line = "";
  /** In Chinese, when it is before the verb: 作业写完了. */
  String _object = "";

  JapaneseGrammar(JapaneseDictionary dict)
  {
    _dict = dict;
    _names = new JapaneseNames(dict);
  }

  /** Returns [null] if the line is not understood. */
  Text translate(String line)
  {
    if (line.length() < 2 || line.length() > MAX_LENGTH)
      return null;
    JapaneseNames.Line names = _names.find(line);
    Text r = (names == null) ? null : with_names(names.text);
    if (r != null)
      return names.put_back(r);
    return (names == null || !names.known) ? translate_line(line) : null;
  }

  /** In [t], there is a character in place of each name. */
  Text with_names(String t)
  {
    if (t.length() == 1)
      return noun(t);
    Text r = called(t, true);
    if (r == null && t.startsWith("请问", 1))
      r = called(t, false); // 王老师请问您在吗
    if (r == null)
      r = translate_line(t);
    return (r == null) ? called(t, false) : r;
  }

  /** 王老师您好, 谢谢汤姆, 汤姆你在哪: said to the person whose name is first or last. */
  Text called(String t, boolean greeting)
  {
    int last = t.length() - 1;
    if (t.charAt(0) == '祝' && last > 1 && JapaneseNames.is_name(t.charAt(1)))
      return greeting ? called(t.substring(1), true) : null; // 祝王老师生日快乐
    boolean first = JapaneseNames.is_name(t.charAt(0));
    if (!first && !JapaneseNames.is_name(t.charAt(last)))
      return null;
    String said = first ? t.substring(1) : t.substring(0, last);
    if (greeting && ((!first && said.length() == 1)
          || (first && JapaneseRules.REPLIES_TO_NAME.contains(" " + said + " "))))
      return null;
    Text r = greeting ? greeting(said) : said_to(said, first);
    Text name = noun(first ? t.substring(0, 1) : t.substring(last));
    return (r == null) ? null : first ? name.append("、").append(r).with_kind('p')
        : r.append("、").append(name).with_kind('p');
  }

  Text greeting(String said)
  {
    Text r = GREETINGS.get(said);
    if (r != null)
      return r;
    r = lookup(said);
    if (r == null && said.length() > 1
        && JapaneseRules.PARTICLES.indexOf(said.charAt(said.length() - 1)) != -1)
      return greeting(said.substring(0, said.length() - 1)); // 你好啊
    if (r != null)
      for (String s : JapaneseRules.GREETED)
        if (r.writing.startsWith(s))
          return r;
    return null;
  }

  /** What is not understood with the name in it: 汤姆你在哪 but not 汤姆我认识. */
  Text said_to(String said, boolean first)
  {
    Text r = (said.length() < 2) ? null : translate_line(said);
    if (r == null)
      return null;
    for (String s : new String[]{ "ください", "ましょう", "ましょうか", "もらえますか" })
      if (r.writing.endsWith(s))
        return r;
    return (first ? "我你您请别快咱".indexOf(said.charAt(0)) != -1
        : is_line(lookup(said)) && "你您吧吗呢啊见安好".indexOf(said.charAt(said.length() - 1)) != -1)
      ? r : null;
  }

  Text translate_line(String line)
  {
    int n = line.length();
    if (n < 2)
      return null;
    // 我爱你宝贝, 宝贝我爱你
    for (String s : JapaneseRules.CALLED)
      if (n > s.length() + 1)
      {
        String said = line;
        if (line.endsWith(s) && "你了安吧好见呢吗啊乐".indexOf(line.charAt(n - s.length() - 1)) != -1)
          said = without_end(line, s);
        else if (line.startsWith(s)
            && "我你别快不早晚对谢生再".indexOf(line.charAt(s.length())) != -1)
          said = without_start(line, s);
        if (said == line || lookup(line) != null)
          continue;
        Text known = lookup(said);
        return is_line(known) ? known : translate_line(said);
      }
    // 坐这吧: 坐这里吧
    int here = Math.max(line.lastIndexOf('这'), line.lastIndexOf('那'));
    if (here > 0 && "坐站住停放躺睡蹲待留".indexOf(line.charAt(here - 1)) != -1
        && (here == n - 1 || (here == n - 2 && "吧了吗".indexOf(line.charAt(here + 1)) != -1)))
      line = line.substring(0, here + 1) + "里" + line.substring(here + 1);
    n = line.length();
    while (n > 2 && JapaneseRules.PARTICLES.indexOf(line.charAt(n - 1)) != -1)
      n--;
    _question = n > 2 && line.charAt(n - 1) == '吗';
    if (_question)
      n--;
    _end = line.substring(n);
    line = line.substring(0, n);
    if (n > 3 && n % 2 == 0 && line.endsWith(line.substring(0, n / 2)))
      return translate_line(line.substring(0, n / 2) + _end); // 好冷好冷
    if (!_question && asks_what(line))
    {
      line = SOMETHING.matcher(line).replaceAll("什么"); // 你想吃点什么: 你想吃什么
      n = line.length();
    }
    _line = line;
    _any = is_any(line);
    _someone = line.startsWith("有人");
    _person = n > 1 && !line.startsWith("你们")
      && ("我你他她".indexOf(line.charAt(0)) != -1 || JapaneseNames.is_name(line.charAt(0)));
    _past = false;
    for (String s : JapaneseRules.PAST)
      _past = _past || line.contains(s);
    Text r = (_end.length() == 0 && !_question) ? only_time(line) : null;
    if (r != null)
      return r;
    if (_end.equals("啦") && ends_with_verb(line))
    {
      _end = "";
      r = sentence(line + "了", 0);
      _end = "啦";
    }
    // 这帮, 那来 are not sentences
    if (n == 2 && "这那".indexOf(line.charAt(0)) != -1 && !is_line(lookup(line))
        && !JapaneseNames.is_name(line.charAt(1)))
      return (_end.length() == 0) ? part_of_sentence(line) : null;
    if (_end.length() == 0 && "这那".indexOf(line.charAt(0)) != -1
        && NOUNS_IN_SENTENCES.containsKey(line))
      return NOUNS_IN_SENTENCES.get(line); // 这帮人
    // 这个决定 is not about deciding
    if (_end.length() == 0 && n > 2 && (line.startsWith("这个") || line.startsWith("那个")))
    {
      Text what = lookup(line.substring(2));
      if (what != null && what.is("15skzy"))
      {
        what = noun(line.substring(2));
        return (what == null) ? null
          : text(line.charAt(0) == '这' ? "この" : "その", 'x').append(what);
      }
    }
    // A film is not beautiful but interesting
    if (line.contains("好看"))
      for (String s : JapaneseRules.STORIES)
        if (line.contains(s))
          line = line.replace("好看", "有趣");
    // 我的手机呢: where is it or what about it
    String what = (r != null) ? "" : _end.startsWith("呢") ? line
        : (n == 2 && line.charAt(1) == '呢') ? line.substring(0, 1) : "";
    // 那警察呢 but not 那个人呢
    if (what.length() > (JapaneseNames.is_name(without_start(what, "那")) ? 1 : 2)
        && what.charAt(0) == '那'
        && JapaneseRules.COUNTED_WITH_NA.indexOf(what.charAt(1)) == -1
        && (JapaneseNames.is_name(what.substring(1))
          || (lookup(what.substring(1)) != null && lookup(what.substring(1)).is("nlz "))))
    {
      Text next = noun(what.substring(1));
      if (next != null && !next.asks)
        return text("じゃあ、", 'x').append(next).append("は？").with_kind('p');
    }
    Text alone = noun(what);
    if (alone != null && !alone.asks
        && (is_person(what) || NOUNS_IN_SENTENCES.containsKey(what) || lookup(what) == null
          || lookup(what).is("nl"))
        && !is_line(lookup(what + "呢")))
      return alone.append("は？").with_kind('p');
    // 自己看 is said to someone
    if (r == null && line.startsWith("自己") && n > 2 && n < 5 && !_question
        && "的了过".indexOf(line.charAt(n - 1)) == -1)
      r = sentence(line, LISTENER);
    // 要小心啊
    if (r == null && line.startsWith("要") && !_question && !line.endsWith("了")
        && !is_line(lookup(line)) && !is_line(lookup(line + _end)))
    {
      Text v = verb(line.substring(1));
      if (v != null && !v.asks && (is_advice(line.substring(1))
            || (_end.length() > 0 && ends_with(v, JapaneseRules.MUST_DO))))
        return conjugate(v, 't').append("くださいね").with_kind('v');
    }
    // 主要威胁 is a noun although 威胁 is also a verb
    if (r == null && line.startsWith("主要") && _end.length() == 0 && lookup(line) == null)
    {
      Text main = lookup(line.substring(2));
      if (main != null && main.is("nlz"))
        return text("主[おも]な", 'x').append(noun(line.substring(2)));
    }
    if (r == null)
      r = sentence(line, 0);
    // 好的没问题
    for (int i = Math.min(4, n - 2); i > 0 && r == null; i--)
      if (JapaneseRules.REPLIES.contains(" " + line.substring(0, i) + " "))
      {
        Text reply = lookup(line.substring(0, i));
        r = is_line(reply) ? sentence(line.substring(i), 0) : null;
        if (r != null && reply.writing.startsWith("ありがとう") && "你您".indexOf(line.charAt(i)) != -1
            && !r.writing.endsWith("ください"))
          r = null; // 谢谢你借给我钱
        if (r != null && reply.writing.startsWith("ありがとう") && is_line(r)
            && (r.writing.endsWith("てください") || r.writing.endsWith("でください")))
          r = r.drop(4).append("くれてありがとうございます"); // 谢谢你通知我
        else if (r != null)
          r = reply.append("、").append(r);
      }
    if (r == null)
    {
      String end = _end;
      Text noun = (end.length() == 0) ? part_of_sentence(line) : null;
      Text parts = (noun != null) ? null : _reports.parts(line + (_question ? "吗" : "") + end);
      if (parts == null && noun == null)
        parts = _actions.called(line + (_question ? "吗" : "") + end);
      if (parts != null || end.length() == 0)
        return (parts != null) ? parts : noun;
    }
    if (r != null && starts_with_particle(r.writing))
      return null; // 不在于
    // 多久去一次, 我要迟到几分钟
    if (r != null && ((line.contains("多久") && (line.contains("一次") || line.contains("一遍")))
          || (!_question && line.contains("我") && line.indexOf('几') > 0 && !r.writing.contains("もう数")
              && line.charAt(line.indexOf('几') - 1) != '好'
            && starts_with_amount(line.substring(line.indexOf('几'))) > 0)))
      return null;
    if (r == null
        || (r.asks
          && (_question || r.writing.endsWith("ません") || r.writing.endsWith("ませんでした"))
          && !r.writing.contains("いつ") && !r.writing.contains("どうして")))
      return null; // 不知道什么, 你想吃什么吗
    if (_someone && r.writing.contains("もらえます"))
      return null;
    // 我没吃东西: 何も食べませんでした
    if (line.contains("东西") && r.writing.contains("何か"))
      for (String s : new String[]{ "ません", "ませんでした", "ないでください", "ないです",
            "なくてもいいです", "ないほうがいいです" })
        if (r.writing.endsWith(s))
          r = new Text(r.writing.replace("何か", "何も"), r.reading.replace("なにか", "なにも"),
              r.kind,
              r.asks);
    // 有几个人: 何人いますか
    r = new Text(r.writing.replace("何人が", "何人").replace("いくつが", "いくつ"),
        r.reading.replace("なんにんが", "なんにん").replace("いくつが", "いくつ"), r.kind, r.asks);
    // 里面有东西
    if (line.endsWith("有东西") && r.writing.endsWith("物があります"))
      r = new Text(r.writing.replace("物があります", "何かあります"),
          r.reading.replace("ものがあります", "なにかあります"), 'e', r.asks);
    if (r.writing.endsWith("がどうしたんですか")) // 你手怎么了
      r = r.drop(9).append("、どうしたんですか");
    if (r.writing.endsWith("なことができません")) // 我不能这样做
      r = r.drop(6).append("はできません");
    // 告诉我什么, 但是我想, 我他妈的在干什么, 我们还
    if ((r.asks && r.writing.endsWith("ください") && r.writing.indexOf("か教えて") == -1)
        || r.writing.startsWith("と思") || r.writing.contains("、と思")
        || (line.contains("他妈") && !line.contains("他妈妈"))
        || (line.endsWith("还") && !contains(line.substring(line.length() - 2)))
        || line.endsWith("好像") || line.endsWith("似乎") || line.contains("什么鬼") || line.contains("最近一次")
        || (n == 2 && line.charAt(1) == '像' && is_person(line.substring(0, 1))) // 我像
        || line.endsWith("我有东西"))
      return null;
    // 要喝点什么
    if (!_question && !r.asks && line.contains("点什么") && r.writing.endsWith("ます")
        && line.indexOf('我') == -1)
      return r.append("か");
    if (!_question && !r.asks)
      return to_listener(line, r);
    if (r.writing.endsWith("か") || r.writing.endsWith("ください")
        || r.writing.endsWith("でしょう"))
      return r;
    while (r.writing.endsWith("ね") || r.writing.endsWith("よ"))
      r = r.drop(1); // 好辣吗
    for (String s : JapaneseRules.POLITE)
      if (r.writing.endsWith(s))
        return r.append("か");
    return null;
  }

  /** Something is missing before it: 就显得. */
  static boolean starts_with_particle(String writing)
  {
    for (String s : new String[]{ "にあり", "にあっ", "に見え", "と呼ば", "しかな", "をし", "にし", "まま", "またと", "主にに" })
      if (writing.startsWith(s))
        return true;
    return false;
  }

  /** Whether 点什么 or 些什么 at the end of a line asks what. It can also mean
      something. */
  static boolean asks_what(String t)
  {
    int n = t.length() - (t.endsWith("好") ? 4 : 3); // 吃点什么好
    if (n < 1 || !(t.startsWith("点什么", n) || t.startsWith("些什么", n)))
      return false;
    for (String s : JapaneseRules.SOMETHING)
      if (t.contains(s))
        return false;
    String said = t.substring(0, n);
    for (String s : new String[]{ "你们", "你", "您" })
      if (said.startsWith(s))
        said = said.substring(s.length());
    // 点 is a verb in 你想点什么
    if (t.charAt(n) == '点' && (said.length() == 0
          || "想要能会在".indexOf(said.charAt(said.length() - 1)) != -1))
      return false;
    return !JapaneseRules.TOLD_TO_DO.contains(" " + said + " ");
  }

  static boolean is_any(String t)
  {
    for (String s : new String[]{ "什么", "谁", "哪", "几", "怎么", "多少", "多久" })
      for (int i = t.indexOf(s), j = i; i != -1 && j < t.length() && j < i + s.length() + 4; j++)
        if (t.charAt(j) == '都' || t.charAt(j) == '也')
          return true;
    return false;
  }

  /** A verb, maybe after a subject or an adverb. */
  boolean ends_with_verb(String t)
  {
    for (int i = 0; i < t.length() && i <= MAX_BEGINNING; i++)
      if ((i == 0 || is_beginning(t.substring(0, i))) && verb(t.substring(i)) != null)
        return true;
    return false;
  }

  /** 我的手机, 今天下午 */
  Text part_of_sentence(String t)
  {
    Text[] count = counted(t, true);
    if (count == null && amount(t) != null)
      return amount(t).asks ? null : amount(t);
    if (count != null)
    {
      if (count[1].asks)
        return null;
      if (t.endsWith("个人"))
        return count[1];
      if (t.charAt(0) == '一' && t.charAt(1) == '个' && t.indexOf('的') != -1)
        return count[0]; // 一个安全的地方
      // コーヒー二杯 is how it is ordered
      return ("杯碗瓶份块".indexOf(t.charAt(1)) != -1) ? count[0].append(count[1])
        : count[1].append("の").append(count[0]);
    }
    Text r = JapaneseNumbers.is_day(t) ? null : beginning(t);
    if (r == null || r.writing.length() == 0 || r.writing.endsWith("、"))
      r = noun(t);
    else if (is_clock(r))
      r = r.drop(1); // 七点
    if (r != null && t.endsWith("里") && !NOUNS_IN_SENTENCES.containsKey(t)
        && !r.writing.endsWith("中"))
      r = r.append(text("の中[なか]", 'n')); // 山里
    return (r == null || r.asks) ? null : r;
  }

  /** 下午三点, 五月一号, 明天八点, 八点到九点: nothing is said about it. */
  Text only_time(String t)
  {
    Text r = contains(t) ? null : amount(t);
    if (r != null && !r.asks)
      return r; // 一百二十块
    r = (contains(t) || JapaneseNumbers.is_day(t)) ? null : beginning(t);
    return (r == null) ? with_numbers(t) : is_clock(r) ? r.drop(1) : is_date(r) ? r : null;
  }

  /** 明天八点, 一天三次, 八点到九点 */
  static Text with_numbers(String t)
  {
    if (t.startsWith("现在"))
      return null;
    if (t.charAt(0) == '从' && t.indexOf('到') > 2)
      t = t.substring(1);
    for (int i = t.length() - 2; i > 1; i--)
    {
      Text a = beginning(t.substring(0, i));
      Text b = beginning(t.substring(i));
      if (a != null && b != null && a.kind == 't' && !a.asks && (is_clock(b) || is_date(b)))
        return is_clock(b) ? before_hour(a).append(b.drop(1)) : a.append("の").append(b);
      Text length = (b == null) ? amount(t.substring(0, i)) : null;
      Text times = (length == null || length.asks) ? null : amount(t.substring(i));
      if (times != null && !times.asks && t.charAt(0) == '一' && times.writing.endsWith("回")
          && !length.writing.endsWith("回"))
        return length.append("に").append(times); // 一天三次
      if (t.charAt(i) != '到' || a == null)
        continue;
      Text until = beginning(t.substring(i + 1));
      if (until != null && (a.kind == 't' || is_clock(a)) && (until.kind == 't' || is_clock(until)))
        return (is_clock(a) ? a.drop(1) : a).append("から")
          .append(is_clock(until) ? until.drop(1) : until).append("まで");
    }
    return null;
  }

  /** 两杯咖啡: コーヒー and 二杯. Returns [null] if it isn't a number before a
      noun. 一 is often not translated: 买一本书. */
  Text[] counted(String t, boolean one)
  {
    for (int i = Math.min(7, t.length() - 2); i > 1 && amount(t) == null; i--) // 十五个学生
      if (JapaneseNumbers.parse(t.substring(0, i)) > 10)
      {
        Text n = noun(t.substring(i + 1));
        String[] c = (n == null || n.asks || is_person(t.substring(i + 1))) ? null
            : counter(t.charAt(i), t.substring(i + 1));
        return (c == null) ? null
          : new Text[]{ n, JapaneseNumbers.counted(JapaneseNumbers.parse(t.substring(0, i)), c) };
      }
    int number = (t.length() < 3) ? -1 : JapaneseRules.NUMBERS.indexOf(t.charAt(0));
    if (number == -1 || (number == 0 && !one && "杯碗瓶张份".indexOf(t.charAt(1)) == -1))
      return null;
    String zh = t.substring(2);
    if (starts_with_amount(t) > 0)
      return null; // 两个小时
    Text n = noun(zh);
    String[] counter = (n == null || n.asks || is_person(zh)) ? null : counter(t.charAt(1), zh);
    if (counter == null)
      return null;
    boolean asks = t.charAt(0) == '几';
    boolean things = counter[0].equals("つ");
    if (things && number == 9)
      return new Text[]{ n, text("十個[じゅっこ]", 'n') };
    String w = asks ? (things ? "いくつ" : "何" + counter[0])
        : "一二三四五六七八九十".charAt(number) + counter[0];
    return new Text[]{ n, new Text(w, split(counter[1], ' ').get(number), 'n', asks) };
  }

  /** 两个小时: 二時間, 三次: 三回 */
  static Text amount(String t)
  {
    if (t.startsWith("零下") && t.endsWith("度"))
    {
      Text below = (t.length() < 4) ? null : amount(t.substring(2));
      return (below == null || below.asks) ? null : text("マイナス", 'n').append(below);
    }
    for (int i = 0; i < JapaneseRules.AMOUNTS.length; i += 2)
      if (JapaneseRules.AMOUNTS[i].contains(" " + t + " "))
        return text(JapaneseRules.AMOUNTS[i + 1], 'n');
    int number = (t.length() < 2) ? -1 : JapaneseRules.NUMBERS.indexOf(t.charAt(0));
    for (int i = 0; i < JapaneseRules.UNITS.length && number != -1; i += 3)
      if (JapaneseRules.UNITS[i].contains(" " + t.substring(1) + " "))
      {
        boolean asks = t.charAt(0) == '几';
        if (t.equals("一天"))
          return text("一日[いちにち]", 'n');
        return new Text((asks ? "何" : "" + "一二三四五六七八九十".charAt(number))
            + JapaneseRules.UNITS[i + 1],
            split(JapaneseRules.UNITS[i + 2], ' ').get(number), 'n', asks);
      }
    return JapaneseNumbers.amount(t);
  }

  /** 每天睡 */
  static boolean starts_with_adverb(String t)
  {
    for (int i = Math.min(MAX_BEGINNING, t.length() - 1); i > 0; i--)
      if (is_beginning(t.substring(0, i)))
        return true;
    return false;
  }

  /** The length of an amount at the beginning: 两次日本. [0] if there is none. */
  static int starts_with_amount(String t)
  {
    for (int i = Math.min(8, t.length()); i > 1; i--)
      if (amount(t.substring(0, i)) != null
          && (i == t.length() || t.charAt(i - 1) != '块')) // 两块蛋糕
        return i;
    return 0;
  }

  /** How things are counted, with the readings from one to ten. */
  static String[] counter(char measure, String zh)
  {
    boolean living = is_living(zh);
    for (int i = 0; i < JapaneseRules.COUNTED.length; i += 3)
    {
      if (JapaneseRules.COUNTED[i].indexOf(measure) == -1)
        continue;
      String what = JapaneseRules.COUNTED[i + 1];
      boolean matches = what.equals("*") ? !living : what.equals("people")
          ? living && !is_animal(zh) : what.equals("animals") ? is_animal(zh) : false;
      if (!matches && what.indexOf(' ') != -1)
        for (String s : split(what, ' '))
          matches = matches || (s.length() > 0 && zh.endsWith(s));
      if (matches)
        for (int j = 0; j < JapaneseRules.COUNTERS.length; j += 2)
          if (JapaneseRules.COUNTED[i + 2].length() == 0)
            return null;
          else if (JapaneseRules.COUNTERS[j].equals(JapaneseRules.COUNTED[i + 2]))
            return new String[]{ JapaneseRules.COUNTERS[j], JapaneseRules.COUNTERS[j + 1] };
    }
    return null;
  }

  /** What was said before the rest of a sentence. */
  static final int TOPIC = 1; // Something followed by は or も
  static final int TIME = 2;
  static final int NOUN = 4; // The subject is a noun
  static final int NOT_YOU = 8; // It's not about the person who is listening
  static final int ASKED = 16; // A word like いつ
  static final int LISTENER = 32; // 你
  static final int SOMEONE = 64; // 他, 谁
  static final int BEGUN = 128; // Anything else, like 其实
  static final int ADVERB = 256; // 经常
  static final int THING = 512; // The subject is a noun but not a living being
  static final int PLACE = 1024; // The subject is a place

  Text sentence(String t, int said)
  {
    if (t.length() == 0)
      return null;
    if (t.equals("不知道") && (said & (SOMEONE | NOUN)) != 0)
      return text("知[し]りません", 'v');
    if (t.equals("还不知道") && (said & (SOMEONE | NOUN)) != 0)
      return text("まだ知[し]りません", 'v');
    // 他就是这样
    if ((said & (SOMEONE | LISTENER)) != 0 && (said & THING) == 0
        && JapaneseRules.LIKE_THIS.contains(" " + t + " "))
      return text("そういう人[ひと]です", 'd');
    if (t.equals("很多") && (said & NOUN) != 0)
      return text("多[おお]いです", 'd');
    Text stated = stated(t, said);
    if (stated != null)
      return stated;
    // 我妈很好, 他好吗
    if ((said & (SOMEONE | NOUN)) != 0 && (said & (THING | PLACE)) == 0 && !_line.contains("人很好")
        && (t.equals("很好") || (_question && t.equals("好"))))
      return text("元気[げんき]です", 'd');
    // 他在吗, 手机还在吗
    Text there = ((said & (SOMEONE | NOUN)) != 0) ? BEING_THERE.get(t) : null;
    if (there != null)
      return ((said & THING) == 0) ? there
        : new Text(there.writing.replace("みんな", "全部").replace("いま", "ありま"),
            there.reading.replace("みんな", "ぜんぶ").replace("いま", "ありま"), 'd', false);
    // 睡了 is about me when it's alone
    Text r = complete_line(t);
    if (r != null && said != 0 && !can_continue(r, t, said))
      r = null;
    if (r != null && (said & (NOT_YOU | LISTENER)) != 0 && (said & (THING | PLACE)) == 0)
      r = about_persons(r, _line.substring(0, Math.max(0, _line.lastIndexOf(t))), t);
    if (r != null && (said & NOT_YOU) != 0
        && (r.writing.endsWith("ください")
            || ((said & TOPIC) != 0 && t.endsWith("了")
              && !(r.writing.startsWith("もう") && r.writing.endsWith("です")))))
    {
      // 我再说一遍
      Text other = t.equals("好多了") ? null : predicate(t, said);
      if (other != null || r.writing.endsWith("ください"))
        return other;
    }
    if (r != null || (t.startsWith("再见") && t.length() > 2))
      return r;
    r = _messages.find(t, said);
    if (r == null)
      r = _changes.find(t, said);
    if (r == null && said == 0)
      r = _plans.thanks(t);
    if (r != null)
      return r;
    if ((t.startsWith("多") || t.startsWith("再多"))
        && (said & (SOMEONE | NOUN | NOT_YOU)) == 0) // 多住几天
    {
      r = _requests.told(t);
      if (r != null)
        return r;
    }
    r = _terse.early(t, said);
    if (r == null)
      r = _actions.early(t, said);
    if (r == null)
      r = _daily.early(t, said);
    if (r != null)
      return r;
    for (String s : JapaneseRules.SAID_WELL)
      if (t.endsWith(s) && is_living(without_end(t, s)))
      {
        Text who = noun(without_end(t, s));
        return (who == null || who.asks) ? null : who.append(text("の言[い]う通[とお]りです", 'd'));
      }
    // 什么事这么好笑
    for (String s : new String[]{ "什么事这么", "什么事那么", "什么这么" })
      if (t.startsWith(s))
      {
        Text a = adjective(t.substring(s.length()));
        return (a == null) ? null : text("何[なに]がそんなに", 'x').append(conjugate(a, 'r'))
          .append("んですか").with_kind('d').asking();
      }
    // These need は: 明天早起
    boolean time = starts_with_time(t);
    if (time)
    {
      r = with_pattern(t, said, "N", null); // 明天天气怎么样
      if (r != null && is_past(t))
        r = past(r);
      if (r == null)
        r = with_beginning(t, said);
      if (r != null)
        return r;
    }
    if (t.charAt(0) == '就' && t.length() > 2 && JapaneseRules.AFTER_JIU.indexOf(t.charAt(1)) != -1)
      return sentence(t.substring(1), said | BEGUN); // 就不去了
    if (t.startsWith("是不是") && t.length() > 4)
    {
      r = sentence(t.substring(3), said);
      if (r == null || r.asks || !is_statement(r) || r.writing.endsWith("か"))
        return null;
      if ("很太特超非".indexOf(t.charAt(3)) != -1 && r.writing.endsWith("です")) // 是不是很好吃
        return r.drop(2).append("でしょう").asking();
      return text("もしかして", 'x').append(r).append("か").asking();
    }
    if (!contains(t) || find(t) != null) // Can be divided
    {
      r = predicate(t, said);
      if (r != null || is_choice(t))
        return r;
    }
    // 这家店 is a subject but 这 can also be alone
    boolean subject_first = t.charAt(0) == '这' || t.charAt(0) == '那' || starts_with_owner(t);
    if (subject_first)
      r = with_subject(t, said);
    if (r == null && !time)
      r = with_beginning(t, said);
    if (r == null && !subject_first)
      r = with_subject(t, said);
    if (r == null)
      r = with_clause(t, said);
    if (r == null)
      r = _requests.find(t, said);
    if (r == null)
      r = _actions.find(t, said);
    if (r == null)
      r = _daily.find(t, said);
    if (r == null)
      r = _terse.find(t, said);
    if (r == null)
      r = _plans.find(t, said);
    return (r == null) ? _reports.find(t, said) : r;
  }

  /** 去不去, 喜不喜欢, 有没有 */
  static boolean is_choice(String t)
  {
    return t.length() >= 3 && t.charAt(0) == t.charAt(2) && "不没".indexOf(t.charAt(1)) != -1;
  }

  /** 他妈妈, 你手机 */
  static boolean starts_with_owner(String t)
  {
    for (int i = 1; i <= 2 && i < t.length(); i++)
      if (is_owner(t.substring(0, i)))
        for (int j = Math.min(i + 3, t.length()); j > i; j--)
        {
          String owned = t.substring(i, j);
          if (FAMILY.containsKey(owned) || JapaneseRules.BELONGINGS.contains(" " + owned + " ")
              || (owned.length() > 1 && !is_person(owned) && is_living(owned)))
            return true;
        }
    return false;
  }

  /** 的 is often left out after them: 我朋友, 汤姆手机. */
  static boolean is_owner(String t)
  {
    return JapaneseRules.OWNERS.contains(" " + t + " ") || JapaneseNames.is_name(t);
  }

  /** Lines that are in the dictionary. */
  Text complete_line(String t)
  {
    Text r = lookup(t + _end);
    if (is_line(r))
      return r;
    if (_question && _end.length() > 1 && is_line(r = lookup(t + "吗")))
      return r;
    if (_end.equals("啦") && is_line(r = lookup(t + "了")))
      return r;
    if (JapaneseRules.NOT_LINES.contains(" " + t + " "))
      return null;
    r = lookup(t);
    if (is_line(r) && (!_question || is_statement(r)))
      return r;
    // 告诉我吧
    if (t.length() > 2 && t.endsWith("吧") && is_line(r = lookup(t.substring(0, t.length() - 1)))
        && r.writing.endsWith("ください"))
      return r;
    return null;
  }

  /** Whether a complete line can come after a subject. */
  boolean can_continue(Text line, String t, int said)
  {
    String w = line.writing;
    // 我还记得 is not a question although 还记得 is
    if ((said & NOT_YOU) != 0 && w.endsWith("か") && !_question && !asks(t))
      return false;
    if ((said & NOUN) != 0 && !is_statement(line))
      return false; // きれいですね
    if ((said & (NOUN | SOMEONE)) != 0 && (t.endsWith("你") || t.endsWith("您"))
        && !w.contains("あなた"))
      return false; // 他喜欢你
    if ((said & ADVERB) != 0 && w.indexOf('、') != -1)
      return false; // 也许我会的
    if (said != 0 && (w.equals("まさか") || t.equals("干什么") || t.equals("做什么")
          || t.equals("干嘛")))
      return false; // 也许不会吧, 周末干什么
    if ((said & (NOUN | SOMEONE | LISTENER)) != 0 && JapaneseRules.ANSWERS.contains(" " + t + " "))
      return false;
    if ((said & (NOUN | SOMEONE)) != 0 && w.replace("には", "").indexOf('は') > 0)
      return false; // It has another topic
    if ((said & (NOUN | SOMEONE)) != 0 && (said & THING) == 0)
      for (String s : new String[]{ "彼が", "彼女が", "私が" })
        if (w.startsWith(s))
          return false; // 警察找到他了
    // 他来晚了 is not: 遅れてすみません
    if ((said & (SOMEONE | LISTENER | NOUN)) != 0)
      for (String s : JapaneseRules.ABOUT_ME)
        if (w.contains(s))
          return false;
    boolean complete = false;
    for (String s : JapaneseRules.LINE_ENDINGS)
      complete = complete || w.endsWith(s);
    if ((said & SOMEONE) == 0 || w.endsWith("ください"))
      return complete;
    int n = w.length();
    while (n > 1 && "かねよ".indexOf(w.charAt(n - 1)) != -1)
      n--;
    w = w.substring(0, n);
    return w.endsWith("です") || w.endsWith("ます") || w.endsWith("ません") || w.endsWith("でした")
        || w.endsWith("ました");
  }

  /** Change a complete line that comes after [who]. 他就在那儿: people are いる,
      not ある. 他们都一样: 都 is about them, not about things. */
  static Text about_persons(Text line, String who, String t)
  {
    Text r = line;
    for (String s : new String[]{ "ここ", "そこ", "あそこ" })
      if (r.writing.equals(s + "です") || r.writing.equals(s + "にあります")
          || r.writing.equals(s + "にありますよ"))
        r = text(s + "にいます", 'p').append(r.writing.endsWith("よ") ? "よ" : "");
    if (r.writing.endsWith("近くです") || r.writing.endsWith("後ろです"))
      r = r.drop(2).append("にいます");
    boolean several = who.endsWith("们");
    for (String s : JapaneseRules.SEVERAL)
      several = several || who.endsWith(s);
    if (!several || t.charAt(0) != '都')
      return r;
    if (r.writing.equals("全部あります"))
      return text("みんな持[も]っています", 'p');
    return new Text(r.writing.replace("全部", "みんな").replace("どれも", "みんな").replace("にありま", "にいま"),
        r.reading.replace("ぜんぶ", "みんな").replace("どれも", "みんな").replace("にありま", "にいま"),
        r.kind, r.asks);
  }

  static boolean asks(String t)
  {
    for (int i = 0; i < t.length(); i++)
      if ("吗什谁哪怎几多啥何吧呢".indexOf(t.charAt(i)) != -1
          || (i > 0 && i < t.length() - 1 && t.charAt(i - 1) == t.charAt(i + 1)
              && "不没".indexOf(t.charAt(i)) != -1))
        return true;
    return false;
  }

  static boolean is_line(Text t) { return t != null && t.kind == 'p'; }

  /** Whether か can be added and what it is about can be told before. */
  static boolean is_statement(Text t)
  {
    for (String s : new String[]{ "ございます", "すみません", "お願い", "いただきます" })
      if (t.writing.contains(s))
        return false;
    for (String s : new String[]{ "です", "ます", "ません", "でした", "ました", "ですか",
          "ますか" })
      if (t.writing.endsWith(s))
        return true;
    return false;
  }

  /** Whether the first characters are a word. */
  boolean is_word_start(String t)
  {
    for (int i = Math.min(3, t.length()); i > 1; i--)
      if (contains(t.substring(0, i)) && !is_line(lookup(t.substring(0, i))))
        return true;
    return false;
  }

  /** 现在八点了, 他三十岁, 一共三十块, 还有五分钟, 十分钟到: a number is all that is
      said about something. */
  Text stated(String t, int said)
  {
    boolean now = t.endsWith("了");
    String s = now ? t.substring(0, t.length() - 1) : t;
    if (s.length() < 2)
      return null;
    for (String left : new String[]{ "还有", "还剩", "还剩下", "只剩", "只剩下" })
    {
      Text a = s.startsWith(left) ? amount(s.substring(left.length())) : null;
      if (a != null && a.writing.endsWith("日間"))
        a = a.drop(1, 2);
      if (a != null && !a.asks)
        return left.startsWith("还") ? text("あと", 'x').append(a).append("です").with_kind('d')
          : text("あと", 'x').append(a).append("しかありません").with_kind('d');
    }
    for (int i = s.length() - 1; i > 1 && i > s.length() - 4; i--)
      if (JapaneseRules.ARRIVES.contains(" " + s.substring(i) + " "))
      {
        Text a = amount(s.substring(0, i));
        if (a != null && !a.asks)
          return a.append(text("で着[つ]きます", 'v'));
      }
    if (said == 0 && !now)
      return null;
    s = (said != 0 && s.length() > 2) ? without_start(s, "是") : s; // 会议是八点
    Text b = (s.equals("一点") && (said & TIME) == 0) ? null : beginning(s); // 辣一点
    if (b != null && is_clock(b) && !b.writing.endsWith("後に") && !b.writing.endsWith("前に"))
      return (said == 0 ? text("もう", 'x').append(b.drop(1)) : b.drop(1)).append("です")
        .with_kind('d');
    Text a = amount(s);
    if (a == null || a.asks)
      return null;
    char end = a.writing.charAt(a.writing.length() - 1);
    if (end == '歳')
      return a.append(now ? "になりました" : "です").with_kind('d');
    if (end == '回' && (said & (TIME | ADVERB)) != 0) // 每天三次
      return a.append("です").with_kind('d');
    return (JapaneseRules.STATED.indexOf(end) != -1
        && (said & (NOUN | ADVERB | TIME | BEGUN)) != 0
        && ((said & (SOMEONE | LISTENER)) == 0 || (said & THING) != 0))
      ? a.append("です").with_kind('d') : null;
  }

  /** A subject, a time or an adverb and then a sentence. */
  Text with_beginning(String t, int said)
  {
    // 在周日打牌
    if (t.charAt(0) == '在' && t.length() > 3 && starts_with_time(t.substring(1)))
      return with_beginning(t.substring(1), said);
    // 从明天开始减肥
    if (t.charAt(0) == '从' && t.indexOf("开始") > 2 && starts_with_time(t.substring(1))
        && !t.startsWith("从现在"))
      return with_beginning(t.substring(1), said);
    // 为什么你不来, 为什么昨天没来
    if (t.startsWith("为什么") || t.startsWith("为啥"))
    {
      String why = t.startsWith("为啥") ? "为啥" : "为什么";
      String about = t.substring(why.length());
      for (int i = Math.min(MAX_BEGINNING, about.length() - 1); i > 0; i--)
      {
        Text b = beginning(about.substring(0, i));
        if (b != null && b.is("myst") && !b.asks && !starts_after(about.substring(i))
            && (i > 1 || b.is("my") || !is_word_start(about)))
          return sentence(about.substring(0, i) + why + about.substring(i), said);
      }
    }
    // 我为什么要道歉
    for (String s : new String[]{ "我为什么要", "为什么我要", "我干嘛要" })
      if (t.startsWith(s))
      {
        Text v = verb(t.substring(s.length()));
        return (v == null || v.asks) ? null : text("どうして私[わたし]が", 'x')
          .append(conjugate(v, 'n')).append("ないといけないんですか").with_kind('v');
      }
    for (int i = Math.min(MAX_BEGINNING, t.length() - 1); i > 0; i--)
    {
      Text before = beginning(t.substring(0, i));
      if (before == null)
        continue;
      if ((i == 1 && !before.is("my") && is_word_start(t) && !t.startsWith("一点也", 1)
            && !t.startsWith("一点都", 1)) || (said != 0 && t.startsWith("那么")))
        continue; // 先生, 再见, 那家伙, 你那么做
      String rest = t.substring(i);
      // 我会来的: the person who talks goes there
      if (before.kind == 'm' && JapaneseRules.COME_TO_YOU.contains(" "
            + without_end(without_end(rest, "的"), "了") + " "))
        rest = rest.replace('来', '去');
      // 今天休假
      if (before.kind == 't' && JapaneseRules.DAYS_OFF.contains(" " + rest + " "))
        return before.append((said & TOPIC) == 0 ? "は" : "").append(text("休[やす]みです", 'd'));
      if (t.substring(0, i).endsWith("我就") || t.substring(0, i).endsWith("我们就"))
        if (rest.endsWith("了") && (said & TIME) == 0)
          continue; // 我就来了: it already happened or it will
      if (t.length() == 2 && t.charAt(0) == '我' && adjective(rest) != null
          && !CONDITIONS.containsKey(rest))
        continue; // 我大
      if (rest.startsWith("开始") && !is_past(t))
      {
        Text r = starting(before, rest.substring(2), said);
        if (r != null)
          return r;
      }
      // 那我睡了: that's what happens next
      if (t.charAt(0) == '那' && t.substring(0, i).indexOf('我') > 0 && rest.endsWith("了"))
      {
        Text v = verb(without_end(rest, "了"));
        Text line = lookup(rest);
        if (v != null && !v.asks && is_wanted(v) && !v.writing.endsWith("ている")
            && (!is_line(line) || line.writing.endsWith("ました")))
          return before.append(conjugate(v, 'm')).append("ますね").with_kind('v');
      }
      // 现在安全了, 现在不一样了
      if (before.writing.equals("今") && rest.length() > 2 && rest.endsWith("了")
          && !is_line(lookup(rest)))
      {
        Text state = adjective(without_end(rest, "了"));
        Text v = (state == null) ? verb(without_end(rest, "了")) : null;
        if (state != null || (v != null && v.reading.endsWith("ちがう")))
          return before.append((said & TOPIC) == 0 ? "は" : "").append((state != null)
              ? state.append("です") : conjugate(v, 'm').append("ます")).with_kind('d');
      }
      if (t.startsWith("那就是") && i == 2)
        continue;
      if (rest.startsWith("就是") && i == 1 && "这那".indexOf(t.charAt(0)) != -1
          && is_line(lookup(rest.substring(1))))
        rest = rest.substring(1); // 那就是你的错
      if (t.charAt(0) == '那' && i == 1)
        for (String s : JapaneseRules.AFTER_THAT_IS)
          if (rest.startsWith(s) && (rest.length() > s.length() || s.length() > 2))
            before = beginning("那个");
      if (before.kind == 's' && (said & (LISTENER | SOMEONE | NOUN)) != 0
          && "这那".indexOf(t.charAt(0)) != -1)
        continue; // 你这个小偷
      if (before.kind == 's' && "这那它".indexOf(t.charAt(0)) != -1)
      {
        Text given = given(t.substring(0, i), rest, said);
        if (given != null)
          return given;
      }
      if (before.is("ys")
          && (FAMILY.containsKey(rest.substring(0, 1))
            || FAMILY.containsKey(rest.substring(0, Math.min(2, rest.length())))))
        continue; // 你妈妈 is not my mother
      if (t.startsWith("多到") || t.startsWith("多得")
          || (t.startsWith("一点") && i == 2
            && ("没也都不儿".indexOf(rest.charAt(0)) != -1 || rest.contains("都没")
              || rest.contains("也没")
              || rest.contains("都不") || rest.contains("也不"))) || starts_after(rest)
          || (_any && before.asks))
        continue;
      // 那晚安: what comes after a word like じゃあ is a new sentence
      int now = before.writing.endsWith("、") ? said : said | BEGUN;
      boolean past = is_past(t);
      boolean wa = false;
      if (before.kind == 't')
      {
        // 今年过年
        for (int j = Math.min(MAX_BEGINNING, rest.length() - 1); j > 0; j--)
        {
          Text next = beginning(rest.substring(0, j));
          if (next == null || !(next.kind == 't' || is_clock(next)))
            continue;
          before = (is_clock(next) ? before_hour(before) : before.append("の")).append(next);
          rest = rest.substring(j);
          break;
        }
        now |= TIME;
        if (is_clock(before))
          now |= ADVERB; // 明天八点
        else if ((said & ADVERB) != 0)
          before = with_ni(before); // 经常周末去爬山
        else if (rest.length() > 1 && rest.charAt(0) == '也')
        {
          before = before.append("も");
          rest = rest.substring(1);
          now |= TOPIC;
        }
        else if ((said & TOPIC) == 0)
        {
          now |= TOPIC;
          wa = true;
        }
      }
      else if (before.kind == 's')
        now |= NOT_YOU | TOPIC | SOMEONE | ((t.charAt(0) == '这' || t.charAt(0) == '那')
            ? NOUN | THING : 0);
      else if (before.kind == 'm')
        now |= NOT_YOU;
      else if (before.kind == 'y')
        now |= LISTENER;
      else if (before.kind == 'x' && !before.writing.endsWith("、"))
        now |= ADVERB;
      if (rest.equals("见") && (before.kind == 't' || is_clock(before)) && !is_past(t)) // 八点见
        return (is_clock(before) ? before : at_time(before)).append(text("会[あ]いましょう", 'v'));
      if (before.asks)
        now |= ASKED;
      if (before.kind != 't' && before.kind != 'x' && (said & NOUN) != 0
          && before.writing.length() > 0)
        continue;
      if (before.kind == 's' && is_living(t.substring(0, i)) && !before.asks
          && before.writing.endsWith("は")
          && (rest.startsWith("让我") || rest.startsWith("叫我")) && rest.length() > 3)
      {
        Text told = told(rest.substring(2));
        if (told != null)
          return before.drop(1).append(told);
      }
      if (before.writing.equals("全部") && (said & (SOMEONE | LISTENER | NOT_YOU)) != 0
          && (said & NOUN) == 0)
        before = text("みんな", 'x');
      boolean needs_verb = JapaneseRules.VERB_ADVERBS.contains(" " + t.substring(0, i) + " ");
      Text r = needs_verb ? predicate(rest, now) : sentence(rest, now);
      if (r != null && needs_verb && (!r.is("vw") || r.writing.endsWith("知っています")))
        continue; // 再认识
      if (r != null && before.kind == 'y' && r.kind == 'x' && (r.writing.endsWith("ば")
            || r.writing.endsWith("ら")))
        return r; // 你们愿意的话
      if (r != null && before.writing.endsWith("、") && (r.writing.startsWith("では、")
            || r.writing.startsWith("じゃあ、")))
        continue; // 所以就这样了
      if (r != null)
      {
        // 马上就知道了
        if (before.writing.equals("すぐ") && rest.endsWith("了") && r.writing.endsWith("ました"))
          r = r.drop(3).append("ます");
        if (before.writing.equals("ずっと") && r.writing.endsWith("気になります"))
          r = r.drop(3).append("っていました"); // 我一直很好奇
        else if (before.writing.equals("ずっと")
            && (r.writing.endsWith("たいです") || r.writing.endsWith("たくないです")))
          r = r.drop(3).append("かったんです"); // 我一直想去日本
        else if (before.writing.equals("ずっと") && r.writing.endsWith("たがっています"))
          r = r.drop(1).append("した");
        // 他出了什么事, 他们会听见的
        if (before.is("ys") && before.writing.endsWith("は")
            && (r.writing.startsWith("何があった") || r.writing.startsWith("聞こえる")))
          before = before.drop(1).append("に");
        if (before.is("ys") && before.writing.endsWith("は") && has_topic(rest, r))
          before = before.drop(1).append("の"); // 他情况如何
        if (before.kind == 'm' && r.kind == 'd' && before.writing.length() == 0
            && (rest.startsWith("是") || rest.startsWith("不是")))
        {
          if (t.startsWith("我们") || t.startsWith("咱们"))
            before = text("私[わたし]たちは", 'm');
          else
            for (String s : JapaneseRules.INSULTS)
              if (rest.endsWith(s)) // 我是傻瓜
                before = text("私[わたし]は", 'm');
        }
        if (before.kind == 's' && rest.equals("离开了"))
          r = text("行[い]ってしまいました", 'v');
        // 现在就去: 今行きます, 以前他住在日本: 以前、彼は
        if (wa && starts_with_other(rest))
          before = before.append("、");
        else if (before.writing.equals("さっき") && rest.startsWith("是"))
          before = before.append("のは");
        else if (before.kind == 't' && happens_once(r)
            && !JapaneseRules.TIMES_WITH_WA.contains(" " + before.writing + " "))
          before = at_time(before);
        else if (wa && is_date(before) && r.kind == 'v')
          before = before.append("に"); // 五月一号去日本
        else if (wa
            && !(before.writing.equals("今") && (r.kind == 'v' || r.writing.endsWith("ました"))
              && !r.writing.endsWith("ません") && !r.writing.endsWith("ています")
              && !r.writing.startsWith("だいぶ")))
          before = before.append("は");
        if (before.kind == 's' && "这那我你有".indexOf(t.charAt(0)) == -1 && !before.asks)
          r = felt_by_others(r, rest);
        else if (r.kind == 'e'
            && (before.writing.equals("これは") || before.writing.equals("それは"))
            && rest.startsWith("有什么"))
          continue; // 这有什么关系
        else if (r.kind == 'e'
            && (before.writing.equals("これは") || before.writing.equals("それは")))
          before = text(before.writing.equals("これは") ? "ここに" : "そこに", 's'); // 这有几个包
        else if (before.kind == 'y')
        {
          r = new Text(r.writing.replace("こんなに", "そんなに"),
              r.reading.replace("こんなに", "そんなに"), r.kind, r.asks);
          if (!_question && !r.asks && r.writing.endsWith("たいです"))
            r = r.drop(2).append("んですね"); // 你想回去
          // 医者です is about me
          if (before.writing.length() == 0 && (said & TOPIC) == 0 && r.kind != 'p' && !_question
              && !r.asks && is_told(r)
              && !starts_with_time(rest) && !rest.contains("的时候"))
            before = text(t.startsWith("你们") ? "皆[みな]さんは" : "あなたは", 'y');
        }
        else if (r.kind == 'e' && t.charAt(0) == '那' && rest.length() > 2
            && "一个只几条本".indexOf(rest.charAt(1)) != -1)
          before = text("そこに", 's'); // 那有一只猫
        else if (before.writing.equals("どうして"))
          r = explain(r);
        else if (before.writing.equals("今") && r.writing.endsWith("何をするんですか"))
          r = r.drop(6).append("しているんですか"); // 现在做什么
        else if (before.writing.equals("世界で") && r.kind == 'e')
          before = before.drop(1).append("に");
        // 我胖吗 is not about the other person
        else if (before.kind == 'm' && t.startsWith("我") && !t.startsWith("我们") && r.kind != 'p'
            && (_question || r.asks)
            && (said & TOPIC) == 0 && !r.writing.endsWith("いいです")
                && !r.writing.endsWith("ませんか") && !r.writing.startsWith("私"))
          before = text("私[わたし]は", 'm');
        if (r.kind == 'e' && before.is("ys") && before.writing.endsWith("は") && !before.asks)
          for (String s : JapaneseRules.FOR_SOMEONE)
            if (r.writing.startsWith(s))
              before = before.drop(1).append("には"); // 你没有权利
        if (before.writing.equals("どこで") && (r.kind == 'd' || r.reading.startsWith("ちが")))
          before = text("どこが", 'x').asking(); // 哪里不一样
        if (before.writing.endsWith("、") && r.writing.startsWith(before.writing))
          return r; // 那就先这样吧
        if (before.writing.startsWith("みんな") && r.writing.startsWith("みんな"))
          return r; // 大家都一样
        if ((before.writing.equals("ここは") || before.writing.equals("そこは")) && is_line(r)
            && tells_what_is_there(r))
          before = before.drop(1).append("には"); // 这里有很多
        if ((before.writing.equals("今は") && r.writing.startsWith("もう"))
            || (before.writing.startsWith("今") && r.writing.startsWith("そろそろ")))
          return r; // 你现在可以走了, 现在该走了
        if (before.kind == 's' && (r.writing.startsWith("誰か") || r.writing.startsWith("誰も"))
            && r.writing.contains("いま")
            && (before.writing.equals("ここは") || before.writing.equals("そこは")))
          before = before.drop(1).append("に"); // 这里有人吗
        if (past && r.writing.startsWith("もう") && r.writing.endsWith("ましたか"))
          r = new Text(r.writing.substring(2), r.reading.substring(2), r.kind,
              r.asks); // 昨天吃了吗
        if (r.writing.startsWith("でいい") && before.writing.endsWith("は"))
          before = before.drop(1); // 现在就行
        if (r.writing.endsWith("が必要です") && before.writing.startsWith("彼")
            && before.writing.endsWith("は"))
          before = before.drop(1).append("には"); // 他需要休息
        return before.append(past ? past(r) : r);
      }
      // 明天考试
      Text event = (before.kind == 't' && JapaneseRules.EVENTS.contains(" " + rest + " "))
          ? noun(rest) : null;
      if (event != null)
        return before.append(wa ? "は" : "").append(event).append(past ? "でした"
            : "です").with_kind('d');
    }
    return null;
  }

  /** 明天开始减肥: 明日からダイエットします. [time] is what was said before 开始. */
  Text starting(Text time, String action, int said)
  {
    if (time.writing.equals("最近")) // 最近开始学日语
    {
      Text v = (action.length() == 0) ? null : verb(without_end(action, "了"));
      return (v == null || v.asks) ? null
        : time.append(conjugate(v, 'm')).append(text("始[はじ]めました", 'v'));
    }
    boolean alone = action.length() == 0 || action.equals("了") || action.equals("吧");
    if (is_clock(time)) // 八点
    {
      if (alone)
        return null;
      time = time.drop(1);
    }
    else if (!time.writing.equals("いつ") && (time.kind != 't'
          || JapaneseRules.TIMES_WITH_WA.contains(" " + time.writing + " ")))
      return null;
    if (action.length() == 0 && (said & NOUN) != 0)
      return null; // 比赛明天开始
    Text from = time.append("から");
    Text event = STARTING.get(without_end(action, "了"));
    if (event != null)
      return from.append(event).append("です").with_kind('d');
    Text r = alone ? sentence("开始" + without_end(action, "了"), said) : sentence(action, said);
    if (r != null && !r.asks && !r.writing.endsWith("たいです"))
      for (String end : new String[]{ "ます", "ません", "ましょう", "です", "ください" })
        if (r.writing.endsWith(end))
          return from.append(r).with_kind('v');
    return null;
  }

  /** Whether [r] is only a verb, for what happens at a time. は after the time
      would sound like a contrast to the other days: 明日行きましょう. */
  static boolean happens_once(Text r)
  {
    String s = r.writing;
    for (String first : new String[]{ "一緒に", "また" })
      if (s.startsWith(first))
        s = s.substring(first.length());
    s = without_end(s, "か");
    boolean request = s.endsWith("ください");
    if (request) // 飲んでください
      s = s.substring(0, Math.max(0, s.length() - 5));
    for (int i = 0; i < s.length(); i++)
      if ("をにがはもへでと、".indexOf(s.charAt(i)) != -1)
        return false;
    boolean once = false;
    for (String v : JapaneseRules.HAPPENS_ONCE)
      once = once || s.startsWith(v);
    boolean all_day = false;
    for (String v : JapaneseRules.ALL_DAY)
      all_day = all_day || s.contains(v);
    if (all_day || s.endsWith("ない")) // 来ないでください
      return false;
    return request || s.endsWith("ましょう") || s.endsWith("ました") || (s.endsWith("ます") && once)
      || (s.endsWith("ません") && r.writing.startsWith("一緒に"));
  }

  /** 明日の八時 but 午後三時 and 午前九時. */
  static Text before_hour(Text time)
  {
    return time.writing.endsWith("午後") ? time
      : time.writing.endsWith("午前中") ? time.drop(1, 3) : time.append("の");
  }

  /** 周末: 週末に, 明天: 明日 */
  static Text at_time(Text time)
  {
    for (String s : JapaneseRules.TIMES_WITH_NI)
      if (time.writing.endsWith(s))
        return time.append("に");
    return (time.writing.equals("朝") || is_date(time)) ? time.append("に") : time;
  }

  /** 五月一日, 十一月 but not 来月 */
  static boolean is_date(Text t)
  {
    return t.writing.length() > 1 && (t.writing.endsWith("月") || t.writing.endsWith("日"))
      && "一二三四五六七八九十".indexOf(t.writing.charAt(t.writing.length() - 2)) != -1;
  }

  /** Whether [r] starts with a noun followed by は which is also at the
      beginning of [rest], but not a time. */
  boolean has_topic(String rest, Text r)
  {
    for (int i = Math.min(4, rest.length() - 1); i > 0; i--)
    {
      Text n = is_beginning(rest.substring(0, i)) ? null : noun(rest.substring(0, i));
      if (n != null && r.writing.startsWith(n.writing + "は"))
        return true;
    }
    return false;
  }

  /** Whether it is a statement, not a request or a suggestion. */
  static boolean is_told(Text t)
  {
    for (String s : new String[]{ "ください", "ましょう", "か", "ね", "よ", "いいです", "でしょう",
          "いけません", "けど", "と" })
      if (t.writing.endsWith(s))
        return false;
    return true;
  }

  /** After どうして: 眠れません is 眠れないんです. */
  static Text explain(Text r)
  {
    if (r.writing.endsWith("いです") && is_noun_with_i(r.drop(2)))
      return r.drop(2).append("なんです").with_kind('d'); // 私のせいです
    Text t = r.writing.endsWith("ませんでした") ? r : replace_end(r, EXPLAINED);
    // What is before the ending, the form of the verb and what follows it
    String[] endings = { "ませんでした", "nなかったんです", "ません", "nないんです",
      "ました", "aんです", "ます", "dんです" };
    for (int i = 0; i < endings.length && t == r; i += 2)
      if (r.writing.endsWith(endings[i]) && r.writing.length() > endings[i].length())
        return conjugate(dictionary_form(r.drop(endings[i].length())),
            endings[i + 1].charAt(0)).append(endings[i + 1].substring(1)).with_kind('d');
    return t;
  }

  /** The verb that has this form before ます: 行き is 行く, 食べ is 食べる. */
  static Text dictionary_form(Text t)
  {
    String w = t.writing;
    if (w.endsWith("来") || w.endsWith("てき") || w.endsWith("しっくりき") || w.endsWith("でき") && w.length() > 2
        && JapaneseRules.COMING.contains(" " + w.substring(w.length() - 3) + " ")
        && (w.length() < 4 || is_kanji(w.charAt(w.length() - 4)))) // Not もちろんでき
      return new Text(w.endsWith("来") ? w + "る" : w.substring(0, w.length() - 1) + "くる",
          t.reading.substring(0, t.reading.length() - 1) + "くる", 'k', t.asks);
    if (w.endsWith("し") && is_suru(w))
      return t.drop(1).append("する").with_kind('s');
    int row = "いきぎしちにびみり".indexOf(w.charAt(w.length() - 1));
    if (row != -1)
      for (String s : JapaneseRules.ICHIDAN)
        if (w.endsWith(s) && !w.endsWith("が降り"))
          row = -1;
    if (row == -1)
      return t.append("る").with_kind('1');
    return t.drop(1).append("うくぐすつぬぶむる".substring(row, row + 1)).with_kind('5');
  }

  /** Whether it is made with する like 勉強し, 愛し and びっくりし. 話し, 探し and
      起こし are not. */
  static boolean is_suru(String w)
  {
    for (String s : JapaneseRules.WITH_SU)
      if (w.endsWith(s))
        return false;
    int n = w.length();
    if (n < 2)
      return true;
    char c = w.charAt(n - 2);
    if (is_kanji(c))
      return (n > 2 && is_kanji(w.charAt(n - 3))) || JapaneseRules.WITH_SURU.indexOf(c) != -1;
    return c < 'ぁ' || c > 'ん'
        || "をがとくうはもんどいきぎしちにびみりえけげせてでねべめれ".indexOf(c) != -1
      || w.endsWith("何とかし") || w.endsWith("夜更かし")
      || (n > 4 && w.startsWith(w.substring(n - 3, n - 1), n - 5)); // ぶらぶらし
  }

  /** What the other person does or feels is not told like a fact: 你喜欢她 is
      彼女のことが好きなんですね and 你会后悔的 is 後悔しますよ. */
  Text to_listener(String line, Text r)
  {
    int you = Math.max(line.indexOf('你'), line.indexOf('您'));
    if (you == -1 || line.indexOf('你') != line.lastIndexOf('你')
        || (you > 0 && !is_beginning(line.substring(0, you))))
      return r;
    String w = r.writing;
    String rest = without_start(line.substring(you + 1), "们");
    if (rest.contains("时候") || rest.contains("之后") || rest.contains("以后"))
      return r; // 你打来的时候我正准备出门
    boolean owner = rest.startsWith("的");
    for (int i = Math.min(3, rest.length() - 1); i > 0; i--)
    {
      String owned = rest.substring(0, i);
      owner = owner || FAMILY.containsKey(owned)
        || JapaneseRules.BELONGINGS.contains(" " + owned + " ")
        || (i > 1 && is_living(owned) && !is_person(owned) && noun(owned) != null);
    }
    boolean adjective = w.endsWith("いです") && !w.endsWith("ないです")
        && !is_noun_with_i(r.drop(2));
    if (owner) // 你妈妈很漂亮
      return ((adjective || w.endsWith("きれいです")) && is_told(r)) ? r.append("ね") : r;
    String start = rest;
    while (start.length() > 1 && "也就才真还不都可其实".indexOf(start.charAt(0)) != -1)
      start = start.substring(1);
    if (start.length() == 0 || start.charAt(0) == '是' || w.endsWith("でしょう"))
      return r; // 你是学生
    if (rest.startsWith("要") && rest.endsWith("了") && w.endsWith("ないと")) // 你要走了
    {
      Text v = verb(rest.substring(1, rest.length() - 1));
      return (v == null || v.asks) ? null
        : text("もう", 'x').append(v).append("んですね").with_kind('v');
    }
    if (rest.startsWith("要") && !rest.endsWith("了") && w.endsWith("ます")) // 你要小心
    {
      Text v = verb(rest.substring(1));
      if (v != null && !v.asks
          && (ends_with(v, JapaneseRules.MUST_DO) || is_advice(rest.substring(1))))
        return conjugate(v, 't').append("ください").with_kind('v');
    }
    // あなたは is not said when it is clear
    for (String s : new String[]{ "あなたは", "、あなたは" })
      if (w.startsWith(s) || (s.charAt(0) == '、' && w.contains(s)))
      {
        int i = w.indexOf(s) + s.length() - 4;
        int j = r.reading.indexOf(s) + s.length() - 4;
        r = new Text(w.substring(0, i) + w.substring(i + 4),
            r.reading.substring(0, j) + r.reading.substring(j + 4), r.kind, r.asks);
        w = r.writing;
      }
    for (String s : JapaneseRules.TOLD_WITH_YO) // 你可以走了
      if (w.endsWith(s) && !w.endsWith("とてもいいです"))
        return r.append("よ");
    for (String s : new String[]{ "ください", "ましょう", "か", "ね", "よ", "けど", "と" })
      if (w.endsWith(s))
        return r;
    if (w.endsWith("よく分かりません"))
      return text("分[わ]かっていませんね", 'v');
    if (w.equals("分かりません"))
      return text("あなたには分[わ]かりませんよ", 'v');
    for (String s : JapaneseRules.TIRED) // 你很累
      if (w.endsWith(s + "ました"))
      {
        Text v = conjugate(dictionary_form(r.drop(3)), 't').append("いる");
        return v.append(w.startsWith("きっと") ? "でしょう" : "んですね").with_kind('d');
      }
    if (w.startsWith("きっと") && w.endsWith("ています"))
      return r.drop(2).append("るでしょう").with_kind('d'); // 你一定知道
    if (w.startsWith("きっと") && w.endsWith("ました"))
      return conjugate(dictionary_form(r.drop(3)), 'a').append("でしょう").with_kind('d');
    if (w.startsWith("きっと") && w.endsWith("です"))
      return r.drop(2).append("でしょう");
    // 你会说日语 is what the person can do
    boolean can = r.kind == 'w' || w.endsWith("できます")
      || (w.indexOf('が') != -1 && w.endsWith("ます") && w.length() > 2
          && "えけげせてねべめれ".indexOf(w.charAt(w.length() - 3)) != -1);
    if (rest.indexOf('会') != -1 && (w.endsWith("ます") || w.endsWith("ません")) && !can)
      return r.append("よ");
    for (String s : JapaneseRules.CHANGED) // 你变漂亮了
      if (w.endsWith(s))
        return r.append("ね");
    if (w.endsWith("く見えます") || w.endsWith("に見えます")) // 你看起来很年轻
      return r.append("ね");
    if (w.endsWith("すぎます")) // 你太幼稚了
      return r.append("よ");
    if (w.endsWith("権限がありません"))
      return r;
    if ((w.endsWith("があります") || w.endsWith("がいます")) && rest.startsWith("有")) // 你有新消息
      for (String s : JapaneseRules.NEWS)
        if (rest.endsWith(s))
          return r;
    if (w.endsWith("でした") && !w.endsWith("ませんでした") || w.endsWith("かったです"))
      return r.append("ね");
    if (w.endsWith("です"))
    {
      if (w.startsWith("もちろん"))
        return r.append("よ");
      for (String s : JapaneseRules.FELT)
        if (w.endsWith(s + "です") || w.endsWith(s + "じゃないです")
            || w.endsWith(without_end(s, "い") + "くないです"))
          return explain(r).append("ね");
      return r.append(w.endsWith("ないです") ? "よ" : "ね"); // 你不胖, 你很漂亮
    }
    if (rest.charAt(0) == '不' && CONDITIONS.containsKey(rest.substring(1)))
      return r.append("よ");
    if (w.startsWith("もちろん"))
      return r.append("よ"); // 你当然能
    Text e = explain(r);
    return (e == r) ? r : e.append("ね");
  }

  /** 周末: 週末に */
  static Text with_ni(Text time)
  {
    return (time.writing.endsWith("曜日") || time.writing.endsWith("週末")) ? time.append("に")
        : time;
  }

  /** The subject is not one of the persons who talk. */
  static boolean starts_with_other(String t)
  {
    if (t.length() > 0 && JapaneseNames.is_name(t.charAt(0)))
      return true;
    for (int i = Math.min(MAX_BEGINNING, t.length() - 1); i > 0; i--)
    {
      Text b = beginning(t.substring(0, i));
      if (b != null)
        return b.kind == 's' && b.writing.endsWith("は");
    }
    return false;
  }

  static final Text[] EXPLAINED = texts(JapaneseRules.EXPLAINED);
  static final Text[] OTHERS = texts(JapaneseRules.OTHERS);

  static Text[] texts(String[] table)
  {
    Text[] res = new Text[table.length];
    for (int i = 0; i < table.length; i++)
      res[i] = text(table[i], 'x');
    return res;
  }

  /** 他想回家: 帰りたがっています. 他好怕 is about what he feels but 他很可怕 is
      about how he looks. */
  static Text felt_by_others(Text r, String said)
  {
    if (said.indexOf('怕') > 0 && !said.contains("可怕") && r.writing.endsWith("怖いです")
        && !r.writing.endsWith("が怖いです"))
      return r.drop(3).append("がっています");
    for (String s : new String[]{ "好像", "似乎", "看样子", "看来", "看起来", "看上去" })
      if (said.startsWith(s) && r.writing.endsWith("みたいです"))
        return r; // 飲みたいです is what someone wants
    return replace_end(r, OTHERS);
  }

  /** [endings] are what is replaced followed by the replacement. */
  static Text replace_end(Text t, Text[] endings)
  {
    for (int i = 0; i < endings.length; i += 2)
    {
      Text end = endings[i];
      if (t.writing.endsWith(end.writing) && t.reading.endsWith(end.reading))
        return new Text(t.writing.substring(0, t.writing.length() - end.writing.length())
            + endings[i + 1].writing,
            t.reading.substring(0, t.reading.length() - end.reading.length())
                + endings[i + 1].reading, t.kind, t.asks);
    }
    return t;
  }

  /** 三点以后, 毕业之后: what is before is a part of it. */
  boolean starts_after(String t)
  {
    for (String s : JapaneseRules.CLAUSE_ENDINGS)
      if (t.startsWith(s) && (s.length() > 1 || t.length() == 1
            || !(contains(t.substring(0, 2)) || is_beginning(t.substring(0, 2)))))
        return true;
    return false;
  }

  static boolean starts_with_time(String t)
  {
    for (int i = Math.min(MAX_BEGINNING, t.length() - 1); i > 0; i--)
    {
      Text b = beginning(t.substring(0, i));
      if (b != null)
        return b.kind == 't' || is_clock(b);
    }
    return false;
  }

  static boolean is_past(String t)
  {
    for (String s : JapaneseRules.PAST)
      if (t.startsWith(s))
        return true;
    return false;
  }

  /** In Chinese, a word like 昨天 is enough. */
  static Text past(Text r)
  {
    for (String end : new String[]{ "です", "ですか" })
      if (r.writing.endsWith(end) && is_noun_with_i(r.drop(end.length())))
        return r.drop(end.length()).append("でした" + end.substring(2));
    for (String end : new String[]{ "", "か" })
      for (int i = 0; i < JapaneseRules.PAST_ENDINGS.length; i += 2)
      {
        String e = JapaneseRules.PAST_ENDINGS[i];
        if (!r.writing.endsWith(e + end) || !r.reading.endsWith(e + end))
          continue;
        return r.drop(e.length() + end.length()).append(JapaneseRules.PAST_ENDINGS[i + 1] + end);
      }
    return r;
  }

  /** 違い and きれい end like 寒い but they are not conjugated like it. */
  static boolean is_noun_with_i(Text t)
  {
    if (t.writing.endsWith("てみたい") || t.writing.endsWith("でみたい"))
      return false; // 見てみたい
    for (String s : JapaneseRules.NOUNS_WITH_I)
      if (t.writing.endsWith(s))
        return true;
    return false;
  }

  static boolean is_person(String t)
  {
    Text b = beginning(t);
    return b != null && b.is("mys");
  }

  /** The subject is a noun: 拉面很好吃. */
  Text with_subject(String t, int said)
  {
    if ((said & NOUN) != 0
        || ((said & (SOMEONE | LISTENER)) != 0 && "这那".indexOf(t.charAt(0)) != -1))
      return null;
    for (int i = t.length() - 1; i > 0; i--)
    {
      String zh = t.substring(0, i);
      if (is_person(zh) || zh.equals("这") || zh.equals("那") || zh.equals("哪"))
        continue;
      Text subject = zh.equals("事情") ? text("話[はなし]", 'n') : noun(zh);
      if (subject == null)
        continue;
      String rest = t.substring(i);
      if (cuts_word(t, i) || rest.equals("注意") || rest.equals("小心"))
        continue;
      boolean living = is_living(zh);
      // 警察局长, 马修, 冰蓝 are words and not sentences
      if (rest.length() == 1 && !_question && !subject.asks
          && "多少疼痛酸痒饿渴累困忙".indexOf(rest) == -1
          && (adjective(rest) != null || !living || (i == 1 && !JapaneseNames.is_name(zh))
            || rest.equals("说"))
          && (said & ~BEGUN) == 0 && "这那".indexOf(t.charAt(0)) == -1
              && !JapaneseRules.DESCRIBED.contains(" " + zh + " "))
        continue;
      if (rest.charAt(0) == '性' && !rest.startsWith("性格"))
        continue; // 实质性的
      if ("背锁画信".contains(zh) && "下上起出进过得住不".indexOf(rest.charAt(0)) != -1)
        continue; // 背下来
      if (rest.indexOf("的时候") > 0 && !rest.endsWith("的时候"))
        continue; // It's the subject of the clause
      if ((JapaneseRules.NOUN_LIKE.contains(" " + rest + " ") && !is_living(zh))
          || zh.endsWith("着")
          || ((rest.equals("快乐") || rest.equals("愉快")) && !is_living(zh)))
        continue; // 食品安全
      if (starts_after(rest) || (_any && subject.asks)
          || (zh.equals("花") && "多了完光钱".indexOf(rest.charAt(0)) != -1))
        continue;
      Text name = (_question || FAMILY.containsKey(zh) || "我你您他她".indexOf(zh.charAt(0)) != -1)
          ? null : lookup(rest);
      if (name != null && name.kind == 'z')
        continue; // 心理治疗, 客户管理
      if (living && "我你".indexOf(rest.charAt(0)) != -1)
        continue; // 妈妈我爱你
      Text given = (living || subject.asks) ? null : given(zh, rest, said);
      if (given != null)
        return given;
      // 作业写完了, 作业你写了吗
      if (!living && !subject.asks)
      {
        String action =
            (rest.length() > 2 && (rest.charAt(0) == '你' || rest.charAt(0) == '我')
            && rest.charAt(1) != '们')
          ? rest.substring(1) : rest;
        _object = zh;
        Text r = with_pattern(action, said | NOT_YOU, "v", subject);
        if (r != null)
          return r;
      }
      // 老板让我加班
      if (living && !subject.asks && (rest.startsWith("让我") || rest.startsWith("叫我"))
          && rest.length() > 3)
      {
        Text r = told(rest.substring(2));
        if (r != null)
          return subject.append(r);
      }
      boolean place = is_place(zh);
      // 地铁上人太多了
      Text r =
          sentence(rest,
          said | (place ? PLACE : living ? NOUN : NOUN | THING) | TOPIC | NOT_YOU | (subject.asks
            ? ASKED : 0));
      if (r == null || (r.kind == 'p' && !is_statement(r)))
        continue;
      // 口袋里什么都没有
      boolean nothing_there = place && is_line(r) && tells_what_is_there(r)
        && r.writing.contains("何も");
      if (r.kind == 'p'
          && (r.writing.contains("がありま") || r.writing.startsWith("誰かいま")
            || r.writing.startsWith("誰もいま")
            || (place && tells_what_is_there(r)))) // 哪里有问题
        r = r.with_kind('e');
      if (!living && r.kind == 'p' && subject.writing.endsWith("すべて") && r.writing.startsWith("全部"))
        r = new Text(r.writing.substring(2), r.reading.substring(3), r.kind, r.asks); // 这一切都…
      Text word = lookup(zh);
      if (word != null && word.is("zs")
          && (r.kind == 'v' || (r.kind == 'p' && rest.endsWith("的"))))
        continue;
      if (place && r.writing.contains("書き"))
        continue; // 上面没写
      if (subject.asks && r.kind == 'p')
        continue;
      if (!living && !place && r.kind == 'v' && (!can_do(r)
            || (r.writing.contains("着きま") && !JapaneseRules.ARRIVING.contains(" " + zh + " "))))
        continue;
      if (is_past(zh))
        r = past(r);
      if (!living && r.writing.contains("にいま")) // 手机在桌子上
        r = new Text(r.writing.replace("にいま", "にありま"),
            r.reading.replace("にいま", "にありま"), r.kind, r.asks);
      if (living && !subject.asks)
        r = felt_by_others(r, rest);
      if (zh.endsWith("风") || zh.endsWith("雨")) // 风很大
        r = new Text(r.writing.replace("大き", "強"), r.reading.replace("おおき", "つよ"), r.kind,
            r.asks);
      if (zh.endsWith("雪"))
        r = new Text(r.writing.replace("大きい", "すごい"), r.reading.replace("おおきい", "すごい"),
            r.kind, r.asks);
      for (String s : JapaneseRules.ROOMS)
        if (zh.endsWith(s)) // 房间很大
          r = new Text(r.writing.replace("大き", "広").replace("小さ", "狭"),
              r.reading.replace("おおき", "ひろ").replace("ちいさ", "せま"), r.kind, r.asks);
      if (!living && !place && !subject.asks && !JapaneseRules.WARM_PLACES.contains(" " + zh + " ")) // 汤很热
        r = new Text(r.writing.replace("暑", "熱"), r.reading, r.kind, r.asks);
      if (place && r.kind == 'd') // 这里太黑了
        r = new Text(r.writing.replace("黒", "暗"), r.reading.replace("くろ", "くら"), r.kind, r.asks);
      String particle = "は";
      if (subject.asks)
        particle = (place && r.kind == 'e') ? "に" : (place && r.is("vw")) ? "で" : "が";
      else if (r.kind == 'e' && (place || is_location(zh)))
        particle = (nothing_there) ? "には" : "に";
      else if (place && r.is("vw"))
        particle = "で";
      else if (rest.startsWith("离") && r.writing.contains("から"))
        particle = "は";
      else if (living && !subject.asks && r.writing.endsWith("が必要です"))
        particle = "には";
      else if (r.writing.startsWith("何があった"))
        particle = (place || is_location(zh)) ? "で" : "に";
      else if ((said & TOPIC) != 0
          || (JapaneseRules.DESCRIBED.contains(" " + zh + " ") && rest.indexOf('是') == -1)
          || (r.kind == 'd' && is_amount(r))
          || (r.kind == 'd' && !living && !place && r.writing.contains("すぎ")
              && "这那".indexOf(zh.charAt(0)) == -1) // 风险太大
          || ((said & (NOT_YOU | LISTENER)) != 0 && !living && r.kind == 'd'
              && "是离就".indexOf(rest.charAt(0)) == -1 && !rest.startsWith("不是"))
          || (r.kind == 'v' && rest.endsWith("了") && !r.asks && !_question)
              || (!_question && JapaneseRules.NOTICED.contains(" " + rest + " ")
              && "我你他她".indexOf(zh.charAt(0)) == -1 && !FAMILY.containsKey(zh)))
        particle = "が";
      if (particle.equals("が") && living && !subject.asks && r.writing.indexOf('が') > 0
          && r.writing.indexOf('を') == -1 && r.writing.indexOf('に') == -1)
        particle = "は"; // 孩子发烧了: 子供は熱が出ました
      return subject.append(particle).append(r);
    }
    return null;
  }

  /** 有很多, 什么都没有 but not 没问题 */
  static boolean tells_what_is_there(Text r)
  {
    String w = without_end(r.writing, "よ");
    return (w.endsWith("あります") || w.endsWith("ありません") || w.endsWith("います")
        || w.endsWith("いません")) && !w.endsWith("ています") && !w.endsWith("ていません")
      && !w.contains("問題ありません") && !w.contains("間違いありません")
      && !w.contains("関係ありません") && !w.contains("異常ありません") && w.indexOf('に') == -1;
  }

  /** 人很多: 人が多いです */
  static boolean is_amount(Text r)
  {
    for (String s : new String[]{ "", "とても", "本当に", "けっこう" })
      if (r.writing.startsWith(s + "多") || r.writing.startsWith(s + "少な"))
        return true;
    return false;
  }

  /** 步行上学 is not 步行上, 学. */
  boolean cuts_word(String t, int i)
  {
    return i > 0 && i < t.length() && "上下里外前后".indexOf(t.charAt(i - 1)) != -1
        && contains(t.substring(i - 1, i + 1))
        && !t.startsWith("下来", i) && !t.startsWith("下去", i) && !t.startsWith("下车", i);
  }

  /** Whether [r] can be said about a thing. */
  static boolean can_do(Text r)
  {
    for (String s : JapaneseRules.ABOUT_THINGS)
      if (r.writing.contains(s))
        return true;
    return false;
  }

  /** 让我加班: に残業するように言われました */
  Text told(String t)
  {
    t = without_end(t, "的");
    if (t.equals("告诉你") || t.equals("转告你"))
      return text("からあなたに伝[つた]えるように言[い]われました", 'v');
    Text v = (t.indexOf('你') != -1) ? null : verb(t);
    return (v == null || v.asks) ? null
      : text("に", 'x').append(v).append(text("ように言[い]われました", 'v'));
  }

  /** 下班后去喝酒, 睡觉前看书, 如果下雨就不去了, 吃完饭再走, 到家告诉我 */
  Text with_clause(String t, int said)
  {
    int n = t.length();
    for (int i = 2; i < n - 1; i++)
      for (String s : new String[]{ "的时候", "之前", "以前", "之后", "以后", "前", "后" })
      {
        if (!t.startsWith(s, i))
          continue;
        String zh = t.substring(0, i);
        String next = t.substring(i + s.length());
        _other = starts_with_other(next);
        if (zh.equals("长大") && s.endsWith("后"))
        {
          Text then = sentence(next, said | TIME);
          return (then == null) ? null : text("大人[おとな]になったら、", 'x').append(then);
        }
        Text v = clause((s.endsWith("后")) ? without_end(zh, "完") : zh);
        if (v == null)
          continue;
        Text r = sentence(next, said | TIME);
        if (r == null)
          return null;
        if (s.endsWith("前"))
          return v.append(text("前[まえ]に", 'x')).append(r);
        if (s.endsWith("后"))
          return conjugate(v, 'a').append(text("後[あと]で", 'x')).append(r);
        // It was happening at that time
        if (r.writing.endsWith("ています") || r.writing.endsWith("ところです"))
          r = past(r);
        boolean past = r.writing.endsWith("ました") || r.writing.endsWith("でした")
            || r.writing.endsWith("かったです");
        return (past ? conjugate(v, 'a') : v).append(text("時[とき]、", 'x')).append(r);
      }
    for (String s : new String[]{ "如果", "要是", "假如", "万一" })
      if (t.startsWith(s))
        for (int i = n - 2; i > 3; i--)
        {
          Text r = condition(without_end(t.substring(2, i), "的话"));
          Text next = (r == null) ? null : sentence(t.substring(i), said | TIME);
          if (next != null)
            return r.append(next);
        }
    int first = (t.charAt(0) == '先') ? 1 : 0;
    for (int i = first + 1; i < n - 1; i++)
      if (t.charAt(i) == '再' && !contains(t.substring(i - 1, i + 1))
          && !is_beginning(t.substring(first, i))) // 晚点再说
      {
        Text v = clause_verb(without_end(without_end(t.substring(first, i), "了"), "完"));
        Text r = (v == null) ? null : sentence(t.substring(i + 1), said | TIME);
        if (r != null && r.is("vw"))
          return conjugate(v, 't').append("から").append(r);
      }
    for (int i = n - 2; i > 1; i--)
    {
      Text r = lookup(t.substring(i));
      if (!is_line(r) || !JapaneseRules.AFTER_THAT.contains(" " + t.substring(i) + " "))
        continue;
      Text v =
          clause_verb(without_end(without_end(without_end(t.substring(0, i), "的话"), "就"), "了"));
      if (v != null)
        return conjugate(v, 'a').append("ら").append(r);
    }
    return null;
  }

  static String without_start(String t, String start)
  {
    return (t.startsWith(start) && t.length() > start.length()) ? t.substring(start.length()) : t;
  }

  static String without_end(String t, String end)
  {
    return (t.endsWith(end) && t.length() > end.length())
        ? t.substring(0, t.length() - end.length()) : t;
  }

  /** A verb, maybe after its subject: 飞机起飞. */
  Text clause(String t)
  {
    Text v = clause_verb(t);
    for (int i = t.length() - 1; i > 0 && v == null; i--)
    {
      String zh = t.substring(0, i);
      Text subject = noun(zh);
      v = (subject == null || subject.asks) ? null : (i == t.length() - 1)
          ? short_verb(t.substring(i)) : clause_verb(t.substring(i));
      if (v != null && !is_living(zh) && !can_do(conjugate(v, 'm').append("ます")))
        v = null;
      if (v != null && ((!zh.equals("我") && !zh.equals("你") && !zh.equals("您")) || _other))
        v = subject.append("が").append(v);
    }
    return v;
  }

  /** 他来的时候 */
  Text short_verb(String t)
  {
    return ("来到走睡".indexOf(t) == -1) ? null : verb(t);
  }

  Text clause_verb(String t)
  {
    Text v = (t.length() < 2) ? null : verb(move_aspect(t));
    return (v == null || v.asks) ? null : v;
  }

  /** 下雨: 雨が降ったら, 太贵: 高すぎたら */
  Text condition(String t)
  {
    Text r = clause_verb(without_end(t, "了"));
    if (r != null)
      return conjugate(r, 'a').append("ら");
    r = (t.length() == 0) ? null
        : adjective((t.charAt(0) == '很' || t.charAt(0) == '太') ? t.substring(1) : t);
    return (r == null) ? null : conjugate(r, 's').append((r.kind == 'i') ? "かったら" : "だったら");
  }

  Text predicate(String t, int said)
  {
    int n = t.length();
    Text word = lookup(t);
    if (word != null && word.kind != 'p' && !word.writing.endsWith("ない"))
      return simple_sentence(t, said); // Must not be divided
    // 学日语三年了
    if (t.endsWith("了") && !t.endsWith("次了") && !t.endsWith("遍了"))
      for (int i = Math.max(1, n - 6); i < n - 2; i++)
      {
        Text amount = amount(t.substring(i, n - 1));
        String action = t.substring(0, i);
        Text v = (amount == null || action.equals("了")) ? null : verb(without_end(action, "了"));
        if (v == null || v.asks || v.writing.endsWith("ている"))
          continue;
        if (amount.writing.endsWith("日間")) // 三日になります
          amount =
              new Text(without_end(amount.writing, "間"), without_end(amount.reading, "かん"), 'n',
              amount.asks);
        return (action.endsWith("了") && !ends_with(v, JapaneseRules.AT_ONCE))
          ? text("もう",
              'x').append(amount).append(conjugate(v,
                't')).append("います").with_kind('v') // 等了两年了
          : conjugate(v, 't').append(amount).append("になります").with_kind('v');
      }
    // 你看见那只猫吗, 看见什么
    if ((_question || t.endsWith("什么")) && t.length() > 2 && t.indexOf('了') == -1
        && t.indexOf('过') == -1 && (t.startsWith("看见") || t.startsWith("看到")))
    {
      Text seen = noun(t.substring(2));
      if (seen != null)
        return seen.append("が").append(text("見[み]えます", 'v'));
    }
    int length = starts_with_amount(t);
    if (length > 0 && length < n - 1 && t.charAt(length) == '没') // 两天没睡了
    {
      Text v = verb(without_end(without_start(t.substring(length + 1), "有"), "了"));
      if (v != null && !v.asks)
        return amount(t.substring(0, length)).append(conjugate(v, 't')).append("いません")
          .with_kind('v');
    }
    Text r = with_pattern(t, said, "van", null);
    if (r != null || _any)
      return r;
    if (is_choice(t))
    {
      boolean question = _question;
      _question = true; // The same as with 吗
      r = predicate(t.substring(2) + ((t.charAt(1) == '没' && t.charAt(0) != '有') ? "了" : ""),
          said);
      _question = question;
      return (r == null) ? null : r.asking();
    }
    // 我觉得很好吃
    if (t.startsWith("觉得") && n > 3)
    {
      r = with_pattern(t.substring(2), said, "a", null);
      if (r == null || !r.writing.endsWith("です"))
        return null;
      Text felt = r;
      r = r.drop(2);
      if ((said & (SOMEONE | NOUN)) == 0)
        for (String s : new String[]{ "", "とても", "ちょっと", "本当に" })
          if (JapaneseRules.FEELINGS.contains(" "
                + (r.writing.startsWith(s) ? r.writing.substring(s.length()) : "-") + " "))
            return felt;
      return (ends_with_i(r) ? r : r.append("だ")).append(text("と思[おも]います", 'v'));
    }
    if (t.startsWith("感觉") && n > 3)
    {
      Text a = adjective(t.substring(2));
      r = (a != null) ? a.append("です") : with_pattern(t.substring(2), said, "a", null);
      if (r == null || !r.writing.endsWith("です"))
        return null;
      r = r.drop(2);
      return (ends_with_i(r) ? r : r.append("な")).append(text("気[き]がします", 'v'));
    }
    if (n > 2 && t.charAt(n - 1) == '吧')
    {
      r = with_pattern(t.substring(0, n - 1), said, "an", null);
      return (r != null && r.writing.endsWith("です")) ? r.drop(2).append("でしょう") : null;
    }
    r = simple_sentence(t, said);
    if (r == null)
      r = comparison(t);
    if (r == null)
      r = with_ba(t, said);
    return r;
  }

  /** Whether it ends with an adjective like 寒い, or with 寒くない. */
  static boolean ends_with_i(Text t)
  {
    for (String s : new String[]{ "きれい", "嫌い", "みたい", "いっぱい" })
      if (t.writing.endsWith(s))
        return false;
    return t.writing.endsWith("い");
  }

  /** A verb or an adjective alone. */
  Text simple_sentence(String t, int said)
  {
    Text condition = CONDITIONS.get(t); // 紧张
    if (condition != null)
      return condition.drop(1).append("ます").with_kind('d');
    Text v = verb(t);
    if (v != null && t.charAt(0) == '在' && v.reading.endsWith("にあう"))
      return conjugate(v, 'm').append("ました").with_kind('v');
    if (v != null && _someone && t.endsWith("过") && v.writing.endsWith("ことがある"))
    {
      v = verb(without_end(t, "过")); // 有人来过
      return (v == null) ? null : conjugate(v, 'm').append("ました").with_kind('v');
    }
    if (v != null && t.charAt(0) == '去' && t.endsWith("等我") && v.writing.endsWith("私を待つ")
        && (said & (SOMEONE | NOUN)) == 0) // 去门口等我
      return v.drop(4).append(text("待[ま]っていてください", 'v'));
    if (v != null && v.writing.endsWith("一緒にいる") && !_question)
      return conjugate(v, 'm').append("ます").with_kind('v'); // 我们在一起
    // 在图书馆学习 is usually about what is happening
    boolean here = said == 0 && t.length() > 2 && t.charAt(0) == '在'
        && "这那".indexOf(t.charAt(1)) != -1; // 在这里下车
    if (v != null
        && (t.charAt(0) == '在' && ((!_question && !v.asks && !here) || is_lasting(v))
          || v.writing.endsWith("住む")))
      return conjugate(v, 't').append("います").with_kind('v');
    if (v != null && is_gift_for_me(v) && (said & (SOMEONE | NOUN)) == 0)
      return v.drop(3).append("ください").with_kind('v'); // 再给我点时间
    if (v != null && favor(v) != null)
      return ((said & (SOMEONE | NOUN)) != 0 && !_line.startsWith("现在就"))
          ? conjugate(favor(v), 'm').append(t.charAt(0) == '教' ? "ます" : "ました").with_kind('v')
        : favor(v).drop(3).append("ください").with_kind('v'); // 帮助我
    if (v != null && !_question && !v.asks && is_wanted(v) && !v.writing.endsWith("ている"))
    {
      if (_someone && (said & SOMEONE) != 0)
        return conjugate(v, 't').append("います").with_kind('v'); // 有人敲门
      boolean to_you = (said & LISTENER) != 0
          && (said & (TIME | ADVERB | ASKED | TOPIC)) == 0; // 你坐下
      if (to_you && is_lasting(v))
        return conjugate(v, 't').append("います").with_kind('v');
      if ((to_you || (said == 0 && is_order(t, v))) && !v.writing.startsWith("本当に")
          && !_end.startsWith("呢"))
      {
        if (v.writing.startsWith("あなたの")) // 说你的名字
          v = new Text(v.writing.substring(4), v.reading.substring(4), v.kind, v.asks);
        return conjugate(v, 't').append("ください").with_kind('v');
      }
    }
    // 你来做什么, 你在这里做什么
    if (v != null && v.asks && t.charAt(0) == '来' && v.writing.endsWith("に来る"))
      return v.drop(2).append(text("来[き]たんですか", 'v'));
    if (v != null && v.asks && t.charAt(0) == '在' && t.endsWith("什么"))
      return conjugate(v, 't').append("います").with_kind('v');
    if (v != null && (v.asks || (said & ASKED) != 0) && is_about_me(said))
      return conjugate(v, 'b').append("いいです").with_kind('w'); // 我吃什么
    if (v != null && _end.startsWith("呢") && !v.asks && is_wanted(v) && (said & ASKED) == 0
        && !v.writing.endsWith("ている"))
      return conjugate(v, 't').append("います").with_kind('v'); // 我吃饭呢
    if (v != null)
      return conjugate(v, 'm').append("ます").with_kind('v');
    Text a = adjective(t);
    return (a == null) ? null : a.append("です").with_kind('d');
  }

  /** 我几点去, 我穿什么 are questions about what I should do. */
  boolean is_about_me(int said)
  {
    return _line.contains("我") && !_line.contains("我们") && !_line.contains("为")
        && (said & NOT_YOU) != 0
      && (said & (SOMEONE | NOUN | TOPIC | LISTENER)) == 0 && !_past;
  }

  /** 多喝水 after 要: 飲んでください */
  static boolean is_advice(String t)
  {
    if (t.length() > 1 && t.charAt(0) == '多')
      return "少久大长远高重快好么".indexOf(t.charAt(1)) == -1; // 多少
    for (String s : JapaneseRules.ADVICE)
      if (t.startsWith(s))
        return true;
    return false;
  }

  /** 跟我说话, 来这儿, 看那边, 开门啊: said to someone although there is no 请. */
  boolean is_order(String t, Text v)
  {
    for (String s : new String[]{ "私と", "私を", "私に", "私の話", "私の言葉" })
      if (v.writing.startsWith(s))
        return true;
    return ((t.startsWith("来") || t.startsWith("看")) && t.length() > 1
        && "这那我".indexOf(t.charAt(1)) != -1)
      || (t.startsWith("把") && !t.endsWith("你") && !t.endsWith("您")) // 把钱给他
      || ((t.startsWith("给他") || t.startsWith("给她")) && v.writing.endsWith("をあげる")) // 给他点时间
      || t.startsWith("来帮") || _end.startsWith("啊") || _end.startsWith("呀")
      || (v.writing.startsWith("あなたの")
          && "说用拿带关穿脱放举张闭写改交".indexOf(t.charAt(0)) != -1);
  }

  /** 在日本工作吗 but not 在这儿脱鞋吗. */
  static boolean is_lasting(Text v)
  {
    for (String s : JapaneseRules.LASTING)
      if (v.writing.endsWith(s))
        return true;
    return false;
  }

  /** Only with the patterns for these [kinds] of words. With [object], the
      verb must be alone. */
  Text with_pattern(String t, int said, String kinds, Text object)
  {
    String moved = (object == null) ? move_aspect(t) : t;
    Pattern[] patterns = PATTERNS_BY_START.get(t.charAt(0));
    patterns = (moved.charAt(0) != t.charAt(0)) ? PATTERNS : (patterns == null) ? PATTERNS_BY_START.get('\0') : patterns;
    for (Pattern p : patterns)
    {
      if (kinds.indexOf(p.kind) == -1
          && !(kinds.equals("N") && p.kind == 'n' && p.prefix.length() == 0))
        continue;
      if ((p.command && (said & NOT_YOU) != 0)
          || ((said & NOUN) != 0 && p.kind == 'n' && p.prefix.length() == 0)
          || ((said & ~BEGUN) != 0 && p.command && p.form == 'l')
          || (p.after_question && (said & ASKED) == 0) || (_any && !is_any(p.prefix))
          || ((said & THING) != 0 && p.kind == 'n' && !p.existence
              && p.after.writing.startsWith("は")))
        continue;
      String s = p.match((p.kind == 'v') ? moved : t, _question);
      if (s == null || (p.prefix.length() == 1 && !can_divide(t)))
        continue;
      if (p.kind == 'v' && p.prefix.endsWith("要") && s.length() > 1
          && "点些个杯份".indexOf(s.charAt(0)) != -1)
        continue; // 想要点钱
      if (p.prefix.equals("想") && s.charAt(0) == '想')
        continue; // 想想办法
      Text r = (p.kind == 'v') ? apply_to_verb(p, s, object, said)
        : (p.kind == 'a') ? apply_to_adjective(p, s, said) : apply_to_noun(p, s);
      if (r != null && (said & (_question ? SOMEONE | NOUN : SOMEONE | NOUN | LISTENER)) != 0
          && (said & THING) == 0 && r.kind == 'e' && !r.asks
          && r.writing.endsWith("があります") && is_owned(s))
        r = r.drop(5).append(text("を持[も]っています", 'd'));
      if (r != null && (said & (NOUN | SOMEONE)) != 0 && p.kind == 'n'
          && p.after.writing.startsWith("は") && p.after.writing.contains("好き"))
        r = new Text(r.writing.replace("は好き", "が好き"), r.reading.replace("はすき", "がすき"),
            r.kind, r.asks);
      if (r != null && _question && p.prefix.startsWith("没") && p.kind == 'n'
          && (said & (SOMEONE | NOUN)) == 0
          && (r.writing.endsWith("がありません") || r.writing.endsWith("がいません")))
        r = r.drop(r.writing.endsWith("がいません") ? 5 : 6).append(r.writing.endsWith("がいません")
            ? "はいないんですか" : "はないんですか");
      if (r != null)
        return r;
    }
    return null;
  }

  /** Whether the first character is not a part of a word: 要求, 得到. 想出去 is
      not about 想出 because there is a word after 想. */
  boolean can_divide(String t)
  {
    if (t.length() < 3 || "不没别是有再".indexOf(t.charAt(0)) != -1)
      return true;
    return !is_word_start(t.substring(0, 2)) || is_word_start(t.substring(1));
  }

  Text apply_to_verb(Pattern p, String s, Text object, int said)
  {
    Text v;
    if ((p.suffix.equals("的") && p.prefix.endsWith("是") && s.charAt(0) == '给') // 这是给妈妈的
        || (p.command && p.suffix.startsWith("一下")
            && (s.startsWith("给你") || s.startsWith("给大家")))) // 给你介绍一下
      return null;
    if (object == null)
      v = verb(s);
    else
    {
      v = object_verb(s, _object);
      v = (v == null || !v.writing.startsWith("を")) ? null : object.append(v);
    }
    if (object == null && p.suffix.startsWith("掉") && verb(s + "掉") != null)
      v = verb(s + "掉"); // 跑掉了
    if (object == null && s.equals("想") && p.suffix.startsWith("过"))
      v = text("考[かんが]える", '1'); // 我想过了
    if (object == null && s.equals("跑") && p.suffix.equals("了") && p.prefix.length() == 0
        && !_question && (said & (SOMEONE | NOUN)) != 0)
      v = text("逃[に]げる", '1'); // 小偷跑了
    if (object == null && p.before.writing.equals("どうして") && p.form == 'd'
        && CONDITIONS.containsKey(s))
      v = CONDITIONS.get(s); // 为什么生气
    if (object == null && p.form == 'c' && (s.startsWith("看见") || s.startsWith("看到")))
    {
      Text seen = (s.length() == 2) ? text("", 'x') : noun(s.substring(2));
      v = (seen == null) ? null
          : (s.length() == 2 ? seen : seen.append("が")).append(text("見[み]える", '1'));
    }
    if (v == null || (v.writing.endsWith("ている") && p.form != 'd'))
      return null;
    // 快去拿伞
    if (p.prefix.endsWith("去") && p.before.writing.equals("早く")
        && ends_with(v, JapaneseRules.FETCHED))
      return p.before.append(conjugate(v, 't')).append("きてください").with_kind('v');
    if (v.writing.equals("やる") && p.form == 'c')
      v = text("する", 's'); // 不能做
    if (p.suffix.equals("过") && v.reading.endsWith("しぬ"))
      return null;
    // 我不用告诉你
    if (p.after.writing.equals("なくてもいいです") && _line.startsWith("我")
        && (_line.endsWith("你") || _line.endsWith("您")))
      return null;
    // 爱死, 记得住
    if (s.length() == 1
        && ((p.prefix.endsWith("爱") && "死到上过得".contains(s))
          || (p.before.writing.equals("忘れずに") && s.equals("住"))))
      return null;
    // 为什么这么做, 不要那么做
    if ((v.writing.equals("こうする") || v.writing.equals("そうする"))
        && ((p.form == 'n' && !p.after.writing.startsWith("ないと"))
          || (p.form == 'c' && p.after.writing.startsWith("ません"))
          || p.before.writing.startsWith("どうして") || p.after.writing.equals("はいけません")
          || p.after.writing.startsWith("べき")))
      v = v.writing.equals("こうする") ? text("こんなことをする", 's')
          : text("そんなことをする", 's');
    // 昨天为什么不来
    if (_past && p.before.writing.startsWith("どうして") && object == null)
    {
      if (p.form == 'd' && p.after.writing.startsWith("んです"))
        return p.before.append(conjugate(v, 'a')).append(p.after).with_kind('v');
      if (p.form == 'n' && p.after.writing.startsWith("ないんです"))
        return p.before.append(conjugate(v, 'n')).append("なかったんですか").with_kind('v');
    }
    if (v.asks && is_about_me(said) && p.after.writing.equals("ます") && p.form == 'm'
        && p.before.writing.length() == 0)
      return conjugate(v, 'b').append("いいです").with_kind('w'); // 我要做什么
    if (p.before.writing.equals("どうやって") && p.form == 'm' && p.after.writing.startsWith("ます")
        && is_about_me(said) && !v.writing.equals("する") && !v.writing.equals("やる"))
      return p.before.append(conjugate(v, 'b')).append("いいですか").with_kind('w'); // 我怎么去
    if (v.asks && p.after.writing.equals("ほうがいいです") && p.form == 'a') // 该吃什么
      return conjugate(v, 'b').append("いいです").with_kind('w');
    if (p.form == 't' && p.prefix.endsWith("在") && starts_with_time(s))
      return null;
    // 不担心, 学习怎么样
    if (object == null && ((p.prefix.equals("不") && CONDITIONS.containsKey(s))
          || (p.after.writing.equals("のはどうですか") && noun(s) != null)))
      return null;
    if (p.suffix.equals("过") && p.after.writing.equals("ことがあります")
        && (_someone || ends_with(v, JapaneseRules.SAID)))
      return p.before.append(conjugate(v, 'm')).append("ました").with_kind('v');
    if (p.suffix.equals("过") && p.after.writing.equals("ことがあります") && (said & TIME) != 0)
      for (String s2 : JapaneseRules.THAT_DAY)
        if (_line.contains(s2))
          return p.before.append(conjugate(v, 'm')).append("ました").with_kind('v');
    // 没见过
    if (p.prefix.startsWith("没") && v.writing.endsWith("ことがある"))
      return v.drop(2).append("ありません").with_kind('v');
    // 最好吃 is not 最好, 打断一下 is what I will do
    if ((p.prefix.equals("最好") && adjective("好" + s) != null)
        || (p.prefix.equals("准备") && VERBS_IN_SENTENCES.containsKey("准备" + s)) // 准备考试
        || (p.command && p.suffix.startsWith("一下")
            && JapaneseRules.OWN_ACTIONS.contains(" " + s + " ")))
      return null;
    boolean request = p.after.writing.contains("ください")
        || p.after.writing.startsWith("ましょう");
    if (request && !is_wanted(v) && !(p.form == 'n' && is_avoided(v)))
      return (p.suffix.equals("吧") && v.reading.endsWith("わかる"))
          ? v.append("でしょう").with_kind('d') : null;
    if (v.asks && (request || p.after.writing.startsWith("ところ")))
      return null;
    if (v.writing.startsWith("私") && p.after.writing.startsWith("ましょう"))
      return null;
    if (p.prefix.length() == 0 && p.suffix.equals("吧") && p.after.writing.startsWith("ましょう")
        && ends_with(v, JapaneseRules.ADVISED))
      return conjugate(v, 't').append("ください").with_kind('v');
    // 别弄丢了
    if (p.before.writing.equals("もう") && p.form == 'n' && is_avoided(v)
        && p.after.writing.equals("ないでください"))
      return conjugate(v, 'n').append(p.after).with_kind('v');
    // 要下雨了, 我要吐了
    if ((p.before.writing.equals("そろそろ") || p.before.writing.equals("もうすぐ"))
        && p.after.writing.equals("ます")
        && ends_with(v, JapaneseRules.NEARLY))
      return conjugate(v, 'm').append("そうです").with_kind('d');
    // 我要开枪了
    if (p.before.writing.equals("そろそろ") && p.prefix.equals("要")
        && p.after.writing.equals("ます")
        && !v.asks && !ends_with(v, JapaneseRules.SOON))
      return conjugate(v, 'm').append("ますよ").with_kind('v');
    // 你能来接我吗
    if (_question && p.form == 'c' && (said & NOT_YOU) == 0 && for_me(v) > 0)
      return conjugate(without_me(v), 't').append("もらえます").with_kind('v');
    if (p.after.writing.startsWith("くれました") && v.writing.indexOf('が') != -1)
      return null; // 公司给我发工资了
    if (is_gift_for_me(v))
    {
      String after = p.after.writing;
      if (after.startsWith("くれて")) // 谢谢你给我机会
        return p.before.append(conjugate(v, 't')).append(after.substring(3)).with_kind('v');
      if (after.startsWith("くださ") || after.startsWith("ましょう") || after.startsWith("もらえ")
          || p.form == 'c')
        return (p.form == 'n') ? null : p.before.append(v.drop(3)).append(after.startsWith("もらえ")
            || (p.form == 'c' && _question) ? "もらえます" + (after.endsWith("か") ? "か" : "")
            : "ください").with_kind('v'); // 给我个机会吧, 能给我钱吗
    }
    Text favor = favor(v);
    if (favor != null && p.prefix.equals("就") && p.after.writing.equals("ます")
        && (said & (SOMEONE | NOUN | LISTENER)) == 0)
      return favor.drop(3).append("ください").with_kind('v'); // 就打给我
    if (favor != null && request && v.writing.startsWith("私に"))
      v = without_me(v); // 快还给我
    // 谢谢你等我, 麻烦告诉我
    if (favor != null && p.form == 't'
        && (p.after.writing.startsWith("くれ") || p.after.writing.startsWith("いただけ")
          || p.after.writing.startsWith("もらえ")))
      return p.before.append(conjugate(without_me(v), 't')).append(p.after).with_kind('v');
    if (favor != null && !request)
    {
      if (p.after.writing.startsWith("たい") || p.after.writing.startsWith("もい")
          || p.after.writing.startsWith("もら")
          || p.after.writing.startsWith("ないとい"))
        return null;
      return p.before.append(conjugate(favor,
            (p.form == 'c') ? 'm' : p.form)).append(p.after).with_kind('v');
    }
    if (v.asks && (p.after.writing.startsWith("よう") || p.after.writing.startsWith("ほうが")))
      return null;
    if (p.after.writing.startsWith("たい") && !is_wanted(v)
        && (!v.reading.endsWith("になる") || v.reading.endsWith("やすみになる")))
      return null;
    if (p.after.writing.startsWith("ましょう") && v.reading.endsWith("くる") && v.is("k"))
      return p.before.append(conjugate(v, 't')).append("ください").with_kind('v'); // 回来吧
    boolean only_do = v.writing.equals("する") || v.writing.equals("やる");
    if (only_do && p.after.writing.startsWith("終わ"))
      return p.before.append(p.after).with_kind('v'); // 做完了
    // 怎么突然问这个
    if (p.before.writing.equals("どうやって"))
      for (String adverb : JapaneseRules.ADVERBS_AFTER_HOW)
        if (s.startsWith(adverb))
          return (v.asks || p.form != 'm') ? null
              : text("どうして", 'x').append(v).append("んですか").with_kind('v');
    // 怎么做
    if (p.before.writing.equals("どうやって") && only_do)
      return text(p.suffix.equals("的") ? "どうや" : "どう", 'x')
        .append(p.suffix.equals("的") ? text("った", 'x') : conjugate(text("する", 's'), p.form))
        .append(p.after).with_kind('v');
    // 怎么不一样
    if (p.after.writing.equals("ますか") && p.before.writing.equals("どうやって")
        && s.charAt(0) == '不')
      return text("どうして", 'x').append(v).append("んですか").with_kind('v');
    if (p.prefix.equals("不敢") && s.startsWith("相信"))
      return null;
    // 他是卖鱼的 is what he does for a living
    if (p.prefix.equals("是") && p.suffix.equals("的") && "来去到回坐".indexOf(s.charAt(0)) == -1
        && verb_with_object(s) != null)
      return null;
    // 没计划: 計画がありません
    Text word = lookup(s);
    if (p.prefix.startsWith("没") && word != null && word.kind == 'z')
      return null;
    // 没忘, 没生气: that's how it is now
    if (p.prefix.startsWith("没") && p.suffix.length() == 0 && p.form == 'm'
        && p.after.writing.equals("ませんでした") && !_past && (said & TIME) == 0
        && ends_with(v, JapaneseRules.NOT_SO))
      return p.before.append(conjugate(v, 't')).append("いません").with_kind('v');
    if (p.prefix.endsWith("会") && p.prefix.indexOf('不') == -1 && p.after.writing.equals("ます")
        && v.reading.endsWith("しぬ") && !_question)
      return p.before.append(conjugate(v, 't')).append("しまいます").with_kind('v'); // 会死的
    if (p.before.writing.equals("もう") && p.after.writing.startsWith("ました")
        && (!is_wanted(v) || v.writing.equals("泣く") || v.writing.equals("笑う")
            || (s.length() > 1 && "见到".indexOf(s.charAt(1)) != -1
              && "看听遇碰见感收".indexOf(s.charAt(0)) != -1)))
      return conjugate(v, p.form).append(p.after).with_kind('v');
    if ((p.prefix.equals("会") || p.prefix.equals("不会")) && p.suffix.length() == 0
        && (s.length() > 1 || s.equals("做") || JapaneseRules.SHORT_SKILLS.indexOf(s) != -1)
        && s.indexOf('给') == -1 && !s.endsWith("电话")
        && (JapaneseRules.SKILLS.indexOf(s.charAt(0)) != -1 || s.equals("走路")
          || JapaneseRules.LEARNED_SKILLS.contains(" " + s + " "))
            && !(s.length() > 1 && s.charAt(0) == '做' && !v.writing.contains("作")))
      return potential(v).append((p.prefix.length() == 1) ? "ます" : "ません").with_kind('w');
    // 别忘了拿伞
    if (p.before.writing.equals("忘れずに") && v.writing.endsWith("を取る"))
      v = take_along(v);
    // 这个怎么吃: the object is what it is about
    if (object != null && v.writing.startsWith(object.writing + "を")
        && (p.before.writing.length() > 0 || p.after.writing.contains("ません")
            || p.after.writing.startsWith("ない")))
    {
      int n = object.writing.length() + 1;
      Text action =
          new Text(v.writing.substring(n), v.reading.substring(object.reading.length() + 1), v.kind,
          v.asks);
      return object.append("は").append(p.apply(action,
            p.is_rule ? 'w' : 'v')).with_asks(object.asks || v.asks);
    }
    // 明天会下雨, 他会来的
    if (p.prefix.endsWith("会") && p.prefix.indexOf('不') == -1 && p.after.writing.equals("ます")
        && !_question && !v.asks
        && (!is_wanted(v) || (said & (SOMEONE | NOUN | LISTENER)) != 0)
            && p.before.writing.length() == 0 && (said & ADVERB) == 0
            && !_line.contains("都会") && !_line.contains("总会"))
      return ((said & LISTENER) != 0)
          ? conjugate(v, 'm').append("ます").with_kind('v') // 你会后悔的
        : v.append("でしょう").with_kind('v');
    // 我去上班了 is said when leaving
    if (p.prefix.length() == 0 && p.suffix.equals("了") && p.after.writing.equals("ました")
        && s.charAt(0) == '去'
        && !_line.contains("去了") && JapaneseRules.LEAVING.contains(" " + s.substring(1) + " ")
            && v.reading.endsWith("にいく")
            && (said & (TIME | TOPIC | LISTENER | SOMEONE | NOUN | ADVERB)) == 0)
      return conjugate(v, 't').append("きます").with_kind('v');
    return p.apply(v, p.is_rule ? 'w' : 'v');
  }

  static boolean ends_with(Text v, String[] readings)
  {
    for (String s : readings)
      if (v.reading.endsWith(s))
        return true;
    return false;
  }

  /** 傘を取る: 傘を持っていく */
  static Text take_along(Text v)
  {
    return new Text(v.writing.substring(0, v.writing.length() - 2) + "持っていく",
        v.reading.substring(0, v.reading.length() - 2) + "もっていく", '5', v.asks);
  }

  /** お金をくれる, 五分くれる, but not 待ってくれる. */
  static boolean is_gift_for_me(Text v)
  {
    return v.writing.endsWith("くれる") && !v.writing.endsWith("てくれる")
      && !v.writing.endsWith("でくれる");
  }

  /** 告诉我, 等我: 教えてくれる, 待ってくれる. */
  static Text favor(Text v)
  {
    if (for_me(v) > 0 || v.writing.equals("私の世話をする"))
      for (String s : JapaneseRules.FAVORS)
        if (v.reading.endsWith(s))
          return conjugate(without_me(v), 't').append("くれる").with_kind('1');
    return null;
  }

  /** 私を待つ: 待つ */
  static Text without_me(Text v)
  {
    int n = Math.max(2, for_me(v));
    return new Text(v.writing.substring(n), v.reading.substring(n == 2 ? 4 : 7), v.kind, v.asks);
  }

  /** The length of 私を or 私たちに at the beginning. [0] if there is none. */
  static int for_me(Text v)
  {
    for (String s : new String[]{ "私を", "私に", "私たちを", "私たちに" })
      if (v.writing.startsWith(s))
        return s.length();
    return 0;
  }

  /** Whether someone can decide to do it. */
  static boolean is_wanted(Text v)
  {
    for (String s : JapaneseRules.WANTED) // 走る is not 知る
      if (v.writing.endsWith(s) && !v.writing.contains("風邪"))
        return true;
    for (String s : JapaneseRules.NOT_WANTED)
      if (v.reading.endsWith(s))
        return false;
    return true;
  }

  /** 别迟到: nobody wants it but one can take care that it doesn't happen. */
  static boolean is_avoided(Text v)
  {
    for (String s : JapaneseRules.AVOIDED)
      if (v.reading.endsWith(s))
        return true;
    return false;
  }

  Text apply_to_adjective(Pattern p, String s, int said)
  {
    Text a = CONDITIONS.get(s);
    // 有点累: 疲れています
    boolean very = _question && p.prefix.equals("很"); // 很冷吗: 寒いですか
    if (a != null)
      return (p.form == 'd' && p.after.writing.equals("です"))
          ? (very ? a : p.before.append(a)).drop(1).append("ます").with_kind('d')
        : (p.form == 'n' && p.after.writing.equals("です"))
            ? p.before.append(a.drop(1)).append("ません").with_kind('d') : null;
    boolean body = (said & (SOMEONE | NOUN | LISTENER | NOT_YOU)) != 0
      && (said & (THING | PLACE)) == 0;
    a = body ? about_body(s, adjective(s)) : adjective(s);
    if (a == null || (s.charAt(0) == '不' && p.after.writing.startsWith("見え")))
      return null;
    if (very)
      return a.append("です").with_kind('d');
    if (p.before.writing.equals("とても") && JapaneseRules.ABSOLUTE.contains(" " + a.writing + " "))
      return a.append(p.after).with_kind('d'); // 非常完美
    if (p.prefix.equals("多") && "远长高大快重深厚宽".contains(s))
      return text("どのくらい", 'x').append(a).append("です").with_kind('d').asking(); // 多远
    if (p.after.writing.startsWith("すぎ") // 太无奈了, 太神奇了
        && (is_negation(a.reading)
          || (p.prefix.equals("太") && JapaneseRules.EXCLAIMED.contains(" " + s + " "))))
      return p.before.append(text("本当[ほんとう]に", 'x')).append(a).append("です").with_kind('d');
    return p.apply(a, 'd');
  }

  /** A person who is 高 is 背が高い. */
  static Text about_body(String zh, Text a)
  {
    return zh.equals("高") ? text("背[せ]が高[たか]い", 'i')
      : zh.equals("矮") ? text("背[せ]が低[ひく]い", 'i')
      : zh.equals("黑") ? text("肌[はだ]が黒[くろ]い", 'i')
      : zh.equals("白") ? text("肌[はだ]が白[しろ]い", 'i') : a;
  }

  /** Also 骗子 and 白痴. */
  static boolean is_person_like(String t)
  {
    for (String s : JapaneseRules.INSULTS)
      if (t.endsWith(s))
        return true;
    return is_living(t);
  }

  /** 他有车 */
  static boolean is_owned(String t)
  {
    if (is_living(t))
      return false;
    for (String s : JapaneseRules.NOT_OWNED)
      if (t.endsWith(s))
        return false;
    return true;
  }

  Text apply_to_noun(Pattern p, String s)
  {
    if (p.suffix.indexOf('得') == 1 && (is_person(s) || is_living(s)))
      return null; // 你唱得真好
    if (p.prefix.equals("给你") && verb(s) != null && (lookup(s) == null || !lookup(s).is("n")))
      return null; // 给你打电话
    if (p.before.writing.endsWith("全部") && p.prefix.endsWith("是")
        && (is_person_like(s) || _line.startsWith("每")))
    {
      Text who = noun(s); // 都是好人, 每天都是晴天
      return (who == null) ? null : text(is_person_like(s) ? "みんな" : "",
          'x').append(who).append("です").with_kind('d');
    }
    // 有二十个人, 我有一百块
    Text many_people = (p.existence && p.prefix.endsWith("有") && p.suffix.length() == 0)
        ? amount(s) : null;
    if (many_people != null && !many_people.asks)
      return many_people.writing.endsWith("人") ? many_people.append("います").with_kind('e')
        : "元円ル".indexOf(many_people.writing.charAt(many_people.writing.length() - 1)) != -1
          ? many_people.append("あります").with_kind('e') : null;
    // 需要两个小时
    if (amount(s) != null)
      return (p.after.writing.startsWith("が必要")
          || (p.after.writing.startsWith("をくだ") && p.prefix.endsWith("要")))
        ? amount(s).append((s.endsWith("次") || s.endsWith("遍")) ? text("必要[ひつよう]です", 'd')
            : text("かかります", 'd')) : null;
    // 有两只猫, 我要两杯咖啡, 三张票多少钱
    Text[] count = counted(s, false);
    if (count != null)
    {
      String after = p.after.writing;
      if (after.startsWith("はいくら"))
        return count[1].asks ? null : count[0].append(count[1]).append(p.after).with_kind('d');
      if (!after.startsWith("をください") && !after.equals("があります")
          && !after.startsWith("が欲") && !after.startsWith("が必要"))
        return null;
      if (count[1].asks && !p.existence)
        return count[0].append("は").append(count[1]).append(text("必要[ひつよう]です",
              'd')); // 要几个苹果
      Text many = p.before.append(count[0]).append(after.substring(0, 1)).append(count[1]);
      many = many.append(after.equals("があります") && is_living(s) ? "います"
          : "").append((after.equals("があります") && is_living(s)) ? text("", 'e')
          : new Text(after.substring(1), p.after.reading.substring(1), p.existence ? 'e' : 'd',
              false));
      return many;
    }
    // 签证下来了 is not about what is below
    if (p.suffix.startsWith("来") && s.length() > 1
        && "上下进出回过起".indexOf(s.charAt(s.length() - 1)) != -1)
      return null;
    // 没有电力的世界, 有你的地方
    if (is_with_or_without(p.prefix + s))
      return null;
    // 你们有聊天吗
    if (p.prefix.equals("有") && _question && VERBS_IN_SENTENCES.containsKey(s) && lookup(s) != null
        && !lookup(s).is("n"))
      return conjugate(verb(s), 'm').append("ました").with_kind('v');
    // 还有一个问题
    String another = null;
    if (p.prefix.equals("还有") && (s.startsWith("一") || s.startsWith("个")) && s.length() > 2
        && !strip_quantity(s).equals(s))
      s = another = strip_quantity(s);
    if (p.after.writing.startsWith("をください") || p.after.writing.startsWith("が欲")
        || p.after.writing.startsWith("が必要")
        || (p.after.writing.equals("があります") && s.charAt(0) != '点'))
      s = strip_quantity(s);
    if (p.prefix.equals("还有") && s.equals("一个人"))
      return text("もう一人[ひとり]います", 'e');
    if (p.prefix.endsWith("是") && s.equals("一个人"))
      return text("一人[ひとり]", 'n').append(p.after).with_kind('d');
    if (p.prefix.endsWith("是")) // 他是个医生
      s = s.equals("个人") ? "人"
          : strip_quantity(s.startsWith("一名") ? s.replace("一名", "一位") : s);
    if ((p.prefix.equals("没") || p.prefix.equals("没有")) && p.suffix.length() == 0
        && s.equals("人"))
      return text("誰[だれ]もいません", 'e');
    if (p.prefix.equals("有什么") && s.equals("东西"))
      return text("何[なに]があります", 'e').asking();
    boolean at = p.after.writing.startsWith("に") && !p.after.writing.startsWith("に興味")
        && !p.after.writing.startsWith("にあげる");
    Text n = at ? place(s) : noun(s);
    if (at && n != null && !n.asks && !is_location(s))
      return null;
    if (n != null && is_person(s) && p.after.writing.startsWith("が分か"))
      n = n.append(text("の言[い]うこと", 'n'));
    if (n == null && p.prefix.endsWith("是") && s.length() > 1)
    {
      n = lookup(s);
      n = (n != null && n.kind == 'y') ? n.with_kind('n') : null;
    }
    if (n == null || (p.after.writing.startsWith("と言") && !JapaneseNames.is_name(s)))
      return null;
    if (p.after.writing.startsWith("を家") && s.startsWith("我"))
      return _line.startsWith("送") ? text("家[いえ]まで送[おく]ってください", 'd') : null;
    if (!is_living(s) && (p.after.writing.startsWith("を家") || p.after.writing.startsWith("を探")))
      return null;
    if (p.before.writing.equals("これは") && JapaneseNames.is_name(s))
      return text("こちらは", 'x').append(n).append("です").with_kind('d');
    if (p.after.writing.startsWith("をください") || p.after.writing.startsWith("が欲")
        || p.after.writing.startsWith("はいり"))
    {
      Text word = lookup(s);
      if (is_living(s) || is_place(s) || (word != null && word.is("sz")))
        return null; // 你来开车
    }
    if ((n.asks && p.after.writing.equals("がなくなりました")) // 没什么了
        || ((p.after.writing.startsWith("はいくら") || p.after.writing.startsWith("へはどう"))
            && is_living(s)) // 你要多少钱, 我怎么去
        || (_question && p.after.writing.equals("が来ました") && is_person(s))) // 你来了吗
      return null;
    if (s.equals("多少")
        && (p.after.writing.startsWith("をくだ") || p.after.writing.startsWith("が欲")))
      return text("どれくらい必要[ひつよう]です", 'd').asking(); // 你要多少
    if (s.equals("多少") && !p.after.writing.startsWith("です")) // 她知道多少
      return text("どれくらい",
          'n').append((p.after.writing.startsWith("を") || p.after.writing.startsWith("が"))
          ? new Text(p.after.writing.substring(1), p.after.reading.substring(1), 'd', false)
          : p.after)
        .with_kind(p.existence ? 'e' : 'd').asking();
    if (p.prefix.equals("还有") && another != null)
    {
      Text more =
          text(is_animal(s) ? "もう一匹[いっぴき]" : is_living(s) ? "もう一人[ひとり]"
          : "もう一[ひと]つ", 'x');
      more = p.apply(more.append(n), 'e');
      return is_living(s) ? living(more) : more;
    }
    if (n.asks && p.after.writing.startsWith("をくだ"))
      return n.append(text("が欲[ほ]しいです", 'd'));
    boolean event = p.after.writing.startsWith("が始") || p.after.writing.startsWith("が終")
        || p.after.writing.startsWith("が壊");
    if (event && s.equals("现在")) // 现在结束了
      return text(p.after.writing.startsWith("が始") ? "始[はじ]まりました"
          : "もう終[お]わりました", 'v');
    // 昨天来了, 今天坏了: a time is not what came or broke
    Text time = beginning(s);
    if (time != null && time.kind == 't'
        && (event || p.after.writing.equals("が来ました") || p.after.writing.equals("がなくなりました"))
        && !JapaneseRules.TIMES_LIKE_THINGS.contains(" " + s + " "))
      return null;
    if (event && is_living(s))
      return null; // 你完了
    // 爱我女儿, 喜欢你
    if (p.after.writing.equals("が好きです") && p.prefix.endsWith("爱") && is_living(s) && !n.asks
        && !is_animal(s))
      return n.append(text("を愛[あい]しています", 'd'));
    if ((p.after.writing.startsWith("が好き") || p.after.writing.startsWith("は好き")
          || p.after.writing.startsWith("が心配"))
        && is_person(s) && "这那".indexOf(s.charAt(0)) == -1)
      n = n.append("のこと");
    // 她吉他弹得很好 is not about her guitar
    if (p.after.writing.contains("上手") && lookup(s) == null)
      return null;
    if (p.prefix.equals("还有")
        && (is_person(s) || (is_living(s) && "我你他她".indexOf(s.charAt(0)) != -1)))
      return n.append("もです").with_kind('d'); // 还有你
    if (p.prefix.equals("还有") && (s.charAt(0) == '几' || s.startsWith("多")))
      return null; // 还有几个
    if (p.prefix.equals("有") && p.after.writing.equals("があります") && s.length() > 1
        && s.endsWith("病"))
      return n.append("です").with_kind('d'); // 她有糖尿病
    if (is_person(s) && p.prefix.equals("没有") && p.suffix.length() == 0)
      return null; // 没有你
    if (is_living(s) && p.after.writing.equals("がなくなりました"))
      return n.append("がいなくなりました").with_kind('v');
    if (p.after.writing.equals("のです") && !is_living(s))
      return n.append("です").with_kind('d');
    // 现在在哪, 昨晚在哪里
    Text when = beginning(s);
    if (when != null && when.kind == 't' && p.after.writing.equals("はどこですか"))
      return is_past(s) ? n.append("はどこにいましたか").with_kind('v')
        : n.append("どこですか").with_kind('d');
    if (p.prefix.equals("这是") && !n.asks && is_location(s)) // 这是厨房
      return text("ここは", 'x').append(n).append("です").with_kind('d');
    if (p.prefix.equals("还有") && !n.asks && p.after.writing.equals("があります")
        && !(_question && s.startsWith("更"))) // 还有更大的房间吗
    {
      boolean still = _question; // 还有时间, but 还有手枪
      for (String more : JapaneseRules.STILL_THERE)
        still = still || s.endsWith(more);
      Text left = still ? text("まだ", 'x').append(n).append("があります") : n.append("もあります");
      return is_living(s) ? living(left.with_kind('e')) : left.with_kind('e');
    }
    Text r = p.apply(n, p.existence ? 'e' : 'd');
    return (p.existence && is_living(s)) ? living(r) : r;
  }

  /** 没有电力的世界: 電力のない世界 but 没有你的消息 is about a message. */
  boolean is_with_or_without(String t)
  {
    int of = t.lastIndexOf('的');
    int n = t.startsWith("没有") ? 2 : (t.startsWith("没") || t.startsWith("有")) ? 1 : 0;
    return n > 0 && of > n && JapaneseRules.WHERE_THERE_IS.contains(" " + t.substring(of + 1) + " ")
      && noun(t.substring(n, of)) != null;
  }

  /** Whether one can go there. */
  boolean is_location(String t)
  {
    if (t.equals("这") || t.equals("那") || is_place(t))
      return true;
    for (int i = 0; i < t.length(); i++)
    {
      Text w = lookup(t.substring(i));
      if (w != null)
        return w.kind == 'l';
    }
    return false;
  }

  /** 小狗, 猫咪, 兔子 but not 鸡蛋, 印象 or 烤鸡. */
  static boolean is_animal(String t)
  {
    int last = t.length() - 1;
    if (last > 0 && "子咪儿".indexOf(t.charAt(last)) != -1)
      last--;
    if (last < 0 || JapaneseRules.ANIMALS.indexOf(t.charAt(last)) == -1
        || JapaneseRules.COOKED.indexOf(t.charAt(0)) != -1)
      return false;
    for (String s : JapaneseRules.NOT_ANIMALS)
      if (t.endsWith(s))
        return false;
    return true;
  }

  /** 在这 */
  Text place(String t)
  {
    return noun(t.equals("这") ? "这里" : t.equals("那") ? "那里" : t);
  }

  static Text living(Text t) { return new Text(living(t.writing), living(t.reading), t.kind,
        t.asks); }

  static String living(String s)
  {
    return s.replace("がありま", "がいま").replace("はありま", "はいま")
      .replace("もありま", "もいま").replace("がある", "がいる").replace("がない", "がいない");
  }

  /** 拉面比寿司好吃, 比我高 */
  Text comparison(String t)
  {
    int i = t.indexOf('比');
    if (i == -1)
      return null;
    Text subject = (i == 0) ? null : noun(t.substring(0, i));
    if (i > 0 && subject == null)
      return null;
    for (int j = t.length() - 1; j > i + 1; j--)
    {
      Text other = noun(t.substring(i + 1, j));
      Text a = (other == null) ? null : adjective(t.substring(j));
      if (a == null || other.writing.endsWith("の上"))
        continue;
      String zh = t.substring(j);
      if (is_living(t.substring(i + 1, j)) && (zh.equals("大") || zh.equals("小")))
        a = zh.equals("大") ? text("年上[としうえ]", 'n') : text("年下[としした]", 'n');
      else if (is_living(t.substring(i + 1, j)))
        a = about_body(zh, a);
      Text r = other.append("より").append(a).append("です").with_kind('d');
      return (subject == null) ? r : subject.append("は").append(r);
    }
    return null;
  }

  /** 把门关上, 我把手机丢了 */
  Text with_ba(String t, int said)
  {
    if (t.charAt(0) != '把' && !t.startsWith("帮我把"))
      return null;
    int start = t.indexOf('把') + 1;
    for (int i = t.length() - 1; i > start; i--)
    {
      Text object = noun(t.substring(start, i));
      if (object == null)
        continue;
      String action = t.substring(i);
      boolean done = action.endsWith("了");
      // 我把钥匙忘在家里了
      if ((action.startsWith("忘在") || action.startsWith("落在") || action.startsWith("放在"))
          && action.length() > 3)
      {
        Text place = noun(action.substring(2, action.length() - (done ? 1 : 0)));
        if (place == null)
          continue;
        boolean put = action.charAt(0) == '放';
        Text v =
            place.append("に").append(object).append(put ? text("を置[お]く", '5')
            : text("を忘[わす]れる", '1'));
        if (put && !done && (said & NOT_YOU) != 0)
          return conjugate(v, 'm').append("ます").with_kind('v');
        return conjugate(v,
            (put && !done) ? 't' : 'm').append((put && !done) ? "ください"
            : "ました").with_kind('v');
      }
      for (String s : new String[]{ "一下", "了", "吧" })
        if (action.endsWith(s))
          action = action.substring(0, action.length() - s.length());
      Text v = object_verb(action, t.substring(start, i));
      if (v == null || !v.writing.startsWith("を"))
        continue;
      v = object.append(v);
      if ((said & NOT_YOU) != 0)
        return done ? conjugate(v, 'm').append("ました").with_kind('v') : null;
      return conjugate(v, 't').append((start > 1) ? "もらえますか" : "ください").with_kind('v');
    }
    return null;
  }

  /** A verb with what comes before and after it, in the dictionary form. */
  Text verb(String t)
  {
    if (t.length() == 0)
      return null;
    Text r = VERBS_IN_SENTENCES.get(t);
    if (r != null && !(_person && (t.equals("开门") || t.equals("关门"))))
      return r;
    if (t.length() == 1 && JapaneseRules.SHORT_VERBS.indexOf(t.charAt(0)) == -1)
      return null;
    if (t.equals("开始"))
      return _person ? text("始[はじ]める", '1') : text("始[はじ]まる", '5');
    r = lookup(t);
    if (r == null && t.length() > 2 && t.length() < 5 && "个次顿趟".indexOf(t.charAt(1)) != -1)
    {
      Text v = lookup(t.substring(0, 1) + t.substring(2)); // 打个电话
      if (v != null && v.is(VERB_KINDS))
        return v;
    }
    if (r != null && r.kind != 'p')
    {
      if (r.is("zy"))
        return r.append("する").with_kind('s');
      return r.is(VERB_KINDS) ? r : null;
    }
    if (r == null && contains(t))
      return null;
    r = t.startsWith("多") || t.startsWith("再多") ? _requests.longer(t) : null;
    if (r == null)
      r = _actions.come_and_do(t);
    String short_bit = JapaneseActions.with_a_bit(t);
    if (r == null && short_bit != t)
      return verb(short_bit); // 看下邮件
    int a_bit = t.indexOf("一下");
    if (r == null && (a_bit == 1 || a_bit == 2) && a_bit + 2 < t.length()
        && "吧吗了就再".indexOf(t.charAt(a_bit + 2)) == -1)
      r = _actions.done_a_bit(t.substring(0, a_bit), t.substring(a_bit + 2)); // 查一下地图
    if (r != null)
      return r; // 想多睡一会儿
    boolean again = t.startsWith("再给"); // 再给我五分钟
    Text time = (t.charAt(0) == '给' || again) ? gift_of_time(t.substring(again ? 2 : 1)) : null;
    if (time != null)
      return again ? text("あと", 'x').append(time) : time;
    if (t.charAt(0) == '给' && t.endsWith("次机会")) // 给我一次机会
      return gift(t.substring(1).replace("一次机会", "机会").replace("次机会", "机会"));
    r = verb_with_object(t);
    if (r != null)
      return r;
    int n = t.length();
    // 再试一次, 再睡十分钟
    if (t.charAt(0) == '再')
      for (int i = Math.max(2, n - 5); i < n - 1; i++)
      {
        Text amount = amount(t.substring(i));
        Text v = (amount == null || amount.asks) ? null : verb(t.substring(1, i));
        if (v != null && !v.asks && for_me(v) == 0)
          return (t.endsWith("一次") || t.endsWith("一遍") ? text("もう一度[いちど]", 'x')
              : text("あと", 'x').append(amount)).append(v);
      }
    // 想早点睡
    for (int i = Math.min(MAX_BEGINNING, n - 1); i > 0; i--)
    {
      Text adverb = beginning(t.substring(0, i));
      Text v =
          (adverb == null || !adverb.is("tx") || is_past(t.substring(0, i))
          || adverb.writing.endsWith("、") || is_clock(adverb)) ? null : verb(t.substring(i));
      if (v != null && adverb.writing.equals("どこで") && v.reading.startsWith("ちが"))
        adverb = text("どこが", 'x').asking(); // 哪里不一样
      int me = (v == null) ? 0 : for_me(v);
      if (me > 0) // 晚点打给我
        return new Text(v.writing.substring(0, me), v.reading.substring(0, me == 2 ? 4 : 7), 'x',
            false).append(with_ni(adverb)).append(without_me(v));
      if (v != null && adverb.writing.equals("また") && v.writing.contains("チャンスをくれる"))
        adverb = text("もう一度[いちど]", 'x'); // 再给我一次机会
      if (v != null && !v.writing.equals("知っている")) // 再认识
        return with_ni(adverb).append(v);
    }
    char c = t.charAt(0);
    if (c == '去' || c == '来')
    {
      Text v = going(verb(t.substring(1)), c);
      if (v != null)
        return v;
    }
    int look = t.indexOf('看');
    if (c == '给' && look > 1 && !t.startsWith("给我看") && is_living(t.substring(1, look)))
    {
      Text who = noun(t.substring(1, look));
      String what = t.substring(look + 1);
      for (String s : new String[]{ "看", "一下", "一看" })
        what = what.equals(s) ? "" : what.startsWith("看") ? what.substring(1) : what;
      Text thing = (what.equals("点东西") || what.equals("个东西") || what.equals("样东西"))
          ? text("何[なに]か", 'x')
        : (what.length() == 0) ? text("", 'x') : noun(strip_quantity(what));
      if (who == null || who.asks || thing == null)
        return null;
      if (!thing.writing.equals("何か") && what.length() > 0)
        thing = thing.append("を");
      return ("你您".indexOf(t.charAt(1)) != -1 ? text("", 'x')
          : who.append("に")).append(thing).append(text("見[み]せる", '1'));
    }
    String particle = (c == '在' || c == '用' || c == '坐' || c == '骑') ? "で"
      : (c == '去' || c == '来') ? "へ"
      : (c == '给' || c == '对') ? "に"
      : (c == '和' || c == '跟' || c == '陪') ? "と"
      : (c == '从') ? "から" : null;
    boolean for_me = t.startsWith("给我")
        && !FAMILY.containsKey(t.substring(2, Math.min(3, n)))
        && !is_living(t.substring(2, Math.min(4, n))); // 给我妈打电话
    if (particle != null && !for_me)
      for (int i = n - 1; i > 1; i--)
      {
        if (cuts_word(t, i))
          continue;
        Text place = (c == '在' || c == '去' || c == '来') ? place(t.substring(1, i))
            : noun(t.substring(1, i));
        if (c == '从' && place == null)
          place = place(t.substring(1, i)); // 从这里
        if (c == '从' && i > 2 && "这那哪".indexOf(t.charAt(1)) == -1
            && (t.charAt(i - 1) == '上' || t.charAt(i - 1) == '里')
            && noun(t.substring(1, i - 1)) != null)
          place = noun(t.substring(1, i - 1)); // 从自行车上
        Text word = lookup(t.substring(1, i));
        if (place == null || (c == '在' && word != null && word.is("zs")))
          continue; // 在开会
        boolean living = is_living(t.substring(1, i));
        if (living != ("给对和跟陪".indexOf(c) != -1) && !place.asks)
          continue;
        if ("在去来从".indexOf(c) != -1 && !place.asks && !is_location(t.substring(1, i))
            && !(c == '从' && is_beginning(t.substring(1, i))))
          continue;
        if (c == '给' && t.endsWith("洗澡") && i == n - 2)
          return place.append(text("をお風呂[ふろ]に入[い]れる", '1'));
        Text v = (c == '从' && t.charAt(i) == '到') ? null : verb(t.substring(i)); // 从这里到车站
        if (c == '去' && v != null && v.reading.endsWith("まつ"))
          particle = "で"; // 去外面等
        else if (c == '去' || c == '来')
          v = going(v, c);
        if (v == null || (c == '给' && is_motion(v)))
          continue;
        if (c == '从' && v.writing.equals("出かける"))
          v = text("出[で]る", '1'); // 从这儿出去
        if (particle.equals("と")
            && (v.writing.equals("言う") || v.writing.endsWith("を言う")
              || v.writing.endsWith("を話す")))
          particle = "に";
        if (particle.equals("と") && v.writing.equals("知っている"))
          return null; // 我和他认识
        if (particle.equals("と") && ends_with(v, JapaneseRules.TOLD_TO))
          particle = "に";
        if (c == '在' && v.writing.equals("旅行する"))
          particle = "を";
        for (String s : JapaneseRules.STAYING)
          if (c == '在' && v.reading.endsWith(s) && !v.reading.endsWith("やすむ"))
            particle = "に";
        boolean you = c == '给' && is_you(t.substring(1, i));
        if (c == '给' && (t.endsWith("开门") || t.endsWith("关门")) && i == n - 2) // 给你开门
          v = t.endsWith("开门") ? text("ドアを開[あ]ける", '1') : text("ドアを閉[し]める", '1');
        if (c == '给' && v.writing.equals("買い物をする")) // 给妈妈买东西
          v = text("何[なに]か買[か]う", '5');
        if (c == '给' && is_done_for(v))
          v = conjugate(v, 't').append("あげる").with_kind('1');
        else if (you && !ends_with(v, JapaneseRules.SENT))
          you = false;
        if (you) // 给你打电话
          return v;
        return place.append(particle).append(v);
      }
    Text given = (t.indexOf('给') == -1) ? null : giving(t);
    if (given != null)
      return given;
    if (t.startsWith("回家") && n > 2)
    {
      Text v = verb(t.substring(2));
      if (v != null && !is_motion(v))
        return text("家[いえ]に帰[かえ]って", 'x').append(v);
    }
    Text along = _terse.led(t);
    if (along == null)
      along = _plans.accompany(t);
    return (along == null) ? _terse.one_after_another(t) : along;
  }

  /** 钥匙给我, 钱还没还给他: what is given comes first. */
  Text given(String thing, String rest, int said)
  {
    int give = rest.indexOf('给');
    if (give == -1 || give > 4 || thing.charAt(0) == '把')
      return null;
    if (give == 0 && is_you(rest.substring(1)))
      return noun(thing).append("をどうぞ").with_kind('p');
    for (int i = 0; i <= give; i++)
      if (GIVEN.containsKey(rest.substring(i, give))
          && JapaneseRules.BEFORE_GIVEN.contains(" " + rest.substring(0, i) + " "))
        return sentence(rest.substring(0, i) + "把" + thing + rest.substring(i), said);
    return null;
  }

  static boolean is_done_for(Text v)
  {
    for (String s : JapaneseRules.DONE_FOR)
      if (v.reading.endsWith(s) || v.reading.equals(s.substring(1)))
        return true;
    return false;
  }

  static boolean is_you(String t) { return t.equals("你") || t.equals("您"); }

  /** 打电话给他, 把钱还给他, 给他钱: 彼に電話する, 彼にお金を返す. */
  Text giving(String t)
  {
    int i = t.lastIndexOf('给');
    String who = t.substring(i + 1);
    if (i == 0 && !is_living(who))
      return gift(who);
    Text person = (is_living(who) || who.equals("谁")
          || JapaneseRules.RECEIVERS.contains(" " + who + " ")) ? noun(who) : null;
    if (person == null)
      return null;
    boolean ba = t.charAt(0) == '把';
    String before = t.substring(ba ? 1 : 0, i);
    Text to = is_you(who) ? text("", 'x') : person;
    for (int n = Math.min(2, before.length()); n >= 0; n--) // 还给他, 把钱还给他
    {
      String verb = before.substring(before.length() - n);
      String object = before.substring(0, before.length() - n);
      if (GIVEN.containsKey(verb) && ba == (object.length() > 0))
      {
        Text r = give(to, verb, object);
        if (r != null)
          return r;
      }
    }
    boolean known = lookup(before) != null && before.charAt(0) != '借'; // 送礼物给妈妈
    for (int n = 1; n <= 2 && n < before.length() && !ba && !known; n++) // 还钱给他
    {
      Text r = GIVEN.containsKey(before.substring(0, n)) && !is_living(before.substring(n))
          ? give(to, before.substring(0, n), strip_quantity(before.substring(n))) : null;
      if (r != null)
        return r;
    }
    Text v = (ba || before.length() < 2
          || (JapaneseRules.GIVEN_AFTER.indexOf(before.charAt(0)) == -1 && !known))
        ? null : verb(before.substring(0, 1) + strip_quantity(before.substring(1)));
    return (v == null || v.asks || v.writing.contains("に")) ? null
      : (to.writing.length() == 0) ? v : to.append("に").append(v); // 写信给他
  }

  /** [object] may be empty. */
  Text give(Text to, String verb, String object)
  {
    Text v = GIVEN_WITH.get(verb + object.substring(object.lastIndexOf('的') + 1));
    v = (v == null || object.length() == 0) ? GIVEN.get(verb) : v;
    boolean has_object = v.writing.startsWith("を");
    Text what = (object.length() == 0) ? text("", 'x')
        : (verb.equals("寄") && object.equals("东西")) ? text("荷物[にもつ]", 'n')
        : object.equals("它") ? text("それ", 'n') : noun(object);
    if (what == null || what.asks || (!has_object && object.length() > 0))
      return null;
    if (verb.equals("带") && to.writing.equals("私"))
      v = text("を持[も]ってくる", 'k');
    if (!has_object)
      return (to.writing.length() > 0) ? to.append(v)
        : verb.equals("打") ? text("電話[でんわ]する", 's') : text("あなた", 'n').append(v);
    if (object.length() == 0)
      v = new Text(v.writing.substring(1), v.reading.substring(1), v.kind, false);
    return (to.writing.length() == 0) ? what.append(v) : to.append("に").append(what).append(v);
  }

  /** 给我五分钟, 给他一天时间. */
  Text gift_of_time(String t)
  {
    String time = without_end(without_end(t, "的时间"), "时间");
    for (int i = time.length() - 1; i > 0; i--)
    {
      String who = time.substring(0, i);
      Text amount = is_living(who) ? amount(time.substring(i)) : null;
      if (amount == null || amount.asks || "次遍".indexOf(t.charAt(t.length() - 1)) != -1)
        continue;
      Text person = noun(who);
      return (person == null || person.asks) ? null
        : who.startsWith("我") && who.length() < 3 ? amount.append("くれる").with_kind('1')
        : is_you(who) ? amount.append("あげる").with_kind('1')
        : person.append("に").append(amount).append("あげる").with_kind('1');
    }
    return null;
  }

  /** What comes after 给: 他钱, 妈妈一个苹果. */
  Text gift(String t)
  {
    for (int i = t.length() - 1; i > 0; i--)
    {
      String who = t.substring(0, i);
      String object = strip_quantity(t.substring(i));
      Text what = (!is_living(who) || is_living(object)
            || JapaneseRules.NOT_GIVEN.contains(" " + object + " ")
            || (lookup(object) == null ? verb(object) != null : lookup(object).is("sz15kyiap")))
          ? null : noun(object);
      Text person = (what == null || what.asks) ? null : noun(who);
      if (person == null)
        continue;
      if (object.equals("机会"))
        what = text("チャンス", 'n');
      if (who.equals("我") || who.equals("我们"))
        return what.append(text("をくれる", '1'));
      Text r = what.append(object.equals("钱") ? text("を渡[わた]す", '5') : text("をあげる", '1'));
      return is_you(who) ? r : person.append("に").append(r);
    }
    return null;
  }

  Text verb_with_object(String t)
  {
    for (int i = Math.min(3, t.length() - 1); i > 0; i--)
    {
      String zh = t.substring(i);
      // 吃点什么
      if ((zh.equals("点什么") || zh.equals("些什么") || zh.equals("点东西") || zh.equals("些东西")
            || zh.equals("点儿东西"))
          && bare_verb(t.substring(0, i)) != null)
        return text("何[なに]か", 'x').append(bare_verb(t.substring(0, i)));
      if ((zh.equals("多久") || zh.equals("多长时间") || zh.equals("多少"))
          && OBJECT_VERBS.containsKey(t.substring(0, i)))
      {
        Text v = OBJECT_VERBS.get(t.substring(0, i));
        return (v.writing.length() == 0) ? null
            : text(zh.equals("多少") ? "どれくらい" : "どのくらい",
            'x').append(new Text(v.writing.substring(1), v.reading.substring(1), v.kind,
              false)).asking();
      }
      // 去两次日本, 等两个小时
      int length = starts_with_amount(zh);
      if (length > 0)
      {
        Text amount = amount(zh.substring(0, length));
        String object = zh.substring(length);
        if (object.startsWith("的") && object.length() > 1)
          object = object.substring(1); // 看两个小时的电视
        if (starts_with_adverb(t.substring(0, i))
            || (t.charAt(i - 1) == '说' && !amount.writing.endsWith("回")))
          continue; // 每天睡几个小时, 他说十五秒
        Text v = (object.length() == 0) ? verb(t.substring(0, i))
            : object_verb(t.substring(0, i), object);
        Text o = (object.length() == 0) ? null : noun(object);
        Text whole = (v != null || object.length() == 0) ? null : verb(t.substring(0, i) + object);
        int wo = (whole == null) ? -1 : whole.writing.lastIndexOf('を');
        if (wo > 0 && !whole.asks) // 打三次电话
        {
          int end = whole.writing.length() - wo - 1;
          Text action = whole.drop(end);
          return new Text(action.writing + amount.writing + whole.writing.substring(wo + 1),
              action.reading + amount.reading
                  + whole.reading.substring(whole.reading.lastIndexOf('を') + 1), whole.kind,
                  amount.asks);
        }
        if (whole != null && !whole.asks)
          return amount.append(whole);
        if (v == null || v.asks || v.writing.endsWith("ている")
            || (object.length() > 0 && (o == null || o.asks)))
          continue;
        if (t.substring(0, i).equals("走") && o == null)
          v = text("歩[ある]く", '5');
        int me = for_me(v);
        if (me > 0 && o == null) // 等我二十分钟
          return v.drop(v.writing.length() - me, v.reading.length() - (me == 2 ? 4 : 7))
            .append(amount).append(without_me(v));
        return (o == null) ? amount.append(v)
          : o.append(v.writing.substring(0,
                1)).append(amount).append(new Text(v.writing.substring(1), v.reading.substring(1),
                v.kind, false));
      }
      if (is_quantity(zh) && !zh.endsWith("号线"))
        continue; // 住几晚
      if (t.charAt(0) == '问' && zh.endsWith("问题") && i == 1)
      {
        Text question = text("質問[しつもん]する", 's');
        String who = strip_quantity(zh.substring(0, zh.length() - 2) + "事");
        who = who.equals("事") ? "" : zh.startsWith("你") || zh.startsWith("您") ? ""
            : zh.startsWith("我") ? "我" : zh.startsWith("他") ? "他" : zh.startsWith("她") ? "她"
            : "-";
        return who.equals("-") ? null : who.length() == 0 ? question
            : noun(who).append("に").append(question);
      }
      if (JapaneseRules.GIVING.contains(" " + t.substring(0, i) + " "))
        for (int j = 1; j < zh.length(); j++)
        {
          Text person = is_living(zh.substring(0, j)) ? noun(zh.substring(0, j)) : null;
          Text thing = (person == null || is_living(zh.substring(j))) ? null
              : noun(strip_quantity(zh.substring(j)));
          Text give = (thing == null) ? null : t.startsWith("借") ? text("を貸[か]す", '5')
              : t.startsWith("送") ? text("をあげる", '1')
              : object_verb(t.substring(0, i), strip_quantity(zh.substring(j)));
          if (thing != null && t.startsWith("送我"))
            return thing.append(text("をくれる", '1'));
          if (thing != null && give != null && !person.asks)
            return person.append("に").append(thing).append(give);
        }
      // 买两本书
      Text[] count = counted(zh, false);
      if (count != null)
      {
        Text v = object_verb(t.substring(0, i), zh.substring(2));
        if (v != null && v.writing.startsWith("を") && (!is_living(zh) || is_animal(zh)))
          return count[0].append("を").append(count[1]).append(new Text(v.writing.substring(1),
                v.reading.substring(1), v.kind, false));
        continue;
      }
      zh = strip_quantity(zh);
      Text verb = object_verb(t.substring(0, i), zh);
      Text object = (verb == null) ? null : zh.equals("花") ? text("花[はな]", 'n')
        : ((zh.equals("这") || zh.equals("那"))
            && JapaneseRules.NEED_PLACE.contains(" " + t.substring(0, i) + " ")) ? place(zh)
            : noun(zh);
      if (object == null)
        continue;
      if (JapaneseRules.NEED_PLACE.contains(" " + t.substring(0, i) + " ") && !object.asks
          && !is_location(zh) && !zh.endsWith("号线")
          && !(t.charAt(0) == '去' && JapaneseRules.EVENTS_TO_GO.contains(" " + zh + " ")))
        continue;
      // 等你: 待つ
      if ((zh.equals("你") || zh.equals("您") || zh.equals("你们"))
          && JapaneseRules.WITHOUT_YOU.contains(" " + t.substring(0, i) + " "))
        return new Text(verb.writing.substring(1), verb.reading.substring(1), verb.kind, false);
      return object.append(verb);
    }
    return null;
  }

  /** How [verb] is translated with [object]. Returns [null] if it is not
      known. The translation starts with a particle. */
  static Text object_verb(String verb, String object)
  {
    Text r = OBJECT_VERBS.get(verb);
    if (r == null)
      return null;
    object = object.substring(object.lastIndexOf('的') + 1);
    Text special = OBJECT_VERBS_WITH.get(verb + object);
    if (special == null && is_living(object)
        && !(is_animal(object) && !JapaneseRules.VERBS_WITH_ANIMALS.contains(" " + verb + " ")))
    {
      special = OBJECT_VERBS_WITH.get(verb + "*");
      if (special == null && !JapaneseRules.VERBS_WITH_PEOPLE.contains(" " + verb + " "))
        return null;
    }
    else if (special == null && JapaneseRules.ONLY_WITH_PEOPLE.contains(" " + verb + " ")
        && !is_living(object))
      return null; // 帮助信息
    if (special == null && (verb.equals("坐") || verb.startsWith("搭")) && !is_place(object))
      for (String s : JapaneseRules.VEHICLES)
        if (object.endsWith(s))
          special = OBJECT_VERBS_WITH.get("坐车");
    if (special == null && verb.startsWith("坐") && object.endsWith("号线"))
      special = OBJECT_VERBS_WITH.get("坐车");
    if (special == null && verb.equals("做") && object.length() > 0
        && JapaneseRules.DISHES.indexOf(object.charAt(object.length() - 1)) != -1)
      special = OBJECT_VERBS_WITH.get("做菜");
    if (special != null)
      r = special;
    return (r.writing.length() == 0) ? null : r;
  }

  static boolean is_motion(Text v)
  {
    for (String s : JapaneseRules.MOTION)
      if (v.writing.endsWith(s))
        return true;
    return v.writing.equals("くる");
  }

  /** 去吃饭: ご飯を食べに行く */
  static Text going(Text v, char direction)
  {
    if (v != null && direction == '去' && (v.writing.equals("する") || v.writing.equals("やる")))
      return v;
    if (v == null || is_motion(v) || !is_wanted(v) || v.reading.endsWith("にのる")
        || v.reading.endsWith("でかける"))
      return null;
    if (direction == '来' && (v.writing.startsWith("私を") || v.writing.startsWith("私に")))
      v = without_me(v); // 来帮我
    Text r = conjugate(v, 'm');
    for (String s : JapaneseRules.OUTINGS)
      if (v.writing.endsWith(s + "する"))
        r = v.drop(2);
      else if (v.writing.endsWith(s + "をする"))
        r = v.drop(3);
    return r.append((direction == '去') ? text("に行[い]く", '5') : text("に来[く]る", 'k'));
  }

  Text adjective(String t)
  {
    Text r = ADJECTIVES_IN_SENTENCES.get(t);
    if (r == null && (t.length() > 1 || JapaneseRules.SHORT_ADJECTIVES.indexOf(t) != -1))
      r = lookup(t);
    return (r != null && r.is("ia")) ? r : null;
  }

  Text noun(String t) { return noun(t, true); }

  /** Members of the own family are called differently. */
  Text noun(String t, boolean own)
  {
    int n = t.length();
    if (n == 0)
      return null;
    if (JapaneseNames.is_name(t))
      return new Text(t, t, 'n', false);
    Text number = contains(t) ? null : JapaneseNumbers.noun(t);
    if (number != null)
      return number;
    Text r = own ? FAMILY.get(t) : OTHER_FAMILY.get(t);
    if (r == null)
      r = NOUNS_IN_SENTENCES.get(t);
    if (r == null && !own && "妈爸哥姐弟妹".indexOf(t) != -1)
      return noun(t + t, false); // 你妈
    if (r == null && n == 1 && JapaneseRules.SHORT_NOUNS.indexOf(t.charAt(0)) == -1)
      return null;
    if (r == null)
    {
      r = lookup(t);
      if (r != null && r.kind == 's') // 旅行
        r = (r.writing.length() > 3
            && "にくとて".indexOf(r.writing.charAt(r.writing.length() - 3)) != -1) ? null
            : r.drop(r.writing.endsWith("をする") ? 3 : 2);
      else if (r != null && !r.is("nzl"))
        r = null;
      if (r != null)
        r = r.with_kind('n');
      else if (contains(t) && "这那哪".indexOf(t.charAt(0)) == -1)
        return null;
    }
    if (r != null)
      return r;
    Text time = JapaneseNumbers.is_day(t) ? null : beginning(t);
    if (time != null && time.kind == 't')
      return time.with_kind('n');
    if (n == 1)
      return null;
    // 我的手机, 好吃的拉面, 昨天买的衣服
    int of = t.lastIndexOf('的');
    if (of > 0 && of < n - 1)
    {
      Text old = JapaneseMessages.in_table(JapaneseRules.OLD_AND_NEW, t.substring(0, of), 'x');
      Text now = (old == null) ? null : noun(t.substring(of + 1)); // 原来的公司, 刚买的手机
      if (now != null && !now.asks)
        return old.append(now);
      if ("这那".indexOf(t.charAt(of + 1)) != -1 && of + 3 < n
          && JapaneseRules.MEASURES.indexOf(t.charAt(of + 2)) != -1 && t.charAt(of + 2) != '种')
        return noun(t.substring(0, of + 1) + t.substring(of + 3), own); // 昨天买的那本书
      if ("这那哪".indexOf(t.charAt(of + 1)) != -1
          || (t.endsWith("的话") && !is_person(t.substring(0, of))))
        return null;
      String zh = t.substring(0, of);
      if (JapaneseRules.OUR_HOME.contains(" " + zh + " ")) // 我家的猫
      {
        Text ours = noun(t.substring(of + 1));
        return (ours == null || ours.asks) ? null : text("うちの", 'x').append(ours);
      }
      Text which = _changes.of_when_noun(t); // 几点的飞机
      if (which != null)
        return which;
      if (is_with_or_without(t))
      {
        String what = without_start(without_start(zh, "没"), "有");
        Text thing = noun(what);
        Text where = noun(t.substring(of + 1));
        if (thing == null || where == null)
          return null;
        String is = (is_living(what) ? "い" : "あ") + "る";
        return thing.append("の").append(zh.charAt(0) == '有' ? is
            : is_living(what) ? "いない" : "ない").append(where);
      }
      if (zh.equals("失败")
          && !JapaneseRules.ABOUT_FAILURE.contains(" " + t.substring(of + 1) + " "))
      {
        Text what = noun(t.substring(of + 1));
        return (what == null) ? null : text("失敗[しっぱい]した", 'x').append(what);
      }
      if (zh.equals("专业") && is_living(t.substring(of + 1)))
      {
        Text who = noun(t.substring(of + 1));
        return (who == null) ? null : text("プロの", 'x').append(who);
      }
      Text word = lookup(zh);
      if (word != null && word.is("zys") && is_living(t.substring(of + 1))
          && verb(zh) != null) // 结婚的人
      {
        Text who = noun(t.substring(of + 1));
        return (who == null) ? null
            : conjugate(verb(zh),
            ends_with(verb(zh), JapaneseRules.HAPPENED) ? 'a' : 'd').append(who);
      }
      boolean mine = zh.equals("我") || zh.equals("我们");
      String what_is = t.substring(of + 1);
      if (what_is.startsWith("一") && what_is.length() > 2 && is_living(what_is))
        what_is = strip_quantity(what_is); // 我的一个朋友
      Text b = noun(what_is, mine);
      if (b == null)
        return null;
      if (what_is.equals("声音") && !is_living(zh) && noun(zh) != null)
        b = text("音[おと]", 'n'); // 海浪的声音
      Text a = COLORS.get(zh);
      if (a != null)
        return a.append(b);
      a = noun(zh);
      if (a == null && beginning(zh) != null && is_clock(beginning(zh)))
        a = beginning(zh).drop(1); // 三点的飞机
      if (a != null)
        return a.append("の").append(b);
      if (zh.equals("亲爱"))
        return text("親愛[しんあい]なる", 'x').append(b);
      if (zh.equals("真") || zh.equals("假"))
        return text(zh.equals("真") ? "本物[ほんもの]の" : "偽物[にせもの]の", 'x').append(b);
      a = attribute(zh, what_is);
      return (a == null) ? null : a.append(b);
    }
    // 汤姆和杰瑞, 我和汤姆
    for (int i = 1; i < n - 1; i++)
      if ("和跟与".indexOf(t.charAt(i)) != -1 && is_living(t)
          && (JapaneseNames.is_name(t.substring(0, i))
            || JapaneseNames.is_name(t.substring(i + 1))))
      {
        Text a = is_living(t.substring(0, i)) ? noun(t.substring(0, i)) : null;
        Text b = noun(t.substring(i + 1));
        return (a == null || b == null || a.asks || b.asks) ? null : a.append("と").append(b);
      }
    char c = t.charAt(0);
    if (t.startsWith("我家") && n > 2 && is_living(t.substring(2))) // 我家猫
    {
      Text ours = noun(t.substring(2));
      return (ours == null || ours.asks) ? null : text("うちの", 'x').append(ours);
    }
    // 我朋友, 他妈妈
    for (int i = 1; i <= 2 && i < n; i++)
      if (is_owner(t.substring(0, i))
          && !NOUNS_IN_SENTENCES.containsKey(t.substring(i))
          && "这那哪".indexOf(t.charAt(i)) == -1 && !(t.contains("他妈") && !t.contains("他妈妈"))
          && !JapaneseNames.is_name(t.charAt(i))
          && (is_living(t.substring(i)) || (n == 2 && FAMILY.containsKey(t.substring(1))) // 我妈
              || JapaneseRules.BELONGINGS.contains(" " + t.substring(i) + " ")))
      {
        boolean mine = c == '我';
        Text b = noun(t.substring(i), mine);
        Text a = noun(t.substring(0, i));
        if (a != null && b != null)
          return (mine && FAMILY.containsKey(t.substring(i))) ? b : a.append("の").append(b);
      }
    if (t.equals("哪家") || t.equals("哪一家"))
      return text("どの店[みせ]", 'n').asking();
    // 这家店, 哪个房间, 什么颜色
    if (n > 2 && (c == '这' || c == '那' || c == '哪')
        && JapaneseRules.MEASURES.indexOf(t.charAt(1)) != -1
        && (c == '哪' || t.charAt(1) != '种'
            || !JapaneseRules.KINDS.contains(" " + t.substring(2) + " ")))
    {
      Text b = noun(t.substring(2));
      if (b != null && !b.asks && !is_person(t.substring(2)))
      {
        if (t.charAt(1) == '些' && is_living(t))
          b = b.append("たち");
        boolean kind = t.charAt(1) == '种'; // 那种节目
        return text((c == '这') ? (kind ? "こういう" : "この") : (c == '哪') ? "どの"
            : kind ? "そういう" : "その", 'x').append(b).with_asks(c == '哪');
      }
    }
    if ((c == '这' || c == '那') && JapaneseRules.MEASURES.indexOf(t.charAt(1)) == -1
        && (n > 2
            || (JapaneseRules.SHORT_NOUNS.indexOf(t.charAt(1)) != -1
              && "头面手笔鬼盒刀".indexOf(t.charAt(1)) == -1) || t.charAt(1) == '花'))
    {
      Text b = lookup(t.substring(1));
      if (b != null && b.is("nzl") && !asks(t.substring(1)))
        return text((c == '这') ? "この" : "その", 'x').append(b).with_kind('n');
    }
    if (n > 2
        && (((t.startsWith("这种") || t.startsWith("那种"))
            && JapaneseRules.KINDS.contains(" " + t.substring(2) + " "))
          || (n > 3 && (t.startsWith("这样的") || t.startsWith("那样的")))))
    {
      Text b = noun(t.substring(t.charAt(2) == '的' ? 3 : 2));
      return (b == null || b.asks) ? null : text(c == '这' ? "こんな" : "そんな", 'x').append(b);
    }
    if (n > 2 && t.startsWith("什么"))
    {
      Text b = is_person(t.substring(2)) ? null : noun(t.substring(2));
      return (b == null || b.asks) ? null : text("どんな", 'x').append(b).asking();
    }
    // 新手机
    if ("新旧好老".indexOf(c) != -1
        && (!is_word_start(t) || (n == 3 && !contains(t) && contains(t.substring(1)))))
    {
      Text a = lookup(t.substring(0, 1));
      Text b = lookup(t.substring(1));
      if (a != null && b != null && a.kind == 'i' && b.is("nzl"))
        return a.append(b);
    }
    // 桌子上
    for (int i = n - 1; i > 0 && i >= n - 2; i--)
    {
      Text place = PLACES.get(t.substring(i));
      String zh = t.substring(0, i);
      Text b = (place == null || is_beginning(zh)) ? null : noun(zh);
      if (b == null || b.asks || is_living(zh))
        continue;
      if (t.substring(i).equals("上") && JapaneseRules.NOT_ON.contains(" " + zh + " "))
        return null; // 精神上
      if (t.substring(i).equals("里") && is_location(zh))
        return b; // 城市里
      return t.substring(i).equals("上") && is_vehicle(zh) ? b.append(text("の中[なか]", 'n'))
          : b.append(place);
    }
    String head_end = (n > 2 && n < 7 && !contains(t)) ? JapanesePlans.entry(JapaneseRules.HEADS, t.substring(n - 1)) : null;
    Text about = (head_end == null) ? null : lookup(t.substring(0, n - 1));
    if (about != null && about.is("nzl") && !is_beginning(t.substring(0, n - 1))) // 数学课, 手机店
      return about.append(text(head_end, 'n'));
    // 手机屏幕, 泰国菜, 明天天气
    for (int i = n - 1; i > 1 && !contains(t); i--)
    {
      String zh = t.substring(0, i);
      String head = t.substring(i);
      Text a = lookup(zh);
      if (a != null && a.kind == 'l' && (head.equals("菜") || head.equals("料理")))
        return a.append(text("料理[りょうり]", 'n'));
      if (zh.equals("职业") && is_living(head) && lookup(head) != null)
        return text("プロの", 'x').append(lookup(head)).with_kind('n');
      Text date = beginning(zh);
      if (is_beginning(head))
        continue;
      if (COLORS.containsKey(zh) && lookup(head) != null && lookup(head).is("nl") && i < n - 1)
        return COLORS.get(zh).append(lookup(head)).with_kind('n');
      if (date != null && date.kind == 't' && JapaneseRules.DATED.contains(" " + head + " "))
        a = date;
      else if (a == null || i == n - 1
          || !(a.is("nl") || (a.kind == 'z' && object_verb(zh, head) == null)))
        continue;
      Text b = (FAMILY.containsKey(head) || head.equals("大人") || head.equals("所有人")) ? null
          : lookup(head);
      if (b != null && b.is("nl") && a == date)
        return a.append("の").append(b).with_kind('n');
      if (b != null && b.is("nl"))
        return compound(a, b, is_living(head));
    }
    return null;
  }

  /** 保险公司: 保険会社, 手机屏幕: スマホの画面 */
  static Text compound(Text a, Text b, boolean living)
  {
    boolean direct = a.kind == 'n' && !living && a.writing.length() > 1
        && JapaneseRules.JOINED.contains(" " + b.writing + " ");
    String w = a.writing + b.writing;
    for (int i = 0; i < w.length(); i++)
      direct = direct && is_kanji(w.charAt(i));
    if (direct && b.writing.equals("会社"))
      b = text("会社[がいしゃ]", 'n');
    return (direct ? a : a.append("の")).append(b).with_kind('n');
  }

  static boolean is_vehicle(String t)
  {
    for (String s : JapaneseRules.NOT_INSIDE)
      if (t.endsWith(s))
        return false;
    for (String s : JapaneseRules.VEHICLES)
      if (t.endsWith(s))
        return true;
    return false;
  }

  /** What is before 的 and [described] when it isn't a noun. */
  Text attribute(String t, String described)
  {
    Text a = adjective(t);
    if (a == null && t.length() > 1 && "很好最".indexOf(t.charAt(0)) != -1)
    {
      a = adjective(t.substring(1));
      if (a != null)
        a = text((t.charAt(0) == '最') ? "一番[いちばん]" : "とても", 'x').append(a);
    }
    if (a != null)
      return JapaneseRules.WITH_NO.contains(" " + a.writing + " ") ? a.append("の")
          : a.writing.endsWith("同じ") ? a : conjugate(a, 'r');
    String subject = "";
    Text ja = null;
    for (int i = Math.min(4, t.length() - 1); i > 0 && ja == null; i--) // 我妈做的菜
    {
      String who = t.substring(0, i);
      ja = is_person(who) ? NOUNS_IN_SENTENCES.get(who) : is_living(who) ? noun(who) : null;
      ja = (ja == null || ja.asks) ? null : ja.append("が");
      subject = (ja == null) ? "" : who;
    }
    t = t.substring(subject.length());
    Text r = null;
    if (t.equals("喜欢") || t.equals("最喜欢"))
      r = text(t.equals("喜欢") ? "好[す]きな" : "一番[いちばん]好[す]きな", 'x');
    else if (t.startsWith("想"))
    {
      Text v = bare_verb(t.substring(1));
      r = (v == null) ? null : conjugate(v, 'm').append("たい");
    }
    else
    {
      Text time = null;
      for (int i = Math.min(MAX_BEGINNING, t.length() - 1); i > 0 && time == null; i--)
      {
        time = beginning(t.substring(0, i));
        time = (time == null || !time.is("t")) ? null : time;
        if (time != null)
          t = t.substring(i);
      }
      Text v = t.equals("说") ? text("を言[い]っている", '1') // 你说的那家店
        : is_living(described) ? null : object_verb(t, described); // 妈妈做的菜
      v = (v == null || !v.writing.startsWith("を") || v.writing.equals("をする")) ? bare_verb(t)
        : new Text(v.writing.substring(1), v.reading.substring(1), v.kind, false);
      r = (v == null) ? null : conjugate(v, 'a');
      if (r != null && time != null)
        r = time.append(r);
    }
    return (r == null || ja == null) ? r : ja.append(r);
  }

  /** The object is what is described: 买的衣服. */
  Text bare_verb(String t)
  {
    Text v = OBJECT_VERBS.get(t);
    return (v == null || !v.writing.startsWith("を")) ? null
      : new Text(v.writing.substring(1), v.reading.substring(1), v.kind, false);
  }

  /** 一晚, 三天, 几次车 */
  static boolean is_quantity(String o)
  {
    int i = 0;
    while (i < o.length() && "一两二三四五六七八九十几半".indexOf(o.charAt(i)) != -1)
      i++;
    if (i == 0 || i == o.length())
      return false;
    if (o.charAt(i) == '个')
      i++;
    for (String s : JapaneseRules.QUANTITIES)
      if (o.startsWith(s, i))
        return true;
    return false;
  }

  /** 买点东西, 买个手机, 喝一杯咖啡 */
  String strip_quantity(String o)
  {
    int i = 0;
    if (o.length() > 2 && o.charAt(0) == '一')
      i = 1;
    if (o.length() > i + 1 && JapaneseRules.MEASURES.indexOf(o.charAt(i)) != -1 && !is_quantity(o)
        && (!contains(o)
          || (i == 1 && o.length() > 3 && (find(o) == null || find(o).kind == ' '))))
      return o.substring(i + 1);
    return o;
  }

  /** 去过日本 is analyzed like 去日本过, 吃完饭了 like 吃饭完了. */
  String move_aspect(String t)
  {
    int n = t.length();
    if (t.charAt(0) == '别' || t.startsWith("不要"))
      return t; // 别忘了带伞
    int give = t.indexOf("给了");
    if (give != -1 && is_living(t.substring(give + 2))) // 把它给了他
      return t.substring(0, give + 1) + t.substring(give + 2) + "了";
    if (n > 4 && t.charAt(1) == '了' && "给送借还教问".indexOf(t.charAt(0)) != -1)
      for (int i = 3; i < n - 1 && i < 6; i++) // 送了我一本书
        if (is_living(t.substring(2, i)) && noun(strip_quantity(t.substring(i))) != null)
          return t.substring(0, 1) + t.substring(2) + "了";
    for (int i = 1; i < n - 1; i++)
    {
      char c = t.charAt(i);
      if (c != '了' && c != '过' && c != '完')
        continue;
      int end = (c == '完' && t.charAt(i + 1) == '了') ? i + 2 : i + 1;
      boolean is_verb = false;
      boolean amount = starts_with_amount(t.substring(end)) > 0;
      for (int l = 1; l <= 3 && l <= i; l++)
        is_verb = is_verb || OBJECT_VERBS.containsKey(t.substring(i - l, i))
            || (amount && verb(t.substring(i - l, i)) != null);
      if (!is_verb || end >= n
          || (c == '过' && OBJECT_VERBS.containsKey(t.substring(i - 1, i + 1))))
        return t; // 穿过马路
      for (int j = n; j > end; j--)
      {
        String object = t.substring(end, j);
        int length = starts_with_amount(object);
        boolean many = counted(object, false) != null
          || (length > 0
              && (length == object.length()
                || noun(without_start(object.substring(length), "的")) != null));
        object = many ? object : strip_quantity(object);
        if (!many && noun(object) == null)
          continue;
        String aspect = t.substring(i, end);
        String after = t.substring(j);
        if (aspect.endsWith("了") && after.startsWith("了"))
          after = after.substring(1);
        if (amount(after) != null && !many) // 等了你一个小时
          return t.substring(0, i) + after + object + aspect;
        if (after.length() > 1 && after.charAt(0) == '给' && is_living(after.substring(1)))
          return t.substring(0, i) + object + after + aspect; // 买了礼物给妈妈
        return t.substring(0, i) + object + aspect + after;
      }
      return t;
    }
    return t;
  }

  static boolean is_living(String noun)
  {
    if (noun.length() == 3 && JapaneseRules.NUMBERS.indexOf(noun.charAt(0)) != -1)
      noun = noun.substring(2); // 三只鸡
    if (noun.length() == 2 && "我你您他她".indexOf(noun.charAt(0)) != -1
        && FAMILY.containsKey(noun.substring(1)))
      return true; // 我妈
    if (JapaneseRules.LIVING_WORDS.contains(" " + noun + " ")
        || (noun.length() > 0 && JapaneseNames.is_name(noun.charAt(noun.length() - 1))))
      return true;
    for (String s : JapaneseRules.NOT_LIVING) // 吉他
      if (noun.endsWith(s))
        return false;
    if (noun.length() == 0 || JapaneseRules.COOKED.indexOf(noun.charAt(0)) != -1)
      return false;
    for (String s : JapaneseRules.LIVING)
      if (noun.endsWith(s))
        return true;
    return false;
  }

  static boolean is_place(String t)
  {
    if (is_beginning(t))
      return false;
    if (t.endsWith("楼") && JapaneseNumbers.noun(t) != null)
      return true;
    for (String s : JapaneseRules.HERE)
      if (t.endsWith(s))
        return true;
    for (String s : PLACES.keySet())
      if (t.length() > s.length() && t.endsWith(s))
        return true;
    return false;
  }

  Text lookup(String t)
  {
    JapaneseDictionary.Word w = find(t);
    return (w == null) ? null : new Text(w.writing, w.reading, w.kind, false);
  }

  /** The phrases are ignored because the rules translate them too and also what
      is around them: 很高 in 你弟弟很高啊. */
  JapaneseDictionary.Word find(String t)
  {
    JapaneseDictionary.Word w = _dict.find(t);
    return (w == null || w.kind == 'c') ? null : w;
  }

  boolean contains(String t)
  {
    JapaneseDictionary.Word w = _dict.find(t);
    return (w == null) ? _dict.contains(t) : w.kind != 'c';
  }

  /** The forms are explained in [JapaneseRules.VERBS]. Returns [null] if this
      form is not used. */
  static Text conjugate(Text t, char form)
  {
    if (form == 'd')
      return t;
    String r = t.reading;
    if (form == 'c' && ends_with(t, JapaneseRules.STATES))
      form = 'm'; // 知っている, 分かる: there is no potential form
    switch (t.kind)
    {
      case '1':
        return ending(t, 1, form, "", "", "て", "た", "られ", "させ", "れば");
      case 's':
        // These are like 愛す
        boolean is_short = t.writing.endsWith("愛する") || t.writing.endsWith("属する");
        return ending(t, 2, form, "し", is_short ? "さ" : "し", "して", "した",
            is_short ? "せ" : "でき", "させ", "すれば");
      case 'k':
        // 来 is read く, き or こ
        String i = ("mta".indexOf(form) != -1) ? "き" : (form == 'b') ? "く" : "こ";
        boolean kana = t.writing.endsWith("くる");
        t = new Text(t.writing.substring(0, t.writing.length() - (kana ? 2 : 1)) + (kana ? i : ""),
            r.substring(0, r.length() - 2) + i, t.kind, t.asks);
        return ending(t, 0, form, "", "", "て", "た", "られ", "させ", "れば");
      case '5':
        char last = r.charAt(r.length() - 1);
        int row = "うくぐすつぬぶむる".indexOf(last);
        String te = r.endsWith("いく") && t.writing.endsWith("行く") || t.writing.endsWith("ていく")
            ? "って"
          : new String[]{ "って", "いて", "いで", "して", "って", "んで", "んで", "んで",
              "って" }[row];
        String nai = "わかがさたなばまら".substring(row, row + 1);
        if (r.endsWith("ある") && form == 'n') // The negation of ある is ない
          return t.drop(2);
        return ending(t, 1, form, "いきぎしちにびみり".substring(row, row + 1), nai, te,
            te.substring(0, te.length() - 1) + (te.endsWith("で") ? "だ" : "た"),
            "えけげせてねべめれ".substring(row, row + 1), nai + "せ",
                "えけげせてねべめれ".substring(row, row + 1) + "ば");
      case 'i':
        if (form == 'r')
          return t;
        boolean good = r.endsWith("いい") && !r.endsWith("かわいい"); // 気持ちいい
        t = good ? t.drop(2).append("よ") : t.drop(1);
        if (form == 'o')
          return JapaneseRules.LOOKS.contains(" " + r + " ") ? t.append("そう") : null;
        if (form == 's')
          return is_negation(r) ? t.append("さ") : t; // なさすぎる
        return t.append((form == 'k') ? "く" : "くない");
      case 'a':
        if (form == 'o')
          return JapaneseRules.LOOKS.contains(" " + r + " ") ? t.append("そう") : null;
        return (form == 's') ? t
            : t.append((form == 'k') ? "に" : (form == 'r') ? "な" : "じゃない");
      default:
        return t;
    }
  }

  /** 良くない, 仕方がない but not 危ない. */
  static boolean is_negation(String reading)
  {
    if (reading.endsWith("すくない"))
      return false;
    for (String s : new String[]{ "くない", "がない", "はない", "もない", "にない", "とない",
          "じゃない", "もんだいない" })
      if (reading.endsWith(s))
        return true;
    return reading.equals("ない");
  }

  static Text ending(Text t, int drop, char form, String m, String n, String te, String ta,
      String can, String let, String ba)
  {
    return t.drop(drop).append((form == 'm') ? m : (form == 'n') ? n : (form == 't') ? te
        : (form == 'a') ? ta : (form == 'c') ? can : (form == 'b') ? ba : let);
  }

  /** To be able to: 日本語を話す becomes 日本語が話せ. */
  static Text potential(Text v)
  {
    v = conjugate(v, 'c');
    int w = v.writing.lastIndexOf('を');
    int r = v.reading.lastIndexOf('を');
    if (w == -1 || r == -1)
      return v;
    return new Text(v.writing.substring(0, w) + "が" + v.writing.substring(w + 1),
        v.reading.substring(0, r) + "が" + v.reading.substring(r + 1), v.kind, v.asks);
  }

  static final class Pattern
  {
    /** What '_' is: 'v' verb, 'a' adjective or 'n' noun. */
    final char kind;
    final String prefix;
    final String suffix;
    final boolean command;
    final boolean after_question;
    final boolean needs_ma;
    final Text before;
    final char form;
    final Text after;
    /** Whether it tells that something exists. */
    final boolean existence;
    /** Whether it tells what can or must be done. */
    final boolean is_rule;

    Pattern(String zh, String ja, char k)
    {
      kind = k;
      command = zh.startsWith("!");
      after_question = zh.startsWith("?");
      int i = zh.indexOf('_');
      prefix = zh.substring((command || after_question) ? 1 : 0, i);
      needs_ma = zh.endsWith("吗");
      suffix = zh.substring(i + 1, zh.length() - (needs_ma ? 1 : 0));
      i = ja.indexOf('{');
      before = text(ja.substring(0, i), 'x');
      form = ja.charAt(i + 1);
      after = text(ja.substring(i + 3), 'x');
      existence = ja.contains("{d}があ") || ja.contains("{d}はあ") || ja.contains("{d}がな");
      is_rule = form == 'c' || ja.contains("もいい") || ja.contains("はいけ")
          || ja.contains("ほうが") || ja.contains("ないとい");
    }

    int precision() { return prefix.length() + suffix.length() + (needs_ma ? 1 : 0); }

    /** What is in place of '_', [null] if it doesn't match. */
    String match(String t, boolean question)
    {
      int n = t.length() - prefix.length() - suffix.length();
      return (n > 0 && (question || !needs_ma) && t.startsWith(prefix) && t.endsWith(suffix)) ?
        t.substring(prefix.length(), prefix.length() + n) : null;
    }

    Text apply(Text t, char kind)
    {
      Text r = (form == 'c') ? potential(t) : conjugate(t, form);
      return (r == null) ? null : before.append(r).append(after).with_kind(kind);
    }
  }

  static Pattern[] patterns()
  {
    List<Pattern> l = new ArrayList<Pattern>();
    String[][] tables = { JapaneseRules.VERBS, JapaneseRules.ADJECTIVES, JapaneseRules.NOUNS };
    for (int k = 0; k < tables.length; k++)
      for (int i = 0; i < tables[k].length; i += 2)
        for (String zh : split(tables[k][i], '|'))
          l.add(new Pattern(zh, tables[k][i + 1], "van".charAt(k)));
    Collections.sort(l, (a, b) -> b.precision() - a.precision());
    return l.toArray(new Pattern[l.size()]);
  }

  static Map<Character, Pattern[]> patterns_by_start()
  {
    Map<Character, Pattern[]> r = new HashMap<Character, Pattern[]>();
    r.put('\0', null);
    for (Pattern p : PATTERNS)
      if (p.prefix.length() > 0)
        r.put(p.prefix.charAt(0), null);
    for (Map.Entry<Character, Pattern[]> e : r.entrySet())
    {
      List<Pattern> l = new ArrayList<Pattern>();
      for (Pattern p : PATTERNS)
        if (p.prefix.length() == 0 || p.prefix.charAt(0) == e.getKey())
          l.add(p);
      e.setValue(l.toArray(new Pattern[l.size()]));
    }
    return r;
  }

  static void add(Map<String, Text> dst, String[] table, char kind)
  {
    for (int i = 0; i < table.length; i += 2)
      for (String zh : split(table[i], '|'))
        dst.put(zh, text(table[i + 1], kind));
  }

  static void add_asking(Map<String, Text> dst, String[] table, char kind)
  {
    for (int i = 0; i < table.length; i += 2)
      for (String zh : split(table[i], '|'))
        dst.put(zh, text(table[i + 1], kind).asking());
  }

  static Map<String, Text> verbs(String[] table)
  {
    Map<String, Text> res = new HashMap<String, Text>();
    for (int i = 0; i < table.length; i += 2)
      for (String zh : split(table[i], '|'))
        res.put(zh, verb_entry(table[i + 1]));
    return res;
  }

  /** Without empty parts at the end, like [String.split], which is slow. */
  static List<String> split(String s, char sep)
  {
    List<String> r = new ArrayList<String>();
    int start = 0;
    for (int i = s.indexOf(sep); i != -1; i = s.indexOf(sep, start))
    {
      r.add(s.substring(start, i));
      start = i + 1;
    }
    r.add(s.substring(start));
    while (start > 0 && r.size() > 0 && r.get(r.size() - 1).length() == 0)
      r.remove(r.size() - 1);
    return r;
  }

  /** What has the same translation in a table, 手机|电话. They are asked for again
      and again. */
  static String[] names(String row)
  {
    String[] r = NAMES.get(row);
    if (r == null)
    {
      List<String> names = split(row, '|');
      r = names.toArray(new String[names.size()]);
      NAMES.put(row, r);
    }
    return r;
  }

  /** Whether [word] is one of these. */
  static boolean is_named(String row, String word)
  {
    int n = word.length();
    if (n == 0)
      return row.length() == 0 || row.charAt(0) == '|';
    for (int i = row.indexOf(word); i != -1; i = row.indexOf(word, i + 1))
      if ((i == 0 || row.charAt(i - 1) == '|') && (i + n == row.length() || row.charAt(i + n) == '|'))
        return true;
    return false;
  }

  static Map<String, Text> with_objects(String[] t)
  {
    Map<String, Text> r = new HashMap<String, Text>();
    for (int i = 0; i < t.length; i += 3)
      for (String verb : split(t[i], '|'))
        for (String object : split(t[i + 1], ' '))
          r.put(verb + object, verb_entry(t[i + 2]));
    return r;
  }

  /** The last character is the kind. */
  static Text verb_entry(String s)
  {
    int n = s.length() - 1;
    return (n == -1) ? text("", 'x') : text(s.substring(0, n), s.charAt(n));
  }

  /** Read the notation used in the tables: 今日[きょう]の夜[よる]. */
  static Text text(String s, char kind)
  {
    StringBuilder w = new StringBuilder();
    StringBuilder r = new StringBuilder();
    for (int i = 0; i < s.length(); i++)
    {
      char c = s.charAt(i);
      if (c == '[')
      {
        int end = s.indexOf(']', i);
        int kanji = r.length();
        while (kanji > 0 && is_kanji(r.charAt(kanji - 1)))
          kanji--;
        r.setLength(kanji);
        r.append(s, i + 1, end);
        i = end;
      }
      else
      {
        w.append(c);
        r.append(c);
      }
    }
    return new Text(w.toString(), r.toString(), kind, false);
  }

  static boolean is_kanji(char c)
  {
    return (c >= 0x4E00 && c <= 0x9FFF) || c == '々';
  }
}
