package juloo.keyboard2.pinyin;

import juloo.keyboard2.pinyin.JapaneseGrammar.Text;

/** Short patterns that many everyday messages have: 买瓶水回来, 别吃那么多,
    火锅吧, 脚好酸, 花了五百块, 一分钱都没有, 看什么看. [JapaneseGrammar] explains what
    [said] is. */
final class JapaneseDaily
{
  /** Ends of what one brings. */
  static final String[] BRING = {
    "买", "買[か]ってきて", "带|拿", "持[も]ってきて", "取|领", "取[と]ってきて", "借", "借[か]りてきて", "打包|捎|打|点", "買[か]ってきて", "接", "連[つ]れてきて",
  };
  static final String[] THINGS = {
    "吃的|点吃的|什么吃的", "食[た]べ物[もの]", "喝的", "飲[の]み物[もの]", "好吃的", "おいしい物[もの]", "水", "お水[みず]", "菜", "食材[しょくざい]", "花", "花[はな]",
    "孩子", "子供[こども]", "饭", "ご飯[はん]",
  };
  /** One can suggest what ends with these: 火锅吧. */
  static final String FOOD_ENDS = "锅面饭肉饼饺茶啡堡司串粥汤果鲜料餐卖堂影奶萨鱼虾鸡";
  /** After そんなに. */
  static final String[] SO_MUCH = {
    "快", "速[はや]く", "慢", "ゆっくり", "大声", "大[おお]きな声[こえ]で", "小声", "小[ちい]さな声[こえ]で", "多", "", "晚", "遅[おそ]く", "早", "早[はや]く", "急", "急[いそ]いで",
    "近", "近[ちか]くで", "远", "遠[とお]くに", "用力", "強[つよ]く", "长", "長[なが]く", "久", "長[なが]く", "凶", "きつく", "短", "短[みじか]く", "高", "高[たか]く", "低", "低[ひく]く", "大", "大[おお]きく", "小", "小[ちい]さく", "薄", "薄[うす]く", "厚", "厚[あつ]く", "细", "細[ほそ]く",
    "紧", "きつく", "松", "ゆるく", "浓", "濃[こ]く", "淡", "薄[うす]く", "深", "深[ふか]く", "浅", "浅[あさ]く", "亮", "明[あか]るく", "暗", "暗[くら]く", "客气", "遠慮[えんりょ]して", "重", "重[おも]く",
  };
  static final String[] DONE_SO_MUCH = {
    "说|讲", "話[はな]す5", "走", "歩[ある]く5", "吃", "食[た]べる1", "喝", "飲[の]む5", "睡", "寝[ね]る1", "跑", "走[はし]る5", "开", "運転[うんてん]するs", "开车", "運転[うんてん]するs",
    "来", "来[く]るk", "买", "買[か]う5", "玩", "遊[あそ]ぶ5", "看", "見[み]る1", "写", "書[か]く5", "想", "考[かんが]える1", "放", "入[い]れる1", "问", "聞[き]く5", "管", "口出[くちだ]しするs",
    "剪|切", "切[き]る5", "弄|搞", "するs", "调", "設定[せってい]するs", "染", "染[そ]める1", "站", "立[た]つ5", "坐", "座[すわ]る5", "等", "待[ま]つ5", "花", "お金[かね]を使[つか]う5", "加班", "残業[ざんぎょう]するs", "起", "起[お]きる1", "穿", "着[き]る1", "熬夜", "夜更[よふ]かしするs",
  };
  static final String[] BODY = {
    "脚|腿|脚底", "足[あし]", "腰", "腰[こし]", "胳膊|手臂", "腕[うで]", "肩膀|肩", "肩[かた]", "脖子", "首[くび]", "手", "手[て]", "眼睛|眼", "目[め]", "头", "頭[あたま]",
    "背|后背", "背中[せなか]", "皮肤", "肌[はだ]", "嗓子|喉咙", "喉[のど]", "鼻子", "鼻[はな]", "耳朵", "耳[みみ]", "嘴|嘴唇", "唇[くちびる]", "牙", "歯[は]", "胃", "胃[い]",
    "肚子", "お腹[なか]", "膝盖", "膝[ひざ]", "屁股", "お尻[しり]", "全身|浑身|身上|身体", "体[からだ]", "脸", "顔[かお]", "手指", "指[ゆび]", "头皮", "頭皮[とうひ]",
  };
  static final String[] ACHING = {
    "酸|酸疼|酸痛", "だるいです", "痒", "かゆいです", "麻", "しびれます", "冷|凉|冰", "冷[つめ]たいです", "干|干燥", "乾燥[かんそう]しています", "晕", "くらくらします",
    "僵|硬", "凝[こ]っています", "烫|热", "熱[あつ]いです", "肿", "腫[は]れています", "胀", "張[は]っています", "沉|重", "重[おも]いです", "累", "疲[つか]れています",
    "抽筋", "つりました", "发麻", "しびれています", "发抖|抖", "震[ふる]えています", "痛|疼", "痛[いた]いです", "塞|堵", "詰[つ]まっています",
  };
  /** 偏: a bit more than it should be. */
  static final String[] RATHER = {
    "大", "大[おお]きめ", "小", "小[ちい]さめ", "长", "長[なが]め", "短", "短[みじか]め", "贵", "高[たか]め", "便宜", "安[やす]め", "咸", "塩辛[しおから]め", "甜", "甘[あま]め",
    "辣", "辛[から]め", "淡", "薄[うす]め", "高", "高[たか]め", "低", "低[ひく]め", "早", "早[はや]め", "晚", "遅[おそ]め", "多", "多[おお]め", "少", "少[すく]なめ", "重", "重[おも]め",
    "轻", "軽[かる]め", "硬", "硬[かた]め", "软", "柔[やわ]らかめ", "紧", "きつめ", "松|宽松", "ゆるめ", "慢", "遅[おそ]め", "快", "速[はや]め", "瘦", "細[ほそ]め", "油", "油[あぶら]っこめ",
  };
  /** 看什么看 */
  static final String[] WHY_SO = {
    "笑", "笑[わら]って", "哭", "泣[な]いて", "看", "見[み]て", "叫|吵|闹", "騒[さわ]いで", "急", "焦[あせ]って", "怕", "怖[こわ]がって", "气", "怒[おこ]って", "跑", "逃[に]げて",
    "躲", "隠[かく]れて", "说", "言[い]って", "玩", "遊[あそ]んで", "想", "考[かんが]えて", "慌", "慌[あわ]てて", "装", "とぼけて",
  };
  /** 一分钱都没有. What there isn't and what one didn't even do. */
  static final String[] NOT_ONE = {
    "一个人", "誰[だれ]も", "一分钱|一毛钱|一块钱", "お金[かね]が全然[ぜんぜん]", "一句话|一句|一个字", "一言[ひとこと]も", "一口|一口饭", "一口[ひとくち]も", "一次|一遍|一回", "一度[いちど]も",
    "一眼", "一目[ひとめ]も", "一个|一样", "一[ひと]つも", "一天", "一日[いちにち]も", "一张", "一枚[いちまい]も", "一杯|一瓶", "一杯[いっぱい]も", "一点儿|一点", "全然[ぜんぜん]", "一分钟", "一分[いっぷん]も",
  };
  static final String[] FALLING = {
    "大雨|暴雨|雨好大", "大雨[おおあめ]", "小雨|毛毛雨", "小雨[こさめ]", "大雪|暴雪", "大雪[おおゆき]", "小雪", "小雪[こゆき]", "冰雹", "雹[ひょう]", "雷阵雨|雷雨", "雷雨[らいう]",
  };
  static final String[] PAID = { "转你|转给你|给你转|我转你|我转给你|我给你转|微信转你|微信转给你", "送金[そうきん]し" };
  /** Why one can't do anything else: 累得不想动. */
  static final String[] SO_THAT = {
    "累", "疲[つか]れて", "困", "眠[ねむ]くて", "饿", "お腹[なか]が空[す]いて", "气", "腹[はら]が立[た]って", "忙", "忙[いそが]しくて", "热", "暑[あつ]くて", "冷", "寒[さむ]くて", "疼|痛", "痛[いた]くて",
    "难受", "つらくて", "开心|高兴", "嬉[うれ]しくて", "激动", "興奮[こうふん]して", "紧张", "緊張[きんちょう]して", "吓", "怖[こわ]くて", "烦", "イライラして", "辣", "辛[から]くて", "撑", "お腹[なか]がいっぱいで",
    "感动", "感動[かんどう]して", "无聊", "退屈[たいくつ]で", "伤心|难过", "悲[かな]しくて", "尴尬", "気[き]まずくて", "后悔", "後悔[こうかい]して",
  };
  static final String EXTREME = " 不行 不行了 不得了 要命 要死 厉害 很厉害 受不了 够呛 慌 ";
  static final String[] SO_FAR = {
    "睡不着|睡不着觉", "眠[ねむ]れません", "说不出话|说不出话来", "言葉[ことば]が出[で]ません", "哭了|哭出来了", "泣[な]いてしまいました", "想哭|好想哭", "泣[な]きたいです",
    "吃不下饭|吃不下", "食[た]べられません", "走不动|走不动了", "歩[ある]けません", "没时间吃饭", "ご飯[はん]を食[た]べる時間[じかん]もありません", "站不起来", "立[た]ち上[あ]がれません",
    "动不了", "動[うご]けません", "没空", "時間[じかん]がありません", "睡着了", "寝[ね]てしまいました",
  };
  /** What is spoken to with すみません when one orders something. */
  static final String[] WAITERS = { "服务员", "老板", "师傅", "老板娘", "司机", "司机师傅", "美女", "帅哥" };
  static final String ORDERS = "加来点买结给停开拿再打换去到靠前在掉帮快";
  /** When something comes out. */
  static final String WHEN_OUT = " 什么时候出 什么时候出来 什么时候下来 啥时候出 几号出 几号出来 哪天出 什么时候公布 什么时候发布 什么时候上映 什么时候能出 什么时候能出来 什么时候能下来 ";

