package com.putzone.yangzen.core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LevelGeneratorTest {

    @Test
    void deterministico() {
        for (int i = 0; i < Progress.TOTAL_LEVELS; i++) {
            Level a = LevelGenerator.generate(i);
            Level b = LevelGenerator.generate(i);
            assertEquals(a.width, b.width, 0.001f);
            assertEquals(a.fish.size(), b.fish.size());
            assertEquals(a.dogs.size(), b.dogs.size());
            assertEquals(a.platforms.size(), b.platforms.size());
            assertEquals(a.fish.get(0).x, b.fish.get(0).x, 0.001f);
        }
    }

    @Test
    void limitesDosTrintaNiveis() {
        for (int i = 0; i < Progress.TOTAL_LEVELS; i++) {
            Level level = LevelGenerator.generate(i);
            assertEquals(i, level.index);
            assertTrue(level.width > 3000f, "nível curto demais: " + i);
            assertTrue(level.goalX < level.width);
            assertFalse(level.fish.isEmpty(), "sem peixes: " + i);
            assertNotNull(level.yarn);
            // Buracos entre troços de chão nunca passam ~150 px
            // (o salto completo atravessa ~300 px).
            float prevEnd = -1f;
            for (Level.Platform p : level.platforms) {
                if (!p.ground) continue;
                if (prevEnd >= 0) {
                    float gap = p.x - prevEnd;
                    assertTrue(gap <= 151f, "buraco grande no nível " + i + ": " + gap);
                }
                prevEnd = Math.max(prevEnd, p.x + p.w);
            }
            // Peixes dentro do nível.
            for (Level.Fish f : level.fish) {
                assertTrue(f.x >= 0 && f.x <= level.width);
            }
        }
    }

    @Test
    void dificuldadeRecomecaEmCadaBloco() {
        // Posição no bloco decide a dificuldade: nível 11 (índice 10)
        // volta a ser fácil como o nível 1 (índice 0).
        assertEquals("Fácil", LevelGenerator.generate(0).difficultyLabel());
        assertEquals("Fácil", LevelGenerator.generate(10).difficultyLabel());
        assertEquals("Difícil", LevelGenerator.generate(9).difficultyLabel());
        assertEquals("Difícil", LevelGenerator.generate(29).difficultyLabel());
    }
}
