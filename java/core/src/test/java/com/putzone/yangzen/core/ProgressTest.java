package com.putzone.yangzen.core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para a classe Progress.
 */
public class ProgressTest {

    @Test
    public void testNewProgressDefaults() {
        Progress p = new Progress();
        assertFalse(p.completed[0]);
        assertEquals(0, p.bestFish[0]);
        assertEquals(0, p.stars[0]);
        assertEquals(0, p.bestScore[0]);
        assertEquals(0, p.bestTime[0]);
        assertFalse(p.bestYarn[0]);
        assertEquals(1.0f, p.musicVolume);
        assertEquals(1.0f, p.soundVolume);
        assertFalse(p.muted);
        assertTrue(p.vibrationEnabled);
        assertTrue(p.assistEnabled);
    }

    @Test
    public void testIsUnlocked() {
        Progress p = new Progress();
        assertTrue(p.isUnlocked(0)); // primeiro nível sempre desbloqueado
        assertFalse(p.isUnlocked(1));
        p.completed[0] = true;
        assertTrue(p.isUnlocked(1));
    }

    @Test
    public void testRecordLevelResult() {
        Progress p = new Progress();
        boolean unlocked = p.recordLevelResult(0, 5, 3, 1000, 12000);
        assertTrue(unlocked);
        assertTrue(p.completed[0]);
        assertEquals(5, p.bestFish[0]);
        assertEquals(3, p.stars[0]);
        assertEquals(1000, p.bestScore[0]);
        assertEquals(12000, p.bestTime[0]);

        // Rejogar com melhor resultado
        unlocked = p.recordLevelResult(0, 7, 3, 1200, 11000);
        assertFalse(unlocked); // já estava desbloqueado
        assertEquals(7, p.bestFish[0]);
        assertEquals(3, p.stars[0]);
        assertEquals(1200, p.bestScore[0]);
        assertEquals(11000, p.bestTime[0]); // melhor tempo (menor)
    }

    @Test
    public void testRecordLevelResultWorseTimeIgnored() {
        Progress p = new Progress();
        p.recordLevelResult(0, 5, 3, 1000, 12000);
        p.recordLevelResult(0, 5, 3, 1000, 13000); // pior tempo
        assertEquals(12000, p.bestTime[0]); // mantém o melhor
    }

    @Test
    public void testSerializationRoundTrip() {
        Progress p = new Progress();
        p.completed[0] = true;
        p.bestFish[0] = 5;
        p.stars[0] = 3;
        p.bestScore[0] = 1000;
        p.bestTime[0] = 12000;
        p.bestYarn[0] = true;
        p.musicVolume = 0.5f;
        p.soundVolume = 0.8f;
        p.muted = true;
        p.vibrationEnabled = false;
        p.assistEnabled = false;
        p.fishLifetime = 100;
        p.dogsStomped = 10;
        p.cushionsUsed = 5;
        p.yarnsCollected = 3;
        p.firstPlayedDay = 100;
        p.lastPlayedDay = 200;
        p.nivelLimpo = true;
        p.blocoLimpo = false;
        p.semMolhar = true;
        p.intacta = false;

        String text = p.toText();
        Progress p2 = Progress.fromText(text);

        assertEquals(p.completed[0], p2.completed[0]);
        assertEquals(p.bestFish[0], p2.bestFish[0]);
        assertEquals(p.stars[0], p2.stars[0]);
        assertEquals(p.bestScore[0], p2.bestScore[0]);
        assertEquals(p.bestTime[0], p2.bestTime[0]);
        assertEquals(p.bestYarn[0], p2.bestYarn[0]);
        assertEquals(p.musicVolume, p2.musicVolume);
        assertEquals(p.soundVolume, p2.soundVolume);
        assertEquals(p.muted, p2.muted);
        assertEquals(p.vibrationEnabled, p2.vibrationEnabled);
        assertEquals(p.assistEnabled, p2.assistEnabled);
        assertEquals(p.fishLifetime, p2.fishLifetime);
        assertEquals(p.dogsStomped, p2.dogsStomped);
        assertEquals(p.cushionsUsed, p2.cushionsUsed);
        assertEquals(p.yarnsCollected, p2.yarnsCollected);
        assertEquals(p.firstPlayedDay, p2.firstPlayedDay);
        assertEquals(p.lastPlayedDay, p2.lastPlayedDay);
        assertEquals(p.nivelLimpo, p2.nivelLimpo);
        assertEquals(p.blocoLimpo, p2.blocoLimpo);
        assertEquals(p.semMolhar, p2.semMolhar);
        assertEquals(p.intacta, p2.intacta);
    }

    @Test
    public void testOldSaveWithoutBestTimeDefaultsToZero() {
        // Simula um save antigo sem linhas "tempo" e "novelo"
        String oldSave = "yangzen-progresso-v1\n" +
                "nivel 0 1 5 3 1000\n" +
                "musica 1.0\n" +
                "sons 1.0\n" +
                "silencio 0\n" +
                "vibracao 1\n" +
                "ajuda 1\n" +
                "peixesTotal 0\n" +
                "caesPisados 0\n" +
                "almofadas 0\n" +
                "novelos 0\n" +
                "primeiroDia 0\n" +
                "ultimoDia 0\n" +
                "nivelLimpo 0\n" +
                "blocoLimpo 0\n" +
                "semMolhar 0\n" +
                "intacta 0\n";

        Progress p = Progress.fromText(oldSave);
        assertTrue(p.completed[0]);
        assertEquals(0, p.bestTime[0]); // default para saves antigos
        assertFalse(p.bestYarn[0]); // default para saves antigos
        assertTrue(p.assistEnabled); // default true
    }

    @Test
    public void testVisibleBlocks() {
        Progress p = new Progress();
        assertEquals(1, p.visibleBlocks());
        p.completed[9] = true;
        assertEquals(2, p.visibleBlocks());
        p.completed[19] = true;
        assertEquals(3, p.visibleBlocks());
    }

    @Test
    public void testTotalBestTime() {
        Progress p = new Progress();
        p.bestTime[0] = 12000; // 2:00.00
        p.bestTime[1] = 18000; // 3:00.00
        assertEquals(30000, p.totalBestTime());
    }
}