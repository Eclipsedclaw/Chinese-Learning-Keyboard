package juloo.keyboard2.pinyin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import juloo.keyboard2.pinyin.JapaneseGrammar.Text;

/** What has become of things, when they are, how they change and what one isn't
    sure about: 钥匙找到了, 会议改到明天了, 电影几点, 越来越冷, 不知道买什么. Like
    [JapaneseMessages], this completes [JapaneseGrammar], which explains what
    [said] is, and is used before its patterns. */
final class JapaneseChanges
{
  static final String PRICES = " 价格 房租 油价 房价 物价 工资 股票 股价 票价 学费 血压 体温 成绩 汇率 气温 温度 "
    + "水位 电费 水费 租金 菜价 粉丝 基金 比特币 黄金 金价 股市 大盘 票房 肉价 机票价格 ";
  static final String FOOD = " 饭 菜 饭菜 米饭 面 面条 粥 汤 饺子 包子 披萨 蛋糕 面包 早饭 午饭 晚饭 早餐 午餐 晚餐 "
    + "烤肉 咖啡 ";
  static final String WRITTEN = " 作业 论文 代码 报告 简历 稿子 错误 文章 设计 方案 程序 合同 错字 ";
  /** What happened, the things that it happens to, where there are none all
      things, and how it's said about them, after が if there is no particle.
      '~' is before what lasts. */
  static final String[] HAPPENED = {
    "找到|找着", "", "見[み]つかる5",
    "找回来|找回", "", "戻[もど]ってくるk",
    "修好|修理好", "", "直[なお]る5",
    "收到", " 钱 工资 押金 ", "を受[う]け取[と]る5",
    "收到|送到|寄到|到货|送来|寄来", "", "届[とど]く5",
    "干|晒干|吹干", " 衣服 头发 毛巾 袜子 裤子 被子 床单 地 地板 鞋 鞋子 油漆 伞 裙子 ", "乾[かわ]く5",
    "湿|淋湿|弄湿|打湿", " 衣服 头发 鞋 鞋子 袜子 裤子 被子 地 地板 书 包 伞 手机 床单 裙子 ", "濡[ぬ]れる1",
    "脏|弄脏", " 衣服 鞋 鞋子 裤子 袜子 手 地 地板 沙发 床单 车 包 杯子 裙子 衬衫 桌子 毛巾 ", "汚[よご]れる1",
    "破|撕破", " 衣服 袜子 裤子 袋子 纸 书 包 裙子 塑料袋 ", "破[やぶ]れる1",
    "碎|摔碎|打碎|打破", " 杯子 碗 盘子 玻璃 屏幕 手机屏 瓶子 镜子 花瓶 鸡蛋 窗户 灯泡 ", "割[わ]れる1",
    "断", " 绳子 线 弦 项链 网 ", "切[き]れる1",
    "断", " 筷子 铅笔 树枝 骨头 腿 胳膊 指甲 笔 手指 鞋跟 ", "折[お]れる1",
    "掉", " 扣子 纽扣 ", "取[と]れる1", "掉", " 牙 牙齿 ", "抜[ぬ]ける1",
    "化|融化", " 雪 冰 冰块 冰淇淋 冰激凌 雪糕 巧克力 黄油 ", "溶[と]ける1",
    "停", " 雨 雪 风 ", "やむ5", "灭|熄灭", " 灯 火 蜡烛 ", "消[き]える1",
    "熟|煮熟", " 饺子 肉 鸡蛋 面条 土豆 牛肉 鸡肉 猪肉 ", "に火[ひ]が通[とお]る5",
    "熟", " 西瓜 苹果 香蕉 葡萄 桃子 水果 草莓 芒果 柿子 橘子 ", "熟[じゅく]す5",
    "熟|煮好|煮熟", " 饭 米饭 ", "炊[た]ける1",
    "好|做好|烤好|煮好|炸好|包好", FOOD, "できる1",
    "准备好", "", "の準備[じゅんび]ができる1",
    "装好|安装好|安装完|装完", " 软件 程序 游戏 系统 应用 ", "のインストールが終[お]わる5",
    "下载好|下载完", "", "のダウンロードが終[お]わる5",
    "更新", " 系统 电脑 手机 软件 游戏 网站 应用 地图 ", "更新[こうしん]される1",
    "装修好|装修完", " 房子 新房 家里 店 办公室 ", "のリフォームが終[お]わる5",
    "发货", "", "発送[はっそう]される1",
    "寄出去|寄出|寄走", "", "を送[おく]る5",
    "发", " 工资 奖金 薪水 ", "出[で]る1",
    "出|出来|公布", " 成绩 结果 分数 名单 报告 ", "出[で]る1", "出来", " 太阳 月亮 星星 彩虹 ", "出[で]る1",
    "下来|批下来|过|通过", " 签证 ", "下[お]りる1",
    "办好|办下来|办完", " 签证 护照 驾照 身份证 信用卡 银行卡 通行证 ", "できる1",
    "办好|办完", " 手续 ", "終[お]わる5",
    "通过|批准|批", " 申请 提案 方案 预算 请假 法案 ", "通[とお]る5",
    "通过|过|考过|及格", " 考试 面试 笔试 复试 初试 ", "に受[う]かる5",
    "赢|打赢", " 比赛 球赛 决赛 官司 ", "に勝[か]つ5", "输|打输", " 比赛 球赛 决赛 官司 ", "に負[ま]ける1",
    "到账|打过来|打来", " 钱 工资 退款 奖金 奖学金 押金 ", "振[ふ]り込[こ]まれる1",
    "充满|充满电|充好电|充好|充完电", " 手机 电脑 耳机 平板 充电宝 ", "の充電[じゅうでん]が終[お]わる5",
    "打通|接通|通", " 电话 ", "つながる5", "连上|接上|连接上", " 网 网络 无线网 蓝牙 耳机 ", "つながる5",
    "被偷走|被偷|被人偷|被盗", "", "を盗[ぬす]まれる1", "被拿走|被人拿走", "", "を持[も]って行[い]かれる1",
    "被封", " 账号 帐号 号 ", "停止[ていし]される1",
    "中病毒", " 电脑 手机 ", "がウイルスに感染[かんせん]するs",
    "死机|卡死|卡住", " 手机 电脑 平板 游戏 页面 程序 ", "フリーズするs",
    "卡", " 手机 电脑 游戏 网 网络 视频 页面 ", "重[おも]くなる5", "没", " 位置 位子 ", "なくなる5",
    "挂|崩|崩溃|瘫痪", " 服务器 网站 系统 网页 应用 游戏 ", "落[お]ちる1",
    "租出去|租出", " 房子 房间 公寓 ", "を貸[か]す5",
    "拿到", " 驾照 ", "を取[と]る5", "拿到|领到", "", "をもらう5",
    "订到|买到|抢到", " 票 机票 车票 门票 房间 酒店 位置 位子 ", "取[と]れる1",
    "定好|设好|调好|设置好|定|设", " 闹钟 闹铃 ", "をセットするs",
    "忘带|忘记带|忘拿|忘记拿|忘在家里|忘在家", "", "を忘[わす]れる1", "忘关|忘记关", " 灯 空调 电视 电脑 火 煤气 暖气 ", "を消[け]し忘[わす]れる1",
    "忘关|忘记关|忘锁|忘记锁", " 门 窗户 窗 ", "を閉[し]め忘[わす]れる1",
    "定|定下来|定好|确定|决定", " 时间 日期 地点 计划 价格 名字 行程 日子 ", "決[き]まる5",
    "走|开走", " 车 火车 末班车 公交车 公交 地铁 船 飞机 电车 ", "行[い]ってしまう5",
    "开完|上完|打完", " 会 课 比赛 ", "終[お]わる5",
    "长", " 头发 指甲 胡子 ", "伸[の]びる1",
    "肿|肿起来", " 脚 腿 脸 眼睛 手 牙龈 手指 膝盖 嗓子 ", "腫[は]れる1", "麻", " 脚 腿 手 胳膊 ", "しびれる1",
    "受伤|弄伤|扭伤|扭到|崴到", " 手 脚 腿 膝盖 腰 头 眼睛 胳膊 手指 肩膀 背 脚踝 手腕 脖子 ", "を怪我[けが]するs", "打包好|收拾好|打包完", " 行李 东西 箱子 ", "の荷造[にづく]りが終[お]わる5",
    "好", " 病 感冒 伤 伤口 ", "治[なお]る5", "退", " 烧 ", "下[さ]がる5",
    "死", " 花 树 植物 草 ", "枯[か]れる1",
    "卖完|卖光|售完|售罄|断货", "", "売[う]り切[き]れる1",
    "用完|用光|花完|花光", "", "なくなる5",
    "过期|到期", " 牛奶 面包 酸奶 食物 零食 鸡蛋 ", "の賞味期限[しょうみきげん]が切[き]れる1",
    "过期|到期", "", "の期限[きげん]が切[き]れる1",
    "涨价|提价", "", "値上[ねあ]がりするs", "降价", "", "値下[ねさ]がりするs",
    "涨|上涨|上升|升高", PRICES, "上[あ]がる5", "跌|下跌|下降|降|降低|掉", PRICES, "下[さ]がる5",
    "改好|改完|修改好", WRITTEN, "を直[なお]す5", "改", WRITTEN, "を直[なお]す5",
    "改", " 时间 日期 地点 计划 安排 行程 日程 规则 航班 价格 题目 名字 菜单 教室 路线 ", "変[か]わる5",
    "变|改变", "", "変[か]わる5",
    "堵|堵住", " 马桶 厕所 下水道 水池 水槽 鼻子 水管 ", "詰[つ]まる5",
    "堵|堵车", " 路 马路 高速 高速公路 ", "~渋滞[じゅうたい]するs",
    "漏水|漏", " 马桶 水管 房顶 屋顶 天花板 水龙头 厕所 空调 ", "~水漏[みずも]れするs",
    "坐满|停满|装满|塞满", "", "いっぱいになる5",
  };
  /** Things with another name when something happened to them. */
  static final String[] THINGS = {
    "烧|高烧", "熱[ねつ]", "地", "床[ゆか]", "手机屏|手机屏幕", "スマホの画面[がめん]",
    "网|网络", "ネット", "号", "アカウント", "货", "荷物[にもつ]", "线", "糸[いと]", "家里", "家[いえ]",
    "位置|位子", "席[せき]", "伤", "怪我[けが]", "病", "病気[びょうき]", "感冒", "風邪[かぜ]", "花", "花[はな]",
    "面试", "面接[めんせつ]", "见面", "会[あ]う約束[やくそく]", "末班车|最后一班车|最后一班", "終電[しゅうでん]",
    "首班车|头班车", "始発[しはつ]", "下一班车|下一趟车|下一班|下一趟", "次[つぎ]の便[びん]",
  };

