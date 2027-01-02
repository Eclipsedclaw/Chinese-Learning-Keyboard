package juloo.keyboard2.pinyin;

import juloo.keyboard2.pinyin.JapaneseGrammar.Text;

/** A sentence in another sentence: what someone thinks, hopes, heard or says,
    reasons and conditions, like 我觉得太贵了, 听说他病了, 他说明天来 and
    有空的话来玩. Messages without a comma also have two parts: 我到了你在哪. This
    is used when nothing else in [JapaneseGrammar] matches. */
final class JapaneseReports
{
  /** What is said before the other sentence and what follows it in Japanese.
      The first character tells how the other sentence ends: 'q' like before と
      (きれいだ), 'b' like before みたい (きれい), 'm' like before の (きれいな), 'p'
      like 'q' but only what isn't past, 'n' like before んです. */
  static final String[] FRAMES = {
    "觉得|总觉得|感觉|认为|猜|估计|我猜", "qと思[おも]います", "相信|坚信", "qと信[しん]じています",
    "以为|还以为|本来以为|早就知道", "qと思[おも]っていました",
    "想", "qと思[おも]います", "不觉得|不认为", "qとは思[おも]いません",
    "没想到|真没想到|没料到|想不到", "qとは思[おも]いませんでした",
    "听说|据说|听人说|听别人说|我听说", "qそうです",
    "好像|似乎|看样子|看来|感觉好像|看起来|看上去", "bみたいです",
    "说不定|搞不好|也许|或许|可能|没准", "bかもしれません",
    "知道|就知道", "mのは分[わ]かっています", "不知道", "qとは知[し]りませんでした",
    "忘了|忘记了|忘记", "mのを忘[わす]れていました", "记得|还记得", "mのを覚[おぼ]えています",
    "发现|才发现|突然发现", "mのに気[き]づきました", "难怪|怪不得", "mわけです",
    "希望|真希望|但愿", "pといいですね", "怕|担心|害怕|就怕", "nじゃないか心配[しんぱい]です",
    "保证", "pと約束[やくそく]します", "发誓", "qと誓[ちか]います", "决定|已经决定|还是决定", "pことにしました",
    "打算|准备|计划", "pつもりです", "因为", "qからです", "主要是因为|是因为", "qからです",
    "确定", "", "应该", "mはずです",
  };
  /** After who says it: 他说, 我妈告诉我. */
  static final String[] SAYING = {
    "告诉我", "跟我说", "和我说", "对我说", "跟我讲", "都说", "也说", "还说", "总说", "说过", "说",
  };
  /** 说 is only a part of another word before these. */
  static final String NOT_SAID = "了过完得的起到出话服谎清";
  static final String[] ASKING = { "问我", "问你", "问", "在问" };
  static final String[] ASK_FOR_ME = {
    "帮我问一下", "帮我问问", "帮我问", "问一下", "问问", "去问问", "去问一下", "去问", "问",
  };
  static final String[] THANKFUL = { "还好", "幸好", "好在", "幸亏", "多亏了", "多亏有", "多亏" };
  /** These words aren't followed by what one thinks but tell whether one can:
      感觉不到, 猜对了. */
  static final String[] NOT_THAT = {
    "到", "不到", "不出", "出来", "得到", "得出", "错", "对", "中", "不中", "不透", "起来", "不起", "一下", "一猜",
  };
  /** What one feels is told without と思います: 我觉得好冷. */
  static final String[] FEELINGS = {
    "恥ずかしい", "寂しい", "嬉しい", "悲しい", "怖い", "幸せ", "痛い", "つらい", "辛い", "眠い", "寒い", "暑い", "だるい",
    "気持ち悪い", "気分が悪い", "退屈", "不安", "悔しい", "苦しい", "羨ましい", "楽しい", "心配", "面倒", "孤独",
    "満足しています", "疲れました", "緊張しています", "安心しました", "感動しました", "お腹が空きました", "喉が渇きました",
  };
  /** How someone looks who isn't said to look そう: かわいそう is something else. */
  static final String LOOKS_LIKE = " かわいい きれい かっこいい 若い 美しい 大きい 小さい 白い 黒い 赤い 細い 太い 長い 短い 丸い 同じ ";
  /** What one is asked to do is hoped for in another way: 希望你能来. */
  static final String FAVOURS = "来帮陪教原理相支参告答接记明听借给考回等说";
  /** Before and between two sentences. The Japanese is put between them. */
  static final String[] BUT = { "但是", "可是", "不过", "但", "可" };
  static final String[] SO = { "所以", "因此" };
  static final String[] IF = { "如果", "要是", "假如", "只要", "万一" };
  /** Conditions that are said in another way than たら, without 你. */
  static final String[] SAID_IF = {
    "不介意|不嫌弃|愿意", "よろしければ", "方便", "ご都合[つごう]がよろしければ", "不方便", "ご都合[つごう]が悪[わる]ければ",
    "可以|行|没意见", "よければ", "不行|不可以", "だめなら", "幸运|运气好|走运|够幸运", "運[うん]が良[よ]ければ",
    "没记错|我没记错|我没有记错|没有记错", "私[わたし]の記憶[きおく]が正[ただ]しければ",
    "我没错|我没弄错|我没有弄错|我没搞错|没弄错|没搞错|没错|没猜错|我没猜错", "私[わたし]の間違[まちが]いでなければ",
    "需要|有需要", "必要[ひつよう]でしたら", "需要帮忙|需要帮助|有需要帮忙的", "お手伝[てつだ]いが必要[ひつよう]でしたら",
    "时间到了|时间到|到时间了|到点了|时间到了的", "時間[じかん]になったら", "必要|有必要", "必要[ひつよう]なら",
    "没事|没什么事|没有事|没别的事|没什么别的事", "用事[ようじ]がなければ", "有事|有什么事|有什么问题|出了什么事", "何[なに]かあったら",
    "来得及", "間[ま]に合[あ]えば", "来不及", "間[ま]に合[あ]わなければ", "这样|是这样|这样子|是这样子", "それなら", "那样|是那样", "そうなら",
    "这么说|这样说", "そう言[い]うなら", "没问题|没什么问题", "問題[もんだい]なければ", "有机会", "機会[きかい]があれば",
    "顺利|一切顺利|顺利的", "順調[じゅんちょう]にいけば", "感兴趣|有兴趣", "興味[きょうみ]があれば", "是我|换作是我|换成是我|换我|换成我", "私[わたし]なら",
    "我是你", "私[わたし]があなたなら", "喜欢", "気[き]に入[い]ったら", "不喜欢", "気[き]に入[い]らなければ", "有时间|有空", "時間[じかん]があれば",
    "没空|没时间|没有时间|没有空", "時間[じかん]がなければ", "天气好", "天気[てんき]が良[よ]ければ", "天气不好", "天気[てんき]が悪[わる]ければ",
    "不忙", "忙[いそが]しくなければ", "太贵", "高[たか]すぎるなら", "不贵", "高[たか]くなければ", "想", "よかったら", "不想", "嫌[いや]なら",
    "在", "いたら", "不在", "いなかったら", "不信", "信[しん]じないなら", "不够", "足[た]りなければ", "够", "足[た]りれば",
  };
  /** Where someone is, after 在. */
  static final String[] HERE = {
    "这里|这儿|这", "ここにいます", "那里|那儿|那", "そこにいます", "里面", "中[なか]にいます", "外面", "外[そと]にいます",
    "上面", "上[うえ]にいます", "楼下", "下[した]にいます", "楼上", "上[うえ]の階[かい]にいます", "家", "家[いえ]にいます",
  };

