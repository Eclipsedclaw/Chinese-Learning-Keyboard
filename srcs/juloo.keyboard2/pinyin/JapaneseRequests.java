package juloo.keyboard2.pinyin;

import juloo.keyboard2.pinyin.JapaneseGrammar.Text;

/** What people ask for, offer and suggest in messages: 票我来买, 声音大一点,
    要不去看电影, 有什么想吃的, 我去车站接你, 多待几天. Like [JapanesePlans], this is
    used when nothing else in [JapaneseGrammar], which explains what [said] is,
    matches. */
final class JapaneseRequests
{
  static final String[] DIRECTIONS = {
    "左|左边", "左[ひだり]", "右|右边", "右[みぎ]", "前|前面", "前[まえ]", "后|后面", "後[うし]ろ", "上|上面", "上[うえ]", "下|下面", "下[した]",
    "里|里面", "奥[おく]", "外|外面", "外[そと]", "这边", "こちら", "那边", "あちら", "东|东边", "東[ひがし]", "西|西边", "西[にし]", "南|南边", "南[みなみ]",
    "北|北边", "北[きた]",
  };
  static final String[] THERE = {
    "看|看看|看一下|看一看", "を見[み]る1", "走|走走|走一点|去|开", "に行[い]く5", "转|拐|转弯|拐弯", "に曲[ま]がる5", "靠|靠靠|靠一点|挪|挪一点|站|站一点", "に寄[よ]る5",
  };
  /** How something should be: 声音大一点. */
  static final String[] ADJUSTED = {
    "大", "大[おお]きく", "小", "小[ちい]さく", "低", "低[ひく]く", "高", "高[たか]く", "亮", "明[あか]るく", "暗", "暗[くら]く", "快", "速[はや]く", "慢", "ゆっくり",
    "长", "長[なが]く", "短", "短[みじか]く", "轻", "軽[かる]く", "重", "強[つよ]く", "便宜", "安[やす]く", "近", "近[ちか]く", "远", "遠[とお]く", "早", "早[はや]く",
    "晚", "遅[おそ]く", "薄", "薄[うす]く", "厚", "厚[あつ]く", "淡", "薄[うす]く", "浓", "濃[こ]く", "清楚", "はっきり", "简单", "簡単[かんたん]に",
  };
  /** What can be made so. */
  static final String[] ADJUSTABLE = {
    "声音|音量|电视声音|电视的声音|音乐声|电视", "音[おと]", "空调|空调温度|空调的温度", "エアコンの温度[おんど]", "温度", "温度[おんど]", "字|字体", "字[じ]", "灯|灯光", "明[あ]かり",
    "价格|价钱", "値段[ねだん]", "速度", "スピード", "说话声音|说话声|你声音", "声[こえ]", "屏幕", "画面[がめん]", "火", "火[ひ]",
  };
  static final String[] DONE_SO = {
    "走", "歩[ある]く5", "说|讲", "話[はな]す5", "剪|切", "切[き]る5", "写", "書[か]く5", "跑", "走[はし]る5", "吃", "食[た]べる1", "喝", "飲[の]む5",
    "开车", "運転[うんてん]するs", "读|念", "読[よ]む5", "来", "来[く]るk", "起", "起[お]きる1", "睡", "寝[ね]る1", "站", "立[た]つ5", "算", "計算[けいさん]するs",
  };
  static final String MEALS = " 早饭 午饭 晚饭 中饭 早餐 午餐 晚餐 夜宵 宵夜 中午饭 ";
  /** What one may have got: 有对象了吗. */
  static final String[] GOT = {
    "对象|恋人", "恋人[こいびと]ができ", "男朋友|男友", "彼氏[かれし]ができ", "女朋友|女友", "彼女[かのじょ]ができ", "孩子|小孩|宝宝", "子供[こども]ができ",
    "喜欢的人|喜欢的人儿", "好[す]きな人[ひと]ができ", "新朋友|朋友", "友達[ともだち]ができ", "消息|回音|回复", "連絡[れんらく]がき", "结果", "結果[けっか]が出[で]",
    "进展", "進展[しんてん]があり", "主意|想法|点子|灵感", "考[かんが]えが浮[う]かび", "工作", "仕事[しごと]が見[み]つかり", "位置|座位|空位", "席[せき]が空[あ]き",
    "货", "入荷[にゅうか]し", "信号", "電波[でんぱ]が入[はい]り", "网", "ネットがつながり", "票", "チケットが出[で]", "预约", "予約[よやく]が入[はい]り",
  };
  /** How much longer: 多待几天. */
  static final String[] LONGER = {
    "几天", "もう数日[すうじつ]", "几个小时", "もう数時間[すうじかん]", "几分钟", "もう数分[すうふん]", "几次|几遍", "もう何回[なんかい]か", "一会儿|一会|会儿|一阵子|一段时间",
    "もう少[すこ]し長[なが]く", "两天", "もう二[に]、三日[さんにち]", "一天", "もう一日[いちにち]", "一晚", "もう一晩[ひとばん]", "一次|一遍", "もう一回[いっかい]",
    "几个月", "もう数[すう]か月[げつ]", "几年", "もう数年[すうねん]",
  };
  static final String[] STAYS = {
    "待|呆|留", "いる1", "住", "泊[と]まる5", "睡", "寝[ね]る1", "玩", "遊[あそ]ぶ5", "休息|歇", "休[やす]む5", "坐", "いる1", "聊", "話[はな]す5", "等", "待[ま]つ5",
    "练习|练", "練習[れんしゅう]するs", "学|学习", "勉強[べんきょう]するs", "看", "見[み]る1", "试", "試[ため]す5", "读", "読[よ]む5", "写", "書[か]く5",
    "陪我", "一緒[いっしょ]にいる1", "工作", "働[はたら]く5", "走", "歩[ある]く5", "跑", "走[はし]る5",
  };
  /** Numbers of something: 房间号多少. */
  static final String[] HOW_MUCH = {
    "汇率|今天汇率", "はいくらです", "身高", "は何[なん]センチです", "体重", "は何[なん]キロです", "尺码|码数|鞋码", "はいくつです", "体温|温度|气温", "は何度[なんど]です",
    "工资|薪水|月薪|年薪|时薪|奖金|房租|押金|定金|账单|饭钱|学费|运费|邮费|水电费|电费|水费|物业费|停车费|手续费|中介费|报名费|会费|起步价|成本|价格|总价|预算|最低消费|房价|票价|油价", "はいくらです",
    "消费税|税率|利率|利息|首付|浓度|电量", "は何[なん]パーセントです", "折扣", "は何割引[なんわりびき]です", "人数", "は何人[なんにん]です", "楼层", "は何階[なんかい]です",
    "分数|成绩|考试成绩", "は何点[なんてん]です", "年龄|年纪", "はいくつです", "面积", "は何平米[なんへいべい]です", "血压", "はいくつです",
  };
  static final String[] NUMBERS = { "号", "号码", "单号", "取件码", "验证码", "学号", "编号", "邮编", "车牌", "座位号", "电话", "尾号", "密码", "账号", "房号" };
  static final String[] SENT_BY = {
    "发我邮箱|发到我邮箱|发我邮箱里|发到我的邮箱|发我邮箱吧", "をメールで送[おく]ってください", "发我微信|发我微信上|发到我微信|微信发我", "をWeChatで送[おく]ってください",
    "发群里|发到群里|发群里吧|发到群里吧|发在群里", "をグループに送[おく]ってください", "发给大家", "をみんなに送[おく]ってください",
    "发我手机|发我手机上|发到我手机上", "を私[わたし]のスマホに送[おく]ってください", "发我吧|发我一份|发给我吧|发给我一份|传给我|传我", "を送[おく]ってください",
    "转给我|转我|转发给我", "を転送[てんそう]してください",
  };
  static final String[] FETCH = {
    "接", "まで迎[むか]えに", "送", "まで見送[みおく]りに", "找", "に会[あ]いに", "看", "に会[あ]いに",
  };

