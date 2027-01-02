package juloo.keyboard2.pinyin;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Insets;
import android.os.Build.VERSION;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.LocaleSpan;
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
import java.util.Locale;
import juloo.keyboard2.Config;
import juloo.keyboard2.R;
import juloo.keyboard2.VibratorCompat;

/** Show the Pinyin being typed and a scrollable list of candidates. This takes
    the place of [CandidatesView] when typing Pinyin.
    The button on the right opens [PinyinCandidatesPanel], which shows all of the
    candidates in place of this view. It can also be opened by dragging this view
    up.
    When a candidate is held, moving the finger up enters its Pinyin and moving it
    down enters its translation.
    If translations are enabled, they are shown under the first candidates and
    [JapaneseCardView] takes the place of the candidates after something is
    entered. */
public final class PinyinCandidatesView extends LinearLayout
  implements CandidatesListView.Listener, JapaneseCardView.Listener
{
  /** Size of elements relative to the height of the view. */
  static final float READING_HEIGHT = 0.3f;
  static final float READING_TEXT_SIZE = 0.24f;
  /** Used when there's nothing else in this view. */
  static final float LARGE_READING_TEXT_SIZE = 0.34f;
  static final float CANDIDATE_TEXT_SIZE = 0.42f;
  /** Used when there are translations under the candidates. */
  static final float TRANSLATED_TEXT_SIZE = 0.37f;
  static final float TRANSLATION_TEXT_SIZE = 0.2f;
  static final float CARD_TEXT_SIZE = 0.36f;
  static final float PANEL_ROW_HEIGHT = 0.9f;

  final TextView _reading;
  final int _reading_color;
  final HorizontalScrollView _scroll;
  final CandidatesListView _strip;
  /** Contains [_reading] and [_strip]. */
  final LinearLayout _column;
  final ImageView _panel_button;
  final JapaneseCardView _card;
  /** Distance after which a touch is considered to be dragging the view. */
  final float _drag_distance;
  /** Where the current touch started. */
  float _touch_x = 0;
  float _touch_y = 0;
  /** See [set_panel]. */
  PinyinCandidatesPanel _panel;
  Callback _callback = null;
  Config _config = null;
  /** Height of the view. */
  float _height = 0;
  /** What [_reading] shows when no candidate is held. */
  String _typed = "";
  List<PinyinDecoder.Candidate> _candidates = Collections.emptyList();
  /** [null] if translations are not shown. */
  JapaneseTranslator _translator = null;

  public PinyinCandidatesView(Context context, AttributeSet attrs)
  {
    super(context, attrs);
    TypedArray s = context.getTheme().obtainStyledAttributes(attrs,
        R.styleable.keyboard, 0, 0);
    _reading_color = s.getColor(R.styleable.keyboard_colorSubLabel, 0);
    s.recycle();
    _drag_distance = ViewConfiguration.get(context).getScaledTouchSlop() * 2;
    _reading = new TextView(context);
    _reading.setTextColor(_reading_color);
    _reading.setSingleLine(true);
    _reading.setIncludeFontPadding(false);
    _reading.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
    int gap = (int)getResources().getDimension(R.dimen.candidates_gap);
    _reading.setPadding(gap, 0, gap, 0);
    _strip = new CandidatesListView(context, attrs, false);
    _strip._listener = this;
    _scroll = new HorizontalScrollView(context);
    _scroll.setHorizontalScrollBarEnabled(false);
    _scroll.setFillViewport(true);
    _scroll.addView(_strip, new ViewGroup.LayoutParams(
          ViewGroup.LayoutParams.WRAP_CONTENT,
          ViewGroup.LayoutParams.MATCH_PARENT));
    _column = new LinearLayout(context);
    _column.setOrientation(VERTICAL);
    _column.addView(_reading, new LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT, 0, READING_HEIGHT));
    _column.addView(_scroll, new LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT, 0, 1 - READING_HEIGHT));
    addView(_column, new LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT,
          1));
    _panel_button = new ImageView(context);
    _panel_button.setImageResource(R.drawable.ic_open_candidates);
    _panel_button.setScaleType(ImageView.ScaleType.CENTER);
    _panel_button.setContentDescription(
        context.getString(R.string.pinyin_more_candidates));
    _panel_button.setOnClickListener(_v -> set_panel_open(!_panel.is_open()));
    addView(_panel_button, new LayoutParams(0,
          ViewGroup.LayoutParams.MATCH_PARENT));
    _card = new JapaneseCardView(context, attrs);
    _card._listener = this;
    _card.setVisibility(View.GONE);
    addView(_card, new LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT,
          1));
  }

  public void set_callback(Callback c)
  {
    _callback = c;
  }

  /** Must be called before any other method. */
  public void set_panel(PinyinCandidatesPanel p)
  {
    _panel = p;
    _panel._list._listener = this;
  }

  /** Set the height of the view. It is as high as [CandidatesView].
      [translator] is [null] if translations are not shown. */
  public void refresh_config(Config config, JapaneseTranslator translator)
  {
    _config = config;
    _translator = translator;
    _strip.set_can_hold(config.pinyin_swipe);
    _panel._list.set_can_hold(config.pinyin_swipe);
    float height = config.keyboard_rows_height_pixels
      * (1 - config.key_vertical_margin_ratio);
    _height = height;
    ViewGroup.LayoutParams p = getLayoutParams();
    p.height = (int)height;
    setLayoutParams(p);
    p = _panel_button.getLayoutParams();
    p.width = (int)height;
    _panel_button.setLayoutParams(p);
    refresh_reading_size();
    int row_height = (int)(height * PANEL_ROW_HEIGHT);
    _strip.set_sizes(height * (translator == null ? CANDIDATE_TEXT_SIZE
          : TRANSLATED_TEXT_SIZE), row_height);
    _strip.set_translator(translator, height * TRANSLATION_TEXT_SIZE);
    _card.set_sizes(height * CARD_TEXT_SIZE, height * TRANSLATION_TEXT_SIZE);
    _panel._list.set_sizes(height * CANDIDATE_TEXT_SIZE, row_height);
    _panel._list.set_translator(translator, height * TRANSLATION_TEXT_SIZE);
  }

  void refresh_reading_size()
  {
    _reading.setTextSize(TypedValue.COMPLEX_UNIT_PX, _height
        * (_panel.is_open() ? LARGE_READING_TEXT_SIZE : READING_TEXT_SIZE));
  }

  /** [entered] is what was just entered or [null], see
      [PinyinComposer.entered()]. */
  public void set_candidates(String reading,
      List<PinyinDecoder.Candidate> candidates,
      PinyinDecoder.Candidate entered)
  {
    _typed = reading;
    show_typed();
    _candidates = candidates;
    _strip.set_candidates(candidates);
    scroll_to_start();
    List<JapaneseTranslator.Part> translation =
      (_translator == null || entered == null) ?
      Collections.<JapaneseTranslator.Part>emptyList()
      : _translator.translate(entered);
    boolean show_card = translation.size() > 0;
    _card.set_words(translation);
    _card.setVisibility(show_card ? View.VISIBLE : View.GONE);
    _column.setVisibility(show_card ? View.GONE : View.VISIBLE);
    _panel_button.setVisibility(show_card ? View.GONE
        : count_visible() < candidates.size() ? View.VISIBLE : View.INVISIBLE);
    set_panel_open(_panel.is_open());
  }

  void show_typed()
  {
    _reading.setText(_typed);
    _reading.setTextColor(_reading_color);
  }

  /** The translation of an entire candidate or [null]. */
  JapaneseTranslator.Part translation(PinyinDecoder.Candidate c)
  {
    return (_translator == null) ? null : _translator.translate_whole(c);
  }

  /** What is entered when a candidate is selected. [null] if there's nothing to
      enter. */
  String text(PinyinDecoder.Candidate c, PinyinComposer.Form form)
  {
    if (form == PinyinComposer.Form.PINYIN)
      return c.pinyin();
    if (form == PinyinComposer.Form.CHINESE)
      return c.text;
    // The usual writing, even if the reading is shown under the candidate
    JapaneseTranslator.Part p = translation(c);
    return (p == null) ? null : p.word.writing;
  }

  @Override
  public void candidate_selected(PinyinDecoder.Candidate c,
      PinyinComposer.Form form)
  {
    String text = text(c, form);
    if (text != null && _callback != null)
      _callback.pinyin_candidate_selected(c, form, text);
  }

  @Override
  public void translation_selected(JapaneseTranslator.Part p)
  {
    if (_callback != null)
      _callback.pinyin_translation_selected(p.word.writing);
  }

  /** Show what each direction enters, then only what was chosen. This is above
      the candidates because the finger hides what is under them. The Pinyin comes
      last because it is already known and might not fit. */
  @Override
  public void candidate_held(PinyinDecoder.Candidate c,
      PinyinComposer.Form form)
  {
    String pinyin = c.pinyin();
    JapaneseTranslator.Part japanese = translation(c);
    boolean up = form == PinyinComposer.Form.PINYIN && pinyin != null;
    boolean down = form == PinyinComposer.Form.JAPANESE && japanese != null;
    SpannableStringBuilder b = new SpannableStringBuilder();
    if (japanese != null && !up)
      b.append("↓ ").append(japanese.mark + japanese.word.writing,
          new LocaleSpan(Locale.JAPANESE), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        .append("   ");
    if (pinyin != null && !down)
      b.append("↑ ").append(pinyin);
    _reading.setText(b);
    _reading.setTextColor(up || down ? _strip._first_label_color
        : _reading_color);
    if (up || down || form == PinyinComposer.Form.CHINESE)
      VibratorCompat.vibrate(this, _config, VibratorCompat.Mode.TAP);
  }

  @Override
  public void candidate_released() { show_typed(); }

  /** Move the candidates into the panel, where all of them are shown starting
      from the first one. The panel stays closed if every candidate is visible
      without it. */
  public void set_panel_open(boolean open)
  {
    open = open && count_visible() < _candidates.size();
    if (open)
    {
      scroll_to_start(); // For when the panel is closed
      _panel.set_candidates(_candidates);
      _panel.open();
    }
    else
      _panel.close();
    _scroll.setVisibility(open ? View.GONE : View.VISIBLE);
    refresh_reading_size();
    _panel_button.setRotation(open ? 180 : 0);
  }

  /** Number of candidates that are visible without scrolling and without the
      panel. */
  int count_visible()
  {
    return _strip.count_visible(_column.getWidth());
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
    /** [text] is what to enter in place of the letters that [c] replaces and
        [form] is what it is. */
    public void pinyin_candidate_selected(PinyinDecoder.Candidate c,
        PinyinComposer.Form form, String text);
    /** [text] is the translation of what was just entered. */
    public void pinyin_translation_selected(String text);
  }
}
