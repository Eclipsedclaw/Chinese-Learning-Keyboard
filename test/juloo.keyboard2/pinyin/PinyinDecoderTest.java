package juloo.keyboard2.pinyin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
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
    return new PinyinDecoder(dict()).decode(input, PinyinDictionary.LM_NONE);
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

  @Test
  public void rare_characters()
  {
    // Outside of the basic multilingual plane
    assertTrue(texts("cei").contains(new String(Character.toChars(0x24B62))));
    assertTrue(texts("biang").size() > 0);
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
