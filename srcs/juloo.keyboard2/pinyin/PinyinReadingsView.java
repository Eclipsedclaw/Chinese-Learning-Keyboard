package juloo.keyboard2.pinyin;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import java.util.Collections;
import java.util.List;
import juloo.keyboard2.Config;
import juloo.keyboard2.VibratorCompat;

/** The possible readings of the next syllable, the most likely first. The list
    can be scrolled when there are more of them than what fits.
    It takes the place of the keys that show the first readings when these keys
    are above each other, see [Keyboard2View.place_readings_view()]. The keys come
    back when there's nothing to choose. */
public final class PinyinReadingsView extends ScrollView
{
  /** Number of readings that are visible at once. The last one is cut in half to
      show that there are more of them. The right reading is nearly always one of
      the first four. */
  static final float MAX_VISIBLE = 4.5f;
  /** Sizes in dp. Less readings are visible when they would be too small to be
      touched easily. */
  static final int MIN_READING_HEIGHT = 36;
  static final int BAR_WIDTH = 3;
  static final int BAR_MARGIN = 2;
  /** Opacity of what is drawn around the readings, out of 255. */
  static final int LINE_ALPHA = 32;
  static final int BAR_ALPHA = 80;

  final Readings _list;
  final Paint _bar_paint = new Paint(Paint.ANTI_ALIAS_FLAG);
  final RectF _bar = new RectF();
  Callback _callback = null;
  List<PinyinDecoder.Choice> _readings = Collections.emptyList();
  /** Whether there are keys that this view takes the place of. */
  boolean _has_place = false;

