package juloo.keyboard2.pinyin;

import org.junit.Test;
import static org.junit.Assert.*;

public class JapaneseNamesTest
{
  static final String[] WORDS = {
    "汤姆\t\tトム\th", "杰瑞\t\tジェリー\th", "李白\t=李白\tりはく\th",
    "小林\t=小林\tこばやし\th", "维特\t\tウィット\th", "海德\t\tハイド\th", "罗斯\t\tロス\th",
    "老师\t先生\tせんせい\tn", "家\t家\tいえ\tl", "电影\t映画\tえいが\tn",
    "来\t来る\tくる\tk", "看\t見る\tみる\t1", "漂亮\t\tきれい\ta", "日语\t日本語\tにほんご\tn",
    "晚安\t\tおやすみなさい\tp", "谢谢\t\tありがとうございます\tp",
    "你在哪\t\tどこにいますか\tp", "生日快乐\tお誕生日おめでとうございます\tおたんじょうびおめでとうございます\tp",
    // Words that have the same characters as a name
    "语文\t国語\tこくご\tn", "总是\t\tいつも", "曾经\t\tかつて", "理解\t=理解\tりかい\tz",
    "思维\t思考\tしこう\tn", "特点\t特徴\tとくちょう\tn", "上海\t=上海\tシャンハイ\tl",
    "德国\t\tドイツ\tl", "俄罗斯\t\tロシア\tl", "小范围\t\t", "总结\tまとめる\tまとめる\t1",
  };

  final JapaneseDictionary dict = JapaneseDictionaryTest.make(WORDS.clone());
  final JapaneseNames names = new JapaneseNames(dict);
  final JapaneseGrammar g = new JapaneseGrammar(dict);

  /** [expected] is the line with A, B… in place of the names followed by how
      each name is written and read. */
  void check(String line, String expected)
  {
    JapaneseNames.Line l = names.find(line);
    if (l == null)
    {
      assertNull(line, expected);
      return;
    }
    StringBuilder b = new StringBuilder();
    for (char c : l.text.toCharArray())
      b.append(JapaneseNames.is_name(c) ? (char)('A' + c - JapaneseNames.FIRST) : c);
    for (JapaneseGrammar.Text n : l.names)
      b.append(" ").append(n.writing).append(" ").append(n.reading);
    assertEquals(line, expected, b.toString());
  }

  void check_nobody(String... lines)
  {
    for (String l : lines)
      check(l, null);
  }

  void check_sentence(String line, String writing)
  {
    JapaneseGrammar.Text t = g.translate(line);
    assertEquals(line, writing, (t == null) ? null : t.writing);
  }

  @Test
  public void in_the_dictionary()
  {
    check("汤姆在家", "A在家 トム トム");
    check("我和汤姆去看电影", "我和A去看电影 トム トム");
    check("汤姆和杰瑞", "A和B トム トム ジェリー ジェリー");
    check("李白是诗人", "A是诗人 李白 りはく");
    check("汤姆老师", "A トム先生 トムせんせい");
    check("汤姆先生", "A トムさん トムさん");
    check_nobody("", "今天下雨", "汤", "姆");
    assertTrue(names.find("汤姆在家").known);
    assertFalse(names.find("王老师在家").known);
  }

  @Test
  public void titles()
  {
    check("王老师在吗", "A在吗 王先生 おうせんせい");
    check("李总在开会", "A在开会 李社長 りしゃちょう");
    check("张先生您好", "A您好 張さん ちょうさん");
    check("小李老师来了", "A来了 李先生 りせんせい");
    check("我姓王", "我姓A 王 おう");
    check("你姓王吗", "你姓A吗 王 おう");
    // People don't call themselves さん
    check("我是王老师", "我是A 王 おう");
    check("我是李经理", "我是A マネージャーの李 マネージャーのり");
  }

  @Test
  public void nicknames()
  {
    check("小王来了", "A来了 王さん おうさん");
    check("老张你在吗", "A你在吗 張さん ちょうさん");
    check("我是小王", "我是A 王 おう");
    check("小林来了", "A来了 小林 こばやし"); // Not 林さん
  }

  /** The characters of a name belong to other words. */
  @Test
  public void not_names()
  {
    check_nobody("李总是", "曾经理解", "张总结", "语文老师", "这周老师没来", "思维特点",
        "上海德国", "俄罗斯很大", "小范围", "老师", "经理");
  }

  @Test
  public void many_names()
  {
    check("汤姆杰瑞汤姆杰瑞", "ABCD トム トム ジェリー ジェリー トム トム ジェリー ジェリー");
    check_nobody("汤姆杰瑞汤姆杰瑞汤姆");
    assertNull(g.translate("汤姆杰瑞汤姆杰瑞汤姆"));
  }

  @Test
  public void in_sentences()
  {
    check_sentence("汤姆来了", "トムが来ました");
    check_sentence("我喜欢汤姆", "トムが好きです");
    check_sentence("我叫汤姆", "トムと言います");
    check_sentence("我是小王", "王です");
    check_sentence("这是王老师", "こちらは王先生です");
    check_sentence("小王在吗", "王さんはいますか");
    check_sentence("王老师很漂亮", "王先生はとてもきれいです");
    check_sentence("汤姆老师", "トム先生");
    assertEquals("おうせんせいはとてもきれいです", g.translate("王老师很漂亮").reading);
  }

  /** What is said to the person who is named. */
  @Test
  public void called()
  {
    check_sentence("晚安汤姆", "おやすみなさい、トム");
    check_sentence("谢谢王老师", "ありがとうございます、王先生");
    check_sentence("王老师好", "王先生、こんにちは");
    check_sentence("汤姆你在哪", "トム、どこにいますか");
    check_sentence("王老师生日快乐", "王先生、お誕生日おめでとうございます");
    check_sentence("祝王老师生日快乐", "王先生、お誕生日おめでとうございます");
    check_sentence("汤姆别来", "トム、来ないでください");
  }

  /** Nothing of the characters that take the place of the names is left. */
  @Test
  public void no_placeholder()
  {
    String[] said = { "", "来了", "在吗", "的", "和", "好", "很漂亮", "你在哪", "我", "谢谢", "喜欢", "给", "了" };
    for (String a : said)
      for (String b : said)
        for (String name : new String[]{ "汤姆", "王老师", "小王", "汤姆和杰瑞" })
        {
          JapaneseGrammar.Text t = g.translate(a + name + b);
          if (t != null)
            for (char c : (t.writing + t.reading).toCharArray())
              assertFalse(a + name + b, JapaneseNames.is_name(c));
        }
  }
}