  /** What is often written before something else, without a comma. */
  static final String[] FIRST_WORDS = {
    "嗯嗯|嗯|嗯呢", "うん", "哈哈|哈哈哈|哈哈哈哈", "はは", "天啊|天哪|我的天|妈呀", "なんてこと", "哇|哇塞", "わあ",
    "糟了|糟糕|完了|坏了", "しまった", "算了", "もういいです", "没事|没关系|没事的|没事儿", "大丈夫[だいじょうぶ]です",
    "不用了", "結構[けっこう]です", "太好了|太棒了", "よかったです", "是的|是啊|对啊|对的|对呀", "はい",
    "知道了|明白了|收到|好吧|好|行|好的|好呀|好啊", "分[わ]かりました", "放心|放心吧", "安心[あんしん]してください",
    "别急|别着急", "焦[あせ]らないでください", "别怕", "怖[こわ]がらないでください", "晚安", "おやすみなさい",
    "早安|早上好", "おはようございます", "晚上好", "こんばんは", "拜拜", "さようなら", "辛苦了", "お疲[つか]れ様[さま]です",
    "谢谢|谢谢你|谢谢您|多谢", "ありがとうございます", "抱歉|对不起|不好意思|实在抱歉|真不好意思", "すみません",
    "没问题", "問題[もんだい]ありません", "恭喜|恭喜你", "おめでとうございます", "喂", "もしもし", "路上小心", "気[き]をつけてください",
    "注意安全", "気[き]をつけてください", "你好|您好", "こんにちは", "真的吗|真的假的", "本当[ほんとう]ですか", "不会吧", "まさか",
    "好久不见|好久没见|好久不见了", "お久[ひさ]しぶりです", "别客气|不用客气|不要客气", "遠慮[えんりょ]しないでください",
    "怎么了", "どうしたんですか", "新年快乐", "明[あ]けましておめでとうございます", "说实话|老实说|说真的", "正直[しょうじき]に言[い]うと",
    "可惜|很可惜|真可惜", "残念[ざんねん]ですが", "生日快乐", "お誕生日[たんじょうび]おめでとうございます", "早点睡|早点休息", "早[はや]めに休[やす]んでください",
  };
  /** The second part after any statement. */
  static final String[] LAST_WORDS = {
    "你呢|您呢", "あなたは？", "你们呢", "皆[みな]さんは？", "谢谢|谢谢你|谢谢啦", "ありがとうございます", "拜拜|再见", "さようなら",
    "晚安", "おやすみなさい", "明天见", "また明日[あした]",
    "明天吧", "明日[あした]にしましょう", "下次吧|改天吧", "また今度[こんど]にしましょう", "对吧|对吗|是吧|是吗", "", "辛苦了", "お疲[つか]れ様[さま]です",
  };

  /** Parts that are not complete messages or have another meaning there. */
  static final String[] SHORT = {
    "可以|行|好|好的", "いいです", "喜欢你", "あなたのことが好[す]きです", "爱你", "あなたを愛[あい]しています",
    "算了", "もういいです",
  };

  final JapaneseGrammar _g;
  final JapaneseChanges _changes;
  /** How many sentences there are around the one that is translated. */
  int _depth = 0;

  JapaneseReports(JapaneseGrammar g, JapaneseChanges c)
  {
    _g = g;
    _changes = c;
  }

  static Text text(String s, char kind) { return JapaneseGrammar.text(s, kind); }

  static boolean is_about(int said, int who) { return (said & who) != 0; }

  /** Returns [null] if it isn't understood. */
  Text find(String t, int said)
  {
    if (t.length() < 3 || _depth > 1)
      return null;
    Text r = two_clauses(t, said);
    if (r == null)
      r = framed(t, said);
    if (r == null)
      r = someone_says(t, said);
    if (r == null)
      r = i_said(t, said);
    return (r == null && !is_about(said, ABOUT_SOMEONE)) ? thankful(t) : r;
  }

  static final int ABOUT_SOMEONE = JapaneseGrammar.NOT_YOU | JapaneseGrammar.LISTENER
    | JapaneseGrammar.SOMEONE | JapaneseGrammar.NOUN;

  /** Whether another person thinks or says it: not 我 and 我也. */
  boolean is_other(String t, int said)
  {
    String who = before(t);
    while (who.length() > 1 && "也都就还真的现在一直其实".indexOf(who.charAt(who.length() - 1)) != -1)
      who = who.substring(0, who.length() - 1);
    return is_about(said, JapaneseGrammar.SOMEONE | JapaneseGrammar.NOUN) && !who.endsWith("我")
      && !who.endsWith("我们") && !who.endsWith("咱们");
  }

  /** What is before [t] in the line. */
  String before(String t)
  {
    return _g._line.substring(0, Math.max(0, _g._line.lastIndexOf(t)));
  }

