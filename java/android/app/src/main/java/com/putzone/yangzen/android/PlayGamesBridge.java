package com.putzone.yangzen.android;

import android.app.Activity;
import android.util.Log;
import android.widget.Toast;

import com.google.android.gms.games.PlayGames;
import com.putzone.yangzen.R;
import com.google.android.gms.games.PlayGamesSdk;
import com.putzone.yangzen.core.Achievements;
import com.putzone.yangzen.core.Game;
import com.putzone.yangzen.core.Progress;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Ponte para o Google Play Games (conquistas e tabelas), SDK v2.
 *
 * Estado: projeto Play Games criado, ID real em res/values/strings.xml
 * (play_games_app_id) e IDs reais das 23 conquistas e 4 tabelas abaixo,
 * mapeados por chave interna (desde a 1.0.3). Falta testar no telemóvel
 * e publicar na Play Console («Review and publish»).
 *
 * O login é automático e silencioso (o SDK v2 autentica ao inicializar);
 * nunca bloqueia o jogo e jogar sem login continua possível.
 */
public class PlayGamesBridge {
    private static final String TAG = "YangZenPlayGames";

    /** Chave interna -> ID real da Play Console. */
    private static final Map<String, String> ACHIEVEMENT_IDS = new HashMap<>();
    private static final Map<String, String> LEADERBOARD_IDS = new HashMap<>();

    static {
        // Conquistas de progresso nos níveis
        ACHIEVEMENT_IDS.put("primeiro_salto", "CgkIrq3XoOUYEAIQBg");
        ACHIEVEMENT_IDS.put("patinhas_no_jardim", "CgkIrq3XoOUYEAIQDw");
        ACHIEVEMENT_IDS.put("bloco_1_completo", "CgkIrq3XoOUYEAIQBw");
        ACHIEVEMENT_IDS.put("meio_caminho", "CgkIrq3XoOUYEAIQEA");
        ACHIEVEMENT_IDS.put("bloco_2_completo", "CgkIrq3XoOUYEAIQCg");
        ACHIEVEMENT_IDS.put("quase_la", "CgkIrq3XoOUYEAIQCA");
        ACHIEVEMENT_IDS.put("yang_zen_completo", "CgkIrq3XoOUYEAIQDQ");
        // Conquistas de peixes
        ACHIEVEMENT_IDS.put("primeiro_peixe", "CgkIrq3XoOUYEAIQEQ");
        ACHIEVEMENT_IDS.put("cem_peixes", "CgkIrq3XoOUYEAIQEw");
        ACHIEVEMENT_IDS.put("quinhentos_peixes", "CgkIrq3XoOUYEAIQAw");
        ACHIEVEMENT_IDS.put("mil_peixes", "CgkIrq3XoOUYEAIQCQ");
        ACHIEVEMENT_IDS.put("nivel_limpo", "CgkIrq3XoOUYEAIQAQ");
        ACHIEVEMENT_IDS.put("bloco_limpo", "CgkIrq3XoOUYEAIQBA");
        // Conquistas de estrelas e mestria
        ACHIEVEMENT_IDS.put("tres_estrelas", "CgkIrq3XoOUYEAIQAg");
        ACHIEVEMENT_IDS.put("dez_vezes_tres", "CgkIrq3XoOUYEAIQFg");
        ACHIEVEMENT_IDS.put("bloco_perfeito", "CgkIrq3XoOUYEAIQEg");
        ACHIEVEMENT_IDS.put("tudo_perfeito", "CgkIrq3XoOUYEAIQFQ");
        // Conquistas de estilo e desafios
        ACHIEVEMENT_IDS.put("salta_caes", "CgkIrq3XoOUYEAIQDA");
        ACHIEVEMENT_IDS.put("sem_molhar", "CgkIrq3XoOUYEAIQBQ");
        ACHIEVEMENT_IDS.put("intacta", "CgkIrq3XoOUYEAIQDg");
        ACHIEVEMENT_IDS.put("sete_vidas", "CgkIrq3XoOUYEAIQFw");
        ACHIEVEMENT_IDS.put("mola_zen", "CgkIrq3XoOUYEAIQFA");
        ACHIEVEMENT_IDS.put("regresso", "CgkIrq3XoOUYEAIQCw");
        // Tabelas de classificação
        LEADERBOARD_IDS.put("peixes_totais", "CgkIrq3XoOUYEAIQGA");
        LEADERBOARD_IDS.put("estrelas_totais", "CgkIrq3XoOUYEAIQGQ");
        LEADERBOARD_IDS.put("niveis_completos", "CgkIrq3XoOUYEAIQGg");
        LEADERBOARD_IDS.put("pontos_totais", "CgkIrq3XoOUYEAIQGw");
    }

    private final Activity activity;
    private final Set<String> sentUnlocks = new HashSet<>();
    private boolean initialized = false;
    private volatile boolean authenticated = false;
    private boolean loginToastShown = false; // mostrar toast de falha só uma vez por sessão
    private Game pendingSync; // sincronizar quando o login silencioso terminar

    public PlayGamesBridge(Activity activity) {
        this.activity = activity;
    }

    /** True quando o ID do projeto Play Games já é o real. */
    public boolean isAppIdConfigured() {
        String id = activity.getString(R.string.play_games_app_id);
        return id != null && !id.startsWith("TODO_") && id.matches("\\d+");
    }

