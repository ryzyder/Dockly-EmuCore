package com.retroarch.browser.retroactivity;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.DialogInterface;
import android.content.Intent;
import android.util.Log;
import android.widget.Button;

/**
 * Dockly EmuCore: confirmación nativa al salir (Select+Start o Atrás) y regreso a la zona Juegos.
 * Dockly manda en el intent un PendingIntent ("DOCKLY_RETURN") que reabre su pantalla de Juegos.
 */
final class DocklyQuit {
  private static final String TAG = "EmuCore";
  private static final String EXTRA_RETURN = "DOCKLY_RETURN";

  private static PendingIntent returnPi;
  private static AlertDialog dialog;

  private DocklyQuit() {}

  /** Guarda el PendingIntent de regreso (si el intent lo trae). */
  static void remember(Intent intent) {
    if (intent == null || !intent.hasExtra(EXTRA_RETURN)) return;
    try {
      returnPi = intent.getParcelableExtra(EXTRA_RETURN);
    } catch (Exception e) {
      returnPi = null;
    }
  }

  private static String str(Activity a, String name) {
    int id = a.getResources().getIdentifier(name, "string", a.getPackageName());
    return id != 0 ? a.getString(id) : name;
  }

  /** Muestra el diálogo (una sola vez). Devuelve true si la salida queda en manos del diálogo. */
  static boolean confirm(final Activity a) {
    a.runOnUiThread(new Runnable() {
      @Override
      public void run() {
        if (dialog != null && dialog.isShowing()) return;
        if (a.isFinishing()) return;
        AlertDialog.Builder b = new AlertDialog.Builder(a, android.R.style.Theme_Material_Dialog_Alert);
        b.setTitle(str(a, "emucore_quit_title"));
        b.setMessage(str(a, "emucore_quit_message"));
        b.setNegativeButton(str(a, "emucore_quit_no"), null);
        b.setPositiveButton(str(a, "emucore_quit_yes"), new DialogInterface.OnClickListener() {
          @Override
          public void onClick(DialogInterface d, int which) {
            exit(a);
          }
        });
        dialog = b.create();
        dialog.show();
        // El foco empieza en "Seguir jugando" para no salir sin querer.
        Button no = dialog.getButton(DialogInterface.BUTTON_NEGATIVE);
        if (no != null) no.requestFocus();
      }
    });
    return true;
  }

  private static void exit(Activity a) {
    PendingIntent pi = returnPi;
    returnPi = null;
    if (pi != null) {
      try {
        pi.send();
      } catch (Exception e) {
        Log.w(TAG, "No se pudo volver a Dockly: " + e);
      }
    }
    // La destrucción de la actividad cierra RetroArch (guarda y sale) sin volver a preguntar.
    a.finish();
  }
}