  final JapaneseGrammar _g;
  final JapaneseMessages _messages;
  final JapaneseReports _reports;

  JapaneseRequests(JapaneseGrammar g, JapaneseMessages m, JapaneseReports r)
  {
    _g = g;
    _messages = m;
    _reports = r;
  }

  static Text text(String s, char kind) { return JapaneseGrammar.text(s, kind); }
  static boolean has(String words, String t) { return JapaneseMessages.has(words, t); }
  static boolean is_about(int said, int who) { return (said & who) != 0; }

  static Text in_table(String[] table, String word, char kind)
  {
    return JapaneseMessages.in_table(table, word, kind);
  }

  /** What [table] has after one of its words that [t] ends with. The word is the
      second of the strings. [null] if there is none. */
  static String[] end_in(String[] table, String t)
  {
    String[] best = null;
    for (int i = 0; i < table.length; i += 2)
      for (String s : JapaneseGrammar.names(table[i]))
        if (t.endsWith(s) && t.length() > s.length() && (best == null || s.length() > best[1].length()))
          best = new String[]{ table[i + 1], s };
    return best;
  }

  /** Returns [null] if it's nothing of this. */
  Text find(String t, int said)
  {
    if (t.length() < 3)
      return null;
    boolean about_me = is_about(said, JapaneseGrammar.NOT_YOU);
    boolean other = is_about(said, JapaneseGrammar.SOMEONE | JapaneseGrammar.NOUN);
    Text r = why_not(t, said);
    if (r == null)
      r = way(t, about_me);
    if (r == null)
      r = try_it(t, about_me);
    if (r == null)
      r = fetch(t, about_me, other);
    if (r == null)
      r = got(t);
    if (r == null)
      r = also(t, said);
    if (r == null && !other)
      r = given(t);
    if (r == null && said == 0)
      r = about_things(t);
    if (r == null && !about_me && !other)
      r = told(t);
    return r;
  }

