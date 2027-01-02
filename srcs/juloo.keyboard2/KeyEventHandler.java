package juloo.keyboard2;

import android.annotation.SuppressLint;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import juloo.keyboard2.pinyin.EnglishWords;
import juloo.keyboard2.pinyin.PinyinCandidatesView;
import juloo.keyboard2.pinyin.PinyinComposer;
import juloo.keyboard2.pinyin.PinyinDecoder;
import juloo.keyboard2.pinyin.PinyinReadingsView;
import juloo.keyboard2.suggestions.Suggestions;

public final class KeyEventHandler
  implements Config.IKeyEventHandler,
             ClipboardHistoryService.ClipboardPasteCallback,
             CurrentlyTypedWord.Callback,
             PinyinCandidatesView.Callback,
             PinyinReadingsView.Callback
{
  Config _config;
  IReceiver _recv;
  Autocapitalisation _autocap;
  Suggestions _suggestions;
  CurrentlyTypedWord _typedword;
  /** State of the system modifiers. It is updated whether a modifier is down
      or up and a corresponding key event is sent. */
  Pointers.Modifiers _mods;
  /** Consistent with [_mods]. This is a mutable state rather than computed
      from [_mods] to ensure that the meta state is correct while up and down
      events are sent for the modifier keys. */
  int _meta_state = 0;
  /** Whether to force sending arrow keys to move the cursor when
      [setSelection] could be used instead. */
  boolean _move_cursor_force_fallback = false;
  /** Remember the action that was handled. This is used by autocorrect. */
  LastAction _last_action = null;
  LastAction _next_last_action = null;
  /** The Pinyin input method. [null] when the current layout is not a Pinyin
      layout. */
  PinyinComposer _pinyin = null;
  /** Position of the cursor after the last text entered with [_pinyin]. [-1]
      until the editor tells it. */
  int _pinyin_cursor = -1;
  /** Whether there was a letter before the cursor when [_pinyin] started to
      compose. */
  boolean _composing_after_letter = false;
  /** Learns the words that are typed without [_pinyin]. [null] if nothing should
      be learned. */
  EnglishWords _english = null;
  /** Letters typed since the last word was completed. */
  final StringBuilder _letters = new StringBuilder();

  public KeyEventHandler(Config conf, IReceiver recv, Suggestions sg)
  {
    _config = conf;
    _recv = recv;
    Handler handler = recv.getHandler();
    _autocap = new Autocapitalisation(handler,
        this.new Autocapitalisation_callback());
    _mods = Pointers.Modifiers.EMPTY;
    _suggestions = sg;
    _typedword = new CurrentlyTypedWord(handler, this);
  }

  /** Editing just started. */
  public void started()
  {
    finish_composition();
    if (_config.editor_config.initial_sel_start <= 0) // See [selection_updated]
      word_completed();
    InputConnection ic = _recv.getCurrentInputConnection();
    _autocap.started(_config, ic);
    _typedword.started(_config, ic);
    _suggestions.started();
    _move_cursor_force_fallback =
      _config.editor_config.should_move_cursor_force_fallback;
    _last_action = null;
  }

  /** Selection has been updated. [composingEnd] is the end of the text being
      composed or [-1]. */
  public void selection_updated(int oldSelStart, int newSelStart, int newSelEnd,
      int composingEnd)
  {
    if (is_composing())
    {
      // Updates caused by typing leave the cursor after the composing text.
      // There might be no composing text if the update is late or is not
      // supported by the editor.
      if (composingEnd == -1
          || (newSelStart == newSelEnd && newSelEnd == composingEnd))
        return;
      // Otherwise, the cursor was moved.
      finish_composition();
    }
    // Late updates caused by typing are ignored
    if (_pinyin != null && composingEnd == -1)
    {
      if (newSelStart != newSelEnd
          || (_pinyin_cursor != -1 && newSelStart != _pinyin_cursor))
        _pinyin.text_changed();
      _pinyin_cursor = newSelStart;
    }
    // The text was sent by the application
    if (newSelStart == 0 && newSelEnd == 0)
      word_completed();
    _autocap.selection_updated(oldSelStart, newSelStart);
    _typedword.selection_updated(oldSelStart, newSelStart, newSelEnd);
  }

  /** A key is being pressed. There will not necessarily be a corresponding
      [key_up] event. */
  @Override
  public void key_down(KeyValue key, boolean isSwipe)
  {
    if (key == null)
      return;
    // Stop auto capitalisation when pressing some keys
    switch (key.getKind())
    {
      case Modifier:
        switch (key.getModifier())
        {
          case CTRL:
          case ALT:
          case META:
            _autocap.stop();
            break;
        }
        break;
      case Compose_pending:
        _autocap.stop();
        break;
      case Event:
        // Don't wait for the next key_up: the menu is shown while the key is
        // held and the finger can slide to it.
        if (isSwipe && key.getEvent() == KeyValue.Event.KEYBOARD_MENU)
          _recv.handle_event_key(key.getEvent());
        break;
      case Slider:
        // Don't wait for the next key_up and move the cursor right away. This
        // is called after the trigger distance have been travelled.
        finish_composition();
        handle_slider(key.getSlider(), key.getSliderRepeat(), true);
        break;
      default: break;
    }
  }

  /** A key has been released. */
  @Override
  public void key_up(KeyValue key, Pointers.Modifiers mods)
  {
    if (key == null)
      return;
    _next_last_action = LastAction.OTHER;
    Pointers.Modifiers old_mods = _mods;
    update_meta_state(mods);
    handle_key(key);
    update_meta_state(old_mods);
    _last_action = _next_last_action;
  }

  void handle_key(KeyValue key)
  {
    if (handle_composition(key))
      return;
    switch (key.getKind())
    {
      case Char:
        letter_typed(key.getChar());
        send_text(String.valueOf(key.getChar()));
        break;
      case String:
        word_completed();
        send_text(key.getString());
        break;
      case Event:
        if (key.getEvent() == KeyValue.Event.ACTION)
          word_completed();
        _recv.handle_event_key(key.getEvent());
        break;
      case Keyevent:
        if (key.getKeyevent() == KeyEvent.KEYCODE_ENTER)
          word_completed();
        send_key_down_up(key.getKeyevent());
        break;
      case Modifier: break;
      case Editing: handle_editing_key(key.getEditing()); break;
      case Compose_pending: _recv.set_compose_pending(true); break;
      case Slider: handle_slider(key.getSlider(), key.getSliderRepeat(), false); break;
      case Macro: evaluate_macro(key.getMacro()); break;
      case Stateful: handle_stateful(key.getStateful()); break;
      // The Pinyin input method is not enabled
      case Pinyin: send_text(String.valueOf(key.getPinyin())); break;
    }
  }

  @Override
  public void mods_changed(Pointers.Modifiers mods)
  {
    update_meta_state(mods);
  }

  @Override
  public void suggestion_entered(String text)
  {
    suggestion_entered(text, _config.suggestions_add_space);
  }

  public void suggestion_entered(String text, boolean add_space_after)
  {
    learn_word(text);
    if (add_space_after)
      text = text + " ";
    String old = _typedword.get();
    int cur_rel = _typedword.cursor_relative();
    replace_surrounding_text(old.length() + cur_rel, -cur_rel, text);
    last_replaced_word = old;
    last_replacement_word_len = text.length();
    _next_last_action = LastAction.SUGGESTION_ENTERED;
  }

  @Override
  public void paste_from_clipboard_pane(String content)
  {
    finish_composition();
    if (_pinyin != null)
      _pinyin.text_changed();
    send_text(content);
  }

  @Override
  public void currently_typed_word(String word)
  {
    if (_pinyin != null)
      return;
    _suggestions.currently_typed_word(word);
  }

  public void dictionary_changed()
  {
    // Refresh the suggestions immediately after dictionary changed.
    _suggestions.currently_typed_word(_typedword.get());
  }

  /** Enable the Pinyin input method. [null] to disable it. */
  public void set_pinyin(PinyinComposer p)
  {
    if (p == _pinyin)
      return;
    finish_composition();
    word_completed();
    // What will be typed in the meantime is not known
    if (_pinyin != null)
      _pinyin.reset();
    _pinyin = p;
  }

  @Override
  public void pinyin_candidate_selected(PinyinDecoder.Candidate c,
      PinyinComposer.Form form, String text)
  {
    if (!is_composing())
      return;
    String all = _pinyin.choose(c, form, text);
    if (all == null)
      composition_changed();
    else
      commit_composition(all);
  }

  /** The translation is entered after what it translates, which is not changed. It
      stays visible, several of its words can be entered. */
  @Override
  public void pinyin_translation_selected(String text)
  {
    if (_pinyin == null)
      return;
    finish_composition();
    _pinyin.text_changed(); // What is before the cursor is not Chinese anymore
    _pinyin_cursor = -1;
    send_text(text);
  }

  @Override
  public void pinyin_reading_selected(PinyinDecoder.Choice c)
  {
    if (!is_composing())
      return;
    _pinyin.choose_syllable(c);
    composition_changed();
  }

  /** Learn the English words that are typed on any layout. They are proposed when
      typing on the keys of a phone. [null] to not learn anything. */
  public void set_english(EnglishWords e)
  {
    if (e == _english)
      return;
    _english = e;
    _letters.setLength(0);
  }

  /** A key types a letter or a symbol. Must be called before it is entered. */
  void letter_typed(char c)
  {
    if (!CurrentlyTypedWord.is_word_char(c))
      word_completed();
    else if (_english != null)
      _letters.append(c);
  }

  /** What comes next is an other word. Learn the word before the cursor if every
      letter in it was typed by the user. */
  public void word_completed()
  {
    if (_letters.length() == 0)
      return;
    String word = _letters.toString();
    _letters.setLength(0);
    if (word.equals(_typedword.get()) && _typedword.cursor_relative() == 0)
      learn_word(word);
  }

  void learn_word(String word)
  {
    _letters.setLength(0);
    if (_english != null)
      _english.learn(word, false, 1);
  }

  /** Whether there's some Pinyin waiting to be converted. It is shown in the
      editor as composing text, which can be replaced. */
  boolean is_composing()
  {
    return _pinyin != null && _pinyin.is_composing();
  }

  /** Handle keys that type Pinyin or that change the Pinyin already typed.
      Return [false] if the key should be handled as usual. */
  boolean handle_composition(KeyValue key)
  {
    final int system_mods =
      KeyEvent.META_CTRL_ON | KeyEvent.META_ALT_ON | KeyEvent.META_META_ON;
    if (_pinyin == null)
      return false;
    if (key.equals(KeyValue.PINYIN_CLEAR))
    {
      if (is_composing()) // Might be tapped again
      {
        _pinyin.clear();
        composition_changed();
      }
      return true;
    }
    switch (key.getKind())
    {
      case Char:
        if ((_meta_state & system_mods) != 0
            || !_pinyin.accepts(key.getChar()))
          break;
        type_pinyin(key.getChar());
        return true;
      case Pinyin:
        // There's nothing to separate at the beginning
        if (!_pinyin.is_composing()
            && key.getPinyin() == PinyinDecoder.SEPARATOR)
          return true;
        type_pinyin(key.getPinyin());
        return true;
    }
    if (!_pinyin.is_composing())
    {
      handle_key_after_composition(key);
      return false;
    }
    switch (key.getKind())
    {
      // Punctuation and other symbols confirm the best candidate
      case Char:
      case String:
        commit_composition(_pinyin.choose_best());
        _pinyin.text_changed();
        return false;
      case Editing:
        switch (key.getEditing())
        {
          case SPACE_BAR:
            commit_composition(_pinyin.choose_best());
            return true;
          case BACKSPACE:
            _pinyin.backspace();
            composition_changed();
            return true;
        }
        break;
      // The enter and action keys confirm the letters without converting them
      case Keyevent:
        if (key.getKeyevent() == KeyEvent.KEYCODE_ENTER)
        {
          _pinyin.letters_entered();
          finish_composition();
          return true;
        }
        break;
      case Event:
        if (key.getEvent() == KeyValue.Event.ACTION)
        {
          _pinyin.letters_entered();
          finish_composition();
          return true;
        }
        return false; // Might be switching to the numeric layout
      case Stateful:
        if (key.getStateful().pinyin_choice_index() != -1)
          return false; // See [pinyin_choice_entered]
        break;
      case Modifier:
      case Compose_pending:
      case Macro: // Each keys will be handled separately
      case Placeholder:
        return false;
    }
    finish_composition();
    return false;
  }

  /** Tell [_pinyin] what a key does to the text that was typed before. */
  void handle_key_after_composition(KeyValue key)
  {
    switch (key.getKind())
    {
      // These don't change the text
      case Modifier:
      case Compose_pending:
      case Event:
      case Placeholder:
        return;
      case Editing:
        if (key.getEditing() != KeyValue.Editing.BACKSPACE || _meta_state != 0)
          break;
        _pinyin.character_deleted();
        _pinyin_cursor = -1;
        return;
    }
    _pinyin.text_changed();
  }

  /** Punctuation typed by the keys that choose how a syllable is read when
      there is nothing to choose. */
  static final String[] PINYIN_PUNCTUATION = new String[]{
    "？", "！", "、", "：", "；", "……"
  };

  /** Possible readings of the next syllable, the most likely first. Empty when
      there's nothing to choose. */
  public List<PinyinDecoder.Choice> pinyin_choices()
  {
    return is_composing() ? _pinyin.syllable_choices() :
      Collections.<PinyinDecoder.Choice>emptyList();
  }

  /** Symbol of the key that enters the choice [i]. */
  public String pinyin_choice_symbol(int i)
  {
    List<PinyinDecoder.Choice> choices = pinyin_choices();
    if (choices.size() == 0)
      return PINYIN_PUNCTUATION[i];
    return (i < choices.size()) ? choices.get(i).letters : "";
  }

  void pinyin_choice_entered(int i)
  {
    List<PinyinDecoder.Choice> choices = pinyin_choices();
    if (choices.size() == 0)
      handle_key(KeyValue.makeStringKey(PINYIN_PUNCTUATION[i]));
    else if (i < choices.size())
      pinyin_reading_selected(choices.get(i));
  }

  /** The dictionary or the learned words were loaded while typing, which might
      change what is shown in the editor. */
  public void pinyin_data_loaded()
  {
    if (is_composing())
      composition_changed();
  }

  void type_pinyin(char c)
  {
    if (!_pinyin.is_composing())
    {
      String word = _typedword.get();
      int cursor = word.length() + _typedword.cursor_relative();
      _composing_after_letter = cursor > 0 && cursor <= word.length()
        && PinyinComposer.is_latin(word.charAt(cursor - 1));
    }
    _pinyin.type(c);
    composition_changed();
  }

  /** What is being typed, as it is shown in the editor. */
  String composing_text()
  {
    String text = _pinyin.raw_text();
    return _pinyin.starts_with_english() ? separate_words(text) : text;
  }

  /** Add a space before [text] if it starts with an English word and if there is
      an other one before the cursor. */
  String separate_words(String text)
  {
    return (_composing_after_letter && _config.editor_config.accepts_words
        && text.length() > 0 && PinyinComposer.is_latin(text.charAt(0))) ?
      " " + text : text;
  }

  /** Update the composing text in the editor. */
  void composition_changed()
  {
    InputConnection conn = _recv.getCurrentInputConnection();
    if (conn != null)
    {
      if (_pinyin.is_composing())
        conn.setComposingText(composing_text(), 1);
      else
        conn.commitText("", 1);
    }
    _recv.pinyin_changed();
  }

  /** Replace the composing text. [_pinyin] must have been reset. */
  void commit_composition(String text)
  {
    _pinyin_cursor = -1;
    send_text(separate_words(text));
    _recv.pinyin_changed();
  }

  /** Stop composing and leave the text as it is shown in the editor. */
  public void finish_composition()
  {
    if (!is_composing())
      return;
    String text = composing_text();
    _pinyin.reset();
    InputConnection conn = _recv.getCurrentInputConnection();
    if (conn != null)
      conn.finishComposingText();
    _autocap.typed(text);
    _typedword.typed(text);
    _recv.pinyin_changed();
  }

  /** Update [_mods] to be consistent with the [mods], sending key events if
      needed. */
  void update_meta_state(Pointers.Modifiers mods)
  {
    // Released modifiers
    Iterator<KeyValue> it = _mods.diff(mods);
    while (it.hasNext())
      sendMetaKeyForModifier(it.next(), false);
    // Activated modifiers
    it = mods.diff(_mods);
    while (it.hasNext())
      sendMetaKeyForModifier(it.next(), true);
    _mods = mods;
  }

  // private void handleDelKey(int before, int after)
  // {
  //  CharSequence selection = getCurrentInputConnection().getSelectedText(0);

  //  if (selection != null && selection.length() > 0)
  //  getCurrentInputConnection().commitText("", 1);
  //  else
  //  getCurrentInputConnection().deleteSurroundingText(before, after);
  // }

  void sendMetaKey(int eventCode, int meta_flags, boolean down)
  {
    if (down)
    {
      _meta_state = _meta_state | meta_flags;
      send_keyevent(KeyEvent.ACTION_DOWN, eventCode, _meta_state);
    }
    else
    {
      send_keyevent(KeyEvent.ACTION_UP, eventCode, _meta_state);
      _meta_state = _meta_state & ~meta_flags;
    }
  }

  void sendMetaKeyForModifier(KeyValue kv, boolean down)
  {
    switch (kv.getKind())
    {
      case Modifier:
        switch (kv.getModifier())
        {
          case CTRL:
            sendMetaKey(KeyEvent.KEYCODE_CTRL_LEFT, KeyEvent.META_CTRL_LEFT_ON | KeyEvent.META_CTRL_ON, down);
            break;
          case ALT:
            sendMetaKey(KeyEvent.KEYCODE_ALT_LEFT, KeyEvent.META_ALT_LEFT_ON | KeyEvent.META_ALT_ON, down);
            break;
          case SHIFT:
            sendMetaKey(KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.META_SHIFT_LEFT_ON | KeyEvent.META_SHIFT_ON, down);
            break;
          case META:
            sendMetaKey(KeyEvent.KEYCODE_META_LEFT, KeyEvent.META_META_LEFT_ON | KeyEvent.META_META_ON, down);
            break;
          default:
            break;
        }
        break;
    }
  }

  void send_key_down_up(int keyCode)
  {
    send_key_down_up(keyCode, _meta_state);
  }

  /** Ignores currently pressed system modifiers. */
  void send_key_down_up(int keyCode, int metaState)
  {
    send_keyevent(KeyEvent.ACTION_DOWN, keyCode, metaState);
    send_keyevent(KeyEvent.ACTION_UP, keyCode, metaState);
  }

  void send_keyevent(int eventAction, int eventCode, int metaState)
  {
    InputConnection conn = _recv.getCurrentInputConnection();
    if (conn == null)
      return;
    conn.sendKeyEvent(new KeyEvent(1, 1, eventAction, eventCode, 0,
          metaState, KeyCharacterMap.VIRTUAL_KEYBOARD, 0,
          KeyEvent.FLAG_SOFT_KEYBOARD | KeyEvent.FLAG_KEEP_TOUCH_MODE));
    if (eventAction == KeyEvent.ACTION_UP)
    {
      _autocap.event_sent(eventCode, metaState);
      _typedword.event_sent(eventCode, metaState);
    }
  }

  void send_text(String text)
  {
    InputConnection conn = _recv.getCurrentInputConnection();
    if (conn == null)
      return;
    _autocap.typed(text);
    _typedword.typed(text);
    conn.commitText(text, 1);
  }

  void replace_surrounding_text(int remove_before, int remove_after,
      String new_text)
  {
    InputConnection conn = _recv.getCurrentInputConnection();
    if (conn == null)
      return;
    conn.beginBatchEdit();
    conn.deleteSurroundingText(remove_before, remove_after);
    conn.commitText(new_text, 1);
    _typedword.remove_surrounding_text(remove_before, remove_after);
    _typedword.typed(new_text);
    conn.endBatchEdit();
  }

  /** See {!InputConnection.performContextMenuAction}. */
  void send_context_menu_action(int id)
  {
    InputConnection conn = _recv.getCurrentInputConnection();
    if (conn == null)
      return;
    conn.performContextMenuAction(id);
  }

  @SuppressLint("InlinedApi")
  void handle_editing_key(KeyValue.Editing ev)
  {
    switch (ev)
    {
      case COPY: if(_typedword.is_selection_not_empty()) send_context_menu_action(android.R.id.copy); break;
      case PASTE: send_context_menu_action(android.R.id.paste); break;
      case CUT: if(_typedword.is_selection_not_empty()) send_context_menu_action(android.R.id.cut); break;
      case SELECT_ALL: send_context_menu_action(android.R.id.selectAll); break;
      case SHARE: send_context_menu_action(android.R.id.shareText); break;
      case PASTE_PLAIN: send_context_menu_action(android.R.id.pasteAsPlainText); break;
      case UNDO: send_context_menu_action(android.R.id.undo); break;
      case REDO: send_context_menu_action(android.R.id.redo); break;
      case REPLACE: send_context_menu_action(android.R.id.replaceText); break;
      case ASSIST: send_context_menu_action(android.R.id.textAssist); break;
      case AUTOFILL: send_context_menu_action(android.R.id.autofill); break;
      case DELETE_WORD: send_key_down_up(KeyEvent.KEYCODE_DEL, KeyEvent.META_CTRL_ON | KeyEvent.META_CTRL_LEFT_ON); break;
      case FORWARD_DELETE_WORD: send_key_down_up(KeyEvent.KEYCODE_FORWARD_DEL, KeyEvent.META_CTRL_ON | KeyEvent.META_CTRL_LEFT_ON); break;
      case SELECTION_CANCEL: cancel_selection(); break;
      case SPACE_BAR: handle_space_bar(); break;
      case BACKSPACE: handle_backspace(); break;
    }
  }

  static ExtractedTextRequest _move_cursor_req = null;

  /** Query the cursor position. The extracted text is empty. Returns [null] if
      the editor doesn't support this operation. */
  ExtractedText get_cursor_pos(InputConnection conn)
  {
    if (_move_cursor_req == null)
    {
      _move_cursor_req = new ExtractedTextRequest();
      _move_cursor_req.hintMaxChars = 0;
    }
    return conn.getExtractedText(_move_cursor_req, 0);
  }

  /** [r] might be negative, in which case the direction is reversed. */
  void handle_slider(KeyValue.Slider s, int r, boolean key_down)
  {
    switch (s)
    {
      case Cursor_left: move_cursor(-r); break;
      case Cursor_right: move_cursor(r); break;
      case Cursor_up: move_cursor_vertical(-r); break;
      case Cursor_down: move_cursor_vertical(r); break;
      case Selection_cursor_left: move_cursor_sel(r, true, key_down); break;
      case Selection_cursor_right: move_cursor_sel(r, false, key_down); break;
    }
  }

  void handle_stateful(KeyValue.Stateful st)
  {
    switch (st)
    {
      case Complete_first:
      case Complete_second:
      case Complete_third:
      case Complete_emoji:
        suggestion_entered(st.toString());
        break;
      case Pinyin_choice_1:
      case Pinyin_choice_2:
      case Pinyin_choice_3:
      case Pinyin_choice_4:
      case Pinyin_choice_5:
      case Pinyin_choice_6:
        pinyin_choice_entered(st.pinyin_choice_index());
        break;
    }
  }

  /** Move the cursor right or left, if possible without sending key events.
      Unlike arrow keys, the selection is not removed even if shift is not on.
      Falls back to sending arrow keys events if the editor do not support
      moving the cursor or a modifier other than shift is pressed. */
  void move_cursor(int d)
  {
    InputConnection conn = _recv.getCurrentInputConnection();
    if (conn == null)
      return;
    ExtractedText et = get_cursor_pos(conn);
    if (et != null && can_set_selection(conn))
    {
      int sel_start = et.selectionStart;
      int sel_end = et.selectionEnd;
      // Continue expanding the selection even if shift is not pressed
      if (sel_end != sel_start)
      {
        sel_end += d;
        if (sel_end == sel_start) // Avoid making the selection empty
          sel_end += d;
      }
      else
      {
        sel_end += d;
        // Leave 'sel_start' where it is if shift is pressed
        if ((_meta_state & KeyEvent.META_SHIFT_ON) == 0)
          sel_start = sel_end;
      }
      if (conn.setSelection(sel_start, sel_end))
        return; // Fallback to sending key events if [setSelection] failed
    }
    move_cursor_fallback(d);
  }

  /** Move one of the two side of a selection. If [sel_left] is true, the left
      position is moved, otherwise the right position is moved. */
  void move_cursor_sel(int d, boolean sel_left, boolean key_down)
  {
    InputConnection conn = _recv.getCurrentInputConnection();
    if (conn == null)
      return;
    ExtractedText et = get_cursor_pos(conn);
    if (et != null && can_set_selection(conn))
    {
      int sel_start = et.selectionStart;
      int sel_end = et.selectionEnd;
      // Reorder the selection when the slider has just been pressed. The
      // selection might have been reversed if one end crossed the other end
      // with a previous slider.
      if (key_down && sel_start > sel_end)
      {
        sel_start = et.selectionEnd;
        sel_end = et.selectionStart;
      }
      do
      {
        if (sel_left)
          sel_start += d;
        else
          sel_end += d;
        // Move the cursor twice if moving it once would make the selection
        // empty and stop selection mode.
      } while (sel_start == sel_end);
      if (conn.setSelection(sel_start, sel_end))
        return; // Fallback to sending key events if [setSelection] failed
    }
    move_cursor_fallback(d);
  }

  /** Returns whether the selection can be set using [conn.setSelection()].
      This can happen on Termux or when system modifiers are activated for
      example. */
  boolean can_set_selection(InputConnection conn)
  {
    final int system_mods =
      KeyEvent.META_CTRL_ON | KeyEvent.META_ALT_ON | KeyEvent.META_META_ON;
    return !_move_cursor_force_fallback && (_meta_state & system_mods) == 0;
  }

  void move_cursor_fallback(int d)
  {
    if (d < 0)
      send_key_down_up_repeat(KeyEvent.KEYCODE_DPAD_LEFT, -d);
    else
      send_key_down_up_repeat(KeyEvent.KEYCODE_DPAD_RIGHT, d);
  }

  /** Move the cursor up and down. This sends UP and DOWN key events that might
      make the focus exit the text box. */
  void move_cursor_vertical(int d)
  {
    if (d < 0)
      send_key_down_up_repeat(KeyEvent.KEYCODE_DPAD_UP, -d);
    else
      send_key_down_up_repeat(KeyEvent.KEYCODE_DPAD_DOWN, d);
  }

  void evaluate_macro(KeyValue[] keys)
  {
    if (keys.length == 0)
      return;
    // Ignore modifiers that are activated at the time the macro is evaluated
    mods_changed(Pointers.Modifiers.EMPTY);
    evaluate_macro_loop(keys, 0, Pointers.Modifiers.EMPTY, _autocap.pause());
  }

  /** Evaluate the macro asynchronously to make sure event are processed in the
      right order. */
  void evaluate_macro_loop(final KeyValue[] keys, int i, Pointers.Modifiers mods, final boolean autocap_paused)
  {
    boolean should_delay = false;
    KeyValue kv = KeyModifier.modify_no_modmap(keys[i], mods);
    if (kv != null)
    {
      if (kv.hasFlagsAny(KeyValue.FLAG_LATCH))
      {
        // Non-special latchable keys clear latched modifiers
        if (!kv.hasFlagsAny(KeyValue.FLAG_SPECIAL))
          mods = Pointers.Modifiers.EMPTY;
        mods = mods.with_extra_mod(kv);
      }
      else
      {
        key_down(kv, false);
        key_up(kv, mods);
        mods = Pointers.Modifiers.EMPTY;
      }
      should_delay = wait_after_macro_key(kv);
    }
    i++;
    if (i >= keys.length) // Stop looping
    {
      _autocap.unpause(autocap_paused);
    }
    else if (should_delay)
    {
      // Add a delay before sending the next key to avoid race conditions
      // causing keys to be handled in the wrong order. Notably, KeyEvent keys
      // handling is scheduled differently than the other edit functions.
      final int i_ = i;
      final Pointers.Modifiers mods_ = mods;
      _recv.getHandler().postDelayed(new Runnable() {
        public void run()
        {
          evaluate_macro_loop(keys, i_, mods_, autocap_paused);
        }
      }, 1000/30);
    }
    else
      evaluate_macro_loop(keys, i, mods, autocap_paused);
  }

  boolean wait_after_macro_key(KeyValue kv)
  {
    switch (kv.getKind())
    {
      case Keyevent:
      case Editing:
      case Event:
        return true;
      case Slider:
        return _move_cursor_force_fallback;
      default:
        return false;
    }
  }

  /** Repeat calls to [send_key_down_up]. */
  void send_key_down_up_repeat(int event_code, int repeat)
  {
    while (repeat-- > 0)
      send_key_down_up(event_code);
  }

  void cancel_selection()
  {
    InputConnection conn = _recv.getCurrentInputConnection();
    if (conn == null)
      return;
    ExtractedText et = get_cursor_pos(conn);
    if (et == null) return;
    final int curs = et.selectionStart;
    // Notify the receiver as Android's [onUpdateSelection] is not triggered.
    if (conn.setSelection(curs, curs))
      _recv.selection_state_changed(false);
  }

  /** The word that was replaced by a suggestion when the last action was to
      enter a suggestion (with the space bar or the candidates view) or [null]
      otherwise. */
  String last_replaced_word = null;
  /** Length of the text before the cursor that should be replaced by
      backspace. */
  int last_replacement_word_len = 0;

  /** Implement autocorrect when enabled in the settings. */
  void handle_space_bar()
  {
    if (_config.space_bar_auto_complete && _suggestions.count > 0
        && !_typedword.is_selection_not_empty()
        && _typedword.cursor_relative() == 0
        && _last_action == LastAction.OTHER)
    {
      // Don't replace the typed word if unecessary to avoid flickering
      String w = _suggestions.suggestions[0];
      if (!w.equals(_typedword.get()))
      {
        suggestion_entered(w, true);
        return;
      }
    }
    word_completed();
    send_text(" ");
  }

  /** Undo the last autocorrect. */
  void handle_backspace()
  {
    if (_last_action == LastAction.SUGGESTION_ENTERED
        && last_replaced_word != null)
    {
      replace_surrounding_text(last_replacement_word_len, 0, last_replaced_word + " ");
      learn_word(last_replaced_word);
      last_replaced_word = null;
      _next_last_action = LastAction.SUGGESTION_UNDO;
    }
    else
    {
      if (_letters.length() > 0)
        _letters.setLength(_letters.length() - 1);
      send_key_down_up(KeyEvent.KEYCODE_DEL);
    }
  }

  public static interface IReceiver extends Suggestions.Callback
  {
    public void handle_event_key(KeyValue.Event ev);
    public void set_shift_state(boolean state, boolean lock);
    public void set_compose_pending(boolean pending);
    public void selection_state_changed(boolean selection_is_ongoing);
    /** The Pinyin being typed or the list of candidates changed. */
    public void pinyin_changed();
    public InputConnection getCurrentInputConnection();
    public Handler getHandler();
  }

  class Autocapitalisation_callback implements Autocapitalisation.Callback
  {
    @Override
    public void update_shift_state(boolean should_enable, boolean should_disable)
    {
      if (should_enable && _pinyin == null)
        _recv.set_shift_state(true, false);
      else if (should_disable)
        _recv.set_shift_state(false, false);
    }
  }

  public static enum LastAction
  {
    SUGGESTION_ENTERED,
    SUGGESTION_UNDO,
    OTHER
  }
}
