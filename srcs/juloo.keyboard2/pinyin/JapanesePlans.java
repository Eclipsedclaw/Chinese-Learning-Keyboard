package juloo.keyboard2.pinyin;

import juloo.keyboard2.pinyin.JapaneseGrammar.Text;

/** What one does with someone, what one does when something else is done and
    what one is grateful for: 带孩子去公园, 下班去喝酒, 到了给我打电话, 感谢你的帮助.
    Like [JapaneseReports], this is used when nothing else in [JapaneseGrammar],
    which explains what [said] is, matches. */
final class JapanesePlans
{
  /** What is done first and its verb. */
  static final String[] DONE = {
    "看完|读完", "見終[みお]わる5", "洗完", "洗[あら]い終[お]わる5", "做完|弄完|忙完", "終[お]わる5", "说完|聊完", "話[はな]し終[お]わる5", "喝完", "飲[の]み終[お]わる5", "改完", "直[なお]し終[お]わる5",
    "玩完", "遊[あそ]び終[お]わる5", "结束", "終[お]わる5", "洗完澡|洗了澡", "お風呂[ふろ]に入[はい]る5", "刷完牙", "歯[は]を磨[みが]く5", "学完", "学[まな]び終[お]わる5", "睡醒|醒了", "目[め]が覚[さ]める1",
    "考完试|考完", "試験[しけん]が終[お]わる5", "开完会", "会議[かいぎ]が終[お]わる5", "上完课", "授業[じゅぎょう]が終[お]わる5", "拍完", "撮[と]り終[お]わる5", "化完妆", "メイクが終[お]わる5",
    "下班", "仕事[しごと]が終[お]わる5", "下课|上完课", "授業[じゅぎょう]が終[お]わる5", "放学", "学校[がっこう]が終[お]わる5",
    "到家|回到家|到家里", "家[いえ]に着[つ]く5", "到|到达|到地方|到那里|到那儿|到那边", "着[つ]く5", "到站", "駅[えき]に着[つ]く5",
    "到公司", "会社[かいしゃ]に着[つ]く5", "到学校", "学校[がっこう]に着[つ]く5", "到酒店|到宾馆", "ホテルに着[つ]く5", "到机场", "空港[くうこう]に着[つ]く5",
    "起床|起来|睡醒|醒|醒来|睡起来", "起[お]きる1", "忙完", "手[て]が空[あ]く5", "好|弄好|做好|搞定|修好", "できる1",
    "做完|弄完|结束|忙活完", "終[お]わる5", "准备好|收拾好", "準備[じゅんび]ができる1", "有空|有时间", "時間[じかん]がある5",
    "开完会|会开完", "会議[かいぎ]が終[お]わる5", "考完试|考完|考试结束", "試験[しけん]が終[お]わる5", "吃完饭|吃过饭", "ご飯[はん]を食[た]べる1",
    "吃完|吃好", "食[た]べ終[お]わる5", "喝完", "飲[の]み終[お]わる5", "洗完澡|洗好澡", "お風呂[ふろ]から上[あ]がる5", "看完", "見終[みお]わる5",
    "写完", "書[か]き終[お]わる5", "收到|收到货|货到|快递到", "届[とど]く5", "回来", "帰[かえ]ってくるk", "回家", "家[いえ]に帰[かえ]る5",
    "下车", "降[お]りる1", "上车", "乗[の]る5", "出门", "出[で]かける1", "出发", "出発[しゅっぱつ]するs", "毕业", "卒業[そつぎょう]するs",
    "放假", "休[やす]みになる5", "发工资", "給料[きゅうりょう]が出[で]る1", "想好|决定好|定好|决定|定下来", "決[き]まる5", "买完|买好", "買[か]い終[お]わる5",
    "下飞机", "飛行機[ひこうき]を降[お]りる1", "写完作业|做完作业", "宿題[しゅくだい]が終[お]わる5", "搬完家", "引[ひ]っ越[こ]しが終[お]わる5",
    "天亮", "夜[よ]が明[あ]ける1", "雨停", "雨[あめ]がやむ5", "上完厕所", "トイレに行[い]く5", "打完电话", "電話[でんわ]が終[お]わる5",
  };
  /** After these one only asks for a message: 好了叫我. */
  static final String NOT_ALONE = " 好 到 醒 起来 有空 有时间 结束 收到 回来 决定 回家 出门 出发 上车 下车 ";
  static final String[] LINKS = {
    "了以后", "了之后", "以后", "之后", "了再", "了就", "后就", "后再", "再", "就", "后", "了",
  };
  static final String[] TELL = {
    "告诉", "叫我", "叫一下", "喊我", "说一声", "说一下", "说声", "联系", "通知", "给我", "发我", "发给", "跟我说", "和我说", "打电话", "打给我", "发消息",
    "发微信", "发信息", "回我", "回复", "回个", "发个", "来找我", "找我", "记得", "提醒", "请", "麻烦",
  };
  /** What is said then without more words. */
  static final String[] TOLD = {
    "叫我|喊我|叫我一声|叫我一下|喊我一声", "呼[よ]んでください", "说一声|说一下|说声|跟我说|和我说|跟我说一声|跟我说一下|告诉我一声|告诉我一下|通知我|通知我一声|吱一声",
    "教[おし]えてください", "叫我起床", "起[お]こしてください", "回我|回我一下|回个消息|回个信息|回个信", "返事[へんじ]をください", "回个电话|给我回个电话|给我回电话",
    "電話[でんわ]をください", "发个消息|发个信息|发个微信|给我发个消息|给我发个信息|给我发消息", "連絡[れんらく]をください",
    "打电话给我|给我打电话|打个电话给我|给我打个电话|打给我", "電話[でんわ]してください",
  };
  /** What one can do right after something, without a word between: 下班去喝酒. */
  static final String NEXT = "去来一再给告叫找联记回喝看买帮打";

