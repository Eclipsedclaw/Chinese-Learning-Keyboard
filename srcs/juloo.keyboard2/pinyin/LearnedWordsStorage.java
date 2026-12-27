package juloo.keyboard2.pinyin;

import android.content.Context;
import android.os.Build.VERSION;
import android.os.Handler;
import android.os.Looper;
import android.os.UserManager;
import android.util.AtomicFile;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import juloo.keyboard2.Logs;

/** Load and save [LearnedWords]. The file is private to the app, is not readable
    before the device is unlocked and is not part of the backups.

    Methods must be called from the main thread. The file is accessed from an
    other thread, one operation at a time. */
public final class LearnedWordsStorage
{
  static final String FILE_NAME = "learned_pinyin_words";

  static LearnedWordsStorage _instance = null;

  public static LearnedWordsStorage instance(Context ctx)
  {
    if (_instance == null)
      _instance = new LearnedWordsStorage(ctx.getApplicationContext());
    return _instance;
  }

  final Context _context;
  final Handler _main_thread = new Handler(Looper.getMainLooper());
  final Executor _file_thread = Executors.newSingleThreadExecutor();
  /** [null] until they are loaded. */
  LearnedWords _words = null;
  boolean _loading = false;
  /** Incremented by [clear]. */
  int _clear_count = 0;

  LearnedWordsStorage(Context ctx)
  {
    _context = ctx;
  }

  /** [null] if the words are not loaded yet or couldn't be loaded. In the latter
      case, nothing can be learned, which makes sure that the file is not
      overwritten. */
  public LearnedWords words() { return _words; }

  /** Load the words if that's not already done. [callback] is called when
      [words()] is available. Can be called again if that failed. */
  public void load(final PinyinDictionary dict, final Runnable callback)
  {
    if (_words != null || _loading || !is_device_unlocked())
      return;
    _loading = true;
    final int clear_count = _clear_count;
    _file_thread.execute(() -> {
      final LearnedWords words = try_read_file(dict);
      _main_thread.post(() -> {
        _loading = false;
        if (words == null)
          return;
        // The file might have been read before it was deleted
        if (clear_count != _clear_count)
          words.clear();
        _words = words;
        callback.run();
      });
    });
  }

  /** Save the words if they changed. */
  public void save()
  {
    final LearnedWords words = _words;
    if (words == null || !words.is_modified())
      return;
    _file_thread.execute(() -> {
      try
      {
        write_file(words);
      }
      catch (IOException e)
      {
        Logs.exn("Failed to save the learned words", e);
      }
    });
  }

  /** Forget every words. */
  public void clear()
  {
    _clear_count++;
    if (_words != null)
      _words.clear();
    _file_thread.execute(() -> { file().delete(); });
  }

  /** The keyboard is also used to unlock the device after it started. Files are
      encrypted and appear to be missing until then. */
  boolean is_device_unlocked()
  {
    if (VERSION.SDK_INT < 24)
      return true;
    return ((UserManager)_context.getSystemService(Context.USER_SERVICE))
      .isUserUnlocked();
  }

  AtomicFile file()
  {
    return new AtomicFile(
        new File(_context.getNoBackupFilesDir(), FILE_NAME));
  }

  /** Returns [null] on failure. */
  LearnedWords try_read_file(PinyinDictionary dict)
  {
    try
    {
      return read_file(dict);
    }
    catch (IOException e)
    {
      Logs.exn("Failed to load the learned words", e);
      return null;
    }
  }

  LearnedWords read_file(PinyinDictionary dict) throws IOException
  {
    LearnedWords words = new LearnedWords(dict);
    AtomicFile file = file();
    FileInputStream inp;
    try
    {
      inp = file.openRead();
    }
    catch (FileNotFoundException e)
    {
      if (file.getBaseFile().exists())
        throw e; // The file can't be opened
      return words; // Nothing was saved yet
    }
    try
    {
      words.read(new BufferedReader(new InputStreamReader(inp, "UTF-8")));
    }
    finally { inp.close(); }
    return words;
  }

  void write_file(LearnedWords words) throws IOException
  {
    // [words] can't be modified while it is being written. Write to memory
    // first to not make the main thread wait for the disk.
    StringBuilder b = new StringBuilder();
    words.write(b);
    AtomicFile file = file();
    FileOutputStream out = file.startWrite();
    try
    {
      out.write(b.toString().getBytes("UTF-8"));
      file.finishWrite(out);
    }
    catch (IOException e)
    {
      file.failWrite(out);
      throw e;
    }
  }
}
