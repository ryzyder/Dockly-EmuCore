package com.retroarch.browser.retroactivity;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Dockly EmuCore: si el extra "ROM" es un content:// (Dockly lo entrega así), copia el juego a la caché
 * de EmuCore y reescribe el extra con la ruta local. Así no hace falta ningún permiso de almacenamiento
 * (Android 11+ no deja leer Android/data de otra app ni con "todos los archivos").
 */
final class RomResolver {
  private static final String TAG = "EmuCore";

  private RomResolver() { }

  /** purge = al arrancar el proceso: borra copias anteriores. En onNewIntent no se borra nada (el juego actual las usa). */
  static void resolve(Context ctx, Intent intent, boolean purge) {
    if (intent == null) return;
    String rom = intent.getStringExtra("ROM");
    if (rom == null || !rom.startsWith("content://")) return;

    try {
      Uri uri = Uri.parse(rom);
      String name = null;
      long size = -1;
      try (Cursor c = ctx.getContentResolver().query(uri,
          new String[] { OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE }, null, null, null)) {
        if (c != null && c.moveToFirst()) {
          name = c.getString(0);
          if (!c.isNull(1)) size = c.getLong(1);
        }
      } catch (Exception ignored) { }
      if (name == null || name.isEmpty()) {
        name = uri.getLastPathSegment();
        if (name == null || name.isEmpty()) name = "juego.bin";
      }
      name = name.replaceAll("[\\\\/:*?\"<>|]", "_");

      File dir = new File(ctx.getCacheDir(), "rom");
      dir.mkdirs();
      File target = new File(dir, name);

      if (purge) {
        File[] old = dir.listFiles();
        if (old != null) for (File f : old) if (!f.equals(target)) f.delete();
      }

      if (!(target.isFile() && size >= 0 && target.length() == size)) {
        long t0 = System.currentTimeMillis();
        File tmp = new File(dir, name + ".part");
        try (InputStream in = ctx.getContentResolver().openInputStream(uri);
             FileOutputStream out = new FileOutputStream(tmp)) {
          if (in == null) throw new java.io.FileNotFoundException(rom);
          byte[] buf = new byte[1 << 16];
          int n;
          while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        }
        if (target.exists()) target.delete();
        if (!tmp.renameTo(target)) throw new java.io.IOException("renameTo failed");
        Log.i(TAG, "ROM copiada a la caché (" + target.length() + " bytes, " + (System.currentTimeMillis() - t0) + " ms): " + target);
      }
      intent.putExtra("ROM", target.getAbsolutePath());
    } catch (Exception e) {
      Log.e(TAG, "No se pudo copiar la ROM desde " + rom, e);
    }
  }
}