  /** What is said about a thing at the beginning: 票我来买, 汇率多少, 声音大一点. */
  Text about_things(String t)
  {
    Text r = i_will(t);
    if (r == null)
      r = how_much(t);
    if (r == null)
      r = costs(t);
    if (r == null)
      r = adjusted(t);
    if (r == null)
      r = sent_by(t);
    if (r == null)
      r = meal(t);
    if (r == null)
      r = anything(t);
    if (r == null)
      r = rides(t);
    return (r == null) ? forecast(t) : r;
  }

  /** 这趟车去新宿吗, 公交车到机场吗, 这班飞机去哪 */
  Text rides(String t)
  {
    for (int i = t.length() - 2; i > 0; i--)
    {
      String goes = JapaneseChanges.start_of(t.substring(i), "开往", "经过", "去", "到", "停");
      if (goes.length() == 0 || !JapaneseGrammar.is_vehicle(t.substring(0, i)))
        continue;
      String zh = t.substring(i + goes.length());
      boolean asks = has(" 哪 哪里 哪儿 什么地方 ", zh);
      Text what = _g.noun(t.substring(0, i));
      Text where = asks ? text("どこ", 'x') : _messages.place(zh);
      if (what == null || what.asks || where == null || where.asks)
        continue;
      return what.append("は").append(where).append(text(goes.equals("停") ? "に停[と]まります"
            : goes.equals("经过") ? "を通[とお]ります" : "に行[い]きます", 'v')).with_asks(asks);
    }
    return null;
  }

  static Text please(Text v)
  {
    return JapaneseGrammar.conjugate(v, 't').append("ください").with_kind('v');
  }

