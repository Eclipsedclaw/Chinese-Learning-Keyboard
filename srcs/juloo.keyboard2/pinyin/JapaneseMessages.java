package juloo.keyboard2.pinyin;

import juloo.keyboard2.pinyin.JapaneseGrammar.Text;

/** What people write to each other, which is often shorter than a sentence:
    门口见, 快周末了, 在日本买的, 走路十分钟. This completes [JapaneseGrammar],
    which explains what [said] is, and is used before its patterns. */
final class JapaneseMessages
{
  /** What is said about a place, as a statement and as a question. */
  static final String[] MEETING = {
    "见面|见|碰面|碰头|会合", "で会[あ]いましょう", "で会[あ]いますか",
    "集合", "に集合[しゅうごう]です", "に集合[しゅうごう]ですか",
    "等你们|等你|等您|等着你", "で待[ま]っています", "で待[ま]てばいいですか",
    "等我们|等我一下|等我一会儿|等我|等着我", "で待[ま]っていてください", "で待[ま]っていますか",
  };
  /** After 人. */
  static final String[] CROWD = {
    "好多|真多|好多好多", "多[おお]いですね", "很多|挺多|挺多的|蛮多|蛮多的|比较多|多", "多[おお]いです",
    "太多了|太多", "多[おお]すぎます", "特别多|非常多|超多|超级多|巨多", "すごく多[おお]いです",
    "不多|不太多|不是很多|不怎么多", "あまり多[おお]くないです", "很少|好少|真少|特别少|太少了", "少[すく]ないです",
  };
  static final String[] MEANS = {
    "走路|走过去|走过来|走着|步行|走|走路去|走路过去", "歩[ある]いて",
    "开车|开车去|开车过去|开车过来|坐车|坐车去|坐车过去", "車[くるま]で",
    "打车|打车去|打车过去|坐出租车", "タクシーで", "骑车|骑车去|骑车过去|骑自行车|骑单车", "自転車[じてんしゃ]で",
    "大概|大约|差不多", "だいたい", "还", "あと",
  };
  static final String[] HOW_LONG = {
    "要多久才能到", "要多久能到", "要多久到", "多久能到", "多久才能到", "多久到",
    "需要多久", "要多久", "得多久", "需要多长时间", "要多长时间", "多久", "多长时间",
  };
  static final String[] SOON = {
    "马上就要到", "马上就到", "马上要到", "马上到", "马上就是", "马上就", "马上要", "马上", "眼看就",
    "快要到", "快要", "快到", "快", "就要到", "就快到", "就快", "就要",
  };
  static final String[] ALREADY = {
    "都已经|已经是|已经|都到|都", "もう", "又到|又是|又", "また", "终于到|终于是|终于|总算到|总算", "やっと",
  };
  /** How the names of holidays, seasons and other days end. */
  static final String[] DAYS = {
    "节", "春天", "夏天", "秋天", "冬天", "年底", "月底", "年末", "期末", "期中", "假", "新年", "元旦",
    "除夕", "七夕", "国庆", "生日", "考试", "纪念日", "世界杯", "双十一", "圣诞", "中秋", "端午",
  };
  /** Said about what one does: 搬家很麻烦. */
  static final String DOING_IS = " 麻烦 累 难 容易 简单 重要 危险 有意思 有趣 无聊 开心 快乐 辛苦 贵 便宜 "
    + "方便 好玩 痛苦 难受 尴尬 可怕 舒服 爽 幸福 高兴 荣幸 ";
  static final String[] BEFORE_ADJECTIVES = {
    "真的很", "真的好", "真的太", "真的", "还是很", "也很", "都很", "不太", "不是很", "有点", "有点儿", "还挺", "挺",
    "特别", "非常", "比较", "最", "更", "超级", "超", "很", "好", "真", "太", "不", "又", "也", "还",
  };
  /** What one is happy about: 收到你的礼物很开心. */
  static final String[] GLAD = {
    "见到", "认识", "收到", "听到", "看到", "知道", "遇到",
  };
  /** Words that are about a thing and not another thing: ほかの色. */
  static final String QUALITIES = " 颜色 款式 尺码 尺寸 口味 味道 型号 时间 样式 牌子 ";
  static final String CONTAINERS = " 冰箱 包 书包 口袋 抽屉 袋子 盒子 箱子 锅 微波炉 烤箱 柜子 衣柜 钱包 行李箱 "
    + "后备箱 杯子 瓶子 信封 洗衣机 背包 兜 垃圾桶 ";
  static final String[] CHANGED = {
    "延期了|推迟了|延后了|改期了", "延期[えんき]になりました", "提前了", "早[はや]まりました",
    "延误了|晚点了", "遅[おく]れています", "取消了|被取消了", "中止[ちゅうし]になりました",
  };
  /** What is cancelled by someone, unlike an event. */
  static final String[] CANCELLED = {
    "航班", "飞机", "火车", "高铁", "票", "订单", "预约", "预订", "酒店", "房间", "约会", "行程", "外卖",
  };
  static final String FOOD = " 饭 菜 饭菜 汤 面 粥 咖啡 茶 奶茶 牛奶 饺子 披萨 包子 豆浆 早饭 午饭 晚饭 早餐 午餐 "
    + "晚餐 外卖 拉面 面条 炒饭 烤肉 薯条 ";
  /** After 身体. */
  static final String[] HEALTH = {
    "好|还好|怎么样|好不好|还好吧", "お元気[げんき]です", "很好|挺好|挺好的|不错", "元気[げんき]です",
    "不好|不行|不舒服", "体[からだ]の具合[ぐあい]が良[よ]くないです",
    "不太好|不太舒服|有点不舒服", "体[からだ]の調子[ちょうし]があまり良[よ]くないです",
  };
  /** One asks what comes after these: 放假干什么. */
  static final String EVENTS = " 放假 下班 下课 放学 毕业 退休 考完试 吃完饭 下班后 下课后 放学后 放假后 毕业后 ";
  static final String AT_SCHOOL = " 数学 物理 化学 生物 历史 地理 体育 音乐 美术 编程 口语 听力 语法 发音 写作 ";
  static final String[] INFORMATION = {
    "手机号码|手机号|电话号码|电话|号码", "電話番号[でんわばんごう]", "地址|住址", "住所[じゅうしょ]",
    "邮箱地址|邮箱号|邮箱", "メールアドレス", "密码", "パスワード", "联系方式", "連絡先[れんらくさき]",
    "名字", "名前[なまえ]", "生日", "誕生日[たんじょうび]", "账号|帐号", "アカウント", "微信号|微信", "WeChat",
  };
  static final String[] ASKED_FOR = {
    "给我一下|给我|告诉我一下|告诉我|说一下|给一下|报一下", "を教[おし]えてください",
    "发我一下|发给我一下|发给我|发我|发一下|发过来", "を送[おく]ってください",
    "是多少|多少|是什么", "を教[おし]えてください", // Only 微信
  };
  /** At the end of 在日本买的. 我看到的 is what I saw. */
  static final String DONE = "买做写画拍来去说选点订借租学教修弄拿带寄发换找到送给定挑搬请";
  /** Before 来的: 我妈寄来的. */
  static final String[] SENT = {
    "寄", "送[おく]って", "送", "届[とど]けて", "带", "持[も]ってきて", "买", "買[か]ってきて", "拿", "持[も]ってきて",
  };
  /** Small amounts: 再坐会儿. */
  static final String[] A_LITTLE = { "一会儿", "一会", "会儿", "一点儿", "一点", "点儿", "点" };