  /** These can also be said without the thing: 还没改好. */
  static final String CLEAR = " 改好 改完 修改好 做好 煮好 办好 办完 开完 上完 打通 接通 连上 定好 确定 决定 定下来 ";

  /** What was planned for another time. */
  static final String[] MOVED = {
    "改到|改成|改为|改在|换到|换成|调到|挪到", "変更[へんこう]",
    "推迟到|延期到|延到|延后到|推到", "延期[えんき]", "提前到", "前倒[まえだお]し",
  };

  static final String[] WHEN = {
    "几点钟|几点", "何時[なんじ]", "什么时候|啥时候|哪天|哪一天", "いつ", "几月几号|几号", "何日[なんにち]",
    "星期几|周几|礼拜几", "何曜日[なんようび]", "在哪儿|在哪里|在哪|在什么地方", "どこ", "多长时间|多久", "どのくらい",
  };
  /** 几号 is a number of these and not a day. */
  static final String NUMBERED = " 房间 座位 教室 站台 车厢 登机口 出口 位置 ";
  static final String LASTING = " 会议 电影 假期 暑假 寒假 比赛 演出 课 考试 飞机 航班 保质期 有效期 签证 ";
  static final String[] OF_WHEN = {
    "几点的|几点钟的", "何時[なんじ]の", "几号的", "何日[なんにち]の", "什么时候的|啥时候的|哪天的", "いつの",
    "星期几的|周几的", "何曜日[なんようび]の", "哪里的|哪儿的|哪的", "どこの", "哪国的|哪个国家的", "どこの国[くに]の",
  };
  static final String[] SPENT = {
    "是怎么过的|怎么过的", "はどう過[す]ごしました", "打算怎么过|准备怎么过|要怎么过|怎么过", "はどう過[す]ごします",
    "过得怎么样|过得如何|过得咋样", "はどうでした",
  };

