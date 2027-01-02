package juloo.keyboard2.pinyin;

import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Translates into Japanese what is being typed. This doesn't depend on Android.

    A text is translated as a whole if it is in [JapaneseDictionary] or if
    [JapaneseGrammar] understands it. Otherwise, the words that it is made of are
    translated separately and nothing is said about the rest. */
public final class JapaneseTranslator
{
  /** Number of texts for which the translation is remembered. The same
      candidates are often shown again after an other letter is typed. */
  static final int CACHE_SIZE = 128;

  /** Not translated in a sentence because they are seen all the time or because
      their meaning depends on the other words: 想 is rarely 思う before a verb. */
  static final String COMMON_WORDS = " 的 了 是 在 不 就 都 也 和 我 你 他 她 它 我们 你们 他们 她们 这 那 有 一 个 一个 吗 呢 吧 啊 很 还 会 要 能 可以 没 没有 这个 那个 什么 怎么 把 被 让 给 对 到 过 想 我想 打 上 下 点 所 才 而 得很 就是 还是 还有 不是 是不是 不要 不会 那么 最好 ";
  /** The only complete lines that are translated in a longer text. The others are
      often wrong there: 好的 is not 分かりました in 很好的朋友. */
  static final String INDEPENDENT_LINES = " 你好 您好 你们好 大家好 早上好 下午好 晚上好 早安 晚安 谢谢你 谢谢您 多谢 抱歉 请问 不客气 再见 恭喜 恭喜你 生日快乐 新年快乐 一路顺风 怎么样 多少钱 怎么办 ";
  /** Characters that say little about the meaning of a word. */
  static final String FUNCTION_CHARACTERS = "我你他她它您们不没了过着得的吗吧呢啊很太都也就还再又在把被给会能要可这那是个别请先只快已";
  /** Words that are recognized when they are next to a function character. Most
      other characters have an other meaning in longer words. */
  static final String SINGLE_CHARACTERS = "想有去来看听说吃喝走买卖写忘做找等住死爱跑哭笑睡坐站玩穿问教杀叫怕恨懂忙冷热高小多等送带拿放换猜骗偷救停飞唱跳谁钱水家车书狗猫手门";
  /** These have an other meaning after a verb. */
  static final String VERB_ENDINGS = " 不到 不了 不起 不下 下去 上去 出来 出去 过来 过去 起来 下来 进来 进去 回来 回去 上来 极了 ";
  /** After these words, 把 is about what comes next: 你帮我把(门关上). */
  static final String BEFORE_OBJECT = " 帮我 应该 可能 最好 决定 准备 ";

  /** Shown before the translations made by [JapaneseGrammar]. Unlike those in
      the dictionary, nobody checked them. */
  static final String APPROXIMATE_MARK = "≈";

  /** Translation of a part of a text. */
  static final class Part
  {
    /** Position in the text. */
    final int start;
    final JapaneseDictionary.Word word;
    /** Either empty or [APPROXIMATE_MARK]. */
    final String mark;

    Part(int s, JapaneseDictionary.Word w, String m)
    {
      start = s;
      word = w;
      mark = m;
    }
  }

  final JapaneseDictionary _japanese;
  final PinyinDictionary _dict;
  final JapaneseGrammar _grammar;
  /** The least recently used translations are removed first. */
  final Map<IntBuffer, List<Part>> _cache =
    new LinkedHashMap<IntBuffer, List<Part>>(16, 0.75f, true)
    {
      @Override
      protected boolean removeEldestEntry(Map.Entry<IntBuffer, List<Part>> e)
      {
        return size() > CACHE_SIZE;
      }
    };

  public JapaneseTranslator(JapaneseDictionary japanese, PinyinDictionary dict)
  {
    _japanese = japanese;
    _dict = dict;
    _grammar = new JapaneseGrammar(japanese);
  }

  /** Translate the text made of [words], which are IDs from the Pinyin
      dictionary. The result is empty if there is no translation. */
  List<Part> translate(int[] words)
  {
    IntBuffer key = IntBuffer.wrap(words);
    List<Part> res = _cache.get(key);
    if (res == null)
    {
      try { res = Collections.unmodifiableList(translate_text(words)); }
      // This is called for each letter typed. A mistake in one of the many rules
      // must not prevent from typing.
      catch (RuntimeException e) { res = Collections.emptyList(); }
      _cache.put(key, res);
    }
    return res;
  }

  /** Translate what is before, between and after the English words of a
      candidate. */
  List<Part> translate(PinyinDecoder.Candidate c)
  {
    if (c.english.size() == 0)
      return translate(c.words);
    List<Part> res = new ArrayList<Part>();
    int start = 0;
    int pos = 0; // In the text
    for (int i = 0, n = 0; i <= c.words.length; i++)
    {
      if (i < c.words.length && c.words[i] != PinyinDictionary.ENGLISH_WORD)
        continue;
      for (Part p : translate(Arrays.copyOfRange(c.words, start, i)))
        res.add(new Part(pos + p.start, p.word, p.mark));
      start = i + 1;
      if (i < c.words.length)
      {
        String english = c.english.get(n++);
        pos = c.text.indexOf(english, pos) + english.length();
      }
    }
    return res;
  }

