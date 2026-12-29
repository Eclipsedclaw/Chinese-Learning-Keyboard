package juloo.keyboard2.prefs;

import android.content.Context;
import android.content.res.Resources;
import android.preference.DialogPreference;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ScrollView;
import android.widget.TextView;
import juloo.keyboard2.Logs;
import juloo.keyboard2.R;
import juloo.keyboard2.Utils;

/** Show where the words of the Pinyin input method and their Japanese
    translations come from, and their licences. JMdict asks for this to be
    accessible from the app. The text is in [res/raw/pinyin_sources.html]. */
public class PinyinSourcesPreference extends DialogPreference
{
  /** In dp. */
  static final int MARGIN = 24;

  public PinyinSourcesPreference(Context context, AttributeSet attrs)
  {
    super(context, attrs);
    setNegativeButtonText(null); // Nothing to cancel
  }

  @Override
  protected View onCreateDialogView()
  {
    Context context = getContext();
    Resources res = context.getResources();
    int margin = (int)(MARGIN * res.getDisplayMetrics().density);
    TextView text = new TextView(context);
    text.setPadding(margin, margin / 2, margin, 0);
    text.setText(Html.fromHtml(read_sources(res)));
    text.setMovementMethod(LinkMovementMethod.getInstance());
    ScrollView scroll = new ScrollView(context);
    scroll.addView(text);
    return scroll;
  }

  static String read_sources(Resources res)
  {
    try
    {
      return Utils.read_all_utf8(res.openRawResource(R.raw.pinyin_sources));
    }
    catch (Exception e)
    {
      Logs.exn("Failed to read the sources", e);
      return "";
    }
  }
}
