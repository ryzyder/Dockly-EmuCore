package com.retroarch.browser.retroactivity;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** The signature-protected writer lends one file to EmuCore until the session closes. */
public final class SessionProvider extends ContentProvider {
  private static final String ID = "[a-f0-9]{32}";
  private static final String EXTRA = "DOCKLY_TEMP";

  @Override public boolean onCreate() { return true; }

  private static File target(Context ctx, Uri uri) throws FileNotFoundException {
    List<String> parts = uri.getPathSegments();
    if (!(ctx.getPackageName() + ".session").equals(uri.getAuthority())
        || parts.size() != 2 || !parts.get(0).matches(ID))
      throw new FileNotFoundException();
    String name = parts.get(1);
    if (name.startsWith(".") || name.contains("/") || name.contains("\\")
        || name.isEmpty() || name.matches(".*\\p{Cntrl}.*"))
      throw new FileNotFoundException();
    File session = new File(new File(ctx.getCacheDir(), "dockly-play"), parts.get(0));
    return new File(new File(session, "rom"), name);
  }

  @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
    if (!"w".equals(mode)) throw new FileNotFoundException();
    File file = target(getContext(), uri);
    File dir = file.getParentFile();
    // A killed process cannot run onDestroy. Recover its private download on the next write.
    if (!RetroActivityFuture.isRunning) {
      File[] old = dir.getParentFile().getParentFile().listFiles();
      if (old != null) for (File session : old) {
        if (!session.getName().matches(ID)) continue;
        File[] files = new File(session, "rom").listFiles();
        if (files != null) for (File f : files) if (f.isFile()) discard(f);
      }
    }
    if (!dir.mkdirs()) throw new FileNotFoundException();
    return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_CREATE | ParcelFileDescriptor.MODE_WRITE_ONLY);
  }

  private static boolean discard(File file) {
    boolean removed = file.delete();
    File parent = file.getParentFile();
    parent.delete();
    parent.getParentFile().delete();
    return removed;
  }

  @Override public int delete(Uri uri, String where, String[] args) {
    try { return discard(target(getContext(), uri)) ? 1 : 0; }
    catch (IOException e) { return 0; }
  }

  static void finishSession(Context ctx, Intent intent) {
    String uri = intent.getStringExtra(EXTRA);
    if (uri != null) {
      try { discard(target(ctx, Uri.parse(uri))); }
      catch (IOException ignored) { }
    }
  }

  static boolean prepare(Context ctx, Intent intent) {
    try {
      String uri = intent.getStringExtra(EXTRA);
      if (uri != null) {
        File file = target(ctx, Uri.parse(uri));
        if (!file.isFile() || file.length() <= 0 || file.length() != intent.getLongExtra("DOCKLY_BYTES", -1))
          throw new IOException();
        intent.putExtra("ROM", file.getAbsolutePath());
      }
      String profile = intent.getStringExtra("DOCKLY_PROFILE");
      if (profile == null || profile.isEmpty()) return true;
      if (!profile.matches(ID)) throw new IOException();
      File root = new File(new File(ctx.getFilesDir(), "players"), profile);
      File saves = new File(root, "saves"), states = new File(root, "states");
      if ((!saves.isDirectory() && !saves.mkdirs()) || (!states.isDirectory() && !states.mkdirs()))
        throw new IOException();
      File config = new File(root, "retroarch.cfg");
      String settings = "savefile_directory = \"" + saves + "\"\n"
          + "savestate_directory = \"" + states + "\"\n"
          + "savefiles_in_content_dir = \"false\"\nsavestates_in_content_dir = \"false\"\n"
          + "config_save_on_exit = \"false\"\n";
      try (FileOutputStream out = new FileOutputStream(config)) {
        out.write(settings.getBytes(StandardCharsets.UTF_8));
      }
      intent.putExtra("CONFIGFILE", config.getAbsolutePath());
      return true;
    } catch (IOException e) {
      finishSession(ctx, intent);
      return false;
    }
  }

  @Override public String getType(Uri uri) { return "application/octet-stream"; }
  @Override public Cursor query(Uri uri, String[] p, String s, String[] a, String sort) { return null; }
  @Override public Uri insert(Uri uri, ContentValues values) { return null; }
  @Override public int update(Uri uri, ContentValues v, String s, String[] a) { return 0; }
}