  final JapaneseGrammar _g;
  final JapaneseMessages _messages;
  final JapaneseActions _actions;

  JapaneseDaily(JapaneseGrammar g, JapaneseMessages m, JapaneseActions a)
  {
    _g = g;
    _messages = m;
    _actions = a;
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
    Text r = aching(t);
    if (r == null && said == 0)
      r = order(t);
    if (r == null && t.endsWith("吧"))
      r = suggested(t);
    if (r == null)
      r = careful(t);
    return (r == null && t.startsWith("下")) ? falling(t) : r;
  }

  /** What nothing else matches. */
  Text find(String t, int said)
  {
    boolean other = JapaneseActions.is_other(said);
    Text r = not_so(t);
    if (r == null && !other)
      r = bring(t, said);
    if (r == null)
      r = more_of(t);
    if (r == null)
      r = paid(t, said);
    if (r == null)
      r = casually(t, said);
    if (r == null)
      r = only(t);
    if (r == null)
      r = not_one(t);
    if (r == null)
      r = so_that(t);
    if (r == null)
      r = why_so(t);
    if (r == null)
      r = still_best(t);
    if (r == null)
      r = missed(t);
    if (r == null)
      r = too_much(t);
    if (r == null)
      r = caught(t);
    if (r == null && said == 0)
      r = about_a_thing(t);
    return r;
  }

