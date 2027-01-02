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

  PinyinDecoder.Candidate candidate(String text)
  {
    for (PinyinDecoder.Candidate cand : c.candidates())
      if (cand.text.equals(text))
        return cand;
    throw new AssertionError("No such candidate: " + text);
  }

  String choose(String text) { return c.choose(candidate(text)); }

  String choose_japanese(String text, String japanese)
  {
    return c.choose(candidate(text), PinyinComposer.Form.JAPANESE, japanese);
  }

  String choose_pinyin(String text)
  {
    PinyinDecoder.Candidate cand = candidate(text);
    return c.choose(cand, PinyinComposer.Form.PINYIN, cand.pinyin());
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

  @Test
  public void clear()
  {
    LearnedWords l = learn();
    type_one_by_one("tan", "谭");
    type("women");
    c.clear();
    assertFalse(c.is_composing());
    assertEquals("", c.raw_text());
    assertEquals(0, c.candidates().size());
    assertEquals(0, c.syllable_choices().size());
    // What was entered before is still what comes before the next word
    type_one_by_one("hai", "海", "yan", "燕");
    assertEquals("谭海燕", first_candidate("tanhaiyan"));
    assertEquals(0, count(l, "我们", "wo men"));
    // Including what was already chosen
    type("nihaoma");
    assertNull(choose("你好"));
    assertEquals("你好ma", c.raw_text());
    c.clear();
    assertEquals("", c.raw_text());
    c.backspace();
    assertFalse("The choice doesn't come back", c.is_composing());
    type_digits("64426");
    choose_syllable("mi");
    c.clear();
    assertEquals("你好", first_candidate("64426"));
  }

  LearnedWords learn()
  {
    LearnedWords l = new LearnedWords(PinyinDecoderTest.dict());
    c.set_learned_words(l, true);
    return l;
  }

  int count(LearnedWords l, String text, String syllables)
  {
    return l.count(l._dict.find_word(text, syllables.split(" ")));
  }

  @Test
  public void learning()
  {
    LearnedWords l = learn();
    assertEquals("你", first_candidate("ni"));
    type("ni");
    choose("拟");
    assertEquals(1, count(l, "拟", "ni"));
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
    assertEquals(3, l._words.size());
    assertEquals(2, l._pairs.size());
    assertEquals("拟好码", first_candidate("nihaoma"));
    assertEquals("拟好码", first_candidate("64" + "426" + "62"));
  }

  /** Something that is chosen on purpose is remembered even if it is deleted
      right away. */
  @Test
  public void learn_deleted_choice()
  {
    LearnedWords l = learn();
    type("ni");
    choose("拟");
    c.character_deleted();
    assertEquals("拟", first_candidate("ni"));
    type("tanhaiyan");
    choose("谭");
    choose("海");
    choose("燕");
    delete(3);
    assertEquals("谭海燕", first_candidate("tanhaiyan"));
    // Unless something else is chosen instead
    type_digits("64");
    choose("拟");
    assertEquals(2, count(l, "拟", "ni"));
    c.character_deleted();
    type_digits("64");
    choose("你");
    assertEquals(1, count(l, "拟", "ni"));
    assertEquals(1, count(l, "你", "ni"));
  }

  /** What is converted automatically is forgotten if it is deleted. */
  @Test
  public void forget_deleted_text()
  {
    LearnedWords l = learn();
    type("nihao");
    assertEquals("你好", c.choose_best());
    assertEquals(1, count(l, "你好", "ni hao"));
    c.character_deleted();
    assertEquals(1, l._words.size()); // Not entirely deleted
    c.character_deleted();
    assertEquals(0, l._words.size());
    c.character_deleted();
    // A letter was typed by mistake
    type("nihao");
    c.choose_best();
    type("a");
    c.backspace();
    c.character_deleted();
    c.character_deleted();
    assertEquals(0, l._words.size());
    // Something else was typed in between
    type("nihao");
    c.choose_best();
    c.text_changed();
    c.character_deleted();
    c.character_deleted();
    assertEquals(1, l._words.size());
  }

  /** The end of a sentence is deleted and typed again. */
  @Test
  public void correct_the_end()
  {
    LearnedWords l = learn();
    type("nihaoma");
    assertEquals("你好吗", c.choose_best());
    c.character_deleted();
    type("ma");
    choose("妈");
    assertEquals(0, count(l, "吗", "ma"));
    assertEquals(1, count(l, "妈", "ma"));
    assertEquals(1, count(l, "你好", "ni hao"));
    assertEquals(1, l._pairs.size());
    assertEquals("你好妈", first_candidate("nihaoma"));
    // Nothing is typed again
    l.clear();
    type("nihaoma");
    c.choose_best();
    c.character_deleted();
    c.reset();
    assertEquals(0, count(l, "吗", "ma"));
    assertEquals(1, count(l, "你好", "ni hao"));
    assertEquals(0, l._pairs.size());
    assertEquals(0, l._phrases.size());
    // Only a part of a word is deleted
    l.clear();
    type("nihao");
    c.choose_best();
    c.character_deleted();
    type("men");
    choose("们");
    assertEquals(0, count(l, "你好", "ni hao"));
    assertEquals(1, count(l, "你们", "ni men"));
  }

  /** Characters that are typed one by one can be typed at once later. */
  @Test
  public void learn_words_typed_one_by_one()
  {
    LearnedWords l = learn();
    assertNotEquals("谭海燕", first_candidate("826" + "424" + "926"));
    type_one_by_one("tan", "谭", "hai", "海", "yan", "燕");
    assertEquals("谭海燕", first_candidate("826" + "424" + "926"));
    assertEquals("谭海燕", first_candidate("tanhaiyan"));
    assertEquals("谭", first_candidate("826"));
    assertEquals(1, l._phrases.size()); // Not "谭海"
    assertEquals(2, l._pairs.size());
    // The next character depends on the previous one
    for (int i = 0; i < 5; i++)
    {
      type("hai");
      choose("还");
      c.text_changed();
    }
    assertEquals("还", first_candidate("424"));
    type_digits("826");
    choose("谭");
    type_digits("424");
    assertEquals("海", c.candidates().get(0).text);
    c.reset();
    // Words
    l.clear();
    type_one_by_one("jinwan", "今晚", "chi", "吃", "huoguo", "火锅");
    assertEquals(1, l._phrases.size());
    assertEquals(2, l._pairs.size());
    // The name is also learned without the word before it
    l.clear();
    type_one_by_one("women", "我们", "tan", "谭", "tong", "彤");
    assertEquals(2, l._phrases.size());
    assertEquals("谭彤", first_candidate("tantong"));
  }

  /** A character is replaced while typing a name. */
  @Test
  public void correct_words_typed_one_by_one()
  {
    LearnedWords l = learn();
    type_one_by_one("tan", "谭", "hai", "海", "yan", "盐");
    delete(1);
    type_one_by_one("yan", "燕");
    assertEquals("谭海燕", first_candidate("tanhaiyan"));
    assertEquals(0, count(l, "盐", "yan"));
    assertEquals(1, l._phrases.size());
    assertEquals(2, l._pairs.size());
    assertEquals(3, l._words.size());
  }

  /** What was typed one by one is deleted then typed at once. */
  @Test
  public void delete_words_typed_one_by_one()
  {
    LearnedWords l = learn();
    type_one_by_one("tan", "谭", "hai", "海", "yan", "燕");
    delete(3);
    assertEquals("谭海燕", first_candidate("826" + "424" + "926"));
    // Something else is typed
    type_one_by_one("tan", "谭", "hai", "海", "yan", "盐");
    delete(3);
    type("nihao");
    c.choose_best();
    c.text_changed();
    assertEquals("谭海盐", first_candidate("tanhaiyan"));
    assertEquals(2, l._phrases.size());
    // The same letters are converted to something else
    type_one_by_one("tan", "谭", "hai", "海", "yan", "严");
    delete(3);
    assertEquals(3, l._phrases.size());
    type("tanhaiyan");
    choose("谭海燕");
    assertEquals(2, l._phrases.size());
    assertEquals("谭海燕", first_candidate("tanhaiyan"));
    // Only the end is deleted
    l.clear();
    type_one_by_one("tan", "谭", "hai", "海", "yan", "燕");
    delete(1);
    c.text_changed();
    assertEquals(1, l._phrases.size());
    assertEquals("谭海", first_candidate("tanhai"));
  }

  void type_one_by_one(String... pinyin_and_texts)
  {
    for (int i = 0; i < pinyin_and_texts.length; i += 2)
    {
      type(pinyin_and_texts[i]);
      assertEquals(pinyin_and_texts[i + 1], choose(pinyin_and_texts[i + 1]));
    }
  }

  void delete(int characters)
  {
    for (int i = 0; i < characters; i++)
      c.character_deleted();
  }

  /** The cursor moved or something else was typed. */
  @Test
  public void words_that_are_not_consecutive()
  {
    LearnedWords l = learn();
    type("tan");
    choose("谭");
    c.text_changed();
    type("hai");
    choose("海");
    assertEquals(2, l._words.size());
    assertEquals(0, l._pairs.size());
    assertEquals(0, l._phrases.size());
    // Letters that are not converted
    type("hello");
    c.reset();
    type("yan");
    choose("燕");
    assertEquals(3, l._words.size());
    assertEquals(0, l._pairs.size());
  }

  /** Only short phrases are remembered. */
  @Test
  public void long_texts()
  {
    LearnedWords l = learn();
    for (int i = 0; i < 50; i++)
    {
      type("ni");
      choose("拟");
      type("hao");
      choose("好");
    }
    type("wojintianhenkaixinwomenquchifanba");
    c.choose_best();
    assertTrue(l._phrases.size() > 0);
    for (LearnedWords.Phrase p : l._phrases.values())
      assertTrue(p.syllables.length <= LearnedWords.MAX_PHRASE_LENGTH);
    assertEquals(50, count(l, "拟", "ni"));
  }

  @Test
  public void dont_learn()
  {
    LearnedWords l = learn();
    type("ni");
    choose("拟");
    assertEquals(1, l._words.size());
    // Not converted
    type("hello");
    c.reset();
    assertEquals(1, l._words.size());
    // Private fields
    c.set_learned_words(l, false);
    type("wo");
    c.choose_best();
    type("hao");
    choose("好");
    c.character_deleted();
    c.reset();
    assertEquals(1, l._words.size());
    assertEquals(0, l._pairs.size());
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
    c.character_deleted();
    assertEquals(1, l._words.size());
    type("ni");
    c.choose_best();
    c.set_learned_words(l, true);
    type("hao");
    c.choose_best();
    assertEquals(2, l._words.size());
    assertEquals(0, l._pairs.size());
  }

  @Test
  public void max_length()
  {
    for (int i = 0; i < 100; i++)
      c.type('a');
    assertEquals(PinyinComposer.MAX_LENGTH, c.raw_text().length());
  }

  String entered_text()
  {
    PinyinDecoder.Candidate e = c.entered();
    assertEquals(e.text, PinyinDecoderTest.dict().text(e.words));
    return e.text;
  }

  @Test
  public void entered()
  {
    assertNull(c.entered());
    type("nihao");
    assertNull(c.entered());
    assertEquals("你好", c.choose_best());
    assertEquals("你好", entered_text());
    c.character_deleted(); // It is still what was entered last
    assertEquals("你好", entered_text());
    // Until something else is typed, even if it is deleted
    type("n");
    assertNull(c.entered());
    c.backspace();
    assertFalse(c.is_composing());
    assertNull(c.entered());
    // In several steps
    type("nihaoma");
    assertNull(choose("拟"));
    assertNull(c.entered());
    assertNull(choose("好"));
    assertEquals("拟好码", choose("码"));
    assertEquals("拟好码", entered_text());
    c.reset();
    assertNull(c.entered());
  }

  @Test
  public void enter_japanese()
  {
    type("tushuguan");
    assertEquals("図書館", choose_japanese("图书馆", "図書館"));
    assertFalse(c.is_composing());
    assertEquals("图书馆", entered_text());
    // Together with something else
    type("tushuguanxuexi");
    assertNull(choose_japanese("图书馆", "図書館"));
    assertEquals("図書館xuexi", c.raw_text());
    assertEquals("図書館xue xi", c.reading());
    c.backspace();
    assertEquals("tushuguanxuexi", c.raw_text());
    assertNull(choose_japanese("图书馆", "図書館"));
    assertEquals("図書館学习", choose("学习"));
    assertEquals("图书馆学习", entered_text());
  }

  @Test
  public void enter_pinyin()
  {
    type("tsg"); // All the letters are entered
    assertEquals("tu shu guan", choose_pinyin("图书馆"));
    assertFalse(c.is_composing());
    // Syllables stay separated
    type("nihaoma");
    assertNull(choose_pinyin("拟"));
    assertEquals("ni haoma", c.raw_text());
    assertEquals("ni hao ma", c.reading());
    assertNull(choose_pinyin("好"));
    assertEquals("ni hao ma", c.raw_text());
    assertEquals("ni hao ma", choose_pinyin("码"));
    // The letter that is not on the keyboard is also a letter
    type("nver");
    assertNull(choose_pinyin("女"));
    assertEquals("nü er", c.raw_text());
    c.reset();
    // Together with something else
    type("nihaoma");
    assertNull(choose_pinyin("你好"));
    assertEquals("ni hao吗", choose("吗"));
    type("nihaoma");
    assertNull(choose("你好"));
    assertEquals("你好ma", choose_pinyin("吗"));
  }

  @Test
  public void learn_other_forms()
  {
    LearnedWords l = learn();
    // The translation shows which word was meant
    type("ni");
    choose_japanese("拟", "偽");
    assertEquals(1, count(l, "拟", "ni"));
    assertEquals("拟", first_candidate("ni"));
    // The word is not before the cursor. Deleting the translation and typing
    // something else says nothing about it.
    type("ni");
    choose_japanese("拟", "偽");
    c.character_deleted();
    type("ni");
    choose("你");
    assertEquals(2, count(l, "拟", "ni"));
    assertEquals(1, count(l, "你", "ni"));
    // This could be any of the words that are read like that
    type("ni");
    choose_pinyin("尼");
    assertEquals(0, count(l, "尼", "ni"));
    type("nihao");
    assertNull(choose("拟"));
    choose_pinyin("好");
    assertEquals(2, count(l, "拟", "ni"));
  }

  /** What comes after a translation doesn't continue the words that were
      translated. */
  @Test
  public void text_after_other_forms()
  {
    learn();
    type("tan");
    choose("谭");
    type("hai");
    choose_japanese("海", "うみ");
    type("yan");
    choose("燕");
    c.text_changed();
    type("tanhaiyan");
    for (PinyinDecoder.Candidate cand : c.candidates())
      assertNotEquals("谭海燕", cand.text);
  }

  LearnedEnglish english;

  /** Propose English words when typing digits. */
  void set_english()
  {
    english = new LearnedEnglish();
    c.set_english(new EnglishWords(EnglishWordsTest.dict(), english), true);
  }

  void check_english(String expected)
  {
    assertEquals(expected, LearnedEnglishTest.words(english));
  }

  @Test
  public void enter_english()
  {
    set_english();
    assertFalse(c.starts_with_english());
    type_digits("43556");
    assertTrue(c.starts_with_english());
    assertEquals("hello", c.raw_text());
    assertEquals("hello", c.reading());
    check_english("");
    assertEquals("hello", c.choose_best());
    check_english("hello=1/1");
    assertEquals("hello", c.entered().text);
    assertEquals("[hello]", c.entered().english.toString());
    assertNull(c.entered().pinyin());
    type_digits("6263");
    assertFalse(c.starts_with_english());
    assertEquals("name", choose("name"));
    check_english("hello=1/1 name=1/1");
    assertEquals("name", c.entered().text);
    // This is used right away
    type_digits("6263");
    assertEquals("name", c.candidates().get(1).text);
    assertEquals("那么", c.choose_best());
    check_english("hello=1/1 name=1/1");
    assertEquals(0, c.entered().english.size());
  }

  @Test
  public void enter_english_and_chinese()
  {
    set_english();
    type_digits("4355664426");
    assertTrue(c.starts_with_english());
    assertNull(choose("hello"));
    assertTrue(c.starts_with_english());
    check_english("");
    assertEquals("hello nihao", c.raw_text());
    assertEquals("hello ni hao", c.reading());
    c.backspace(); // Cancel
    assertEquals("hellonihao", c.raw_text());
    choose("hello");
    assertEquals("hello你好", choose("你好"));
    check_english("hello=1/1");
    assertEquals("hello你好", c.entered().text);
    // At once
    type_digits("6442643556");
    assertFalse(c.starts_with_english());
    assertEquals("你好hello", c.choose_best());
    check_english("hello=2/2");
    assertEquals("你好hello", c.entered().text);
    assertEquals("[hello]", c.entered().english.toString());
    // Spaces between English words
    type_digits("4355696753");
    assertNull(choose("hello"));
    assertEquals("hello world", c.raw_text());
    assertEquals("hello world", choose("world"));
    assertEquals("hello world", c.entered().text);
    assertEquals("[hello, world]", c.entered().english.toString());
    check_english("hello=3/3 world=1/1");
  }

  /** Something that was entered by mistake is forgotten. */
  @Test
  public void forget_deleted_english()
  {
    set_english();
    type_digits("43556");
    c.choose_best();
    for (int i = 0; i < 4; i++)
      c.character_deleted();
    check_english("hello=1/1");
    c.character_deleted();
    check_english("");
    c.character_deleted(); // Something else
    check_english("");
    // Only the last word and only if nothing else was typed
    type_digits("4355664426");
    c.choose_best();
    for (int i = 0; i < 8; i++)
      c.character_deleted();
    check_english("hello=1/1");
    type_digits("6442643556");
    c.choose_best();
    for (int i = 0; i < 5; i++)
      c.character_deleted();
    check_english("hello=1/1");
    type_digits("43556");
    c.choose_best();
    c.character_deleted();
    type_digits("2");
    c.backspace();
    for (int i = 0; i < 8; i++)
      c.character_deleted();
    check_english("hello=2/2");
    type_digits("43556");
    c.choose_best();
    c.text_changed(); // The cursor moved
    for (int i = 0; i < 8; i++)
      c.character_deleted();
    check_english("hello=3/3");
  }

  /** The letters are entered as they are with the enter key. */
  @Test
  public void learn_entered_letters()
  {
    set_english();
    for (String s : new String[]{ "hello", "nihao", "zhongguo", "xian", "qwertz",
      "hi", "a", "xi'an" })
    {
      type(s);
      c.letters_entered();
      c.reset();
    }
    check_english("hello=1/1 qwertz=1/1");
    type_digits("43556");
    c.letters_entered();
    c.reset();
    check_english("hello=2/2 qwertz=1/1");
    type_digits("64426");
    c.letters_entered();
    c.reset();
    check_english("hello=2/2 qwertz=1/1");
    // The dictionary is not loaded
    c.set_dictionary(null);
    type("qwertz");
    c.letters_entered();
    check_english("hello=2/2 qwertz=1/1");
  }

  @Test
  public void dont_learn_english()
  {
    set_english();
    c.set_english(c._english, false);
    type_digits("43556");
    assertEquals("hello", c.choose_best());
    type("qwertz");
    c.letters_entered();
    c.reset();
    check_english("");
    // Turned off
    type_digits("43556");
    c.set_english(null, true);
    assertNotEquals("hello", c.candidates().get(0).text);
    c.choose_best();
    type("qwertz");
    c.letters_entered();
    check_english("");
  }

  /** The Chinese words on each side of an English word are learned but not as if
      they were next to each other. */
  @Test
  public void learn_around_english()
  {
    LearnedWords l = learn();
    set_english();
    type("tan");
    choose("谭");
    type_digits("43556");
    c.choose_best();
    type("hai");
    choose("海");
    c.text_changed();
    assertEquals(2, l._words.size());
    assertEquals(0, l._pairs.size());
    assertEquals(0, l._phrases.size());
    // The same when it is typed at once
    type_digits("64426" + "43556" + "64426");
    assertEquals("你好hello你好", c.choose_best());
    assertEquals(3, l._words.size());
    assertEquals(0, l._pairs.size());
    assertEquals(0, l._phrases.size());
    assertEquals(PinyinDecoderTest.dict().find_word("你好",
          new String[]{ "ni", "hao" }), c.previous_word());
    // What is before an English word is not the word before the next one
    type_digits("43556");
    c.choose_best();
    assertEquals(PinyinDictionary.NO_WORD, c.previous_word());
  }

  /** Letters entered without being converted are not words. */
  @Test
  public void entered_letters()
  {
    c.set_dictionary(null);
    type("nihao");
    assertEquals("nihao", c.choose_best());
    assertNull(c.entered());
  }
}
