package juloo.keyboard2;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build.VERSION;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/** A menu in front of the keyboard: the layouts chosen in the settings, emojis,
    the clipboard, the other input methods and the settings.
    It is opened by holding the key that switches between the last two layouts.
    The finger can then slide to an entry, or be lifted to tap one. */
public final class KeyboardMenuView extends FrameLayout
  implements View.OnTouchListener
{
  static final int OPENING_DURATION = 100;
  /** Sizes in dp. */
  static final int MAX_WIDTH = 320;
  /** When the keyboard is not high enough: the width and the part that is taken by
      the icons. */
  static final int WIDE_WIDTH = 480;
  static final int WIDE_KEYS_WIDTH = 240;
  static final int MARGIN = 8;
  static final int PADDING = 6;
  static final int ENTRY_HEIGHT = 46;
  static final int ENTRY_PADDING = 14;
  static final int ENTRY_RADIUS = 8;
  static final int ENTRY_TEXT_SIZE = 16;
  static final int ICON_SIZE = 24;
  static final int CAPTION_TEXT_SIZE = 12;
  /** Drawn over the keyboard behind the menu. */
  static final int SCRIM_COLOR = 0x66000000;
  /** Opacity of the lines and of the entry that is being pressed, out of 255. */
  static final int LINE_ALPHA = 32;
  static final int PRESSED_ALPHA = 48;

  final int _label_color;
  final int _keyboard_color;
  final int _key_color;
  final LinearLayout _card;
  /** The list of layouts, which can be scrolled. */
  final ScrollView _scroll;
  final LinearLayout _layouts;
  final View _separator;
  /** The other entries. */
  final LinearLayout _keys;
  /** Distance after which the finger that opened the menu chooses an entry. */
  final float _slide_distance;
  Callback _callback = null;
  /** What can be chosen. */
  final List<View> _entries = new ArrayList<View>();
  /** Where the finger that opened the menu was. [NaN] if it is not known yet. */
  float _slide_x = Float.NaN;
  float _slide_y = Float.NaN;
  boolean _is_sliding = false;

  public KeyboardMenuView(Context context, AttributeSet attrs)
  {
    super(context, attrs);
    TypedArray s = context.getTheme().obtainStyledAttributes(attrs,
        R.styleable.keyboard, 0, 0);
    _label_color = s.getColor(R.styleable.keyboard_colorLabel, 0);
    _keyboard_color = s.getColor(R.styleable.keyboard_colorKeyboard, 0);
    _key_color = s.getColor(R.styleable.keyboard_colorKey, 0);
    s.recycle();
    _slide_distance = ViewConfiguration.get(context).getScaledTouchSlop() * 2;
    setBackgroundColor(SCRIM_COLOR);
    setOnClickListener(_v -> close());
    _card = new LinearLayout(context);
    _card.setOrientation(LinearLayout.VERTICAL);
    _card.setPadding(dp(PADDING), dp(PADDING), dp(PADDING), dp(PADDING));
    _card.setClickable(true); // Don't close when tapping between the entries
    GradientDrawable background = round_rect(_keyboard_color | 0xFF000000,
        getResources().getDimension(R.dimen.keyboard_corner_radius));
    background.setStroke(dp(1), with_alpha(_label_color, LINE_ALPHA));
    _card.setBackground(background);
    _layouts = new LinearLayout(context);
    _layouts.setOrientation(LinearLayout.VERTICAL);
    _scroll = new ScrollView(context);
    _scroll.addView(_layouts);
    _separator = new View(context);
    _separator.setBackgroundColor(with_alpha(_label_color, LINE_ALPHA));
    _keys = new LinearLayout(context);
    _keys.setBaselineAligned(false);
    _card.addView(_scroll);
    _card.addView(_separator);
    _card.addView(_keys);
    addView(_card, new LayoutParams(0, 0));
  }

  public void set_callback(Callback c)
  {
    _callback = c;
  }

  public boolean is_open() { return getVisibility() == View.VISIBLE; }

  /** Show the menu above [key], which is relative to the parent of this view. It
      is [null] if there's no such key. */
  public void open(List<Layout> layouts, Rect key)
  {
    if (is_open())
      return;
    _slide_x = Float.NaN;
    _slide_y = Float.NaN;
    _is_sliding = false;
    refresh_entries(layouts);
    place_card(key);
    setVisibility(View.VISIBLE);
    setAlpha(0);
    animate().alpha(1).setDuration(OPENING_DURATION);
  }

  public void close()
  {
    if (!is_open())
      return;
    animate().cancel();
    setVisibility(View.GONE);
    slide_to(null);
  }

  void refresh_entries(List<Layout> layouts)
  {
    _entries.clear();
    _layouts.removeAllViews();
    _keys.removeAllViews();
    _scroll.scrollTo(0, 0);
    for (Layout l : layouts)
      _layouts.addView(layout_entry(l), new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(ENTRY_HEIGHT)));
    int visibility = (layouts.size() > 0) ? View.VISIBLE : View.GONE;
    _scroll.setVisibility(visibility);
    _separator.setVisibility(visibility);
    add_key_entry("switch_emoji", R.string.menu_emoji);
    add_key_entry("switch_clipboard", R.string.pref_category_clipboard);
    add_key_entry("change_method", R.string.menu_other_keyboards);
    add_key_entry("config", R.string.menu_settings);
  }

  /** The name of a layout. The one that is being used has a check mark. */
  View layout_entry(final Layout l)
  {
    LinearLayout entry = new LinearLayout(getContext());
    entry.setGravity(Gravity.CENTER_VERTICAL);
    entry.setPadding(dp(ENTRY_PADDING), 0, dp(ENTRY_PADDING), 0);
    TextView name = text_view(l.name, ENTRY_TEXT_SIZE, _label_color);
    name.setSingleLine(true);
    name.setEllipsize(TextUtils.TruncateAt.END);
    entry.addView(name, new LinearLayout.LayoutParams(0,
          ViewGroup.LayoutParams.WRAP_CONTENT, 1));
    if (l.is_current)
      entry.addView(text_view("✓", ENTRY_TEXT_SIZE, _label_color));
    entry.setSelected(l.is_current);
    setup_entry(entry, l.is_current ? _key_color : Color.TRANSPARENT, () -> {
      if (!l.is_current)
        _callback.menu_layout_selected(l.index);
    });
    return entry;
  }

  /** An entry that does the same as a key: its symbol and what it does. */
  void add_key_entry(String key_name, int caption)
  {
    final KeyValue key = KeyValue.getKeyByName(key_name);
    LinearLayout entry = new LinearLayout(getContext());
    entry.setOrientation(LinearLayout.VERTICAL);
    entry.setPadding(0, dp(PADDING), 0, dp(PADDING));
    TextView icon = text_view(key.getString(), ICON_SIZE, _label_color);
    icon.setTypeface(Theme.getKeyFont(getContext()));
    icon.setGravity(Gravity.CENTER);
    icon.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    entry.addView(icon, new LinearLayout.LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT, dp(ICON_SIZE * 4 / 3)));
    TextView text = text_view(getContext().getString(caption),
        CAPTION_TEXT_SIZE, _label_color);
    text.setGravity(Gravity.CENTER_HORIZONTAL);
    entry.addView(text, new LinearLayout.LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT,
          ViewGroup.LayoutParams.WRAP_CONTENT));
    setup_entry(entry, Color.TRANSPARENT,
        () -> _callback.menu_key_selected(key));
    _keys.addView(entry, new LinearLayout.LayoutParams(0,
          ViewGroup.LayoutParams.MATCH_PARENT, 1));
  }

  void setup_entry(View entry, int color, final Runnable action)
  {
    StateListDrawable background = new StateListDrawable();
    background.addState(new int[]{ android.R.attr.state_pressed },
        round_rect(with_alpha(_label_color, PRESSED_ALPHA), dp(ENTRY_RADIUS)));
    background.addState(new int[0], round_rect(color, dp(ENTRY_RADIUS)));
    entry.setBackground(background);
    entry.setOnClickListener(_v -> {
      close();
      action.run();
    });
    _entries.add(entry);
  }

  TextView text_view(String text, int size, int color)
  {
    TextView v = new TextView(getContext());
    v.setText(text);
    v.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size);
    v.setTextColor(color);
    return v;
  }

  /** The layouts are above the other entries or, if [wide], next to them. The
      list of layouts shrinks when there's not enough space. */
  void arrange_card(boolean wide)
  {
    final int match = ViewGroup.LayoutParams.MATCH_PARENT;
    final int wrap = ViewGroup.LayoutParams.WRAP_CONTENT;
    _card.setOrientation(wide ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
    LinearLayout.LayoutParams p =
      new LinearLayout.LayoutParams(wide ? 0 : match, wrap, 1);
    p.gravity = Gravity.CENTER_VERTICAL;
    _scroll.setLayoutParams(p);
    p = wide ? new LinearLayout.LayoutParams(dp(1), match)
      : new LinearLayout.LayoutParams(match, dp(1));
    p.setMargins(dp(PADDING), dp(PADDING), dp(PADDING), dp(PADDING));
    _separator.setLayoutParams(p);
    p = new LinearLayout.LayoutParams(wide ? dp(WIDE_KEYS_WIDTH) : match, wrap);
    p.gravity = Gravity.CENTER_VERTICAL;
    _keys.setLayoutParams(p);
  }

  /** The height that the card needs. */
  int measure_card(int width)
  {
    _card.measure(
        MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
    return _card.getMeasuredHeight();
  }

  /** Place the menu right above the key. It covers the key if there's not enough
      space. */
  void place_card(Rect key)
  {
    View parent = (View)getParent();
    int margin = dp(MARGIN);
    int parent_width = parent.getWidth() - getPaddingLeft() - getPaddingRight();
    int parent_height = parent.getHeight();
    LayoutParams p = (LayoutParams)_card.getLayoutParams();
    int max_height = parent_height - margin * 2;
    p.width = Math.min(parent_width - margin * 2, dp(MAX_WIDTH));
    arrange_card(false);
    p.height = measure_card(p.width);
    if (p.height > max_height && parent_width - margin * 2 >= dp(WIDE_WIDTH))
    {
      p.width = dp(WIDE_WIDTH);
      arrange_card(true);
      p.height = measure_card(p.width);
    }
    p.height = Math.min(p.height, max_height);
    int center = (key == null) ? 0 : key.centerX() - getPaddingLeft();
    int bottom = (key == null) ? parent_height - margin : key.top;
    p.leftMargin = Math.max(margin,
        Math.min(center - p.width / 2, parent_width - margin - p.width));
    p.topMargin = Math.max(margin, bottom - p.height);
    p.gravity = Gravity.TOP | Gravity.LEFT;
    _card.setLayoutParams(p);
  }

  /** Follow the finger that opened the menu. The entry on which it is lifted is
      chosen. If it doesn't move, the menu stays open. Coordinates are relative to
      this view. */
  @Override
  public boolean onTouch(View _v, MotionEvent e)
  {
    if (!is_open() || e.getPointerCount() > 1)
      return false;
    float x = e.getX();
    float y = e.getY();
    if (Float.isNaN(_slide_x))
    {
      _slide_x = x;
      _slide_y = y;
    }
    if (Math.max(Math.abs(x - _slide_x), Math.abs(y - _slide_y))
        > _slide_distance)
      _is_sliding = true;
    View entry = _is_sliding ? entry_at((int)x, (int)y) : null;
    switch (e.getActionMasked())
    {
      case MotionEvent.ACTION_MOVE:
        slide_to(entry);
        break;
      case MotionEvent.ACTION_UP:
        slide_to(null);
        if (entry != null)
          entry.performClick();
        break;
      default:
        slide_to(null);
        break;
    }
    return true;
  }

  /** Highlight an entry. [null] for none. */
  void slide_to(View entry)
  {
    for (View e : _entries)
      e.setPressed(e == entry);
  }

  /** The entry at a position. [null] if there's none. */
  View entry_at(int x, int y)
  {
    Rect r = new Rect();
    for (View e : _entries)
    {
      r.set(0, 0, e.getWidth(), e.getHeight());
      offsetDescendantRectToMyCoords(e, r);
      if (r.contains(x, y))
        return e;
    }
    return null;
  }

  @Override
  protected void onMeasure(int width_spec, int height_spec)
  {
    // The parent asks for the preferred size first. It must stay as high as the
    // keyboard.
    if (MeasureSpec.getMode(height_spec) != MeasureSpec.EXACTLY)
      height_spec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.EXACTLY);
    super.onMeasure(width_spec, height_spec);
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

  int dp(int v)
  {
    return Math.round(v * getResources().getDisplayMetrics().density);
  }

  static int with_alpha(int color, int alpha)
  {
    return (color & 0xFFFFFF) | (alpha << 24);
  }

  static GradientDrawable round_rect(int color, float radius)
  {
    GradientDrawable d = new GradientDrawable();
    d.setColor(color);
    d.setCornerRadius(radius);
    return d;
  }

  public static interface Callback
  {
    /** A layout that is not the current one was chosen. */
    public void menu_layout_selected(int index);
    public void menu_key_selected(KeyValue key);
  }

  /** A layout that can be chosen in the menu. */
  public static final class Layout
  {
    /** Passed to [Callback.menu_layout_selected()]. */
    public final int index;
    public final String name;
    public final boolean is_current;

    public Layout(int i, String n, boolean c)
    {
      index = i;
      name = n;
      is_current = c;
    }
  }
}