  Text about_a_thing(String t)
  {
    Text r = rather(t);
    if (r == null)
      r = wanted(t);
    if (r == null)
      r = when_out(t);
    if (r == null)
      r = one_or_other(t);
    if (r == null)
      r = cost_of_doing(t);
    return (r == null) ? cannot_get(t) : r;
  }

  /** 脚好酸, 眼睛有点痒, 头晕 */
  Text aching(String t)
  {
    String how = end_of(t, "死了", "得要命", "得不行", "了");
    String s = cut(t, how);
    for (int i = Math.min(3, s.length() - 1); i > 0; i--)
    {
      Text body = in_table(BODY, s.substring(0, i), 'd');
      if (body == null)
        continue;
      String rest = s.substring(i);
      String very = start_of(rest, "好", "很", "有点", "有些", "太", "真", "非常", "特别", "还", "还有点", "一直", "都");
      Text a = in_table(ACHING, rest.substring(very.length()), 'd');
      if (a == null || (very.length() == 0 && (how.length() == 0 || how.equals("了"))))
        continue;
      return body.append("が").append(text(very.startsWith("有") ? "ちょっと" : very.equals("还有点") ? "まだちょっと" : very.startsWith("还") ? "まだ"
            : very.equals("一直") ? "ずっと" : very.length() == 0 || "很太真非特".indexOf(very.charAt(0)) != -1 ? "とても" : "", 'x')).append(a);
    }
    return null;
  }

  /** 服务员加水, 老板来两碗面, 师傅前面停 */
  Text order(String t)
  {
    String who = start_of(t, WAITERS);
    String s = t.substring(who.length());
    if (who.length() == 0 || s.length() < 2 || ORDERS.indexOf(s.charAt(0)) == -1 || s.endsWith("了"))
      return null;
    Text known = _g.lookup(s);
    Text r = JapaneseGrammar.is_line(known) ? known : _g.sentence(s, 0);
    if (r == null || r.asks)
      return null;
    if (!r.writing.endsWith("ください") && !r.writing.endsWith("お願いします"))
    {
      if (!r.writing.endsWith("ます"))
        return null;
      r = JapaneseReports.request(r);
    }
    return (r == null) ? null : text("すみません、", 'x').append(r).with_kind('v');
  }

