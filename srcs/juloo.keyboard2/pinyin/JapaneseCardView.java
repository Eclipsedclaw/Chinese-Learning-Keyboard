package juloo.keyboard2.pinyin;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import juloo.keyboard2.R;

/** Show the Japanese translation of what was just entered: how each word is
    read, how it is written and the Chinese word. Tapping a word enters it. */
final class JapaneseCardView extends View
{
  /** The text becomes smaller to show more words, but not smaller than this. */
  static final float MIN_SCALE = 0.7f;

  /** This takes the place of the candidates. The second tap of a double tap on a
      candidate must not enter the translation too. */
  static final int IGNORE_DURATION = ViewConfiguration.getDoubleTapTimeout();

  /** Space around each word. */
  final int _gap;
  final int _label_color;
  final int _sub_label_color;
  final Paint _paint = new Paint(Paint.ANTI_ALIAS_FLAG);
  /** Drawn behind the word that is being pressed. */
  final Paint _pressed_paint = new Paint(Paint.ANTI_ALIAS_FLAG);
  final float _corner_radius;
  Listener _listener = null;
  float _text_size = 0;
  float _small_text_size = 0;
  List<JapaneseTranslator.Part> _words = Collections.emptyList();
  /** When [_words] last changed. */
  long _changed_at = 0;
  /** Index of the word that is being pressed. [-1] if there's none. */
  int _pressed = -1;

  JapaneseCardView(Context context, AttributeSet attrs)
  {
    super(context);
    _gap = (int)getResources().getDimension(R.dimen.candidates_gap);
    _corner_radius =
      getResources().getDimension(R.dimen.candidates_corner_radius);
    TypedArray s = context.getTheme().obtainStyledAttributes(attrs,
        R.styleable.keyboard, 0, 0);
    _label_color = s.getColor(R.styleable.keyboard_colorLabel, 0);
    _sub_label_color = s.getColor(R.styleable.keyboard_colorSubLabel, 0);
    s.recycle();
    _paint.setTextAlign(Paint.Align.CENTER);
    _pressed_paint.setColor(_label_color);
    _pressed_paint.setAlpha(32);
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
    if (words == _words)
      return;
    _words = words;
    _changed_at = SystemClock.uptimeMillis();
    set_pressed(-1);
    invalidate();
  }

  void set_pressed(int i)
  {
    if (i == _pressed)
      return;
    _pressed = i;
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

  /** Index of the word at a position. [-1] if there's none. */
  int index_at(float x, float y)
  {
    if (_words.size() == 0 || x < 0 || y < 0 || y > getHeight())
      return -1;
    float scale = scale();
    float right = 0;
    for (int i = 0; i < _words.size(); i++)
    {
      right += width(_words.get(i)) * scale + _gap * 2;
      if (right > getWidth() + 1)
        return -1; // Not shown, like the next ones
      if (x < right)
        return i;
    }
    return -1;
  }

  /** Moving the finger to an other word cancels. */
  @Override
  public boolean onTouchEvent(MotionEvent e)
  {
    int i = index_at(e.getX(), e.getY());
    switch (e.getActionMasked())
    {
      case MotionEvent.ACTION_DOWN:
        if (e.getEventTime() - _changed_at >= IGNORE_DURATION)
          set_pressed(i);
        break;
      case MotionEvent.ACTION_MOVE:
        if (i != _pressed)
          set_pressed(-1);
        break;
      case MotionEvent.ACTION_UP:
        boolean selected = i != -1 && i == _pressed;
        set_pressed(-1);
        if (selected)
          _listener.translation_selected(_words.get(i));
        break;
      default: // Cancelled or an other finger touches the view
        set_pressed(-1);
        break;
    }
    return true;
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
    for (int i = 0; i < _words.size(); i++)
    {
      JapaneseTranslator.Part p = _words.get(i);
      float width = width(p) * scale + _gap * 2;
      if (x + width > getWidth() + 1)
        return;
      if (i == _pressed)
        canvas.drawRoundRect(x + _corner_radius / 4, 0,
            x + width - _corner_radius / 4, getHeight(), _corner_radius,
            _corner_radius, _pressed_paint);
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

  static interface Listener
  {
    /** A word or the translation of the entire text was tapped. */
    public void translation_selected(JapaneseTranslator.Part p);
  }
}
