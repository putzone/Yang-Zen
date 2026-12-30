package com.putzone.yangzen.desktop;

import com.putzone.yangzen.core.Draw;
import com.putzone.yangzen.core.Game;
import com.putzone.yangzen.core.Input;
import com.putzone.yangzen.core.Renderer;
import com.putzone.yangzen.core.SoundEvent;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Painel do jogo no PC: teclado, rato, ciclo de atualização e desenho
 * escalado para a janela (mantém as proporções 960x540 com margens).
 *
 * Controlos: ← → andar, Espaço/↑ saltar (segurar = salto maior),
 * ↓ descer/queda rápida, P ou Esc pausa, Enter confirmar,
 * 1–9/0 escolher nível do bloco, F ecrã inteiro, M silenciar,
 * C modo foto (Enter guarda a foto, Esc sai).
 */
public class GamePanel extends JPanel {
    private final Game game;
    private final JFrame frame;
    private final Input input = new Input();
    private final SoundSynth sound = new SoundSynth();
    private final MusicPlayer music = new MusicPlayer();
    private final MusicPlayer ambience = new MusicPlayer(true);
    private boolean fullscreen = false;
    private long lastNanos = System.nanoTime();

    public GamePanel(Game game, JFrame frame) {
        this.game = game;
        this.frame = frame;
        setBackground(Color.BLACK);
        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { onKey(e.getKeyCode(), true); }
            @Override public void keyReleased(KeyEvent e) { onKey(e.getKeyCode(), false); }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                float[] v = toVirtual(e.getX(), e.getY());
                if (v == null) return;
                if (!game.onPointerDown(v[0], v[1]) && !game.settingsOpen) {
                    game.onTap(v[0], v[1]);
                } else if (game.settingsOpen && game.state == Game.State.PLAYING) {
                    game.state = Game.State.PAUSED;
                }
            }
            @Override public void mouseReleased(MouseEvent e) { game.onPointerUp(); }
        });
        addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                float[] v = toVirtual(e.getX(), e.getY());
                if (v != null) game.onPointerMove(v[0], v[1]);
            }
        });
    }

    public void start() {
        // ~60 atualizações por segundo, com passos de tempo reais.
        Timer timer = new Timer(16, e -> {
            long now = System.nanoTime();
            float dt = (now - lastNanos) / 1_000_000_000f;
            lastNanos = now;
            game.update(dt, input);
            drainSounds();
            music.update(game.musicTrack(), game.musicVolume());
            ambience.update(game.ambienceTrack(), game.ambienceVolume());
            repaint();
        });
        timer.start();
    }

    private void drainSounds() {
        float volume = game.progress.muted ? 0f : game.progress.soundVolume;
        for (SoundEvent event : game.soundEvents) {
            sound.play(event, volume, game.fishCombo);
        }
        game.soundEvents.clear();
    }

    private void onKey(int code, boolean pressed) {
        switch (code) {
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> input.left = pressed;
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> input.right = pressed;
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> input.down = pressed;
            case KeyEvent.VK_SPACE, KeyEvent.VK_UP, KeyEvent.VK_W -> {
                if (pressed && !input.jumpHeld) input.jumpPressed = true;
                input.jumpHeld = pressed;
            }
            case KeyEvent.VK_ENTER -> { if (pressed) input.confirmPressed = true; }
            case KeyEvent.VK_P -> { if (pressed) input.pausePressed = true; }
            case KeyEvent.VK_ESCAPE -> { if (pressed) input.backPressed = true; }
            case KeyEvent.VK_F -> { if (pressed) toggleFullscreen(); }
            case KeyEvent.VK_C -> { // modo foto
                if (pressed) {
                    if (game.photoMode) game.exitPhotoMode();
                    else game.enterPhotoMode();
                }
            }
            case KeyEvent.VK_M -> {
                if (pressed) {
                    game.progress.muted = !game.progress.muted;
                    if (game.listener != null) game.listener.onProgressChanged();
                }
            }
            default -> {
                // Teclas 1..9 e 0 escolhem o nível do bloco visível no menu.
                if (pressed && game.state == Game.State.MENU
                        && code >= KeyEvent.VK_0 && code <= KeyEvent.VK_9) {
                    int digit = code - KeyEvent.VK_0;
                    int pos = digit == 0 ? 9 : digit - 1;
                    game.selectLevel(game.menuBlock * 10 + pos);
                }
            }
        }
    }

    private void toggleFullscreen() {
        GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice();
        if (!fullscreen && device.isFullScreenSupported()) {
            frame.dispose();
            frame.setUndecorated(true);
            device.setFullScreenWindow(frame);
            fullscreen = true;
        } else if (fullscreen) {
            device.setFullScreenWindow(null);
            frame.dispose();
            frame.setUndecorated(false);
            frame.setSize(1067, 640);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            fullscreen = false;
        }
        requestFocusInWindow();
    }

    /** Converte píxeis da janela para coordenadas virtuais 960x540. */
    private float[] toVirtual(int px, int py) {
        double scale = Math.min((double) getWidth() / Draw.WIDTH,
                (double) getHeight() / Draw.HEIGHT);
        double offsetX = (getWidth() - Draw.WIDTH * scale) / 2;
        double offsetY = (getHeight() - Draw.HEIGHT * scale) / 2;
        float vx = (float) ((px - offsetX) / scale);
        float vy = (float) ((py - offsetY) / scale);
        if (vx < 0 || vy < 0 || vx > Draw.WIDTH || vy > Draw.HEIGHT) return null;
        return new float[]{vx, vy};
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        double scale = Math.min((double) getWidth() / Draw.WIDTH,
                (double) getHeight() / Draw.HEIGHT);
        g2.translate((getWidth() - Draw.WIDTH * scale) / 2,
                (getHeight() - Draw.HEIGHT * scale) / 2);
        g2.scale(scale, scale);
        Renderer.draw(game, new SwingDraw(g2));
        g2.dispose();
    }
}