  /** What one thanks for. */
  static final String[] THANKED = {
    "支持", "応援[おうえん]", "理解|体谅|谅解", "ご理解[りかい]", "配合|合作", "ご協力[きょうりょく]", "关注", "フォロー", "建议|意见", "アドバイス",
    "邀请", "お誘[さそ]い", "招待|款待", "おもてなし", "分享", "シェア", "回复|答复|回信", "お返事[へんじ]", "祝福|祝愿", "お祝[いわ]いの言葉[ことば]",
    "光临", "ご来店[らいてん]", "关心", "お気遣[きづか]い", "好意", "ご好意[こうい]", "解释|说明", "ご説明[せつめい]", "介绍|推荐", "ご紹介[しょうかい]",
    "指导|教导|指点", "ご指導[しどう]", "评论|留言", "コメント", "点赞|赞", "いいね", "通知|告知", "お知[し]らせ", "等待|耐心等待", "お待[ま]ちいただき、",
    "帮助", "助[たす]けてくれて", "帮忙", "手伝[てつだ]ってくれて", "陪伴", "そばにいてくれて", "照顾|关照", "面倒[めんどう]を見[み]てくれて", "耐心", "根気[こんき]よく付[つ]き合[あ]ってくれて",
    "夸奖|称赞|夸赞", "褒[ほ]めてくれて", "鼓励", "励[はげ]ましてくれて", "信任", "信頼[しんらい]してくれて", "努力|付出", "頑張[がんば]ってくれて",
    "提醒", "教[おし]えてくれて", "留意", "気[き]にかけてくれて",
  };
  static final String[] THANKS = {
    "非常感谢", "十分感谢", "万分感谢", "衷心感谢", "真的很感谢", "真的感谢", "太感谢", "感谢", "多谢", "谢谢",
  };
  static final String[] YOU = { "你们", "您们", "你", "您" };

  /** What is said to someone: 跟他说谢谢. */
  static final String[] GREETINGS = {
    "谢谢|感谢", "ありがとう", "再见", "さようなら", "拜拜", "バイバイ", "对不起|抱歉", "ごめんなさい", "晚安", "おやすみなさい", "你好|您好", "こんにちは",
    "早安|早上好|早", "おはよう", "加油", "頑張[がんば]って", "生日快乐", "お誕生日[たんじょうび]おめでとう", "新年快乐|新年好", "明[あ]けましておめでとう",
    "恭喜", "おめでとう", "我爱你", "愛[あい]してる",
  };