  /** What a part of the line says, as a complete sentence. */
  Text part(String t, int said)
  {
    if (t.length() == 0)
      return null;
    Text here = being_here(t);
    if (here != null)
      return here;
    boolean question = _g._question;
    _g._question = false; // 吗 is about the whole line
    _depth++;
    Text r = JapaneseMessages.in_table(SHORT, t, 'p');
    if (r == null)
      r = (t.length() == 1) ? short_part(t, said) : _g.sentence(t, said);
    _depth--;
    _g._question = question;
    while (r != null && (r.writing.endsWith("ね") || r.writing.endsWith("よ")))
      r = r.drop(1);
    return r;
  }

  /** 你在这里, 他在家 */
  static Text being_here(String t)
  {
    String who = JapaneseChanges.start_of(t, "我们", "你们", "他们", "她们", "我", "你", "您", "他", "她");
    String s = JapaneseGrammar.without_start(t.substring(who.length()), "就");
    boolean still = s.startsWith("还在");
    s = still ? s.substring(1) : s;
    Text there = (who.length() == 0 || s.length() < 2 || s.charAt(0) != '在') ? null
      : JapaneseMessages.in_table(HERE, s.substring(1), 'v');
    return (there == null) ? null : text(!who.startsWith("他") && !who.startsWith("她") ? ""
        : (who.startsWith("他") ? "彼[かれ]" : "彼女[かのじょ]") + (who.length() == 1 ? "は"
          : who.startsWith("他") ? "らは" : "たちは"), 'x').append(still ? "まだ" : "").append(there);
  }

  /** 就去, 就来 */
  Text short_part(String t, int said)
  {
    Text v = _g.verb(t);
    return (v == null || v.asks || v.reading.endsWith("である")) ? null : t.equals("来")
      && !is_about(said, JapaneseGrammar.NOT_YOU) ? text("来[き]てください", 'v')
      : JapaneseGrammar.conjugate(v, 'm').append("ます").with_kind('v');
  }

  /** Like [part], but not a request or a question. */
  Text statement(String t, int said)
  {
    Text r = part(t, said);
    return (r == null || r.asks || !tells(r)) ? null : r;
  }

  static boolean tells(Text r)
  {
    return (JapaneseGrammar.is_statement(r) && !r.writing.endsWith("か"))
      || r.writing.endsWith("でしょう");
  }

  /** きれいです: きれいな, 高いです: 高い, 行きました: 行った. What is before んです. */
  static Text before_noun(Text r)
  {
    if (r.writing.equals("そうでしょう"))
      return r.drop(4).append("な").with_kind('x');
    if (r.writing.endsWith("でしょう")) // 来るでしょう
      return "るうくぐすつぬぶむたいだ".indexOf(r.writing.charAt(r.writing.length() - 5)) == -1 ? null
        : r.drop(4).with_kind('x');
    Text e = JapaneseGrammar.explain(r);
    return e.writing.endsWith("んです") ? e.drop(3).with_kind('x') : null;
  }

  /** The end of a sentence in another one, see [FRAMES]. */
  static Text joined(Text r, char how)
  {
    Text m = before_noun(r);
    if (m == null || (how == 'p' && !is_open(r)))
      return null;
    if (how == 'n')
      return m.append("ん");
    boolean na = m.writing.endsWith("な");
    return (!na || how == 'm') ? m : (how == 'b') ? m.drop(1) : m.drop(1).append("だ");
  }

  /** Whether it isn't past. */
  static boolean is_open(Text r)
  {
    for (String s : new String[]{ "ました", "でした", "かったです", "たんです" })
      if (r.writing.endsWith(s))
        return false;
    return true;
  }

  /** 高かったら, 時間があったら, 来なかったら */
  static Text when_so(Text r)
  {
    Text m = before_noun(is_open(r) ? JapaneseGrammar.past(r) : r);
    return (m == null || !(m.writing.endsWith("た") || m.writing.endsWith("だ"))) ? null : m.append("ら");
  }

  /** What I or the other person does is only clear if it's said: 他说我很漂亮. */
  static Text with_person(String zh, Text r)
  {
    for (String[] who : new String[][]{ { "我们", "私たち", "私[わたし]たちが" }, { "我", "私", "私[わたし]が" },
          { "你们", "皆さん", "皆[みな]さんが" }, { "你", "あなた", "あなたが" } })
      if (zh.startsWith(who[0]))
        return r.writing.startsWith(who[1]) ? r : text(who[2], 'x').append(r);
    return r;
  }

  /** 彼が来ない in 彼が来ないのは知っています, 先生が来たら. [zh] is the sentence. */
  Text with_ga(String zh, Text r)
  {
    if (r.writing.contains("のことは好き"))
      r = new Text(r.writing.replace("のことは好き", "のことが好き"), r.reading.replace("のことはすき", "のことがすき"), r.kind,
          r.asks);
    for (String s : new String[]{ "彼は", "彼女は", "彼らは", "彼女たちは", "あなたは", "皆さんは", "私は", "私たちは" })
      if (r.writing.startsWith(s))
        return ga(r);
    for (int i = Math.min(zh.length() - 1, 8); i > 0 && r.writing.indexOf('は') > 0; i--)
    {
      Text n = _g.noun(zh.substring(0, i));
      if (n == null || n.asks || !r.writing.startsWith(n.writing + "は")
          || !r.reading.startsWith(n.reading + "は"))
        continue;
      Text when = JapaneseGrammar.beginning(zh.substring(0, i));
      if (when != null && when.kind == 't') // 明日雨が降らないといいですね
        return n.append(new Text(r.writing.substring(n.writing.length() + 1),
              r.reading.substring(n.reading.length() + 1), r.kind, r.asks));
      return new Text(n.writing + "が" + r.writing.substring(n.writing.length() + 1),
            n.reading + "が" + r.reading.substring(n.reading.length() + 1), r.kind, r.asks);
    }
    return r;
  }

  /** The first は is replaced. */
  static Text ga(Text r)
  {
    int i = r.writing.indexOf('は');
    int j = r.reading.indexOf('は');
    return new Text(r.writing.substring(0, i) + "が" + r.writing.substring(i + 1),
        r.reading.substring(0, j) + "が" + r.reading.substring(j + 1), r.kind, r.asks);
  }