  final JapaneseGrammar _g;

  JapaneseMessages(JapaneseGrammar g) { _g = g; }

  /** Returns [null] if it's not one of these messages. */
  Text find(String t, int said)
  {
    if (t.length() < 2)
      return null;
    // Said about someone else
    boolean other = (said & (JapaneseGrammar.SOMEONE | JapaneseGrammar.NOUN)) != 0;
    Text r = meeting(t, other, said);
    if (r == null && said == 0)
      r = it_is_there(t);
    if (r == null)
      r = crowd(t);
    if (r == null)
      r = takes(t);
    if (r == null && t.endsWith("了"))
      r = finished(t);
    if (r == null)
      r = weight(t);
    if (r == null && said != 0 && (said & (JapaneseGrammar.THING | JapaneseGrammar.PLACE)) == 0)
      r = school_year(t);
    if (r == null)
      r = health(t);
    if (r == null)
      r = what_then(t, said);
    if (r == null)
      r = looks(t, said, other);
    if (r == null)
      r = just_done(t);
    if (r == null)
      r = other_ones(t);
    if (r == null)
      r = choice(t);
    if (r == null)
      r = skill(t);
    if (r == null && !other)
      r = said_to_you(t, said);
    if (r == null)
      r = told_how(t, said);
    if (r == null && (said & JapaneseGrammar.LISTENER) == 0 && !other)
      r = about_doing(t, said);
    return r;
  }

  /** With 了 at the end. */
  Text finished(String t)
  {
    Text r = soon(t);
    if (r == null)
      r = already(t);
    if (r == null)
      r = left_behind(t);
    if (r == null)
      r = changed_plan(t);
    if (r == null)
      r = gone_cold(t);
    return r;
  }

  /** Requests and suggestions. */
  Text said_to_you(String t, int said)
  {
    Text r = put(t, said);
    if (r == null)
      r = shall_i(t);
    if (r == null)
      r = brought(t);
    if (r != null || (said & JapaneseGrammar.NOT_YOU) != 0)
      return r;
    r = information(t);
    if (r == null)
      r = request(t);
    if (r == null)
      r = more(t);
    return r;
  }

  static Text text(String s, char kind) { return JapaneseGrammar.text(s, kind); }

  static String cut(String t, String end) { return t.substring(0, t.length() - end.length()); }

  /** The translation of a word that one of the lines of a table contains. */
  static Text in_table(String[] table, String word, char kind)
  {
    for (int i = 0; i < table.length; i += 2)
      if (JapaneseGrammar.is_named(table[i], word))
        return text(table[i + 1], kind);
    return null;
  }

  static boolean has(String words, String t) { return words.contains(" " + t + " "); }

  /** Something that isn't living. */
  Text thing(String t)
  {
    Text r = (t.length() == 0 || JapaneseGrammar.is_living(t)
        || JapaneseGrammar.is_person(t)) ? null : _g.noun(t);
    return (r == null || r.asks) ? null : r;
  }

  /** A place where one can go or where things are. */
  Text place(String t)
  {
    if (t.equals("楼下"))
      return text("下[した]", 'n');
    Text r = (t.length() == 0 || JapaneseGrammar.is_living(t)) ? null : _g.place(t);
    return (r == null || (r.asks ? r.reading.startsWith("ど") : _g.is_location(t))) ? r : null;
  }

  /** 门口见, 八点在学校集合, 我在车站等你 */
  Text meeting(String t, boolean other, int said)
  {
    if (t.equals("集合") && (said & (JapaneseGrammar.TIME | JapaneseGrammar.ADVERB)) != 0)
      return text("集合[しゅうごう]です", 'd');
    for (int i = 0; i < MEETING.length; i += 3)
      for (String s : JapaneseGrammar.names(MEETING[i]))
      {
        String where = t.endsWith(s) ? JapaneseGrammar.without_start(cut(t, s), "在") : "";
        Text place = where.equals("法庭上") || where.equals("网上") ? _g.noun(cut(where, "上")) : null;
        Text hall = where.endsWith("上") ? _g.lookup(cut(where, "上")) : null; // 街上
        if (place == null)
          place = (hall != null && hall.kind == 'l') ? hall : place(where);
        if (place == null || (other && i < 6))
          continue;
        boolean asks = place.asks || _g._question;
        if (!asks && other)
          return place.append(text("で待[ま]っています", 'v'));
        return place.append(text(MEETING[asks ? i + 2 : i + 1], i < 6 ? 'd' : 'v'))
          .with_asks(asks);
      }
    return null;
  }