  /** What someone only does. */
  static final String[] ONLY_DOING = {
    "担心|有点担心|担心你", "心配[しんぱい]しているだけです", "散步", "散歩[さんぽ]しているだけです", "聊天|聊聊天|聊聊|随便聊聊", "おしゃべりしているだけです", "好奇|有点好奇", "気[き]になっただけです",
    "看看|随便看看|看一看|看一下", "見[み]ているだけです", "问问|问一下|随便问问|问一问", "聞[き]いてみただけです", "路过", "通[とお]りかかっただけです", "试试|试一下|试一试", "試[ため]しているだけです",
    "休息|休息一下", "休[やす]んでいるだけです", "练习", "練習[れんしゅう]しているだけです", "说说|说说而已", "言[い]ってみただけです", "猜的|猜测", "ただの推測[すいそく]です", "开端|开始|个开始", "始[はじ]まりに過[す]ぎません",
    "时间问题|时间的问题", "時間[じかん]の問題[もんだい]です", "小菜一碟", "朝飯前[あさめしまえ]です",
  };

  /** 只是个玩笑, 只是朋友而已, 不过是巧合 */
  Text only(String t)
  {
    String start = start_of(t, "只是一个", "只是个", "只是", "只不过是个", "只不过是", "不过是个", "不过是");
    String zh = JapaneseGrammar.without_end(JapaneseGrammar.without_end(t.substring(start.length()), "而已"), "罢了");
    Text doing = (start.length() == 0) ? null : in_table(ONLY_DOING, zh, 'd');
    if (doing != null)
      return doing;
    Text when = (start.length() == 0) ? null : JapaneseGrammar.beginning(zh);
    if (when != null)
      return when.kind != 't' || when.asks ? null : when.append("だけです").with_kind('d'); // 只是现在
    Text what = (start.length() == 0) ? null : _g.noun(zh);
    if (what == null || what.asks)
      return null;
    if ("我你您他她".indexOf(zh.charAt(0)) != -1 && zh.indexOf('的') == -1)
      return what.append("だけです").with_kind('d');
    return zh.indexOf('的') != -1 ? what.append(text("に過[す]ぎません", 'v')) : text("ただの", 'x').append(what).append("です").with_kind('d');
  }

  /** 小心车, 小心骗子 */
  Text careful(String t)
  {
    String start = start_of(t, "小心", "当心");
    String zh = JapaneseGrammar.without_start(JapaneseGrammar.without_end(JapaneseGrammar.without_end(t.substring(start.length()), "啊"), "哦"), "你的");
    Text what = (start.length() == 0) ? null : _g.noun(zh);
    return (what == null || what.asks) ? null : what.append(text("に気[き]をつけてください", 'v'));
  }

  /** 随便做点, 晚饭随便吃点, 随便选一个 */
  Text casually(String t, int said)
  {
    int i = t.indexOf("随便");
    String s = (i == -1) ? "" : t.substring(i + 2);
    String end = end_of(s, "点儿吧", "点吧", "点儿", "点", "一个吧", "一个", "个", "点什么");
    String meal = t.substring(0, Math.max(0, i));
    if (end.length() == 0 || (i > 0 && !has(JapaneseRequests.MEALS, meal)))
      return null;
    String verb = cut(s, end);
    Text v = (i > 0) ? JapaneseGrammar.object_verb(verb, meal) : verb.equals("做") ? text("作[つく]る", '5') : _g.verb(verb);
    if (v == null || v.asks || !v.is(JapaneseGrammar.VERB_KINDS))
      return null;
    v = (i > 0 && v.writing.startsWith("を")) ? JapaneseActions.without_particle(v) : v;
    Text r = (i > 0) ? _g.noun(meal).append("は") : text("", 'x');
    r = r.append(text("適当[てきとう]に", 'x')).append(text(end.contains("个") ? "一[ひと]つ" : "", 'x'));
    return end.endsWith("吧") ? r.append(JapaneseGrammar.conjugate(v, 'm')).append("ましょう").with_kind('v')
      : end.contains("个") && !JapaneseActions.is_about_me(said) ? r.append(JapaneseRequests.please(v))
      : r.append(JapaneseGrammar.conjugate(v, 'm')).append("ます").with_kind('v');
  }

  /** 那就这个吧, 还是明天吧, 火锅吧 */
  Text suggested(String t)
  {
    String s = cut(t, "吧");
    String start = start_of(s, "那我们就", "那就", "那还是", "那", "就", "还是", "要不就");
    s = s.substring(start.length());
    Text when = JapaneseGrammar.beginning(s);
    Text known = _g.lookup(s);
    if (known != null && known.is("zs") && when == null)
      return null; // 那就出发吧
    Text what = (when != null) ? null : s.equals("这个") ? text("これ", 'n') : s.equals("那个") ? text("それ", 'n') : _messages.thing(s);
    boolean food = s.length() > 1 && FOOD_ENDS.indexOf(s.charAt(s.length() - 1)) != -1;
    if ((when == null || when.kind != 't' || when.asks || start.length() == 0) && (what == null || (start.length() == 0 && !food)))
      return null;
    return text(start.contains("还是") ? "やっぱり" : start.startsWith("那") ? "じゃあ、" : "", 'x').append(what == null ? when : what)
      .append("にしましょう").with_kind('v');
  }

