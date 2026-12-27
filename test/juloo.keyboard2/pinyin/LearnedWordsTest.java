package juloo.keyboard2.pinyin;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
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
      l.learn(PinyinDictionary.NO_WORD, words, 1);
  }

  /** Learn a phrase from its words. */
  int[] learn_phrase(int times, String... texts_and_syllables)
  {
    int[] words = new int[texts_and_syllables.length / 2];
    for (int i = 0; i < words.length; i++)
      words[i] =
        word(texts_and_syllables[i * 2], texts_and_syllables[i * 2 + 1]);
    learn(times, words);
    l.learn_phrase(words, times);
    return words;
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
    // Forget what was learned
    l.learn(PinyinDictionary.NO_WORD, new int[]{ ta, shi, ta2, shuo }, -1);
    assertEquals(0, l._words.size());
    assertEquals(0, l._pairs.size());
    assertEquals(0, l._total);
    assertNotEquals("她是他说的", texts("tashitashuode").get(0));
    // The word before
    l.learn(ta, new int[]{ shi }, 1);
    assertEquals(1, l._words.size());
    assertEquals(1, l._pairs.size());
  }

  /** Names are often not in the dictionary. */
  @Test
  public void phrases()
  {
    assertFalse(texts("zengjiancheng").contains("曾建成"));
    learn_phrase(1, "曾", "zeng", "建", "jian", "成", "cheng");
    assertEquals("曾建成", texts("zengjiancheng").get(0));
    assertEquals("曾建成", texts("9364" + "5426" + "24364").get(0));
    // Incomplete, abbreviated and separated
    assertEquals("曾建成", texts("zengjianch").get(0));
    assertEquals("曾建成", texts("zjc").get(0));
    assertEquals("曾建成", texts("zeng'jian'cheng").get(0));
    // With other words
    assertEquals("曾建成来了", texts("zengjianchenglaile").get(0));
    assertTrue(texts("zengjianchenglaile").contains("曾建成"));
    assertEquals("我是曾建成", texts("woshizengjiancheng").get(0));
    // Only when it is entirely typed
    assertFalse(texts("zengjian").contains("曾建成"));
  }

  @Test
  public void phrases_order()
  {
    // Phrases are shown even when they are not first
    learn_phrase(1, "曾", "zeng", "建成", "jian cheng");
    int[] other = learn_phrase(4, "曾", "zeng", "建城", "jian cheng");
    assertEquals(2, l._phrases.size());
    List<String> texts = texts("zengjiancheng");
    assertEquals("曾建城", texts.get(0));
    assertEquals("曾建成", texts.get(1));
    // The same candidates are not repeated
    assertEquals(texts.size(), new HashSet<String>(texts).size());
    l.learn_phrase(other, -4);
    assertEquals(1, l._phrases.size());
    assertEquals("曾建成", texts("zengjiancheng").get(0));
    assertFalse(texts("zengjiancheng").contains("曾建城"));
  }

  /** A word that was typed one character at a time. */
  @Test
  public void phrases_in_the_dictionary()
  {
    learn_phrase(1, "建", "jian", "成", "cheng");
    assertEquals(0, l._phrases.size());
    assertEquals(1, l.count(word("建成", "jian cheng")));
    l.learn_phrase(new int[]{ word("建", "jian"), word("成", "cheng") }, -1);
    assertEquals(0, l.count(word("建成", "jian cheng")));
    assertEquals(2, l._words.size());
  }

  /** The last word that was used comes first even if an other word was used
      more often some time ago. */
  @Test
  public void recent_words()
  {
    int before = word("事实", "shi shi"), after = word("实施", "shi shi");
    learn(5, before);
    assertEquals("事实", texts("shishi").get(0));
    learn(1, after);
    assertEquals("事实", texts("shishi").get(0)); // Both are recent
    for (int i = 0; i < 1000; i++)
      learn(1, word("你", "ni"));
    learn(1, after);
    assertEquals("实施", texts("shishi").get(0));
    assertEquals("事实", texts("shishi").get(1));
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
    assertEquals(LearnedWords.HEADER + "\n\n\n", saved());
    learn_phrase(1, "曾", "zeng", "建", "jian", "成", "cheng");
    l.clear();
    assertEquals(LearnedWords.HEADER + "\n\n\n", saved());
    assertFalse(texts("zengjiancheng").contains("曾建成"));
  }

  @Test
  public void save_and_load() throws IOException
  {
    assertFalse(l.is_modified());
    learn(1, word("世界", "shi jie"), word("你好", "ni hao"));
    learn(2, word("你", "ni"));
    learn_phrase(1, "你", "ni", "曾", "zeng");
    learn_phrase(1, "曾", "zeng", "建成", "jian cheng");
    assertTrue(l.is_modified());
    String s = saved();
    assertEquals(LearnedWords.HEADER + "\n"
        + "3\t你\tni\t4\n"
        + "2\t曾\tzeng\t5\n"
        + "1\t建成\tjian cheng\t5\n"
        + "1\t你好\tni hao\t1\n"
        + "1\t世界\tshi jie\t1\n"
        + "\n"
        + "1\t0\t1\t4\n"
        + "1\t1\t2\t5\n"
        + "1\t4\t3\t1\n"
        + "\n"
        + "1\t你曾\tni zeng\t4\n"
        + "1\t曾建成\tzeng jian cheng\t5\n", s);
    LearnedWords l2 = load(s);
    assertFalse(l2.is_modified());
    assertEquals(l._total, l2._total);
    assertEquals(l._clock, l2._clock);
    l = l2;
    assertEquals(s, saved());
    assertEquals("曾建成", texts("zengjiancheng").get(0));
  }

  @Test
  public void load_damaged_file() throws IOException
  {
    String h = LearnedWords.HEADER;
    for (String s : new String[]{ "", "\n", "foo\n1\t你\tni\t1\n", h,
      h + "0\n1\t你\tni\t1\n", h + "\n\n\n\n\n" })
      assertEquals(0, load(s)._words.size());
    LearnedWords l2 = load(h + "\n"
        + "foo\n"
        + "-1\t好\thao\t1\n"
        + "99999999999\t好\thao\t1\n"
        + "2\t你\tni\t7\n"
        + "1\t好\thao\n"
        + "1\t好\thao\tfoo\n"
        + "1\t好\tfoo\t1\n"
        + "1\tfoo\tni hao\t1\n"
        + "1\t好\tni hao\t1\n"
        + "1\t你好\tni\t1\n"
        + "1\t\t\t1\n"
        + "\n"
        + "1\t3\t3\t1\n"
        + "1\t3\t4\t1\n"
        + "1\t3\t100\t1\n"
        + "1\t-1\t3\t1\n"
        + "foo\n"
        + "\n"
        + "1\t你\tni\t1\n"
        + "1\t你曾\tni\t1\n"
        + "1\t你f\tni zeng\t1\n"
        + "1\t你曾\tni zeng ni\t1\n"
        + "1\t你曾\tni foo\t1\n"
        + "1\t你曾\tni zeng\t1\n"
        + "foo\n");
    assertEquals(1, l2._words.size());
    assertEquals(2, l2.count(word("你", "ni")));
    assertEquals(1, l2._pairs.size());
    assertEquals(1, l2._phrases.size());
    assertEquals(7, l2._clock);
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
    for (LearnedWords.Usage u : l._words.values())
      total += u.count;
    assertEquals(total, l._total);
    assertEquals("拟", texts("ni").get(1));
  }

  /** Phrases that were not used for a long time are removed first. */
  @Test
  public void phrases_limit()
  {
    int ni = word("你", "ni");
    int[] often = learn_phrase(2, "曾", "zeng", "建成", "jian cheng");
    int count = LearnedWords.MAX_PHRASES * 3 / 2;
    for (int i = 0; i < count; i++)
    {
      int[] words = new int[]{ ni, PinyinDictionary.word_id(2, i) };
      learn(1, words);
      l.learn_phrase(words, 1);
      assertTrue(l._phrases.size() <= LearnedWords.MAX_PHRASES);
    }
    assertTrue(l._phrases.size() >= LearnedWords.MAX_PHRASES / 2);
    assertEquals("曾建成", texts("zengjiancheng").get(0));
    for (LearnedWords.Phrase p : l._phrases.values())
      if (p.count == 1)
        assertTrue(p.last > l._clock - count * 3 / 4);
    int indexed = 0;
    for (List<LearnedWords.Phrase> ps : l._phrases_by_syllable)
      indexed += ps.size();
    assertEquals(l._phrases.size(), indexed);
  }
}
