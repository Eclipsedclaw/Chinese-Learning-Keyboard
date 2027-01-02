package juloo.keyboard2.pinyin;

import org.junit.Test;
import static org.junit.Assert.*;

public class JapaneseNumbersTest
{
  /** [expected] is the writing and the reading. */
  static void check(String line, String expected, JapaneseGrammar.Text t)
  {
    assertEquals(line, expected, (t == null) ? null : t.writing + " " + t.reading);
  }

  @Test
  public void parse()
  {
    Object[] numbers = {
      "十", 10, "十五", 15, "二十", 20, "九十九", 99, "一百", 100, "一百零五", 105, "一百一十", 110,
      "二百五十", 250, "两百三", 230, "一百五", 150, "一千零一", 1001, "一千五", 1500, "两千", 2000,
      "一万", 10000, "一万二", 12000, "三万五千", 35000, "十万", 100000, "一万零三百", 10300,
      "九千九百九十九万九千九百九十九", 99999999, "五", 5, "两", 2,
    };
    for (int i = 0; i < numbers.length; i += 2)
    {
      String s = (String)numbers[i];
      assertEquals(s, numbers[i + 1], JapaneseNumbers.parse(s));
    }
    for (String s : new String[]{ "", "零", "零五", "个", "二二", "百", "十百", "一百零", "一百百",
      "一万万", "一亿", "三个", "十十" })
      assertEquals(s, -1, JapaneseNumbers.parse(s));
  }

  @Test
  public void numbers()
  {
    Object[] numbers = {
      11, "十一 じゅういち", 20, "二十 にじゅう", 100, "百 ひゃく", 300, "三百 さんびゃく",
      600, "六百 ろっぴゃく", 800, "八百 はっぴゃく", 1000, "千 せん", 3000, "三千 さんぜん",
      8000, "八千 はっせん", 10000, "一万 いちまん", 10000000, "一千万 いっせんまん",
      12345, "一万二千三百四十五 いちまんにせんさんびゃくよんじゅうご", 1001, "千一 せんいち",
    };
    for (int i = 0; i < numbers.length; i += 2)
      check(numbers[i].toString(), (String)numbers[i + 1],
          JapaneseNumbers.number((Integer)numbers[i]));
  }

  @Test
  public void amounts()
  {
    String[] amounts = {
      "二十分钟", "二十分 にじゅっぷん", "十五分钟", "十五分 じゅうごふん", "三十块", "三十元 さんじゅうげん",
      "三百日元", "三百円 さんびゃくえん", "二十岁", "二十歳 はたち", "二十一岁", "二十一歳 にじゅういっさい",
      "二十天", "二十日間 はつかかん", "百分之五十", "五十パーセント ごじゅうパーセント",
      "一百分钟", "百分 ひゃっぷん", "二十", null, "分钟", null, "", null, "百分之", null, "二十个人们", null,
      "三分钟", null, // Is in JapaneseRules.UNITS
    };
    for (int i = 0; i < amounts.length; i += 2)
      check(amounts[i], amounts[i + 1], JapaneseNumbers.amount(amounts[i]));
  }

  @Test
  public void nouns()
  {
    String[] nouns = {
      "二十", "二十 にじゅう", "五", null, "三楼", "三階 さんがい", "二十楼", "二十階 にじゅっかい",
      "十号线", "十号線 じゅうごうせん", "第三天", "三日目 みっかめ", "第一名", "一位 いちい", "楼", null,
      "第三楼", null, "三天", null, "第", null,
    };
    for (int i = 0; i < nouns.length; i += 2)
      check(nouns[i], nouns[i + 1], JapaneseNumbers.noun(nouns[i]));
  }

  @Test
  public void clock()
  {
    String[] times = {
      "三点", "三時 さんじ", "四点", "四時 よじ", "七点", "七時 しちじ", "九点", "九時 くじ", "两点", "二時 にじ",
      "十二点", "十二時 じゅうにじ", "下午三点二十", "午後三時二十分 ごごさんじにじゅっぷん",
      "晚上八点半", "夜の八時半 よるのはちじはん", "凌晨两点", "午前二時 ごぜんにじ",
      "三点一刻", "三時十五分 さんじじゅうごふん", "三点三刻", "三時四十五分 さんじよんじゅうごふん",
      "三点零五", "三時五分 さんじごふん", "三点五分", "三時五分 さんじごふん", "三点十分", "三時十分 さんじじゅっぷん",
      "三点钟", "三時 さんじ", "三点整", "三時 さんじ", "三点左右", "三時ごろ さんじごろ", "三点多", "三時過ぎ さんじすぎ",
      "三点半左右", "三時半ごろ さんじはんごろ",
      "二点", null, "三点五", null, "二十五点", null, "三点六十", null, "点", null, "下午", null, "下午点", null,
      "三点半了", null, "优点", null,
    };
    for (int i = 0; i < times.length; i += 2)
      check(times[i], times[i + 1], JapaneseNumbers.clock(times[i]));
  }

  @Test
  public void dates()
  {
    String[] dates = {
      "五月一号", "五月一日 ごがつついたち", "十月一日", "十月一日 じゅうがつついたち", "四月", "四月 しがつ",
      "九月十号", "九月十日 くがつとおか", "七月", "七月 しちがつ", "二十号", "二十日 はつか", "八号", "八日 ようか",
      "十四号", "十四日 じゅうよっか", "二十四号", "二十四日 にじゅうよっか", "三十一号", "三十一日 さんじゅういちにち",
      "十三月", null, "三十二号", null, "五月三十二号", null, "月", null, "号", null, "五月号", null, "一日", null,
    };
    for (int i = 0; i < dates.length; i += 2)
      check(dates[i], dates[i + 1], JapaneseNumbers.date(dates[i]));
    assertTrue(JapaneseNumbers.is_day("三号"));
    assertFalse(JapaneseNumbers.is_day("五月三号"));
  }

  @Test
  public void later()
  {
    String[] times = {
      "三天后", "三日後 みっかご", "两周后", "二週間後 にしゅうかんご", "二十分钟后", "二十分後 にじゅっぷんご",
      "两年前", "二年前 にねんまえ", "三天之后", "三日後 みっかご", "几天后", "数日後 すうじつご",
      "三个人后", null, "饭后", null, "后", null, "前", null, "以后", null, "三天", null,
    };
    for (int i = 0; i < times.length; i += 2)
      check(times[i], times[i + 1], JapaneseNumbers.later(times[i]));
  }

  /** A day is followed by は or に depending on the sentence, an hour is always
      followed by に. */
  @Test
  public void beginnings()
  {
    String[] times = {
      "三点", "三時に さんじに", "三天后", "三日後に みっかごに", "五月一号", "五月一日 ごがつついたち",
      "三", null, "好", null, "三号线", null, "以前", null, "三月", "三月 さんがつ",
    };
    for (int i = 0; i < times.length; i += 2)
      check(times[i], times[i + 1], JapaneseNumbers.beginning(times[i]));
    assertEquals('x', JapaneseNumbers.beginning("三点").kind);
    assertEquals('t', JapaneseNumbers.beginning("五月一号").kind);
  }
}