  /** 要不去看电影, 要不明天吧, 不如打车去 */
  Text why_not(String t, int said)
  {
    String start = JapaneseChanges.start_of(t, "要不然", "要不", "不如");
    if (start.length() == 0 || t.startsWith("要不要") || t.startsWith("不如果")
        || is_about(said, JapaneseGrammar.SOMEONE | JapaneseGrammar.NOUN))
      return null;
    String s = t.substring(start.length());
    boolean you = s.startsWith("你") && s.length() > 2;
    s = s.substring(JapaneseChanges.start_of(s, "我们", "咱们", "咱", "你们", "你").length());
    s = JapaneseGrammar.without_end(JapaneseGrammar.without_end(JapaneseGrammar.without_end(s, "算了"), "好了"), "吧");
    s = JapaneseGrammar.without_start(s, "就");
    Text when = JapaneseGrammar.beginning(s);
    if (when != null && when.kind == 't' && !when.asks)
      return when.append("にしましょうか").with_kind('v');
    Text v = s.startsWith("我来") ? null : _g.verb(s);
    if (v == null || v.asks || !JapaneseGrammar.is_wanted(v))
      return null;
    return you ? JapaneseGrammar.conjugate(v, 'a').append("らどうです").with_kind('d').asking()
      : JapaneseGrammar.conjugate(v, 'm').append("ませんか").with_kind('v');
  }

  /** 往左边看, 一直往前走, 向右转 */
  Text way(String t, boolean about_me)
  {
    String on = JapaneseChanges.start_of(t, "一直", "先", "再", "请");
    String s = t.substring(on.length());
    if (s.length() < 3 || "往向朝".indexOf(s.charAt(0)) == -1)
      return null;
    String[] what = end_in(THERE, JapaneseGrammar.without_end(s.substring(1), "吧"));
    Text where = (what == null) ? null : in_table(DIRECTIONS, s.substring(1, s.lastIndexOf(what[1])), 'x');
    if (where == null)
      return null;
    Text v = JapaneseGrammar.verb_entry(what[0]);
    if (where.writing.equals("前") && v.writing.equals("に行く"))
      where = text("まっすぐ", 'x').append(text("行[い]く", '5'));
    else
      where = where.append(v);
    Text start = text(on.equals("先") ? "まず" : on.equals("再") ? "それから" : "", 'x');
    return start.append(about_me ? JapaneseGrammar.conjugate(where, 'm').append("ます").with_kind('v') : please(where));
  }

  /** 重启一下试试, 我打电话问问 */
  Text try_it(String t, boolean about_me)
  {
    String end = JapaneseChanges.end_of(t, "一下试试看", "一下试试吧", "一下试试", "试试看", "试试吧", "试试", "看看吧", "一下看看", "看看",
        "问问看", "问问吧", "问问");
    String s = JapaneseMessages.cut(t, end);
    if (end.length() == 0 || s.length() < 2 || s.equals("帮你") || s.equals("帮我") || s.equals("给我"))
      return null;
    Text v = _g.verb(s);
    if (v == null || v.asks || !JapaneseGrammar.is_wanted(v) || v.writing.endsWith("行く") || v.writing.endsWith("見る"))
      return null;
    v = JapaneseGrammar.conjugate(v, 't').append(text(end.startsWith("问") ? "聞[き]いて" : "", 'x'));
    return about_me ? v.append("みます").with_kind('v') : v.append("みてください").with_kind('v');
  }

  /** 去车站接你, 来机场接我, 去学校接孩子, 去医院看他 */
  Text fetch(String t, boolean about_me, boolean other)
  {
    boolean come = t.charAt(0) == '来';
    boolean done = t.endsWith("了");
    String s = done ? t.substring(0, t.length() - 1) : JapaneseGrammar.without_end(t, "吧");
    if ("去来到".indexOf(s.charAt(0)) == -1)
      return null;
    for (int i = 0; i < FETCH.length; i += 2)
    {
      int at = s.indexOf(FETCH[i], 2);
      if (at == -1 || at == s.length() - 1)
        continue;
      Text place = _messages.place(s.substring(1, at));
      String zh = s.substring(at + 1);
      boolean you = JapanesePlans.is_you(zh);
      boolean me = zh.equals("我") || zh.equals("我们");
      Text who = (you || me) ? text("", 'x') : !JapaneseGrammar.is_living(zh) && !JapaneseGrammar.is_person(zh)
        ? null : _g.noun(zh);
      if (place == null || place.asks || who == null || who.asks)
        continue;
      boolean meets = FETCH[i].equals("找") || FETCH[i].equals("看");
      if (who.writing.length() > 0)
        who = who.append(meets ? "に" : "を");
      Text r = meets ? place.append("へ").append(who).append(text("会[あ]いに", 'x')) // 病院へ彼に会いに行きます
        : who.append(place).append(text(FETCH[i + 1], 'x'));
      if (me)
        return r.append(text(_g._question ? "来[き]てもらえます" : done ? "来[き]てくれました" : other ? "来[き]てくれます"
              : "来[き]てください", 'v'));
      return r.append(text(come ? "来[き]" : "行[い]き", 'x')).append(done ? "ました" : "ます").with_kind('v');
    }
    return null;
  }

