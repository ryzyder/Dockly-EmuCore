package com.retroarch.browser.retroactivity;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Dockly EmuCore: copia el shader Zadark HD (incluido en el APK, assets/dockly/shaders)
 * a la carpeta privada de la app, donde RetroArch lo busca. No necesita permisos.
 * global.slangp es el preset que RetroArch carga solo al abrir un juego; apunta al modo activo.
 */
final class ShaderInstaller {
  private static final String TAG = "EmuCore";
  private static final String ASSET_DIR = "dockly/shaders";
  private static final String DEFAULT_MODE = "modo1";

  private ShaderInstaller() {}

  static void install(Context ctx, android.content.Intent intent) {
    try {
      File base = ctx.getExternalFilesDir(null);
      if (base == null) base = ctx.getFilesDir();
      File shaders = new File(base, "shaders");
      File stamp = new File(base, "shaders.version");
      File global = new File(base, "global.slangp");

      // Select (botón 109) + R2 (105) = siguiente modo del shader. Se aplica en cada arranque
      // porque RetroArch reescribe retroarch.cfg al salir.
      boolean strong = isStrongDevice(ctx);
      String player = intent.getStringExtra("DOCKLY_PROFILE");
      File config = player != null && player.matches("[a-f0-9]{32}")
          ? new File(new File(new File(ctx.getFilesDir(), "players"), player), "retroarch.cfg")
          : new File(base, "retroarch.cfg");
      applyConfig(config, new String[][] {
        {"autosave_interval", "5"},
        {"input_enable_hotkey_btn", "109"},
        {"input_shader_next_btn", "105"},
        {"input_exit_emulator_btn", "108"},   // Select+Start -> confirmar salida
        {"confirm_quit", "false"},             // sin el aviso "pulsa otra vez" de RetroArch
        {"video_driver", strong ? "vulkan" : "gl"},
        {"video_shader_enable", "true"},
        {"video_shader_dir", shaders.getPath()},
      });

      String ver = version(ctx);
      if (shaders.isDirectory() && global.isFile() && ver.equals(read(stamp))) return;

      copyDir(ctx, ASSET_DIR, shaders);
      // Se restablece el modo por defecto solo si no existe preset (o cambió la versión del shader).
      // Cajas modestas (32 bits o sin Vulkan): arranca sin shader; se activa con Select+R2.
      write(global, "#reference \"shaders/" + (strong ? DEFAULT_MODE : "modo0") + ".slangp\"\n");
      write(stamp, ver);
      Log.i(TAG, "Shader Zadark HD instalado (" + ver + ")");
    } catch (Exception e) {
      Log.e(TAG, "No se pudo instalar el shader: " + e);
    }
  }

  /** Vulkan declarado y CPU de 64 bits: aguanta el shader xBR desde el primer arranque. */
  private static boolean isStrongDevice(Context ctx) {
    boolean vulkan = ctx.getPackageManager().hasSystemFeature(
        android.content.pm.PackageManager.FEATURE_VULKAN_HARDWARE_VERSION);
    boolean is64 = android.os.Build.SUPPORTED_64_BIT_ABIS != null
        && android.os.Build.SUPPORTED_64_BIT_ABIS.length > 0;
    return vulkan && is64;
  }

  /** Fija claves en retroarch.cfg (lo crea si no existe; RetroArch rellena el resto con sus valores). */
  private static void applyConfig(File cfg, String[][] kv) throws Exception {
    StringBuilder out = new StringBuilder();
    java.util.HashSet<String> seen = new java.util.HashSet<String>();
    if (cfg.isFile()) {
      try (java.io.BufferedReader r = new java.io.BufferedReader(
               new java.io.InputStreamReader(new java.io.FileInputStream(cfg), "UTF-8"))) {
        String line;
        while ((line = r.readLine()) != null) {
          int eq = line.indexOf('=');
          String key = eq > 0 ? line.substring(0, eq).trim() : null;
          String val = null;
          for (String[] p : kv) if (p[0].equals(key)) val = p[1];
          if (val != null) { out.append(key).append(" = \"").append(val).append("\"\n"); seen.add(key); }
          else out.append(line).append('\n');
        }
      }
    }
    for (String[] p : kv)
      if (!seen.contains(p[0])) out.append(p[0]).append(" = \"").append(p[1]).append("\"\n");
    write(cfg, out.toString());
  }

  private static String version(Context ctx) throws Exception {
    PackageInfo pi = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
    return pi.versionName + "/" + pi.lastUpdateTime;
  }

  private static void copyDir(Context ctx, String assetPath, File dst) throws Exception {
    String[] names = ctx.getAssets().list(assetPath);
    if (names == null) return;
    if (names.length == 0) { copyFile(ctx, assetPath, dst); return; }
    dst.mkdirs();
    for (String n : names) copyDir(ctx, assetPath + "/" + n, new File(dst, n));
  }

  private static void copyFile(Context ctx, String assetPath, File dst) throws Exception {
    File tmp = new File(dst.getPath() + ".part");
    try (InputStream in = ctx.getAssets().open(assetPath);
         OutputStream out = new FileOutputStream(tmp)) {
      byte[] buf = new byte[16384];
      int n;
      while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
    }
    if (dst.exists()) dst.delete();
    if (!tmp.renameTo(dst)) throw new java.io.IOException("rename " + dst);
  }

  private static void write(File f, String s) throws Exception {
    try (OutputStream out = new FileOutputStream(f)) { out.write(s.getBytes("UTF-8")); }
  }

  private static String read(File f) {
    try (InputStream in = new java.io.FileInputStream(f)) {
      byte[] b = new byte[(int) Math.min(f.length(), 256)];
      int n = in.read(b);
      return new String(b, 0, Math.max(n, 0), "UTF-8");
    } catch (Exception e) { return ""; }
  }
}
