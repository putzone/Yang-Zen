package com.putzone.yangzen.core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AchievementsTest {

    private Achievements.Achievement byKey(String key) {
        for (Achievements.Achievement a : Achievements.ALL) {
            if (a.key.equals(key)) return a;
        }
        fail("conquista desconhecida: " + key);
        return null;
    }

    @Test
    void ha23ConquistasE4Tabelas() {
        assertEquals(23, Achievements.ALL.length);
        assertEquals(4, Achievements.LEADERBOARDS.length);
    }

    @Test
    void progressoNovoSemConquistas() {
        Progress p = new Progress();
        assertTrue(Achievements.unlockedKeys(p,
                Achievements.LevelTotals.fromProgress(p)).isEmpty());
    }

    @Test
    void regrasBasicas() {
        Progress p = new Progress();
        p.completed[0] = true;
        p.fishLifetime = 100;
        p.dogsStomped = 25;
        p.nivelLimpo = true;
        Achievements.LevelTotals t = Achievements.LevelTotals.fromProgress(p);
        assertTrue(Achievements.isUnlocked(byKey("primeiro_salto"), p, t));
        assertTrue(Achievements.isUnlocked(byKey("primeiro_peixe"), p, t));
        assertTrue(Achievements.isUnlocked(byKey("cem_peixes"), p, t));
        assertFalse(Achievements.isUnlocked(byKey("quinhentos_peixes"), p, t));
        assertTrue(Achievements.isUnlocked(byKey("salta_caes"), p, t));
        assertTrue(Achievements.isUnlocked(byKey("nivel_limpo"), p, t));
        assertEquals(100, Achievements.stepsDone(byKey("mil_peixes"), p, t));
    }

    @Test
    void tresEstrelasEBlocoPerfeito() {
        Progress p = new Progress();
        for (int i = 0; i < 10; i++) p.stars[i] = 3;
        Achievements.LevelTotals t = Achievements.LevelTotals.fromProgress(p);
        assertEquals(10, t.threeStarLevels);
        assertTrue(t.anyBlockPerfect);
        assertTrue(Achievements.isUnlocked(byKey("bloco_perfeito"), p, t));
        assertTrue(Achievements.isUnlocked(byKey("dez_vezes_tres"), p, t));
        assertFalse(Achievements.isUnlocked(byKey("tudo_perfeito"), p, t));
    }

    @Test
    void regressoPrecisaDeOutroDia() {
        Progress p = new Progress();
        p.firstPlayedDay = 100;
        p.lastPlayedDay = 100;
        Achievements.LevelTotals t = Achievements.LevelTotals.fromProgress(p);
        assertFalse(Achievements.isUnlocked(byKey("regresso"), p, t));
        p.lastPlayedDay = 101;
        assertTrue(Achievements.isUnlocked(byKey("regresso"), p, t));
    }
}
