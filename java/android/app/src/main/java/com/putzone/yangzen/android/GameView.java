package com.putzone.yangzen.android;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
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
    private Thread thread;
    private volatile boolean running = false;
    private volatile boolean hostPaused = false;
    private boolean pausedByHost = false;

    // Botões táteis em coordenadas virtuais: {x, y, raio}
    private static final float[] BTN_LEFT = {84, 452, 52};
    private static final float[] BTN_RIGHT = {216, 452, 52};
    private static final float[] BTN_DOWN = {876, 452, 46};
    private static final float[] BTN_JUMP = {876, 336, 58};
    private static final float[] BTN_PAUSE = {480, 36, 30};

    public GameView(Context context, Game game) {
        super(context);
        this.game = game;
        getHolder().addCallback(this);
        setFocusable(true);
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
        try {
            if (thread != null) thread.join(500);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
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

    private void loop() {
        long last = System.nanoTime();
        while (running) {
            long now = System.nanoTime();
            float dt = (now - last) / 1_000_000_000f;
            last = now;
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
        drawButton(canvas, BTN_LEFT, "◀", input.left);
        drawButton(canvas, BTN_RIGHT, "▶", input.right);
        drawButton(canvas, BTN_DOWN, "▼", input.down);
        drawButton(canvas, BTN_JUMP, "⤒", input.jumpHeld);
        drawButton(canvas, BTN_PAUSE, "❚❚", false);
    }

    private void drawButton(Canvas canvas, float[] b, String label, boolean pressed) {
        buttonPaint.setStyle(Paint.Style.FILL);
        buttonPaint.setColor(pressed ? 0x88FFFFFF : 0x441A1A2E);
        canvas.drawCircle(b[0], b[1], b[2], buttonPaint);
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
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            int i = event.getActionIndex();
            float vx = (event.getX(i) - offsetX) / scale;
            float vy = (event.getY(i) - offsetY) / scale;
            synchronized (game) {
                if (game.photoMode) {
                    game.onTap(vx, vy);
                } else if (game.settingsOpen || game.onPointerDown(vx, vy)) {
                    if (game.settingsOpen && game.state == Game.State.PLAYING) {
                        game.state = Game.State.PAUSED;
                    }
                } else if (game.state != Game.State.PLAYING) {
                    game.onTap(vx, vy);
                } else if (inside(vx, vy, BTN_PAUSE)) {
                    input.pausePressed = true;
                } else if (inside(vx, vy, BTN_JUMP) && !input.jumpHeld) {
                    input.jumpPressed = true;
                }
            }
        }

        if (action == MotionEvent.ACTION_MOVE && game.settingsOpen) {
            float vx = (event.getX(0) - offsetX) / scale;
            float vy = (event.getY(0) - offsetY) / scale;
            synchronized (game) { game.onPointerMove(vx, vy); }
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            synchronized (game) { game.onPointerUp(); }
        }

        // Botões segurados: vale para todos os dedos pousados, por isso
        // dá para deslizar entre esquerda/direita sem levantar o dedo.
        boolean left = false, right = false, down = false, jump = false;
        if (action != MotionEvent.ACTION_UP && action != MotionEvent.ACTION_CANCEL) {
            for (int i = 0; i < event.getPointerCount(); i++) {
                if (action == MotionEvent.ACTION_POINTER_UP && i == event.getActionIndex()) continue;
                float vx = (event.getX(i) - offsetX) / scale;
                float vy = (event.getY(i) - offsetY) / scale;
                if (inside(vx, vy, BTN_LEFT)) left = true;
                if (inside(vx, vy, BTN_RIGHT)) right = true;
                if (inside(vx, vy, BTN_DOWN)) down = true;
                if (inside(vx, vy, BTN_JUMP)) jump = true;
            }
        }
        input.left = left;
        input.right = right;
        input.down = down;
        input.jumpHeld = jump;
        return true;
    }

    private static boolean inside(float x, float y, float[] button) {
        float dx = x - button[0];
        float dy = y - button[1];
        float r = button[2] * 1.25f; // área de toque um pouco maior que o desenho
        return dx * dx + dy * dy <= r * r;
    }
}
