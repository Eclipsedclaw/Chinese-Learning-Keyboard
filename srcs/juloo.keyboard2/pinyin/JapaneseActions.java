package juloo.keyboard2.pinyin;

import juloo.keyboard2.pinyin.JapaneseGrammar.Text;

/** What is done with a thing and how: 垃圾记得扔, 查一下地图, 买错票了, 借我看看笔记,
    你唱得真好, 会走路了吗, 会议两个小时. [JapaneseGrammar] explains what [said] is. */
final class JapaneseActions
{
  /** Someone who is good at something, and what it is about. */
  static final String[] WELL = {
    "唱|唱歌", "歌[うた]", "跳|跳舞", "ダンス", "画|画画", "絵[え]", "弹琴|弹钢琴", "ピアノ", "弹|弹吉他", "演奏[えんそう]", "写|写字", "字[じ]",
    "打球|打|踢球|踢", "プレー", "做饭|做菜", "料理[りょうり]", "游|游泳", "泳[およ]ぎ", "滑|滑雪", "スキー", "化妆|化", "メイク",
  };
  /** The same about what came out of it. */
  static final String[] MADE_WELL = {
    "拍", "よく撮[と]れています", "做|弄|搞", "よくできています", "考", "うまくいきました", "睡", "よく眠[ねむ]れました", "修", "きれいに直[なお]っています",
    "过", "元気[げんき]にしています", "选|挑", "いい選択[せんたく]です", "说|讲", "いいことを言[い]います", "学|学习", "よく勉強[べんきょう]しています",
  };
  static final String[] MADE_BADLY = {
    "拍", "うまく撮[と]れていません", "做|弄|搞", "うまくできていません", "考", "あまりできませんでした", "睡", "よく眠[ねむ]れませんでした", "过", "あまり元気[げんき]ではありません",
  };
  static final String GOOD = " 好 很好 真好 太好了 好好 不错 真不错 很不错 很棒 真棒 太棒了 挺好 挺好的 特别好 非常好 好听 真好听 很好听 好看 真好看 很好看 漂亮 真漂亮 很漂亮 ";
  static final String BAD = " 不好 不太好 很差 真差 太差 太差了 不行 不怎么样 一般 很一般 不怎么好 ";
  static final String HAPPY = " 开心 很开心 真开心 好开心 太开心了 特别开心 非常开心 愉快 很愉快 高兴 很高兴 尽兴 很尽兴 ";
  /** How fast or how early something is done. */
  static final String[] DOING = {
    "跑", "走[はし]るの", "走", "歩[ある]くの", "吃", "食[た]べるの", "喝", "飲[の]むの", "说|讲", "話[はな]すの", "写", "書[か]くの", "起|起床", "起[お]きるの",
    "睡|睡觉", "寝[ね]るの", "来", "来[く]るの", "学", "覚[おぼ]えるの", "做", "やるの", "回|回复", "返信[へんしん]", "打字", "文字[もじ]を打[う]つの", "读|看", "読[よ]むの",
    "开|开车", "運転[うんてん]", "游|游泳", "泳[およ]ぐの", "到", "着[つ]くの", "下班", "仕事[しごと]が終[お]わるの", "上班", "出勤[しゅっきん]",
    "回家|回来", "帰[かえ]るの", "出门", "出[で]かけるの",
  };
  static final String[] SPEED = { "快", "速[はや]い", "慢", "遅[おそ]い", "早", "早[はや]い", "晚", "遅[おそ]い" };
  static final String[] TOO_MUCH = {
    "吃", "食[た]べ過[す]ぎです", "喝", "飲[の]み過[す]ぎです", "说", "話[はな]し過[す]ぎです", "睡", "寝過[ねす]ぎです", "穿", "厚着[あつぎ]し過[す]ぎです", "买", "買[か]い過[す]ぎです",
    "花", "お金[かね]を使[つか]い過[す]ぎです", "想", "考[かんが]え過[す]ぎです", "玩", "遊[あそ]び過[す]ぎです", "放", "入[い]れ過[す]ぎです", "点", "頼[たの]み過[す]ぎです",
  };
  static final String[] TOO_LITTLE = {
    "吃", "食[た]べる量[りょう]が少[すく]ないです", "睡", "睡眠[すいみん]が足[た]りません", "穿", "薄着[うすぎ]し過[す]ぎです", "喝", "飲[の]む量[りょう]が少[すく]ないです",
  };
  /** What one learns to do: 会走路了. */
  static final String SKILLS = " 走路 走 说话 游泳 开车 骑车 骑自行车 做饭 做菜 弹琴 弹钢琴 弹吉他 写字 画画 唱歌 跳舞 爬 跑 坐 站 用 滑雪 打字 认字 读书 说日语 说英语 ";
  /** With a mistake: the thing and what went wrong. */
  static final String WRONG_VERBS = " 走 坐 上 下 拿 买 卖 打 写 发 说 点 填 输 输入 认 穿 搞 弄 看 听 选 用 送 寄 交 记 算 抄 按 放 拨 叫 进 拨打 打开 订 买到 取 ";
  static final String[] TAKEN_WRONGLY = {
    "坐|上", "を乗[の]り間違[まちが]えました", "写", "を書[か]き間違[まちが]えました", "打", "を打[う]ち間違[まちが]えました", "听", "を聞[き]き間違[まちが]えました",
    "看", "を見間違[みまちが]えました", "输|输入|按", "を押[お]し間違[まちが]えました", "买", "を買[か]い間違[まちが]えました",
    "点", "を頼[たの]み間違[まちが]えました", "拿", "を取[と]り違[ちが]えました",
  };
  /** Before a verb after the thing. */
  static final String[] REMEMBER = { "一定要记得", "千万要记得", "记得要", "要记得", "记得", "千万别忘了", "别忘了", "不要忘了", "一定要", "千万要" };
  static final String[] DO_NOT = { "先别", "先不要", "千万别", "千万不要", "别再", "别", "不要" };
  static final String LONG_THINGS = " 会议 会 课 电影 假期 考试 试用期 保修期 保修 面试 旅行 签证 寒假 暑假 比赛 培训 演出 演唱会 手术 航班 车程 路程 合同 租期 有效期 保质期 年假 产假 "
    + "婚假 病假 午休 休息时间 实习 实习期 疗程 直播 节目 视频 通话 表演 仪式 婚礼 ";
  /** People who are spoken to at the beginning: 妈我到家了. */
  static final String[] CALLED = {
    "妈妈|妈|老妈|娘", "お母[かあ]さん", "爸爸|爸|老爸", "お父[とう]さん", "哥哥|哥", "お兄[にい]さん", "姐姐|姐", "お姉[ねえ]さん", "奶奶|外婆|姥姥", "おばあちゃん",
    "爷爷|外公|姥爷", "おじいちゃん", "老师", "先生[せんせい]", "老婆|媳妇", "ねえ", "老公", "あなた", "师傅", "運転手[うんてんしゅ]さん", "阿姨", "おばさん", "叔叔", "おじさん",
    "医生|大夫", "先生[せんせい]", "兄弟|哥们|哥们儿", "なあ", "亲|宝宝", "ねえ", "服务员|老板", "すみません", "同学", "すみません", "各位|大家", "皆[みな]さん",
  };
  static final String SAID_AFTER_NAME = "我你您他她它咱这那今明昨晚早下快别请帮谢对再吃在什怎有没能可要给放到饭不新生辛";
  /** Coming and doing something: 过来吃饭. */
  static final String[] COMING = { "过来", "出来", "上来", "下来", "进来" };
  static final String[] GOING = { "过去", "出去", "上去", "下去", "进去" };

