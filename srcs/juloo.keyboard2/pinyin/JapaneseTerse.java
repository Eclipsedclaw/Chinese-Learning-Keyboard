package juloo.keyboard2.pinyin;

import juloo.keyboard2.pinyin.JapaneseGrammar.Text;

/** Messages that leave out what is clear anyway: 吃药没, 关灯睡觉, 还缺两个人,
    多喝水少喝酒, 请你喝咖啡, 饭谁做. [JapaneseGrammar] explains what [said] is. */
final class JapaneseTerse
{
  /** What isn't a treat: 请你吃药. */
  static final String NOT_TREATED = " 药 水 完 慢点 快点 点 饱 亏 醋 惊 苦 好 ";
  static final String[] TREATED = {
    "看电影|看场电影", "映画[えいが]をおごります", "看演唱会", "コンサートに招待[しょうたい]します", "看演出", "公演[こうえん]に招待[しょうたい]します", "唱歌|唱K", "カラオケをおごります",
    "泡温泉", "温泉[おんせん]をおごります", "吃大餐", "ごちそうします", "吃好吃的", "おいしい物[もの]をごちそうします", "吃饭|吃顿饭|吃个饭", "ご飯[はん]をごちそうします", "喝一杯|喝杯", "一杯[いっぱい]ごちそうします",
  };
  /** Some of something, without saying of what. */
  static final String[] SOME = {
    "一个|一只|一块|一颗|一份|一盘|一盒|一包|一袋", "一[ひと]つ", "两个|两只|两块|两颗|两份|两盘|两盒|两包|两袋", "二[ふた]つ", "三个|三只|三块|三颗|三份|三盘|三盒|三包|三袋", "三[みっ]つ",
    "一张", "一枚[いちまい]", "两张", "二枚[にまい]", "三张", "三枚[さんまい]", "一杯|一碗", "一杯[いっぱい]", "两杯|两碗", "二杯[にはい]", "三杯|三碗", "三杯[さんばい]",
    "一瓶|一根|一支|一条", "一本[いっぽん]", "两瓶|两根|两支|两条", "二本[にほん]", "三瓶|三根|三支|三条", "三本[さんぼん]", "一本", "一冊[いっさつ]", "两本", "二冊[にさつ]",
    "一件|一套", "一着[いっちゃく]", "两件|两套", "二着[にちゃく]", "一双", "一足[いっそく]", "两双", "二足[にそく]", "一口", "一口[ひとくち]", "两口", "二口[ふたくち]",
    "一点|一点儿", "少[すこ]し",
  };
  static final String MEASURES = "个只块颗份盘盒包袋张杯碗瓶根支条本件套双口";
  /** 吃的什么: what someone did, after 何を. */
  static final String[] DONE_WHAT = {
    "吃", "食[た]べた", "喝", "飲[の]んだ", "买", "買[か]った", "看", "見[み]た", "点", "頼[たの]んだ", "做", "作[つく]った", "聊", "話[はな]した", "送", "あげた", "选|挑", "選[えら]んだ", "写", "書[か]いた",
    "学", "勉強[べんきょう]した", "唱", "歌[うた]った", "画", "描[か]いた", "拿", "取[と]った", "带", "持[も]ってきた", "问", "聞[き]いた", "弹", "弾[ひ]いた", "听", "聞[き]いた", "拍", "撮[と]った", "寄", "送[おく]った",
  };
  /** What one does once more, without an object. */
  static final String[] DONE_AGAIN = {
    "买", "買[か]う5", "喝", "飲[の]む5", "吃", "食[た]べる1", "拿", "取[と]る5", "点|叫", "頼[たの]む5", "拍", "撮[と]る5", "写", "書[か]く5", "做", "作[つく]る5", "选|挑", "選[えら]ぶ5",
    "加|添", "足[た]す5", "等", "待[ま]つ5", "送", "送[おく]る5", "寄", "送[おく]る5", "印|打印", "印刷[いんさつ]するs", "找", "探[さが]す5", "带", "持[も]っていく5", "借", "借[か]りる1",
    "尝", "味見[あじみ]するs", "订", "予約[よやく]するs", "画", "描[か]く5", "开", "開[あ]ける1", "倒", "注[つ]ぐ5", "切", "切[き]る5",
  };
  /** What one can't do to the end or can't move, after が. */
  static final String[] UNABLE = {
    "喝不完", "飲[の]みきれません", "吃不完", "食[た]べきれません", "看不完", "見[み]きれません", "做不完|写不完|干不完|弄不完|忙不完", "終[お]わりません", "用不完|花不完", "使[つか]いきれません",
    "装不下|放不下|塞不下", "入[はい]りきれません", "搬不动|抬不动|拿不动|提不动|拎不动|背不动", "重[おも]くて持[も]てません", "推不动|拉不动", "重[おも]くて動[うご]きません",
    "咬不动|嚼不动", "硬[かた]くて噛[か]めません", "切不动", "硬[かた]くて切[き]れません", "拧不开", "固[かた]くて開[あ]けられません", "学不会", "なかなか覚[おぼ]えられません", "记不住", "覚[おぼ]えられません",
  };
  /** What comes second: 关灯睡觉. */
  static final String LATER = " 睡觉 回家 出门 吃饭 走路 上车 下车 上班 上学 休息 出发 进去 进来 出去 出来 做饭 洗澡 喝茶 聊天 看书 回去 下楼 上楼 看电影 看电视 上床 下班 放学 健身 化妆 刷牙 "
    + "洗脸 洗手 写作业 做作业 喝咖啡 逛街 唱歌 玩游戏 打游戏 付钱 结账 ";
  /** Before someone: 带他走 isn't two actions. */
  static final String WITH_SOMEONE = "带等送拉抱陪接领叫让请帮看去来在跟和给想要能会小";
  static final String[] BY = { "开车", "車[くるま]で", "打车|打的", "タクシーで", "骑车", "自転車[じてんしゃ]で", "坐车", "車[くるま]で", "坐地铁", "地下鉄[ちかてつ]で" };
  /** 带他走: where someone is taken, after the person. */
  static final String[] LED = {
    "走", "を連[つ]れていく5", "出去", "を外[そと]に連[つ]れ出[だ]す5", "进去|进来", "を中[なか]に入[い]れる1", "回来|过来", "を連[つ]れてくるk", "回去|回家", "を家[いえ]に連[つ]れて帰[かえ]る5",
    "上楼|上去", "を上[うえ]に連[つ]れていく5", "下楼|下去", "を下[した]に連[つ]れていく5", "出来", "を連[つ]れ出[だ]す5",
  };
  /** Before an amount: 大概十分钟. What comes before and after the amount. */
  static final String[] ABOUT = {
    "大概要|大约要|差不多要|大概得|差不多得", "だいたい|かかります", "大概是|大约是|差不多是|大概有|差不多有|大约有|大概|大约|差不多", "だいたい|です", "最多也就|最多|顶多", "多[おお]くても|です",
    "至少要|最少要|起码要|至少得|起码得", "少[すく]なくとも|かかります", "至少有|至少|最少|起码", "少[すく]なくとも|です", "还不到|不到", "|足[た]らずです", "超过|不止", "|以上[いじょう]です",
    "只要|只有|只用|就|才", "たったの|です", "大概需要|大约需要|差不多需要", "だいたい|かかります",
  };
  /** Who does something with a thing. */
  static final String[] WHO_DOES = {
    "负责|管", "担当[たんとう]するs", "干|来|来做|搞|弄|来弄", "やる5", "做", "作[つく]る5", "处理", "対応[たいおう]するs", "出|付|来付|掏", "払[はら]う5", "决定|定|说了算", "決[き]める1", "知道", "知[し]っている1",
    "有", "持[も]っている1", "来写", "書[か]く5", "去", "行[い]く5", "去买|来买", "買[か]いに行[い]く5", "去拿|来拿", "取[と]りに行[い]く5", "去取", "取[と]りに行[い]く5",
  };

