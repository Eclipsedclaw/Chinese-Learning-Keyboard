package juloo.keyboard2.pinyin;

import java.io.BufferedReader;
import java.io.IOException;

/** Something that is learned from what the user types. This is saved by
    [LearnedWordsStorage], which might do it while it is being used. */
public interface LearnedData
{
  /** Forget everything. */
  public void clear();

  /** Whether something was learned or forgotten since the last call to
      [write]. */
  public boolean is_modified();

  public void write(Appendable out) throws IOException;

  /** Add what was written by [write]. */
  public void read(BufferedReader in) throws IOException;
}
