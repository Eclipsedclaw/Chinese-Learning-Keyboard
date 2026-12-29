package juloo.keyboard2.pinyin;

import android.content.Context;
import android.graphics.Insets;
import android.os.Build.VERSION;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.ScrollView;
import java.util.List;

/** Show all the candidates when they don't fit in [PinyinCandidatesView], which
    opens this panel. It covers the keys. */
public final class PinyinCandidatesPanel extends ScrollView
{
  static final int OPENING_DURATION = 150;

  final CandidatesListView _list;

  public PinyinCandidatesPanel(Context context, AttributeSet attrs)
  {
    super(context, attrs);
    setClipToPadding(false);
    _list = new CandidatesListView(context, attrs, true);
    addView(_list, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
          ViewGroup.LayoutParams.WRAP_CONTENT));
  }

  boolean is_open() { return getVisibility() == View.VISIBLE; }

  void open()
  {
    if (is_open())
      return;
    setVisibility(View.VISIBLE);
    setTranslationY(((View)getParent()).getHeight());
    animate().translationY(0).setDuration(OPENING_DURATION);
  }

  /** The keys can be used right away. */
  void close()
  {
    if (!is_open())
      return;
    animate().cancel();
    setVisibility(View.GONE);
    _list.stop_holding();
  }

  /** The first candidate is visible after this. */
  void set_candidates(List<PinyinDecoder.Candidate> candidates)
  {
    _list.set_candidates(candidates);
    if (getScrollY() == 0)
      return;
    scrollTo(0, 0);
    fling(0); // Stop scrolling
  }

  @Override
  protected void onMeasure(int width_spec, int height_spec)
  {
    // The parent asks for the preferred size first. It must be as high as the
    // keyboard regardless of the number of candidates.
    if (MeasureSpec.getMode(height_spec) != MeasureSpec.EXACTLY)
      height_spec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.EXACTLY);
    super.onMeasure(width_spec, height_spec);
  }

  /** Like the keyboard, this is drawn behind the system bars. */
  @Override
  public WindowInsets onApplyWindowInsets(WindowInsets wi)
  {
    if (VERSION.SDK_INT >= 35)
    {
      Insets insets = wi.getInsets(WindowInsets.Type.systemBars()
          | WindowInsets.Type.displayCutout());
      setPadding(insets.left, 0, insets.right, insets.bottom);
    }
    return wi;
  }
}
