package com.putzone.yangzen.desktop;

import com.putzone.yangzen.core.Draw;
import com.putzone.yangzen.core.Game;
import com.putzone.yangzen.core.Renderer;

import javax.imageio.ImageIO;
import java.awt.Desktop;
import java.awt.Graphics2D;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Captura do modo foto no PC: rende a cena congelada a 1920x1080
 * (sem HUD nem barra de botões) e guarda PNG em ~/Pictures/YangZen.
 * "Partilhar" no PC abre a pasta das fotos para a enviares de onde
 * quiseres.
 */
public class PhotoCapture {

    public static String capture(Game game, boolean share) {
        BufferedImage image = new BufferedImage(1920, 1080, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.scale(1920.0 / Draw.WIDTH, 1080.0 / Draw.HEIGHT);
        game.photoCapture = true;
        try {
            Renderer.draw(game, new SwingDraw(g2));
        } finally {
            game.photoCapture = false;
            g2.dispose();
        }
        String name = "yang-zen-"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))
                + ".png";
        try {
            Path dir = Path.of(System.getProperty("user.home"), "Pictures", "YangZen");
            Files.createDirectories(dir);
            Path file = dir.resolve(name);
            ImageIO.write(image, "png", file.toFile());
            if (share) {
                // Texto de partilha pronto a colar onde a foto for enviada.
                try {
                    String levelName = game.level != null ? game.level.name : "";
                    String text = "A Yang no Yang Zen"
                            + (levelName.isEmpty() ? "" : " — " + levelName)
                            + "! Um jogo PutZone. #YangZen #PutZone";
                    Toolkit.getDefaultToolkit().getSystemClipboard()
                            .setContents(new StringSelection(text), null);
                } catch (Exception ignored) {
                    // Sem área de transferência: a foto ficou guardada na mesma.
                }
            }
            if (share && Desktop.isDesktopSupported()) {
                try {
                    Desktop.getDesktop().open(dir.toFile());
                } catch (Exception ignored) {
                    // Sem explorador de ficheiros: a foto ficou guardada na mesma.
                }
            }
            return share ? "Foto guardada — texto de partilha copiado"
                         : "Foto guardada em Pictures/YangZen";
        } catch (Exception e) {
            return null;
        }
    }
}