  static final String[] WEATHER = {
    "冷", "寒[さむ]", "热", "暑[あつ]", "凉|凉快", "涼[すず]し", "暖|暖和", "暖[あたた]か",
  };
  /** After だんだん. */
  static final String[] BECOMING = {
    "瘦", "痩[や]せてきました", "胖", "太[ふと]ってきました", "老", "年[とし]を取[と]ってきました",
    "好", "良[よ]くなってきました", "差|不好|糟", "悪[わる]くなってきました", "累", "疲[つか]れてきました",
    "懒", "怠[なま]けるようになってきました", "困", "眠[ねむ]くなってきました",
  };
  /** At the end of 越…越…. */
  static final String[] THE_MORE = {
    "好", "いいです", "生气|气", "腹[はら]が立[た]ちます", "累", "疲[つか]れます", "害怕|怕", "怖[こわ]くなります",
    "不懂|糊涂|不明白|乱", "分[わ]からなくなります", "瘦", "痩[や]せます", "胖", "太[ふと]ります",
    "伤心|难过", "悲[かな]しくなります", "困", "眠[ねむ]くなります", "喜欢", "好[す]きになります",
    "想家", "家[いえ]が恋[こい]しくなります", "精神", "元気[げんき]になります", "开心|高兴", "楽[たの]しくなります",
  };

  /** Before what one isn't sure about: 不知道买什么. */
  static final String[] UNSURE = {
    "还没想好|没想好|还没决定好|还没决定|没决定", "まだ決[き]めていません",
    "不知道|不清楚|不太清楚|还不知道|也不知道|不确定|还不确定|说不准|说不好", "分[わ]かりません", "忘记了|忘了|忘记", "忘[わす]れました",
    "告诉我|教教我|教我|跟我说", "教[おし]えてください", "想知道|很想知道", "知[し]りたいです",
    "请告诉我|快告诉我", "教[おし]えてください", "能告诉我|可以告诉我|能不能告诉我|能教我|可以教我|能不能教我", "教[おし]えてもらえます",
    "正在想|还在想|在想|在考虑|还在考虑", "考[かんが]えています", "知道", "分[わ]かります",
  };
  static final String[] WHETHER = {
    "行不行|可不可以|可以不可以|好不好", "いい", "对不对", "正[ただ]しい", "够不够", "足[た]りる", "是不是真的",
    "本当[ほんとう]", "有没有空|有没有时间", "時間[じかん]がある", "在不在家", "家[いえ]にいる", "在不在", "いる",
    "来不来得及|来得及来不及", "間[ま]に合[あ]う",
  };
  static final String[] FACTS = {
    "是谁", "誰[だれ]", "是什么", "何[なに]", "怎么了", "どうしたの", "叫什么名字|叫什么", "何[なん]という名前[なまえ]",
    "多少钱", "いくら", "在哪儿|在哪里|在哪", "どこにある", "放哪儿了|放在哪儿了|放哪里了|放在哪里了|放哪了|放在哪了", "どこに置[お]いた", "送什么", "何[なに]をあげればいい", "怎么办|怎么做|怎么弄|咋办", "どうすればいい", "怎么说", "何[なん]と言[い]えばいい",
  };
  static final String[] MANY = {
    "很多很多", "好多好多", "很多", "好多", "不少", "许多", "一大堆", "一堆",
  };

  /** 修好: the things and what is said about them, in the order of [HAPPENED]. */
  static final Map<String, List<String[]>> RESULTS = new HashMap<String, List<String[]>>();
  static
  {
    for (int i = 0; i < HAPPENED.length; i += 3)
      for (String s : JapaneseGrammar.names(HAPPENED[i]))
      {
        if (!RESULTS.containsKey(s))
          RESULTS.put(s, new ArrayList<String[]>());
        RESULTS.get(s).add(new String[]{ HAPPENED[i + 1], HAPPENED[i + 2] });
      }
  }

  final JapaneseGrammar _g;
  final JapaneseMessages _messages;
  /** Whether it's about what one will do and not what one should do. */
  boolean _plan = false;
  /** There is only one question inside of another sentence. */
  boolean _inside = false;

  JapaneseChanges(JapaneseGrammar g, JapaneseMessages m)
  {
    _g = g;
    _messages = m;
  }

  /** Returns [null] if it's nothing of this. */
  Text find(String t, int said)
  {
    if (t.length() < 3)
      return null;
    Text r = happened(t, said);
    if (r == null)
      r = with_result(t, said);
    if (r == null)
      r = moved(t);
    if (r == null)
      r = when_is(t);
    if (r == null)
      r = of_when(t);
    if (r == null)
      r = spent(t);
    if (r == null)
      r = job(t, said);
    if (r == null)
      r = weather(t, said);
    if (r == null)
      r = more_and_more(t);
    if (r == null)
      r = the_more(t);
    if (r == null)
      r = unsure(t, said);
    if (r == null)
      r = best(t);
    return (r == null) ? many(t) : r;
  }

  static Text text(String s, char kind) { return JapaneseGrammar.text(s, kind); }
  static String cut(String t, String end) { return JapaneseMessages.cut(t, end); }
  static boolean has(String words, String t) { return JapaneseMessages.has(words, t); }

  static Text in_table(String[] table, String word, char kind)
  {
    return JapaneseMessages.in_table(table, word, kind);
  }

  /** The first of [ends] that [t] ends with, if there is more before it. */
  static String end_of(String t, String... ends)
  {
    for (String s : ends)
      if (t.length() > s.length() && t.endsWith(s))
        return s;
    return "";
  }

  static String start_of(String t, String... starts)
  {
    for (String s : starts)
      if (t.length() > s.length() && t.startsWith(s))
        return s;
    return "";
  }

  /** Whether someone did it, not something. */
  static boolean is_someone(int said)
  {
    return (said & JapaneseGrammar.THING) == 0 && (said & (JapaneseGrammar.NOT_YOU
          | JapaneseGrammar.LISTENER | JapaneseGrammar.SOMEONE | JapaneseGrammar.NOUN)) != 0;
  }