  /** 下大雨了, 下小雪呢 */
  Text falling(String t)
  {
    String end = end_of(t, "了", "呢", "着呢");
    Text what = (end.length() == 0) ? null : in_table(FALLING, cut(t, end).substring(1), 'n');
    return (what == null) ? null : what.append("が").append(text("降[ふ]っています", 'v'));
  }

  /** 别吃那么多, 别开那么快, 别喝那么多酒, 别剪太短 */
  Text not_so(String t)
  {
    String start = start_of(t, "别", "不要", "你别", "不用", "没必要");
    String s = t.substring(start.length());
    boolean too = s.indexOf('太') != -1;
    int i = too ? s.indexOf('太') : Math.max(s.indexOf("那么"), s.indexOf("这么"));
    if (start.length() == 0 || i < 1 || i > 3)
      return null;
    String verb = JapaneseGrammar.without_end(s.substring(0, i), "得");
    Text v = in_table_verb(DONE_SO_MUCH, verb);
    String how = JapaneseGrammar.without_end(s.substring(i + (too ? 1 : 2)), "了");
    if (too && how.startsWith("多"))
      return not_too_much(verb, how.substring(1));
    for (int n = Math.min(2, how.length()); n > 0; n--)
    {
      Text so = in_table(SO_MUCH, how.substring(0, n), 'x');
      String zh = how.substring(n);
      if (so == null || (v == null && zh.length() == 0))
        continue;
      Text object = (zh.length() == 0) ? null : JapaneseGrammar.object_verb(verb, zh);
      Text what = (object == null) ? null : _messages.thing(zh);
      if (zh.length() > 0 && what == null)
        continue;
      if (verb.startsWith("开") && how.equals("快"))
        return text("そんなにスピードを出[だ]さないでください", 'v');
      Text does = text(too ? "あまり" : "そんなに", 'x').append(so).append(what == null ? v : what.append(object));
      return JapaneseGrammar.conjugate(does, 'n').append(start.equals("不用") || start.equals("没必要") ? "なくてもいいです" : "ないでください").with_kind('v');
    }
    return null;
  }

  /** 别吃太多, 别放太多盐 */
  Text not_too_much(String verb, String zh)
  {
    Text r = (zh.length() == 0) ? in_table(JapaneseActions.TOO_MUCH, verb, 'v') : null;
    if (r != null)
      return r.drop(2).append("ないでください").with_kind('v');
    Text what = (zh.length() == 0) ? null : _messages.thing(zh);
    Text v = (what == null) ? null : JapaneseGrammar.object_verb(verb, zh);
    return (v == null) ? null : what.append(JapaneseGrammar.conjugate(v, 'm')).append("すぎないでください").with_kind('v');
  }

  static Text in_table_verb(String[] table, String word)
  {
    String known = JapanesePlans.entry(table, word);
    return (known == null) ? null : JapaneseGrammar.verb_entry(known);
  }

  /** 买瓶水回来, 带点吃的过来, 拿双筷子来, 接孩子回来 */
  Text bring(String t, int said)
  {
    String start = start_of(t, "记得", "顺便", "帮我", "给我", "去");
    String s = JapaneseGrammar.without_end(t.substring(start.length()), "吧");
    String back = end_of(s, "回来", "过来", "来");
    if (back.length() == 0 || s.length() < back.length() + 2)
      return null;
    s = cut(s, back);
    for (int n = Math.min(2, s.length() - 1); n > 0; n--)
    {
      Text v = in_table(BRING, s.substring(0, n), 'x');
      String zh = s.substring(n);
      zh = zh.length() > 1 && "点个些瓶双杯碗份本包盒把张块条只袋".indexOf(zh.charAt(0)) != -1 && in_table(THINGS, zh, 'n') == null
        ? zh.substring(1) : _g.strip_quantity(zh);
      Text what = in_table(THINGS, zh, 'n');
      boolean person = JapaneseGrammar.is_living(zh) || JapaneseGrammar.is_person(zh);
      if (what == null && v != null && !zh.startsWith("了"))
        what = person ? _g.noun(zh) : _messages.thing(zh);
      if (v == null || what == null || what.asks || (person != s.startsWith("接") && !zh.equals("孩子")))
        continue;
      if (zh.equals("孩子") && !s.startsWith("接") && !s.startsWith("带"))
        continue;
      if (person && s.startsWith("带"))
        v = text("連[つ]れてきて", 'x');
      Text r = text(start.equals("记得") ? "忘[わす]れずに" : start.equals("顺便") ? "ついでに" : "", 'x').append(what).append("を").append(v);
      boolean mine = (said & JapaneseGrammar.NOT_YOU) != 0;
      return mine ? r.drop(1).append("ます").with_kind('v') : r.append(_g._question ? "もらえますか" : "ください").with_kind('v');
    }
    return null;
  }