  /** 自分が間違っている in 我知道我错了 */
  static Text about_myself(Text r)
  {
    return !(r.writing.startsWith("私が") || r.writing.startsWith("私は")) ? r
      : text("自分[じぶん]が", 'x').append(new Text(r.writing.substring(2), r.reading.substring(4), r.kind,
            r.asks));
  }

  /** 行きます: 行ってください. What one can't decide isn't asked for. */
  static Text request(Text r)
  {
    if (!r.writing.endsWith("ます") || r.writing.length() < 3)
      return r;
    Text v = JapaneseGrammar.dictionary_form(r.drop(2));
    return !JapaneseGrammar.is_wanted(v) ? r
      : JapaneseGrammar.conjugate(v, 't').append("ください").with_kind('v');
  }

  static Text without_you(Text r)
  {
    return !r.writing.startsWith("あなたは") ? r
      : new Text(r.writing.substring(4), r.reading.substring(4), r.kind, r.asks);
  }

  /** What can also be said about things. */
  static final String ABOUT_THINGS = " 应该 好像 似乎 看样子 看来 看起来 看上去 说不定 搞不好 也许 或许 可能 没准 听说 据说 因为 "
    + "是因为 主要是因为 估计 感觉好像 ";

  /** 我觉得太贵了, 听说他病了, 没想到你会来 */
  Text framed(String t, int said)
  {
    String start = "";
    String ja = "";
    for (int i = 0; i < FRAMES.length; i += 2)
      for (String s : JapaneseGrammar.names(FRAMES[i]))
        if (t.startsWith(s) && s.length() > start.length() && t.length() > s.length() + 1)
        {
          start = s;
          ja = FRAMES[i + 1];
        }
    if (start.length() == 0 || (start.equals("想")
          && "他她它你这那应可大也".indexOf(t.charAt(1)) == -1))
      return null;
    String zh = t.substring(start.length());
    String before = before(t);
    boolean feels = start.endsWith("感觉");
    if (feels || start.endsWith("猜") || start.endsWith("发现"))
      for (String s : NOT_THAT)
        if (zh.startsWith(s))
          return null; // 感觉不到
    if ((is_about(said, JapaneseGrammar.THING) && !ABOUT_THINGS.contains(" " + start + " "))
        || (feels && before.endsWith("那")))
      return null; // 这感觉太棒了
    boolean listener = is_about(said, JapaneseGrammar.LISTENER);
    boolean other = is_other(t, said);
    boolean myself = !listener && !other;
    if (start.equals("应该") && myself && zh.endsWith("了") && is_about(said, JapaneseGrammar.NOT_YOU))
      return part("该" + zh, said); // 我应该走了
    if (start.startsWith("忘") && zh.endsWith("了") && !is_about_someone(zh))
      zh = zh.substring(0, zh.length() - 1); // 忘了说了
    boolean sure = start.equals("确定") && zh.endsWith("吧"); // 你确定没事吧
    zh = sure ? zh.substring(0, zh.length() - 1) : zh;
    char how = ja.length() == 0 ? 'q' : ja.charAt(0);
    String after = ja.length() == 0 ? "" : ja.substring(1);
    Text r = null;
    if (after.startsWith("といい"))
      r = other ? null : hope_for(zh);
    else if (start.startsWith("看起来") || start.startsWith("看上去"))
      r = appearance(zh);
    else if (how == 'n' && !other && _g.contains(zh)) // 害怕孤独
    {
      Text n = (_g.adjective(zh) != null && _g.adjective(zh).kind == 'a') ? _g.adjective(zh) : _g.noun(zh);
      r = (n == null) ? null : n.append(start.contains("怕") ? text("が怖[こわ]いです", 'd')
          : text("が心配[しんぱい]です", 'd'));
    }
    if (r != null)
      return r;
    Text a = (zh.startsWith("这么") || zh.startsWith("那么")) ? _g.adjective(zh.substring(2)) : null;
    r = (a != null) ? text(start.startsWith("没") ? "こんなに" : "", 'x').append(a).append("です").with_kind('d') // 没想到这么贵
      : (other && zh.startsWith("在") && !is_about(said, JapaneseGrammar.THING)) ? being_here("我" + zh) : null;
    r = (r == null) ? part(zh, 0) : r;
    if (r == null)
      return null;
    if (after.startsWith("と思[おも]いま") && listener)
      return asked_what_one_thinks(zh, r);
    if (r.asks || !tells(r))
      return null;
    if (start.equals("确定"))
      return !(_g._question || sure) || other ? null
        : text("本当[ほんとう]に", 'x').append(without_you(r)).with_asks(sure);
    if (listener && !(start.endsWith("知道") && _g._question))
      return null;
    if (other && (after.startsWith("そう") || start.startsWith("猜") || how == 'p' || how == 'n'))
      return null; // What other people hope
    if (how == 'p' && (after.startsWith("つもり") || after.startsWith("こと")) && !is_open_action(r))
      return null; // 我们计划好的
    if (start.endsWith("发现") && !is_about_someone(zh) && r.writing.indexOf('が') == -1
        && r.writing.indexOf('は') == -1)
      return null;
    if (start.equals("知道") && before.endsWith("就"))
      return ends_with_thought(joined(r, 'q'), "と思[おも]っていました"); // 我就知道你会来
    if (myself && after.startsWith("と思[おも]います") && (r.writing.endsWith("と思います")
          || looks_so(r) || is_feeling(zh, r)))
      return r; // 我觉得应该可以, 我觉得要下雨了, 我觉得好冷
    if (start.equals("应该"))
    {
      Text m = before_noun(r);
      if (m != null && m.writing.endsWith("な"))
        return other ? r.drop(2).append("でしょう") : ends_with_thought(joined(r, 'q'), "と思[おも]います"); // 应该是他
      if (myself && is_about(said, JapaneseGrammar.NOT_YOU) && is_open_action(r))
        return JapaneseGrammar.conjugate(JapaneseGrammar.dictionary_form(r.drop(2)), 'a')
          .append("ほうがいいです").with_kind('d'); // 我应该听你的
    }
    if (how == 'b' && r.writing.endsWith("そうです") && r.writing.length() > 4)
      return r; // 看样子要下雨了
    Text m = joined(r, how);
    if (m == null)
      return null;
    if (myself && (feels || start.equals("总觉得")) && after.startsWith("と思[おも]います")
        && !before_noun(r).writing.endsWith("な"))
      after = "気[き]がします"; // 感觉不太对
    if (zh.startsWith("你"))
      m = without_you(m);
    if (how == 'm' || how == 'n' || how == 'p' || other || after.startsWith("とは")
        || (after.startsWith("から") && (!m.writing.endsWith("だ") || r.writing.endsWith("ました")))) // 私たちは友達だからです
      m = with_ga(zh, m);
    if (other && after.equals("と思[おも]います"))
      after = "と思[おも]っています";
    if (start.equals("知道") && (_g._question || other))
      after = "のを知[し]っています";
    else if (start.equals("不知道") && other)
    {
      after = "のを知[し]りません";
      m = with_ga(zh, joined(r, 'm'));
    }
    if (how == 'm' && myself && zh.startsWith("我") && !zh.startsWith("我们"))
      m = about_myself(m); // 我知道我错了
    if (after.startsWith("といい") && zh.startsWith("我"))
      after = "といいのですが"; // 希望我能去
    if (other)
      m = with_person(zh, m);
    return (start.startsWith("难") || start.startsWith("怪") ? text("どうりで", 'x') : text("", 'x')).append(m)
      .append(text(after + (after.equals("そうです") && zh.startsWith("你") ? "ね" : ""),
            after.endsWith("です") ? 'd' : 'v'));
  }