  final JapaneseGrammar _g;
  final JapaneseMessages _messages;
  final JapaneseReports _reports;

  JapanesePlans(JapaneseGrammar g, JapaneseMessages m, JapaneseReports r)
  {
    _g = g;
    _messages = m;
    _reports = r;
  }

  static Text text(String s, char kind) { return JapaneseGrammar.text(s, kind); }

  static boolean is_about(int said, int who) { return (said & who) != 0; }

  static boolean is_you(String zh)
  {
    for (String s : YOU)
      if (zh.equals(s))
        return true;
    return false;
  }

  /** Returns [null] if it's nothing of this. */
  Text find(String t, int said)
  {
    if (t.length() < 4)
      return null;
    Text r = take_me(t, said);
    if (r == null)
      r = after_that(t, said);
    if (r == null)
      r = learned(t);
    return (r == null) ? greeting(t, said) : r;
  }

  /** 送孩子去学校: 子供を学校まで送る, 带妈妈去吃饭: 母を食事に連れて行く, 陪他去医院,
      带伞去公司. This is a verb. */
  Text accompany(String t)
  {
    int n = t.length();
    char c = (n < 3) ? ' ' : t.charAt(0);
    if ("送带陪".indexOf(c) == -1)
      return null;
    for (int i = Math.min(n - 1, 6); i > 1; i--)
    {
      String zh = t.substring(1, i);
      String rest = t.substring(i);
      if ("去到回来上".indexOf(rest.charAt(0)) == -1 || zh.startsWith("我"))
        continue;
      boolean you = is_you(zh);
      boolean living = you || JapaneseGrammar.is_living(zh) || JapaneseGrammar.is_person(zh);
      Text who = you ? text("", 'x') : _g.noun(zh);
      if (who == null || who.asks || (!living && c != '带'))
        continue;
      Text there = living ? with_living(c, rest) : with_thing(rest);
      if (there == null)
        continue;
      if (!you)
        who = who.append(c == '陪' ? "と" : "を");
      if (c == '陪')
        who = who.append(text("一緒[いっしょ]に", 'x'));
      return who.append(there);
    }
    return null;
  }

  /** What is done with a person or an animal, for example after 带. */
  Text with_living(char c, String rest)
  {
    String to = rest.substring(1);
    boolean home = rest.equals("回家") || rest.equals("回去") || rest.equals("到家") || rest.equals("去家里");
    Text place = (to.length() == 0 || "去到来".indexOf(rest.charAt(0)) == -1) ? null : place(to);
    if (rest.equals("上学") || to.equals("上学"))
      place = text("学校[がっこう]", 'l');
    if (c == '送')
      return home ? text("家[いえ]まで送[おく]る", '5')
        : (place == null || rest.charAt(0) == '来') ? null : place.append(text("まで送[おく]る", '5'));
    if (c == '陪')
    {
      if (home)
        return text("家[いえ]に帰[かえ]る", '5');
      if (place != null)
        return place.append(rest.charAt(0) == '来' ? text("に来[く]る", 'k') : text("に行[い]く", '5'));
      return (to.length() == 0 || rest.charAt(0) != '去') ? null
        : JapaneseGrammar.going(_g.verb(to), '去');
    }
    if (home)
      return text("家[いえ]に連[つ]れて帰[かえ]る", '5');
    if (rest.equals("去"))
      return text("連[つ]れて行[い]く", '5');
    if (rest.equals("来") || rest.equals("过来"))
      return text("連[つ]れてくる", 'k');
    if (place != null)
      return place.append(rest.charAt(0) == '来' ? text("に連[つ]れてくる", 'k')
          : text("に連[つ]れて行[い]く", '5'));
    if (rest.charAt(0) != '去')
      return null;
    if (to.equals("看病") || to.equals("看医生"))
      return text("病院[びょういん]に連[つ]れて行[い]く", '5');
    Text v = JapaneseGrammar.going(_g.verb(to), '去'); // 映画を見に行く
    return (v == null || v.asks || !v.writing.endsWith("に行く")) ? null
      : v.drop(2, 2).append(text("連[つ]れて行[い]く", '5'));
  }