  /** 在桌子上, 在包里: that's where a thing is, people are at other places. */
  Text it_is_there(String t)
  {
    String where = JapaneseGrammar.without_start(t, "在");
    String in = JapaneseGrammar.without_end(where, "里");
    String on = JapaneseGrammar.without_end(where, "上");
    Text r = (where.length() < t.length() && ((in.length() < where.length() && has(CONTAINERS, in))
          || (on.length() < where.length() && has(" 桌 桌子 架子 书架 柜子 茶几 书桌 ", on))))
      ? _g.noun(where) : null;
    return (r == null) ? null : r.append("にあります").with_kind('d');
  }

  /** 食堂人好多 is about the place and not about some people. */
  Text crowd(String t)
  {
    int i = t.indexOf('人');
    Text many = (i == -1) ? null : in_table(CROWD, t.substring(i + 1), 'd');
    if (many == null)
      return null;
    many = text("人[ひと]が", 'x').append(many);
    String where = t.substring(0, i);
    if (i == 0)
      return many;
    Text place = (_g.contains(where + "人") || JapaneseGrammar.is_beginning(where)) ? null
        : thing(where);
    return (place == null) ? null : place.append("は").append(many);
  }

  /** 从这里到车站走路: ここから駅まで歩いて. Returns [null] if there is anything
      else. */
  Text way(String t)
  {
    if (t.length() == 0)
      return text("", 'x');
    for (int i = t.length(); i > 0; i--)
    {
      Text part = way_part(t.substring(0, i));
      Text rest = (part == null) ? null : way(t.substring(i));
      if (rest != null)
        return part.append(rest);
    }
    return null;
  }

  Text way_part(String t)
  {
    Text r = in_table(MEANS, t, 'x');
    if (r != null || t.length() < 2)
      return r;
    char c = t.charAt(0);
    String rest = t.substring(1);
    if (c == '坐' || c == '搭')
    {
      for (String s : new String[]{ "过去", "过来", "去", "来" })
        rest = JapaneseGrammar.without_end(rest, s);
      r = (JapaneseGrammar.is_vehicle(rest) || rest.endsWith("号线")) ? thing(rest) : null;
      return (r == null) ? null : r.append("で");
    }
    r = ("从离到去".indexOf(c) == -1) ? null : place(rest);
    return (r == null || r.asks) ? null : r.append((c == '从' || c == '离') ? "から" : "まで");
  }

  /** 走路要多久, 到学校要二十分钟, 坐地铁半小时 */
  Text takes(String t)
  {
    for (String s : HOW_LONG)
      if (t.endsWith(s))
      {
        String what = cut(t, s);
        Text way = (what.length() == 0) ? null : way(what);
        if (way != null)
          return way.append(text(s.endsWith("到") ? "どのくらいで着[つ]きますか" : "どのくらいかかりますか",
                'd')).asking();
        Text v = (what.length() < 2 || s.startsWith("多") || s.endsWith("到")) ? null
            : _g.verb(what);
        return (v == null || v.asks) ? null
          : v.append("のに").append(text("どのくらいかかりますか", 'd')).asking();
      }
    boolean arrives = false;
    for (String s : new String[]{ "就能到", "就到了", "就到", "能到", "到" })
      if (!arrives && t.endsWith(s))
      {
        arrives = true;
        t = cut(t, s);
      }
    boolean around = t.endsWith("左右");
    t = JapaneseGrammar.without_end(t, "左右");
    for (int i = 1; i < t.length() - 1; i++)
    {
      Text time = JapaneseGrammar.amount(t.substring(i));
      if (time == null)
        continue;
      if (time.asks || !(time.writing.endsWith("分") || time.writing.endsWith("間")
            || time.writing.endsWith("間半") || time.writing.endsWith("日")))
        return null;
      String what = t.substring(0, i);
      boolean needs = false;
      for (String s : new String[]{ "只需要", "需要", "只要", "要", "得" })
        if (!needs && what.endsWith(s))
        {
          needs = true;
          what = cut(what, s);
        }
      Text way = (what.length() < 2) ? null : way(what);
      if (way == null || way.writing.equals("だいたい"))
        return null;
      return way.append(time).append(around ? "くらい" : "").append(text(arrives ? "で着[つ]きます" : needs ? "かかります" : "です",
            'd'));
    }
    return null;
  }

  /** 周末, 三点, 中秋节: when something is. */
  Text day(String t)
  {
    Text r = JapaneseGrammar.beginning(t);
    if (r != null)
      return JapaneseGrammar.is_clock(r) ? r.drop(1) : (r.kind == 't') ? r : null;
    for (String s : DAYS)
      if (t.endsWith(s))
        return thing(t);
    return null;
  }

  /** 快周末了, 快三点了, 快一年了 */
  Text soon(String t)
  {
    for (String s : SOON)
    {
      if (!t.startsWith(s) || t.length() < s.length() + 2)
        continue;
      String zh = t.substring(s.length(), t.length() - 1);
      Text when = day(zh);
      if (when != null)
        return text("もうすぐ", 'x').append(when).append("です").with_kind('d');
      int age = JapaneseNumbers.parse(zh); // 快三十了
      Text amount = JapaneseGrammar.amount((age >= 10 && age <= 100) ? zh + "岁" : zh);
      if (amount != null && !amount.asks)
        return text("もうすぐ", 'x').append(becoming(amount));
    }
    return null;
  }

  /** 三年になります */
  static Text becoming(Text amount)
  {
    if (amount.writing.endsWith("日間"))
      amount = amount.drop(1, 2);
    return amount.append("になります").with_kind('d');
  }

