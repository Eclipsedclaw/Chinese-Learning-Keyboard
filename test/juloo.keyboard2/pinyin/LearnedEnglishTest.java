package juloo.keyboard2.pinyin;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class LearnedEnglishTest
{
  LearnedEnglish l = new LearnedEnglish();

  /** Every word, how many times it was learned and chosen. */
  static String words(LearnedEnglish l)
  {
    StringBuilder b = new StringBuilder();
    int total = 0;
    for (LearnedEnglish.Word w : l._words.values())
    {
      b.append(b.length() == 0 ? "" : " ").append(w.text).append("=")
        .append(w.count).append("/").append(w.chosen);
      total += w.count;
    }
    assertEquals(total, l._total);
    return b.toString();
  }

  void check(String expected) { assertEquals(expected, words(l)); }

  static String join(Iterable<LearnedEnglish.Word> words)
  {
    StringBuilder b = new StringBuilder();
    for (LearnedEnglish.Word w : words)
      b.append(w.text).append(" ");
    return b.toString();
  }

  String saved() throws IOException
  {
    StringBuilder b = new StringBuilder();
    l.write(b);
    return b.toString();
  }

  static LearnedEnglish load(String s) throws IOException
  {
    LearnedEnglish res = new LearnedEnglish();
    res.read(new BufferedReader(new StringReader(s)));
    return res;
  }

  @Test
  public void learn_and_forget()
  {
    l.learn("hello", false, 1);
    l.learn("hello", true, 1);
    l.learn("world", false, 1);
    check("hello=2/1 world=1/0");
    assertTrue(l.is_modified());
    l.learn("hello", true, -1);
    check("hello=1/0 world=1/0");
    l.learn("world", false, -1);
    check("hello=1/0");
    // Was not learned
    l.learn("world", true, -1);
    check("hello=1/0");
    l.learn("hello", true, -1);
    check("");
  }

  @Test
  public void find()
  {
    for (String s : new String[]{ "home", "good", "homes", "Hood", "hello" })
      l.learn(s, false, 1);
    assertEquals("good home Hood ", join(l.find("4663")));
    assertEquals("homes ", join(l.find("46637")));
    assertEquals("", join(l.find("466")));
    assertEquals("homes ", join(l.find_longer("4663")));
    assertEquals("good home Hood homes ", join(l.find_longer("466")));
    assertEquals("", join(l.find_longer("46637")));
    assertEquals("Hood", l.get("hood").text);
    assertNull(l.get("hoods"));
  }

  /** The first letter is often capitalized by the keyboard. */
  @Test
  public void capital_letters()
  {
    l.learn("Hello", false, 1);
    check("Hello=1/0");
    l.learn("hello", false, 1);
    check("hello=2/0");
    l.learn("Hello", false, 1);
    check("hello=3/0");
    // Typed on purpose
    l.learn("HELLO", false, 1);
    check("HELLO=4/0");
    l.learn("iphone", false, 1);
    l.learn("iPhone", false, 1);
    assertEquals("iPhone", l.get("iphone").text);
    // Not when forgetting
    l.learn("iphone", false, -1);
    assertEquals("iPhone", l.get("iphone").text);
  }

  @Test
  public void save_and_load() throws IOException
  {
    l.learn("hello", true, 2);
    l.learn("don't", false, 1);
    l.learn("see you", true, 1);
    String s = saved();
    assertEquals(LearnedEnglish.HEADER + "\n1\t0\tdon't\t2\n"
        + "2\t2\thello\t1\n1\t1\tsee you\t3\n", s);
    assertFalse(l.is_modified());
    LearnedEnglish loaded = load(s);
    assertEquals(words(l), words(loaded));
    assertFalse(loaded.is_modified());
    assertEquals(3, loaded._clock);
    l = loaded;
    assertEquals(s, saved());
    // What was learned before it is loaded is kept
    l = new LearnedEnglish();
    l.learn("hello", false, 1);
    l.read(new BufferedReader(new StringReader(s)));
    check("don't=1/0 hello=3/2 see you=1/1");
    assertTrue(l.is_modified());
  }

  @Test
  public void load_damaged_file() throws IOException
  {
    String h = LearnedEnglish.HEADER + "\n";
    String ok = "2\t1\thello\t5\n";
    for (String s : new String[]{ "", "\n", "2\n", "\t\t\t", "a\t1\tworld\t5",
      "2\t1\tworld", "2\t1\tworld\t5\t6", "0\t0\tworld\t5",
      "-2\t0\tworld\t5", "1\t2\tworld\t5", "2\t-1\tworld\t5",
      "2\t1\tworld\t-5", "2\t1\tno\t5", "2\t1\tw0rld\t5", "2\t1\t\t5",
      "99999999999\t1\tworld\t5" })
      assertEquals(s, "hello=2/1", words(load(h + s + "\n" + ok)));
    assertEquals("", words(load("")));
    assertEquals("", words(load("an other file\n" + ok)));
    // The words of Pinyin are in an other file
    assertEquals("", words(load(LearnedWords.HEADER + "\n" + ok)));
  }

  @Test
  public void clear() throws IOException
  {
    l.learn("hello", true, 2);
    saved();
    l.clear();
    check("");
    assertTrue(l.is_modified());
    l.learn("hello", false, 1);
    check("hello=1/0");
  }

  static String word(int i)
  {
    StringBuilder b = new StringBuilder("word");
    for (; i > 0; i /= 26)
      b.append((char)('a' + i % 26));
    return b.toString();
  }

  /** The words that are the least used are forgotten first. */
  @Test
  public void limit()
  {
    l.learn("often", false, 3);
    for (int i = 0; i < LearnedEnglish.MAX_WORDS * 2; i++)
      l.learn(word(i), false, 1);
    assertTrue(l._words.size() <= LearnedEnglish.MAX_WORDS);
    assertTrue(l._words.size() > LearnedEnglish.MAX_WORDS / 2);
    words(l); // The total is right
    assertNotNull(l.get("often"));
    assertNotNull(l.get(word(LearnedEnglish.MAX_WORDS * 2 - 1)));
    assertNull(l.get(word(0)));
  }
}
