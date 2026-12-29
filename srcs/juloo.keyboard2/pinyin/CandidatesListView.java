package juloo.keyboard2.pinyin;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import juloo.keyboard2.R;

/** Show candidates either on a single row that is as wide as needed or in a grid
    that is as high as needed. There can be hundreds of candidates, which would
    be slow to show using a view for each of them.
    A candidate that is held can be entered in an other form by moving the finger
    up or down, see [form_at()]. Moving it right away does what the parents of
    this view do, for example scrolling. */
final class CandidatesListView extends View
{
  /** Number of candidates that are translated. */
  static final int NOTES_COUNT = 5;
  /** Below this contrast with the background, a color is hard to read. */
  static final double MIN_CONTRAST = 3;

  final boolean _is_grid;
  /** Space around each candidate. */
  final int _gap;
  final int _label_color;
  final int _first_label_color;
  /** Whether the first candidate is bold because its color doesn't show that it
      is different from the others. */
  final boolean _first_is_bold;
  final Paint _paint = new Paint(Paint.ANTI_ALIAS_FLAG);
  final Paint _line_paint = new Paint();
  /** Drawn behind the candidate that is held. */
  final Paint _held_paint = new Paint(Paint.ANTI_ALIAS_FLAG);
  final float _corner_radius;
  final Paint _note_paint = new Paint(Paint.ANTI_ALIAS_FLAG);
  final Rect _clip = new Rect();
  final GestureDetector _gestures;
  /** Distance after which the finger is not on the held candidate anymore. */
  final float _swipe_distance;
  Listener _listener = null;
  float _text_size = 0;
  /** Height of the rows of the grid. */
  int _row_height = 1;
  List<PinyinDecoder.Candidate> _candidates = Collections.emptyList();
  /** [null] if translations are not shown. */
  JapaneseTranslator _translator = null;
  float _note_size = 0;
  /** The translations of the first candidates. */
  List<List<Note>> _notes = Collections.emptyList();
  /** The last row of the grid on which there are translations. */
  int _last_note_row = -1;
  /** Width for which the positions below were computed. [-1] when they must be
      computed again. */
  int _placed_width = -1;
  /** Position of the candidates. */
  float[] _left = new float[0];
  float[] _right = new float[0];
  int[] _row = new int[0];
  /** Index of the candidate that is being held. [-1] if there's none. */
  int _held = -1;
  /** What is entered when the finger is lifted. [null] for nothing. */
  PinyinComposer.Form _held_form = null;
  /** Where the finger was when the candidate started being held. */
  float _held_x = 0;
  float _held_y = 0;

  CandidatesListView(Context context, AttributeSet attrs, boolean is_grid)
  {
    super(context);
    _is_grid = is_grid;
    _gap = (int)getResources().getDimension(R.dimen.candidates_gap);
    _corner_radius =
      getResources().getDimension(R.dimen.candidates_corner_radius);
    TypedArray s = context.getTheme().obtainStyledAttributes(attrs,
        R.styleable.keyboard, 0, 0);
    _label_color = s.getColor(R.styleable.keyboard_colorLabel, 0);
    int activated_color =
      s.getColor(R.styleable.keyboard_colorLabelActivated, _label_color);
    // In some themes, this color is made for keys that are pressed
    _first_is_bold = activated_color == _label_color
      || contrast(activated_color,
          s.getColor(R.styleable.keyboard_colorKeyboard, 0)) < MIN_CONTRAST;
    _first_label_color = _first_is_bold ? _label_color : activated_color;
    _note_paint.setColor(s.getColor(R.styleable.keyboard_colorSubLabel, 0));
    s.recycle();
    _paint.setTextAlign(Paint.Align.CENTER);
    // Some characters are drawn differently in Japanese
    _paint.setTextLocale(Locale.SIMPLIFIED_CHINESE);
    _note_paint.setTextAlign(Paint.Align.CENTER);
    _note_paint.setTextLocale(Locale.JAPANESE);
    _line_paint.setColor(_label_color);
    _line_paint.setAlpha(32);
    _held_paint.setColor(_label_color);
    _held_paint.setAlpha(32);
    _gestures = new GestureDetector(context,
        new GestureDetector.SimpleOnGestureListener()
        {
          @Override
          public boolean onDown(MotionEvent e) { return true; }

          @Override
          public boolean onSingleTapUp(MotionEvent e)
          {
            int i = index_at(e.getX(), e.getY());
            if (i != -1)
              _listener.candidate_selected(_candidates.get(i),
                  PinyinComposer.Form.CHINESE);
            return true;
          }

          @Override
          public void onLongPress(MotionEvent e) { hold(e.getX(), e.getY()); }
        });
    _swipe_distance = ViewConfiguration.get(context).getScaledTouchSlop() * 2;
    set_can_hold(false);
    // Don't ignore the second tap when choosing several candidates quickly
    _gestures.setOnDoubleTapListener(null);
  }

  /** Otherwise, holding a candidate does the same as tapping it. */
  void set_can_hold(boolean can_hold)
  {
    _gestures.setIsLongpressEnabled(can_hold);
  }