  /** A thing but not a time: 今天收到了 is not about today. */
  Text thing(String t)
  {
    Text r = in_table(THINGS, t, 'n');
    return (r != null) ? r : JapaneseGrammar.is_beginning(t) ? null
      : _messages.thing(t.endsWith("的会") ? t + "议" : t);
  }

  /** 周五, 八点, 明天下午三点, 周五下午 */
  Text when(String t)
  {
    Text r = (t.length() == 0) ? null : _messages.day(t);
    if (r == null && t.length() > 2 && t.indexOf('到') == -1)
      r = JapaneseGrammar.with_numbers(t);
    for (int i = t.length() - 1; r == null && i > 0; i--)
    {
      Text a = JapaneseGrammar.beginning(t.substring(0, i));
      Text b = (a == null || a.kind != 't') ? null : JapaneseGrammar.beginning(t.substring(i));
      if (b != null && b.kind == 't')
        r = a.append("の").append(b);
    }
    return r;
  }

  /** 钥匙找到了, 手机还没修好, 票快卖完了, 还没收到 */
  Text happened(String t, int said)
  {
    boolean asks = t.endsWith("了没有") || t.endsWith("了没");
    boolean done = asks || t.endsWith("了");
    String s = done ? t.substring(0, t.lastIndexOf('了')) : t;
    if (!done && !s.contains("没") && !s.contains("能") && !s.contains("可以")
        && !s.endsWith("漏水") && !s.endsWith("堵车"))
      return null;
    for (int n = Math.min(4, s.length() - 1); n > 0; n--)
    {
      List<String[]> rows = RESULTS.get(s.substring(s.length() - n));
      for (int i = 0; rows != null && i < rows.size(); i++)
      {
        String ja = rows.get(i)[1];
        boolean alone = (rows.get(i)[0].length() == 0 || has(CLEAR, s.substring(s.length() - n)))
          && (ja.startsWith("を") || !is_someone(said));
        Text r = happened(s.substring(0, s.length() - n), rows.get(i)[0], ja, done, asks, alone);
        if (r != null)
          return r;
      }
    }
    return null;
  }

  /** 找到了钥匙, 弄丢了手机: the thing is usually before it. */
  Text with_result(String t, int said)
  {
    int i = t.indexOf('了');
    if (i < 2 || i > 3 || i == t.length() - 1)
      return null;
    String result = t.substring(0, i);
    String what = t.substring(i + 1);
    if (result.equals("弄丢") || result.equals("搞丢"))
      return _g.sentence("丢了" + what, said);
    return (!RESULTS.containsKey(result) || what.startsWith("没") || (result.startsWith("改")
          && (said & JapaneseGrammar.LISTENER) != 0)
        || (said & (JapaneseGrammar.SOMEONE | JapaneseGrammar.NOUN)) != 0)
      ? null : happened(what + result + "了", said);
  }

  /** [zh] is what is before the result. There is a thing in it unless
      [can_be_alone], like in 都卖完了. */
  Text happened(String zh, String things, String ja, boolean done, boolean asks,
      boolean can_be_alone)
  {
    String not = done ? "" : zh.equals("还没") || zh.equals("还没有") ? zh
      : end_of(zh, "还没有", "还没", "没有", "没");
    zh = cut(zh, not);
    String can = (done || not.length() > 0) ? "" : end_of(zh, "还能", "才能", "能够", "能", "可以");
    zh = cut(zh, can);
    String soon = !done ? "" : end_of(zh, "马上就要", "马上就", "马上要", "马上", "快要", "快", "就要",
        "要");
    zh = cut(zh, soon);
    boolean lasts = ja.startsWith("~");
    if (!done && !lasts && not.length() + can.length() == 0)
      return null;
    boolean also = zh.length() > 1 && zh.endsWith("也");
    zh = also ? cut(zh, "也") : zh;
    Text adverb = text((not.startsWith("还") || can.startsWith("还")) ? "まだ" : soon.length() > 0
          ? "もうすぐ" : "", 'x');
    for (int i = Math.max(can_be_alone ? 0 : 1, zh.length() - JapaneseGrammar.MAX_BEGINNING);
        i < zh.length() && adverb.writing.length() == 0; i++)
    {
      Text b = has(" 都 全 全都 全部 ", zh.substring(i)) ? text("全部[ぜんぶ]", 'x')
        : zh.startsWith("已经", i) ? text("もう", 'x') : JapaneseGrammar.beginning(zh.substring(i));
      if (b == null || (zh.startsWith("已经", i) && i + 2 < zh.length()) || !b.is("tx") || b.writing.endsWith("、")
          || (i > 0 && thing(zh.substring(0, i)) == null))
        continue;
      adverb = b;
      zh = zh.substring(0, i);
    }
    boolean alone = zh.length() == 0 && can_be_alone && adverb.writing.length() > 0;
    Text what = alone ? text("", 'n') : (zh.length() == 0) ? null
      : zh.equals("会") && has(things, zh) ? text("会議[かいぎ]", 'n') : thing(zh);
    boolean matches = alone || things.length() == 0;
    for (String s : JapaneseGrammar.split(things.trim(), ' '))
      matches = matches || zh.endsWith(s);
    if (what == null || !matches)
      return null;
    Text v = JapaneseGrammar.verb_entry(lasts ? ja.substring(1) : ja);
    if (can.length() > 0 && v.writing.equals("に勝つ"))
      v = text("に勝[か]てる", '1');
    boolean state = lasts || not.startsWith("还") || (not.length() > 0 && v.writing.equals("届く"));
    v = (state ? JapaneseGrammar.conjugate(v, 't').append("い") : JapaneseGrammar.conjugate(v, 'm'))
      .append(not.length() > 0 ? (state ? "ません" : "ませんでした")
          : (state || can.length() + soon.length() > 0) ? "ます" : "ました");
    boolean about = not.length() > 0 || can.length() > 0 || asks || _g._question || adverb.asks
      || adverb.writing.equals("もう");
    return said_about((ja.startsWith("の") && zh.equals("东西")) ? text("", 'n') : what, v, adverb,
        about, also).with_kind('v').with_asks(asks || adverb.asks);
  }

