package juloo.keyboard2.prefs;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.Test;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import static org.junit.Assert.*;

public class LayoutsPreferenceTest
{
  public LayoutsPreferenceTest() {}

  /** A layout that doesn't exist would silently be replaced by an other one. */
  @Test
  public void default_layouts() throws Exception
  {
    List<String> names = new ArrayList<String>();
    for (LayoutsPreference.Layout l : LayoutsPreference.DEFAULT)
      names.add(((LayoutsPreference.NamedLayout)l).name);
    assertEquals(Arrays.asList("latn_pinyin_9key_zh", "latn_qwerty_us"), names);
    assertTrue(layout_names().containsAll(names));
  }

  static List<String> layout_names() throws Exception
  {
    NodeList arrays = DocumentBuilderFactory.newInstance().newDocumentBuilder()
      .parse(new File("res/values/layouts.xml"))
      .getElementsByTagName("string-array");
    List<String> names = new ArrayList<String>();
    for (int i = 0; i < arrays.getLength(); i++)
    {
      Element array = (Element)arrays.item(i);
      if (!array.getAttribute("name").equals("pref_layout_values"))
        continue;
      NodeList items = array.getElementsByTagName("item");
      for (int j = 0; j < items.getLength(); j++)
        names.add(items.item(j).getTextContent());
    }
    return names;
  }
}