  /** 雨が降りそうです but not たぶんそうです */
  static boolean looks_so(Text r)
  {
    int i = r.writing.length() - 5;
    return i > 0 && r.writing.endsWith("そうです") && (JapaneseGrammar.is_kanji(r.writing.charAt(i))
        || "いきぎしじちにびみりえけげせてでねべめれさ".indexOf(r.writing.charAt(i)) != -1);
  }

  static Text ends_with_thought(Text m, String end)
  {
    return (m == null) ? null : m.append(text(end, 'v'));
  }

  /** 你觉得谁会赢, 你觉得她怎么样, 你觉得冷吗 */
  Text asked_what_one_thinks(String zh, Text r)
  {
    boolean asks = r.asks || r.writing.endsWith("か");
    r = r.writing.endsWith("か") ? r.drop(1) : r;
    if (!asks && !_g._question)
      return null;
    if (r.writing.endsWith("どうです"))
    {
      String who = zh.substring(0, zh.length() - JapaneseChanges.end_of(zh, "怎么样", "如何", "咋样", "怎样").length());
      boolean living = who.length() > 0 && (JapaneseGrammar.is_living(who) || JapaneseGrammar.is_person(who));
      r = r.drop(4);
      return (living && r.writing.endsWith("は") ? r.drop(1).append("のことを") : r)
        .append(text("どう思[おも]います", 'v')).with_asks(true);
    }
    if (is_feeling(zh, r))
      return r.with_asks(asks);
    Text q = joined(r, 'q');
    return (q == null) ? null : q.append(text("と思[おも]います", 'v')).with_asks(asks);
  }

  /** Whether it's about someone, which is said at the beginning. */
  static boolean is_about_someone(String zh)
  {
    return "我你您他她它这那自大有没不原".indexOf(zh.charAt(0)) != -1;
  }

  /** 寒いです, 疲れました: what one feels, if it's not said about what. */
  static boolean is_feeling(String zh, Text r)
  {
    if ("他她它这那你".indexOf(zh.charAt(0)) != -1 || r.writing.indexOf('は') != -1)
      return false;
    for (String s : FEELINGS)
      if (r.writing.endsWith(s) || r.writing.endsWith(s + "です"))
        return true;
    return false;
  }

  /** 行きます but not 行きました and 分かります */
  static boolean is_open_action(Text r)
  {
    return r.writing.endsWith("ます") && r.writing.length() > 2
      && JapaneseGrammar.is_wanted(JapaneseGrammar.dictionary_form(r.drop(2)))
      && !r.writing.endsWith("ています") && !r.writing.endsWith("でいます");
  }

  /** 希望你能来: 来てもらえると嬉しいです, 希望你别生气. [null] if it isn't about what
      the other person does. */
  Text hope_for(String zh)
  {
    String you = JapaneseChanges.start_of(zh, JapanesePlans.YOU);
    if (you.length() == 0)
      return (zh.equals("可以") || zh.equals("行") || zh.equals("我可以")) ? text("できるといいのですが", 'd') : null;
    String s = JapaneseGrammar.without_end(zh.substring(you.length()), "的");
    String can = JapaneseChanges.start_of(s, "也能", "能够", "可以", "能", "会");
    s = s.substring(can.length());
    String not = JapaneseChanges.start_of(s, "不要再", "别再", "不要", "别");
    s = s.substring(not.length());
    boolean favour = FAVOURS.indexOf(s.charAt(0)) != -1;
    if (can.equals("会") || (can.length() > 0 && !favour))
      return null; // 希望你能成功
    Text v = _g.verb(s);
    if (v == null || v.asks || !JapaneseGrammar.is_wanted(v))
      return null;
    if (v.writing.startsWith("私を") || v.writing.startsWith("私に"))
      v = JapaneseGrammar.without_me(v);
    return (not.length() > 0) ? JapaneseGrammar.conjugate(v, 'n').append("ないでほしいです").with_kind('d')
      : JapaneseGrammar.conjugate(v, 't').append(text(can.length() > 0 ? "もらえると嬉[うれ]しいです"
            : "ほしいです", 'd'));
  }

  /** 看起来真好吃: とてもおいしそうです, 看起来好年轻: とても若く見えます */
  Text appearance(String zh)
  {
    zh = JapaneseGrammar.without_end(zh, "的");
    Text a = _g.adjective(zh);
    String how = (a != null) ? "" : JapaneseChanges.start_of(zh, "真的很", "真的好", "真的", "真是", "真", "超级", "超", "还挺",
        "挺", "特别", "非常", "好像很", "很", "好", "有点");
    a = (a != null) ? a : _g.adjective(zh.substring(how.length()));
    if (a == null)
      return null;
    Text start = text(how.equals("有点") ? "ちょっと" : how.endsWith("挺") ? "けっこう" : how.length() > 0 && !how.equals("很")
        ? "とても" : "", 'x');
    Text looks = LOOKS_LIKE.contains(" " + a.writing + " ") ? null : a.writing.endsWith("くない")
      || a.writing.endsWith("じゃない") ? a.drop(1).append("さそう") : JapaneseGrammar.conjugate(a, 'o');
    return start.append((looks != null) ? looks.append("です")
        : JapaneseGrammar.conjugate(a, 'k').append(text("見[み]えます", 'v'))).with_kind('d');
  }