  /** 再来两瓶啤酒, 再来一份, 来两碗米饭 */
  Text more_of(String t)
  {
    String start = start_of(t, "再给我来", "再给我", "再来", "再要", "再加", "再点", "再上", "再拿", "给我来", "给来", "来", "先来");
    String s = JapaneseGrammar.without_end(t.substring(start.length()), "吧");
    if (start.length() == 0 || s.length() < 2)
      return null;
    boolean more = start.startsWith("再");
    Text[] count = _g.counted(s, true);
    if (count != null && !count[1].asks)
      return count[0].append("を").append(more ? "もう" : "").append(count[1]).append(text("お願[ねが]いします", 'v'));
    Text each = in_table(new String[]{ "一份|一个|一块|一盘", "一[ひと]つ", "一张", "一枚[いちまい]", "一杯|一碗", "一杯[いっぱい]", "一瓶|一根", "一本[いっぽん]", "两份|两个", "二[ふた]つ",
        "两杯|两碗", "二杯[にはい]", "两瓶", "二本[にほん]", "两张", "二枚[にまい]" }, s, 'n');
    return (each == null) ? null : text(more ? "もう" : "", 'x').append(each).append(text("お願[ねが]いします", 'v'));
  }

  /** 转你一百, 花了五百块 */
  Text paid(String t, int said)
  {
    String start = start_of(t, "花了", "一共花了", "才花了", "总共花了");
    Text money = (start.length() == 0) ? null : JapaneseGrammar.amount(t.substring(start.length()));
    money = (money == null && start.length() > 0) ? JapaneseActions.money(t.substring(start.length())) : money;
    if (money != null && !money.asks && "元円ル".indexOf(money.writing.charAt(money.writing.length() - 1)) != -1)
      return text(start.contains("才") ? "たった" : start.contains("共") ? "全部[ぜんぶ]で" : "", 'x').append(money)
        .append(text(JapaneseActions.is_about_me(said) ? "使[つか]いました" : "かかりました", 'v'));
    if (money != null)
      return null;
    for (String s : JapaneseGrammar.names(PAID[0]))
    {
      String zh = t.startsWith(s) ? t.substring(s.length()) : "";
      boolean done = zh.startsWith("了");
      money = JapaneseActions.money(JapaneseGrammar.without_start(zh, "了"));
      if (money != null)
        return money.append(text(PAID[1], 'x')).append(done ? "ました" : "ます").with_kind('v');
    }
    return null;
  }

  /** 一分钱都没有, 一句话都没说, 一个朋友都没有 */
  Text not_one(String t)
  {
    int i = t.indexOf("都没");
    i = (i == -1) ? t.indexOf("也没") : i;
    if (i < 2 || t.charAt(0) != '一')
      return null;
    String zh = t.substring(0, i);
    String s = JapaneseGrammar.without_end(t.substring(i + 2), "了");
    Text none = in_table(NOT_ONE, zh, 'x');
    boolean person = zh.equals("一个人");
    if (s.equals("有") || s.length() == 0)
    {
      if (none == null)
      {
        Text what = (zh.length() < 3) ? null : _g.noun(zh.substring(2));
        person = zh.length() > 2 && JapaneseGrammar.is_living(zh.substring(2));
        none = (what == null || what.asks) ? null : what.append("が").append(text(person ? "一人[ひとり]も" : "一[ひと]つも", 'x'));
      }
      return (none == null) ? null : none.append(person ? "いません" : "ありません").with_kind('v');
    }
    Text v = (none == null) ? null : in_table_verb(DONE_SO_MUCH, s);
    v = (v == null && none != null) ? _g.verb(s) : v;
    if (v == null || v.asks)
      return null;
    v = (zh.contains("话") || zh.contains("句") || zh.contains("字")) && s.equals("说") ? text("言[い]う", '5') : v;
    return none.append(JapaneseGrammar.conjugate(v, 'm')).append("ませんでした").with_kind('v');
  }