  /** 都十二点了, 又周一了, 终于周末了 */
  Text already(String t)
  {
    for (int i = 0; i < ALREADY.length; i += 2)
      for (String s : JapaneseGrammar.names(ALREADY[i]))
      {
        if (!t.startsWith(s) || t.length() < s.length() + 3)
          continue;
        String zh = t.substring(s.length(), t.length() - 1);
        Text when = day(zh);
        if (when != null)
          return text(ALREADY[i + 1], 'x').append(when).append("です").with_kind('d');
        Text amount = (i == 0) ? JapaneseGrammar.amount(zh) : null;
        if (amount != null && !amount.asks && "間年月日".indexOf(
              amount.writing.charAt(amount.writing.length() - 1)) != -1)
          return text("もう", 'x').append(becoming(amount));
      }
    return null;
  }

  /** 瘦了三斤: 斤 is half a kilogram. */
  static Text weight(String t)
  {
    String s = JapaneseGrammar.without_end(t, "了");
    if (s.length() < 4 || "瘦胖重轻".indexOf(s.charAt(0)) == -1 || s.charAt(1) != '了'
        || !s.endsWith("斤"))
      return null;
    boolean kilograms = s.endsWith("公斤");
    int n = JapaneseNumbers.parse(s.substring(2, s.length() - (kilograms ? 2 : 1)));
    return (n == -1) ? null : lost(n * (kilograms ? 2 : 1), "瘦轻".indexOf(s.charAt(0)) != -1);
  }

  /** [halves] is the weight in 斤. */
  static Text lost(int halves, boolean thinner)
  {
    Text kg = (halves == 1) ? text("五百[ごひゃく]グラム", 'n')
      : JapaneseNumbers.number(halves / 2).append("キロ");
    if (halves > 1 && halves % 2 == 1)
      kg = kg.append(text("半[はん]", 'n'));
    return kg.append(text(thinner ? "痩[や]せました" : "太[ふと]りました", 'v'));
  }

  /** 我大三了, 他今年高一, 我读研二 */
  Text school_year(String t)
  {
    String s = JapaneseGrammar.without_end(t, "了");
    Text r = _g.lookup((s.length() > 2 && "读上".indexOf(s.charAt(0)) != -1) ? s.substring(1) : s);
    return (r == null || !r.writing.endsWith("年生")) ? null
      : r.append(s.equals(t) ? "です" : "になりました").with_kind('d');
  }

  /** 爷爷身体好吗, 我妈身体不太好 */
  Text health(String t)
  {
    int i = t.indexOf("身体");
    Text how = (i == -1) ? null : in_table(HEALTH, t.substring(i + 2), 'd');
    if (how == null || (t.endsWith("好") && !_g._question && !t.endsWith("很好")
          && !t.endsWith("不好") && !t.endsWith("不太好")))
      return null;
    String zh = JapaneseGrammar.without_end(t.substring(0, i), "的");
    if (i == 0 || has(" 你 您 你们 我 ", zh))
      return how;
    Text who = (JapaneseGrammar.is_living(zh) || JapaneseGrammar.is_person(zh)) ? _g.noun(zh) : null;
    return (who == null || who.asks) ? null : who.append("は").append(how);
  }

  /** 周末干什么, 放假去哪儿, 下课以后做什么 */
  Text what_then(String t, int said)
  {
    for (String s : new String[]{ "干什么", "做什么", "干嘛", "干啥", "做啥", "去哪儿", "去哪里", "去哪" })
    {
      if (!t.endsWith(s))
        continue;
      Text what = text(s.startsWith("去") ? "どこへ行[い]きます" : "何[なに]をします", 'v').asking();
      if (t.length() == s.length())
      {
        if (said == 0 || s.startsWith("去") || (said & JapaneseGrammar.ASKED) != 0)
          return null;
        boolean now = (said & JapaneseGrammar.LISTENER) != 0 && (said & JapaneseGrammar.TIME) == 0
          && s.startsWith("干"); // 你干什么
        return now ? text("何[なに]をしているんです", 'd').asking()
          : _g.is_about_me(said) ? text("何[なに]をすればいいです", 'd').asking() : what;
      }
      String zh = cut(t, s);
      Text v = has(EVENTS, zh) ? _g.clause_verb(JapaneseGrammar.without_end(zh, "后")) : null;
      return (v == null) ? null : JapaneseGrammar.conjugate(v, 'a').append("ら").append(what);
    }
    return null;
  }

  /** 手机忘在家里了, 包落车上了 */
  Text left_behind(String t)
  {
    for (String s : new String[]{ "忘记在", "忘在", "落在", "丢在", "掉在", "忘", "落" })
    {
      int i = t.indexOf(s);
      String where = (i == -1) ? "" : t.substring(i + s.length(), t.length() - 1);
      if (where.endsWith("里") && _g.is_location(cut(where, "里")))
        where = cut(where, "里");
      Text place = (i == -1) ? null : place(where);
      if (place == null || place.asks)
        continue;
      String zh = JapaneseGrammar.without_start(t.substring(0, i), "把");
      if (zh.equals("东西"))
        return place.append(text("に忘[わす]れ物[もの]をしました", 'v'));
      Text what = (zh.length() == 0) ? text("", 'x') : thing(zh);
      if (what == null)
        return null;
      if (zh.length() > 0)
        what = what.append("を");
      return what.append(place).append(text(s.startsWith("丢") ? "でなくしました"
            : s.startsWith("掉") ? "に落[お]としました" : "に忘[わす]れました", 'v'));
    }
    return null;
  }