  /** 带伞去公司 */
  Text with_thing(String rest)
  {
    if (rest.equals("去"))
      return text("持[も]って行[い]く", '5');
    if (rest.equals("来") || rest.equals("过来"))
      return text("持[も]ってくる", 'k');
    Text place = (rest.length() < 2 || "去来".indexOf(rest.charAt(0)) == -1) ? null
      : place(rest.substring(1));
    return (place == null) ? null : place.append(rest.charAt(0) == '来'
        ? text("に持[も]ってくる", 'k') : text("に持[も]って行[い]く", '5'));
  }

  Text place(String zh)
  {
    Text r = _messages.place(zh);
    return (r == null || r.asks) ? null : r;
  }

  /** 送我去车站, 能带我去吗, 他送我回家了 */
  Text take_me(String t, int said)
  {
    if (is_about(said, JapaneseGrammar.THING | JapaneseGrammar.PLACE))
      return null;
    boolean other = is_about(said, JapaneseGrammar.SOMEONE | JapaneseGrammar.NOUN);
    String can = JapaneseChanges.start_of(t, "能不能", "可不可以", "可以", "能", "请", "快", "会", "要");
    String s = t.substring(can.length());
    if (s.length() < 3 || "送带陪".indexOf(s.charAt(0)) == -1 || s.charAt(1) != '我')
      return null;
    boolean done = s.endsWith("了");
    s = done ? s.substring(0, s.length() - 1) : JapaneseGrammar.without_end(s, "吧");
    String rest = s.substring(s.startsWith("们", 2) ? 3 : 2);
    Text v = (rest.length() == 0) ? null : accompany(s.substring(0, 1) + "你" + rest);
    if (v == null || v.asks)
      return null;
    v = JapaneseGrammar.conjugate(v, 't');
    boolean asks = can.contains("不");
    if (asks || (_g._question && can.length() > 0))
      return v.append("もらえます").with_kind('v').with_asks(asks);
    if (done || other)
      return v.append(done ? "くれました" : "くれます").with_kind('v');
    return (_g._question || is_about(said, JapaneseGrammar.NOT_YOU)) ? null
      : v.append("ください").with_kind('v');
  }

  /** 下班去喝酒, 吃完饭去散步, 下课了来找我, 写完作业再玩, 好了叫我 */
  Text after_that(String t, int said)
  {
    if (is_about(said, JapaneseGrammar.THING | JapaneseGrammar.PLACE) || _g._question)
      return null;
    for (int i = Math.min(t.length() - 2, 8); i > 0; i--)
    {
      String zh = t.substring(0, i);
      String rest = t.substring(i);
      String link = JapaneseChanges.start_of(rest, LINKS);
      Text first = done_first(zh);
      if (first == null || (link.length() == 0 && (NEXT.indexOf(rest.charAt(0)) == -1
              || JapaneseChanges.has(NOT_ALONE, zh) || zh.startsWith("到"))))
        continue;
      rest = rest.substring(link.length());
      boolean tells = JapaneseChanges.start_of(rest, TELL).length() > 0;
      if (rest.length() == 1 && link.contains("再")) // 吃完再走
      {
        Text v = rest.equals("说") ? text("考[かんが]える", '1') : _g.verb(rest);
        if (v != null && !v.asks && v.is(JapaneseGrammar.VERB_KINDS))
          return JapaneseGrammar.conjugate(first, 't').append("から").append(rest.equals("说") || is_about(said, JapaneseGrammar.NOT_YOU)
              ? JapaneseGrammar.conjugate(v, 'm').append(rest.equals("说") ? "ましょう" : "ます").with_kind('v') : JapaneseRequests.please(v));
      }
      if (rest.length() < 2 || (link.equals("了") && JapaneseChanges.has(NOT_ALONE, zh) && !tells))
        continue;
      boolean done = rest.endsWith("了");
      Text then = JapaneseMessages.in_table(TOLD, rest, 'v');
      if (then != null && !is_about(said, JapaneseGrammar.NOT_YOU))
        return JapaneseGrammar.conjugate(first, 'a').append("ら").append(then).with_kind('v');
      then = _reports.part(rest, is_about(said, JapaneseGrammar.LISTENER)
          ? JapaneseGrammar.LISTENER : 0);
      if (then == null || (done && link.equals("了")))
        continue;
      if (then.writing.endsWith("ました"))
        return !done ? null : JapaneseGrammar.conjugate(first, 't').append("から").append(then)
          .with_kind('v');
      if (then.writing.endsWith("ます"))
      {
        if (tells && !is_about(said, JapaneseGrammar.NOT_YOU))
          then = JapaneseReports.request(then);
        else if (!JapaneseGrammar.is_wanted(JapaneseGrammar.dictionary_form(then.drop(2))))
          continue;
      }
      else if (!then.writing.endsWith("ください") && !then.writing.endsWith("ましょう")
          && !then.writing.endsWith("たいです"))
        continue;
      return (then == null) ? null : JapaneseGrammar.conjugate(first, 'a').append("ら").append(then)
        .with_kind('v');
    }
    return null;
  }