  /** The translation of an entire candidate. [null] if it is not translated or if
      only some of its words are. */
  Part translate_whole(PinyinDecoder.Candidate c)
  {
    for (Part p : translate(c))
      if (p.word.chinese.length() == c.text.length())
        return p;
    return null;
  }

  /** Like [translate()] but exceptions are not hidden. */
  List<Part> translate_text(int[] words)
  {
    List<Part> res = new ArrayList<Part>();
    StringBuilder b = new StringBuilder();
    // Where each word starts
    int[] starts = new int[words.length + 1];
    for (int i = 0; i < words.length; i++)
    {
      if (!PinyinDictionary.is_word(words[i]))
        return res; // A letter that was not converted
      b.append(_dict.word(words[i]));
      starts[i + 1] = b.length();
    }
    String text = b.toString();
    if (add(res, text, 0, text.length()))
      return res;
    Part line = translate_line(text, text);
    if (line == null && should_end_with_ba(text))
      line = translate_line(text,
          text.substring(0, text.length() - 1) + "吧");
    if (line != null)
    {
      res.add(line);
      return res;
    }
    for (int i = 0; i < words.length;)
    {
      int next = add_words(res, text, starts, i);
      if (next == i)
        add_parts(res, text, starts[i], starts[++next]);
      i = next;
    }
    if (words.length > 1)
      remove_common_words(res);
    return res;
  }

  /** Translate [line], which is how [text] should be written. [null] if it is
      not understood as a whole. */
  Part translate_line(String text, String line)
  {
    JapaneseDictionary.Word w = _japanese.find(line);
    if (w != null)
      return new Part(0, new JapaneseDictionary.Word(text, w.writing, w.reading,
            w.kind), "");
    JapaneseGrammar.Text t = _grammar.translate(line);
    if (t == null)
      return null;
    return new Part(0, new JapaneseDictionary.Word(text, t.writing, t.reading,
          t.kind), APPROXIMATE_MARK);
  }

  /** Whether the last character is 把 in place of 吧. They are pronounced the
      same and [PinyinDecoder] often proposes the wrong one at the end of a
      sentence: 我们开始把. */
  static boolean should_end_with_ba(String text)
  {
    int n = text.length();
    return n > 2 && text.charAt(n - 1) == '把'
      && (n == 3 || !contains(BEFORE_OBJECT, text.substring(n - 3, n - 1)));
  }

  /** Look for the longest known text made of several words that starts with the
      word [i]. Returns the index of the word after it, [i] if there's none. */
  int add_words(List<Part> dst, String text, int[] starts, int i)
  {
    for (int end = starts.length - 1; end > i + 1; end--)
      if (add(dst, text, starts[i], starts[end]))
        return end;
    return i;
  }

  /** Translate a single word or the smaller words that it is made of. */
  void add_parts(List<Part> dst, String text, int start, int end)
  {
    if (add(dst, text, start, end))
      return;
    int single = single_character(text, start, end);
    if (single != -1)
    {
      add(dst, text, single, single + 1);
      return;
    }
    for (int i = start; i < end;)
    {
      int part_end = end;
      while (part_end > i + 1
          && (i == start
            || !contains(VERB_ENDINGS, text.substring(i, part_end)))
          && !add(dst, text, i, part_end))
        part_end--;
      i = part_end;
    }
  }

  /** The position of the only character that has a meaning by itself in a short
      word like 不想. [-1] if that's not the case. */
  static int single_character(String text, int start, int end)
  {
    if (end - start != 2 && end - start != 3)
      return -1;
    int res = -1;
    for (int i = start; i < end; i++)
    {
      if (FUNCTION_CHARACTERS.indexOf(text.charAt(i)) != -1)
        continue;
      if (res != -1 || SINGLE_CHARACTERS.indexOf(text.charAt(i)) == -1)
        return -1;
      res = i;
    }
    return res;
  }

  /** Add the translation of a part of [text] if there is one. Returns [false] if
      smaller parts should be translated instead. */
  boolean add(List<Part> dst, String text, int start, int end)
  {
    String s = text.substring(start, end);
    JapaneseDictionary.Word w = _japanese.find(s);
    if (w == null)
      return _japanese.contains(s);
    if (w.kind == 'p' && s.length() < text.length()
        && !contains(INDEPENDENT_LINES, s))
      return false;
    dst.add(new Part(start, w, ""));
    return true;
  }

  static void remove_common_words(List<Part> parts)
  {
    for (int i = parts.size() - 1; i >= 0; i--)
      if (contains(COMMON_WORDS, parts.get(i).word.chinese))
        parts.remove(i);
  }

  /** [words] are separated by spaces. */
  static boolean contains(String words, String word)
  {
    return words.contains(" " + word + " ");
  }
}
