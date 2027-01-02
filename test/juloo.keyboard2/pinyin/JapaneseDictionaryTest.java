package juloo.keyboard2.pinyin;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class JapaneseDictionaryTest
{
  static final Charset UTF_8 = Charset.forName("UTF-8");

  static byte[] _data = null;

  /** The file that is in the app. */
  static byte[] data()
  {
    try
    {
      if (_data == null)
        _data = Files.readAllBytes(Paths.get("assets/japanese.dict"));
      return _data;
    }
    catch (IOException e) { throw new RuntimeException(e); }
  }

  /** Make a dictionary from lines that are not sorted. */
  static JapaneseDictionary make(String... lines)
  {
    // This is the same order as UTF-8 for characters of the first plane
    Arrays.sort(lines);
    StringBuilder b = new StringBuilder();
    for (String l : lines)
      b.append(l).append('\n');
    return new JapaneseDictionary(b.toString().getBytes(UTF_8));
  }

  static void check(JapaneseDictionary d, String chinese, String writing,
      String reading, boolean same_writing, char kind)
  {
    JapaneseDictionary.Word w = d.find(chinese);
    assertNotNull(chinese, w);
    assertEquals(chinese, w.chinese);
    assertEquals(writing, w.writing);
    assertEquals(reading, w.reading);
    assertEquals(chinese, same_writing, w.same_writing);
    assertEquals(chinese, kind, w.kind);
    assertTrue(d.contains(chinese));
  }

  @Test
  public void columns()
  {
    JapaneseDictionary d = make(
        "苹果\t\tりんご\tn",
        "吃\t食べる\tたべる\t1",
        "图书馆\t=図書館\tとしょかん\tn",
        "图书馆员\t司書\tししょ",
        "图\t図\tず\tn",
        "对牛弹琴\t\t");
    assertEquals(6, d.size());
    check(d, "苹果", "りんご", "りんご", false, 'n');
    check(d, "吃", "食べる", "たべる", false, '1');
    check(d, "图书馆", "図書館", "としょかん", true, 'n');
    check(d, "图", "図", "ず", false, 'n');
    check(d, "图书馆员", "司書", "ししょ", false, ' ');
    // Known but without translation
    assertNull(d.find("对牛弹琴"));
    assertTrue(d.contains("对牛弹琴"));
  }

  @Test
  public void missing()
  {
    JapaneseDictionary d = make("图书馆\t=図書館\tとしょかん\tn");
    for (String s : new String[]{ "图", "图书", "图书馆员", "苹果", "一", "龥",
      "a", "", "𠮷" })
    {
      assertNull(s, d.find(s));
      assertFalse(s, d.contains(s));
    }
    assertNull(new JapaneseDictionary(new byte[0]).find("图"));
  }

  /** A line that is not finished would be mixed with the next one. */
  @Test
  public void malformed()
  {
    for (String l : new String[]{ "苹果", "苹果\tりんご", "苹果\t\tりんご\tn\t",
      "" })
    {
      try
      {
        make("一\t\tいち", l, "龥\t\tやく");
        fail(l);
      }
      catch (IllegalArgumentException e) {}
    }
  }

  @Test
  public void names()
  {
    JapaneseDictionary d = make("汤姆\t\tトム\th", "汤\t\tスープ\tn", "苹果\t\tりんご\tn",
        "李白\t=李白\tりはく\th");
    assertTrue(d.starts_name('汤'));
    assertTrue(d.starts_name('李'));
    assertFalse(d.starts_name('苹'));
    assertFalse(d.starts_name('姆'));
  }

  /** Every line of the file must be found, which requires that they are sorted. */
  @Test
  public void file()
  {
    JapaneseDictionary d = new JapaneseDictionary(data());
    String[] lines = new String(data(), UTF_8).split("\n");
    assertEquals(lines.length, d.size());
    int translated = 0;
    for (String l : lines)
    {
      String[] columns = l.split("\t", -1);
      assertTrue(l, columns.length == 3 || columns.length == 4);
      assertTrue(l, columns[0].length() > 0);
      assertTrue(l, d.contains(columns[0]));
      if (columns.length == 4)
        assertTrue(l, columns[3].length() == 1
            && "15skzyialnphc".contains(columns[3]));
      if (columns[2].length() == 0)
      {
        assertNull(l, d.find(columns[0]));
        continue;
      }
      translated++;
      assertEquals(l, columns[2], d.find(columns[0]).reading);
      // The reading is written without kanji
      assertFalse(l, columns[2].matches(".*[\\u4e00-\\u9fff].*"));
    }
    assertTrue("" + translated, translated > 45000);
  }

  @Test
  public void words()
  {
    JapaneseDictionary d = new JapaneseDictionary(data());
    check(d, "图书馆", "図書館", "としょかん", true, 'l');
    check(d, "苹果", "りんご", "りんご", false, 'n');
    check(d, "吃", "食べる", "たべる", false, '1');
    // These were once matched with an other meaning of the English word
    check(d, "省略号", "省略記号", "しょうりゃくきごう", false, 'n');
    check(d, "国道", "国道", "こくどう", true, 'n');
  }

  /** Lines that differ in a single word must not have the same translation. */
  @Test
  public void similar_lines()
  {
    JapaneseDictionary d = new JapaneseDictionary(data());
    String[][] pairs = {
      { "走吧", "那走吧" },
      { "什么意思", "这是什么意思" },
      { "没有时间", "没有时间了" },
      { "要加班", "得加班" },
      { "要加班", "今天要加班" },
      { "很好吃", "太好吃了" },
      { "好冷", "真冷" },
      { "你想吃点什么", "你想吃点什么吗" },
      { "有什么问题", "有什么问题吗" },
      { "让我想想", "我想想" },
      { "没人帮我", "没人能帮我" }
    };
    for (String[] p : pairs)
    {
      JapaneseDictionary.Word a = d.find(p[0]);
      JapaneseDictionary.Word b = d.find(p[1]);
      assertNotNull(p[0], a);
      assertNotNull(p[1], b);
      assertNotEquals(p[0] + " / " + p[1], a.writing, b.writing);
    }
  }
}
