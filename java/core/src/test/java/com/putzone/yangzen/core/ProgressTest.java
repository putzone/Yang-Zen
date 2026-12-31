package com.putzone.yangzen.core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProgressTest {

    @Test
    void idaEVoltaMantemTudo() {
        Progress p = new Progress();
        p.completed[0] = true;
        p.completed[9] = true;
        p.bestFish[0] = 42;
        p.stars[0] = 3;
        p.bestScore[0] = 1234;
        p.musicVolume = 0.4f;
        p.soundVolume = 0.7f;
        p.muted = true;
        p.fishLifetime = 321;
        p.nivelLimpo = true;
        p.touchButtonScale = 1.2f;
        p.touchButtonOpacity = 0.8f;
        p.vibration = false;
        p.reducedMotion = true;

        Progress q = Progress.fromText(p.toText());
        assertTrue(q.completed[0]);
        assertTrue(q.completed[9]);
        assertEquals(42, q.bestFish[0]);
        assertEquals(3, q.stars[0]);
        assertEquals(1234, q.bestScore[0]);
        assertEquals(0.4f, q.musicVolume, 0.001f);
        assertEquals(0.7f, q.soundVolume, 0.001f);
        assertTrue(q.muted);
        assertEquals(321, q.fishLifetime);
        assertTrue(q.nivelLimpo);
        assertEquals(1.2f, q.touchButtonScale, 0.001f);
        assertEquals(0.8f, q.touchButtonOpacity, 0.001f);
        assertFalse(q.vibration);
        assertTrue(q.reducedMotion);
    }

    @Test
    void linhaCorruptaNaoApagaOResto() {
        String text = "yangzen-progresso-v1\n"
                + "nivel 0 1 10 2 500\n"
                + "nivel 1 lixo lixo lixo lixo\n"
                + "musica nao-e-numero\n"
                + "peixesTotal 77\n"
                + "linhaDesconhecida 123\n";
        Progress p = Progress.fromText(text);
        assertTrue(p.completed[0]);
        assertEquals(10, p.bestFish[0]);
        assertEquals(77, p.fishLifetime);
        assertEquals(1.0f, p.musicVolume, 0.001f); // valor por omissão mantido
    }

    @Test
    void valoresForaDeIntervaloSaoLimitados() {
        Progress p = Progress.fromText(
                "nivel 0 1 -5 9 -100\nmusica 7\nbotoesTamanho 99\nbotoesOpacidade -1\n");
        assertEquals(0, p.bestFish[0]);
        assertEquals(3, p.stars[0]);
        assertEquals(0, p.bestScore[0]);
        assertEquals(1.0f, p.musicVolume, 0.001f);
        assertEquals(1.3f, p.touchButtonScale, 0.001f);
        assertEquals(0.25f, p.touchButtonOpacity, 0.001f);
    }

    @Test
    void desbloqueiosPorBloco() {
        Progress p = new Progress();
        assertTrue(p.isUnlocked(0));
        assertFalse(p.isUnlocked(1));
        assertEquals(1, p.visibleBlocks());
        for (int i = 0; i < 10; i++) p.completed[i] = true;
        assertEquals(2, p.visibleBlocks());
        assertTrue(p.isUnlocked(10));
        for (int i = 10; i < 20; i++) p.completed[i] = true;
        assertEquals(3, p.visibleBlocks());
        assertEquals(20, p.highestUnlocked());
    }

    @Test
    void textoVazioDaProgressoNovo() {
        Progress p = Progress.fromText("");
        assertEquals(0, p.completedCount());
        assertEquals(1, p.visibleBlocks());
    }
}