  final JapaneseGrammar _g;
  final JapaneseMessages _messages;

  JapaneseTerse(JapaneseGrammar g, JapaneseMessages m)
  {
    _g = g;
    _messages = m;
  }

  static Text text(String s, char kind) { return JapaneseGrammar.text(s, kind); }
  static boolean has(String words, String t) { return JapaneseMessages.has(words, t); }
  static String start_of(String t, String... starts) { return JapaneseChanges.start_of(t, starts); }
  static String end_of(String t, String... ends) { return JapaneseChanges.end_of(t, ends); }
  static String cut(String t, String end) { return JapaneseMessages.cut(t, end); }

  static Text in_table(String[] table, String word, char kind)
  {
    return JapaneseMessages.in_table(table, word, kind);
  }

  /** What other rules would understand in another way. */
  Text early(String t, int said)
  {
    Text r = JapaneseActions.is_other(said) ? null : treat(t, said);
    if (r == null && said == 0)
      r = time_to(t);
    if (r == null)
      r = many(t);
    if (r == null && (said & (JapaneseGrammar.SOMEONE | JapaneseGrammar.LISTENER)) == 0)
      r = about(t);
    if (r == null)
      r = what_was(t);
    return (r == null && t.startsWith("再")) ? once_more(t) : r;
  }