  /** 下班, 写完作业 */
  Text done_first(String zh)
  {
    String known = entry(DONE, zh);
    if (known != null)
      return JapaneseGrammar.verb_entry(known);
    int i = zh.indexOf('完', 1);
    if (i == -1 || i > 2 || i == zh.length() - 1)
      return null;
    Text what = _g.noun(zh.substring(i + 1));
    Text v = (what == null || what.asks) ? null
      : JapaneseGrammar.object_verb(zh.substring(0, i), zh.substring(i + 1));
    return (v == null || v.asks) ? null : what.append(v);
  }

  /** What is written in [table] after [word]. */
  static String entry(String[] table, String word)
  {
    for (int i = 0; i < table.length; i += 2)
      if (JapaneseGrammar.is_named(table[i], word))
        return table[i + 1];
    return null;
  }

  /** 学会了开车: 運転できるようになりました */
  Text learned(String t)
  {
    if (!t.startsWith("学会"))
      return null;
    String zh = JapaneseGrammar.without_end(JapaneseGrammar.without_start(t.substring(2), "了"), "了");
    if (zh.length() == 0 || !t.contains("了"))
      return null;
    Text n = zh.endsWith("语") || zh.endsWith("文") ? _g.noun(zh) : null;
    Text v = (n == null) ? _g.verb(zh) : null;
    if (n == null && (v == null || v.asks))
      return null;
    return (n != null ? n.append("ができる") : JapaneseGrammar.potential(v).append("る"))
      .append("ようになりました").with_kind('v');
  }

  /** 跟他说谢谢, 替我跟老师说声抱歉, 我跟妈妈说了晚安 */
  Text greeting(String t, int said)
  {
    for (int i = 0; i < GREETINGS.length; i += 2)
      for (String s : JapaneseGrammar.names(GREETINGS[i]))
      {
        String how = t.endsWith(s) ? JapaneseGrammar.without_end(t, s) : "";
        String say = JapaneseChanges.end_of(how, "说了一声", "说一声", "说了声", "说声", "说了", "道了声", "道声", "说", "道");
        if (say.length() == 0 || how.length() == t.length())
          continue;
        String to = JapaneseMessages.cut(how, say);
        String ask = JapaneseChanges.start_of(to, "替我", "帮我", "代我", "请替我", "请帮我", "记得", "去", "快");
        to = to.substring(ask.length());
        if (to.length() < 2 || "跟和对向给".indexOf(to.charAt(0)) == -1)
          return null;
        Text who = is_you(to.substring(1)) ? text("", 'x') : _g.noun(to.substring(1));
        if (who == null || who.asks || !(is_you(to.substring(1)) || JapaneseGrammar.is_living(to.substring(1))
              || JapaneseGrammar.is_person(to.substring(1))))
          return null;
        boolean me = is_about(said, JapaneseGrammar.NOT_YOU | JapaneseGrammar.SOMEONE | JapaneseGrammar.NOUN);
        String end = say.contains("了") ? "と言[い]いました" : me ? "と言[い]います"
          : ask.contains("我") ? "と伝[つた]えてください" : "と言[い]ってください";
        return who.append(who.writing.length() == 0 ? "" : "に").append(text(GREETINGS[i + 1], 'x'))
          .append(text(end, 'v'));
      }
    return null;
  }