  void set_sizes(float text_size, int row_height)
  {
    _text_size = text_size;
    _row_height = Math.max(1, row_height);
    _paint.setTextSize(text_size);
    refresh();
  }

  /** Show translations under the first candidates. [translator] is [null] to
      not show them. */
  void set_translator(JapaneseTranslator translator, float text_size)
  {
    _translator = translator;
    _note_size = text_size;
    _note_paint.setTextSize(text_size);
    refresh();
  }

  void set_candidates(List<PinyinDecoder.Candidate> candidates)
  {
    _candidates = candidates;
    refresh();
  }

  void refresh()
  {
    stop_holding();
    _notes = new ArrayList<List<Note>>();
    if (_translator != null)
      for (int i = 0; i < Math.min(NOTES_COUNT, _candidates.size()); i++)
        _notes.add(make_notes(_candidates.get(i)));
    _placed_width = -1;
    if (!_is_grid)
      place_candidates(0);
    requestLayout();
    invalidate();
  }

  /** The translations to show under a candidate. When they don't all fit, those
      at the end are preferred because they are about what was typed last. */
  List<Note> make_notes(PinyinDecoder.Candidate c)
  {
    List<Note> res = new ArrayList<Note>();
    float width = _paint.measureText(c.text);
    // The notes can be slightly wider than the candidate
    float left = -_gap;
    float right = width + _gap;
    List<JapaneseTranslator.Part> parts = _translator.translate(c.words);
    for (int i = parts.size() - 1; i >= 0; i--)
    {
      JapaneseTranslator.Part p = parts.get(i);
      // Written with the same characters, the reading is more useful
      String text = p.mark
        + (p.word.same_writing ? p.word.reading : p.word.writing);
      float note_width = _note_paint.measureText(text);
      if (p.word.chinese.length() == c.text.length())
      {
        res.add(new Note(text, 0, note_width, true));
        break;
      }
      float center = _paint.measureText(c.text.substring(0, p.start))
        + _paint.measureText(p.word.chinese) / 2;
      if (center - note_width / 2 < left || center + note_width / 2 > right)
        continue;
      res.add(new Note(text, center - width / 2, note_width, false));
      right = center - (note_width + _note_paint.getTextSize()) / 2;
    }
    return res;
  }

  List<Note> notes(int i)
  {
    return (i < _notes.size()) ? _notes.get(i) : Collections.<Note>emptyList();
  }

  /** Compute the position of each candidate. [width] is only used by the grid,
      in which candidates are as wide as one or several columns. */
  void place_candidates(int width)
  {
    if (width == _placed_width)
      return;
    _placed_width = width;
    _last_note_row = -1;
    int n = _candidates.size();
    float column = Math.max(1, (_text_size + _gap) * 2);
    column = width / Math.max(1, (float)Math.floor(width / column));
    _left = new float[n];
    _right = new float[n];
    _row = new int[n];
    float x = 0;
    int row = 0;
    for (int i = 0; i < n; i++)
    {
      float w = _paint.measureText(text(i));
      for (Note note : notes(i))
        w = Math.max(w, Math.abs(note.x) * 2 + note.width);
      w += _gap * 2;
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
      if (notes(i).size() > 0)
        _last_note_row = row;
    }
  }

  String text(int i) { return _candidates.get(i).text; }

  /** Whether there's space for translations under the candidates of a row. On a
      single row, this doesn't depend on what the candidates are because they
      would move while typing. */
  boolean has_notes(int row)
  {
    return _is_grid ? row <= _last_note_row : _translator != null;
  }

  /** Number of candidates on the first row that are entirely visible when the
      view is not wider than [width]. */
  int count_visible(int width)
  {
    int n = 0;
    while (n < _right.length && _row[n] == 0 && _right[n] <= width)
      n++;
    return n;
  }

  /** Index of the candidate at a position. [-1] if there's none. */
  int index_at(float x, float y)
  {
    int row = _is_grid ? (int)(y / _row_height) : 0;
    for (int i = 0; i < _right.length; i++)
      if (_row[i] == row && x < _right[i])
        return i;
    return -1;
  }

  /** What is entered when the finger moved by this much since it started holding
      a candidate. Moving it sideways cancels. */
  PinyinComposer.Form form_at(float dx, float dy)
  {
    if (Math.max(Math.abs(dx), Math.abs(dy)) < _swipe_distance)
      return PinyinComposer.Form.CHINESE;
    if (Math.abs(dy) < Math.abs(dx))
      return null;
    return (dy < 0) ? PinyinComposer.Form.PINYIN : PinyinComposer.Form.JAPANESE;
  }

  /** Start holding the candidate at a position. */
  void hold(float x, float y)
  {
    int i = index_at(x, y);
    if (i == -1)
      return;
    // The parents must not scroll or be dragged anymore
    getParent().requestDisallowInterceptTouchEvent(true);
    _held = i;
    _held_x = x;
    _held_y = y;
    set_held_form(PinyinComposer.Form.CHINESE);
  }

  void set_held_form(PinyinComposer.Form form)
  {
    if (form == _held_form)
      return;
    _held_form = form;
    _listener.candidate_held(_candidates.get(_held), form);
    invalidate();
  }