  /** What nothing else matches. */
  Text find(String t, int said)
  {
    Text r = done_yet(t, said);
    if (r == null)
      r = unable(t);
    if (r == null)
      r = short_of(t);
    if (r == null && !JapaneseActions.is_other(said))
      r = more_and_less(t);
    if (r == null)
      r = who_does(t);
    if (r == null)
      r = hooked(t);
    if (r == null)
      r = looks_like(t);
    return (r == null && JapaneseActions.is_other(said)) ? ignored(t) : r;
  }

  /** 请你喝咖啡, 我请你吃火锅, 请我喝奶茶 */
  Text treat(String t, int said)
  {
    boolean mine = JapaneseActions.is_about_me(said);
    String start = mine ? start_of(t, "请你们", "请你", "请大家") : start_of(t, "请你", "请我");
    String s = JapaneseGrammar.without_end(t.substring(start.length()), "吧");
    if (start.length() == 0 || s.length() < 2 || s.endsWith("了"))
      return null;
    boolean me = start.equals("请我");
    Text r = in_table(TREATED, s, 'v');
    if (r == null && "吃喝".indexOf(s.charAt(0)) != -1)
    {
      String zh = JapaneseGrammar.without_start(s.substring(1), "个");
      Text what = has(NOT_TREATED, zh) ? null : _messages.thing(_g.strip_quantity(zh));
      r = (what == null) ? null : what.append("を").append(text("ごちそうします", 'v'));
    }
    if (r == null || (_g._question && !me))
      return null;
    return me ? r.drop(2).append(_g._question ? "てもらえますか" : "てください").with_kind('v') : r;
  }

  /** 窗帘该洗了, 头发也该剪了 */
  Text time_to(String t)
  {
    int i = t.indexOf('该');
    if (i < 1 || i + 3 > t.length() || !t.endsWith("了") || _g._question)
      return null;
    String zh = JapaneseGrammar.without_end(t.substring(0, i), "也");
    Text what = _messages.thing(zh);
    Text v = (what == null) ? null : JapaneseActions.done_to(t.substring(i + 1, t.length() - 1), zh);
    return (v == null) ? null : what.append(JapaneseActions.particle(v)).append("そろそろ")
      .append(JapaneseGrammar.conjugate(JapaneseActions.without_particle(v), 'n')).append("ないといけません").with_kind('v');
  }

  /** 蚊子好多, 车真多啊 */
  Text many(String t)
  {
    String end = end_of(t, "好多啊", "好多", "真多啊", "真多");
    String zh = cut(t, end);
    Text what = (end.length() == 0 || zh.equals("花") || zh.equals("话") || JapaneseGrammar.is_person(zh)) ? null : _g.noun(zh);
    return (what == null || what.asks) ? null : what.append("が").append(text("多[おお]いですね", 'd'));
  }

