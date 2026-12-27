package juloo.keyboard2.pinyin;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class LearnedWordsTest
{
  PinyinDictionary dict;
  LearnedWords l;

  @Before
  public void setUp()
  {
    dict = PinyinDecoderTest.dict();
    l = new LearnedWords(dict);
  }

  int word(String text, String syllables)
  {
    int w = dict.find_word(text, syllables.split(" "));
    assertNotEquals(PinyinDictionary.NO_WORD, w);
    return w;
  }

  void learn(int times, int... words)
  {
    for (int i = 0; i < times; i++)
      l.learn(words);
  }

  List<String> texts(String input)
  {
    List<String> texts = new ArrayList<String>();
    for (PinyinDecoder.Candidate c : new PinyinDecoder(dict, l).decode(input,
          Collections.<String>emptyList(), PinyinDictionary.NO_WORD).candidates)
      texts.add(c.text);
    return texts;
  }

  String saved() throws IOException
  {
    StringBuilder b = new StringBuilder();
    l.write(b);
    return b.toString();
  }

  LearnedWords load(String s) throws IOException
  {
    LearnedWords res = new LearnedWords(dict);
    res.read(new BufferedReader(new StringReader(s)));
    return res;
  }

  @Test
  public void order_of_candidates()
  {
    assertEquals("你", texts("ni").get(0));
    learn(1, word("拟", "ni"));
    assertEquals("拟", texts("ni").get(0));
    assertEquals("你", texts("ni").get(1));
    assertEquals("拟", texts("64").get(0));
    // Used more often
    learn(2, word("你", "ni"));
    assertEquals("你", texts("ni").get(0));
    // Words of several characters
    assertEquals("实施", texts("shishi").get(0));
    learn(1, word("事实", "shi shi"));
    assertEquals("事实", texts("shishi").get(0));
    // The most common words are not hidden by a word chosen once
    learn(1, word("使", "shi"));
    assertEquals("是", texts("shi").get(0));
    learn(40, word("使", "shi"));
    assertEquals("使", texts("shi").get(0));
  }

  @Test
  public void sentences()
  {
    int ta = word("她", "ta"), shi = word("是", "shi"), ta2 = word("他", "ta"),
        shuo = word("说的", "shuo de");
    assertNotEquals("她是他说的", texts("tashitashuode").get(0));
    learn(1, ta, shi, ta2, shuo);
    assertEquals("她是他说的", texts("tashitashuode").get(0));
    assertEquals(4, l._words.size());
    assertEquals(3, l._pairs.size());
    // Words that are not consecutive
    l.clear();
    learn(1, ta, PinyinDictionary.NO_WORD, shi);
    assertEquals(2, l._words.size());
    assertEquals(0, l._pairs.size());
  }

  @Test
  public void clear() throws IOException
  {
    learn(3, word("你", "ni"), word("拟", "ni"));
    saved();
    assertFalse(l.is_modified());
    l.clear();
    assertTrue(l.is_modified()); // The file must be written again
    assertEquals(0, l.count(word("拟", "ni")));
    assertEquals("你", texts("ni").get(0));
    assertEquals(LearnedWords.HEADER + "\n\n", saved());
  }

  @Test
  public void save_and_load() throws IOException
  {
    assertFalse(l.is_modified());
    learn(1, word("世界", "shi jie"), word("你好", "ni hao"));
    learn(2, word("你", "ni"));
    learn(1, word("你", "ni"), word("你", "ni"));
    assertTrue(l.is_modified());
    String s = saved();
    // The order doesn't tell what was typed first
    assertEquals(LearnedWords.HEADER + "\n"
        + "4\t你\tni\n"
        + "1\t你好\tni hao\n"
        + "1\t世界\tshi jie\n"
        + "\n"
        + "1\t0\t0\n"
        + "1\t2\t1\n", s);
    LearnedWords l2 = load(s);
    assertFalse(l2.is_modified());
    assertEquals(l._words, l2._words);
    assertEquals(l._pairs, l2._pairs);
    assertEquals(l._total, l2._total);
    l = l2;
    assertEquals(s, saved());
  }

  @Test
  public void load_damaged_file() throws IOException
  {
    for (String s : new String[]{ "", "\n", "foo\n1\t你\tni\n",
      LearnedWords.HEADER, LearnedWords.HEADER + "0\n1\t你\tni\n" })
      assertEquals(0, load(s)._words.size());
    LearnedWords l2 = load(LearnedWords.HEADER + "\n"
        + "foo\n"
        + "-1\t好\thao\n"
        + "99999999999\t好\thao\n"
        + "2\t你\tni\n"
        + "1\t你\n"
        + "1\t你\tfoo\n"
        + "1\tfoo\tni hao\n"
        + "\n"
        + "1\t3\t3\n"
        + "1\t3\t4\n"
        + "1\t3\t100\n"
        + "1\t-1\t3\n"
        + "foo\n");
    assertEquals(1, l2._words.size());
    assertEquals(2, l2.count(word("你", "ni")));
    assertEquals(1, l2._pairs.size());
  }

  /** The words that are used the least are removed. */
  @Test
  public void limits()
  {
    int often = word("拟", "ni"), often2 = word("你", "ni");
    learn(5, often, often2);
    for (int i = 0; i < LearnedWords.MAX_WORDS * 2; i++)
    {
      learn(1, PinyinDictionary.word_id(2, i), PinyinDictionary.word_id(3, i));
      assertTrue(l._words.size() <= LearnedWords.MAX_WORDS);
      assertTrue(l._pairs.size() <= LearnedWords.MAX_PAIRS);
    }
    assertTrue(l._words.size() > 0);
    assertEquals(5, l.count(often));
    assertTrue(l._pairs.containsKey(LearnedWords.pair_id(often, often2)));
    int total = 0;
    for (int c : l._words.values())
      total += c;
    assertEquals(total, l._total);
    assertEquals("拟", texts("ni").get(1));
  }
}