  /** 累得不想动, 困得不行, 热得睡不着 */
  Text so_that(String t)
  {
    int i = t.indexOf('得');
    Text why = (i < 1 || i > 2 || i == t.length() - 1) ? null : in_table(SO_THAT, t.substring(0, i), 'x');
    if (why == null)
      return null;
    String s = t.substring(i + 1);
    if (has(EXTREME, s))
      return why.append("たまりません").with_kind('v');
    Text so = in_table(SO_FAR, s, 'v');
    if (so == null && s.startsWith("不想"))
    {
      Text v = s.equals("不想动") ? text("動[うご]く", '5') : s.equals("不想说话") ? text("話[はな]す", '5') : _g.verb(s.substring(2));
      so = (v == null || v.asks) ? null : JapaneseGrammar.conjugate(v, 'm').append("たくないです").with_kind('d');
    }
    return (so == null) ? null : why.append(so);
  }

  /** 看什么看, 急什么急 */
  Text why_so(String t)
  {
    if (t.length() != 4 || !t.startsWith("什么", 1) || t.charAt(0) != t.charAt(3))
      return null;
    Text v = in_table(WHY_SO, t.substring(0, 1), 'x');
    return (v == null) ? null : text("何[なに]を", 'x').append(v).append("いるんですか").with_kind('d');
  }

  /** 还是家里舒服, 还是日本好 */
  Text still_best(String t)
  {
    String start = start_of(t, "果然还是", "还是", "果然");
    String s = JapaneseGrammar.without_end(t.substring(start.length()), "啊");
    for (int i = s.length() - 1; i > 0 && start.length() > 0; i--)
    {
      Text what = _g.noun(s.substring(0, i));
      String how = s.substring(i);
      Text a = how.equals("好") || how.equals("最好") ? text(how.equals("好") ? "いい" : "一番[いちばん]いい", 'i') : _g.adjective(how);
      if (what != null && !what.asks && a != null && !a.asks)
        return text("やっぱり", 'x').append(what).append("が").append(a).append("です").with_kind('d');
    }
    return null;
  }

  /** 怀念小时候, 好想念妈妈 */
  Text missed(String t)
  {
    String start = start_of(t, "好怀念", "很怀念", "真怀念", "有点怀念", "怀念", "好想念", "很想念", "想念");
    String zh = t.substring(start.length());
    Text what = (start.length() == 0) ? null : zh.equals("小时候") ? text("子供[こども]の頃[ころ]", 'n') : _g.noun(zh);
    if (what == null || what.asks)
      return null;
    return JapaneseGrammar.is_living(zh) || JapaneseGrammar.is_person(zh) ? what.append("に").append(text("会[あ]いたいです", 'd'))
      : what.append("が").append(text("懐[なつ]かしいです", 'd'));
  }

  /** 吃太多了, 买多了 */
  Text too_much(String t)
  {
    String end = end_of(t, "太多了", "得太多了", "多了", "太多");
    Text r = (end.length() == 0) ? null : in_table(JapaneseActions.TOO_MUCH, cut(t, end), 'v');
    return (r == null) ? null : r.drop(2).append("ました").with_kind('v');
  }

  /** 摸鱼被发现了, 逃课被抓了, 迟到被骂了 */
  Text caught(String t)
  {
    int i = t.indexOf('被');
    if (i < 2 || !t.endsWith("了"))
      return null;
    String s = t.substring(i + 1, t.length() - 1);
    String how = end_of("人" + s, "发现", "抓住", "抓到", "看到", "看见", "逮到", "抓", "骂", "批评", "说");
    String by = cut(s, how);
    Text v = _g.verb(t.substring(0, i));
    Text who = (by.length() == 0) ? text("", 'x') : _g.noun(by);
    if (how.length() == 0 || v == null || v.asks || who == null || who.asks || !v.is(JapaneseGrammar.VERB_KINDS)
        || (by.length() > 0 && !JapaneseGrammar.is_living(by)))
      return null;
    who = (by.length() == 0) ? who : who.append("に");
    boolean scolded = "骂批说".indexOf(how.charAt(0)) != -1;
    return scolded ? JapaneseGrammar.conjugate(v, 't').append("、").append(who).append(text("叱[しか]られました", 'v'))
      : v.append("のが").append(who).append("ばれました").with_kind('v');
  }

  /** 尺寸偏大, 味道偏咸 */
  Text rather(String t)
  {
    int i = t.indexOf('偏');
    Text what = (i < 1 || i == t.length() - 1) ? null : _messages.thing(t.substring(0, i));
    Text how = (what == null) ? null : in_table(RATHER, JapaneseGrammar.without_end(t.substring(i + 1), "了"), 'd');
    return (how == null) ? null : what.append("は").append(how).append("です");
  }