  /** 大概十分钟, 至少三天, 不到一个小时, 三十块左右 */
  Text about(String t)
  {
    String s = JapaneseGrammar.without_end(JapaneseGrammar.without_end(t, "吧"), "左右");
    boolean around = t.contains("左右");
    for (int i = 0; i < ABOUT.length; i += 2)
      for (String start : JapaneseGrammar.names(ABOUT[i]))
      {
        Text amount = (s.length() > start.length() && s.startsWith(start)) ? quantity(s.substring(start.length())) : null;
        if (amount == null)
          continue;
        String[] around_it = JapaneseGrammar.names(ABOUT[i + 1]);
        boolean takes = around_it[1].startsWith("かか") && "分間日月年週".indexOf(amount.writing.charAt(amount.writing.length() - 1)) == -1;
        return text(around_it[0], 'x').append(amount).append(around ? "くらい" : "").append(text(takes ? "です" : around_it[1], 'd'));
      }
    String start = start_of(s, "大概", "大约", "差不多");
    Text time = (start.length() == 0) ? null : JapaneseGrammar.beginning(s.substring(start.length()));
    if (time != null && time.writing.contains("前") && !time.asks)
      return text("だいたい", 'x').append(time.writing.endsWith("に") ? time.drop(1) : time).append("です").with_kind('d'); // 大概一年前
    if (time != null && JapaneseGrammar.is_clock(time) && !time.asks && time.writing.indexOf('時') != -1)
      return time.drop(1).append("ごろです").with_kind('d'); // 大概三点
    String takes = around ? start_of(s, "需要", "要", "得") : "";
    Text amount = around ? quantity(s.substring(takes.length())) : null;
    return (amount == null) ? null : amount.append("くらい").append(text(takes.length() > 0 ? "かかります" : "です", 'd'));
  }

  /** 中午吃的什么, 你买的啥 */
  Text what_was(String t)
  {
    String end = end_of(t, "的是什么", "的什么", "的是啥", "的啥");
    Text v = (end.length() == 0) ? null : in_table(DONE_WHAT, cut(t, end), 'x');
    return (v == null) ? null : text("何[なに]を", 'x').append(v).append("んです").with_kind('d').asking();
  }

  /** 十分钟, 三十块, 五个人, 两瓶. That's not 三点. */
  static Text quantity(String t)
  {
    Text r = JapaneseGrammar.amount(t);
    if (r == null)
      r = JapaneseActions.persons(t);
    if (r == null && (t.endsWith("块") || t.endsWith("块钱") || t.endsWith("元")))
      r = JapaneseActions.money(t);
    if (r == null && t.length() > 1 && !t.startsWith("一点"))
      r = some(t);
    return (r == null || r.asks) ? null : r;
  }

  /** 像妈妈, 长得像明星 */
  Text looks_like(String t)
  {
    String start = start_of(t, "长得很像", "长得像", "长得好像", "很像", "真像", "更像", "像");
    String zh = JapaneseGrammar.without_end(t.substring(start.length()), "啊");
    Text who = (start.length() == 0 || "这那".indexOf(zh.charAt(0)) != -1 || !(JapaneseGrammar.is_living(zh) || JapaneseGrammar.is_person(zh))) ? null : _g.noun(zh);
    return (who == null || who.asks) ? null : who.append("に").append(text(start.contains("更") ? "もっと" : start.contains("很") || start.contains("真") || start.contains("好") ? "よく" : "", 'x'))
      .append(text("似[に]ています", 'd'));
  }

  /** 两个, 三杯: how much of something, without saying what */
  static Text some(String t)
  {
    String zh = (t.length() > 0 && MEASURES.indexOf(t.charAt(0)) != -1) ? "一" + t : t;
    return in_table(SOME, zh, 'n');
  }

  /** 再炒个青菜, 再买一个, 再喝一杯 */
  Text once_more(String t)
  {
    String s = JapaneseGrammar.without_end(t, "吧");
    for (int i = Math.min(3, s.length() - 1); i > 1; i--)
    {
      String verb = s.substring(1, i);
      String rest = s.substring(i);
      String known = JapanesePlans.entry(DONE_AGAIN, verb);
      Text more = (known == null) ? null : some(rest);
      Text v = (more == null) ? null : JapaneseGrammar.verb_entry(known);
      if (v == null)
      {
        rest = (MEASURES.indexOf(rest.charAt(0)) != -1) ? "一" + rest : rest;
        Text[] count = (rest.length() < 3 || "一二两三四五".indexOf(rest.charAt(0)) == -1) ? null : _g.counted(rest, true);
        Text does = (count == null || count[1].asks) ? null : JapaneseGrammar.object_verb(verb, rest.substring(2));
        if (does == null || !does.writing.startsWith("を"))
          continue;
        v = count[0].append("を").append("もう").append(count[1]).append(JapaneseActions.without_particle(does));
      }
      else
        v = text("もう", 'x').append(more).append(v);
      return JapaneseGrammar.conjugate(v, 'm').append(t.endsWith("吧") ? "ましょう" : _g._question ? "ますか" : "ます").with_kind('v');
    }
    return null;
  }

