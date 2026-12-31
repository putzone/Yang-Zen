package com.putzone.yangzen.android;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import com.putzone.yangzen.core.Draw;
import com.putzone.yangzen.core.Game;
import com.putzone.yangzen.core.Renderer;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Captura do modo foto no Android.
 *
 * Renderiza a cena congelada a 1920x1080 (sem HUD nem barra de botões,
 * graças a Game.photoCapture) e guarda na galeria via MediaStore em
 * Pictures/YangZen. No Android 10+ isto não pede nenhuma permissão.
 * Em Android 7-9, sem permissão de armazenamento, guarda na pasta da
 * app. Partilhar usa o seletor normal do Android (ACTION_SEND).
 */
public class PhotoCapture {

    public static String capture(Activity activity, Game game, boolean share) {
        Bitmap bitmap = Bitmap.createBitmap(1920, 1080, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.scale(1920f / Draw.WIDTH, 1080f / Draw.HEIGHT);
        // Só a renderização precisa do cadeado do jogo; gravar o PNG
        // na galeria fica de fora para não bloquear desenho nem toques.
        synchronized (game) {
            game.photoCapture = true;
            try {
                Renderer.draw(game, new AndroidDraw(canvas));
            } finally {
                game.photoCapture = false;
            }
        }
        String name = "yang-zen-"
                + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date())
                + ".png";
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Uri uri = saveToGallery(activity, bitmap, name);
                if (uri == null) return null;
                if (share) shareImage(activity, uri, game);
                return share ? "A partilhar a foto da Yang…"
                             : "Foto guardada na galeria (Pictures/YangZen)";
            }
            File dir = activity.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            if (dir == null) return null;
            File file = new File(dir, name);
            try (OutputStream out = new FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            }
            return "Foto guardada na pasta da app";
        } catch (Exception e) {
            return null;
        } finally {
            bitmap.recycle();
        }
    }

    private static Uri saveToGallery(Activity activity, Bitmap bitmap, String name)
            throws Exception {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, name);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
        values.put(MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/YangZen");
        values.put(MediaStore.Images.Media.IS_PENDING, 1);
        Uri uri = activity.getContentResolver()
                .insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (uri == null) return null;
        try (OutputStream out = activity.getContentResolver().openOutputStream(uri)) {
            if (out == null || !bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                activity.getContentResolver().delete(uri, null, null);
                return null;
            }
        }
        values.clear();
        values.put(MediaStore.Images.Media.IS_PENDING, 0);
        activity.getContentResolver().update(uri, values, null, null);
        return uri;
    }

    private static void shareImage(Activity activity, Uri uri, Game game) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/png");
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        String levelName = game.level != null ? game.level.name : "";
        intent.putExtra(Intent.EXTRA_SUBJECT, "Yang Zen");
        intent.putExtra(Intent.EXTRA_TEXT,
                "A Yang no Yang Zen" + (levelName.isEmpty() ? "" : " — " + levelName)
                        + "! Um jogo PutZone. #YangZen #PutZone");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        activity.startActivity(Intent.createChooser(intent, "Partilhar foto da Yang"));
    }
}