  /** 鍵が見つかりました, スマホはまだ直っていません, 財布を盗まれました. The
      particle is at the beginning of [v] if it isn't が. */
  static Text said_about(Text what, Text v, Text adverb, boolean about, boolean also)
  {
    char c = v.writing.charAt(0);
    boolean particle = "をのにが".indexOf(c) != -1;
    if (particle)
      v = new Text(v.writing.substring(1), v.reading.substring(1), v.kind, v.asks);
    if (what.writing.length() == 0)
      return adverb.append(v);
    return what.append((c == 'に') ? (also ? "にも" : "に") : also ? "も"
        : (about || (c == 'の' && adverb.writing.length() > 0)) ? "は" : particle ? "" + c : "が")
      .append(adverb).append(v);
  }

  /** 会议改到明天了, 时间改到八点, 改成周五吧, 能改到下周吗 */
  Text moved(String t)
  {
    for (int i = 0; i < MOVED.length; i += 2)
      for (String s : JapaneseGrammar.names(MOVED[i]))
      {
        int at = t.indexOf(s);
        if (at == -1)
          continue;
        String to = t.substring(at + s.length());
        String may = end_of(to, "可不可以", "行不行", "好不好", "怎么样", "可以", "行", "好");
        String end = (may.length() > 0) ? may : end_of(to, "了", "吧");
        to = cut(to, end);
        Text when = in_table(WHEN, to, 'x');
        when = (when != null) ? when.asking() : when(to);
        if (when == null && to.length() > 0 && !s.endsWith("成") && !s.endsWith("为"))
          when = _messages.place(to);
        if (when == null || (may.length() > 0 && when.asks))
          continue;
        String zh = t.substring(0, at);
        String can = zh.equals("能") || zh.equals("可以") || zh.equals("能不能") || zh.equals("可不可以")
          ? zh : end_of(zh, "能不能", "可不可以", "可以", "能");
        zh = cut(zh, can);
        boolean will = zh.equals("要") || end_of(zh, "要").length() > 0;
        zh = will ? cut(zh, "要") : zh;
        String adverb = zh.equals("已经") || zh.equals("临时") || zh.equals("又") ? zh
          : end_of(zh, "已经", "临时", "又");
        zh = cut(zh, adverb);
        boolean moved = zh.startsWith("把");
        zh = moved ? zh.substring(1) : zh;
        Text what = (zh.length() == 0) ? text("", 'x') : thing(zh);
        if (what == null || (moved && zh.length() == 0))
          return null;
        if (zh.length() > 0)
          what = what.append(moved ? "を" : "は");
        if (adverb.length() > 0)
          what = what.append(text(adverb.equals("又") ? "また" : adverb.equals("已经") ? "もう"
                : "急[きゅう]に", 'x'));
        boolean asks = when.asks || can.contains("不")
          || (may.length() > 0 && !_g._question && (may.contains("不") || may.equals("怎么样")));
        if (may.length() > 0 && !asks && !_g._question)
          return null; // 改到明天好
        return what.append(when).append("に").append(text(MOVED[i + 1], 'x')).append(
            may.length() > 0 ? "してもいいです" : can.length() > 0 ? "できます" : end.equals("吧") ? "しましょう"
            : moved ? (end.equals("了") ? "しました" : "します") : will ? "になります" : "になりました")
          .with_kind('v').with_asks(asks);
      }
    return null;
  }

  /** 电影几点, 婚礼是哪天, 开学什么时候 */
  Text when_is(String t)
  {
    for (int i = 0; i < WHEN.length; i += 2)
      for (String s : JapaneseGrammar.names(WHEN[i]))
      {
        if (!t.endsWith(s) || t.length() == s.length())
          continue;
        String zh = cut(t, s);
        zh = cut(zh, end_of(zh, "定在", "是在", "是", "在"));
        Text what = (zh.equals("会") && i < 8) ? text("会議[かいぎ]", 'n') : thing(zh);
        if (what == null)
        {
          Text line = (i <= 4) ? _g.lookup("什么时候" + zh) : null; // 开学几号
          return JapaneseGrammar.is_line(line) ? line : null;
        }
        boolean number = s.equals("几号") && has(NUMBERED, zh);
        if ((i < 8 && !number && _g.is_location(zh)) || (i == WHEN.length - 2 && !has(LASTING, zh))
            || zh.startsWith("鞋") || zh.endsWith("服"))
          return null; // 超市几点
        return what.append("は").append(text(number ? "何番[なんばん]" : WHEN[i + 1], 'x')).append("です")
          .with_kind('d').asking();
      }
    return null;
  }

  /** 几点的飞机, 哪天的票 */
  Text of_when(String t)
  {
    Text n = of_when_noun(JapaneseGrammar.without_start(t, "是"));
    return (n == null) ? null : n.append("です").with_kind('d').asking();
  }

  Text of_when_noun(String t)
  {
    for (int i = 0; i < OF_WHEN.length; i += 2)
    {
      String s = start_of(t, JapaneseGrammar.names(OF_WHEN[i]));
      Text what = (s.length() == 0) ? null : thing(t.substring(s.length()));
      if (what != null)
        return text(OF_WHEN[i + 1], 'n').append(what).with_kind('n').asking();
    }
    return null;
  }

  /** 周末怎么过, 假期过得怎么样 */
  Text spent(String t)
  {
    for (int i = 0; i < SPENT.length; i += 2)
    {
      String s = end_of(t, JapaneseGrammar.names(SPENT[i]));
      if (s.length() == 0)
        continue;
      String zh = cut(t, s);
      Text when = has(" 假期 节日 蜜月 ", zh) ? thing(zh) : when(zh);
      return (when == null || when.asks) ? null
        : when.append(text(SPENT[i + 1], 'v')).with_kind('d').asking();
    }
    return null;
  }