  final JapaneseGrammar _g;
  final JapaneseMessages _messages;
  final JapanesePlans _plans;

  JapaneseActions(JapaneseGrammar g, JapaneseMessages m, JapanesePlans p)
  {
    _g = g;
    _messages = m;
    _plans = p;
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

  static boolean is_other(int said)
  {
    return (said & (JapaneseGrammar.SOMEONE | JapaneseGrammar.NOUN)) != 0;
  }

  static boolean is_about_me(int said) { return (said & JapaneseGrammar.NOT_YOU) != 0; }

  /** What other rules would understand in another way. Returns [null] if it's
      nothing of this. */
  Text early(String t, int said)
  {
    Text r = (is_other(said) || is_about_me(said)) ? null : a_bit(t);
    Text come = (r == null && said == 0 && start_of(t, COMING).length() > 0 && !t.endsWith("了")) ? come_and_do(JapaneseGrammar.without_end(t, "吧")) : null;
    if (come != null && _g.lookup(t) == null)
      return _g._question ? JapaneseGrammar.conjugate(come, 'm').append("ますか").with_kind('v') : JapaneseRequests.please(come); // 过来吃饭
    if (r == null && !is_other(said))
      r = lend(t);
    if (r == null && !is_other(said))
      r = give_back(t);
    if (r == null && said == 0)
      r = available(t);
    if (r == null)
      r = wrong(t);
    if (r == null)
      r = praise(t);
    return (r == null) ? how_well(t, said) : r;
  }

  /** What nothing else matches. */
  Text find(String t, int said)
  {
    Text r = can_now(t);
    if (r == null)
      r = time_for(t);
    if (r == null && said == 0)
      r = named_first(t);
    if (r == null && said == 0)
      r = price_each(t);
    if (r == null)
      r = altogether(t);
    if (r == null && said == 0)
      r = lasts(t);
    return r;
  }

  /** 看下邮件: 看一下邮件 */
  static String with_a_bit(String t)
  {
    return (t.length() > 2 && t.charAt(1) == '下' && "看问等查用开关试听找写发改擦洗收算称量测搜帮拿说".indexOf(t.charAt(0)) != -1
        && "去来车面班雨雪午周次个一吧".indexOf(t.charAt(2)) == -1) ? t.charAt(0) + "一" + t.substring(1) : t;
  }

  /** 查一下地图, 开一下门. Without 一下 this is only what one does. */
  Text a_bit(String t)
  {
    t = with_a_bit(t);
    int i = t.indexOf("一下");
    Text v = (i < 1 || i > 2 || i + 2 >= t.length() || "吧吗了就再".indexOf(t.charAt(i + 2)) != -1)
      ? null : done_a_bit(t.substring(0, i), t.substring(i + 2));
    if (v == null || v.asks || !v.is(JapaneseGrammar.VERB_KINDS))
      return null;
    return _g._question ? JapaneseGrammar.conjugate(v, 't').append("もらえますか").with_kind('v')
      : JapaneseRequests.please(v);
  }

  /** 开一下门: someone does it, it doesn't open alone. */
  Text done_a_bit(String verb, String zh)
  {
    Text v = zh.equals("门") ? JapaneseGrammar.object_verb(verb, zh) : null;
    return (v == null) ? _g.verb(verb + zh) : _g.noun(zh).append(v);
  }

  /** 借我看看笔记, 借我笔记看看, 借我五百 */
  Text lend(String t)
  {
    String start = start_of(t, "先借我", "能借我", "可以借我", "能不能借我", "可不可以借我", "请借我", "再借我", "先借给我", "借给我", "借我");
    if (start.length() == 0)
      return null;
    String s = JapaneseGrammar.without_end(t.substring(start.length()), "吧");
    String ask = _g._question || start.contains("能") || start.contains("可") ? "もらえますか" : "ください";
    Text first = text(start.startsWith("先") ? "とりあえず" : start.startsWith("再") ? "もう少[すこ]し" : "", 'x');
    Text money = money(s);
    if (money != null)
      return first.append(money).append(text("貸[か]して", 'x')).append(ask).with_kind('v');
    String[] how = { "看一下", "看看", "看下", "抄一下", "抄抄", "抄", "用一下", "用用", "用下", "用", "看" };
    String does = start_of(s, how);
    String zh = s.substring(does.length());
    if (does.length() == 0)
    {
      does = end_of(s, how);
      zh = cut(s, does);
    }
    Text what = (does.length() == 0) ? null : _messages.thing(_g.strip_quantity(zh));
    return (what == null) ? null : what.append("を").append(text("ちょっと", 'x')).append(text(
          does.startsWith("看") ? "見[み]せて" : does.startsWith("抄") ? "写[うつ]させて" : "貸[か]して", 'x'))
      .append(ask).with_kind('v');
  }

  /** 一百, 五百块, 两千块钱: an amount of money in China. */
  static Text money(String t)
  {
    String zh = cut(t, end_of(t, "块钱", "元钱", "块", "元"));
    int n = JapaneseNumbers.parse(zh);
    return (n < 10) ? null : JapaneseNumbers.number(n).append(text("元[げん]", 'n'));
  }

  /** 还你, 还你五百, 还给你钱 */
  Text give_back(String t)
  {
    String start = t.startsWith("还给你") ? "还给你" : t.startsWith("还你") ? "还你" : "";
    if (start.length() == 0)
      return null;
    String s = t.substring(start.length());
    Text what = (s.length() == 0) ? text("", 'x') : s.equals("钱") ? text("お金[かね]を", 'x') : money(s);
    return (what == null) ? null : what.append(text("返[かえ]します", 'v'));
  }

  /** 买错票了, 走错了房间. That's not 坐错车会迟到. */
  Text wrong(String t)
  {
    int i = t.indexOf('错');
    if (i < 1 || i > 2 || i + 2 >= t.length() || !has(WRONG_VERBS, t.substring(0, i)))
      return null;
    String zh = t.substring(i + 1);
    boolean done = zh.startsWith("了") || zh.endsWith("了");
    zh = JapaneseGrammar.without_end(JapaneseGrammar.without_start(zh, "了"), "了");
    if (!done || zh.length() == 0)
      return null;
    String verb = t.substring(0, i);
    if (verb.equals("认"))
      return zh.equals("人") ? text("人違[ひとちが]いでした", 'd') : null;
    Text what = _messages.thing(zh);
    Text how = in_table(TAKEN_WRONGLY, verb, 'v');
    return (what == null) ? null : what.append(how == null || (verb.equals("上") && !JapaneseGrammar.is_vehicle(zh))
        ? text("を間違[まちが]えました", 'v') : how);
  }

  /** 风景不错, 这家店不错 */
  Text praise(String t)
  {
    String end = end_of(t, "挺不错的", "还不错的", "真不错", "很不错", "挺不错", "还不错", "都不错", "不错");
    String zh = cut(t, end);
    Text what = (end.length() == 0 || zh.endsWith("得") || JapaneseGrammar.is_beginning(zh)) ? null : _messages.thing(zh);
    return (what == null) ? null : what.append("这那你我他她咱".indexOf(zh.charAt(0)) != -1 ? "は" : "が")
      .append(text("いいですね", 'd'));
  }

  /** 你唱得真好, 跑得很快, 吃得太多了, 玩得很开心 */
  Text how_well(String t, int said)
  {
    int i = t.indexOf('得');
    if (i < 1 || i > 3 || i == t.length() - 1)
      return null;
    String verb = t.substring(0, i);
    String how = t.substring(i + 1);
    for (String s : new String[]{ "啊", "呀", "哦", "呢" })
      how = JapaneseGrammar.without_end(how, s);
    if (has(HAPPY, how) && has(" 玩 聊 过 吃 喝 ", verb))
      return text("楽[たの]しかったです", 'd');
    if (has(GOOD, how) || has(BAD, how))
    {
      boolean good = has(GOOD, how);
      Text made = in_table(good ? MADE_WELL : MADE_BADLY, verb, 'd');
      Text what = in_table(WELL, verb, 'd');
      return (made != null) ? made : (what == null) ? null
        : what.append("が").append(text(good ? "上手[じょうず]です" : "あまり上手[じょうず]じゃないです", 'd'));
    }
    if (verb.equals("长"))
    {
      Text a = _g.adjective(how);
      return (a == null || a.asks) ? null : _g.sentence(how, said);
    }
    boolean too = how.startsWith("太") || how.startsWith("这么") || how.startsWith("那么");
    String s = JapaneseGrammar.without_end(how, "了");
    String degree = start_of(s, "有点", "比较", "这么", "那么", "不太", "很", "太", "真", "好", "挺", "非常", "特别", "不");
    s = s.substring(degree.length());
    if (s.equals("多") || s.equals("少"))
      return too ? in_table(s.equals("多") ? TOO_MUCH : TOO_LITTLE, verb, 'd') : null;
    Text what = in_table(DOING, verb, 'x');
    Text a = in_table(SPEED, s, 'i');
    if (what == null || a == null)
      return null;
    what = what.append("が");
    if (degree.equals("太"))
      return what.append(a.drop(1)).append("すぎます").with_kind('v');
    if (degree.startsWith("不"))
      return what.append(degree.equals("不太") ? "あまり" : "").append(a.drop(1)).append("くないです").with_kind('d');
    return what.append(text(degree.equals("有点") ? "ちょっと" : degree.equals("比较") ? "割[わり]と" : degree.length() == 0 ? ""
          : "とても", 'x')).append(a).append("です").with_kind('d');
  }

  /** 会走路了吗: もう歩けるようになりましたか */
  Text can_now(String t)
  {
    String zh = JapaneseGrammar.without_start(t, "已经");
    if (!zh.startsWith("会") || !zh.endsWith("了") || zh.length() < 3
        || !has(SKILLS, zh.substring(1, zh.length() - 1)))
      return null;
    return _plans.learned("学会了" + (zh.equals("会走了") ? "走路" : zh.substring(1, zh.length() - 1)));
  }

  /** 给我点时间准备: 準備する時間をください */
  Text time_for(String t)
  {
    String start = start_of(t, "给我一点时间", "给我点时间", "给我一些时间", "给我点儿时间", "给我时间", "给点时间");
    Text v = (start.length() == 0) ? null : _g.verb(t.substring(start.length()));
    return (v == null || v.asks) ? null : v.append(text("時間[じかん]をください", 'v')).with_kind('v');
  }

  /** 这件有大号吗, 这款有黑色吗 */
  Text available(String t)
  {
    String start = start_of(t, "这件", "这款", "这双", "这条", "这种", "这个", "那件", "那款", "那双", "那条", "那个");
    String s = t.substring(start.length());
    String has = start_of(s, "有没有", "还有", "有");
    Text what = (start.length() == 0 || has.length() == 0 || !(_g._question || has.equals("有没有"))) ? null
      : _messages.thing(s.substring(has.length()));
    return (what == null) ? null : text(start.charAt(0) == '这' ? "これの" : "それの", 'x').append(what).append(
        text(has.equals("还有") ? "はまだあります" : "はあります", 'd')).with_asks(!_g._question);
  }

  /** 垃圾记得扔, 门别关, 衣服收了吗, 作业写完没, 被子要晒一晒 */
  Text named_first(String t)
  {
    for (int i = Math.min(6, t.length() - 2); i > 0; i--)
    {
      String zh = JapaneseGrammar.without_start(t.substring(0, i), "把");
      String s = t.substring(i);
      Text what = zh.length() == 0 || JapaneseGrammar.is_beginning(zh) ? null : _messages.thing(zh);
      if (what == null)
        continue;
      String start = start_of(s, REMEMBER);
      Text v = (start.length() == 0) ? null : done_to(JapaneseGrammar.without_end(s.substring(start.length()), "哦"), zh);
      if (v != null)
        return what.append(particle(v)).append(text(start.contains("一定要") || start.contains("千万要") ? "必[かなら]ず" : "忘[わす]れずに", 'x'))
          .append(JapaneseRequests.please(without_particle(v)));
      start = start_of(s, DO_NOT);
      v = (start.length() == 0) ? null : done_to(JapaneseGrammar.without_end(s.substring(start.length()), "了"), zh);
      if (v != null)
        return what.append(v.writing.startsWith("を") ? "は" : v.writing.substring(0, 1) + "は").append(text(start.startsWith("先") ? "まだ" : "", 'x'))
          .append(JapaneseGrammar.conjugate(without_particle(v), 'n')).append("ないでください").with_kind('v');
      start = start_of(s, "不用", "不需要", "不必");
      v = (start.length() == 0) ? null : done_to(JapaneseGrammar.without_end(s.substring(start.length()), "了"), zh);
      if (v != null)
        return what.append("は").append(JapaneseGrammar.conjugate(without_particle(v), 'n')).append("なくていいです").with_kind('d');
      start = start_of(s, "该", "要", "得", "也该", "也要", "还要", "还得");
      String needs = s.substring(start.length());
      if (start.length() > 0 && needs.length() == 3 && needs.charAt(1) == '一' && needs.charAt(0) == needs.charAt(2))
        needs = needs.substring(0, 1); // 晒一晒
      v = (start.length() == 0 || _g._question) ? null : done_to(JapaneseGrammar.without_end(JapaneseGrammar.without_end(needs, "了"), "一下"), zh);
      if (v != null)
        return what.append(particle(v)).append(JapaneseGrammar.conjugate(without_particle(v), 'n')).append("ないといけません").with_kind('v');
      v = s.endsWith("了吧") && t.startsWith("把") ? done_to(cut(s, "了吧"), zh) : null;
      if (v != null) // 把密码改了吧
        return what.append(particle(v)).append(JapaneseGrammar.conjugate(without_particle(v), 'a')).append("ほうがいいですよ").with_kind('d');
      String end = end_of(s, "好了没有", "完了没有", "了没有", "好了没", "完了没", "了没", "好没", "完没", "好了", "完了", "了");
      boolean asks = _g._question || end.contains("没");
      v = (end.length() == 0 || !asks) ? null : done_to(cut(s, end), zh);
      if (v != null)
        return what.append("はもう").append(JapaneseGrammar.conjugate(without_particle(v), 'm')).append("ました").with_kind('v').with_asks(!_g._question);
    }
    return null;
  }

  static Text particle(Text v)
  {
    return new Text(v.writing.substring(0, 1), v.reading.substring(0, 1), 'x', false);
  }

  static Text without_particle(Text v)
  {
    return new Text(v.writing.substring(1), v.reading.substring(1), v.kind, false);
  }

  /** What is done to [zh], after a particle. */
  static Text done_to(String verb, String zh)
  {
    Text v = JapaneseGrammar.object_verb(verb, zh);
    String end = (v == null) ? end_of(verb, "掉", "好", "上", "完", "走", "一下", "下") : "";
    v = (end.length() > 0) ? JapaneseGrammar.object_verb(cut(verb, end), zh) : v;
    return (v == null || v.writing.charAt(0) == 'が') ? null : v;
  }

  /** 门票多少钱一张, 一斤多少钱 */
  Text price_each(String t)
  {
    int i = t.indexOf("多少钱一");
    String zh = (i == -1) ? "" : t.substring(0, i);
    String each = (i == -1) ? "" : t.substring(i + 3);
    if (i == -1 && t.endsWith("多少钱"))
    {
      int one = t.lastIndexOf('一');
      zh = (one == -1) ? "" : t.substring(0, one);
      each = (one == -1) ? "" : t.substring(one, t.length() - 3);
    }
    Text measure = each.equals("一斤") ? text("五百[ごひゃく]グラム", 'n') : each.equals("一公斤") ? text("一[いち]キロ", 'n')
      : each.equals("一张") || each.equals("一件") || each.equals("一份") || each.equals("一套") ? text(each.equals("一张") ? "一枚[いちまい]" : each.equals("一件")
          ? "一着[いっちゃく]" : each.equals("一套") ? "一[ひと]セット" : "一人前[いちにんまえ]", 'n')
      : each.length() == 0 ? null : JapaneseGrammar.amount(each);
    if (measure == null && each.length() == 2)
      measure = in_table(new String[]{ "一个|一只|一盒|一包|一袋|一颗|一块", "一[ひと]つ", "一杯|一碗", "一杯[いっぱい]", "一瓶|一根|一支|一条", "一本[いっぽん]",
          "一本", "一冊[いっさつ]", "一台|一辆|一部", "一台[いちだい]", "一双", "一足[いっそく]", "一位|一人", "一人[ひとり]", "一晚", "一泊[いっぱく]" }, each, 'n');
    Text what = (zh.length() == 0) ? text("", 'x') : _messages.thing(zh);
    if (measure == null || measure.asks || what == null)
      return null;
    return (zh.length() == 0 ? what : what.append("は")).append(measure).append(text("いくらです", 'd')).asking();
  }

  /** 一共五个人, 总共十个 */
  Text altogether(String t)
  {
    String all = start_of(t, "一共是", "一共有", "一共", "总共是", "总共有", "总共", "加起来", "合计", "全部");
    String zh = t.substring(all.length());
    if (all.length() == 0)
      return null;
    Text amount = JapaneseGrammar.amount(zh);
    amount = (amount == null) ? persons(zh) : amount;
    if (amount == null && zh.endsWith("个"))
      amount = one_to_ten(zh, "个", THINGS_COUNTED);
    return (amount == null || amount.asks) ? null
      : text("全部[ぜんぶ]で", 'x').append(amount).append("です").with_kind('d');
  }

  static final String THINGS_COUNTED =
    "一[ひと]つ|二[ふた]つ|三[みっ]つ|四[よっ]つ|五[いつ]つ|六[むっ]つ|七[なな]つ|八[やっ]つ|九[ここの]つ|十個[じゅっこ]";
  static final String PERSONS_COUNTED =
    "一人[ひとり]|二人[ふたり]|三人[さんにん]|四人[よにん]|五人[ごにん]|六人[ろくにん]|七人[ななにん]|八人[はちにん]|九人[きゅうにん]|十人[じゅうにん]";

  /** 两个人, 五位 */
  static Text persons(String t)
  {
    String unit = end_of(t, "个人", "位");
    return (unit.length() == 0) ? null : one_to_ten(t, unit, PERSONS_COUNTED);
  }

  static Text one_to_ten(String t, String unit, String counted)
  {
    int n = t.startsWith("两") && t.length() == unit.length() + 1 ? 2 : JapaneseNumbers.parse(cut(t, unit));
    return (n < 1 || n > 10) ? null : text(JapaneseGrammar.names(counted)[n - 1], 'n');
  }

  /** 会议两个小时, 假期有三天 */
  Text lasts(String t)
  {
    for (int i = Math.min(4, t.length() - 2); i > 0; i--)
    {
      if (!has(LONG_THINGS, t.substring(0, i)))
        continue;
      String s = t.substring(i);
      s = s.substring(start_of(s, "大概有", "差不多有", "大概是", "大概要", "只有", "大概", "差不多", "要", "有", "是").length());
      Text what = t.substring(0, i).equals("会") ? text("会議[かいぎ]", 'n') : _g.noun(t.substring(0, i));
      Text time = JapaneseGrammar.amount(s);
      if (what == null || what.asks || time == null || time.asks || "分間日半年月".indexOf(time.writing.charAt(time.writing.length() - 1)) == -1)
        continue;
      return what.append("は").append(text(t.contains("大概") || t.contains("差不多") ? "だいたい" : "", 'x')).append(time).append("です").with_kind('d');
    }
    return null;
  }

  /** 妈我到家了, 老师我迟到了 */
  Text called(String line)
  {
    for (int i = Math.min(3, line.length() - 2); i > 0; i--)
    {
      Text who = in_table(CALLED, line.substring(0, i), 'x');
      String said = line.substring(i);
      if (who == null || SAID_AFTER_NAME.indexOf(said.charAt(0)) == -1 || said.startsWith("们"))
        continue;
      Text known = _g.lookup(said);
      Text r = JapaneseGrammar.is_line(known) ? known : _g.translate_line(said);
      return (r == null) ? null : who.append("、").append(r).with_kind('p');
    }
    return null;
  }

  /** 回来吃饭, 过来坐坐, 出去走走: a verb. */
  Text come_and_do(String t)
  {
    for (String s : new String[]{ "回来", "回去" })
      if (t.startsWith(s) && t.length() > 3 && "的了吗吧".indexOf(t.charAt(2)) == -1)
      {
        Text v = _g.verb(t.substring(2));
        return (v == null || v.asks || JapaneseGrammar.is_motion(v)) ? null
          : text(s.equals("回来") ? "帰[かえ]ってきて" : "帰[かえ]って", 'x').append(v);
      }
    String start = start_of(t, COMING);
    String go = start_of(t, GOING);
    String does = t.substring(start.length() + go.length());
    Text v = (does.length() == t.length() || does.length() < 2 || "的了吗吧".indexOf(does.charAt(0)) != -1) ? null : _g.verb(does);
    return (v == null || v.asks) ? null : JapaneseGrammar.going(v, start.length() > 0 ? '来' : '去');
  }
}
