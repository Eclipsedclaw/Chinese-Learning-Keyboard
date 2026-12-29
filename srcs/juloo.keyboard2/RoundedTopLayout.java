package juloo.keyboard2;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.widget.LinearLayout;

/** The root of what is shown in the window of the keyboard. The corners at the
    top are rounded: the application behind the keyboard is visible there. Those
    at the bottom are at the edge of the screen.
    This is not done with [setClipToOutline()] because it has no effect without
    hardware acceleration, which is disabled in the manifest. */
public final class RoundedTopLayout extends LinearLayout
{
  final float _radius;
  /** What is outside of the rounded corners. */
  final Path _corners = new Path();
  final Paint _erase_paint = new Paint(Paint.ANTI_ALIAS_FLAG);

  public RoundedTopLayout(Context context, AttributeSet attrs)
  {
    super(context, attrs);
    _radius = getResources().getDimension(R.dimen.keyboard_corner_radius);
    _erase_paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
  }

  @Override
  protected void onSizeChanged(int w, int h, int old_w, int old_h)
  {
    super.onSizeChanged(w, h, old_w, old_h);
    float d = _radius * 2;
    _corners.reset();
    _corners.moveTo(0, 0);
    _corners.arcTo(new RectF(0, 0, d, d), 180, 90);
    _corners.close();
    _corners.moveTo(w, 0);
    _corners.arcTo(new RectF(w - d, 0, w, d), 270, 90);
    _corners.close();
  }

  /** This is called after the background is drawn, which is erased too. */
  @Override
  protected void dispatchDraw(Canvas canvas)
  {
    super.dispatchDraw(canvas);
    canvas.drawPath(_corners, _erase_paint);
  }
}
