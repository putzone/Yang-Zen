package com.putzone.yangzen.android;

import android.app.Activity;
import android.util.Log;

import com.putzone.yangzen.core.Achievements;
import com.putzone.yangzen.core.Game;
import com.putzone.yangzen.core.Progress;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Ponte para o Google Play Games (pontos, conquistas e tabelas).
 *
 * ESTADO: preparada mas ainda não ligada ao SDK. Os IDs abaixo são
 * placeholders "TODO_...": quando as 23 conquistas e as 4 tabelas
 * forem criadas na Play Console, a consola gera IDs reais (CgkI...)
 * e é só substituí-los aqui, um a um, mantendo as chaves internas.
 *
 * Depois disso: descomentar a dependência play-services-games-v2 em
 * app/build.gradle e trocar os métodos marcados com TODO pelas chamadas
 * reais (PlayGames.getAchievementsClient(activity).unlock(id), etc.).
 * Jogar sem login tem de continuar possível, com progresso local.
 */
public class PlayGamesBridge {
    private static final String TAG = "YangZenPlayGames";

    /** Chave interna -> ID real da Play Console (placeholder por agora). */
    private static final Map<String, String> ACHIEVEMENT_IDS = new HashMap<>();
    private static final Map<String, String> LEADERBOARD_IDS = new HashMap<>();

    static {
        for (Achievements.Achievement a : Achievements.ALL) {
            ACHIEVEMENT_IDS.put(a.key, "TODO_" + a.key);
        }
        for (String key : Achievements.LEADERBOARDS) {
            LEADERBOARD_IDS.put(key, "TODO_" + key);
        }
    }

    private final Activity activity;
    private final Set<String> sentUnlocks = new HashSet<>();

    public PlayGamesBridge(Activity activity) {
        this.activity = activity;
    }

    /** True só quando todos os IDs reais estiverem mapeados. */
    public boolean isConfigured() {
        for (String id : ACHIEVEMENT_IDS.values()) if (id.startsWith("TODO_")) return false;
        for (String id : LEADERBOARD_IDS.values()) if (id.startsWith("TODO_")) return false;
        return true;
    }

    /** Login automático do Play Games (TODO: ligar ao SDK). */
    public void signIn() {
        if (!isConfigured()) {
            Log.i(TAG, "Play Games ainda não configurado (IDs placeholder).");
            return;
        }
        // TODO: PlayGames.getGamesSignInClient(activity).signIn() ...
    }

    /**
     * Envia conquistas cumpridas e tabelas atualizadas.
     * Chamar no fim de cada nível e ao arrancar.
     */
    public void syncProgress(Game game) {
        Progress p = game.progress;
        for (String key : Achievements.unlockedKeys(p, game.totals())) {
            if (sentUnlocks.add(key)) unlockAchievement(key);
        }
        for (Achievements.Achievement a : Achievements.ALL) {
            if (a.incremental) {
                int steps = Achievements.stepsDone(a, p, game.totals());
                if (steps > 0) setAchievementSteps(a.key, steps);
            }
        }
        submitScore("peixes_totais", p.totalBestFish());
        submitScore("estrelas_totais", p.totalStars());
        submitScore("niveis_completos", p.completedCount());
        submitScore("pontos_totais", p.totalBestScore());
    }

    public void unlockAchievement(String key) {
        String id = ACHIEVEMENT_IDS.get(key);
        if (id == null || id.startsWith("TODO_")) {
            Log.i(TAG, "Conquista cumprida (sem ID real ainda): " + key);
            return;
        }
        // TODO: PlayGames.getAchievementsClient(activity).unlock(id);
    }

    public void setAchievementSteps(String key, int steps) {
        String id = ACHIEVEMENT_IDS.get(key);
        if (id == null || id.startsWith("TODO_")) return;
        // TODO: PlayGames.getAchievementsClient(activity).setSteps(id, steps);
    }

    public void submitScore(String key, long score) {
        String id = LEADERBOARD_IDS.get(key);
        if (id == null || id.startsWith("TODO_")) return;
        // TODO: PlayGames.getLeaderboardsClient(activity).submitScore(id, score);
    }

    public void showAchievements() {
        // TODO: abrir o ecrã de conquistas do Play Games.
        Log.i(TAG, "showAchievements: ainda sem SDK ligado.");
    }

    public void showLeaderboards() {
        // TODO: abrir o ecrã de tabelas do Play Games.
        Log.i(TAG, "showLeaderboards: ainda sem SDK ligado.");
    }
}
