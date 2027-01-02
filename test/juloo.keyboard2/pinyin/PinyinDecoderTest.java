package juloo.keyboard2.pinyin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class PinyinDecoderTest
{
  static PinyinDictionary _dict = null;

  static PinyinDictionary dict()
  {
    try
    {
      if (_dict == null)
        _dict = new PinyinDictionary(
            Files.readAllBytes(Paths.get("assets/pinyin.dict")));
      return _dict;
    }
    catch (IOException e) { throw new RuntimeException(e); }
  }

  static PinyinDecoder.Result decode(String input)
  {
    return decode(input, Collections.<String>emptyList());
  }

  static PinyinDecoder.Result decode(String input, List<String> syllables)
  {
    return new PinyinDecoder(dict(), null, null).decode(input, syllables,
        PinyinDictionary.NO_WORD);
  }

  static List<String> choices(PinyinDecoder.Result r)
  {
    List<String> l = new ArrayList<String>();
    for (PinyinDecoder.Choice c : r.choices())
      l.add(c.letters);
    return l;
  }

  static String best(String input)
  {
    return decode(input).candidates.get(0).text;
  }

  static List<String> texts(String input)
  {
    List<String> l = new ArrayList<String>();
    for (PinyinDecoder.Candidate c : decode(input).candidates)
      l.add(c.text);
    return l;
  }

  @Test
  public void words()
  {
    assertEquals("你好", best("nihao"));
    assertEquals("中国", best("zhongguo"));
    assertEquals("微信", best("weixin"));
    assertEquals("支付宝", best("zhifubao"));
    assertEquals("我", best("wo"));
    assertEquals("女", best("nv"));
    // Alternative spelling
    assertEquals(best("lve"), best("lue"));
  }

  @Test
  public void sentences()
  {
    assertEquals("我今天很开心", best("wojintianhenkaixin"));
    assertEquals("明天下午三点见", best("mingtianxiawusandianjian"));
    assertEquals("我们去吃饭吧", best("womenquchifanba"));
    assertEquals("中国人民银行", best("zhongguorenminyinhang"));
  }

  @Test
  public void separator()
  {
    assertEquals("西安", best("xi'an"));
    assertEquals("xi an", decode("xi'an").reading);
    assertEquals("xian", decode("xian").reading);
    assertTrue(texts("xian").contains("西安"));
    assertEquals("西", best("xi'"));
  }

  @Test
  public void incomplete()
  {
    assertEquals("中国", best("zhongg"));
    assertEquals("中国", best("zg"));
    assertEquals("我们", best("wom"));
    assertTrue(texts("nh").contains("你好"));
    assertEquals("zhong g", decode("zhongg").reading);
  }

  @Test
  public void not_pinyin()
  {
    assertEquals("我v", best("wov"));
    assertEquals("iu", best("iu"));
    assertEquals(0, decode("").candidates.size());
  }

  /** The first candidate replaces the entire input. The other candidates are
      sorted by the number of letters they replace. */
  @Test
  public void candidates_order()
  {
    List<PinyinDecoder.Candidate> l = decode("nihao").candidates;
    int prev = 5;
    for (PinyinDecoder.Candidate c : l)
    {
      assertTrue(c.length > 0 && c.length <= prev);
      prev = c.length;
    }
    assertEquals(2, prev);
    assertEquals(l.size(), new HashSet<String>(texts("nihao")).size());
    for (String s : new String[]{ "a", "xianv", "zhzh", "hello", "x''y" })
      assertEquals(s.length(), decode(s).candidates.get(0).length);
  }

  /** Digits stand for the letters written on the keys of a phone. */
  @Test
  public void digits()
  {
    assertEquals("你好", best("64426"));
    assertEquals("中国", best("94664486"));
    assertEquals("我们", best("96636"));
    assertEquals("支付宝", best("9443" + "8226"));
    assertEquals("女", best("n8"));
    // Mixed with letters and separators
    assertEquals("你好", best("n4h26"));
    assertEquals("你", best("6i"));
    assertTrue(texts("94'26").contains("西安"));
    // Incomplete
    assertEquals("中国", best("946644"));
    assertEquals("z", decode("9'g86").letters.substring(0, 1));
  }

  /** Digits are never shown to the user. */
  @Test
  public void digits_reading()
  {
    assertEquals("ni hao", decode("64426").reading);
    assertEquals("nihao", decode("64426").letters);
    assertEquals("xi'an", decode("x4'26").letters);
    assertEquals("xi an", decode("x4'26").reading);
    for (String s : new String[]{ "2", "7", "99", "9999", "2'3", "444444",
      "98765432", "z8v2", "5555'5555" })
    {
      PinyinDecoder.Result r = decode(s);
      assertEquals(s.length(), r.letters.length());
      assertTrue(r.letters, r.letters.matches("[a-z']+"));
      assertTrue(r.reading, r.reading.matches("[a-z ]+"));
      assertEquals(s.length(), r.candidates.get(0).length);
    }
  }

  @Test
  public void choices_of_syllables()
  {
    List<String> l = choices(decode("94664"));
    assertEquals("zhong", l.get(0));
    assertTrue(l.containsAll(Arrays.asList("xiong", "yin", "xin", "zi", "yi")));
    // The first choice is the current reading
    for (String s : new String[]{ "64426", "9424", "748264", "xian", "7" })
      assertEquals(decode(s).reading.split(" ")[0], choices(decode(s)).get(0));
    // Incomplete syllables
    assertEquals(new HashSet<String>(Arrays.asList("w", "x", "y", "z")),
        new HashSet<String>(choices(decode("9"))));
    // An other spelling of the same syllable
    l = choices(decode("583"));
    assertTrue(l.contains("lve") && !l.contains("lue"));
    assertEquals("lue", choices(decode("lue")).get(0));
    assertEquals(0, choices(decode("")).size());
  }

  @Test
  public void known_syllables()
  {
    PinyinDecoder.Result r = decode("mi426", Arrays.asList("mi"));
    assertEquals("mi", r.reading.split(" ")[0]);
    assertTrue(choices(r).contains("hao"));
    assertFalse(choices(r).contains("mi"));
    for (PinyinDecoder.Candidate c : r.candidates)
      assertFalse(c.text, c.text.startsWith("你"));
    // "xian" is no longer a possible reading
    r = decode("xian", Arrays.asList("xi"));
    assertEquals("西安", r.candidates.get(0).text);
    assertEquals(0, choices(decode("xian", Arrays.asList("xi", "an"))).size());
  }

  @Test
  public void rare_characters()
  {
    // Outside of the basic multilingual plane
    assertTrue(texts("cei").contains(new String(Character.toChars(0x24B62))));
    assertTrue(texts("biang").size() > 0);
  }

  @Test
  public void find_word()
  {
    PinyinDictionary d = dict();
    int w = d.find_word("银行", new String[]{ "yin", "hang" });
    assertEquals("银行", d.word(w));
    assertEquals(2, PinyinDictionary.word_length(w));
    assertEquals(PinyinDictionary.NO_WORD,
        d.find_word("银行", new String[]{ "yin", "xing" }));
    assertEquals(PinyinDictionary.NO_WORD,
        d.find_word("银行", new String[]{ "yin", "foo" }));
    assertEquals(PinyinDictionary.NO_WORD, d.find_word("", new String[]{}));
  }

  static String pinyin(String input, String text)
  {
    for (PinyinDecoder.Candidate c : decode(input).candidates)
      if (c.text.equals(text))
        return c.pinyin();
    throw new AssertionError("No such candidate: " + text);
  }

  @Test
  public void pinyin_of_candidates()
  {
    assertEquals("tu shu guan", pinyin("tushuguan", "图书馆"));
    assertEquals("tu shu", pinyin("tushuguan", "图书"));
    assertEquals("wo xiang qu tu shu guan",
        pinyin("woxiangqutushuguan", "我想去图书馆"));
    // Even if it is not what was typed
    assertEquals("zhong guo", pinyin("zg", "中国"));
    assertEquals("zhong guo", pinyin("94664486", "中国"));
    assertEquals("xi an", pinyin("xi'an", "西安"));
    // This letter is typed with 'v'
    assertEquals("nü er", pinyin("nver", "女儿"));
    assertEquals("lüe", pinyin("lue", "略"));
    // Not entirely converted
    assertNull(decode("nihaovv").candidates.get(0).pinyin());
  }

  static PinyinDecoder.Result decode_english(String input,
      LearnedEnglish learned)
  {
    return new PinyinDecoder(dict(), null,
        new EnglishWords(EnglishWordsTest.dict(), learned))
      .decode(input, Collections.<String>emptyList(), PinyinDictionary.NO_WORD);
  }

  /** The first candidates. */
  static String english(String input, int count)
  {
    List<String> l = new ArrayList<String>();
    for (PinyinDecoder.Candidate c : decode_english(input, null).candidates)
      if (l.size() < count)
        l.add(c.text);
    return String.join(" | ", l);
  }

  /** What doesn't make sense in Chinese. */
  @Test
  public void english_words()
  {
    assertEquals("hello", english("43556", 1));
    PinyinDecoder.Result r = decode_english("43556", null);
    PinyinDecoder.Candidate c = r.candidates.get(0);
    assertEquals("hello", r.reading);
    assertEquals("hello", r.letters);
    assertEquals(5, c.length);
    assertArrayEquals(new int[]{ PinyinDictionary.ENGLISH_WORD }, c.words);
    assertEquals("[hello]", c.english.toString());
    assertNull(c.pinyin());
    // Syllables are still chosen in Pinyin
    assertTrue(choices(r).containsAll(Arrays.asList("ge", "he")));
    assertEquals("thank you", english("84265968", 1));
  }

  /** Chinese words come first. */
  @Test
  public void english_after_chinese()
  {
    assertEquals("那么 | 矛盾 | 南方 | name | 南非", english("6263", 5));
    assertEquals("那么", decode_english("6263", null).candidates.get(0).text);
    assertEquals("na me", decode_english("6263", null).reading);
    LearnedEnglish l = new LearnedEnglish();
    // Typed on an other layout
    l.learn("name", false, 20);
    assertEquals("name", decode_english("6263", l).candidates.get(3).text);
    // Chosen in place of Chinese. What is usually typed stays the first.
    for (int i = 0; i < 50; i++)
    {
      l.learn("name", true, 1);
      assertEquals("那么", decode_english("6263", l).candidates.get(0).text);
      assertEquals("name", decode_english("6263", l).candidates.get(1).text);
    }
  }

  /** Without the English words, the candidates are the same as if there was no
      English dictionary. */
  @Test
  public void english_doesnt_change_chinese()
  {
    LearnedEnglish l = new LearnedEnglish();
    l.learn("good", true, 10);
    l.learn("name", true, 10);
    for (String s : new String[]{ "2", "43", "64", "435", "466", "6263", "4663",
      "43556", "64426", "94664486", "96966", "5683", "7376", "8378", "2253",
      "96736", "73763", "4355664426", "6442643556", "646484264338464",
      "94664486736", "3434", "46639675", "x4'26", "436'64", "7883686",
      "96946826546443654824", "hello", "nihao" })
    {
      List<String> chinese = new ArrayList<String>();
      for (PinyinDecoder.Candidate c : decode_english(s, l).candidates)
        if (c.english.size() == 0)
          chinese.add(c.text);
        else
          assertTrue(c.text, c.length >= EnglishWords.MIN_LENGTH);
      assertEquals(s, texts(s), chinese);
    }
  }

  /** There is always something in Chinese between them. */
  @Test
  public void english_is_spread()
  {
    for (String s : new String[]{ "6463", "2253", "729", "269", "627", "7867",
      "7243", "5433" })
    {
      List<PinyinDecoder.Candidate> l = decode_english(s, null).candidates;
      assertEquals(s, 0, l.get(0).english.size());
      int chinese = 0;
      int english = 0;
      int total = 0;
      for (PinyinDecoder.Candidate c : l)
      {
        if (c.length < s.length())
          break;
        if (c.english.size() == 0)
        {
          if (english > 0)
            chinese = 0;
          english = 0;
          chinese++;
          continue;
        }
        if (english == 0)
          assertTrue(s, chinese >= (total == 0
                ? PinyinDecoder.CHINESE_BEFORE_ENGLISH
                : PinyinDecoder.CHINESE_BETWEEN_ENGLISH));
        english++;
        total++;
        assertTrue(s, english <= PinyinDecoder.MAX_ENGLISH_TOGETHER);
      }
      assertTrue(s, total > 0);
    }
  }

  @Test
  public void english_in_a_sentence()
  {
    assertEquals("你好hello", english("6442643556", 1));
    PinyinDecoder.Result r = decode_english("6442643556", null);
    assertEquals("ni hao hello", r.reading);
    assertEquals("nihaohello", r.letters);
    assertEquals("hello你好", english("4355664426", 1));
    r = decode_english("4355664426", null);
    assertEquals("hello ni hao", r.reading);
    assertEquals("hellonihao", r.letters);
    // Consecutive English words are separated
    assertEquals("hello world", english("4355696753", 1));
    r = decode_english("4355696753", null);
    assertEquals("hello world", r.reading);
    assertEquals("hello world", r.letters);
    assertEquals("明天meeting", english("646484266338464", 1));
    assertEquals("我喜欢Python", english("96944826" + "798466", 1));
    // The beginning of a sentence can be chosen on its own
    boolean found = false;
    for (PinyinDecoder.Candidate c
        : decode_english("4355664426", null).candidates)
      if (c.text.equals("hello"))
      {
        assertEquals(5, c.length);
        found = true;
      }
    assertTrue(found);
  }

  @Test
  public void english_and_separators()
  {
    PinyinDecoder.Result r = decode_english("43556'64426", null);
    assertEquals("hello你好", r.candidates.get(0).text);
    assertEquals("hello ni hao", r.reading);
    assertEquals("hello'nihao", r.letters);
    r = decode_english("43556'", null);
    assertEquals("hello", r.candidates.get(0).text);
    assertEquals(6, r.candidates.get(0).length);
    assertEquals("hello'", r.letters);
    for (PinyinDecoder.Candidate c
        : decode_english("435'56", null).candidates)
      assertNotEquals("hello", c.text);
  }

  /** Words are completed when it can't be Pinyin. */
  @Test
  public void english_completed()
  {
    PinyinDecoder.Result r = decode_english("4663967", null);
    assertEquals("homework", r.candidates.get(0).text);
    assertEquals(7, r.candidates.get(0).length);
    assertEquals("homewor", r.reading);
    assertEquals("homewor", r.letters);
    // 破案
    for (PinyinDecoder.Candidate c : decode_english("7626", null).candidates)
      assertNotEquals("robot", c.text);
    assertEquals("robot", english("76268", 1));
  }

  /** Only when typing with the keys of a phone. */
  @Test
  public void english_with_letters()
  {
    for (String s : new String[]{ "hello", "name", "app", "xi'an" })
      assertEquals(String.join(" | ", texts(s)),
          english(s, Integer.MAX_VALUE));
    // When the first syllable is chosen and not the others
    PinyinDecoder.Result r = new PinyinDecoder(dict(), null,
        new EnglishWords(EnglishWordsTest.dict(), null))
      .decode("ni43556", Arrays.asList("ni"), PinyinDictionary.NO_WORD);
    assertEquals("你hello", r.candidates.get(0).text);
  }

  @Test
  public void is_pinyin()
  {
    for (String s : new String[]{ "nihao", "xian", "xi'an", "xi'an'", "a", "lue",
      "zhuangshuang", "" })
      assertTrue(s, dict().is_pinyin(s));
    for (String s : new String[]{ "hello", "wom", "zg", "nih'ao", "don't", "v",
      "nihaoo1", "Nihao" })
      assertFalse(s, dict().is_pinyin(s));
  }

  @Test
  public void invalid_dictionary()
  {
    for (byte[] data : new byte[][]{ {}, "UKPINYIN".getBytes(),
      "not a dictionary".getBytes() })
    {
      try
      {
        new PinyinDictionary(data);
        fail();
      }
      catch (IllegalArgumentException e) {}
    }
  }
}