  /** 吃药没, 洗澡没: 吃药了吗 */
  Text done_yet(String t, int said)
  {
    if (!t.endsWith("没") || t.length() < 3 || "有到说是还都也从了".indexOf(t.charAt(t.length() - 2)) != -1)
      return null;
    boolean question = _g._question;
    _g._question = true; // The same as with 了吗
    Text r = _g.sentence(cut(t, "没") + "了", said);
    _g._question = question;
    return (r == null || r.asks || !(r.writing.endsWith("ました") || r.writing.endsWith("ましたか"))) ? null
      : question || r.writing.endsWith("か") ? r : r.asking();
  }

  /** 喝不完, 作业写不完, 箱子搬不动 */
  Text unable(String t)
  {
    String s = JapaneseGrammar.without_end(t, "了");
    for (int i = 0; i < UNABLE.length; i += 2)
      for (String end : JapaneseGrammar.names(UNABLE[i]))
      {
        if (!s.endsWith(end))
          continue;
        String zh = cut(s, end);
        Text what = (zh.length() == 0) ? text("", 'x') : zh.equals("根本") ? text("全然[ぜんぜん]", 'x') : _messages.thing(zh);
        return (what == null) ? null : what.append(what.kind == 'x' ? "" : "が").append(text(UNABLE[i + 1], 'v'));
      }
    return null;
  }

  /** 还缺两个人, 缺一个, 差十块钱 */
  Text short_of(String t)
  {
    String start = start_of(t, "还缺", "还差", "还少", "就缺", "就差", "只差", "只缺", "缺", "差", "少了", "少");
    String zh = JapaneseGrammar.without_end(t.substring(start.length()), "了");
    if (start.length() == 0 || zh.length() < 2)
      return null;
    String left = start.length() > 1 && !start.equals("少了") ? "あと" : "";
    Text money = zh.endsWith("块") || zh.endsWith("块钱") || zh.endsWith("元") ? JapaneseActions.money(zh) : null;
    money = (money == null && zh.endsWith("钱")) ? JapaneseGrammar.amount(zh) : money;
    Text persons = JapaneseActions.persons(zh);
    Text how_many = (money != null) ? money : (persons != null) ? persons : zh.startsWith("一点") ? null : some(zh);
    if (how_many != null)
      return how_many.asks ? null : text(left, 'x').append(how_many).append(text("足[た]りません", 'v'));
    Text[] count = (zh.length() < 3) ? null : _g.counted(zh, true);
    return (count == null || count[1].asks) ? null
      : count[0].append("が").append(left).append(count[1]).append(text("足[た]りません", 'v'));
  }

  /** 多喝水少喝酒, 少说多做 */
  Text more_and_less(String t)
  {
    if (t.length() < 4 || "多少".indexOf(t.charAt(0)) == -1)
      return null;
    int i = t.indexOf(t.charAt(0) == '多' ? '少' : '多', 2);
    Text a = (i == -1 || i == t.length() - 1) ? null : _g.sentence(t.substring(0, i), 0);
    Text b = (a == null || a.asks || !a.writing.endsWith("ください")) ? null : _g.sentence(t.substring(i), 0);
    return (b == null || b.asks || !b.writing.endsWith("ください")) ? null : a.drop(4).append("、").append(b);
  }

