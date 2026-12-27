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
  public void max_length()
  {
    for (int i = 0; i < 100; i++)
      c.type('a');
    assertEquals(PinyinComposer.MAX_LENGTH, c.raw_text().length());
  }
}