  /** 他说明天来, 我妈说别熬夜, 老师问你来不来; 问他几点来 */
  Text someone_says(String t, int said)
  {
    boolean other = is_about(said, JapaneseGrammar.SOMEONE | JapaneseGrammar.NOUN)
      && !is_about(said, JapaneseGrammar.THING);
    for (String s : (other ? ASKING : ASK_FOR_ME))
      if (t.startsWith(s) && t.length() > s.length() + 1)
      {
        Text what = _changes.asked(t.substring(s.length()));
        return (what == null) ? null
          : what.append(text(other ? "聞[き]いていました" : "聞[き]いてください", 'v')).with_asks(false);
      }
    for (String s : SAYING)
    {
      if (!other || !t.startsWith(s) || t.length() < s.length() + 2
          || NOT_SAID.indexOf(t.charAt(s.length())) != -1 || t.startsWith("不定", s.length())
          || t.startsWith("好了", s.length()) || (t.charAt(s.length()) == '明'
            && "天年早晚".indexOf(t.charAt(Math.min(t.length() - 1, s.length() + 1))) == -1))
        continue;
      String zh = t.substring(s.length());
      // 他说他不来: both are the same person
      String who = _g._line.substring(0, Math.max(0, _g._line.lastIndexOf(t)));
      boolean same = (zh.startsWith("他") || zh.startsWith("她")) && who.endsWith(zh.substring(0, 1))
        && !zh.startsWith("们", 1);
      zh = same ? zh.substring(1) : zh;
      Text r = part(zh, same ? JapaneseGrammar.NOT_YOU : 0);
      if (r == null || r.asks)
        return null;
      String said_it = s.equals("告诉我") ? "と教[おし]えてくれました" : "と言[い]っていました";
      if (r.writing.endsWith("てください") || r.writing.endsWith("でください"))
        return r.drop(4).append(text(said_it, 'v')); // 早く来てと言っていました
      Text q = !tells(r) ? null : joined(r, 'q');
      if (q == null)
        return null;
      q = with_ga(zh, q);
      return (same ? q : with_person(zh, q)).append(text(said_it, 'v'));
    }
    return null;
  }

  static final String[] I_SAID = { "早就说了", "早就说过", "早说了", "早说过", "都说了", "已经说了", "说了", "说过" };

  /** 我说了不行: だめだと言いました */
  Text i_said(String t, int said)
  {
    String s = JapaneseChanges.start_of(t, I_SAID);
    if (s.length() == 0 || !is_about(said, JapaneseGrammar.NOT_YOU) || is_other(t, said)
        || "一两三几很好算半多的什话".indexOf(t.charAt(s.length())) != -1)
      return null;
    Text r = part(t.substring(s.length()), 0);
    if (r != null && is_open_action(r) && "会要想能可我你他她这那".indexOf(t.charAt(s.length())) == -1)
      r = request(r); // 我说了坐下
    boolean request = r != null && (r.writing.endsWith("てください") || r.writing.endsWith("でください"));
    Text q = (r == null || r.asks) ? null : request ? r.drop(4) : !tells(r) ? null : joined(r, 'q');
    return (q == null) ? null : q.append(text(s.length() > 2 ? "と言[い]ったでしょう" : "と言[い]いました", 'v'));
  }

  /** 还好没迟到: 遅刻しなくて良かったです, 还好你来了: 来てくれて良かったです */
  Text thankful(String t)
  {
    for (String s : THANKFUL)
    {
      if (!t.startsWith(s) || t.length() < s.length() + 2)
        continue;
      boolean thanks = s.startsWith("多亏");
      String zh = t.substring(s.length());
      if (thanks && (JapaneseGrammar.is_living(zh) || JapaneseGrammar.is_person(zh)))
      {
        Text who = zh.startsWith("你") || zh.startsWith("您") ? text(zh.endsWith("们") ? "皆[みな]さん" : "あなた", 'n')
          : _g.noun(zh); // 多亏有你
        return (who == null || who.asks) ? null : who.append("のおかげです").with_kind('d');
      }
      Text r = statement(zh, 0);
      if (r == null)
        continue;
      boolean you = zh.startsWith("你") || zh.startsWith("您");
      if (you && r.writing.endsWith("ました"))
      {
        Text v = JapaneseGrammar.dictionary_form(r.drop(3));
        if (JapaneseGrammar.is_wanted(v))
          return JapaneseGrammar.conjugate(v, 't').append("くれて").append(thanks
              ? text("助[たす]かりました", 'v') : text("良[よ]かったです", 'd'));
      }
      if (thanks)
        return null;
      String w = r.writing;
      Text so = null;
      for (String end : new String[]{ "ませんでした", "ません", "ました", "ます" })
        if (so == null && w.endsWith(end) && w.length() > end.length())
        {
          Text v = JapaneseGrammar.dictionary_form(r.drop(end.length()));
          so = end.startsWith("ません") ? JapaneseGrammar.conjugate(v, 'n').append("なくて")
            : JapaneseGrammar.conjugate(v, 't');
        }
      if (so == null && w.endsWith("です"))
      {
        Text m = before_noun(r);
        so = (m == null) ? null : m.writing.equals("いい") ? null : m.writing.endsWith("い") ? m.drop(1).append("くて")
          : m.writing.endsWith("な") ? m.drop(1).append("で") : null;
      }
      return (so == null) ? null : so.append(text("良[よ]かったです", 'd'));
    }
    return null;
  }

