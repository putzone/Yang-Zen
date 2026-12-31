package com.putzone.yangzen.android;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;

import com.putzone.yangzen.core.Game;
import com.putzone.yangzen.core.Progress;

/**
 * Activity principal: ecrã inteiro horizontal, progresso guardado em
 * SharedPreferences e ponte Play Games preparada.
 */
public class MainActivity extends Activity {
    private static final String PREFS = "yang-zen";
    private static final String KEY_PROGRESS = "progresso";

    private Game game;
    private PlayGamesBridge playGames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        hideSystemBars();

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        Progress progress = Progress.fromText(prefs.getString(KEY_PROGRESS, ""));
        game = new Game(progress);
        playGames = new PlayGamesBridge(this);

        game.listener = new Game.Listener() {
            @Override public void onProgressChanged() { saveProgress(prefs, progress); }
            @Override public void onLevelCompleted(int levelIndex) {
                saveProgress(prefs, progress);
                playGames.syncProgress(game);
            }
            @Override public void onFishCaught() {
                // Toque curto de vibração ao apanhar peixe (definição no jogo).
                try {
                    Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
                    if (vibrator == null || !vibrator.hasVibrator()) return;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator.vibrate(VibrationEffect.createOneShot(
                                35, VibrationEffect.DEFAULT_AMPLITUDE));
                    } else {
                        vibrator.vibrate(35);
                    }
                } catch (Exception ignored) {
                    // Sem vibração: o jogo continua na mesma.
                }
            }
            @Override public boolean onShowAchievements() {
                return playGames.showAchievements();
            }
            @Override public boolean onShowLeaderboards() {
                return playGames.showLeaderboards();
            }
            @Override public String onPhotoRequested(boolean share) {
                // Fora da thread principal: a captura é pesada e não pode
                // bloquear os toques nos botões do modo foto.
                new Thread(() -> {
                    String message =
                            PhotoCapture.capture(MainActivity.this, game, share);
                    synchronized (game) {
                        game.toast = message != null ? message
                                : "Não foi possível guardar a foto.";
                        game.toastTimer = 2.8f;
                    }
                }, "yang-zen-foto").start();
                return share ? "A preparar a foto para partilhar…"
                             : "A guardar a foto…";
            }
        };

        // Gravar já: o construtor do Game atualizou ultimoDia, e a
        // conquista «regresso» depende disso mesmo sem jogar um nível.
        saveProgress(prefs, progress);
        setContentView(new GameView(this, game));
        playGames.signIn();
        playGames.syncProgress(game);
    }

    private void saveProgress(SharedPreferences prefs, Progress progress) {
        prefs.edit().putString(KEY_PROGRESS, progress.toText()).apply();
    }

    private void hideSystemBars() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemBars();
    }

    @Override
    public void onBackPressed() {
        // No menu, o botão voltar sai; durante o jogo, volta ao menu/pausa.
        if (game != null && game.photoMode) {
            synchronized (game) { game.exitPhotoMode(); }
        } else if (game != null && game.settingsOpen) {
            synchronized (game) {
                game.settingsOpen = false;
                game.confirmResetProgress = false;
            }
        } else if (game != null && game.state != Game.State.MENU) {
            synchronized (game) {
                game.state = (game.state == Game.State.PLAYING)
                        ? Game.State.PAUSED : Game.State.MENU;
            }
        } else {
            super.onBackPressed();
        }
    }
}