    /** True só quando projeto e todos os IDs de conquistas/tabelas são reais. */
    public boolean isConfigured() {
        if (!isAppIdConfigured()) return false;
        for (String id : ACHIEVEMENT_IDS.values()) if (id.startsWith("TODO_")) return false;
        for (String id : LEADERBOARD_IDS.values()) if (id.startsWith("TODO_")) return false;
        return true;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    /**
     * Inicializa o SDK e confirma o login automático silencioso.
     * Não mostra ecrãs nem bloqueia: se falhar, o jogo segue sem login.
     */
    public void signIn() {
        if (!isAppIdConfigured()) {
            Log.i(TAG, "Play Games ainda não configurado (ID do projeto placeholder).");
            return;
        }
        try {
            if (!initialized) {
                PlayGamesSdk.initialize(activity);
                initialized = true;
            }
            PlayGames.getGamesSignInClient(activity).isAuthenticated()
                    .addOnCompleteListener(task -> {
                        authenticated = task.isSuccessful()
                                && task.getResult() != null
                                && task.getResult().isAuthenticated();
                        Log.i(TAG, "Play Games autenticado: " + authenticated);
                        if (!authenticated && !loginToastShown) {
                            loginToastShown = true;
                            activity.runOnUiThread(() ->
                                    Toast.makeText(activity, "Play Games indisponível — jogas offline", Toast.LENGTH_LONG).show());
                        }
                        if (authenticated && pendingSync != null) {
                            Game game = pendingSync;
                            pendingSync = null;
                            syncProgress(game);
                        }
                    });
        } catch (Exception e) {
            Log.w(TAG, "Play Games indisponível: " + e.getMessage());
        }
    }

    /** Login explícito (para um futuro botão no menu); pode mostrar ecrã da Google. */
    public void signInExplicit() {
        if (!isAppIdConfigured()) return;
        try {
            if (!initialized) {
                PlayGamesSdk.initialize(activity);
                initialized = true;
            }
            PlayGames.getGamesSignInClient(activity).signIn()
                    .addOnCompleteListener(task -> authenticated = task.isSuccessful()
                            && task.getResult() != null
                            && task.getResult().isAuthenticated());
        } catch (Exception e) {
            Log.w(TAG, "Login Play Games falhou: " + e.getMessage());
        }
    }

    /**
     * Envia conquistas cumpridas e tabelas atualizadas.
     * Chamar no fim de cada nível e ao arrancar. Sem login ou sem IDs
     * reais, regista no log e não faz mais nada.
     */
    public void syncProgress(Game game) {
        if (!isAppIdConfigured()) return;
        if (!authenticated) {
            pendingSync = game; // tenta outra vez quando o login confirmar
            return;
        }
        Progress p = game.progress;
        for (String key : Achievements.unlockedKeys(p, game.totals())) {
            if (sentUnlocks.add(key)) unlockAchievement(key);
        }
        for (Achievements.Achievement a : Achievements.ALL) {
            if (a.incremental) {
                int steps = Achievements.stepsDone(a, p, game.totals());
                if (steps > 0) setAchievementSteps(a.key, Math.min(steps, a.steps));
            }
        }
        submitScore("peixes_totais", p.totalBestFish());
        submitScore("estrelas_totais", p.totalStars());
        submitScore("niveis_completos", p.completedCount());
        submitScore("pontos_totais", p.totalBestScore());
    }

    public void unlockAchievement(String key) {
        String id = ACHIEVEMENT_IDS.get(key);
        if (!ready(id)) {
            Log.i(TAG, "Conquista cumprida (sem ID real/login ainda): " + key);
            // Toast local mesmo sem Play Games
            activity.runOnUiThread(() ->
                    Toast.makeText(activity, "Conquista desbloqueada: " + key, Toast.LENGTH_LONG).show());
            return;
        }
        try {
            PlayGames.getAchievementsClient(activity).unlock(id);
            activity.runOnUiThread(() ->
                    Toast.makeText(activity, "Conquista desbloqueada: " + key, Toast.LENGTH_LONG).show());
        } catch (Exception e) {
            Log.w(TAG, "unlock falhou: " + e.getMessage());
        }
    }

    public void setAchievementSteps(String key, int steps) {
        String id = ACHIEVEMENT_IDS.get(key);
        if (!ready(id)) return;
        try {
            PlayGames.getAchievementsClient(activity).setSteps(id, steps);
        } catch (Exception e) {
            Log.w(TAG, "setSteps falhou: " + e.getMessage());
        }
    }

    public void submitScore(String key, long score) {
        String id = LEADERBOARD_IDS.get(key);
        if (!ready(id) || score <= 0) return;
        try {
            PlayGames.getLeaderboardsClient(activity).submitScore(id, score);
        } catch (Exception e) {
            Log.w(TAG, "submitScore falhou: " + e.getMessage());
        }
    }

    /**
     * Abre o ecrã de conquistas do Play Games.
     * Devolve false se o Play Games ainda não estiver configurado, para o
     * menu mostrar a mensagem simpática. Com projeto configurado mas sem
     * login, arranca o login explícito e devolve true.
     */
    public boolean showAchievements() {
        if (!isAppIdConfigured()) return false;
        if (!authenticated) { signInExplicit(); return true; }
        try {
            PlayGames.getAchievementsClient(activity).getAchievementsIntent()
                    .addOnSuccessListener(activity::startActivity);
            return true;
        } catch (Exception e) {
            Log.w(TAG, "showAchievements falhou: " + e.getMessage());
            return false;
        }
    }

    /** Abre o ecrã de tabelas do Play Games. Mesmo contrato de showAchievements. */
    public boolean showLeaderboards() {
        if (!isAppIdConfigured()) return false;
        if (!authenticated) { signInExplicit(); return true; }
        try {
            PlayGames.getLeaderboardsClient(activity).getAllLeaderboardsIntent()
                    .addOnSuccessListener(activity::startActivity);
            return true;
        } catch (Exception e) {
            Log.w(TAG, "showLeaderboards falhou: " + e.getMessage());
            return false;
        }
    }

    private boolean ready(String id) {
        return authenticated && id != null && !id.startsWith("TODO_");
    }
}