  /** 会议临时取消了, 比赛延期了 */
  Text changed_plan(String t)
  {
    for (int i = 0; i < CHANGED.length; i += 2)
      for (String s : JapaneseGrammar.names(CHANGED[i]))
      {
        if (!t.endsWith(s) || t.length() == s.length())
          continue;
        String zh = cut(t, s);
        Text adverb = text("", 'x');
        for (String a : new String[]{ "已经", "临时", "突然", "又" })
          if (zh.endsWith(a) && zh.length() > a.length())
          {
            adverb = JapaneseGrammar.beginning(a.equals("临时") ? "突然" : a);
            adverb = (adverb == null) ? text("もう", 'x') : adverb;
            zh = cut(zh, a);
          }
        Text what = thing(zh);
        if (what == null)
          return null;
        Text r = text(CHANGED[i + 1], 'v');
        if (s.contains("取消"))
          for (String c : CANCELLED)
            if (zh.endsWith(c))
              r = text("キャンセルになりました", 'v');
        if (s.contains("取消") && zh.endsWith("课"))
          r = text("休講[きゅうこう]になりました", 'v');
        return what.append(_g._question ? "は" : "が").append(adverb).append(r);
      }
    return null;
  }

  /** 饭凉了, 咖啡快凉了 */
  Text gone_cold(String t)
  {
    for (String s : new String[]{ "快要凉了", "快凉了", "要凉了", "已经凉了", "都凉了", "凉了", "冷了" })
      if (t.endsWith(s))
      {
        String zh = cut(t, s);
        Text what = zh.equals("水") ? text("お湯[ゆ]", 'n') : has(FOOD, zh) ? _g.noun(zh) : null;
        return (what == null) ? null : what.append("が").append(text(
              "快要".indexOf(s.charAt(0)) != -1 ? "冷[さ]めてしまいますよ" : "冷[さ]めました", 'v'));
      }
    return null;
  }

  /** 她长得很漂亮, 他像爸爸 */
  Text looks(String t, int said, boolean other)
  {
    boolean grown = t.startsWith("长得") && t.length() > 3;
    String s = grown ? t.substring(2) : t;
    int i = s.indexOf('像');
    String how = (i == -1) ? "" : s.substring(0, i);
    if (i != -1 && i < s.length() - 1 && (grown || said != 0 || (i > 0 && !how.equals("就")))
        && "这那".indexOf(s.charAt(i + 1)) == -1
        && (i == 0 || has(" 很 真 太 特别 有点 最 更 就 ", how)))
    {
      String who = s.substring(i + 1);
      who = who.endsWith("了") && who.length() > 1 ? cut(who, "了") : who;
      boolean person = JapaneseGrammar.is_person(who) || JapaneseGrammar.FAMILY.containsKey(who)
        || JapaneseGrammar.FAMILY.containsKey(who.substring(1))
        || JapaneseNames.is_name(who);
      Text n = person ? _g.noun(who, !other) : null;
      return (n == null || n.asks) ? null : n.append("に")
        .append(how.equals("有点") ? "ちょっと" : how.length() > 0 && !how.equals("就") ? "よく" : "")
        .append(text("似[に]ています", 'v'));
    }
    return grown ? _g.with_pattern(s, said | JapaneseGrammar.SOMEONE, "a", null) : null;
  }

  /** 刚洗完澡, 跑完步了: the object is a part of the word. */
  Text just_done(String t)
  {
    int i = t.indexOf('完');
    boolean just = t.charAt(0) == '刚';
    if (i < 1 || i == t.length() - 1 || !(just || t.endsWith("了")))
      return null;
    String verb = t.substring(!just ? 0 : t.startsWith("刚刚") || t.startsWith("刚才") ? 2 : 1, i)
      + JapaneseGrammar.without_end(t.substring(i + 1), "了");
    Text v = (just || _g.lookup(verb) != null) ? _g.verb(verb) : null;
    return (v == null || v.asks) ? null : just
      ? JapaneseGrammar.conjugate(v, 'a').append("ところです").with_kind('v')
      : JapaneseGrammar.conjugate(v, 'm').append(text("終[お]わりました", 'v'));
  }

  /** 还有别的颜色吗, 没有别的办法了 */
  Text other_ones(String t)
  {
    for (String s : new String[]{ "还有没有", "有没有", "还有", "没有", "有", "没" })
    {
      if (!t.startsWith(s))
        continue;
      String what = t.substring(s.length());
      String start = "";
      for (String o : new String[]{ "别的", "其他的", "其它的", "其他", "其它" })
        if (start.length() == 0 && what.startsWith(o))
          start = o;
      boolean no = s.startsWith("没");
      boolean asks = s.endsWith("有没有") || _g._question;
      what = what.substring(start.length());
      if (no && what.endsWith("了"))
        what = cut(what, "了");
      if (start.length() == 0 || what.length() == 0 || (s.equals("还有") && !asks))
        return null;
      boolean people = what.equals("人");
      if (people || has(" 事 事儿 事情 东西 ", what))
        return text("ほかに" + (people ? "誰[だれ]" : "何[なに]") + (no ? "も" : "か")
            + (people ? "い" : "あり") + (no ? "ません" : "ます"), 'd')
          .with_asks(s.endsWith("有没有"));
      Text n = _g.noun(what);
      if (n == null || n.asks)
        return null;
      String be = JapaneseGrammar.is_living(what) ? "い" : "あり";
      n = text("ほか", 'x').append(has(QUALITIES, what) ? "の" : "に").append(n);
      return n.append((asks || no) ? "は" : "が").append(be).append(no ? "ません" : "ます")
        .with_kind('d').with_asks(s.endsWith("有没有"));
    }
    return null;
  }

  /** 茶还是咖啡, 喝茶还是咖啡, 今天去还是明天去 */
  Text choice(String t)
  {
    int i = t.indexOf("还是");
    if (i < 1 || i + 2 >= t.length() || t.endsWith("好") || t.endsWith("吧"))
      return null;
    String a = JapaneseGrammar.without_start(t.substring(0, i), "是");
    String b = JapaneseGrammar.without_start(t.substring(i + 2), "是");
    Text first = a.equals(b) ? null : option(a);
    Text second = option(b);
    if (first != null && first.kind == 'v' && (second == null || second.kind != 'v'))
      second = option(a.substring(0, 1) + b); // 喝茶还是咖啡
    return (first == null || second == null || first.kind != second.kind) ? null
      : first.append("か、").append(second).append("か").with_kind('p').asking();
  }