  /** 虽然很贵但是很好吃, 因为下雨所以没去, 有空的话来玩, 又便宜又好吃 */
  Text two_clauses(String t, int said)
  {
    boolean although = t.startsWith("虽然");
    String s = although ? t.substring(2) : t;
    for (String but : BUT)
    {
      int i = s.indexOf(but, 2);
      if (i == -1 || i + but.length() >= s.length() - 1 || (but.length() == 1 && !although)
          || (but.equals("不过") && "来去瘾如分期敏".indexOf(s.charAt(i + 2)) != -1))
        continue; // 醒不过来
      Text a = statement(s.substring(0, i), said);
      Text b = (a == null) ? null : part(s.substring(i + but.length()), 0);
      if (b != null)
        return a.append("が、").append(b);
    }
    boolean because = t.startsWith("因为");
    s = because ? t.substring(2) : t;
    for (String so : SO)
    {
      int i = s.indexOf(so, 2);
      if (i == -1 || i + so.length() >= s.length() - 1)
        continue;
      Text a = statement(s.substring(0, i), said);
      Text b = (a == null) ? null : part(s.substring(i + so.length()), 0);
      if (b == null)
        continue;
      if (is_open(a) && !is_open(b))
        a = JapaneseGrammar.past(a); // 雨が降ったので、行きませんでした
      Text m = before_noun(a);
      return (m == null) ? null : m.append("ので、").append(b);
    }
    Text r = if_so(t, said);
    return (r == null) ? both(t) : r;
  }

  /** 如果不忙的话来玩, 下雨的话就不去, 要是有时间就去, 有问题就问我, 没带伞怎么办 */
  Text if_so(String t, int said)
  {
    String start = "";
    for (String s : IF)
      start = t.startsWith(s) ? s : start;
    String s = t.substring(start.length());
    boolean once = start.length() == 0 && s.charAt(0) == '一' && s.indexOf('就') > 1; // 一下班就回家
    s = once ? s.substring(1) : s;
    int i = s.indexOf("的话", 1);
    int end = i + 2;
    if (i == -1)
    {
      i = s.indexOf('就', once ? 1 : 2);
      end = i + 1;
    }
    if (i == -1 && s.length() > 4 && s.endsWith("怎么办"))
    {
      Text a = condition(s.substring(0, s.length() - 3), said);
      return (a == null) ? null : a.append("どうしましょう").with_kind('p');
    }
    if (i == -1)
      return null;
    String zh = s.substring(0, i);
    String then = JapaneseGrammar.without_start(s.substring(end), "就");
    boolean plain = start.length() == 0 && end == i + 1; // Without a word like 如果
    if (once && (zh.equals("开始") || zh.length() == 0 || "直起定会个".indexOf(zh.charAt(0)) != -1))
      return null; // 我一开始就说了
    if (plain && zh.indexOf('想') != -1 && zh.endsWith("想" + then)) // 想去就去
    {
      Text v = _g.verb(then);
      return (v == null || v.asks) ? null : JapaneseGrammar.conjugate(v, 'm').append("たければ")
        .append(JapaneseGrammar.conjugate(v, 'b')).append("いいです").with_kind('d');
    }
    if (then.equals("就") || (plain && ((then.endsWith("了") && !once) || then.equals("好") || then.equals("行") || JapaneseGrammar.is_beginning(zh)
            || then.length() == 0 || "是在有没会要像算能够知".indexOf(then.charAt(0)) != -1)))
      return null;
    Text a = condition(zh, said);
    if (a == null)
      return null;
    if (then.length() == 0)
      return a.with_kind('x');
    if (then.equals("好") || then.equals("好了") || then.equals("行"))
    {
      boolean wish = then.equals("好了") && start.length() > 0 && a.writing.endsWith("ら"); // 要是你在就好了
      boolean late = zh.contains("早") || zh.contains("当时") || zh.contains("那时") || zh.contains("没");
      return a.append(!wish ? "いいです" : late ? "よかったんですけど" : "いいんですけど").with_kind('d');
    }
    if (then.startsWith("怎么办"))
      return a.append("どうしましょう").with_kind('p');
    Text b = part(then, JapaneseGrammar.TIME);
    if (b == null)
      return null;
    if (once)
      return !b.writing.endsWith("ます") && !b.writing.endsWith("ました") ? null
        : a.append("すぐ").append(b);
    // 有空的话来玩, 你累了就休息
    boolean listener = zh.startsWith("你") || zh.startsWith("您") || is_about(said, JapaneseGrammar.LISTENER)
      || LISTENERS.contains(" " + zh + " ");
    if ((then.startsWith("来") && b.writing.endsWith("来ます")) || (listener
          && !is_about(said, ABOUT_SOMEONE & ~JapaneseGrammar.LISTENER) && "我他她咱".indexOf(then.charAt(0)) == -1))
      b = request(b);
    return a.append(b);
  }

  /** These are about the person who is told what to do then. */
  static final String LISTENERS = " 累了 累 困了 困 饿了 饿 渴了 冷 热 不舒服 喜欢 不喜欢 想 不想 有问题 有事 有什么问题 有什么事 有不懂的 "
    + "有需要 需要 想去 想吃 想要 有空 有时间 不忙 可以 方便 无聊 难受 有话 有意见 有种 有想法 有困难 有消息 有情况 ";

  /** 時間があれば, 雨が降ったら */
  Text condition(String zh, int said)
  {
    String s = zh;
    for (int k = 0; k < 3; k++)
    {
      Text known = JapaneseMessages.in_table(SAID_IF, s, 'x');
      if (known != null)
        return known;
      String who = JapaneseChanges.start_of(s, k == 0 ? new String[]{ "你们", "你", "您", "大家" }
          : new String[]{ "真的", "还", "也", "觉得" });
      if (who.length() == 0)
        break;
      s = s.substring(who.length());
    }
    if (zh.length() < 2 || (zh.endsWith("说") || zh.endsWith("讲") || zh.endsWith("写") || zh.endsWith("留")))
      return zh.equals("好") ? text("良[よ]ければ", 'x') : null; // 他们说的话
    Text a = statement(zh, said);
    return (a == null) ? null : when_so(with_ga(zh, without_you(a)));
  }

  /** 又便宜又好吃: 安くておいしいです */
  Text both(String t)
  {
    int i = (t.charAt(0) == '又') ? t.indexOf('又', 2) : -1;
    if (i == -1 || i == t.length() - 1)
      return null;
    Text a = _g.adjective(t.substring(1, i));
    Text b = _g.adjective(t.substring(i + 1));
    if (a == null || b == null)
      return null;
    a = (a.kind == 'a') ? a.append("で") : JapaneseGrammar.conjugate(a, 'k').append("て");
    return a.append(b).append("です").with_kind('d');
  }

