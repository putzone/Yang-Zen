package com.putzone.yangzen.android;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.Toast;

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
    private SharedPreferences prefs;
    private Progress progress;
    private GameView gameView;
    private long lastVolumeToastTime = 0;
    private static final long VOLUME_TOAST_DEBOUNCE_MS = 300;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // Ecrã horizontal: aproveitar também a área do recorte/notch.
            getWindow().getAttributes().layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        hideSystemBars();

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        progress = Progress.fromText(prefs.getString(KEY_PROGRESS, ""));
        game = new Game(progress);
        playGames = new PlayGamesBridge(this);

        game.listener = new Game.Listener() {
            @Override public void onProgressChanged() { saveProgress(prefs, progress); }
            @Override public void onLevelCompleted(int levelIndex) {
                saveProgress(prefs, progress);
                playGames.syncProgress(game);
            }
            @Override public boolean onShowAchievements() {
                return playGames.showAchievements();
            }
            @Override public boolean onShowLeaderboards() {
                return playGames.showLeaderboards();
            }
            @Override public String onPhotoRequested(boolean share) {
                return PhotoCapture.capture(MainActivity.this, game, share);
            }
        };

        // Gravar já: o construtor do Game atualizou ultimoDia, e a
        // conquista «regresso» depende disso mesmo sem jogar um nível.
        saveProgress(prefs, progress);
        gameView = new GameView(this, game);
        setContentView(gameView);
        playGames.signIn();
        playGames.syncProgress(game);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (prefs != null && progress != null) {
            saveProgress(prefs, progress);
        }
        if (gameView != null) {
            gameView.onHostPause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemBars();
        if (gameView != null) {
            gameView.onHostResume();
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // Reaplicar immersive mode após rotação/mudança de config
        hideSystemBars();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (prefs != null && progress != null) {
            saveProgress(prefs, progress);
        }
    }

    private void saveProgress(SharedPreferences prefs, Progress progress) {
        prefs.edit().putString(KEY_PROGRESS, progress.toText()).apply();
    }

    private void hideSystemBars() {
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.systemBars());
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }
    }

    @Override
    protected void onDestroy() {
        if (gameView != null) {
            gameView.release();
        }
        super.onDestroy();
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

    /**
     * As teclas de hardware de volume controlam o volume do jogo (música e
     * sons) com um toast na tela, em vez do volume do sistema.
     */
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN && gameView != null) {
            int key = event.getKeyCode();
            if (key == KeyEvent.KEYCODE_VOLUME_UP) {
                gameView.increaseVolume();
                showVolumeToast();
                return true;
            }
            if (key == KeyEvent.KEYCODE_VOLUME_DOWN) {
                gameView.decreaseVolume();
                showVolumeToast();
                return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    private void showVolumeToast() {
        long now = System.currentTimeMillis();
        if (now - lastVolumeToastTime < VOLUME_TOAST_DEBOUNCE_MS) return;
        lastVolumeToastTime = now;

        String text;
        if (gameView.isMuted()) {
            text = "Som: mudo";
        } else {
            int m = Math.round((gameView.getMusicVolume() + gameView.getSoundVolume()) / 2f * 100f);
            text = "Volume: " + m + "%";
        }
        Toast.makeText(MainActivity.this, text, Toast.LENGTH_SHORT).show();
    }
}