  /** 有对象了吗, 有消息了 */
  Text got(String t)
  {
    if (t.charAt(0) != '有' || !t.endsWith("了"))
      return null;
    Text n = in_table(GOT, t.substring(1, t.length() - 1), 'v');
    return (n == null) ? null : n.append("ました");
  }

  /** 明天还要上班, 周末还得加班 */
  Text also(String t, int said)
  {
    String must = JapaneseChanges.start_of(t, "还要", "还得", "又要", "又得", "也要", "也得");
    if (must.length() == 0 || !is_about(said, JapaneseGrammar.TIME | JapaneseGrammar.NOT_YOU) || _g._question)
      return null;
    Text v = _g.verb(t.substring(2));
    if (v != null && !v.asks && v.is(JapaneseGrammar.VERB_KINDS) && must.equals("也要")) // 我也要看
      return text("私[わたし]も", 'x').append(JapaneseGrammar.conjugate(v, 'm')).append("たいです").with_kind('d');
    return (v == null || v.asks || !v.is(JapaneseGrammar.VERB_KINDS)) ? null
      : text(must.charAt(0) == '又' ? "また" : "", 'x').append(JapaneseGrammar.conjugate(v, 'n'))
        .append("ないといけません").with_kind('v');
  }

  /** 给你带了礼物, 给妈妈买了花 */
  Text given(String t)
  {
    int i = (t.charAt(0) == '给') ? t.indexOf('了') : -1;
    if (i < 3 || i == t.length() - 1)
      return null;
    String verb = t.substring(i - 1, i);
    String who = t.substring(1, i - 1);
    String zh = t.substring(i + 1);
    boolean you = JapanesePlans.is_you(who);
    Text to = you ? text("", 'x') : JapaneseGrammar.is_living(who) || JapaneseGrammar.is_person(who) ? _g.noun(who) : null;
    zh = _g.strip_quantity(zh);
    Text what = zh.equals("花") ? text("花[はな]", 'n') : _g.noun(zh);
    Text v = (what == null) ? null : JapaneseGrammar.object_verb(verb, zh);
    if (to == null || to.asks || what == null || what.asks || v == null || v.asks)
      return null;
    to = (to.writing.length() == 0) ? to : to.append("に");
    if (verb.equals("带"))
      v = text("を持[も]ってくる", 'k');
    else if (verb.equals("买"))
      v = text(you ? "を買[か]ってくる" : "を買[か]う", you ? 'k' : '5');
    else if (verb.equals("留"))
      v = text("を残[のこ]しておく", '5');
    return to.append(what).append(JapaneseGrammar.conjugate(v, 'm')).append("ました").with_kind('v');
  }

  /** What the other person should do: 多休息几天, 你坐着吧, 老师那边你说一声. */
  Text told(String t)
  {
    String s = JapaneseGrammar.without_end(t, "吧");
    if (s.length() > 1 && s.endsWith("着") && (s.length() == 2 || s.equals("休息着"))) // 你歇着吧
    {
      Text v = in_table(STAYS, JapaneseMessages.cut(s, "着"), 'x');
      v = (v != null) ? JapaneseGrammar.verb_entry(JapanesePlans.entry(STAYS, JapaneseMessages.cut(s, "着")))
        : _g.verb(JapaneseMessages.cut(s, "着"));
      return (v == null || v.asks) ? null : v.writing.equals("いる") ? text("座[すわ]っていてください", 'v')
        : JapaneseGrammar.conjugate(v, 't').append("いてください").with_kind('v');
    }
    Text more = longer(s);
    return (more == null) ? null : please(more);
  }