  /** 饭谁做, 这事谁负责, 菜谁买的 */
  Text who_does(String t)
  {
    int i = t.indexOf('谁');
    if (i < 1 || i == t.length() - 1)
      return null;
    String zh = t.substring(0, i);
    boolean done = t.endsWith("的");
    String verb = JapaneseGrammar.without_end(t.substring(i + 1), "的");
    boolean here = zh.equals("这") || zh.equals("这个") || zh.equals("这事") || (zh.equals("这是") && done);
    Text what = here ? text("これ", 'n') : zh.equals("这活") || zh.equals("这活儿") ? text("この仕事[しごと]", 'n') : zh.equals("那是") && done ? text("それ", 'n') : _messages.thing(zh);
    String known = JapanesePlans.entry(WHO_DOES, verb);
    Text v = (what == null) ? null : (known != null) ? JapaneseGrammar.verb_entry(known)
      : here ? _g.verb(verb) : JapaneseActions.done_to(verb, zh);
    if (v == null || v.asks || !v.is(JapaneseGrammar.VERB_KINDS))
      return null;
    v = (v.writing.startsWith("を") || v.writing.startsWith("に")) ? JapaneseActions.without_particle(v) : v;
    v = text("は誰[だれ]が", 'x').append(v);
    return done ? what.append(JapaneseGrammar.conjugate(v, 'a')).append("んです").with_kind('d').asking()
      : what.append(JapaneseGrammar.conjugate(v, 'm')).append("ます").with_kind('v').asking();
  }

  /** 网购上瘾了, 打游戏上瘾了 */
  Text hooked(String t)
  {
    String end = end_of(t, "上瘾了", "上瘾");
    String zh = cut(t, end);
    Text what = (end.length() == 0) ? null : _messages.thing(zh);
    Text v = (end.length() == 0 || what != null) ? null : _g.verb(zh);
    if (v != null && !v.asks && v.is(JapaneseGrammar.VERB_KINDS))
      what = v.append("の");
    return (what == null) ? null : what.append(text("にはまっています", 'v'));
  }

  /** 卖家不理我, 她不理我了 */
  Text ignored(String t)
  {
    String s = JapaneseGrammar.without_start(JapaneseGrammar.without_end(t, "了"), "都");
    return s.equals("不理我") || s.equals("不理人") || s.equals("一直不理我")
      ? text(t.endsWith("了") ? "もう返事[へんじ]をしてくれません" : "返事[へんじ]をしてくれません", 'v') : null;
  }

  /** 关灯睡觉, 买票上车: one thing after the other. This is a verb. */
  Text one_after_another(String t)
  {
    for (int i = 2; i < 5 && i < t.length(); i++)
    {
      String zh = t.substring(0, i);
      if (!has(LATER, t.substring(i)) || "不没别了着过得的很太".indexOf(t.charAt(i - 1)) != -1
          || WITH_SOMEONE.indexOf(t.charAt(0)) != -1 || JapaneseGrammar.is_living(zh.substring(1)))
        continue;
      Text by = in_table(BY, zh, 'x');
      Text first = (by != null) ? by : zh.equals("开门") ? text("ドアを開[あ]ける", '1') : zh.equals("关门") ? text("ドアを閉[し]める", '1') : _g.verb(zh);
      if (first == null || (by == null && (first.asks || !first.is(JapaneseGrammar.VERB_KINDS)
              || (first.writing.indexOf('を') == -1 && first.writing.indexOf('に') == -1))))
        continue;
      Text then = _g.verb(t.substring(i));
      if (then != null && !then.asks && then.is(JapaneseGrammar.VERB_KINDS))
        return ((by != null) ? by : JapaneseGrammar.conjugate(first, 't')).append(then);
    }
    return null;
  }

  /** 带他走, 带孩子回家. This is a verb. */
  Text led(String t)
  {
    for (int i = 2; i < 6 && i < t.length() && t.charAt(0) == '带'; i++)
    {
      String where = JapanesePlans.entry(LED, t.substring(i));
      Text who = (where == null || !(JapaneseGrammar.is_living(t.substring(1, i)) || JapaneseGrammar.is_person(t.substring(1, i)))) ? null
        : _g.noun(t.substring(1, i));
      if (who != null && !who.asks)
        return who.append(JapaneseGrammar.verb_entry(where));
    }
    return null;
  }
}