  void stop_holding()
  {
    if (_held == -1)
      return;
    _held = -1;
    _held_form = null;
    _listener.candidate_released();
    invalidate();
  }

  /** Follow the finger that is holding a candidate. */
  void handle_held(MotionEvent e)
  {
    PinyinComposer.Form form =
      form_at(e.getX() - _held_x, e.getY() - _held_y);
    switch (e.getActionMasked())
    {
      case MotionEvent.ACTION_MOVE:
        set_held_form(form);
        break;
      case MotionEvent.ACTION_UP:
        PinyinDecoder.Candidate c = _candidates.get(_held);
        stop_holding();
        if (form != null)
          _listener.candidate_selected(c, form);
        break;
      default: // Cancelled or an other finger touches the view
        stop_holding();
        break;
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
    float text_height = _paint.descent() - _paint.ascent();
    float note_height = _note_paint.descent() - _note_paint.ascent();
    // From the bottom of a candidate to the baseline of its translation
    float note_baseline = _paint.descent() - _note_paint.ascent();
    for (int i = 0; i < _right.length; i++)
    {
      int top = _row[i] * height;
      if (clipped && (top > _clip.bottom || top + height < _clip.top
            || _left[i] > _clip.right || _right[i] < _clip.left))
        continue;
      if (_left[i] == 0 && top > 0)
        canvas.drawLine(0, top, getWidth(), top, _line_paint);
      if (i == _held && _held_form == PinyinComposer.Form.CHINESE)
      {
        float mx = _corner_radius / 4;
        float my = _is_grid ? mx : 0; // There's less space on a single row
        canvas.drawRoundRect(_left[i] + mx, top + my, _right[i] - mx,
            top + height - my, _corner_radius, _corner_radius, _held_paint);
      }
      float baseline = top - _paint.ascent() + (height - text_height
          - (has_notes(_row[i]) ? note_height : 0)) / 2;
      // The first candidate is entered by the space bar
      _paint.setColor(i == 0 ? _first_label_color : _label_color);
      _paint.setFakeBoldText(i == 0 && _first_is_bold);
      String text = text(i);
      float scale = fit(i, _paint.measureText(text));
      _paint.setTextSize(_text_size * scale);
      float center = (_left[i] + _right[i]) / 2;
      canvas.drawText(text, center, baseline, _paint);
      _paint.setTextSize(_text_size);
      _paint.setFakeBoldText(false);
      for (Note note : notes(i))
      {
        _note_paint.setTextSize(_note_size
            * (note.whole ? fit(i, note.width) : scale));
        canvas.drawText(note.text, note_center(note, i, center, scale),
            baseline + note_baseline, _note_paint);
      }
      _note_paint.setTextSize(_note_size);
    }
  }

  /** How much to shrink a text to make it fit in the grid. */
  float fit(int i, float text_width)
  {
    return _is_grid ? Math.min(1, (_right[i] - _left[i] - _gap) / text_width) : 1;
  }

  /** [scale] is how much the candidate was shrunk. */
  float note_center(Note note, int i, float candidate_center, float scale)
  {
    float x = candidate_center + note.x * scale;
    if (_is_grid || i > 0 || !note.whole)
      return x;
    // A sentence can be wider than what is visible without scrolling
    int visible = ((View)getParent()).getWidth();
    float margin = _gap + note.width / 2;
    return Math.min(x, Math.max(margin, visible - margin));
  }

  @Override
  public boolean onTouchEvent(MotionEvent e)
  {
    if (_held != -1)
      handle_held(e);
    return _gestures.onTouchEvent(e);
  }

  /** The contrast between two colors, from 1 when they are the same to 21. */
  static double contrast(int a, int b)
  {
    double la = luminance(a) + 0.05;
    double lb = luminance(b) + 0.05;
    return Math.max(la, lb) / Math.min(la, lb);
  }

  static double luminance(int color)
  {
    return 0.2126 * linear(Color.red(color)) + 0.7152 * linear(Color.green(color))
      + 0.0722 * linear(Color.blue(color));
  }

  static double linear(int c)
  {
    double v = c / 255.;
    return (v <= 0.04045) ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
  }

  static interface Listener
  {
    /** [form] is what should be entered. */
    public void candidate_selected(PinyinDecoder.Candidate c,
        PinyinComposer.Form form);
    /** A candidate is being held. Called again each time what will be entered
        changes. [form] is [null] if nothing will be entered. */
    public void candidate_held(PinyinDecoder.Candidate c,
        PinyinComposer.Form form);
    /** The candidate is not held anymore. [candidate_selected()] is called next
        if something should be entered. */
    public void candidate_released();
  }

  /** A translation shown under the words that it is about. */
  static final class Note
  {
    final String text;
    /** Position of its center relative to the center of the candidate. */
    final float x;
    final float width;
    /** Whether it is the translation of the entire candidate. */
    final boolean whole;

    Note(String t, float x_, float w, boolean whole_)
    {
      text = t;
      x = x_;
      width = w;
      whole = whole_;
    }
  }
}
