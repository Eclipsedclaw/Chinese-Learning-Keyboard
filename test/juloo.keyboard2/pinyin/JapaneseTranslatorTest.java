package juloo.keyboard2.pinyin;

import java.nio.IntBuffer;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class JapaneseTranslatorTest
{
  static final String[] WORDS = {
    "咖啡\t\tコーヒー\tn",
    "喝咖啡\tコーヒーを飲む\tコーヒーをのむ\t5",
    "图书馆\t=図書館\tとしょかん\tn",
    "苹果\t\tりんご\tn",
    "我们\t私たち\tわたしたち\tn",
    "你好\t\tこんにちは\tp",
    "好像\t\tみたい",
    "怎么\t\tどうやって",
    "想\t思う\tおもう",
    "牛\t牛\tうし\tn",
    "弹琴\tピアノを弾く\tピアノをひく\t5",
    "对牛弹琴\t\t",
    "安静\t静か\tしずか\ta",
    "下来\t降りる\tおりる\t1",
    "对\t正しい\tただしい",
    "知道\t知る\tしる\t5",
    "我不知道\t分かりません\tわかりません\tp",
    "好的\t分かりました\tわかりました\tp",
    "开始吧\t始めましょう\tはじめましょう\tp",
    "帮\t手伝う\tてつだう\t5",
  };

  static JapaneseTranslator make(String... words)
  {
    return new JapaneseTranslator(JapaneseDictionaryTest.make(words),
        PinyinDecoderTest.dict());
  }

  final JapaneseTranslator t = make(WORDS.clone());

  /** Arguments are words followed by their syllables: "你好 ni hao". */
  static int[] words(String... words)
  {
    int[] res = new int[words.length];
    for (int i = 0; i < words.length; i++)
    {
      String[] w = words[i].split(" ", 2);
      res[i] = PinyinDecoderTest.dict().find_word(w[0], w[1].split(" "));
      assertNotEquals(words[i], PinyinDictionary.NO_WORD, res[i]);
    }
    return res;
  }

  /** The translations with the position and the text they are about. Those made
      by [JapaneseGrammar] start with "≈". */
  static String parts(List<JapaneseTranslator.Part> parts)
  {
    StringBuilder b = new StringBuilder();
    for (JapaneseTranslator.Part p : parts)
      b.append(b.length() == 0 ? "" : " ").append(p.start)
        .append(p.word.chinese).append("=").append(p.mark)
        .append(p.word.writing);
    return b.toString();
  }

  void check(String expected, String... words)
  {
    // Doesn't hide exceptions
    assertEquals(expected, parts(t.translate_text(words(words))));
    assertEquals(expected, parts(t.translate(words(words))));
  }

  static final String COFFEE = "咖啡 ka fei";
  static final String LIBRARY = "图书馆 tu shu guan";
  static final String APPLE = "苹果 ping guo";

  @Test
  public void single_word()
  {
    check("0咖啡=コーヒー", COFFEE);
    check("0图书馆=図書館", LIBRARY);
    check("", "电影 dian ying");
    check("");
  }

  @Test
  public void whole_text()
  {
    // In the dictionary
    check("0喝咖啡=コーヒーを飲む", "喝 he", COFFEE);
    // Translated by [JapaneseGrammar]
    check("0我想喝咖啡=≈コーヒーを飲みたいです", "我 wo", "想 xiang", "喝 he",
        COFFEE);
    assertEquals("コーヒーをのみたいです", t.translate(words("我 wo",
            "想 xiang", "喝 he", COFFEE)).get(0).word.reading);
  }

  /** 把 is often proposed at the end of a sentence in place of 吧. */
  @Test
  public void wrong_last_character()
  {
    String[] line = { "我们 wo men", "喝 he", COFFEE, "吧 ba" };
    check("0我们喝咖啡吧=≈コーヒーを飲みましょう", line);
    line[3] = "把 ba";
    check("0我们喝咖啡把=≈コーヒーを飲みましょう", line);
    check("0开始吧=始めましょう", "开始 kai shi", "吧 ba");
    check("0开始把=始めましょう", "开始 kai shi", "把 ba");
    // The sentence continues
    check("0你帮我吧=≈私を手伝ってください", "你 ni", "帮 bang", "我 wo",
        "吧 ba");
    check("1帮=手伝う", "你 ni", "帮 bang", "我 wo", "把 ba");
    check("0咖啡=コーヒー", COFFEE, "把 ba");
    check("", "把 ba");
  }

  @Test
  public void separate_words()
  {
    check("0咖啡=コーヒー 2图书馆=図書館 5苹果=りんご", COFFEE, LIBRARY, APPLE);
    // The longest texts are preferred
    check("0苹果=りんご 2喝咖啡=コーヒーを飲む 5图书馆=図書館", APPLE, "喝 he",
        COFFEE, LIBRARY);
    // They don't start or end in the middle of a word
    check("1好像=みたい 3苹果=りんご", "你 ni", "好像 hao xiang", APPLE);
  }

  /** Words like 我们 are not interesting in a sentence and words like 对 have an
      other meaning. */
  @Test
  public void common_words()
  {
    check("0我们=私たち", "我们 wo men");
    check("0苹果=りんご 4图书馆=図書館", APPLE, "我们 wo men", LIBRARY);
    check("0对=正しい", "对 dui");
    check("1苹果=りんご", "对 dui", APPLE);
  }

  /** What is said on its own is not said in the same way in a sentence. */
  @Test
  public void complete_lines()
  {
    check("0好的=分かりました", "好的 hao de");
    check("0苹果=りんご 4图书馆=図書館", APPLE, "好的 hao de", LIBRARY);
    check("0我不知道=分かりません", "我 wo", "不知道 bu zhi dao");
    check("0苹果=りんご 6知道=知る", APPLE, "电影 dian ying", "我 wo",
        "不知道 bu zhi dao");
    // Greetings are
    check("0你好=こんにちは 2苹果=りんご 4图书馆=図書館", "你好 ni hao", APPLE,
        LIBRARY);
  }

  @Test
  public void divided_words()
  {
    check("1怎么=どうやって", "不怎么 bu zen me");
    check("0苹果=りんご", APPLE, "不怎么 bu zen me");
    check("1想=思う", "不想 bu xiang");
    // Nothing about the end of a verb
    check("0安静=静か", "安静下来 an jing xia lai");
    // The meaning is not the one of the words that it is made of
    check("", "对牛弹琴 dui niu tan qin");
    check("0苹果=りんご", APPLE, "对 dui", "牛 niu", "弹琴 tan qin");
  }

  @Test
  public void letters()
  {
    assertEquals(0, t.translate(new int[]{ PinyinDictionary.NO_WORD }).size());
    int[] w = words(APPLE, COFFEE);
    w[1] = PinyinDictionary.NO_WORD;
    assertEquals(0, t.translate(w).size());
  }

  /** A mistake must not prevent from typing. */
  @Test
  public void exceptions()
  {
    int[] unknown = new int[]{ PinyinDictionary.word_id(2, 0xFFFFFF) };
    try
    {
      t.translate_text(unknown);
      fail();
    }
    catch (RuntimeException e) {}
    assertEquals(0, t.translate(unknown).size());
    assertEquals(0, t.translate(unknown).size());
    check("0苹果=りんご", APPLE);
  }

  /** The translation of a candidate. */
  String whole(String input, String text)
  {
    for (PinyinDecoder.Candidate c
        : PinyinDecoderTest.decode(input).candidates)
      if (c.text.equals(text))
      {
        JapaneseTranslator.Part p = t.translate_whole(c);
        return (p == null) ? null : p.mark + p.word.writing;
      }
    throw new AssertionError("No such candidate: " + text);
  }

  @Test
  public void whole_candidates()
  {
    assertEquals("図書館", whole("tushuguan", "图书馆"));
    assertEquals("りんご", whole("pingguo", "苹果"));
    assertEquals("こんにちは", whole("nihao", "你好"));
    assertEquals("≈コーヒーを飲みます", whole("wohekafei", "我喝咖啡"));
    // Only some of its words are translated
    assertEquals("0图书馆=図書館",
        parts(t.translate(words(LIBRARY, "下雨 xia yu"))));
    assertNull(whole("tushuguanxiayu", "图书馆下雨"));
    // Not translated
    assertNull(whole("xiayu", "下雨"));
    assertNull(whole("nihaovv", PinyinDecoderTest.best("nihaovv")));
  }

  @Test
  public void cache()
  {
    assertSame(t.translate(words(APPLE)), t.translate(words(APPLE)));
    for (int row = 0; row < JapaneseTranslator.CACHE_SIZE * 2; row++)
    {
      t.translate(new int[]{ PinyinDictionary.word_id(2, row) });
      t.translate(words(APPLE)); // Often used
    }
    assertEquals(JapaneseTranslator.CACHE_SIZE, t._cache.size());
    assertTrue(t._cache.containsKey(IntBuffer.wrap(words(APPLE))));
    check("0苹果=りんご", APPLE);
  }
}