  /** 我是学日语的, 他是开出租车的 */
  Text job(String t, int said)
  {
    if (!is_someone(said) || (said & (JapaneseGrammar.PLACE | JapaneseGrammar.TIME)) != 0
        || t.charAt(0) != '是' || t.length() < 4 || !t.endsWith("的"))
      return null;
    String verb = t.substring(1, 2);
    String zh = t.substring(2, t.length() - 1);
    if (zh.equals("什么"))
      return verb.equals("学") ? text("専攻[せんこう]は何[なん]です", 'd').asking() : null;
    Text what = ("学做搞教写卖拍画开".indexOf(verb) == -1) ? null : thing(zh);
    if (what == null || (verb.equals("做") && (has(FOOD, zh) || zh.startsWith("什么"))))
      return null;
    if (verb.equals("学"))
      return what.append(text("を専攻[せんこう]しています", 'v'));
    if (verb.equals("做") || verb.equals("搞"))
      return what.append(text("の仕事[しごと]をしています", 'v'));
    if (verb.equals("开"))
      return JapaneseGrammar.is_vehicle(zh) ? what.append(text("の運転手[うんてんしゅ]です", 'd'))
        : (_g.is_location(zh) || zh.endsWith("店") || zh.endsWith("公司"))
        ? what.append(text("を経営[けいえい]しています", 'v')) : null;
    Text v = _g.verb(verb + zh);
    return (v == null || v.asks) ? null
      : JapaneseGrammar.conjugate(v, 't').append("います").with_kind('v');
  }

  /** 天冷了, 天气变热了, 暖和起来了, 天好冷 */
  Text weather(String t, int said)
  {
    String s = t.startsWith("天气") ? t.substring(2) : JapaneseGrammar.without_start(t, "天");
    boolean sky = s.length() < t.length();
    if (s.length() == 0 || (!sky && is_someone(said)) || (said & JapaneseGrammar.THING) != 0)
      return null;
    String u = JapaneseGrammar.without_end(s, "了");
    String how = cut(u, end_of(u, "起来"));
    boolean slowly = how.length() < u.length();
    String start = start_of(how, "开始变", "突然变", "慢慢变", "渐渐变", "变得", "变", "转");
    Text a = in_table(WEATHER, how.substring(start.length()), 'd');
    if (a != null && u.length() < s.length() && (sky || slowly || start.length() > 0))
      return a.append(slowly ? "くなってきました" : "くなりました").with_kind('d');
    for (int i = 0; sky && a == null && i < WEATHER.length; i += 2)
      if (end_of(u, JapaneseGrammar.names(WEATHER[i])).length() > 0)
        return _g.sentence(s, said); // 天太热了
    return null;
  }

  /** 越来越瘦了, 越来越喜欢日语了, 日语越来越好了 */
  Text more_and_more(String t)
  {
    int i = t.indexOf("越来越");
    if (i == -1)
      return null;
    String zh = JapaneseGrammar.without_end(t.substring(0, i), "变得");
    String how = JapaneseGrammar.without_end(t.substring(i + 3), "了");
    if (zh.length() > 0)
    {
      Text what = how.equals("好") ? thing(zh) : null;
      boolean language = zh.endsWith("语") || zh.endsWith("文") || zh.endsWith("发音");
      return (what == null) ? null : what.append("がだんだん").append(language
          ? text("上手[じょうず]になってきました", 'd') : in_table(BECOMING, how, 'd'));
    }
    Text r = in_table(BECOMING, how, 'd');
    if (r != null)
      return text("だんだん", 'x').append(r);
    String feels = start_of(how, "喜欢", "讨厌", "想", "像");
    String who = how.substring(feels.length());
    Text n = (feels.length() == 0) ? null : _g.noun(who);
    boolean living = JapaneseGrammar.is_living(who) || JapaneseGrammar.is_person(who);
    if (n == null || n.asks || (feels.length() == 1 && !living))
      return null;
    if (feels.equals("像"))
      return n.append("にどんどん").append(text("似[に]てきました", 'd'));
    if (feels.equals("想"))
      return n.append("にどんどん").append(text("会[あ]いたくなってきました", 'd'));
    return n.append(living ? "のことがどんどん" : "がどんどん").append(text(feels.equals("喜欢")
          ? "好[す]きになってきました" : "嫌[きら]いになってきました", 'd'));
  }

  /** 越早越好, 越学越难, 越想越生气 */
  Text the_more(String t)
  {
    String s = JapaneseGrammar.without_end(t, "了");
    int i = (s.charAt(0) == '越') ? s.indexOf('越', 1) : -1;
    if (i < 2 || i == s.length() - 1 || s.startsWith("越来越"))
      return null;
    String zh = s.substring(1, i);
    String how = s.substring(i + 1);
    Text then = in_table(THE_MORE, how, 'd');
    Text a = (then == null) ? _g.adjective(how) : null;
    Text wish = (then == null && a == null && how.startsWith("想") && how.length() > 1)
      ? _g.verb(how.substring(1)) : null;
    if (a != null)
      then = JapaneseGrammar.conjugate(a, 'k').append("なります");
    else if (wish != null && !wish.asks) // 越吃越想吃
      then = JapaneseGrammar.conjugate(wish, 'm').append("たくなります");
    if (then == null)
      return null;
    if (zh.equals("长"))
      return (a == null) ? null : text("だんだん", 'x').append(then.drop(3)).append("ってきました")
        .with_kind('d');
    Text first = _g.adjective(zh);
    if (first != null && first.kind == 'i')
      first = (first.reading.endsWith("いい") ? first.drop(2).append("よ") : first.drop(1))
        .append("ければ").append(first);
    else if (first != null)
      first = first.append("であればあるほど").drop(2);
    else
    {
      Text v = zh.equals("想") ? text("考[かんが]える", '1') : _g.bare_verb(zh);
      v = (v == null) ? _g.verb(zh) : v;
      if (v == null || v.asks || !v.is(JapaneseGrammar.VERB_KINDS))
        return null;
      first = JapaneseGrammar.conjugate(v, 'b').append(v.kind == 's' ? text("する", 'x') : v);
    }
    return first.append("ほど").append(then).with_kind('d');
  }

