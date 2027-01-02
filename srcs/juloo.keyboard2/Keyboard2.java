package juloo.keyboard2;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.inputmethodservice.InputMethodService;
import android.os.Build.VERSION;
import android.os.Handler;
import android.os.IBinder;
import android.text.InputType;
import android.util.Log;
import android.util.LogPrinter;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodSubtype;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import juloo.cdict.Cdict;
import juloo.keyboard2.dict.Dictionaries;
import juloo.keyboard2.dict.DictionariesActivity;
import juloo.keyboard2.dict.DictionarySwitcher;
import juloo.keyboard2.pinyin.EnglishDictionary;
import juloo.keyboard2.pinyin.EnglishWords;
import juloo.keyboard2.pinyin.JapaneseDictionary;
import juloo.keyboard2.pinyin.JapaneseTranslator;
import juloo.keyboard2.pinyin.LearnedEnglish;
import juloo.keyboard2.pinyin.LearnedWords;
import juloo.keyboard2.pinyin.LearnedWordsStorage;
import juloo.keyboard2.pinyin.PinyinCandidatesPanel;
import juloo.keyboard2.pinyin.PinyinCandidatesView;
import juloo.keyboard2.pinyin.PinyinComposer;
import juloo.keyboard2.pinyin.PinyinDictionary;
import juloo.keyboard2.pinyin.PinyinReadingsView;
import juloo.keyboard2.prefs.LayoutsPreference;
import juloo.keyboard2.suggestions.CandidatesView;
import juloo.keyboard2.suggestions.Suggestions;

