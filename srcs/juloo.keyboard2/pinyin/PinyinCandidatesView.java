package juloo.keyboard2.pinyin;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import juloo.keyboard2.Config;
import juloo.keyboard2.R;

/** Show the Pinyin being typed and a scrollable list of candidates. This takes
    the place of [CandidatesView] when typing Pinyin. */
public final class PinyinCandidatesView extends LinearLayout
{
  /** Size of elements relative to the height of the view. */
  static final float READING_HEIGHT = 0.3f;
  static final float READING_TEXT_SIZE = 0.24f;
  static final float CANDIDATE_TEXT_SIZE = 0.42f;

  final TextView _reading;
  final HorizontalScrollView _scroll;
  final CandidatesStrip _strip;
  final int _label_color;
  final int _first_label_color;
  Callback _callback = null;

  public PinyinCandidatesView(Context context, AttributeSet attrs)
  {
    super(context, attrs);
    TypedArray s = context.getTheme().obtainStyledAttributes(attrs,
        R.styleable.keyboard, 0, 0);
    _label_color = s.getColor(R.styleable.keyboard_colorLabel, 0);
    _first_label_color =
      s.getColor(R.styleable.keyboard_colorLabelActivated, _label_color);
    int reading_color =
      s.getColor(R.styleable.keyboard_colorSubLabel, _label_color);
    s.recycle();
    setOrientation(VERTICAL);
    _reading = new TextView(context);
    _reading.setTextColor(reading_color);
    _reading.setSingleLine(true);
    _reading.setIncludeFontPadding(false);
    _reading.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
    int gap = (int)getResources().getDimension(R.dimen.candidates_gap);
    _reading.setPadding(gap, 0, gap, 0);
    addView(_reading, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0,
          READING_HEIGHT));
    _strip = new CandidatesStrip(context, gap);
    _scroll = new HorizontalScrollView(context);
    _scroll.setHorizontalScrollBarEnabled(false);
    _scroll.setFillViewport(true);
    _scroll.addView(_strip, new ViewGroup.LayoutParams(
          ViewGroup.LayoutParams.WRAP_CONTENT,
          ViewGroup.LayoutParams.MATCH_PARENT));
    addView(_scroll, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0,
          1 - READING_HEIGHT));
  }

  public void set_callback(Callback c)
  {
    _callback = c;
  }

  /** Set the height of the view. It is as high as [CandidatesView]. */
  public void refresh_config(Config config)
  {
    float height = config.keyboard_rows_height_pixels
      * (1 - config.key_vertical_margin_ratio);
    ViewGroup.LayoutParams p = getLayoutParams();
    p.height = (int)height;
    setLayoutParams(p);
    _reading.setTextSize(TypedValue.COMPLEX_UNIT_PX,
        height * READING_TEXT_SIZE);
    _strip.set_text_size(height * CANDIDATE_TEXT_SIZE);
  }

  public void set_candidates(String reading,
      List<PinyinDecoder.Candidate> candidates)
  {
    _reading.setText(reading);
    _strip.set_candidates(candidates);
    _scroll.scrollTo(0, 0);
  }

  /** There can be hundreds of candidates, which would be slow to show using a
      view for each of them. */
  final class CandidatesStrip extends View
  {
    final int _gap;
    final Paint _paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Rect _clip = new Rect();
    final GestureDetector _gestures;
    List<PinyinDecoder.Candidate> _candidates = Collections.emptyList();
    /** Right side of each candidate. */
    float[] _ends = new float[0];

    CandidatesStrip(Context context, int gap)
    {
      super(context);
      _gap = gap;
      // Some characters are drawn differently in Japanese
      _paint.setTextLocale(Locale.SIMPLIFIED_CHINESE);
      _gestures = new GestureDetector(context,
          new GestureDetector.SimpleOnGestureListener()
          {
            @Override
            public boolean onDown(MotionEvent e) { return true; }

            @Override
            public boolean onSingleTapUp(MotionEvent e)
            {
              select_at(e.getX());
              return true;
            }
          });
      // Holding a candidate also selects it
      _gestures.setIsLongpressEnabled(false);
    }

    void set_text_size(float size)
    {
      _paint.setTextSize(size);
      measure_candidates();
    }

    void set_candidates(List<PinyinDecoder.Candidate> candidates)
    {
      _candidates = candidates;
      measure_candidates();
    }

    void measure_candidates()
    {
      int n = _candidates.size();
      _ends = new float[n];
      float x = 0;
      for (int i = 0; i < n; i++)
      {
        x += _paint.measureText(_candidates.get(i).text) + _gap * 2;
        _ends[i] = x;
      }
      requestLayout();
      invalidate();
    }

    void select_at(float x)
    {
      for (int i = 0; i < _ends.length; i++)
        if (x < _ends[i])
        {
          if (_callback != null)
            _callback.pinyin_candidate_selected(_candidates.get(i));
          return;
        }
    }

    @Override
    protected void onMeasure(int width_spec, int height_spec)
    {
      int n = _ends.length;
      int width = (n == 0) ? 0 : (int)Math.ceil(_ends[n - 1]);
      if (MeasureSpec.getMode(width_spec) == MeasureSpec.EXACTLY)
        width = Math.max(width, MeasureSpec.getSize(width_spec));
      setMeasuredDimension(width, MeasureSpec.getSize(height_spec));
    }

    @Override
    protected void onDraw(Canvas canvas)
    {
      boolean clipped = canvas.getClipBounds(_clip);
      float y = (getHeight() - _paint.ascent() - _paint.descent()) / 2;
      float start = 0;
      for (int i = 0; i < _ends.length; i++)
      {
        if (clipped && start > _clip.right)
          break;
        if (!clipped || _ends[i] >= _clip.left)
        {
          // The first candidate is entered by the space bar
          _paint.setColor(i == 0 ? _first_label_color : _label_color);
          canvas.drawText(_candidates.get(i).text, start + _gap, y, _paint);
        }
        start = _ends[i];
      }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e)
    {
      return _gestures.onTouchEvent(e);
    }
  }

  public static interface Callback
  {
    public void pinyin_candidate_selected(PinyinDecoder.Candidate c);
  }
}