  /** 不知道买什么, 忘了怎么去, 你知道他在哪儿吗 */
  Text unsure(String t, int said)
  {
    String start = "";
    String ja = "";
    for (int i = 0; i < UNSURE.length; i += 2)
      for (String s : JapaneseGrammar.names(UNSURE[i]))
        if (t.startsWith(s) && s.length() > start.length())
        {
          start = s;
          ja = UNSURE[i + 1];
        }
    if (start.length() == 0 || t.length() < start.length() + 2)
      return null;
    boolean listener = (said & JapaneseGrammar.LISTENER) != 0;
    boolean knows = start.equals("知道");
    if ((said & (JapaneseGrammar.SOMEONE | JapaneseGrammar.NOUN)) != 0
        || (listener && !(knows && _g._question) && start.indexOf('我') == -1)
        || (knows && !listener && !_g._question && (said & JapaneseGrammar.NOT_YOU) == 0))
      return null; // What other people don't know
    String about = t.substring(start.length());
    boolean now = knows && about.endsWith("了") && start_of(about, "要", "该", "应该", "怎么").length() > 0
      && !about.equals("怎么了");
    if (now) // 知道怎么做了
    {
      about = cut(about, "了");
      ja = "分[わ]かりました";
    }
    for (String s : new String[]{ "是谁", "在哪儿", "在哪里", "在哪" })
      if (about.equals((listener ? "你" : "我") + s) && (said & (JapaneseGrammar.LISTENER
              | JapaneseGrammar.NOT_YOU)) != 0) // 我不知道我在哪儿
        return text(s.equals("是谁") ? "自分[じぶん]が誰[だれ]か" : "自分[じぶん]がどこにいるか", 'x')
          .append(text(ja, 'v'));
    if (start.startsWith("忘") && about.startsWith("怎么"))
      about = JapaneseGrammar.without_end(about, "了"); // 忘记怎么说了
    _plan = ja.startsWith("まだ") || ja.startsWith("考");
    Text what = asked(about);
    _plan = false;
    if (what == null)
      return null;
    boolean me = about.startsWith("我") && !about.startsWith("我们") && !about.startsWith("我的");
    if (me && (listener || (knows && _g._question)))
      what = what.writing.contains("私") || what.writing.endsWith("ばいいか") ? what
        : text("私[わたし]が", 'x').append(what); // 你知道我怎么想吗
    else if (me)
      what = JapaneseReports.about_myself(what); // 我知道我在做什么
    if (knows && !now && !_g._question)
      ja = "分[わ]かっています";
    return what.append(text(ja, 'v')).with_asks(start.contains("能不能"));
  }

  /** どうやって行けばいいか, 何を買えばいいか, 行くかどうか, 彼は何をしているのか.
      Returns [null] if nothing is asked. */
  Text asked(String t)
  {
    for (String s : new String[]{ "些什么", "点什么" })
      if (t.endsWith(s) && t.length() > 3)
        t = t.substring(0, t.length() - 3) + "什么";
    for (String s : new String[]{ "怎样", "如何" })
      if (t.startsWith(s) && t.length() > 2)
        t = "怎么" + t.substring(2);
    Text r = short_question(t);
    return (r == null) ? any_question(t) : r;
  }

  Text short_question(String t)
  {
    for (String s : new String[]{ "我们", "咱们", "我" })
      if (t.startsWith(s + "是") || t.startsWith(s + "在") || t.startsWith(s + "叫"))
        return about_whom(t);
      else if (t.length() > s.length() + 1)
        t = JapaneseGrammar.without_start(t, s);
    Text r = whether(t);
    if (r != null)
      return r;
    String s = cut(t, end_of(t, "比较好", "才好", "最好", "合适", "好"));
    s = s.substring(start_of(s, "应该", "该", "要").length());
    r = in_table(FACTS, s, 'x');
    if (r != null)
      return (_plan && r.writing.equals("どうすればいい")) ? text("どうするか", 'x') : r.append("か");
    boolean done = s.length() > 2 && s.endsWith("了");
    Text v = _g.verb(done ? cut(s, "了") : s);
    if (v != null && v.reading.startsWith("どうして"))
      return null;
    if (v != null && v.asks && done)
      return JapaneseGrammar.conjugate(v, 'a').append("か");
    if (v != null && v.asks && (_plan || v.writing.contains("いつ")
          || v.writing.contains("何時に") || v.writing.contains("何日に")))
      return v.append("か"); // 几点开始
    if (v != null && v.asks)
      return JapaneseGrammar.conjugate(v, 'b').append("いいか");
    if (s.startsWith("怎么") && s.length() > 2 && !done)
    {
      v = _g.verb(s.substring(2));
      return (v == null || v.asks) ? null
        : text("どうやって", 'x').append(_plan ? v.append("か")
            : JapaneseGrammar.conjugate(v, 'b').append("いいか"));
    }
    // 几点开始, 谁来
    for (int i = Math.min(JapaneseGrammar.MAX_BEGINNING, s.length() - 1); i > 0; i--)
    {
      Text b = JapaneseGrammar.beginning(s.substring(0, i));
      if (b == null || !b.asks || b.writing.startsWith("どうして") || b.writing.startsWith("どうやって"))
        continue;
      v = _g.verb(done ? cut(s.substring(i), "了") : s.substring(i));
      return (v == null || v.asks) ? null
        : b.append(done ? JapaneseGrammar.conjugate(v, 'a') : JapaneseGrammar.is_lasting(v)
            ? JapaneseGrammar.conjugate(v, 't').append("いる") : v).append("か");
    }
    return about_whom(t);
  }

  /** 他在干什么: 彼は何をしているのか, 她喜欢什么: 彼女は何が好きなのか */
  Text any_question(String t)
  {
    if (t.length() < 3 || _inside)
      return null;
    boolean question = _g._question;
    _g._question = false; // 吗 is about what is around it
    _inside = true;
    Text r = _g.sentence(t, 0);
    _inside = false;
    _g._question = question;
    if (r == null || !(r.asks || r.writing.endsWith("か")))
      return null;
    r = JapaneseGrammar.explain(r.writing.endsWith("か") ? r.drop(1) : r);
    boolean asks = false;
    for (String s : new String[]{ "何", "誰", "どこ", "どう", "どの", "どれ", "どち", "いつ", "いくら", "いくつ" })
      asks = asks || r.writing.contains(s);
    if (!asks || !r.writing.endsWith("んです"))
      return null;
    r = r.drop(3).append("のか").with_kind('x');
    boolean there = end_of(t, "在哪儿", "在哪里", "在哪").length() > 0;
    if (there && r.writing.endsWith("どこなのか"))
      r = r.drop(3).append("我你您他她".indexOf(t.charAt(0)) != -1 ? "にいるのか" : "にあるのか");
    // 彼がどこへ行くのか, 何が欲しいのか
    if (r.writing.startsWith("あなたは"))
      return JapaneseReports.without_you(r);
    return r.writing.indexOf('が') != -1 ? r : r.writing.startsWith("自分は") ? JapaneseReports.ga(r)
      : _g._reports.with_ga(t, r);
  }