  /** Messages are often written without a comma: 我到了你在哪, 嗯我知道了, 我吃了你呢.
      [line] has all its characters. */
  Text parts(String line)
  {
    int n = line.length();
    if (n < 4 || _depth > 1)
      return null;
    _depth++;
    Text r = two_parts(line, n);
    _depth--;
    return r;
  }

  Text two_parts(String line, int n)
  {
    _depth++; // First without parts of parts
    Text r = two(line, n);
    _depth--;
    return (r == null) ? two(line, n) : r;
  }

  /** Whether another part of a line can start here, unlike in 我找到了工作. */
  static boolean starts_again(String t)
  {
    if ("我你您他她它咱大谁什哪怎几为别不没请快先再但可所因如要想得该在等记给帮让叫".indexOf(t.charAt(0)) != -1)
      return !t.equals("不成") && !t.equals("我的") && !t.equals("你的") && !t.equals("他的") && !t.equals("她的")
        && !t.startsWith("不少") && !t.startsWith("几个") && !t.startsWith("等") || t.startsWith("等我")
        || t.startsWith("等你") || t.startsWith("等下") || t.startsWith("等一");
    if (t.startsWith("这") || t.startsWith("那")) // Not 做了这决定
      return t.length() > 4 && !t.startsWith("这么") && !t.startsWith("那么");
    for (String s : new String[]{ "有点", "有空", "有人", "有什么", "好累", "好困", "好饿", "好冷", "好热", "真的", "太", "谢谢",
          "对不起", "抱歉", "加油", "恭喜", "晚安", "明天见", "一会儿", "一起", "马上", "现在", "今天", "明天", "昨天", "晚上", "下次", "周末",
          "还是", "还有", "就这样", "便宜点", "便宜一点", "查一下", "确认一下", "看一下", "查收一下", "注意查收", "随便", "多穿点", "多喝水", "你瘦了", "你胖了", "辛苦", "注意", "小心", "慢慢", "放心", "早点", "准备", "出发", "回家", "走吧", "来吧", "去吧", "看看" })
      if (t.startsWith(s))
        return true;
    return false;
  }

  /** 我找你呢 isn't a question about the other person. */
  static boolean is_about_you(String before)
  {
    return "找想等说问爱看叫陪骗帮夸骂送带让请教接给跟和对比把被".indexOf(before.charAt(before.length() - 1)) != -1;
  }

  Text two(String line, int n)
  {
    for (int i = Math.min(5, n - 2); i > 0; i--)
    {
      String rest = line.substring(i);
      Text first = JapaneseMessages.in_table(FIRST_WORDS, line.substring(0, i), 'p');
      if (first == null || (i == 1 && "嗯哇喂".indexOf(line.charAt(0)) == -1)
          || (line.startsWith("喂") && "你您请有是谁听能在".indexOf(rest.charAt(0)) == -1)
          || ((line.startsWith("没") || line.startsWith("行") || line.startsWith("好")) && !starts_again(rest)))
        continue; // 喂给狗, 没事做
      Text next = complete(rest);
      if (next != null)
        return first.append("、").append(next).with_kind('p');
    }
    for (int i = Math.min(4, n - 2); i > 1; i--)
    {
      String said = line.substring(0, n - i);
      Text last = JapaneseMessages.in_table(LAST_WORDS, line.substring(n - i), 'p');
      if (last == null || (line.charAt(n - i) == '你' && is_about_you(said)) || said.endsWith("说")
          || said.endsWith("声") || (last.writing.equals("さようなら") && "了吧啦的".indexOf(said.charAt(said.length() - 1)) == -1))
        continue; // 我找你呢, 跟他说再见
      Text first = complete(said);
      if (first == null || (last.writing.length() == 0 && !tells(first)))
        continue;
      if (last.writing.length() > 0)
        return first.append("。").append(last).with_kind('p');
      while (first.writing.endsWith("ね") || first.writing.endsWith("よ"))
        first = first.drop(1);
      return first.append("よね").with_kind('p'); // 你是学生对吧
    }
    for (int i = n - 2; i > 1; i--)
    {
      char end = line.charAt(i - 1);
      String rest = line.substring(i);
      boolean told = rest.charAt(0) == '你' && line.endsWith("吧") && i > 2
        && !is_about_you(line.substring(0, i)); // 我在家你来吧
      boolean begs = line.startsWith("求") || line.startsWith("我求") || line.startsWith("拜托"); // 求求你别走
      told |= i > 2 && (begs || "特告区分性个级差识类离道鉴派永就也都你您请可先".indexOf(end) == -1) // 我没事别担心
        && !line.substring(0, i).endsWith("最好") && !line.substring(0, i).endsWith("还是") && !line.substring(0, i).endsWith("千万")
        && (rest.startsWith("别") || rest.startsWith("不用") || rest.startsWith("不要")) && !rest.startsWith("别的")
        && !rest.startsWith("别人") && rest.length() > 2;
      if (("了吗吧呢啊呀啦哦".indexOf(end) == -1 && !told) || (end == '了' && i < 3)
          || rest.startsWith("没有") || rest.equals("没") || !starts_again(rest))
        continue;
      Text a = complete(line.substring(0, i));
      Text b = (a == null) ? null : complete(rest);
      if (b != null)
        return a.append("。").append(b).with_kind('p');
    }
    return null;
  }

  /** A complete message with か and ね. */
  Text complete(String line)
  {
    if (line.length() < 2)
      return null;
    Text r = _g.translate_line(line);
    return (r == null || !(JapaneseGrammar.is_line(r) || ends_well(r))) ? null : r.with_asks(false);
  }

  /** Whether it's a sentence and not only a noun. */
  static boolean ends_well(Text r)
  {
    String w = r.writing;
    while (w.endsWith("ね") || w.endsWith("よ") || w.endsWith("か"))
      w = w.substring(0, w.length() - 1);
    for (String s : new String[]{ "です", "ます", "ません", "でした", "ました", "ください", "ましょう", "でしょう" })
      if (w.endsWith(s))
        return true;
    return false;
  }
}