public class Keyboard2 extends InputMethodService
  implements SharedPreferences.OnSharedPreferenceChangeListener
{
  /** The view containing the keyboard and candidates view. */
  private ViewGroup _keyboard_container_view;
  private Keyboard2View _keyboard_layout_view;
  private CandidatesView _candidates_view;
  /** Shown instead of [_candidates_view] when typing Pinyin. */
  private PinyinCandidatesView _pinyin_candidates_view;
  private PinyinReadingsView _pinyin_readings_view;
  private KeyboardMenuView _menu;
  private final PinyinComposer _pinyin = new PinyinComposer();
  private boolean _pinyin_dictionary_requested = false;
  private LearnedWordsStorage<LearnedWords> _learned_pinyin_words;
  /** [null] until it is loaded. Loaded only once even if the service is
      restarted. */
  private static PinyinDictionary _pinyin_dictionary = null;
  /** Shows translations while typing Pinyin. [null] until it is loaded or if
      this is disabled in the settings. */
  private static JapaneseTranslator _japanese = null;
  private boolean _japanese_requested = false;
  /** English words that are proposed while typing Pinyin. [null] until they are
      loaded or if this is disabled in the settings. */
  private static EnglishDictionary _english_dictionary = null;
  private boolean _english_requested = false;
  private LearnedWordsStorage<LearnedEnglish> _learned_english_words;
  private EnglishWords _english = null;
  private Suggestions _suggestions;
  private KeyEventHandler _keyeventhandler;
  /** If not 'null', the layout to use instead of [_config.current_layout]. */
  private KeyboardData _currentSpecialLayout;
  /** Layout associated with the currently selected locale. Not 'null'. */
  private KeyboardData _localeTextLayout;
  /** Installed and current locales. */
  private Dictionaries _dictionaries;
  private ViewGroup _emojiPane = null;
  private ViewGroup _clipboard_pane = null;
  private Handler _handler;

  private Config _config;

  private FoldStateTracker _foldStateTracker;

  /** Layout currently visible before it has been modified. */
  KeyboardData current_layout_unmodified()
  {
    if (_currentSpecialLayout != null)
      return _currentSpecialLayout;
    return current_text_layout();
  }

  /** The layout used for typing text, regardless of the special layout that
      might be visible. */
  KeyboardData current_text_layout()
  {
    int layout_i = _config.get_current_layout();
    if (layout_i >= _config.layouts.size())
      layout_i = 0;
    KeyboardData layout = (layout_i < _config.layouts.size()) ?
      text_layout(layout_i) : _localeTextLayout;
    return can_type_with(layout) ? layout : latin_text_layout();
  }

  /** The layout at an index of [_config.layouts]. */
  KeyboardData text_layout(int i)
  {
    KeyboardData layout = _config.layouts.get(i);
    return (layout == null) ? _localeTextLayout : layout;
  }

  /** Whether a layout can be used in the current editor. Pinyin is not converted
      when typing a password. */
  boolean can_type_with(KeyboardData layout)
  {
    return _config.editor_config.should_compose || !requires_pinyin(layout);
  }

  /** Whether letters can't be typed on this layout without the Pinyin input
      method. This is the case when several letters are on the same key. */
  static boolean requires_pinyin(KeyboardData layout)
  {
    return layout.getKeys().containsKey(KeyValue.getKeyByName("pinyin_abc"));
  }

  /** The first layout on which latin letters can be typed. This is used for
      typing passwords. */
  KeyboardData latin_text_layout()
  {
    KeyValue a = KeyValue.getKeyByName("a");
    for (int i = 0; i < _config.layouts.size(); i++)
    {
      KeyboardData layout = text_layout(i);
      if (!requires_pinyin(layout) && layout.getKeys().containsKey(a))
        return layout;
    }
    return loadLayout(R.xml.latn_qwerty_us);
  }

  /** Layout currently visible. */
  KeyboardData current_layout()
  {
    if (_currentSpecialLayout != null)
      return _currentSpecialLayout;
    return LayoutModifier.modify_layout(current_layout_unmodified());
  }

  void setTextLayout(int l)
  {
    _config.set_current_layout(l);
    _currentSpecialLayout = null;
    // The active dictionary depends on the current layout.
    refresh_current_dictionary();
    refresh_candidates_view();
    _keyboard_layout_view.setKeyboard(current_layout());
  }

  void incrTextLayout(int delta)
  {
    int s = _config.layouts.size();
    setTextLayout((_config.get_current_layout() + delta + s) % s);
  }

  /** Switch to the layout that was used before the current one or, when it is not
      known, to the next one in the list. Return [false] if there's no other
      layout to type with. */
  boolean switch_to_recent_layout()
  {
    int n = _config.layouts.size();
    KeyboardData current = current_text_layout();
    for (int i = 0; i < n; i++)
    {
      int l = (i == 0) ? _config.get_previous_layout()
        : (_config.get_current_layout() + i) % n;
      if (l < 0 || l >= n || text_layout(l) == current
          || !can_type_with(text_layout(l)))
        continue;
      setTextLayout(l);
      return true;
    }
    return false;
  }

  /** Show the layouts, the other panes and the settings. */
  void open_menu()
  {
    if (_menu.is_open())
      return;
    KeyboardData current = (_currentSpecialLayout == null) ?
      current_text_layout() : null;
    List<KeyboardMenuView.Layout> layouts =
      new ArrayList<KeyboardMenuView.Layout>();
    for (int i = 0; i < _config.layouts.size(); i++)
    {
      KeyboardData l = text_layout(i);
      if (!can_type_with(l))
        continue;
      String name = (l.name == null || l.name.equals("")) ?
        getString(R.string.pref_layout_e_custom) : l.name;
      layouts.add(new KeyboardMenuView.Layout(i, name, l == current));
    }
    // From the coordinates of the keys to those of the menu
    final Rect offset = new Rect();
    _keyboard_container_view.offsetDescendantRectToMyCoords(
        _keyboard_layout_view, offset);
    Rect key = _keyboard_layout_view.key_bounds(KeyValue.SWITCH_RECENT);
    if (key == null)
      key = _keyboard_layout_view.key_bounds(KeyValue.KEYBOARD_MENU);
    if (key != null)
      key.offset(offset.left, offset.top);
    _menu.open(layouts, key);
    _keyboard_layout_view.redirect_touch((v, event) -> {
      event.offsetLocation(offset.left, offset.top);
      boolean handled = _menu.onTouch(v, event);
      event.offsetLocation(-offset.left, -offset.top);
      return handled;
    });
  }

  void setSpecialLayout(KeyboardData l)
  {
    _currentSpecialLayout = l;
    _keyboard_layout_view.setKeyboard(l);
  }

  KeyboardData loadLayout(int layout_id)
  {
    return KeyboardData.load(getResources(), layout_id);
  }

  /** Load a layout that contains a numpad. */
  KeyboardData loadNumpad(int layout_id)
  {
    return LayoutModifier.modify_numpad(KeyboardData.load(getResources(), layout_id),
        current_layout_unmodified());
  }

  KeyboardData loadNumericLayout()
  {
    return loadNumpad(_config.orientation_landscape ?
        R.xml.numeric_landscape : R.xml.numeric);
  }

  KeyboardData loadPinentry(int layout_id)
  {
    return LayoutModifier.modify_pinentry(KeyboardData.load(getResources(), layout_id),
        current_layout_unmodified());
  }

  @Override
  public void onCreate()
  {
    super.onCreate();
    SharedPreferences prefs = DirectBootAwarePreferences.get_shared_preferences(this);
    _handler = new Handler(getMainLooper());
    _foldStateTracker = new FoldStateTracker(this);
    _dictionaries = Dictionaries.instance(this);
    _learned_pinyin_words = LearnedWordsStorage.pinyin(this);
    _learned_english_words = LearnedWordsStorage.english(this);
    Config.initGlobalConfig(prefs, getResources(),
        _foldStateTracker.isUnfolded(), _dictionaries);
    _config = Config.globalConfig();
    Receiver recvr = this.new Receiver();
    _suggestions = new Suggestions(recvr, _config);
    _keyeventhandler = new KeyEventHandler(_config, recvr, _suggestions);
    KeyValue.Stateful._handler = recvr;
    _config.handler = _keyeventhandler;
    prefs.registerOnSharedPreferenceChangeListener(this);
    Logs.set_debug_logs(getResources().getBoolean(R.bool.debug_logs));
    refreshSubtypeImm();
    create_keyboard_view();
    ClipboardHistoryService.on_startup(this, _keyeventhandler);
    _foldStateTracker.setChangedCallback(() -> { refresh_config(); });
  }

  @Override
  public void onDestroy() {
    super.onDestroy();

    _foldStateTracker.close();
  }

  private void create_keyboard_view()
  {
    _keyboard_container_view = (ViewGroup)inflate_view(R.layout.keyboard);
    _keyboard_layout_view = (Keyboard2View)_keyboard_container_view.findViewById(R.id.keyboard_view);
    _candidates_view = (CandidatesView)_keyboard_container_view.findViewById(R.id.candidates_view);
    _pinyin_candidates_view = (PinyinCandidatesView)_keyboard_container_view.findViewById(R.id.pinyin_candidates_view);
    _pinyin_candidates_view.set_panel((PinyinCandidatesPanel)_keyboard_container_view.findViewById(R.id.pinyin_candidates_panel));
    _pinyin_candidates_view.set_callback(_keyeventhandler);
    _pinyin_readings_view = (PinyinReadingsView)_keyboard_container_view.findViewById(R.id.pinyin_readings_view);
    _pinyin_readings_view.set_callback(_keyeventhandler);
    _keyboard_layout_view.set_readings_view(_pinyin_readings_view);
    _menu = (KeyboardMenuView)_keyboard_container_view.findViewById(R.id.keyboard_menu);
    _menu.set_callback(this.new Menu_callback());
  }

  InputMethodManager get_imm()
  {
    return (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
  }

  private void refreshSubtypeImm()
  {
    _config.shouldOfferVoiceTyping = true;
    KeyboardData default_layout = null;
    _config.device_locales = DeviceLocales.load(this);
    if (_config.device_locales.default_ != null)
    {
      String layout_name = _config.device_locales.default_.default_layout;
      if (layout_name != null)
        default_layout = LayoutsPreference.layout_of_string(getResources(), layout_name);
    }
    _config.extra_keys_subtype = _config.device_locales.extra_keys();
    if (default_layout == null)
      default_layout = loadLayout(R.xml.latn_qwerty_us);
    _localeTextLayout = default_layout;
  }

  private void refresh_current_dictionary()
  {
    _config.should_show_dictionary_switch =
      (_config.device_locales.installed.size() > 0);
    String dict_name = _dictionaries.get_selected(_config);
    if (dict_name == null)
      dict_name = (_config.device_locales.default_ != null) ?
        _config.device_locales.default_.dictionary : null;
    // Some languages have no dictionary, for example Chinese. Don't make the
    // user choose if there's no choice.
    if (dict_name == null && _dictionaries.get_installed().size() == 1)
      dict_name = _dictionaries.get_installed().iterator().next();
    _dictionaries.set_current_dictionary(_config, dict_name);
  }

  /** Remember and apply the dictionary chosen by the user for the current
      context. */
  private void select_dictionary(String dict_name)
  {
    _dictionaries.set_selected(_config, dict_name);
    refresh_current_dictionary();
    refresh_candidates_view();
  }

  private void refresh_candidates_view()
  {
    boolean pinyin = refresh_pinyin();
    boolean should_show =
      !pinyin
      && _config.suggestions
      && _config.editor_config.should_show_candidates_view
      && !_config.split_layout;
    if (should_show)
    {
      _candidates_view.refresh_config(_config);
      _keyeventhandler.dictionary_changed();
    }
    _candidates_view.setVisibility(should_show ? View.VISIBLE : View.GONE);
  }

  /** Enable the Pinyin input method if the current layout is a Pinyin layout.
      Return whether it is enabled. */
  private boolean refresh_pinyin()
  {
    boolean enabled = "pinyin".equals(current_text_layout().script)
      && _config.editor_config.should_compose;
    _keyeventhandler.set_pinyin(enabled ? _pinyin : null);
    refresh_english(); // Learns from every layouts
    if (enabled)
    {
      load_pinyin_dictionary();
      refresh_learned_pinyin_words();
      refresh_japanese();
      refresh_pinyin_candidates();
    }
    else
    {
      _pinyin_candidates_view.set_panel_open(false);
      if (!_config.pinyin_japanese)
        refresh_japanese(); // Not needed anymore
    }
    _pinyin_candidates_view.setVisibility(enabled ? View.VISIBLE : View.GONE);
    return enabled;
  }

  private void refresh_pinyin_candidates()
  {
    _pinyin_candidates_view.set_candidates(_pinyin.reading(),
        _pinyin.candidates(), _pinyin.entered());
    _pinyin_readings_view.set_readings(_keyeventhandler.pinyin_choices());
    // The label of some keys depend on what is being typed
    _keyboard_layout_view.set_composing(_pinyin.is_composing());
  }

  /** Called when the dictionary or the learned words are loaded. */
  private void pinyin_data_loaded()
  {
    refresh_learned_pinyin_words();
    refresh_japanese();
    _keyeventhandler.pinyin_data_loaded();
    refresh_pinyin_candidates();
  }

  /** Use the words that were already typed to sort the candidates and learn new
      ones, unless this is disabled in the settings. The dictionary must be
      loaded first. */
  private void refresh_learned_pinyin_words()
  {
    if (_config.pinyin_learning && _pinyin_dictionary != null
        && _learned_pinyin_words.words() == null)
      _learned_pinyin_words.load(new LearnedWords(_pinyin_dictionary),
          () -> { pinyin_data_loaded(); });
    _pinyin.set_learned_words(
        _config.pinyin_learning ? _learned_pinyin_words.words() : null,
        _config.editor_config.should_learn);
  }

  /** Propose English words while typing on the keys of a phone and learn those
      that are typed on any layout, unless this is disabled in the settings. */
  private void refresh_english()
  {
    boolean enabled = _config.pinyin_english && has_phone_layout();
    if (!enabled)
      _english_dictionary = null;
    else if (_english_dictionary == null)
      load_english_dictionary();
    boolean learning = enabled && _config.pinyin_learning;
    if (learning && _learned_english_words.words() == null)
      _learned_english_words.load(new LearnedEnglish(),
          () -> { english_loaded(); });
    LearnedEnglish learned = learning ? _learned_english_words.words() : null;
    if (_english_dictionary == null)
      _english = null;
    else if (_english == null
        || !_english.is_made_of(_english_dictionary, learned))
      _english = new EnglishWords(_english_dictionary, learned);
    boolean should_learn = _config.editor_config.should_learn;
    _pinyin.set_english(_english, should_learn);
    _keyeventhandler.set_english(
        (should_learn && _config.editor_config.accepts_words) ? _english : null);
  }

  /** Whether several letters are on the same key in one of the layouts. */
  private boolean has_phone_layout()
  {
    for (int i = 0; i < _config.layouts.size(); i++)
      if (requires_pinyin(text_layout(i)))
        return true;
    return false;
  }

  private void english_loaded()
  {
    refresh_english(); // Might be disabled by now
    _keyeventhandler.pinyin_data_loaded();
    refresh_pinyin_candidates();
  }

  /** Load the English words in the background. Only Chinese is proposed until
      then. */
  private void load_english_dictionary()
  {
    if (_english_requested)
      return;
    _english_requested = true;
    new Thread(() -> {
      try
      {
        final EnglishDictionary dict = new EnglishDictionary(
            Utils.read_all_bytes(getAssets().open("english.dict")));
        _handler.post(() -> {
          _english_requested = false;
          _english_dictionary = dict;
          english_loaded();
        });
      }
      catch (Exception e)
      {
        Logs.exn("Failed to load the English words", e);
      }
    }).start();
  }

  /** Show Japanese translations with the candidates if this is enabled in the
      settings. The Pinyin dictionary must be loaded first. */
  private void refresh_japanese()
  {
    if (!_config.pinyin_japanese)
      _japanese = null;
    else if (_japanese == null && _pinyin_dictionary != null)
      load_japanese_dictionary();
    _pinyin_candidates_view.refresh_config(_config, _japanese);
  }

  /** Load the translations in the background. The candidates are shown without
      them until then. */
  private void load_japanese_dictionary()
  {
    if (_japanese_requested)
      return;
    _japanese_requested = true;
    final PinyinDictionary dict = _pinyin_dictionary;
    new Thread(() -> {
      try
      {
        final JapaneseTranslator japanese = new JapaneseTranslator(
            new JapaneseDictionary(
              Utils.read_all_bytes(getAssets().open("japanese.dict"))), dict);
        _handler.post(() -> {
          _japanese_requested = false;
          _japanese = japanese;
          refresh_japanese(); // Might be disabled by now
          refresh_pinyin_candidates();
        });
      }
      catch (Exception e)
      {
        Logs.exn("Failed to load the Japanese dictionary", e);
      }
    }).start();
  }

  /** Load the Pinyin dictionary in the background the first time it is needed.
      There are no candidates until it is loaded. */
  private void load_pinyin_dictionary()
  {
    if (_pinyin_dictionary_requested)
      return;
    _pinyin_dictionary_requested = true;
    if (_pinyin_dictionary != null)
    {
      _pinyin.set_dictionary(_pinyin_dictionary);
      return;
    }
    new Thread(() -> {
      try
      {
        final PinyinDictionary dict = new PinyinDictionary(
            Utils.read_all_bytes(getAssets().open("pinyin.dict")));
        _handler.post(() -> {
          _pinyin_dictionary = dict;
          _pinyin.set_dictionary(dict);
          pinyin_data_loaded();
        });
      }
      catch (Exception e)
      {
        Logs.exn("Failed to load the Pinyin dictionary", e);
      }
    }).start();
  }

  /** Might re-create the keyboard view. [_keyboard_layout_view.setKeyboard()] and
      [setInputView()] must be called soon after. */
  private void refresh_config()
  {
    int prev_theme = _config.theme;
    _config.refresh(getResources(), _foldStateTracker.isUnfolded(), _dictionaries);
    refresh_current_dictionary();
    // Refreshing the theme config requires re-creating the views
    if (prev_theme != _config.theme)
    {
      create_keyboard_view();
      _emojiPane = null;
      _clipboard_pane = null;
      setInputView(_keyboard_container_view);
    }
    // Set keyboard background opacity
    Drawable bg = _keyboard_container_view.getBackground().mutate();
    bg.setAlpha(_config.keyboardOpacity);
    _keyboard_container_view.setBackground(bg);
    _keyboard_layout_view.reset();
    refresh_candidates_view();
  }

  private KeyboardData refresh_special_layout()
  {
    if (_config.editor_config.numeric_layout)
    {
      switch (_config.number_entry_layout)
      {
        case Pin:
          return loadPinentry(_config.orientation_landscape ?
              R.xml.pin_landscape : R.xml.pin);
        case Number:
          return loadNumericLayout();
      }
    }
    return null;
  }

  @Override
  public void onStartInputView(EditorInfo info, boolean restarting)
  {
    _config.editor_config.refresh(info, getResources());
    refresh_config();
    _menu.close();
    _currentSpecialLayout = refresh_special_layout();
    _keyboard_layout_view.setKeyboard(current_layout());
    _keyeventhandler.started();
    setInputView(_keyboard_container_view);
    Logs.debug_startup_input_view(info, _config);
  }

  @Override
  public void setExtractViewShown(boolean shown){
      super.setExtractViewShown(false);
  }

  @Override
  public void setInputView(View v)
  {
    ViewParent parent = v.getParent();
    if (parent != null && parent instanceof ViewGroup)
      ((ViewGroup)parent).removeView(v);
    super.setInputView(v);
    updateSoftInputWindowLayoutParams();
    v.requestApplyInsets();
  }

  @Override
  public void updateFullscreenMode() {
    super.updateFullscreenMode();
    updateSoftInputWindowLayoutParams();
  }

  private void updateSoftInputWindowLayoutParams() {
    final Window window = getWindow().getWindow();
    // On API >= 35, Keyboard2View behaves as edge-to-edge
    // APIs 30 to 34 have visual artifact when edge-to-edge is enabled
    if (VERSION.SDK_INT >= 35)
    {
      WindowManager.LayoutParams wattrs = window.getAttributes();
      wattrs.layoutInDisplayCutoutMode =
        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
      // Allow to draw behind system bars
      wattrs.setFitInsetsTypes(0);
      window.setDecorFitsSystemWindows(false);
    }
    updateLayoutHeightOf(window, ViewGroup.LayoutParams.MATCH_PARENT);
    final View inputArea = window.findViewById(android.R.id.inputArea);

    updateLayoutHeightOf(
            (View) inputArea.getParent(),
            isFullscreenMode()
                    ? ViewGroup.LayoutParams.MATCH_PARENT
                    : ViewGroup.LayoutParams.WRAP_CONTENT);
    updateLayoutGravityOf((View) inputArea.getParent(), Gravity.BOTTOM);

  }

  private static void updateLayoutHeightOf(final Window window, final int layoutHeight) {
    final WindowManager.LayoutParams params = window.getAttributes();
    if (params != null && params.height != layoutHeight) {
      params.height = layoutHeight;
      window.setAttributes(params);
    }
  }

  private static void updateLayoutHeightOf(final View view, final int layoutHeight) {
    final ViewGroup.LayoutParams params = view.getLayoutParams();
    if (params != null && params.height != layoutHeight) {
      params.height = layoutHeight;
      view.setLayoutParams(params);
    }
  }

  private static void updateLayoutGravityOf(final View view, final int layoutGravity) {
    final ViewGroup.LayoutParams lp = view.getLayoutParams();
    if (lp instanceof LinearLayout.LayoutParams) {
      final LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) lp;
      if (params.gravity != layoutGravity) {
        params.gravity = layoutGravity;
        view.setLayoutParams(params);
      }
    } else if (lp instanceof FrameLayout.LayoutParams) {
      final FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) lp;
      if (params.gravity != layoutGravity) {
        params.gravity = layoutGravity;
        view.setLayoutParams(params);
      }
    }
  }

  @Override
  public void onCurrentInputMethodSubtypeChanged(InputMethodSubtype subtype)
  {
    refreshSubtypeImm();
    refresh_current_dictionary();
    refresh_candidates_view();
    _keyboard_layout_view.setKeyboard(current_layout());
  }

  @Override
  public void onUpdateSelection(int oldSelStart, int oldSelEnd, int newSelStart, int newSelEnd, int candidatesStart, int candidatesEnd)
  {
    super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd);
    _keyeventhandler.selection_updated(oldSelStart, newSelStart, newSelEnd, candidatesEnd);
    if ((oldSelStart == oldSelEnd) != (newSelStart == newSelEnd))
      _keyboard_layout_view.set_selection_state(newSelStart != newSelEnd);
  }

  @Override
  public void onFinishInputView(boolean finishingInput)
  {
    super.onFinishInputView(finishingInput);
    _keyeventhandler.finish_composition();
    _keyeventhandler.word_completed();
    _pinyin.reset();
    _learned_pinyin_words.save();
    _learned_english_words.save();
    _menu.close();
    _keyboard_layout_view.reset();
  }

  @Override
  public void onSharedPreferenceChanged(SharedPreferences _prefs, String key)
  {
    // Changes together with the current layout, no need to refresh twice
    if (key != null && key.startsWith("previous_layout_"))
      return;
    refresh_config();
    _keyboard_layout_view.setKeyboard(current_layout());
  }

  @Override
  public boolean onEvaluateFullscreenMode()
  {
    /* Entirely disable fullscreen mode. */
    return false;
  }

  @Override
  public boolean onEvaluateInputViewShown()
  {
    // Since Android 16, this method returns [false] for unknown reasons.
    if (super.onEvaluateInputViewShown())
      return true;
    if (getResources().getConfiguration().hardKeyboardHidden
        == Configuration.HARDKEYBOARDHIDDEN_NO
        && _config.physical_keyboard_behavior.equals(
          ConfigPrefs.Physical_keyboard_behavior.Hide))
    {
      Logs.debug("Physical keyboard is present");
      return false;
    }
    return true;
  }

  public void launch_dictionaries_activity()
  {
    start_activity(DictionariesActivity.class);
  }

  /** Called from [onClick] attributes. */
  public void launch_dictionaries_activity(View v)
  {
    launch_dictionaries_activity();
  }

  void start_activity(Class cls)
  {
    Intent intent = new Intent(this, cls);
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    startActivity(intent);
  }

  /** Not static */
  public class Receiver implements KeyEventHandler.IReceiver,
         KeyValue.Stateful.Symbol_provider, DictionarySwitcher.Callback
  {
    public void handle_event_key(KeyValue.Event ev)
    {
      switch (ev)
      {
        case CONFIG:
          start_activity(SettingsActivity.class);
          break;

        case SWITCH_TEXT:
          _currentSpecialLayout = null;
          _keyboard_layout_view.setKeyboard(current_layout());
          break;

        case SWITCH_NUMERIC:
          setSpecialLayout(loadNumericLayout());
          break;

        case SWITCH_EMOJI:
          if (_emojiPane == null)
            _emojiPane = (ViewGroup)inflate_view(R.layout.emoji_pane);
          setInputView(_emojiPane);
          break;

        case SWITCH_CLIPBOARD:
          if (_clipboard_pane == null)
            _clipboard_pane = (ViewGroup)inflate_view(R.layout.clipboard_pane);
          setInputView(_clipboard_pane);
          break;

        case SWITCH_BACK_EMOJI:
        case SWITCH_BACK_CLIPBOARD:
          setInputView(_keyboard_container_view);
          break;

        case CHANGE_METHOD_PICKER:
          get_imm().showInputMethodPicker();
          break;

        case CHANGE_METHOD_PREV:
          if (VERSION.SDK_INT < 28)
            get_imm().switchToLastInputMethod(getConnectionToken());
          else
            switchToPreviousInputMethod();
          break;

        case CHANGE_METHOD_NEXT:
          if (VERSION.SDK_INT < 28)
            get_imm().switchToNextInputMethod(getConnectionToken(), false);
          else
            switchToNextInputMethod(false);
          break;

        case ACTION:
          InputConnection conn = getCurrentInputConnection();
          if (conn != null)
            conn.performEditorAction(_config.editor_config.actionId);
          break;

        case SWITCH_FORWARD:
          incrTextLayout(1);
          break;

        case SWITCH_BACKWARD:
          incrTextLayout(-1);
          break;

        case SWITCH_RECENT:
          // From an other pane, the last layout is the one used for typing text
          if (_currentSpecialLayout != null)
            handle_event_key(KeyValue.Event.SWITCH_TEXT);
          else if (!switch_to_recent_layout())
            open_menu();
          break;

        case KEYBOARD_MENU:
          open_menu();
          break;

        case SWITCH_GREEKMATH:
          setSpecialLayout(loadNumpad(R.xml.greekmath));
          break;

        case CAPS_LOCK:
          set_shift_state(true, true);
          break;

        case SWITCH_VOICE_TYPING:
          if (!VoiceImeSwitcher.switch_to_voice_ime(Keyboard2.this, get_imm(),
                Config.globalPrefs()))
            _config.shouldOfferVoiceTyping = false;
          break;

        case SWITCH_VOICE_TYPING_CHOOSER:
          VoiceImeSwitcher.choose_voice_ime(Keyboard2.this, get_imm(),
              Config.globalPrefs());
          break;

        case HIDE_SELF:
          Keyboard2.this.requestHideSelf(0);
          break;

        case CHANGE_DICTIONARY:
          new DictionarySwitcher(Keyboard2.this, _dictionaries, this).choose();
          break;
      }
    }

    public void set_shift_state(boolean state, boolean lock)
    {
      _keyboard_layout_view.set_shift_state(state, lock);
    }

    public void set_compose_pending(boolean pending)
    {
      _keyboard_layout_view.set_compose_pending(pending);
    }

    public void selection_state_changed(boolean selection_is_ongoing)
    {
      _keyboard_layout_view.set_selection_state(selection_is_ongoing);
    }

    public void pinyin_changed()
    {
      refresh_pinyin_candidates();
    }

    public InputConnection getCurrentInputConnection()
    {
      return Keyboard2.this.getCurrentInputConnection();
    }

    public Handler getHandler()
    {
      return _handler;
    }

    public void set_suggestions(Suggestions suggestions)
    {
      _candidates_view.set_candidates(suggestions);
    }

    public String provide_stateful_key_symbol(KeyValue.Stateful q)
    {
      switch (q)
      {
        case Complete_first: return _suggestions.suggestions[0];
        case Complete_second: return _suggestions.suggestions[1];
        case Complete_third: return _suggestions.suggestions[2];
        case Complete_emoji: return _suggestions.emoji_suggestion;
        case Pinyin_choice_1:
        case Pinyin_choice_2:
        case Pinyin_choice_3:
        case Pinyin_choice_4:
        case Pinyin_choice_5:
        case Pinyin_choice_6:
          return _keyeventhandler.pinyin_choice_symbol(q.pinyin_choice_index());
      }
      return "";
    }

    public void on_change_dictionary(String dict_name)
    {
      select_dictionary(dict_name);
    }

    public void launch_dictionaries_activity()
    {
      Keyboard2.this.launch_dictionaries_activity();
    }
  }

  final class Menu_callback implements KeyboardMenuView.Callback
  {
    @Override
    public void menu_layout_selected(int index)
    {
      setTextLayout(index);
    }

    @Override
    public void menu_key_selected(KeyValue key)
    {
      _keyeventhandler.key_up(key, Pointers.Modifiers.EMPTY);
    }
  }

  private IBinder getConnectionToken()
  {
    return getWindow().getWindow().getAttributes().token;
  }

  private View inflate_view(int layout)
  {
    return View.inflate(new ContextThemeWrapper(this, _config.theme), layout, null);
  }
}
