package com.putzone.yangzen.desktop;

import com.putzone.yangzen.core.Game;
import com.putzone.yangzen.core.Progress;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Ponto de entrada da versão PC.
 *
 * Abre uma janela redimensionável (F alterna ecrã inteiro) e guarda o
 * progresso em ~/.yang-zen/progresso.txt, para continuares onde ficaste.
 */
public class Main {
    public static void main(String[] args) {
        Progress progress = loadProgress();
        Game game = new Game(progress);
        // Gravar já: o construtor do Game atualizou ultimoDia, e a
        // conquista «regresso» depende disso mesmo sem jogar um nível.
        saveProgress(progress);
        game.listener = new Game.Listener() {
            @Override public void onProgressChanged() { saveProgress(progress); }
            @Override public void onLevelCompleted(int levelIndex) { saveProgress(progress); }
            @Override public String onPhotoRequested(boolean share) {
                return PhotoCapture.capture(game, share);
            }
        };

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Yang Zen");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            GamePanel panel = new GamePanel(game, frame);
            frame.add(panel);
            frame.setSize(1067, 640);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            panel.requestFocusInWindow();
            panel.start();
        });
    }

    private static Path progressFile() {
        return Path.of(System.getProperty("user.home"), ".yang-zen", "progresso.txt");
    }

    private static Progress loadProgress() {
        try {
            Path file = progressFile();
            if (Files.exists(file)) {
                return Progress.fromText(Files.readString(file, StandardCharsets.UTF_8));
            }
        } catch (IOException ignored) {
            // Sem progresso legível: começa do zero.
        }
        return new Progress();
    }

    private static void saveProgress(Progress progress) {
        try {
            Path file = progressFile();
            Files.createDirectories(file.getParent());
            Files.writeString(file, progress.toText(), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // Se não der para gravar, o jogo continua na mesma.
        }
    }
}