  /** The kind is different if the options can't be compared: 他还是学生. */
  Text option(String t)
  {
    if (t.equals("不") || t.length() == 0)
      return null;
    Text r = day(t);
    if (r != null)
      return r.append("です").with_kind('t');
    if (t.endsWith("的") && t.length() > 1)
    {
      r = _g.adjective(cut(t, "的"));
      if (r == null)
        r = JapaneseGrammar.COLORS.get(cut(t, "的"));
      return (r == null) ? null : JapaneseGrammar.conjugate(r, r.is("ia") ? 'r' : 'd')
        .append("ほうです").with_kind('o');
    }
    boolean person = JapaneseGrammar.is_person(t) || JapaneseNames.is_name(t);
    r = (JapaneseGrammar.is_living(t) && !person && !has(" 男孩 女孩 男生 女生 男的 女的 儿子 女儿 猫 狗 ", t))
        ? null : _g.noun(t);
    if (r != null)
      return r.asks ? null : r.append("です")
        .with_kind(person ? 'm' : _g.is_location(t) ? 'l' : 'n');
    for (int i = Math.min(JapaneseGrammar.MAX_BEGINNING, t.length() - 1); i > 0; i--)
    {
      Text when = day(t.substring(0, i));
      Text then = (when == null) ? null : action(t.substring(i));
      Text start = (then == null) ? null : JapaneseGrammar.beginning(t.substring(0, i));
      if (then != null)
        return (start == null || JapaneseGrammar.is_clock(start) ? when.append("に") : JapaneseGrammar.with_ni(when))
          .append(then); // 教师节去, 周六去
    }
    return action(t);
  }

  Text action(String t)
  {
    boolean no = t.charAt(0) == '不' && t.length() > 1;
    Text v = _g.verb(no ? t.substring(1) : t);
    if (v == null)
      v = _g.bare_verb(no ? t.substring(1) : t);
    return (v == null || v.asks) ? null
      : JapaneseGrammar.conjugate(v, 'm').append(no ? "ません" : "ます").with_kind('v');
  }

  /** 英语不好 is not about English. */
  Text skill(String t)
  {
    for (String s : new String[]{ "不太好", "不好", "很差", "不太行", "不行", "很烂", "特别好", "非常好", "挺好的",
          "挺好", "很好", "真好", "不错", "很厉害", "真厉害", "很棒" })
    {
      if (!t.endsWith(s) || t.length() < s.length() + 2)
        continue;
      String zh = cut(t, s);
      for (String you : new String[]{ "你的", "您的", "我的", "你", "您", "我" })
        zh = JapaneseGrammar.without_start(zh, you);
      boolean language = zh.endsWith("语") || zh.endsWith("文");
      Text n = (language || has(AT_SCHOOL, zh)) ? _g.noun(zh) : null;
      boolean bad = "不很".indexOf(s.charAt(0)) != -1 && "好行差烂".indexOf(s.charAt(s.length() - 1)) != -1
        && !s.equals("很好");
      return (n == null || n.asks || zh.equals("作文")) ? null
        : n.append("が").append(text(bad ? "苦手[にがて]です" : language ? "上手[じょうず]です"
              : "得意[とくい]です", 'd'));
    }
    return null;
  }

  /** 钥匙放桌上了, 放冰箱里, 你放哪儿了 */
  Text put(String t, int said)
  {
    int i = t.indexOf('放');
    if (i == -1 || i == t.length() - 1)
      return null;
    String where = t.substring(i + 1);
    boolean done = where.endsWith("了") && !where.endsWith("就行了") && !where.endsWith("就好了")
      && !where.endsWith("就可以了");
    for (String s : new String[]{ "就行了", "就好了", "就可以了", "就行", "就好", "就可以", "吧", "了" })
      if (where.endsWith(s) && where.length() > s.length())
      {
        where = cut(where, s);
        break;
      }
    boolean inside = where.startsWith("进") && where.length() > 1;
    for (String s : new String[]{ "在", "到", "进" })
      where = JapaneseGrammar.without_start(where, s);
    inside = inside || has(CONTAINERS, JapaneseGrammar.without_end(where, "里"));
    Text place = inside ? thing(JapaneseGrammar.without_end(where, "里")) : place(where);
    if (where.startsWith("心"))
      return null; // 放心里
    String zh = t.substring(0, i);
    boolean moved = zh.startsWith("把");
    zh = moved ? zh.substring(1) : zh;
    Text what = (zh.length() == 0) ? text("", 'x') : thing(zh);
    if (place == null || what == null || (moved && zh.length() == 0))
      return null;
    if (zh.length() > 0)
      what = what.append(moved ? "を" : "は");
    boolean told = !done && !place.asks && !_g._question && (said & JapaneseGrammar.NOT_YOU) == 0;
    return what.append(place).append(text(inside
          ? "に入[い]れ" + (told ? "てください" : done ? "ました" : "ます")
          : "に置[お]" + (told ? "いてください" : done ? "きました" : "きます"), 'v'))
      .with_asks(place.asks);
  }

