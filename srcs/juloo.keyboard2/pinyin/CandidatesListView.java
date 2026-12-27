package juloo.keyboard2.pinyin;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import juloo.keyboard2.R;

/** Show candidates either on a single row that is as wide as needed or in a grid
    that is as high as needed. There can be hundreds of candidates, which would
    be slow to show using a view for each of them. */
final class CandidatesListView extends View
{
  final boolean _is_grid;
  /** Space around each candidate. */
  final int _gap;
  final int _label_color;
  final int _first_label_color;
  final Paint _paint = new Paint(Paint.ANTI_ALIAS_FLAG);
  final Paint _line_paint = new Paint();
  final Rect _clip = new Rect();
  final GestureDetector _gestures;
  PinyinCandidatesView.Callback _callback = null;
  float _text_size = 0;
  /** Height of the rows of the grid. */
  int _row_height = 1;
  List<PinyinDecoder.Candidate> _candidates = Collections.emptyList();
  /** Index of the first candidate that is shown. */
  int _first = 0;
  /** Width for which the positions below were computed. [-1] when they must be
      computed again. */
  int _placed_width = -1;
  /** Position of the candidates that are shown, starting from [_first]. */
  float[] _left = new float[0];
  float[] _right = new float[0];
  int[] _row = new int[0];

  CandidatesListView(Context context, AttributeSet attrs, boolean is_grid)
  {
    super(context);
    _is_grid = is_grid;
    _gap = (int)getResources().getDimension(R.dimen.candidates_gap);
    TypedArray s = context.getTheme().obtainStyledAttributes(attrs,
        R.styleable.keyboard, 0, 0);
    _label_color = s.getColor(R.styleable.keyboard_colorLabel, 0);
    _first_label_color =
      s.getColor(R.styleable.keyboard_colorLabelActivated, _label_color);
    s.recycle();
    _paint.setTextAlign(Paint.Align.CENTER);
    // Some characters are drawn differently in Japanese
    _paint.setTextLocale(Locale.SIMPLIFIED_CHINESE);
    _line_paint.setColor(_label_color);
    _line_paint.setAlpha(32);
    _gestures = new GestureDetector(context,
        new GestureDetector.SimpleOnGestureListener()
        {
          @Override
          public boolean onDown(MotionEvent e) { return true; }

          @Override
          public boolean onSingleTapUp(MotionEvent e)
          {
            select_at(e.getX(), e.getY());
            return true;
          }
        });
    // Holding a candidate also selects it
    _gestures.setIsLongpressEnabled(false);
    // Don't ignore the second tap when choosing several candidates quickly
    _gestures.setOnDoubleTapListener(null);
  }

  void set_sizes(float text_size, int row_height)
  {
    _text_size = text_size;
    _row_height = Math.max(1, row_height);
    _paint.setTextSize(text_size);
    refresh();
  }

  /** Show the candidates starting from [first]. */
  void set_candidates(List<PinyinDecoder.Candidate> candidates, int first)
  {
    _candidates = candidates;
    _first = first;
    refresh();
  }

  void refresh()
  {
    _placed_width = -1;
    if (!_is_grid)
      place_candidates(0);
    requestLayout();
    invalidate();
  }

  /** Compute the position of each candidate. [width] is only used by the grid,
      in which candidates are as wide as one or several columns. */
  void place_candidates(int width)
  {
    if (width == _placed_width)
      return;
    _placed_width = width;
    int n = _candidates.size() - _first;
    float column = Math.max(1, (_text_size + _gap) * 2);
    column = width / Math.max(1, (float)Math.floor(width / column));
    _left = new float[n];
    _right = new float[n];
    _row = new int[n];
    float x = 0;
    int row = 0;
    for (int i = 0; i < n; i++)
    {
      float w = _paint.measureText(text(i)) + _gap * 2;
      if (_is_grid)
      {
        w = Math.min((float)Math.ceil(w / column) * column, width);
        if (x + w > width + 1)
        {
          x = 0;
          row++;
        }
      }
      _left[i] = x;
      x += w;
      _right[i] = x;
      _row[i] = row;
    }
  }

  String text(int i) { return _candidates.get(_first + i).text; }

  /** Number of candidates on the first row that are entirely visible when the
      view is not wider than [width]. */
  int count_visible(int width)
  {
    int n = 0;
    while (n < _right.length && _row[n] == 0 && _right[n] <= width)
      n++;
    return n;
  }

  void select_at(float x, float y)
  {
    int row = _is_grid ? (int)(y / _row_height) : 0;
    for (int i = 0; i < _right.length; i++)
      if (_row[i] == row && x < _right[i])
      {
        if (_callback != null)
          _callback.pinyin_candidate_selected(_candidates.get(_first + i));
        return;
      }
  }

  @Override
  protected void onMeasure(int width_spec, int height_spec)
  {
    int width = MeasureSpec.getSize(width_spec);
    if (_is_grid)
    {
      place_candidates(width);
      int n = _row.length;
      setMeasuredDimension(width,
          (n == 0) ? 0 : (_row[n - 1] + 1) * _row_height);
      return;
    }
    int n = _right.length;
    int content_width = (n == 0) ? 0 : (int)Math.ceil(_right[n - 1]);
    // Fill the parent
    if (MeasureSpec.getMode(width_spec) == MeasureSpec.EXACTLY)
      content_width = Math.max(content_width, width);
    setMeasuredDimension(content_width, MeasureSpec.getSize(height_spec));
  }

  @Override
  protected void onDraw(Canvas canvas)
  {
    boolean clipped = canvas.getClipBounds(_clip);
    int height = _is_grid ? _row_height : getHeight();
    float baseline = (height - _paint.ascent() - _paint.descent()) / 2;
    for (int i = 0; i < _right.length; i++)
    {
      int top = _row[i] * height;
      if (clipped && (top > _clip.bottom || top + height < _clip.top
            || _left[i] > _clip.right || _right[i] < _clip.left))
        continue;
      if (_left[i] == 0 && top > 0)
        canvas.drawLine(0, top, getWidth(), top, _line_paint);
      // The first candidate is entered by the space bar
      _paint.setColor(_first + i == 0 ? _first_label_color : _label_color);
      String text = text(i);
      if (_is_grid) // Make long candidates fit in the grid
        _paint.setTextSize(_text_size * Math.min(1,
              (_right[i] - _left[i] - _gap) / _paint.measureText(text)));
      canvas.drawText(text, (_left[i] + _right[i]) / 2, top + baseline, _paint);
      _paint.setTextSize(_text_size);
    }
  }

  @Override
  public boolean onTouchEvent(MotionEvent e)
  {
    return _gestures.onTouchEvent(e);
  }
}