  /** 可乐要不要, 照片要几张 */
  Text wanted(String t)
  {
    String end = end_of(t, "要不要来一点", "要不要", "还要不要");
    Text what = (end.length() == 0) ? null : _messages.thing(cut(t, end));
    if (what != null)
      return what.append("はいります").with_kind('v').asking();
    for (String s : new String[]{ "需要几", "要几", "要多少" })
    {
      int i = t.indexOf(s);
      what = (i < 1) ? null : _messages.thing(t.substring(0, i));
      Text many = (what == null) ? null : in_table(new String[]{ "张", "何枚[なんまい]", "个", "いくつ", "本", "何冊[なんさつ]", "份", "何部[なんぶ]", "瓶", "何本[なんぼん]",
          "杯", "何杯[なんばい]", "件", "何着[なんちゃく]", "双", "何足[なんそく]", "次", "何回[なんかい]", "天", "何日[なんにち]", "", "どのくらい" }, t.substring(i + s.length()), 'd');
      if (many != null)
        return what.append("は").append(many).append(text("必要[ひつよう]です", 'd')).asking();
    }
    return null;
  }

  /** 结果什么时候出, 什么时候出成绩 */
  Text when_out(String t)
  {
    String start = start_of(t, "什么时候出", "啥时候出", "几号出", "什么时候公布");
    String zh = t.substring(start.length());
    for (int i = Math.min(5, t.length() - 3); i > 1 && start.length() == 0; i--)
      if (has(WHEN_OUT, t.substring(i)))
      {
        zh = t.substring(0, i);
        start = t.substring(i);
      }
    Text what = (start.length() == 0 || zh.startsWith("来") || zh.startsWith("发")) ? null : _messages.thing(zh);
    return (what == null) ? null : what.append("は").append(text(start.contains("几号") ? "何日[なんにち]に" : "いつ", 'x'))
      .append(text(start.contains("映") ? "公開[こうかい]されます" : start.contains("布") ? "発表[はっぴょう]されます" : "出[で]ます", 'v')).asking();
  }

  /** 周六不行周日可以 */
  Text one_or_other(String t)
  {
    int i = t.indexOf("不行");
    String end = end_of(t, "可以", "没问题", "有空", "行");
    if (i < 1 || end.length() == 0 || i + 2 >= t.length() - end.length())
      return null;
    Text a = _messages.day(t.substring(0, i));
    Text b = _messages.day(t.substring(i + 2, t.length() - end.length()));
    return (a == null || b == null || a.asks || b.asks) ? null : a.append(text("はだめですが、", 'x')).append(b)
      .append(text("は大丈夫[だいじょうぶ]です", 'd'));
  }

  /** 去机场多少钱, 洗一次多少钱 */
  Text cost_of_doing(String t)
  {
    String end = end_of(t, "大概要多少钱", "需要多少钱", "要多少钱", "大概多少钱", "多少钱", "得多少钱");
    String zh = cut(t, end);
    Text v = (end.length() == 0 || zh.length() < 2) ? null : _g.verb(zh);
    return (v == null || v.asks || !v.is(JapaneseGrammar.VERB_KINDS)) ? null
      : v.append("のにいくらかかります").with_kind('v').asking();
  }

  static final String[] CANNOT = {
    "买不到|买不上", "が買[か]えません", "抢不到|订不到|约不到|拿不到|抢不上", "が取[と]れません", "找不到", "が見[み]つかりません", "连不上|连不了", "につながりません", "打不开", "が開[ひら]けません",
    "进不去|进不了", "に入[はい]れません", "登不上|登录不上|登录不了|登不上去", "にログインできません", "够不着|够不到", "に手[て]が届[とど]きません", "听不清", "がよく聞[き]こえません",
    "看不清", "がよく見[み]えません", "下载不了|下不了", "をダウンロードできません", "收不到", "が届[とど]きません", "发不出去|发不出|发不了", "を送[おく]れません", "修不好", "が直[なお]りません",
    "洗不掉|擦不掉", "が落[お]ちません", "借不到", "が借[か]りられません", "停不了", "が止[と]まりません",
  };

  /** 演唱会票抢不到, 买不到票, 订不到酒店, 连不上蓝牙 */
  Text cannot_get(String t)
  {
    String s = JapaneseGrammar.without_end(t, "了");
    for (int i = 0; i < CANNOT.length; i += 2)
      for (String can : JapaneseGrammar.names(CANNOT[i]))
      {
        String zh = s.startsWith(can) ? s.substring(can.length()) : s.endsWith(can) ? cut(s, can) : "";
        Text what = (zh.length() == 0) ? null : _messages.thing(zh);
        if (what != null)
          return what.append(text(can.startsWith("买") && zh.endsWith("票") ? "が取[と]れません" : CANNOT[i + 1], 'v'));
      }
    return null;
  }
}