  /** 感谢大家的支持, 谢谢你救了我, 多谢款待 */
  Text thanks(String t)
  {
    String start = JapaneseChanges.start_of(t, THANKS);
    if (start.length() == 0)
      return null;
    String s = t.substring(start.length());
    if (is_you(s)) // 非常感谢你
      return text("本当[ほんとう]にありがとうございます", 'p');
    String you = JapaneseChanges.start_of(s, YOU);
    String all = (you.length() > 0) ? "" : JapaneseChanges.start_of(s, "大家", "各位");
    s = s.substring(you.length() + all.length());
    boolean owned = s.charAt(0) == '的' && s.length() > 1;
    s = owned ? s.substring(1) : s;
    Text to = text(all.length() > 0 ? "皆[みな]さん、" : "", 'x');
    int of = (you.length() + all.length() > 0) ? -1 : s.indexOf('的');
    String who = (of == -1) ? s : s.substring(0, of);
    if (you.length() + all.length() == 0 && JapaneseGrammar.is_living(who)) // 谢谢老师, 感谢老师的帮助
    {
      to = _g.noun(who, false);
      if (to == null || to.asks)
        return null;
      to = to.append("、");
      if (of == -1)
        return to.append(text("ありがとうございます", 'p'));
      s = s.substring(of + 1);
    }
    Text what = JapaneseChanges.in_table(THANKED, s, 'x');
    Text thanks = text("ありがとうございます", 'p');
    if (what != null)
      return to.append(what).append(thanks).with_kind('p');
    if (owned)
    {
      what = _g.noun(s);
      return (what == null || what.asks || JapaneseGrammar.is_living(s)) ? null
        : to.append(what).append(thanks).with_kind('p');
    }
    if (you.length() + all.length() == 0)
      return null;
    String can = JapaneseChanges.start_of(s, "能够", "能", "可以", "愿意");
    s = s.substring(can.length());
    String how = JapaneseChanges.start_of(s, "一直", "特意", "特地", "专门", "今天", "昨天", "还", "又", "总是", "每次");
    s = s.substring(how.length());
    if (s.startsWith("是") || s.startsWith("不") || s.startsWith("没"))
      return null;
    if (s.endsWith("了"))
      s = s.substring(0, s.length() - 1);
    else if (s.indexOf('了', 1) != -1 && s.indexOf('了', 1) < 4) // 救了我
      s = s.substring(0, s.indexOf('了', 1)) + s.substring(s.indexOf('了', 1) + 1);
    Text v = (s.length() == 0) ? null : _g.verb(s);
    if (v == null && (s.endsWith("我") || s.endsWith("我们"))) // 救我
    {
      v = _g.lookup(s.substring(0, s.lastIndexOf('我')));
      v = (v == null || !v.is(JapaneseGrammar.VERB_KINDS)) ? null : v;
    }
    if (v == null || v.asks || !JapaneseGrammar.is_wanted(v))
      return null;
    if (v.writing.startsWith("私を") || v.writing.startsWith("私に"))
      v = JapaneseGrammar.without_me(v);
    Text when = text(how.startsWith("特") || how.startsWith("专") ? "わざわざ" : how.equals("一直") || how.equals("总是")
        ? "いつも" : how.equals("今天") ? "今日[きょう]は" : how.equals("昨天") ? "昨日[きのう]は" : how.equals("又")
        ? "また" : how.equals("每次") ? "毎回[まいかい]" : "", 'x');
    v = JapaneseGrammar.conjugate(v, 't');
    return to.append(when).append(v.writing.endsWith("くれて") ? v : v.append("くれて")).append(thanks)
      .with_kind('p');
  }
}
