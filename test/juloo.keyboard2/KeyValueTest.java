package juloo.keyboard2;

import android.view.KeyEvent;
import juloo.keyboard2.KeyValue;
import org.junit.Test;
import static juloo.keyboard2.TestUtils.*;
import static org.junit.Assert.*;

public class KeyValueTest
{
  public KeyValueTest() {}

  @Test
  public void equals()
  {
    assertEquals(str("Foo").withSymbol("Symbol"),
        KeyValue.makeMacro("Symbol", new KeyValue[] { str("Foo") }, 0));
    assertEquals(KeyValue.getSpecialKeyByName("tab"),
        KeyValue.keyeventKey(0xE00F, KeyEvent.KEYCODE_TAB, KeyValue.FLAG_KEY_FONT | KeyValue.FLAG_SMALLER_FONT));
    assertEquals(KeyValue.getSpecialKeyByName("tab").withSymbol("t"),
        KeyValue.keyeventKey("t", KeyEvent.KEYCODE_TAB, 0));
    assertEquals(KeyValue.getSpecialKeyByName("tab").withSymbol("tab"),
        KeyValue.keyeventKey("tab", KeyEvent.KEYCODE_TAB, KeyValue.FLAG_SMALLER_FONT));
  }

  @Test
  public void pinyin()
  {
    KeyValue k = KeyValue.getKeyByName("pinyin_pqrs");
    assertEquals(KeyValue.Kind.Pinyin, k.getKind());
    assertEquals('7', k.getPinyin());
    assertEquals("PQRS", k.getString());
    assertEquals('7', k.withSymbol("foo").getPinyin());
    assertEquals('\'', KeyValue.getKeyByName("pinyin_separator").getPinyin());
    for (int i = 0; i < 6; i++)
      assertEquals(i, KeyValue.getKeyByName("pinyin_choice_" + (i + 1))
          .getStateful().pinyin_choice_index());
    assertEquals(-1, KeyValue.getKeyByName("complete_emoji")
        .getStateful().pinyin_choice_index());
  }

  @Test
  public void pinyin_clear()
  {
    assertEquals("This is the key whose place it takes", KeyValue.CTRL,
        KeyValue.getKeyByName("ctrl"));
    KeyValue k = KeyValue.PINYIN_CLEAR;
    assertEquals(KeyValue.Editing.PINYIN_CLEAR, k.getEditing());
    assertEquals("一键清除", k.getString());
    assertEquals("Holding it does the same as tapping it", k,
        KeyModifier.modify_long_press(k));
    assertTrue("It is not repeated", k.hasFlagsAny(KeyValue.FLAG_SPECIAL));
    assertFalse("It doesn't stay activated",
        k.hasFlagsAny(KeyValue.FLAG_LATCH));
  }

  @Test
  public void keyboard_menu()
  {
    KeyValue k = KeyValue.getKeyByName("switch_recent");
    assertEquals(KeyValue.Event.SWITCH_RECENT, k.getEvent());
    KeyValue menu = KeyValue.getKeyByName("keyboard_menu");
    assertEquals(KeyValue.Event.KEYBOARD_MENU, menu.getEvent());
    assertEquals(menu, KeyModifier.modify_long_press(k));
    assertEquals(menu, KeyModifier.modify_long_press(menu));
    assertEquals("The key looks the same while it is held",
        k.getString(), menu.getString());
  }

  @Test
  public void numpad_script()
  {
    assertEquals(apply_numpad_script("hindu-arabic"), "٠١٢٣٤٥٦٧٨٩");
    assertEquals(apply_numpad_script("bengali"), "০১২৩৪৫৬৭৮৯");
    assertEquals(apply_numpad_script("devanagari"), "०१२३४५६७८९");
    assertEquals(apply_numpad_script("persian"), "۰۱۲۳۴۵۶۷۸۹");
    assertEquals(apply_numpad_script("gujarati"), "૦૧૨૩૪૫૬૭૮૯");
    assertEquals(apply_numpad_script("kannada"), "೦೧೨೩೪೫೬೭೮೯");
    assertEquals(apply_numpad_script("tamil"), "௦௧௨௩௪௫௬௭௮௯");
  }
  String apply_numpad_script(String script)
  {
    StringBuilder b = new StringBuilder();
    int map = KeyModifier.modify_numpad_script(script);
    for (char c : "0123456789".toCharArray())
      b.append(ComposeKey.apply(map, c).getChar());
    return b.toString();
  }
}
