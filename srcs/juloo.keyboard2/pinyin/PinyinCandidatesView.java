package juloo.keyboard2.pinyin;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Insets;
import android.os.Build.VERSION;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Collections;
import java.util.List;
import juloo.keyboard2.Config;
import juloo.keyboard2.R;

/** Show the Pinyin being typed and a scrollable list of candidates. This takes
    the place of [CandidatesView] when typing Pinyin.
    The button on the right opens [PinyinCandidatesPanel], which shows more
    candidates. It can also be opened by dragging this view up. */
public final class PinyinCandidatesView extends LinearLayout
{
  /** Size of elements relative to the height of the view. */
  static final float READING_HEIGHT = 0.3f;
  static final float READING_TEXT_SIZE = 0.24f;
  static final float CANDIDATE_TEXT_SIZE = 0.42f;
  static final float PANEL_ROW_HEIGHT = 0.9f;

  final TextView _reading;
  final HorizontalScrollView _scroll;
  final CandidatesListView _strip;
  final ImageView _panel_button;
  /** Distance after which a touch is considered to be dragging the view. */
  final float _drag_distance;
  /** Where the current touch started. */
  float _touch_x = 0;
  float _touch_y = 0;
  /** See [set_panel]. */
  PinyinCandidatesPanel _panel;
  List<PinyinDecoder.Candidate> _candidates = Collections.emptyList();

  public PinyinCandidatesView(Context context, AttributeSet attrs)
  {
    super(context, attrs);
    TypedArray s = context.getTheme().obtainStyledAttributes(attrs,
        R.styleable.keyboard, 0, 0);
    int reading_color = s.getColor(R.styleable.keyboard_colorSubLabel, 0);
    s.recycle();
    _drag_distance = ViewConfiguration.get(context).getScaledTouchSlop() * 2;
    _reading = new TextView(context);
    _reading.setTextColor(reading_color);
    _reading.setSingleLine(true);
    _reading.setIncludeFontPadding(false);
    _reading.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
    int gap = (int)getResources().getDimension(R.dimen.candidates_gap);
    _reading.setPadding(gap, 0, gap, 0);
    _strip = new CandidatesListView(context, attrs, false);
    _scroll = new HorizontalScrollView(context);
    _scroll.setHorizontalScrollBarEnabled(false);
    _scroll.setFillViewport(true);
    _scroll.addView(_strip, new ViewGroup.LayoutParams(
          ViewGroup.LayoutParams.WRAP_CONTENT,
          ViewGroup.LayoutParams.MATCH_PARENT));
    LinearLayout column = new LinearLayout(context);
    column.setOrientation(VERTICAL);
    column.addView(_reading, new LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT, 0, READING_HEIGHT));
    column.addView(_scroll, new LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT, 0, 1 - READING_HEIGHT));
    addView(column, new LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT,
          1));
    _panel_button = new ImageView(context);
    _panel_button.setImageResource(R.drawable.ic_open_candidates);
    _panel_button.setScaleType(ImageView.ScaleType.CENTER);
    _panel_button.setContentDescription(
        context.getString(R.string.pinyin_more_candidates));
    _panel_button.setOnClickListener(_v -> set_panel_open(!_panel.is_open()));
    addView(_panel_button, new LayoutParams(0,
          ViewGroup.LayoutParams.MATCH_PARENT));
  }

  public void set_callback(Callback c)
  {
    _strip._callback = c;
    _panel._list._callback = c;
  }

  /** Must be called before any other method. */
  public void set_panel(PinyinCandidatesPanel p)
  {
    _panel = p;
  }

  /** Set the height of the view. It is as high as [CandidatesView]. */
  public void refresh_config(Config config)
  {
    float height = config.keyboard_rows_height_pixels
      * (1 - config.key_vertical_margin_ratio);
    ViewGroup.LayoutParams p = getLayoutParams();
    p.height = (int)height;
    setLayoutParams(p);
    p = _panel_button.getLayoutParams();
    p.width = (int)height;
    _panel_button.setLayoutParams(p);
    _reading.setTextSize(TypedValue.COMPLEX_UNIT_PX,
        height * READING_TEXT_SIZE);
    int row_height = (int)(height * PANEL_ROW_HEIGHT);
    _strip.set_sizes(height * CANDIDATE_TEXT_SIZE, row_height);
    _panel._list.set_sizes(height * CANDIDATE_TEXT_SIZE, row_height);
  }

  public void set_candidates(String reading,
      List<PinyinDecoder.Candidate> candidates)
  {
    _reading.setText(reading);
    _candidates = candidates;
    _strip.set_candidates(candidates, 0);
    scroll_to_start();
    _panel_button.setVisibility(
        count_visible() < candidates.size() ? View.VISIBLE : View.INVISIBLE);
    set_panel_open(_panel.is_open());
  }

  /** The panel stays closed if every candidate is visible without it. */
  public void set_panel_open(boolean open)
  {
    if (open && count_visible() < _candidates.size())
    {
      // The panel starts where this view ends
      scroll_to_start();
      _panel.set_candidates(_candidates, count_visible());
      _panel.open();
    }
    else
    {
      open = false;
      _panel.close();
    }
    _panel_button.setRotation(open ? 180 : 0);
  }

  /** Number of candidates that are visible without scrolling. */
  int count_visible()
  {
    return _strip.count_visible(_scroll.getWidth());
  }

  void scroll_to_start()
  {
    if (_scroll.getScrollX() == 0)
      return;
    _scroll.scrollTo(0, 0);
    _scroll.fling(0); // Stop scrolling
  }

  /** Dragging starts on the views that are inside of this one. */
  @Override
  public boolean onInterceptTouchEvent(MotionEvent e)
  {
    return handle_drag(e);
  }

  @Override
  public boolean onTouchEvent(MotionEvent e)
  {
    handle_drag(e);
    return true;
  }

  /** Open or close the panel when the view is dragged vertically. Returns
      whether that's the case. */
  boolean handle_drag(MotionEvent e)
  {
    if (e.getActionMasked() == MotionEvent.ACTION_DOWN)
    {
      _touch_x = e.getX();
      _touch_y = e.getY();
    }
    float dx = e.getX() - _touch_x;
    float dy = e.getY() - _touch_y;
    if (e.getActionMasked() != MotionEvent.ACTION_MOVE
        || Math.abs(dy) < _drag_distance || Math.abs(dy) < Math.abs(dx))
      return false;
    boolean open = dy < 0;
    if (open != _panel.is_open())
      set_panel_open(open);
    return true;
  }

  /** Like the keyboard, this can be next to the system bars. */
  @Override
  public WindowInsets onApplyWindowInsets(WindowInsets wi)
  {
    if (VERSION.SDK_INT >= 35)
    {
      Insets insets = wi.getInsets(WindowInsets.Type.systemBars()
          | WindowInsets.Type.displayCutout());
      setPadding(insets.left, 0, insets.right, 0);
    }
    return wi;
  }

  public static interface Callback
  {
    public void pinyin_candidate_selected(PinyinDecoder.Candidate c);
  }
}
