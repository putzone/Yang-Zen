package com.putzone.yangzen.core;

/**
 * Progresso guardado do jogador.
 *
 * Guarda níveis completos (que determinam desbloqueios e blocos de 10),
 * melhor número de peixes, estrelas e pontos por nível, volumes e
 * contadores para as conquistas do Play Games.
 *
 * A gravação em si é da plataforma (ficheiro no PC, SharedPreferences
 * no Android); aqui só convertemos para texto simples e de volta,
 * para o formato ser o mesmo nos dois lados.
 */
public class Progress {
    public static final int TOTAL_LEVELS = 30;
    public static final int BLOCK_SIZE = 10;

    public final boolean[] completed = new boolean[TOTAL_LEVELS];
    public final int[] bestFish = new int[TOTAL_LEVELS];
    public final int[] stars = new int[TOTAL_LEVELS];
    public final int[] bestScore = new int[TOTAL_LEVELS];
    /** Melhor tempo do nível, em centésimos de segundo (0 = sem registo). */
    public final int[] bestTime = new int[TOTAL_LEVELS];
    /** Se o novelo foi apanhado na melhor corrida do nível. */
    public final boolean[] bestYarn = new boolean[TOTAL_LEVELS];

    public float musicVolume = 1.0f; // 0.0 a 1.0
    public float soundVolume = 1.0f;
    public boolean muted = false;
    public boolean vibrationEnabled = true; // vibração nos botões táteis
    public boolean assistEnabled = true;    // coyote time + jump buffer (ajuda de salto)

    // Contadores acumulados para conquistas.
    public int fishLifetime = 0;
    public int dogsStomped = 0;
    public int cushionsUsed = 0;
    public int yarnsCollected = 0;
    public long firstPlayedDay = 0; // dias desde 1970
    public long lastPlayedDay = 0;

    // Conquistas de uma só vez que não se deduzem dos outros contadores.
    // Guardadas aqui para não se perderem ao fechar a app antes de
    // sincronizar com o Play Games.
    public boolean nivelLimpo = false;
    public boolean blocoLimpo = false;
    public boolean semMolhar = false;
    public boolean intacta = false;

    /** Um nível está desbloqueado se for o primeiro ou o anterior estiver completo. */
    public boolean isUnlocked(int levelIndex) {
        return levelIndex == 0 || completed[levelIndex - 1];
    }

    /** Quantos blocos de 10 já estão visíveis (1 a 3). */
    public int visibleBlocks() {
        int blocks = 1;
        if (completed[9]) blocks = 2;   // terminou o nível 10
        if (completed[19]) blocks = 3;  // terminou o nível 20
        return blocks;
    }

    /** Nível desbloqueado mais alto (0..29), para o menu abrir onde ficou. */
    public int highestUnlocked() {
        int highest = 0;
        for (int i = 0; i < TOTAL_LEVELS; i++) {
            if (isUnlocked(i)) highest = i;
        }
        return highest;
    }

    public int completedCount() {
        int n = 0;
        for (boolean c : completed) if (c) n++;
        return n;
    }

    public int totalStars() {
        int n = 0;
        for (int s : stars) n += s;
        return n;
    }

    public int totalBestFish() {
        int n = 0;
        for (int f : bestFish) n += f;
        return n;
    }

    public int totalBestScore() {
        int n = 0;
        for (int s : bestScore) n += s;
        return n;
    }

    public int totalBestTime() {
        int n = 0;
        for (int t : bestTime) n += t;
        return n;
    }

    /** Apaga níveis, estrelas, pontos e contadores; mantém os volumes. */
    public void resetProgress() {
        java.util.Arrays.fill(completed, false);
        java.util.Arrays.fill(bestFish, 0);
        java.util.Arrays.fill(stars, 0);
        java.util.Arrays.fill(bestScore, 0);
        java.util.Arrays.fill(bestTime, 0);
        java.util.Arrays.fill(bestYarn, false);
        fishLifetime = 0;
        dogsStomped = 0;
        cushionsUsed = 0;
        yarnsCollected = 0;
        firstPlayedDay = 0;
        lastPlayedDay = 0;
        nivelLimpo = false;
        blocoLimpo = false;
        semMolhar = false;
        intacta = false;
    }

    /** Regista o resultado de um nível terminado. Devolve true se desbloqueou algo novo. */
    public boolean recordLevelResult(int levelIndex, int fish, int levelStars, int score, int timeCents) {
        boolean wasCompleted = completed[levelIndex];
        completed[levelIndex] = true;
        if (fish > bestFish[levelIndex]) bestFish[levelIndex] = fish;
        if (levelStars > stars[levelIndex]) stars[levelIndex] = levelStars;
        if (score > bestScore[levelIndex]) bestScore[levelIndex] = score;
        if (timeCents > 0 && (bestTime[levelIndex] == 0 || timeCents < bestTime[levelIndex])) {
            bestTime[levelIndex] = timeCents;
        }
        return !wasCompleted;
    }

    // ---------- Conversão para texto (formato simples, linha a linha) ----------

