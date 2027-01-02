package juloo.keyboard2.prefs;

import android.content.Context;
import android.preference.DialogPreference;
import android.util.AttributeSet;
import juloo.keyboard2.pinyin.LearnedWordsStorage;

/** Forget the words learned by the Pinyin input method after asking for
    confirmation. The question is set in the [dialogMessage] attribute. */
public class ClearLearnedWordsPreference extends DialogPreference
{
  public ClearLearnedWordsPreference(Context context, AttributeSet attrs)
  {
    super(context, attrs);
  }

  @Override
  protected void onDialogClosed(boolean positiveResult)
  {
    if (!positiveResult)
      return;
    LearnedWordsStorage.pinyin(getContext()).clear();
    LearnedWordsStorage.english(getContext()).clear();
  }
}