  /** 多待几天: もう数日いる. This is a verb. */
  Text longer(String t)
  {
    String more = JapaneseChanges.start_of(t, "多", "再多", "再");
    String[] how = (more.length() == 0) ? null : end_in(LONGER, t);
    if (how == null || t.length() <= more.length() + how[1].length())
      return null;
    String verb = t.substring(more.length(), t.length() - how[1].length());
    String known = JapanesePlans.entry(STAYS, verb);
    return (known == null) ? null : text(how[0], 'x').append(JapaneseGrammar.verb_entry(known));
  }

  /** 票我来买, 碗我来洗, 钱我来付吧 */
  Text i_will(String t)
  {
    int i = t.indexOf("我来");
    if (i < 1 || i == t.length() - 2)
      return null;
    String zh = t.substring(0, i);
    String verb = JapaneseGrammar.without_end(t.substring(i + 2), "吧");
    Text what = _messages.thing(zh);
    if (what == null)
      return null;
    Text v = has(" 弄 搞 搞定 处理 解决 负责 做 安排 ", verb) ? text("やる", '5') : JapaneseGrammar.object_verb(verb, zh);
    if (v == null)
      v = _g.verb(verb);
    if (v == null || v.asks)
      return null;
    if (v.writing.startsWith("を"))
      v = new Text(v.writing.substring(1), v.reading.substring(1), v.kind, false);
    return what.append("は").append(text("私[わたし]が", 'x')).append(JapaneseGrammar.conjugate(v, 'm'))
      .append("ます").with_kind('v');
  }

  /** 汇率多少, 你身高多少, 快递单号多少 */
  Text how_much(String t)
  {
    String s = JapaneseGrammar.without_start(t, "你");
    String end = JapaneseChanges.end_of(s, "是多少", "多少", "是几", "几");
    String zh = JapaneseMessages.cut(s, end);
    if (end.length() == 0)
      return null;
    Text n = _messages.thing(zh);
    Text how = in_table(HOW_MUCH, zh, 'd');
    if (how == null && zh.length() > 1 && "费票钱价".indexOf(zh.charAt(zh.length() - 1)) != -1)
      how = text("はいくらです", 'd'); // 门票多少
    if (n != null && n.writing.indexOf('を') != -1)
      return null; // 开价多少
    if (n != null && how != null)
      return n.append(how).asking();
    if (n != null && JapaneseChanges.end_of(" " + zh, NUMBERS).length() > 0)
      return n.append(text("は何番[なんばん]です", 'd')).asking();
    return null;
  }

  /** 罚款两百, 房租三千块, 门票要一百 */
  Text costs(String t)
  {
    for (int i = Math.min(4, t.length() - 2); i > 1; i--)
    {
      String zh = t.substring(0, i);
      Text how = in_table(HOW_MUCH, zh, 'd');
      if ("费票钱价款".indexOf(zh.charAt(i - 1)) == -1 && (how == null || !how.writing.equals("はいくらです")))
        continue;
      Text what = _messages.thing(zh);
      String s = t.substring(i);
      Text money = (what == null) ? null : JapaneseActions.money(s.substring(JapaneseChanges.start_of(s, "大概", "只要", "要", "是", "才", "就").length()));
      if (money != null)
        return what.append("は").append(text(s.startsWith("大概") ? "だいたい" : s.startsWith("只要") || s.startsWith("才") ? "たったの" : "", 'x')).append(money)
          .append("です").with_kind('d');
    }
    return null;
  }

