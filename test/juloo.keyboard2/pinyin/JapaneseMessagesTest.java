package juloo.keyboard2.pinyin;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

/** Messages that are translated by the rules, with the words of the app. */
public class JapaneseMessagesTest
{
  static final JapaneseGrammar GRAMMAR = new JapaneseGrammar(
      new JapaneseDictionary(JapaneseDictionaryTest.data()));

  static final String[] MESSAGES = {
    "王老师在吗", "王先生はいますか", "八点二十见", "八時二十分に会いましょう", "周末怎么过的", "週末はどう過ごしましたか",
    "我到了你在哪", "着きました。どこにいますか", "我吃了你呢", "食べました。あなたは？", "数据线借一下", "充電ケーブルを貸してください",
    "走路要十分钟左右", "歩いて十分くらいかかります", "把钥匙给我", "鍵を渡してください",
  };

  static final String[] CHANGES = {
    "会议改到明天了", "会議は明日に変更になりました", "钥匙忘带了", "鍵を忘れました", "手机还没修好", "スマホはまだ直っていません",
    "票已经卖完了", "チケットはもう売り切れました", "不确定能不能去", "行けるかどうか分かりません", "膝盖受伤了", "膝を怪我しました",
    "电影几点", "映画は何時ですか", "找到了钥匙", "鍵が見つかりました",
  };

  static final String[] REPORTS = {
    "他说他不来了", "彼はもう来ないと言っていました", "没想到这么贵", "こんなに高いとは思いませんでした", "我没事别担心", "大丈夫です。心配しないでください",
    "太贵了便宜点", "高すぎます。安くしてください", "有问题就问我", "問題があったら私に聞いてください", "我知道我是对的", "自分が正しいのは分かっています",
    "跟他说谢谢", "彼にありがとうと言ってください", "不知道买什么", "何を買えばいいか分かりません", "求求你别开枪", "お願いします。撃たないでください",
  };

  static final String[] PLANS = {
    "下班去喝酒", "仕事が終わったらお酒を飲みに行きます", "到家了说一声", "家に着いたら教えてください", "带孩子去公园", "子供を公園に連れて行きます",
    "我送你去机场", "空港まで送ります", "学会了游泳", "泳げるようになりました", "吃完再走", "食べ終わってから行ってください",
    "写完作业再玩", "宿題が終わってから遊んでください", "感谢大家的支持", "皆さん、応援ありがとうございます", "谢谢你救了我", "救ってくれてありがとうございます",
    "越早越好", "早ければ早いほどいいです", "要是能去就好了", "行けたらいいんですけど",
  };

  static final String[] REQUESTS = {
    "要不去看电影", "映画を見に行きませんか", "要不明天吧", "明日にしましょうか", "今天还要加班", "今日は残業しないといけません",
    "有男朋友了吗", "彼氏ができましたか", "身高多少", "身長は何センチですか", "门票多少", "入場券はいくらですか", "罚款两百", "罰金は二百元です",
    "给妈妈买了花", "母に花を買いました", "多住几天", "もう数日泊まってください", "声音大一点", "音をもう少し大きくしてください",
    "来车站接我", "駅まで迎えに来てください", "这趟车去新宿吗", "この車は新宿に行きますか",
  };

  static final String[] ACTIONS = {
    "查一下地图", "地図を調べてください", "我查一下地图", "地図を調べます", "借我看看笔记", "ノートをちょっと見せてください",
    "先借我五百", "とりあえず五百元貸してください", "走错方向了", "方向を間違えました", "你唱得真好", "歌が上手ですね", "跑得很快", "走るのがとても速いです",
    "会走路了吗", "歩けるようになりましたか", "垃圾记得扔", "ごみを忘れずに捨ててください", "门别关", "ドアは閉めないでください",
    "煤气关了吗", "ガスはもう止めましたか", "这件有大号吗", "これのLサイズはありますか", "一张多少钱", "一枚いくらですか", "会议两个小时", "会議は二時間です",
    "一共五个人", "全部で五人です", "妈我到家了", "お母さん、家に着きました", "过来帮忙", "手伝いに来てください",
  };

  static final String[] DAILY = {
    "买瓶水回来", "お水を買ってきてください", "那就火锅吧", "じゃあ、火鍋にしましょう", "可乐要不要", "コーラはいりますか",
    "再来两瓶啤酒", "ビールをもう二本お願いします", "转你一百", "百元送金します", "别说那么大声", "そんなに大きな声で話さないでください",
    "别剪太短", "あまり短く切らないでください", "别放太多盐", "塩を入れすぎないでください", "花了五百块", "五百元かかりました", "手好冷", "手が冷たいです",
    "尺寸偏大", "サイズは大きめです", "看什么看", "何を見ているんですか", "什么时候出结果", "結果はいつ出ますか", "怀念小时候", "子供の頃が懐かしいです",
    "一句话都没说", "一言も言いませんでした", "还是日本好", "やっぱり日本がいいです", "订不到酒店", "ホテルが取れません",
    "连不上蓝牙", "Bluetoothにつながりません", "这只是个玩笑", "これはただの冗談です", "这只是我的想法", "これは私の考えに過ぎません",
    "累得不想动", "疲れて動きたくないです", "周六不行周日可以", "土曜日はだめですが、日曜日は大丈夫です",
  };

