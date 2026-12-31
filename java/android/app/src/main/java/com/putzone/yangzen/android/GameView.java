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

    private void loop() {
        long last = System.nanoTime();
        while (running) {
            long now = System.nanoTime();
            float dt = (now - last) / 1_000_000_000f;
            last = now;
            try {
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
            } catch (Exception e) {
                // Um erro num frame não pode matar a thread e congelar
                // o ecrã com os botões mortos. Registar e continuar.
                android.util.Log.e("YangZen", "Erro no ciclo do jogo", e);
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

    // Ícones desenhados com primitivas: não dependem de glifos da fonte
    // (setas/pausa em texto apareciam com caracteres estranhos).
    private static final int ICON_LEFT = 0, ICON_RIGHT = 1, ICON_DOWN = 2,
            ICON_JUMP = 3, ICON_PAUSE = 4;

    private void drawTouchButtons(Canvas canvas) {
        drawButton(canvas, BTN_LEFT, ICON_LEFT, input.left);
        drawButton(canvas, BTN_RIGHT, ICON_RIGHT, input.right);
        drawButton(canvas, BTN_DOWN, ICON_DOWN, input.down);
        drawButton(canvas, BTN_JUMP, ICON_JUMP, input.jumpHeld);
        drawButton(canvas, BTN_PAUSE, ICON_PAUSE, false);
    }

    private void drawButton(Canvas canvas, float[] b, int icon, boolean pressed) {
        float scale = game.progress.touchButtonScale;
        float opacity = game.progress.touchButtonOpacity;
        float r = b[2] * scale;
        int fillAlpha = (int) (0xFF * opacity * (pressed ? 0.85f : 0.55f));
        buttonPaint.setStyle(Paint.Style.FILL);
        buttonPaint.setColor(pressed
                ? (fillAlpha << 24) | 0xFFFFFF
                : (fillAlpha << 24) | 0x1A1A2E);
        canvas.drawCircle(b[0], b[1], r, buttonPaint);
        int iconAlpha = (int) (0xFF * Math.max(0.45f, opacity));
        buttonPaint.setColor((iconAlpha << 24) | 0xFFFFFF);
        float s = r * 0.42f; // meio-tamanho do ícone
        android.graphics.Path path = new android.graphics.Path();
        switch (icon) {
            case ICON_LEFT -> {
                path.moveTo(b[0] + s * 0.7f, b[1] - s);
                path.lineTo(b[0] - s * 0.8f, b[1]);
                path.lineTo(b[0] + s * 0.7f, b[1] + s);
                path.close();
                canvas.drawPath(path, buttonPaint);
            }
            case ICON_RIGHT -> {
                path.moveTo(b[0] - s * 0.7f, b[1] - s);
                path.lineTo(b[0] + s * 0.8f, b[1]);
                path.lineTo(b[0] - s * 0.7f, b[1] + s);
                path.close();
                canvas.drawPath(path, buttonPaint);
            }
            case ICON_DOWN -> {
                path.moveTo(b[0] - s, b[1] - s * 0.7f);
                path.lineTo(b[0] + s, b[1] - s * 0.7f);
                path.lineTo(b[0], b[1] + s * 0.8f);
                path.close();
                canvas.drawPath(path, buttonPaint);
            }
            case ICON_JUMP -> { // seta para cima com haste
                path.moveTo(b[0], b[1] - s);
                path.lineTo(b[0] + s * 0.85f, b[1] - s * 0.1f);
                path.lineTo(b[0] + s * 0.35f, b[1] - s * 0.1f);
                path.lineTo(b[0] + s * 0.35f, b[1] + s);
                path.lineTo(b[0] - s * 0.35f, b[1] + s);
                path.lineTo(b[0] - s * 0.35f, b[1] - s * 0.1f);
                path.lineTo(b[0] - s * 0.85f, b[1] - s * 0.1f);
                path.close();
                canvas.drawPath(path, buttonPaint);
            }
            default -> { // pausa: duas barrinhas
                float w = s * 0.42f, gap = s * 0.34f;
                canvas.drawRect(b[0] - gap - w, b[1] - s, b[0] - gap, b[1] + s, buttonPaint);
                canvas.drawRect(b[0] + gap, b[1] - s, b[0] + gap + w, b[1] + s, buttonPaint);
            }
        }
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
                } else if (game.onPointerDown(vx, vy) || game.settingsOpen) {
                    // onPointerDown primeiro: com as definições abertas, é
                    // ele que apanha os sliders e começa o arrastar.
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

    private boolean inside(float x, float y, float[] button) {
        float dx = x - button[0];
        float dy = y - button[1];
        // Área de toque um pouco maior que o desenho, e acompanha o
        // tamanho dos botões escolhido nas definições.
        float r = button[2] * game.progress.touchButtonScale * 1.25f;
        return dx * dx + dy * dy <= r * r;
    }
}