    public String toText() {
        StringBuilder sb = new StringBuilder();
        sb.append("yangzen-progresso-v1\n");
        for (int i = 0; i < TOTAL_LEVELS; i++) {
            sb.append("nivel ").append(i).append(' ')
              .append(completed[i] ? 1 : 0).append(' ')
              .append(bestFish[i]).append(' ')
              .append(stars[i]).append(' ')
              .append(bestScore[i]).append('\n');
        }
        sb.append("musica ").append(musicVolume).append('\n');
        sb.append("sons ").append(soundVolume).append('\n');
        sb.append("silencio ").append(muted ? 1 : 0).append('\n');
        sb.append("vibracao ").append(vibrationEnabled ? 1 : 0).append('\n');
        sb.append("ajuda ").append(assistEnabled ? 1 : 0).append('\n');
        for (int i = 0; i < TOTAL_LEVELS; i++) {
            sb.append("novelo ").append(i).append(' ').append(bestYarn[i] ? 1 : 0).append('\n');
        }
        sb.append("peixesTotal ").append(fishLifetime).append('\n');
        sb.append("caesPisados ").append(dogsStomped).append('\n');
        sb.append("almofadas ").append(cushionsUsed).append('\n');
        sb.append("novelos ").append(yarnsCollected).append('\n');
        sb.append("primeiroDia ").append(firstPlayedDay).append('\n');
        sb.append("ultimoDia ").append(lastPlayedDay).append('\n');
        sb.append("nivelLimpo ").append(nivelLimpo ? 1 : 0).append('\n');
        sb.append("blocoLimpo ").append(blocoLimpo ? 1 : 0).append('\n');
        sb.append("semMolhar ").append(semMolhar ? 1 : 0).append('\n');
        sb.append("intacta ").append(intacta ? 1 : 0).append('\n');
        for (int i = 0; i < TOTAL_LEVELS; i++) {
            sb.append("tempo ").append(i).append(' ').append(bestTime[i]).append('\n');
        }
        return sb.toString();
    }

    /**
     * Lê o texto gravado, linha a linha. Uma linha estragada é ignorada
     * sem apagar o resto do progresso; valores fora de intervalo são
     * limitados. Texto vazio devolve progresso novo.
     */
    public static Progress fromText(String text) {
        Progress p = new Progress();
        if (text == null || text.isEmpty()) return p;
        for (String line : text.split("\n")) {
            String[] parts = line.trim().split("\\s+");
            if (parts.length < 2) continue;
            try {
                switch (parts[0]) {
                    case "nivel" -> {
                        int i = Integer.parseInt(parts[1]);
                        if (i >= 0 && i < TOTAL_LEVELS && parts.length >= 6) {
                            p.completed[i] = "1".equals(parts[2]);
                            p.bestFish[i] = Math.max(0, Integer.parseInt(parts[3]));
                            p.stars[i] = Math.max(0, Math.min(3, Integer.parseInt(parts[4])));
                            p.bestScore[i] = Math.max(0, Integer.parseInt(parts[5]));
                        }
                    }
                    case "musica" -> p.musicVolume = clamp01(Float.parseFloat(parts[1]));
                    case "sons" -> p.soundVolume = clamp01(Float.parseFloat(parts[1]));
                    case "silencio" -> p.muted = "1".equals(parts[1]);
                    case "vibracao" -> p.vibrationEnabled = "1".equals(parts[1]);
                    case "ajuda" -> p.assistEnabled = "1".equals(parts[1]);
                    case "novelo" -> {
                        int i = Integer.parseInt(parts[1]);
                        if (i >= 0 && i < TOTAL_LEVELS && parts.length >= 3) {
                            p.bestYarn[i] = "1".equals(parts[2]);
                        }
                    }
                    case "peixesTotal" -> p.fishLifetime = Math.max(0, Integer.parseInt(parts[1]));
                    case "caesPisados" -> p.dogsStomped = Math.max(0, Integer.parseInt(parts[1]));
                    case "almofadas" -> p.cushionsUsed = Math.max(0, Integer.parseInt(parts[1]));
                    case "novelos" -> p.yarnsCollected = Math.max(0, Integer.parseInt(parts[1]));
                    case "primeiroDia" -> p.firstPlayedDay = Math.max(0L, Long.parseLong(parts[1]));
                    case "ultimoDia" -> p.lastPlayedDay = Math.max(0L, Long.parseLong(parts[1]));
                    case "nivelLimpo" -> p.nivelLimpo = "1".equals(parts[1]);
                    case "blocoLimpo" -> p.blocoLimpo = "1".equals(parts[1]);
                    case "semMolhar" -> p.semMolhar = "1".equals(parts[1]);
                    case "intacta" -> p.intacta = "1".equals(parts[1]);
                    case "tempo" -> {
                        int i = Integer.parseInt(parts[1]);
                        if (i >= 0 && i < TOTAL_LEVELS && parts.length >= 3) {
                            p.bestTime[i] = Math.max(0, Integer.parseInt(parts[2]));
                        }
                    }
                    default -> { /* linha desconhecida: ignorar */ }
                }
            } catch (RuntimeException e) {
                // Linha estragada: ignorar só esta linha, manter o resto.
            }
        }
        // Verificar níveis completados sem bestTime registado (saves antigos).
        for (int i = 0; i < TOTAL_LEVELS; i++) {
            if (p.completed[i] && p.bestTime[i] == 0) {
                System.err.println("Progress: nível " + i + " completado mas bestTime=0 (save antigo?)");
            }
        }
        return p;
    }

    private static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }
}
