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
    return new PinyinDecoder(dict(), null).decode(input, syllables,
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
