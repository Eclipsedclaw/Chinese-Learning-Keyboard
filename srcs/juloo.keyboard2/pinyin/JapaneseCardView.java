package juloo.keyboard2.pinyin;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import juloo.keyboard2.R;

/** Show the Japanese translation of what was just entered: how each word is
    read, how it is written and the Chinese word. */
final class JapaneseCardView extends View
{
  /** The text becomes smaller to show more words, but not smaller than this. */
  static final float MIN_SCALE = 0.7f;

  /** Space around each word. */
  final int _gap;
  final int _label_color;
  final int _sub_label_color;
  final Paint _paint = new Paint(Paint.ANTI_ALIAS_FLAG);
  float _text_size = 0;
  float _small_text_size = 0;
  List<JapaneseTranslator.Part> _words = Collections.emptyList();

  JapaneseCardView(Context context, AttributeSet attrs)
  {
    super(context);
    _gap = (int)getResources().getDimension(R.dimen.candidates_gap);
    TypedArray s = context.getTheme().obtainStyledAttributes(attrs,
        R.styleable.keyboard, 0, 0);
    _label_color = s.getColor(R.styleable.keyboard_colorLabel, 0);
    _sub_label_color = s.getColor(R.styleable.keyboard_colorSubLabel, 0);
    s.recycle();
    _paint.setTextAlign(Paint.Align.CENTER);
  }

  /** [small_text_size] is the size of the reading and of the Chinese word. */
  void set_sizes(float text_size, float small_text_size)
  {
    _text_size = text_size;
    _small_text_size = small_text_size;
    invalidate();
  }

  void set_words(List<JapaneseTranslator.Part> words)
  {
    _words = words;
    invalidate();
  }

  float text_width(String text, float size)
  {
    _paint.setTextSize(size);
    return _paint.measureText(text);
  }

  /** Width of a word without the space around it. */
  float width(JapaneseTranslator.Part p)
  {
    return Math.max(text_width(p.mark + p.word.writing, _text_size),
        Math.max(text_width(p.word.reading, _small_text_size),
          text_width(p.word.chinese, _small_text_size)));
  }

  /** How much smaller than usual the text must be. The words that are too far
      are not shown but there is always enough space for the first one, which
      might be an entire sentence. */
  float scale()
  {
    float total = 0;
    for (JapaneseTranslator.Part p : _words)
      total += width(p);
    float all = (getWidth() - _gap * 2 * _words.size()) / total;
    float first = (getWidth() - _gap * 2) / width(_words.get(0));
    return Math.min(Math.min(1, first), Math.max(MIN_SCALE, all));
  }

  @Override
  protected void onDraw(Canvas canvas)
  {
    if (_words.size() == 0)
      return;
    float scale = scale();
    float text_size = _text_size * scale;
    float small_text_size = _small_text_size * scale;
    _paint.setTextSize(text_size);
    float ascent = -_paint.ascent();
    float height = ascent + _paint.descent();
    _paint.setTextSize(small_text_size);
    float small_ascent = -_paint.ascent();
    float small_height = small_ascent + _paint.descent();
    float top = (getHeight() - height - small_height * 2) / 2;
    float x = 0;
    for (JapaneseTranslator.Part p : _words)
    {
      float width = width(p) * scale + _gap * 2;
      if (x + width > getWidth() + 1)
        return;
      float center = x + width / 2;
      _paint.setTextLocale(Locale.JAPANESE);
      _paint.setTextSize(text_size);
      _paint.setColor(_label_color);
      canvas.drawText(p.mark + p.word.writing, center,
          top + small_height + ascent, _paint);
      _paint.setTextSize(small_text_size);
      _paint.setColor(_sub_label_color);
      if (!p.word.reading.equals(p.word.writing))
        canvas.drawText(p.word.reading, center, top + small_ascent, _paint);
      _paint.setTextLocale(Locale.SIMPLIFIED_CHINESE);
      canvas.drawText(p.word.chinese, center,
          top + small_height + height + small_ascent, _paint);
      x += width;
    }
  }
}