  static final String[] TERSE = {
    "吃药没", "もう薬を飲みましたか", "到家没", "家に着きましたか", "关灯睡觉", "電気を消して寝ます", "开门进去", "ドアを開けて入ります",
    "带他走", "彼を連れていきます", "还缺两个人", "あと二人足りません", "差十块钱", "十元足りません", "喝不完", "飲みきれません",
    "多喝水少喝酒", "水をたくさん飲んで、あまりお酒を飲まないでください", "请你喝咖啡", "コーヒーをごちそうします", "请我吃饭", "ご飯をごちそうしてください",
    "饭谁做", "ご飯は誰が作りますか", "那是谁做的", "それは誰が作ったんですか", "窗帘该洗了", "カーテンをそろそろ洗わないといけません",
    "再喝一杯", "もう一杯飲みます", "再炒个青菜", "青菜をもう一つ炒めます", "大概十分钟", "だいたい十分です", "不到一个小时", "一時間足らずです",
    "三十块左右", "三十元くらいです", "大概三点", "三時ごろです", "中午吃的什么", "お昼は何を食べたんですか", "网购上瘾了", "ネットショッピングにはまっています",
    "汤很热", "スープはとても熱いです", "天很热", "とても暑いです", "数学课几点", "数学の授業は何時ですか", "像妈妈", "母に似ています",
  };

  static String translate(String line)
  {
    JapaneseGrammar.Text t = GRAMMAR.translate(line);
    return (t == null) ? null : t.writing;
  }

  static void check(String[] lines)
  {
    for (int i = 0; i < lines.length; i += 2)
      assertEquals(lines[i], lines[i + 1], translate(lines[i]));
  }

  /** [JapaneseMessages]: what people write to each other to meet and to ask for things. */
  @Test
  public void messages() { check(MESSAGES); }

  /** [JapaneseChanges]: what happened to a thing or to a plan. */
  @Test
  public void changes() { check(CHANGES); }

  /** [JapaneseReports]: what someone said, knows or thinks, and two sentences without a comma. */
  @Test
  public void reports() { check(REPORTS); }

  /** [JapanesePlans]: two actions, one after the other, and what one hopes for. */
  @Test
  public void plans() { check(PLANS); }

  /** [JapaneseRequests]: suggestions, questions about amounts and what someone should do. */
  @Test
  public void requests() { check(REQUESTS); }

  /** [JapaneseActions]: what is done with a thing and how. */
  @Test
  public void actions() { check(ACTIONS); }

  /** [JapaneseDaily]: short patterns of everyday messages. */
  @Test
  public void daily() { check(DAILY); }

  /** [JapaneseTerse]: messages that leave something out. */
  @Test
  public void terse() { check(TERSE); }

  @Test
  public void readings()
  {
    assertEquals("でんわしてきいてみてください", GRAMMAR.translate("打电话问问").reading);
    assertEquals("あとふたりたりません", GRAMMAR.translate("还缺两个人").reading);
    assertEquals("ヨガのレッスンはなんじですか", GRAMMAR.translate("瑜伽课几点").reading);
  }

  /** These look like one of the patterns but mean something else. */
  @Test
  public void other_meanings()
  {
    String[] lines = {
      "房间很热", "部屋はとても暑いです", "他带我们去", "彼は連れて行ってくれます", "大概三点到", "たぶん三時に着きます",
      "明天一起去", "明日一緒に行きませんか", "坐车回家", "車で家に帰ります", "大概一年前", "だいたい一年前です",
      "别担心", "心配しないでください", "再见", "さようなら",
    };
    check(lines);
    for (String line : new String[]{ "找到工作睡觉", "准备好走了吗", "花好多", "别太", "还差", "多少", "谁谁", "该了" })
      assertNull(line, translate(line));
  }

  static List<String> all_messages()
  {
    List<String> r = new ArrayList<String>();
    for (String[] lines : new String[][]{ MESSAGES, CHANGES, REPORTS, PLANS, REQUESTS, ACTIONS, DAILY, TERSE })
      for (int i = 0; i < lines.length; i += 2)
        r.add(lines[i]);
    return r;
  }

  /** A translation is looked for while the message is still being typed. */
  @Test
  public void unfinished_messages()
  {
    for (String line : all_messages())
      for (int i = 0; i < line.length(); i++)
        for (int j = i + 1; j <= line.length(); j++)
          for (String end : new String[]{ "", "吗", "吧", "了", "没", "的" })
          {
            String part = line.substring(i, j) + end;
            JapaneseGrammarTest.check_text(part, GRAMMAR.translate(part));
          }
  }

  /** Nothing that is typed stops the keyboard. */
  @Test
  public void odd_lines()
  {
    for (String line : new String[]{ "哪个好", "什么好什么好", "越越越", "如果的话如果的话", "了了了了", "没没没", "多少多少",
        "谁谁谁", "一一一", "得得得", "只是只是", "大概大概左右", "再再再再", "吧吧吧", "请你请你", "借我借我", "像啊", "只是而已",
        "大概左右", "再个吧", "带走", "别太多了", "小心啊", "没没", "休假取还是朋友" })
      JapaneseGrammarTest.check_text(line, GRAMMAR.translate(line));
    List<String> pieces = new ArrayList<String>();
    for (String line : all_messages())
      for (int i = 0; i < line.length(); i += 2)
        pieces.add(line.substring(i, Math.min(line.length(), i + 1 + i % 3)));
    Random random = new Random(1);
    for (int i = 0; i < 8000; i++)
    {
      StringBuilder b = new StringBuilder();
      for (int n = 2 + random.nextInt(4); n > 0; n--)
        b.append(pieces.get(random.nextInt(pieces.size())));
      JapaneseGrammarTest.check_text(b.toString(), GRAMMAR.translate(b.toString()));
    }
  }
}