  public PinyinReadingsView(Context context, AttributeSet attrs)
  {
    super(context, attrs);
    // Replaced by a bar that doesn't disappear, see [draw_bar()]
    setVerticalScrollBarEnabled(false);
    setOverScrollMode(View.OVER_SCROLL_NEVER);
    _list = this.new Readings(context);
    addView(_list, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
          ViewGroup.LayoutParams.WRAP_CONTENT));
    refresh_visibility();
  }

  public void set_callback(Callback c)
  {
    _callback = c;
  }

  /** Whether this takes the place of the keys. */
  public boolean is_open() { return getVisibility() == View.VISIBLE; }

  /** The first reading is visible after this. */
  public void set_readings(List<PinyinDecoder.Choice> readings)
  {
    _readings = readings;
    _list.set_pressed(-1);
    _list.requestLayout();
    _list.invalidate();
    refresh_visibility();
    if (getScrollY() == 0)
      return;
    scrollTo(0, 0);
    fling(0); // Stop scrolling
  }

  /** Set where this view is relative to its parent. [margin] is the space above
      and below. [color] and [text_size] are those of the labels of the keys. Must
      be called before this view is measured. */
  public void set_place(RectF place, float margin, int color, float text_size)
  {
    FrameLayout.LayoutParams p = (FrameLayout.LayoutParams)getLayoutParams();
    p.gravity = Gravity.TOP | Gravity.LEFT;
    p.leftMargin = Math.round(place.left);
    p.topMargin = Math.round(place.top + margin);
    p.width = Math.round(place.width());
    p.height = Math.round(place.height() - margin * 2);
    _list.set_style(reading_height(p.height), color, text_size);
    _bar_paint.setColor(color);
    _bar_paint.setAlpha(BAR_ALPHA);
    _has_place = true;
    refresh_visibility();
  }

  /** The keys are not on the layout or this view can't take their place. */
  public void remove_place()
  {
    _has_place = false;
    refresh_visibility();
  }

  void refresh_visibility()
  {
    setVisibility(_has_place && _readings.size() > 0 ? View.VISIBLE
        : View.INVISIBLE);
  }

  float reading_height(int height)
  {
    float visible = MAX_VISIBLE;
    while (visible > 2 && height / visible < dp(MIN_READING_HEIGHT))
      visible--;
    return height / visible;
  }

  float dp(int v) { return v * getResources().getDisplayMetrics().density; }

  void select(int i)
  {
    VibratorCompat.vibrate(this, Config.globalConfig(),
        VibratorCompat.Mode.TAP);
    if (_callback != null)
      _callback.pinyin_reading_selected(_readings.get(i));
  }

  @Override
  protected void dispatchDraw(Canvas canvas)
  {
    super.dispatchDraw(canvas);
    draw_bar(canvas);
  }

  /** Show which part of the list is visible, unless all of it is. */
  void draw_bar(Canvas canvas)
  {
    float height = getHeight();
    float ratio = height / Math.max(1, _list.getHeight());
    if (ratio >= 1)
      return;
    // The bar doesn't touch the rounded corners of the key
    float margin = dp(BAR_MARGIN);
    float space = height - margin * 4;
    float right = getWidth() - margin * 1.5f;
    // The canvas moves with the list
    float top = getScrollY() + margin * 2 + space * getScrollY() / _list.getHeight();
    _bar.set(right - dp(BAR_WIDTH), top, right, top + space * ratio);
    canvas.drawRoundRect(_bar, _bar.width() / 2, _bar.width() / 2, _bar_paint);
  }

  /** The content of the list. A tap that becomes a scroll is cancelled by
      [ScrollView]. */
  final class Readings extends View
  {
    float _reading_height = 1;
    float _text_size = 0;
    final Paint _paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint _line_paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final RectF _rect = new RectF();
    /** How far the finger can move during a tap. */
    final int _slop;
    /** The reading under the finger. [-1] if there's none. */
    int _pressed = -1;

    Readings(Context context)
    {
      super(context);
      _slop = ViewConfiguration.get(context).getScaledTouchSlop();
      _paint.setTextAlign(Paint.Align.CENTER);
    }

    void set_style(float reading_height, int color, float text_size)
    {
      if (reading_height == _reading_height && color == _paint.getColor()
          && text_size == _text_size)
        return;
      _reading_height = reading_height;
      _text_size = text_size;
      _paint.setColor(color);
      _line_paint.setColor(color);
      _line_paint.setAlpha(LINE_ALPHA);
      requestLayout();
      invalidate();
    }

    void set_pressed(int i)
    {
      if (i == _pressed)
        return;
      _pressed = i;
      invalidate();
    }

    @Override
    protected void onMeasure(int width_spec, int height_spec)
    {
      setMeasuredDimension(MeasureSpec.getSize(width_spec),
          (int)Math.ceil(_readings.size() * _reading_height));
    }

    @Override
    protected void onDraw(Canvas canvas)
    {
      float width = getWidth();
      float gap = dp(BAR_WIDTH + BAR_MARGIN * 2);
      for (int i = 0; i < _readings.size(); i++)
      {
        float top = i * _reading_height;
        if (i > 0)
          canvas.drawRect(gap, top, width - gap, top + dp(1) / 2, _line_paint);
        if (i == _pressed)
        {
          float m = dp(BAR_MARGIN);
          _rect.set(m, top + m, width - m, top + _reading_height - m);
          canvas.drawRoundRect(_rect, m * 2, m * 2, _line_paint);
        }
        String text = _readings.get(i).letters;
        _paint.setTextSize(_text_size);
        _paint.setTextSize(_text_size
            * Math.min(1, (width - gap * 2) / _paint.measureText(text)));
        canvas.drawText(text, width / 2, top
            + (_reading_height - _paint.ascent() - _paint.descent()) / 2, _paint);
      }
    }

    int index_at(float x, float y)
    {
      int i = (int)Math.floor(y / _reading_height);
      return (x < 0 || x >= getWidth() || i < 0 || i >= _readings.size()) ? -1
        : i;
    }

    /** Whether the finger is still on the reading that it touched. It can move a
        little over the edge, like on a button. */
    boolean is_on_pressed(float x, float y)
    {
      float top = _pressed * _reading_height;
      return _pressed != -1 && x >= -_slop && x < getWidth() + _slop
        && y >= top - _slop && y < top + _reading_height + _slop;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e)
    {
      float x = e.getX();
      float y = e.getY();
      switch (e.getActionMasked())
      {
        case MotionEvent.ACTION_DOWN:
          set_pressed(index_at(x, y));
          break;
        case MotionEvent.ACTION_MOVE:
          if (!is_on_pressed(x, y))
            set_pressed(-1);
          break;
        case MotionEvent.ACTION_UP:
          int i = is_on_pressed(x, y) ? _pressed : -1;
          set_pressed(-1);
          if (i != -1)
            select(i);
          break;
        case MotionEvent.ACTION_CANCEL:
          set_pressed(-1);
          break;
      }
      return true;
    }
  }

  public static interface Callback
  {
    /** [c] is one of the readings that were passed to [set_readings()]. */
    public void pinyin_reading_selected(PinyinDecoder.Choice c);
  }
}
