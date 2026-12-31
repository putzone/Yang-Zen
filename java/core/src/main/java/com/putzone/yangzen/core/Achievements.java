package com.putzone.yangzen.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Conquistas do Yang Zen (as 23 de CONQUISTAS.md).
 *
 * O núcleo sabe quais estão cumpridas a partir do Progress. No Android,
 * a ponte Play Games envia-as para a Google com os IDs reais da Play
 * Console. No PC, servem de lista de objetivos.
 */
public class Achievements {

    public static class Achievement {
        public final String key;   // chave interna, ex.: "primeiro_salto"
        public final String name;
        public final int points;
        public final boolean incremental;
        public final int steps;    // passos para incrementais (1 = normal)

        Achievement(String key, String name, int points, boolean incremental, int steps) {
            this.key = key; this.name = name; this.points = points;
            this.incremental = incremental; this.steps = steps;
        }
    }

    public static final Achievement[] ALL = {
        new Achievement("primeiro_salto", "Primeiro salto", 5, false, 1),
        new Achievement("patinhas_no_jardim", "Patinhas no jardim", 10, false, 1),
        new Achievement("bloco_1_completo", "Primeiro bloco completo", 25, false, 1),
        new Achievement("meio_caminho", "Meio caminho andado", 15, false, 1),
        new Achievement("bloco_2_completo", "Segundo bloco completo", 50, false, 1),
        new Achievement("quase_la", "Quase lá, Yang", 25, false, 1),
        new Achievement("yang_zen_completo", "Yang Zen", 100, false, 1),
        new Achievement("primeiro_peixe", "Primeiro peixe", 5, true, 1),
        new Achievement("cem_peixes", "Cem peixes", 15, true, 100),
        new Achievement("quinhentos_peixes", "Banquete de peixes", 40, true, 500),
        new Achievement("mil_peixes", "Mil peixes", 75, true, 1000),
        new Achievement("nivel_limpo", "Nível limpo", 20, false, 1),
        new Achievement("bloco_limpo", "Bloco limpo", 60, false, 1),
        new Achievement("tres_estrelas", "Três estrelas", 10, false, 1),
        new Achievement("dez_vezes_tres", "Brilho constante", 40, true, 10),
        new Achievement("bloco_perfeito", "Bloco perfeito", 75, false, 1),
        new Achievement("tudo_perfeito", "Zen perfeito", 150, false, 1),
        new Achievement("salta_caes", "Salta-cães", 15, true, 25),
        new Achievement("sem_molhar", "Sem molhar as patinhas", 15, false, 1),
        new Achievement("intacta", "Intacta", 20, false, 1),
        new Achievement("sete_vidas", "Sete vidas", 5, false, 1),
        new Achievement("mola_zen", "Mola zen", 10, true, 50),
        new Achievement("regresso", "De volta ao jardim", 5, false, 1),
    };

    /** Tabelas de classificação (leaderboards). */
    public static final String[] LEADERBOARDS = {
        "peixes_totais", "estrelas_totais", "niveis_completos", "pontos_totais"
    };

    /** Quantos passos o jogador já tem numa conquista incremental. */
    public static int stepsDone(Achievement a, Progress p, LevelTotals totals) {
        switch (a.key) {
            case "primeiro_peixe": case "cem_peixes":
            case "quinhentos_peixes": case "mil_peixes":
                return p.fishLifetime;
            case "dez_vezes_tres": return totals.threeStarLevels;
            case "salta_caes": return p.dogsStomped;
            case "mola_zen": return p.cushionsUsed;
            default: return isUnlocked(a, p, totals) ? 1 : 0;
        }
    }

    public static boolean isUnlocked(Achievement a, Progress p, LevelTotals totals) {
        switch (a.key) {
            case "primeiro_salto": return p.completed[0];
            case "patinhas_no_jardim": return p.completed[4];
            case "bloco_1_completo": return p.completed[9];
            case "meio_caminho": return p.completed[14];
            case "bloco_2_completo": return p.completed[19];
            case "quase_la": return p.completed[24];
            case "yang_zen_completo": return p.completed[29];
            case "primeiro_peixe": return p.fishLifetime >= 1;
            case "cem_peixes": return p.fishLifetime >= 100;
            case "quinhentos_peixes": return p.fishLifetime >= 500;
            case "mil_peixes": return p.fishLifetime >= 1000;
            case "nivel_limpo": return p.nivelLimpo || totals.anyLevelClean;
            case "bloco_limpo": return p.blocoLimpo || totals.anyBlockClean;
            case "tres_estrelas": return totals.threeStarLevels >= 1;
            case "dez_vezes_tres": return totals.threeStarLevels >= 10;
            case "bloco_perfeito": return totals.anyBlockPerfect;
            case "tudo_perfeito": return totals.threeStarLevels >= 30;
            case "salta_caes": return p.dogsStomped >= 25;
            case "sem_molhar": return p.semMolhar || totals.anyLevelNoPuddle;
            case "intacta": return p.intacta || totals.anyLevelNoDamage;
            case "sete_vidas": return p.yarnsCollected >= 1;
            case "mola_zen": return p.cushionsUsed >= 50;
            case "regresso": return p.firstPlayedDay > 0 && p.lastPlayedDay > p.firstPlayedDay;
            default: return false;
        }
    }

    /** Chaves de todas as conquistas já cumpridas. */
    public static List<String> unlockedKeys(Progress p, LevelTotals totals) {
        List<String> keys = new ArrayList<>();
        for (Achievement a : ALL) {
            if (isUnlocked(a, p, totals)) keys.add(a.key);
        }
        return keys;
    }

    /**
     * Totais derivados do progresso que não cabem nos contadores simples.
     * Os de "nível limpo / sem dano" são registados pelo jogo ao terminar
     * cada nível e guardados aqui em memória da sessão + progresso.
     */
    public static class LevelTotals {
        public int threeStarLevels;
        public boolean anyLevelClean;
        public boolean anyBlockClean;
        public boolean anyBlockPerfect;
        public boolean anyLevelNoPuddle;
        public boolean anyLevelNoDamage;

        /** Calcula o que dá para saber só a partir do progresso guardado. */
        public static LevelTotals fromProgress(Progress p) {
            LevelTotals t = new LevelTotals();
            t.anyLevelClean = p.nivelLimpo;
            t.anyBlockClean = p.blocoLimpo;
            t.anyLevelNoPuddle = p.semMolhar;
            t.anyLevelNoDamage = p.intacta;
            for (int i = 0; i < Progress.TOTAL_LEVELS; i++) {
                if (p.stars[i] >= 3) t.threeStarLevels++;
            }
            for (int b = 0; b < 3; b++) {
                boolean allThree = true;
                for (int i = b * 10; i < b * 10 + 10; i++) {
                    if (p.stars[i] < 3) allThree = false;
                }
                if (allThree) t.anyBlockPerfect = true;
            }
            return t;
        }
    }
}
