package juloo.keyboard2.pinyin;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnglishWordsTest
{
  static EnglishDictionary _dict = null;

  /** The dictionary that is used by the app. */
  static EnglishDictionary dict()
  {
    try
    {
      if (_dict == null)
        _dict = new EnglishDictionary(
            Files.readAllBytes(Paths.get("assets/english.dict")));
      return _dict;
    }
    catch (IOException e) { throw new RuntimeException(e); }
  }

  /** Words that are typed with the same keys are next to each other. */
  static final String SMALL =
    "app\t70\n"             // 277
    + "home\t60\n"          // 4663
    + "good\t65\n"
    + "gone\t90\n"
    + "homes\t100\n"        // 46637
    + "homework\t95\n"      // 46639675
    + "don't\t80\n"         // 3668
    + "I love you\t75\n"    // 45683968
    + "WiFi\t85\n";         // 9434

  static EnglishDictionary small()
  {
    String[] lines = SMALL.split("\n");
    Arrays.sort(lines, (a, b) -> {
      int c = keys(a).compareTo(keys(b));
      return c != 0 ? c : cost(a) - cost(b);
    });
    return new EnglishDictionary((String.join("\n", lines) + "\n")
        .getBytes(StandardCharsets.UTF_8));
  }

  static String keys(String line)
  {
    return EnglishDictionary.keys(line.split("\t")[0]);
  }

  static int cost(String line) { return Integer.parseInt(line.split("\t")[1]); }

  LearnedEnglish l = new LearnedEnglish();
  EnglishWords w = new EnglishWords(small(), l);

  static List<String> texts(List<EnglishWords.Match> matches)
  {
    List<String> res = new ArrayList<String>();
    for (EnglishWords.Match m : matches)
      res.add(m.text);
    return res;
  }

  /** The words that are found at the beginning of [input]. */
  void check(String expected, String input)
  {
    assertEquals(expected, texts(w.find(input, 0, false)).toString());
  }

  /** The words that replace all of [input], including those that are not typed
      until the end. */
  void check_completed(String expected, String input)
  {
    assertEquals(expected, completed(input).toString());
  }

  List<String> completed(String input)
  {
    List<String> res = new ArrayList<String>();
    for (EnglishWords.Match m : w.find(input, 0, true))
      if (m.end == input.length())
        res.add(m.text);
    return res;
  }

  EnglishWords.Match match(String input, String word)
  {
    for (EnglishWords.Match m : w.find(input, 0, true))
      if (m.text.equals(word))
        return m;
    throw new AssertionError("Not found: " + word);
  }

  @Test
  public void dictionary()
  {
    EnglishDictionary d = small();
    assertEquals(9, d.size());
    for (String line : SMALL.split("\n"))
    {
      String word = line.split("\t")[0];
      int i = d.find(word);
      assertEquals(word, d.word(i));
      assertEquals(cost(line), d.cost(i));
      // The case doesn't matter
      assertEquals(i, d.find(word.toUpperCase()));
      assertEquals(i, d.find(word.toLowerCase()));
      String keys = keys(line);
      for (int n = 0; n < keys.length(); n++)
        assertEquals(keys.charAt(n), d.key(i, n));
      assertEquals(0, d.key(i, keys.length()));
    }
    for (String word : new String[]{ "", "a", "ap", "apps", "hone", "zoo",
      "aaa", "dont", "home's" })
      assertEquals(word, -1, d.find(word));
    assertEquals(0, new EnglishDictionary(new byte[0]).size());
    assertEquals(-1, new EnglishDictionary(new byte[0]).find("home"));
  }

  @Test
  public void keys_of_words()
  {
    assertEquals("43556", EnglishDictionary.keys("hello"));
    assertEquals("43556", EnglishDictionary.keys("Hello"));
    assertEquals("45683968", EnglishDictionary.keys("I love you"));
    assertEquals("3668", EnglishDictionary.keys("don't"));
    assertEquals("22233344455566677778889999",
        EnglishDictionary.keys("abcdefghijklmnopqrstuvwxyz"));
  }

  @Test
  public void find()
  {
    check("[home, good, gone]", "4663");
    check("[app]", "277");
    check("[WiFi]", "9434");
    check("[don't]", "3668");
    check("[I love you]", "45683968");
    check("[]", "4664");
    // Words that end before the end of the input
    check("[home, good, gone, homes]", "46637");
    check("[home, good, gone, homework]", "46639675");
    check("[app]", "2774663");
    // Too short
    check("[]", "27");
    check("[]", "");
  }

  @Test
  public void positions()
  {
    List<EnglishWords.Match> l = w.find("2774663", 3, false);
    assertEquals("[home, good, gone]", texts(l).toString());
    assertEquals(7, l.get(0).end);
    assertEquals(4, l.get(0).typed);
    assertEquals(3, match("2774663", "app").end);
    // The separator ends the word
    check("[]", "27'7");
    check("[app]", "277'4663");
    assertEquals(4, match("277'4663", "app").end);
    assertEquals(5, match("277''", "app").end);
  }

  /** The user already chose how some of the keys are read. */
  @Test
  public void letters()
  {
    check("[home]", "h663");
    check("[good, gone]", "g663");
    check("[gone]", "g66e");
    check("[gone]", "46n3");
    check("[]", "4x63");
    check("[don't]", "don8");
    check("[I love you]", "i5683968");
  }

  /** Words that are longer than what is typed. */
  @Test
  public void complete()
  {
    check_completed("[homework]", "46639");
    check_completed("[I love you]", "4568");
    // Enough words are typed entirely
    check_completed("[home, good, gone]", "4663");
    check_completed("[don't]", "3668");
    // Too short
    check_completed("[]", "366");
    // Other words come next
    check_completed("[]", "46639'");
    check_completed("[]", "46639'2");
    // The case when it's not wanted
    check("[home, good, gone]", "46639");
    EnglishWords.Match m = match("46639", "homework");
    assertEquals(5, m.typed);
    assertEquals(5, m.end);
    assertEquals("homew", m.typed_text());
    assertEquals("I lov", match("4568", "I love you").typed_text());
    assertEquals("I love", match("45683", "I love you").typed_text());
    assertEquals("I love y", match("456839", "I love you").typed_text());
    assertEquals("homework", match("46639675", "homework").typed_text());
    // Each missing letter has a cost
    for (int n = 7; n > 4; n--)
      assertTrue(match("46639675".substring(0, n), "homework").cost
          > match("46639675".substring(0, n + 1), "homework").cost);
  }

  @Test
  public void complete_the_best_words()
  {
    w = new EnglishWords(new EnglishDictionary(
          ("teach\t60\nteacher\t50\nteaches\t70\nteachers\t55\n"
           + "teaching\t58\n").getBytes(StandardCharsets.UTF_8)), l);
    Set<String> expected =
      new HashSet<String>(Arrays.asList("teach", "teacher", "teachers"));
    List<String> found = completed("8322");
    assertEquals(EnglishWords.MAX_COMPLETED, found.size());
    assertEquals(expected, new HashSet<String>(found));
    // One of them is typed entirely, which leaves space for two others
    check_completed("[teach, teacher, teachers]", "83224");
    // Words that were learned are completed too
    w.learn("teachability", false, 50);
    check_completed("[teach, teachability, teacher]", "83224");
  }

  @Test
  public void costs()
  {
    EnglishWords.Match home = match("4663", "home");
    EnglishWords.Match good = match("4663", "good");
    assertEquals(5, good.cost - home.cost);
    assertEquals(EnglishWords.COST_ENGLISH + PinyinDictionary.COST_PER_WORD
        + 60, home.cost);
    assertEquals(home.cost, home.rank_cost);
    assertFalse(home.chosen);
    // Typed on an other layout
    w.learn("good", false, 30);
    good = match("4663", "good");
    assertTrue(good.cost < home.cost);
    assertEquals(good.cost, good.rank_cost);
    assertFalse(good.chosen);
    // Chosen while typing Pinyin
    w.learn("gone", true, 1);
    EnglishWords.Match gone = match("4663", "gone");
    assertTrue(gone.chosen);
    assertTrue(gone.rank_cost < gone.cost);
    assertTrue(gone.rank_cost < home.rank_cost);
    w.learn("gone", true, 1);
    assertTrue(match("4663", "gone").rank_cost < gone.rank_cost);
  }

  @Test
  public void learned_words()
  {
    check("[]", "76265328742");
    w.learn("robolectric", false, 1);
    check("[robolectric]", "76265328742");
    check("[robolectric]", "r6265328742");
    check("[]", "7626532874");
    check_completed("[robolectric]", "7626532874");
    w.learn("it's", false, 1);
    check("[it's]", "487");
    // Not twice
    w.learn("home", false, 1);
    check("[home, good, gone]", "4663");
    check_completed("[homes]", "46637");
    w.learn("robolectric", false, -1);
    check("[]", "76265328742");
    // Nothing is learned without this
    w = new EnglishWords(small(), null);
    w.learn("robolectric", false, 1);
    check("[]", "76265328742");
    check("[home, good, gone]", "4663");
    check_completed("[homework]", "46639");
    assertTrue(w.is_made_of(w._dict, null));
    assertFalse(w.is_made_of(w._dict, l));
    assertFalse(w.is_made_of(small(), null));
  }

  /** The keyboard capitalizes the first letter of sentences. */
  @Test
  public void spelling_of_common_words()
  {
    w.learn("Home", false, 1);
    assertEquals("home", l.get("home").text);
    w.learn("wifi", true, 1);
    assertEquals("WiFi", l.get("wifi").text);
    w.learn("i love you", true, 1);
    assertEquals("I love you", l.get("I LOVE YOU").text);
    w.learn("Robolectric", true, 1);
    assertEquals("Robolectric", l.get("robolectric").text);
  }

  @Test
  public void what_is_not_a_word()
  {
    for (String s : new String[]{ "", "a", "is", "h3llo", "你好", "hello你",
      "'hello", "hello'", " hello", "hello ", "a b", "naïve", "über", "привет",
      "user@example", "a-b-c", "abcdefghijklmnopqrstuvwxy" })
    {
      w.learn(s, true, 1);
      assertEquals(s, 0, l._words.size());
    }
  }

  /** The file is generated by [srcs/pinyin/build_english.py]. */
  @Test
  public void file()
  {
    EnglishDictionary d = dict();
    assertTrue("" + d.size(), d.size() > 15000);
    Set<String> seen = new HashSet<String>();
    String prev_keys = "";
    int prev_cost = 0;
    double total = 0;
    for (int i = 0; i < d.size(); i++)
    {
      String word = d.word(i);
      assertTrue(word, LearnedEnglish.is_word(word));
      assertTrue(word, seen.add(word.toLowerCase()));
      assertEquals(word, i, d.find(word));
      String keys = EnglishDictionary.keys(word);
      assertTrue(word, keys.matches("[2-9]{3,}"));
      int order = prev_keys.compareTo(keys);
      assertTrue(word, order < 0 || (order == 0 && prev_cost <= d.cost(i)));
      assertTrue(word, d.cost(i) > 0 && d.cost(i) < 250);
      total += Math.exp(-d.cost(i) / 10.);
      prev_keys = keys;
      prev_cost = d.cost(i);
    }
    // These are probabilities
    assertTrue("" + total, total > 0.8 && total < 1.05);
  }

  @Test
  public void common_words()
  {
    for (String s : new String[]{ "hello", "name", "love", "thank you", "WiFi",
      "app", "okay", "offer", "meeting", "Python",
      "how are you", "don't", "I'll", "Google", "iPhone" })
      assertNotEquals(s, -1, dict().find(s));
    for (String s : new String[]{ "is", "the best word", "fuck", "shit" })
      assertEquals(s, -1, dict().find(s));
  }
}