  /** 他在哪儿, 钥匙放哪儿了, 他什么时候来 */
  Text about_whom(String t)
  {
    for (int i = t.length() - 1; i > 0; i--)
    {
      String zh = t.substring(0, i);
      String rest = t.substring(i);
      boolean living = JapaneseGrammar.is_living(zh) || JapaneseGrammar.is_person(zh);
      Text who = living ? _g.noun(zh) : thing(zh);
      if (who == null && living)
      {
        who = JapaneseGrammar.beginning(zh); // 她们
        who = who != null && who.writing.endsWith("は") ? who.drop(1) : null;
      }
      if (who == null || who.asks)
        continue;
      if (has(" 在哪儿 在哪里 在哪 ", rest))
        return who.append("がどこに").append(living ? "いるか" : "あるか");
      Text fact = in_table(FACTS, rest, 'x');
      if (fact != null)
        return who.append(fact.writing.endsWith("ばいい") || fact.writing.endsWith("置いた") ? "を" : "が")
          .append(fact).append("か");
      if (!living && !rest.startsWith("怎么"))
        continue;
      Text r = (rest.length() < 2) ? null : asked(rest);
      if (r != null && (zh.equals("你") || zh.equals("您")) && r.writing.contains("が"))
        return r.writing.endsWith("ばいいか") ? null : r; // 何がしたいのか
      if (r != null && living && r.writing.endsWith("にあるのか"))
        r = r.drop(4).append("いるのか"); // 他现在在哪
      if (r != null && living)
        return r.writing.endsWith("ばいいか") ? null
          : who.append(r.writing.contains("があるか") || r.writing.contains("がいるか") ? "に" // 彼女に彼氏が
              : r.writing.contains("が") ? "は" : "が").append(r);
      if (r != null)
        return who.append("を").append(r);
    }
    return null;
  }

  /** 要不要去, 能不能来, 有没有票, 好不好吃, 来不来 */
  Text whether(String t)
  {
    Text r = in_table(WHETHER, t, 'x');
    if (r != null)
      return r.append("かどうか");
    String start = start_of(t, "应不应该", "该不该", "要不要", "可不可以", "可以不可以", "能不能", "会不会",
        "有没有", "是不是");
    String what = t.substring(start.length());
    if (start.startsWith("有") || start.startsWith("是"))
    {
      r = _g.noun(what);
      if (r == null || r.asks)
        return null;
      return r.append(start.startsWith("是") ? "" : JapaneseGrammar.is_living(what) ? "がいる" : "がある")
        .append("かどうか");
    }
    if (start.length() > 0)
    {
      r = _g.verb(what);
      if (r == null || r.asks)
        return null;
      return (start.startsWith("会") ? r : "能可".indexOf(start.charAt(0)) != -1
          ? JapaneseGrammar.potential(r).append("る")
          : JapaneseGrammar.conjugate(r, 'a').append("ほうがいい")).append("かどうか");
    }
    if (t.startsWith("喜不喜欢") && t.length() > 4)
    {
      r = _g.noun(t.substring(4));
      return (r == null || r.asks) ? null : r.append(JapaneseGrammar.is_living(t.substring(4))
          ? "のことが" : "が").append(text("好[す]きかどうか", 'x'));
    }
    if (t.length() < 3 || t.charAt(1) != '不' || t.charAt(0) != t.charAt(2))
      return null;
    r = _g.adjective(t.substring(2));
    if (r == null)
      r = _g.verb(t.substring(2));
    return (r == null || r.asks) ? null : r.append("かどうか");
  }

  /** 买什么好, 去哪儿比较好 */
  Text best(String t)
  {
    Text r = (end_of(t, "比较好", "才好", "最好", "合适", "好").length() == 0
        || JapaneseGrammar.starts_with_adverb(t)) ? null : short_question(t);
    return (r == null || !r.writing.endsWith("ばいいか")) ? null
      : r.drop(1).append("です").with_kind('d').asking();
  }

  /** 买了很多书, 来了很多人, 有好多作业要写 */
  Text many(String t)
  {
    for (String q : MANY)
    {
      int i = t.indexOf(q);
      if (i < 1)
        continue;
      String zh = JapaneseGrammar.without_start(t.substring(i + q.length()), "的");
      boolean done = zh.endsWith("了") || t.charAt(i - 1) == '了';
      zh = JapaneseGrammar.without_end(zh, "了");
      String verb = JapaneseGrammar.without_end(t.substring(0, i), "了");
      if (verb.equals("有") || verb.equals("还有"))
      {
        int to = zh.indexOf('要', 1);
        Text what = zh.startsWith("事") ? text("やること", 'x')
          : thing((to == -1) ? zh : zh.substring(0, to));
        if (what == null || to == zh.length() - 1 || (to == -1 && (zh.startsWith("事")
                || q.equals("很多"))))
          return null;
        return (verb.equals("有") ? text("", 'x') : text("まだ", 'x')).append(what)
          .append("がたくさんあります").with_kind('d');
      }
      if (!done || zh.length() == 0 || verb.length() == 0 || verb.length() > 2)
        return null;
      Text what = _g.noun(zh);
      if (what == null || what.asks)
        return null;
      if (has(" 来 死 走 ", verb))
        return !JapaneseGrammar.is_living(zh) ? null : what.append("がたくさん").append(text(
              verb.equals("来") ? "来[き]ました" : verb.equals("死") ? "死[し]にました" : "帰[かえ]りました", 'v'));
      Text v = zh.equals("东西") ? _g.bare_verb(verb) : JapaneseGrammar.object_verb(verb, zh);
      if (v == null || v.asks)
        return null;
      boolean wo = v.writing.startsWith("を");
      Text did = JapaneseGrammar.conjugate(v, 'm').append("ました").with_kind('v');
      if (wo)
        did = new Text(did.writing.substring(1), did.reading.substring(1), 'v', false);
      return zh.equals("东西") ? text("たくさん", 'x').append(did)
        : wo ? what.append("をたくさん").append(did) : text("たくさんの", 'x').append(what).append(did);
    }
    return null;
  }
}