  /** 声音大一点, 空调开低一点, 字写大点 */
  Text adjusted(String t)
  {
    String s = JapaneseGrammar.without_end(t, "吧");
    String end = JapaneseChanges.end_of(s, "一点儿", "一点", "点儿", "点", "一些", "些");
    if (end.length() == 0)
      return null;
    String[] how = end_in(ADJUSTED, JapaneseMessages.cut(s, end));
    if (how == null)
      return null;
    String zh = JapaneseGrammar.without_start(t.substring(0, t.indexOf(how[1] + end)), "把");
    zh = zh.length() > 1 ? zh.substring(0, zh.length() - JapaneseChanges.end_of(zh, "调", "开", "放", "写", "弄", "关", "再").length()) : zh;
    Text what = in_table(ADJUSTABLE, zh, 'n');
    String does = JapanesePlans.entry(DONE_SO, zh);
    if (what == null && does != null) // 走慢点, 剪短一点
      return text("もう少[すこ]し", 'x').append(text(how[0], 'x')).append(please(JapaneseGrammar.verb_entry(does)));
    return (what == null) ? null : what.append("を").append(text("もう少[すこ]し", 'x'))
      .append(text(how[0], 'x')).append("してください").with_kind('v');
  }

  /** 把文件发我邮箱, 照片发群里 */
  Text sent_by(String t)
  {
    String[] how = end_in(SENT_BY, t);
    Text what = (how == null) ? null
      : _messages.thing(JapaneseGrammar.without_start(JapaneseMessages.cut(t, how[1]), "把"));
    return (what == null) ? null : what.append(text(how[0], 'v'));
  }

  /** 早饭吃了什么, 晚饭吃什么 */
  Text meal(String t)
  {
    String end = JapaneseChanges.end_of(t, "吃了什么", "吃的什么", "吃了啥", "吃的啥", "吃什么", "吃啥", "想吃什么", "想吃啥", "要吃什么");
    String zh = JapaneseMessages.cut(t, end);
    if (end.length() == 0 || !has(MEALS, zh))
      return null;
    return _g.noun(zh).append("は").append(text("何[なに]を食[た]べ", 'v'))
      .append(end.contains("想") ? "たいです" : end.length() > 3 ? "ました" : "ます").asking();
  }

  /** 有什么想吃的, 有没有想去的地方, 有想买的吗 */
  Text anything(String t)
  {
    String start = JapaneseChanges.start_of(t, "你有什么", "有什么", "有没有什么", "有没有", "你有", "还有什么", "还有", "有");
    String s = t.substring(start.length());
    boolean place = s.endsWith("的地方");
    s = place ? s.substring(0, s.length() - 2) : JapaneseGrammar.without_end(s, "东西");
    if (start.length() == 0 || !s.endsWith("的") || s.length() < 3 || (!start.contains("什么") && !start.contains("没")
          && !_g._question))
      return null;
    boolean want = s.startsWith("想") || s.startsWith("要");
    Text does = (want || !place) ? null : _g.verb(s.substring(0, s.length() - 1)); // 有吃饭的地方吗
    if (!want)
      return (does == null || does.asks || !does.is(JapaneseGrammar.VERB_KINDS)) ? null
        : does.append(text("所[ところ]", 'x')).append("はあります").with_kind('d').with_asks(!_g._question);
    String verb = s.substring(1, s.length() - 1);
    Text v = verb.equals("问") ? text("聞[き]く", '5') : verb.equals("说") ? text("言[い]う", '5') : _g.bare_verb(verb);
    v = (v == null && (place || verb.length() > 1)) ? _g.verb(verb) : v;
    if (v == null || v.asks)
      return null;
    boolean tells = verb.equals("问") || verb.equals("说") || verb.equals("聊") || verb.equals("帮忙");
    return text(start.startsWith("还有") ? "他[ほか]に" : "", 'x').append(text(place ? "どこか" : "何[なに]か", 'x'))
      .append(s.startsWith("想") ? JapaneseGrammar.conjugate(v, 'm').append("たい") : v)
      .append(text(place ? "所[ところ]" : tells ? "こと" : "もの", 'x')).append("はあります").with_kind('d')
      .with_asks(!_g._question);
  }

  /** 天气预报说明天有雨 */
  Text forecast(String t)
  {
    String start = JapaneseChanges.start_of(t, "天气预报说", "预报说", "天气预报显示");
    Text r = (start.length() == 0) ? null : _reports.statement(t.substring(start.length()), 0);
    Text m = (r == null) ? null : JapaneseReports.joined(r, 'q');
    return (m == null) ? null : text("天気予報[てんきよほう]によると、", 'x').append(m).append("そうです").with_kind('d');
  }
}
