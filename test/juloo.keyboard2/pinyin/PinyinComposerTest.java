package juloo.keyboard2.pinyin;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class PinyinComposerTest
{
  PinyinComposer c;

  @Before
  public void setUp()
  {
    c = new PinyinComposer();
    c.set_dictionary(PinyinDecoderTest.dict());
  }

  void type(String s)
  {
    for (int i = 0; i < s.length(); i++)
    {
      assertTrue(c.accepts(s.charAt(i)));
      c.type(s.charAt(i));
    }
  }

  String choose(String text)
  {
    for (PinyinDecoder.Candidate cand : c.candidates())
      if (cand.text.equals(text))
        return c.choose(cand);
    throw new AssertionError("No such candidate: " + text);
  }

  void choose_syllable(String letters)
  {
    for (PinyinDecoder.Choice choice : c.syllable_choices())
      if (choice.letters.equals(letters))
      {
        c.choose_syllable(choice);
        return;
      }
    throw new AssertionError("No such choice: " + letters);
  }

  String first_candidate(String input)
  {
    type_digits(input);
    String text = c.candidates().get(0).text;
    c.reset();
    return text;
  }

  void type_digits(String s)
  {
    for (int i = 0; i < s.length(); i++)
      c.type(s.charAt(i));
  }

  @Test
  public void accepts()
  {
    assertTrue(c.accepts('a'));
    assertFalse(c.accepts('A'));
    assertFalse(c.accepts('1'));
    assertFalse(c.accepts('，'));
    assertFalse(c.accepts('\'')); // Only after a letter
    type("xi'an");
    assertEquals("xi'an", c.raw_text());
  }

  @Test
  public void choose_everything()
  {
    type("nihao");
    assertEquals("nihao", c.raw_text());
    assertEquals("ni hao", c.reading());
    assertEquals("你好", c.choose_best());
    assertFalse(c.is_composing());
    assertEquals("", c.raw_text());
    type("nihao");
    assertEquals("你好", choose("你好"));
    assertFalse(c.is_composing());
  }

  @Test
  public void choose_in_several_steps()
  {
    type("nihaoma");
    assertNull(choose("拟"));
    assertEquals("拟haoma", c.raw_text());
    assertEquals("拟hao ma", c.reading());
    assertNull(choose("好"));
    assertEquals("拟好码", choose("码"));
    assertFalse(c.is_composing());
  }

  @Test
  public void backspace()
  {
    type("nih");
    c.backspace();
    assertEquals("ni", c.raw_text());
    c.backspace();
    c.backspace();
    assertFalse(c.is_composing());
    c.backspace();
    assertFalse(c.is_composing());
  }

  @Test
  public void backspace_cancels_choice()
  {
    type("nihao");
    assertNull(choose("拟"));
    c.backspace();
    assertEquals("nihao", c.raw_text());
    // Typing in between
    assertNull(choose("拟"));
    type("m");
    c.backspace();
    assertEquals("拟hao", c.raw_text());
    c.backspace();
    c.backspace();
    assertEquals("拟h", c.raw_text());
    c.backspace();
    assertEquals("ni", c.raw_text());
    assertEquals("你", c.choose_best());
  }

  @Test
  public void without_dictionary()
  {
    c.set_dictionary(null);
    type("nihao");
    assertEquals(0, c.candidates().size());
    assertEquals("nihao", c.reading());
    assertEquals("nihao", c.choose_best());
    // The dictionary is loaded while typing
    type("nihao");
    c.set_dictionary(PinyinDecoderTest.dict());
    assertEquals("你好", c.choose_best());
  }

  @Test
  public void digits()
  {
    assertFalse(c.accepts('2')); // These are typed by other keys
    type_digits("64426");
    assertEquals("nihao", c.raw_text());
    assertEquals("ni hao", c.reading());
    assertNull(choose("你"));
    assertTrue(c.raw_text(), c.raw_text().matches("你[a-z]{3}"));
    c.backspace();
    assertEquals("你好", c.choose_best());
  }

  @Test
  public void choose_syllables()
  {
    type_digits("64426");
    choose_syllable("mi");
    assertEquals("mi", c.reading().split(" ")[0]);
    choose_syllable("gao");
    assertEquals("mi gao", c.reading());
    assertEquals("migao", c.raw_text());
    assertEquals(0, c.syllable_choices().size());
    assertEquals("米糕", choose("米糕"));
    assertFalse(c.is_composing());
  }

  @Test
  public void choose_incomplete_syllable()
  {
    type_digits("64" + "9");
    choose_syllable("ni");
    choose_syllable("z");
    assertEquals("ni z", c.reading());
    // The letter is known but the syllable can still be completed
    type_digits("4");
    assertEquals("ni zi", c.reading());
  }

  @Test
  public void backspace_cancels_choice_of_syllable()
  {
    type_digits("64426");
    choose_syllable("mi");
    choose_syllable("gao");
    c.backspace();
    assertEquals("mi", c.reading().split(" ")[0]);
    assertTrue(c.syllable_choices().size() > 1);
    // Typing makes the choice definitive
    choose_syllable("gao");
    c.type('6');
    c.backspace();
    assertEquals("mi gao", c.reading());
    // The last syllable is no longer chosen if a letter is removed
    c.backspace();
    c.type('6');
    assertEquals("mi", c.reading().split(" ")[0]);
    assertTrue(c.syllable_choices().size() > 1);
    for (int i = 0; i < 5; i++)
      c.backspace();
    assertFalse(c.is_composing());
    assertEquals("你好", first_candidate("64426"));
  }

  @Test
  public void choose_word_after_syllables()
  {
    type_digits("6442662");
    choose_syllable("mi");
    choose_syllable("hao");
    // Only replaces the first syllable
    assertNull(choose("米"));
    assertEquals("米hao", c.raw_text().substring(0, 4));
    assertEquals("hao", c.reading().substring(1, 4));
    c.backspace();
    assertEquals("mi hao", c.reading().substring(0, 6));
    // With a separator
    c.reset();
    type_digits("94'26");
    choose_syllable("xi");
    choose_syllable("an");
    assertEquals("xi'an", c.raw_text());
    assertEquals("西安", c.choose_best());
  }

  LearnedWords learn()
  {
    LearnedWords l = new LearnedWords(PinyinDecoderTest.dict());
    c.set_learned_words(l, true);
    return l;
  }

  @Test
  public void learning()
  {
    LearnedWords l = learn();
    int word = l._dict.find_word("拟", new String[]{ "ni" });
    assertEquals("你", first_candidate("ni"));
    type("ni");
    choose("拟");
    type("w"); // Learned at this point
    assertEquals(1, l.count(word));
    c.reset();
    assertEquals("拟", first_candidate("ni"));
    assertEquals("拟", first_candidate("64"));
    l.clear();
    assertEquals("你", first_candidate("ni"));
  }

  @Test
  public void learn_several_steps()
  {
    LearnedWords l = learn();
    type("nihaoma");
    choose("拟");
    choose("好");
    assertEquals(0, l._words.size());
    choose("码");
    c.reset();
    assertEquals(3, l._words.size());
    assertEquals(2, l._pairs.size());
    assertEquals("拟好码", first_candidate("nihaoma"));
  }

  @Test
  public void dont_learn()
  {
    LearnedWords l = learn();
    // Deleted right away
    type("ni");
    choose("拟");
    c.other_key_pressed(true);
    c.reset();
    assertEquals(0, l._words.size());
    // Learned when something else is typed
    type("ni");
    choose("拟");
    c.other_key_pressed(false);
    assertEquals(1, l._words.size());
    // Not converted
    type("hello");
    c.reset();
    assertEquals(1, l._words.size());
    // Private fields
    c.set_learned_words(l, false);
    type("wo");
    c.choose_best();
    c.reset();
    assertEquals(1, l._words.size());
    assertEquals("拟", first_candidate("ni"));
    // Disabled
    c.set_learned_words(null, true);
    assertEquals("你", first_candidate("ni"));
    type("wo");
    c.choose_best();
    c.reset();
    assertEquals(1, l._words.size());
  }

  /** Words that were just entered belong to the previous text field. */
  @Test
  public void learn_when_the_text_field_changes()
  {
    LearnedWords l = learn();
    type("wo");
    c.choose_best();
    c.set_learned_words(l, false);
    assertEquals(1, l._words.size());
    type("ni");
    c.choose_best();
    c.set_learned_words(l, true);
    c.reset();
    assertEquals(1, l._words.size());
  }

  @Test
  public void max_length()
  {
    for (int i = 0; i < 100; i++)
      c.type('a');
    assertEquals(PinyinComposer.MAX_LENGTH, c.raw_text().length());
  }
}