  /** 要我帮你拿吗: shall I. */
  Text shall_i(String t)
  {
    if (!_g._question || !(t.startsWith("要我") || t.startsWith("用我") || t.startsWith("需要我")))
      return null;
    String what = t.substring(t.indexOf('我') + 1);
    Text v = (what.length() < 2) ? null : _g.verb(what);
    if (v == null && (what.startsWith("帮你") || what.startsWith("给你")) && what.length() > 2)
      v = _g.verb(what.substring(2));
    if (v == null)
      return null;
    if (v.asks && v.writing.startsWith("何を")) // 要我买什么吗
      v = text("何[なに]か", 'x').append(new Text(v.writing.substring(2), v.reading.substring(3),
            v.kind, false));
    if (v.asks)
      return null;
    for (String s : new String[]{ "あなたを", "あなたに" })
      if (v.writing.startsWith(s))
        v = new Text(v.writing.substring(4), v.reading.substring(4), v.kind, false);
    return JapaneseGrammar.conjugate(v, 'm').append("ましょうか").with_kind('v');
  }

  /** 带身份证了吗, 帮我带杯咖啡 */
  Text brought(String t)
  {
    if (t.startsWith("帮我带") && t.length() > 3)
    {
      String zh = t.substring(3);
      String what = _g.strip_quantity(zh);
      Text n = thing(what);
      return (n == null) ? null : n.append("を").append(text(
            (what.length() < zh.length() || has(FOOD, what)) ? "買[か]ってきてもらえますか"
            : "持[も]ってきてもらえますか", 'v')).asking();
    }
    if (!_g._question || !t.endsWith("了"))
      return null;
    String zh = (t.charAt(0) == '带') ? t.substring(1, t.length() - 1)
      : t.endsWith("带了") ? cut(t, "带了") : "";
    Text n = thing(zh);
    return (n == null) ? null : n.append("は").append(text("持[も]ちました", 'v'));
  }

  /** 把你电话给我, 地址发我 */
  Text information(String t)
  {
    for (int i = 0; i < ASKED_FOR.length; i += 2)
      for (String s : JapaneseGrammar.names(ASKED_FOR[i]))
      {
        if (!t.endsWith(s) || t.length() == s.length())
          continue;
        String zh = JapaneseGrammar.without_start(cut(t, s), "把");
        for (int j = 0; j < INFORMATION.length; j += 2)
          for (String word : JapaneseGrammar.names(INFORMATION[j]))
          {
            if (!zh.endsWith(word))
              continue;
            String who = JapaneseGrammar.without_end(cut(zh, word), "的");
            Text owner = (who.length() == 0 || has(" 你 您 你们 ", who)) ? text("", 'x')
              : JapaneseGrammar.is_living(who) || JapaneseGrammar.is_person(who) ? _g.noun(who)
              : null;
            if (owner == null || owner.asks)
              return null;
            if (owner.writing.length() > 0)
              owner = owner.append("の");
            if ((i == ASKED_FOR.length - 2 && !word.startsWith("微信"))
                || (word.equals("电话") && who.length() == 0 && s.startsWith("给")))
              return null; // 你电话多少, 把电话给我
            Text what = word.startsWith("微信") ? _g.noun("微信") : text(INFORMATION[j + 1], 'n');
            return owner.append(what).append(text(ASKED_FOR[i + 1], 'v'));
          }
        return null;
      }
    return null;
  }

  /** 灯关一下, 手机借我用一下 */
  Text request(String t)
  {
    for (String s : new String[]{ "借我用一下", "借我看一下", "借我一下", "借我用用", "借我看看", "借我用", "借我看", "借我", "借给我",
        "借用一下", "借一下", "借下" })
      if (t.endsWith(s) && t.length() > s.length())
      {
        Text what = thing(JapaneseGrammar.without_start(cut(t, s), "把"));
        return (what == null) ? null : what.append("を").append(text("貸[か]してください", 'v'));
      }
    String s = t.endsWith("一下吧") ? cut(t, "一下吧") : t.endsWith("一下") ? cut(t, "一下") : "";
    for (int i = s.length() - 1; i > 0 && i >= s.length() - 2; i--)
    {
      String zh = s.substring(0, i);
      Text what = thing(zh);
      Text v = (what == null || zh.charAt(0) == '把') ? null
          : JapaneseGrammar.object_verb(s.substring(i), zh);
      v = (v != null) ? what.append(v) : (what == null) ? null : _g.verb(s.substring(i) + zh);
      if (v != null && !v.asks && v.writing.contains("を"))
        return JapaneseGrammar.conjugate(v, 't').append("ください").with_kind('v');
    }
    return null;
  }

  /** 再坐会儿, 多吃点水果 */
  Text more(String t)
  {
    char c = t.charAt(0);
    if (c == '再' || (c == '多' && t.endsWith("会儿")))
      for (String s : A_LITTLE)
        if (t.endsWith(s))
        {
          String zh = t.substring(1, t.length() - s.length());
          if (zh.equals("来"))
            return text("もう少[すこ]しください", 'v');
          Text v = (zh.length() == 0 || zh.length() > 2) ? null : _g.verb(zh);
          if (v == null && zh.length() > 0 && zh.length() < 3)
            v = _g.bare_verb(zh);
          if (v == null && zh.length() > 0 && zh.length() < 3)
            v = _g.lookup(zh);
          return (v == null || v.asks || !v.is(JapaneseGrammar.VERB_KINDS)) ? null
            : text("もう少[すこ]し" + (c == '多' ? "長[なが]く" : ""), 'x')
              .append(JapaneseGrammar.conjugate(v, 't'))
              .append("ください").with_kind('v');
        }
    int i = t.indexOf('点');
    if (c != '多' || i < 2 || i > 3 || i == t.length() - 1)
      return null;
    String zh = t.substring(i + (t.startsWith("点儿", i) ? 2 : 1));
    Text what = (zh.length() == 0) ? null : thing(zh);
    Text v = (what == null) ? null : JapaneseGrammar.object_verb(t.substring(1, i), zh);
    return (v == null || !v.writing.startsWith("を")) ? null : what.append("をたくさん")
      .append(JapaneseGrammar.conjugate(new Text(v.writing.substring(1), v.reading.substring(1),
              v.kind, false), 't')).append("ください").with_kind('v');
  }

