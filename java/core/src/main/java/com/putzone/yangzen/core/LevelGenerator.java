package com.putzone.yangzen.core;

import java.util.Random;

/**
 * Constrói os 30 níveis por código, sempre iguais (semente fixa por nível).
 *
 * A dificuldade funciona em ciclos de 10: a posição no bloco
 * (0 = primeiro nível do bloco, 9 = último) decide o comprimento,
 * a largura dos buracos e das poças, o tamanho das plataformas,
 * quantos cães há e a que velocidade andam. O nível 11 volta a ser
 * fácil, como o 1, e sobe outra vez até ao 20. E assim em diante.
 *
 * Regras de segurança do desenho, para todos os saltos serem fazíveis:
 * buracos no máximo ~150 px (o salto completo atravessa ~300 px),
 * cães/poças/almofadas/bandeiras sempre sobre chão sólido e sem
 * sobreposição almofada-poça.
 */
public class LevelGenerator {

    public static Level generate(int index) {
        int p = index % Progress.BLOCK_SIZE; // posição no bloco: 0..9
        Random rng = new Random(1234567L + index * 98765L);

        // Parâmetros de dificuldade conforme a posição no bloco.
        int segments = 9 + p / 4;                    // troços de chão: 9..11
        float gapMax = 105 + p * 4.5f;               // buracos: 105..150 (um pouco menor no início)
        float platformW = 152 - p * 4.5f;            // plataformas: 152..112
        int dogCount = 5 + p / 2;                    // cães: 5..9
        float dogSpeed = 64 + p * 7f;                // velocidade: 64..127 (arranque mais suave)
        int puddleCount = 5 + p / 2;                 // poças: 5..9
        float puddleW = 88 + p * 3.8f;               // largura: 88..122
        int movingCount = p < 3 ? 0 : (p - 1) / 2;   // plataformas móveis: 0..4

        float segmentW = 720f;
        float width = segments * segmentW + 600f;
        float goalX = width - 260f;

        Level level = new Level(index, Themes.levelName(index), index % Themes.ALL.length, width, goalX);

        // Chão em troços, com buracos entre eles (nunca no primeiro nem no último).
        float x = 0f;
        float[] groundStarts = new float[segments];
        float[] groundEnds = new float[segments];
        for (int s = 0; s < segments; s++) {
            float gap = (s == 0) ? 0f : 90f + rng.nextFloat() * (gapMax - 90f);
            x += gap;
            float w = (s == segments - 1) ? (width - x) : segmentW;
            level.platforms.add(new Level.Platform(x, Level.GROUND_Y, w, 120f, true));
            groundStarts[s] = x;
            groundEnds[s] = x + w;
            x += w;
        }

        // Plataformas flutuantes sobre cada troço, com peixes por cima.
        for (int s = 1; s < segments; s++) {
            float px = groundStarts[s] + 120f + rng.nextFloat() * 260f;
            float py = Level.GROUND_Y - 120f - rng.nextFloat() * 60f;
            Level.Platform plat = new Level.Platform(px, py, platformW, 22f, false);
            // Plataformas desmoronáveis: só nos níveis difíceis de cada bloco (p >= 6),
            // caem ~0.6s depois de pisadas. Nunca são móveis.
            if (p >= 6 && !plat.moving && rng.nextFloat() < 0.35f) {
                plat.crumbling = true;
                plat.crumbleTimer = 0.6f; // tempo total até cair, reiniciado ao pisar
            }
            if (movingCount > 0 && s % 3 == 0) {
                plat.moving = true;
                plat.moveRange = 90f + p * 6f;
                plat.moveSpeed = 0.7f + p * 0.08f;
                plat.phase = rng.nextFloat() * 6.28f;
                movingCount--;
            }
            level.platforms.add(plat);
            // Arco de peixes sobre a plataforma.
            for (int f = 0; f < 2; f++) {
                level.fish.add(new Level.Fish(px + 30f + f * (platformW - 60f), py - 42f));
            }
        }

        // Peixes em linhas e arcos sobre o chão (42 a 49 por nível).
        for (int s = 0; s < segments; s++) {
            float base = groundStarts[s] + 90f;
            for (int f = 0; f < 3; f++) {
                float fx = base + f * 64f;
                if (fx < groundEnds[s] - 60f) {
                    float fy = Level.GROUND_Y - 70f - (f % 2) * 46f;
                    level.fish.add(new Level.Fish(fx, fy));
                }
            }
        }

        // Cães a patrulhar troços do meio, longe das bordas.
        for (int d = 0; d < dogCount; d++) {
            int s = 1 + (d * (segments - 2)) / Math.max(1, dogCount);
            float minX = groundStarts[s] + 160f;
            float maxX = groundEnds[s] - 160f;
            if (maxX <= minX) continue;
            float dx = minX + rng.nextFloat() * (maxX - minX);
            level.dogs.add(new Level.Dog(dx, minX, maxX, dogSpeed * (0.85f + rng.nextFloat() * 0.3f)));
        }

        // Poças sobre o chão, afastadas do início de cada troço.
        for (int i = 0; i < puddleCount; i++) {
            int s = 1 + (i * (segments - 2)) / Math.max(1, puddleCount);
            float px = groundStarts[s] + 300f + rng.nextFloat() * 180f;
            if (px + puddleW < groundEnds[s] - 80f) {
                level.puddles.add(new Level.Puddle(px, puddleW));
            }
        }

        // Almofadas/molas: 3 a 5, nunca em cima de poças.
        int cushions = 3 + p / 4;
        for (int i = 0; i < cushions; i++) {
            int s = 1 + (i * (segments - 2)) / Math.max(1, cushions);
            float cx = groundStarts[s] + 520f;
            boolean overPuddle = false;
            for (Level.Puddle pud : level.puddles) {
                if (cx > pud.x - 50f && cx < pud.x + pud.w + 50f) overPuddle = true;
            }
            if (!overPuddle && cx < groundEnds[s] - 80f) {
                level.cushions.add(new Level.Cushion(cx));
            }
        }

        // Pontos de controlo ao longo do caminho.
        for (int s = 2; s < segments; s += 2) {
            level.checkpoints.add(new Level.Checkpoint(groundStarts[s] + 70f));
        }

        // Um novelo de vida extra, alto, a meio do nível.
        int mid = segments / 2;
        level.yarn = new Level.Yarn(groundStarts[mid] + 360f, Level.GROUND_Y - 210f);

        return level;
    }
}
