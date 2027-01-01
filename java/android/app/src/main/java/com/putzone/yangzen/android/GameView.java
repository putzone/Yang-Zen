package com.putzone.yangzen.android;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import com.putzone.yangzen.core.Draw;
import com.putzone.yangzen.core.Game;
import com.putzone.yangzen.core.Input;
import com.putzone.yangzen.core.Renderer;
import com.putzone.yangzen.core.SoundEvent;

/**
 * Vista do jogo no Android: SurfaceView com uma thread de desenho,
 * controlos táteis grandes nas laterais inferiores e o mesmo desenho
 * do núcleo, escalado para o ecrã mantendo as proporções 960x540.
 */
public class GameView extends SurfaceView implements SurfaceHolder.Callback {
    private final Game game;
    private final Input input = new Input();
    private final SoundSynth sound = new SoundSynth();
    private final MusicPlayer music = new MusicPlayer();
    private final MusicPlayer ambience = new MusicPlayer(true);
    private final Paint buttonPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final AndroidDraw draw = new AndroidDraw(null);
    private final Vibrator vibrator;
    private final AudioManager audioManager;
    private Thread thread;
    private volatile boolean running = false;
    private volatile boolean hostPaused = false;
    private boolean audioFocusGranted = false;
    private boolean pausedByHost = false;

    // Estado pressionado dos botões táteis (feedback visual + vibração)
    private boolean btnLeftPressed, btnRightPressed, btnJumpPressed, btnPausePressed;

    // Botões táteis em coordenadas virtuais: {x, y, raio}
    private static final float[] BTN_LEFT = {84, 452, 52};
    private static final float[] BTN_RIGHT = {216, 452, 52};
    private static final float[] BTN_JUMP = {876, 396, 58};  // mais centrado verticalmente
    private static final float[] BTN_PAUSE = {480, 36, 30};

    public GameView(Context context, Game game) {
        super(context);
        this.game = game;
        vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        getHolder().addCallback(this);
        setFocusable(true);
        requestAudioFocus();
    }

    @Override public void surfaceCreated(SurfaceHolder holder) {
        running = true;
        thread = new Thread(this::loop, "yang-zen-jogo");
        thread.start();
    }

    @Override public void surfaceChanged(SurfaceHolder holder, int format, int w, int h) { }

    @Override public void surfaceDestroyed(SurfaceHolder holder) {
        running = false;
        music.stop();
        ambience.stop();
        abandonAudioFocus();
        try {
            if (thread != null) thread.join(500);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    /** Pede foco de áudio para o canal de jogo (respeita o volume do sistema). */
    private void requestAudioFocus() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                AudioAttributes attrs = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build();
                AudioFocusRequest request = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                        .setAudioAttributes(attrs)
                        .setOnAudioFocusChangeListener(this::onAudioFocusChange)
                        .build();
                int result = audioManager.requestAudioFocus(request);
                audioFocusGranted = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
            } else {
                int result = audioManager.requestAudioFocus(
                        new AudioManager.OnAudioFocusChangeListener() {
                            @Override public void onAudioFocusChange(int focusChange) {
                                onAudioFocusChange(focusChange);
                            }
                        },
                        AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
                audioFocusGranted = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
            }
        } catch (Exception ignored) {
            audioFocusGranted = false;
        }
    }