  /** 在日本买的, 我妈做的, 坐地铁来的: how, where or by whom it was done. */
  Text told_how(String t, int said)
  {
    boolean is = t.startsWith("是") && t.length() > 3;
    String s = is ? t.substring(1) : t;
    int n = s.length() - 2; // Of the last verb
    if (n < 0 || !s.endsWith("的") || DONE.indexOf(s.charAt(n)) == -1
        || (n == 0 && (said & (JapaneseGrammar.TIME | JapaneseGrammar.ASKED)) == 0))
      return null;
    String verb = s.substring(n, n + 1);
    String how = s.substring(0, n);
    boolean made = verb.equals("做");
    boolean from = s.startsWith("在") || s.startsWith("从"); // 在哪儿找到的
    if ((verb.equals("到") && !from) || _g._line.contains("现在") || how.equals("什么")
        || how.endsWith("听") || (n == 0 && (made || "来去到".contains(verb))
          && (said & JapaneseGrammar.ASKED) != 0))
      return null;
    Text v = null;
    Text who = null;
    Text way = (n > 1 && "来去".contains(verb)) ? way(how) : null;
    if (way != null) // 走路来的
      return way.append(text((verb.equals("来") ? "来[き]" : "行[い]き") + "ました", 'v'));
    if (n > 1 && verb.equals("来"))
      for (int i = 0; i < SENT.length; i += 2)
        if (how.endsWith(SENT[i]) && JapaneseGrammar.is_living(cut(how, SENT[i])))
        {
          who = _g.noun(cut(how, SENT[i]));
          return (who == null || who.asks) ? null
            : who.append("が").append(text(SENT[i + 1] + "くれました", 'v'));
        }
    if (n > 0 && "来去到".indexOf(verb) == -1
        && (JapaneseGrammar.is_living(how) || JapaneseGrammar.is_person(how) || how.equals("别人")))
    {
      who = _g.noun(how);
      if (who == null || who.asks)
        return null;
      if (verb.equals("给") || verb.equals("送"))
        return (how.equals("我")) ? null : (how.equals("别人") ? text("人[ひと]", 'n') : who).append(
            text(_g._question ? "にもらったんです" : "にもらいました", _g._question ? 'd' : 'v'));
      who = who.append("が");
    }
    else if (verb.equals("给") || verb.equals("送"))
      return null;
    if (made)
      v = text("作[つく]る", '5');
    else if (verb.equals("说") && (who != null || n == 0))
      v = text("言[い]う", '5');
    else if (who != null || n == 0)
      v = _g.bare_verb(verb);
    if (made && n > 0 && who == null)
    {
      v = _g.verb(how + "买"); // To find what is before the verb
      v = (v == null || !v.writing.endsWith("買う")) ? null
        : v.drop(2, 2).append(text("作[つく]る", '5'));
    }
    else if (v == null && who == null)
      v = _g.verb(s.substring(0, n + 1));
    if (v == null || v.asks != (v.writing.contains("何") || v.writing.contains("どこ")
          || v.writing.contains("誰")))
      return null;
    if (who != null)
      v = who.append(v);
    return (is || v.asks || _g._question || (said & JapaneseGrammar.ASKED) != 0)
      ? JapaneseGrammar.conjugate(v, 'a').append("んです").with_kind('d')
      : JapaneseGrammar.conjugate(v, 'm').append("ました").with_kind('v');
  }

  /** 搬家很麻烦, 收到你的礼物很开心 */
  Text about_doing(String t, int said)
  {
    String s = (t.endsWith("了") || t.endsWith("的")) ? t.substring(0, t.length() - 1) : t;
    for (int i = s.length() - 1; i > 1; i--)
    {
      String is = s.substring(i);
      if (!has(DOING_IS, is))
        continue;
      String doing = s.substring(0, i);
      String how = "";
      for (String b : BEFORE_ADJECTIVES)
        if (how.length() == 0 && doing.endsWith(b) && doing.length() > b.length() + 1)
          how = b;
      if (how.length() == 0)
        return null;
      doing = cut(doing, how);
      if (doing.endsWith("起来") || doing.endsWith("上去"))
        return null; // 看上去很有趣
      boolean glad = is.equals("高兴") || is.equals("荣幸") || is.equals("开心");
      boolean can = glad && doing.startsWith("能") && doing.length() > 2;
      Text v = (doing.endsWith("得") || _g.noun(doing) != null) ? null
        : _g.verb(can ? doing.substring(1) : doing);
      if (v == null || v.asks)
        return null;
      if (can)
        return how.startsWith("不") ? null
          : JapaneseGrammar.potential(v).append("て").append(text("嬉[うれ]しいです", 'd'));
      for (String g : GLAD)
        if (glad && doing.startsWith(g))
        {
          String who = doing.substring(g.length());
          if (who.length() > 1 && who.endsWith("我"))
            who = cut(who, "我");
          Text met = ("见看认遇".indexOf(g.charAt(0)) == -1 || !(JapaneseGrammar.is_living(who)
                || JapaneseGrammar.is_person(who) || who.equals("大家"))) ? null : _g.noun(who);
          if (how.startsWith("不"))
            return null;
          return ((met != null) ? met.append(text("に会[あ]えて", 'x'))
              : JapaneseGrammar.conjugate(v, 't'))
            .append(text("嬉[うれ]しいです", 'd'));
        }
      if (is.equals("高兴") || is.equals("荣幸"))
        return null;
      v = v.append("のは");
      if (is.equals("累"))
        return v.append(how.startsWith("不") ? "" : how.startsWith("有点") ? "ちょっと" : "とても")
          .append(text(how.startsWith("不") ? "疲[つか]れません" : "疲[つか]れます", 'd'));
      Text a = _g.with_pattern(how + t.substring(i), said | JapaneseGrammar.TOPIC, "a", null);
      return (a == null || a.asks) ? null : v.append(a).with_kind('d');
    }
    return null;
  }
}