    private void abandonAudioFocus() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioManager.abandonAudioFocusRequest(null);
            } else {
                audioManager.abandonAudioFocus(null);
            }
        } catch (Exception ignored) {
        }
        audioFocusGranted = false;
    }

    /**
     * Reage a mudanças de foco de áudio (chamada, alarme, outra app a tocar som).
     * Pausa/retoma a música e o ambiente sem bloquear a thread de desenho.
     */
    private void onAudioFocusChange(int focusChange) {
        switch (focusChange) {
            case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT:
            case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK:
                music.pause();
                ambience.pause();
                break;
            case AudioManager.AUDIOFOCUS_LOSS:
                music.stop();
                ambience.stop();
                break;
            case AudioManager.AUDIOFOCUS_GAIN:
                // O loop de jogo chama music.update/ambience.update a cada frame,
                // que retoma a reprodução quando o foco voltar.
                break;
        }
    }

    public void onHostPause() {
        hostPaused = true;
        synchronized (game) {
            if (game.state == Game.State.PLAYING && !game.photoMode) {
                game.state = Game.State.PAUSED;
                pausedByHost = true;
            }
            input.left = false;
            input.right = false;
            input.down = false;
            input.jumpHeld = false;
            input.jumpPressed = false;
            input.confirmPressed = false;
            input.pausePressed = false;
            input.backPressed = false;
        }
        music.stop();
        ambience.stop();
    }

    public void onHostResume() {
        hostPaused = false;
    }

    /** Liberta o áudio quando a Activity é destruída de vez. */
    public void release() {
        abandonAudioFocus();
        music.stop();
        ambience.stop();
        sound.release();
    }

    /** Aumenta o volume do jogo (música e sons) e retira o mudo. */
    public void increaseVolume() {
        synchronized (game) {
            if (game.progress.muted) game.progress.muted = false;
            game.progress.musicVolume = Math.min(1f, game.progress.musicVolume + 0.1f);
            game.progress.soundVolume = Math.min(1f, game.progress.soundVolume + 0.1f);
            if (game.listener != null) game.listener.onProgressChanged();
        }
    }

    /** Diminui o volume do jogo (música e sons). */
    public void decreaseVolume() {
        synchronized (game) {
            game.progress.musicVolume = Math.max(0f, game.progress.musicVolume - 0.1f);
            game.progress.soundVolume = Math.max(0f, game.progress.soundVolume - 0.1f);
            if (game.listener != null) game.listener.onProgressChanged();
        }
    }

    public float getMusicVolume() {
        synchronized (game) { return game.progress.musicVolume; }
    }

    public float getSoundVolume() {
        synchronized (game) { return game.progress.soundVolume; }
    }

    public boolean isMuted() {
        synchronized (game) { return game.progress.muted; }
    }

    private void loop() {
        long last = System.nanoTime();
        while (running) {
            long now = System.nanoTime();
            float dt = (now - last) / 1_000_000_000f;
            last = now;
            if (dt > 0.25f) dt = 0.25f; // evita saltar demasiado ao retomar do background
            if (hostPaused) {
                try {
                    Thread.sleep(50);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                    return;
                }
                continue;
            }
            synchronized (game) {
                game.update(dt, input);
                drainSounds();
                music.update(game.musicTrack(), game.musicVolume());
                ambience.update(game.ambienceTrack(), game.ambienceVolume());
            }
            Canvas canvas = getHolder().lockCanvas();
            if (canvas != null) {
                try {
                    drawFrame(canvas);
                } finally {
                    getHolder().unlockCanvasAndPost(canvas);
                }
            }
            try {
                Thread.sleep(8);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private void drainSounds() {
        float volume = game.progress.muted ? 0f : game.progress.soundVolume;
        for (SoundEvent event : game.soundEvents) {
            sound.play(event, volume, game.fishCombo);
        }
        game.soundEvents.clear();
    }

    private float scale() {
        return Math.min((float) getWidth() / Draw.WIDTH, (float) getHeight() / Draw.HEIGHT);
    }

    private void drawFrame(Canvas canvas) {
        canvas.drawColor(Color.BLACK);
        float scale = scale();
        canvas.save();
        canvas.translate((getWidth() - Draw.WIDTH * scale) / 2f,
                (getHeight() - Draw.HEIGHT * scale) / 2f);
        canvas.scale(scale, scale);
        synchronized (game) {
            draw.setCanvas(canvas);
            Renderer.draw(game, draw);
            if (game.state == Game.State.PLAYING && !game.photoMode) drawTouchButtons(canvas);
        }
        canvas.restore();
    }

    private void drawTouchButtons(Canvas canvas) {
        drawButton(canvas, BTN_LEFT, "◀", btnLeftPressed);
        drawButton(canvas, BTN_RIGHT, "▶", btnRightPressed);
        drawButton(canvas, BTN_JUMP, "⤒", btnJumpPressed);
        drawButton(canvas, BTN_PAUSE, "❚❚", btnPausePressed);
    }

    private void drawButton(Canvas canvas, float[] b, String label, boolean pressed) {
        float r = pressed ? b[2] * 0.82f : b[2];
        float cx = b[0], cy = b[1];
        if (pressed) {
            cx = b[0] + (b[2] - r) / 2f;
            cy = b[1] + (b[2] - r) / 2f;
        }
        buttonPaint.setStyle(Paint.Style.FILL);
        buttonPaint.setColor(pressed ? 0xAAFFFFFF : 0x441A1A2E);
        canvas.drawCircle(cx, cy, r, buttonPaint);
        buttonPaint.setColor(0xFFFFFFFF);
        buttonPaint.setTextSize(b[2] * 0.72f);
        buttonPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(label, b[0], b[1] + b[2] * 0.26f, buttonPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float scale = scale();
        float offsetX = (getWidth() - Draw.WIDTH * scale) / 2f;
        float offsetY = (getHeight() - Draw.HEIGHT * scale) / 2f;

        int action = event.getActionMasked();
        int actionIndex = event.getActionIndex();

        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            float vx = (event.getX(actionIndex) - offsetX) / scale;
            float vy = (event.getY(actionIndex) - offsetY) / scale;
            boolean tappedButton = false;
            synchronized (game) {
                if (game.photoMode) {
                    game.onTap(vx, vy);
                } else {
                    // Sempre chamar onPointerDown quando settingsOpen para sliders/botões funcionarem
                    boolean consumed = game.onPointerDown(vx, vy);
                    if (game.settingsOpen && game.state == Game.State.PLAYING) {
                        game.state = Game.State.PAUSED;
                    }
                    if (!consumed && game.state != Game.State.PLAYING) {
                        game.onTap(vx, vy);
                    } else if (!consumed && inside(vx, vy, BTN_PAUSE)) {
                        input.pausePressed = true;
                        btnPausePressed = true;
                        tappedButton = true;
                    } else if (!consumed && inside(vx, vy, BTN_JUMP) && !input.jumpHeld) {
                        input.jumpPressed = true;
                        btnJumpPressed = true;
                        tappedButton = true;
                    }
                }
            }
            if (tappedButton && vibrator != null) vibrate(12f);
        }

        // ACTION_MOVE: processar o primeiro pointer que estiver sobre a área (para sliders)
        if (action == MotionEvent.ACTION_MOVE) {
            int pointerCount = event.getPointerCount();
            for (int i = 0; i < pointerCount; i++) {
                float vx = (event.getX(i) - offsetX) / scale;
                float vy = (event.getY(i) - offsetY) / scale;
                synchronized (game) { game.onPointerMove(vx, vy); }
                break; // um pointer chega para mover slider
            }
        }

        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP || action == MotionEvent.ACTION_CANCEL) {
            btnPausePressed = false;
            synchronized (game) { game.onPointerUp(); }
        }

        // Botões segurados: reavaliar com base em todos os dedos atualmente
        // no ecrã (ignorando o dedo que acabou de levantar, se houver).
        // Dá para deslizar entre esquerda/direita sem levantar o dedo.
        btnLeftPressed = false;
        btnRightPressed = false;
        btnJumpPressed = false;
        boolean left = false, right = false, down = false, jump = false;
        int skip = (action == MotionEvent.ACTION_POINTER_UP) ? actionIndex : -1;
        for (int i = 0; i < event.getPointerCount(); i++) {
            if (i == skip) continue;
            float vx = (event.getX(i) - offsetX) / scale;
            float vy = (event.getY(i) - offsetY) / scale;
            if (inside(vx, vy, BTN_LEFT)) { left = true; btnLeftPressed = true; }
            if (inside(vx, vy, BTN_RIGHT)) { right = true; btnRightPressed = true; }
            if (inside(vx, vy, BTN_JUMP)) { jump = true; btnJumpPressed = true; }
        }
        input.left = left;
        input.right = right;
        input.down = down;
        input.jumpHeld = jump;
        return true;
    }

    private void vibrate(float milliseconds) {
        if (vibrator == null) return;
        synchronized (game) {
            if (!game.progress.vibrationEnabled) return;
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot((long) milliseconds,
                        VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate((long) milliseconds);
            }
        } catch (Exception ignored) {
        }
    }

    private static boolean inside(float x, float y, float[] button) {
        float dx = x - button[0];
        float dy = y - button[1];
        float r = button[2] * 1.0f; // área de toque = raio visual (sem margem extra)
        return dx * dx + dy * dy <= r * r;
    }
}
