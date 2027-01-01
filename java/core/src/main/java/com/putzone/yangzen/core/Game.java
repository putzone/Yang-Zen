package com.putzone.yangzen.core;

import java.util.ArrayList;
import java.util.List;

/**
 * O motor do Yang Zen: estados, física e regras.
 *
 * Este ficheiro é o coração do jogo e é igual no PC e no Android.
 * Quem o usa chama update() muitas vezes por segundo com o estado dos
 * controlos, e draw() para desenhar. Os sons pedidos ficam na lista
 * soundEvents, que a plataforma consome.
 *
 * Física pensada para se sentir bem: salto proporcional ao tempo de
 * pressão (toque curto = saltinho, segurar = salto completo), pequena
 * suspensão no topo, queda mais rápida que a subida, "coyote time"
 * (ainda salta um instante depois de sair da beira) e memória do botão
 * (carregar um instante antes de aterrar também salta).
 */
public class Game {

    public enum State { MENU, PLAYING, PAUSED, LEVEL_COMPLETE, GAME_OVER, VICTORY }

    // Constantes da física (píxeis e segundos).
    private static final float GRAVITY = 1900f;
    private static final float MOVE_SPEED = 300f;
    private static final float JUMP_SPEED = 820f;
    private static final float MAX_FALL = 980f;
    private static final float COYOTE_TIME_ASSIST = 0.12f;   // com ajuda
    private static final float COYOTE_TIME_NO_ASSIST = 0.08f; // sem ajuda (original)
    private static final float JUMP_BUFFER_ASSIST = 0.15f;   // com ajuda
    private static final float JUMP_BUFFER_NO_ASSIST = 0.10f; // sem ajuda (original)

    public final Progress progress;
    public State state = State.MENU;
    public final List<SoundEvent> soundEvents = new ArrayList<>();
    /** Combo de peixes, para o som subir de tom. */
    public int fishCombo = 0;
    public float fishComboTimer = 0f;
    private float stepTimer = 0f;
    private float prevVelX = 0f;
    /** Painel de volume/definições aberto (sliders música/sons, como no Space). */
    public boolean settingsOpen = false;
    /** À espera de confirmação para apagar o progresso (definições do menu). */
    public boolean confirmResetProgress = false;
    private int draggingSlider = -1; // 0 música, 1 sons
    /** Modo foto: cena congelada, sem HUD, para guardar/partilhar captura. */
    public boolean photoMode = false;
    /** A plataforma está a renderizar a captura: esconder a barra da foto. */
    public boolean photoCapture = false;
    public float photoFlashTimer = 0f;
    private boolean photoReturnToMenu = false;

    // Menu
    public int menuBlock = 0;      // bloco visível: 0, 1 ou 2
    public int menuSelected = 0;   // nível selecionado: 0..29
    public String toast = "";      // mensagem curta no ecrã
    public float toastTimer = 0f;
    public float shakeTimer = 0f;  // abanar o cartão bloqueado
    public int shakeLevel = -1;

    // Nível atual
    public Level level;
    public float time = 0f;        // tempo total, para animações
    public float cameraX = 0f;

    // A Yang
    public float catX, catY;       // canto superior esquerdo
    public float catW = 44f, catH = 34f;
    public float velX, velY;
    public int facing = 1;
    public boolean onGround;
    public float runPhase = 0f;    // animação de galope
    public float squash = 0f;      // esticar/achatar nos saltos
    public String speech = "";     // balão de fala ("Mrrp!", "Miaaaau!")
    public float speechTimer = 0f;
    public float invulnerableTimer = 0f;

    // ---------------- Feedback visual (partículas e transições) ----------------
    /** Partícula simples em coordenadas do mundo (só desenho, sem física do jogo). */
    public static class Particle {
        public float x, y, vx, vy, life, maxLife, size, gravity;
        public int color;
        public int shape; // 0 círculo, 1 faísca, 2 coração, 3 confete
    }
    public final List<Particle> particles = new ArrayList<>();
    private int particleSeed = 1234567;
    /** Escurecer suave ao entrar num nível / voltar ao menu (segundos restantes). */
    public float fadeTimer = 0f;
    /** Vinheta vermelha breve ao perder uma vida. */
    public float hurtTimer = 0f;
    /** Cartão de entrada do nível (nome a deslizar) no arranque. */
    public float levelIntroTimer = 0f;
    /** Pulso do tile selecionado no menu ao mudar de nível. */
    public float selectTimer = 0f;
    /** Cronómetro do nível atual, em segundos (só avança a jogar). */
    public float levelTimer = 0f;

    private float nextRand() {
        particleSeed = particleSeed * 1103515245 + 12345;
        return ((particleSeed >>> 9) & 0x7FFFFF) / (float) 0x800000;
    }

    /** Explosão curta de partículas; teto baixo para o telemóvel não sofrer. */
    public void spawnBurst(float x, float y, int count, int[] colors,
                           float speed, float life, float size, float gravity, int shape) {
        for (int i = 0; i < count; i++) {
            if (particles.size() >= 220) particles.remove(0);
            Particle pt = new Particle();
            double angle = nextRand() * Math.PI * 2.0;
            float sp = speed * (0.35f + nextRand() * 0.85f);
            pt.x = x; pt.y = y;
            pt.vx = (float) Math.cos(angle) * sp;
            pt.vy = (float) Math.sin(angle) * sp - speed * 0.35f;
            pt.maxLife = pt.life = life * (0.6f + nextRand() * 0.7f);
            pt.size = size * (0.6f + nextRand() * 0.8f);
            pt.gravity = gravity;
            pt.color = colors[(int) (nextRand() * colors.length) % colors.length];
            pt.shape = shape;
            particles.add(pt);
        }
    }

    /** Poeirinha baixa (correr, aterrar, derrapar). */
    public void spawnDust(float x, float y, int count, float spread) {
        for (int i = 0; i < count; i++) {
            if (particles.size() >= 220) particles.remove(0);
            Particle pt = new Particle();
            pt.x = x + (nextRand() - 0.5f) * spread;
            pt.y = y - nextRand() * 4f;
            pt.vx = (nextRand() - 0.5f) * 70f;
            pt.vy = -18f - nextRand() * 38f;
            pt.maxLife = pt.life = 0.35f + nextRand() * 0.3f;
            pt.size = 3.5f + nextRand() * 4.5f;
            pt.gravity = -60f; // sobe e dissipa
            pt.color = 0xFFFFFFFF;
            pt.shape = 0;
            particles.add(pt);
        }
    }

    private void updateParticles(float dt) {
        for (int i = particles.size() - 1; i >= 0; i--) {
            Particle pt = particles.get(i);
            pt.life -= dt;
            if (pt.life <= 0) { particles.remove(i); continue; }
            pt.vy += pt.gravity * dt;
            pt.vx *= Math.max(0f, 1f - dt * 1.6f);
            pt.x += pt.vx * dt;
            pt.y += pt.vy * dt;
        }
    }

    // Estado da tentativa
    public int lives;
    public int fishCaught;
    public int score;
    public float respawnX;
    private boolean tookDamage;
    private boolean puddleDamage;
    private float coyoteTimer;
    private float jumpBufferTimer;
    private boolean jumpCutDone;
    private Level.Platform standingOn;

    // Resultado do último nível (para o ecrã de vitória)
    public int lastStars;
    public boolean lastUnlockedNew;
    public boolean lastNewRecord;

    private final Achievements.LevelTotals totals;
    /** Ouvinte opcional: a plataforma grava o progresso e envia conquistas. */
    public Listener listener;

    public interface Listener {
        void onProgressChanged();
        void onLevelCompleted(int levelIndex);
        /** Abre as conquistas Play Games. False = ainda não ligado nesta plataforma. */
        default boolean onShowAchievements() { return false; }
        /** Abre as tabelas Play Games. False = ainda não ligado nesta plataforma. */
        default boolean onShowLeaderboards() { return false; }
        /**
         * Guarda (share=false) ou partilha (share=true) a captura do modo
         * foto. A plataforma renderiza a cena com photoCapture=true, por
         * isso a captura não tem HUD nem barra de botões. Devolve a
         * mensagem para o toast, ou null se não foi possível.
         */
        default String onPhotoRequested(boolean share) { return null; }
    }

    // ---------------- Modo foto ----------------

    /** Entra no modo foto: do menu usa o nível selecionado; da pausa, a cena atual. */
    public void enterPhotoMode() {
        if (photoMode || settingsOpen) return;
        if (state == State.MENU) {
            if (!progress.isUnlocked(menuSelected)) { lockedAttempt(menuSelected); return; }
            startLevel(menuSelected);
            photoReturnToMenu = true;
        } else if (state == State.PLAYING || state == State.PAUSED) {
            photoReturnToMenu = false;
        } else {
            return;
        }
        state = State.PLAYING; // cena desenhada como em jogo, mas congelada
        speechTimer = 0f;
        photoMode = true;
        soundEvents.add(SoundEvent.SELECT);
    }

    public void exitPhotoMode() {
        if (!photoMode) return;
        photoMode = false;
        state = photoReturnToMenu ? State.MENU : State.PAUSED;
        soundEvents.add(SoundEvent.SELECT);
    }

    /** Tira a foto: flash, clique e captura pela plataforma. */
    public void takePhoto(boolean share) {
        if (!photoMode) return;
        photoFlashTimer = 0.35f;
        soundEvents.add(SoundEvent.PHOTO_SHUTTER);
        String message = listener != null ? listener.onPhotoRequested(share) : null;
        toast = message != null ? message : "Não foi possível guardar a foto.";
        toastTimer = 2.8f;
    }

    /** Botões Play Games do menu, com mensagem simpática se ainda não houver ligação. */
    public void showAchievements() {
        boolean opened = listener != null && listener.onShowAchievements();
        playGamesFeedback(opened, "conquistas");
    }

    public void showLeaderboards() {
        boolean opened = listener != null && listener.onShowLeaderboards();
        playGamesFeedback(opened, "tabelas");
    }

    private void playGamesFeedback(boolean opened, String what) {
        if (opened) {
            soundEvents.add(SoundEvent.SELECT);
        } else {
            toast = "As " + what + " do Play Games chegam em breve!";
            toastTimer = 2.6f;
            soundEvents.add(SoundEvent.DENIED);
        }
    }

    /** Apaga o progresso (confirmado nas definições) e volta ao nível 1. */
    public void resetProgress() {
        progress.resetProgress();
        long today = System.currentTimeMillis() / 86400000L;
        progress.firstPlayedDay = today;
        progress.lastPlayedDay = today;
        totals.threeStarLevels = 0;
        totals.anyLevelClean = false;
        totals.anyBlockClean = false;
        totals.anyBlockPerfect = false;
        totals.anyLevelNoPuddle = false;
        totals.anyLevelNoDamage = false;
        menuSelected = 0;
        menuBlock = 0;
        confirmResetProgress = false;
        toast = "Progresso apagado. Bom recomeço, Yang!";
        toastTimer = 2.6f;
        soundEvents.add(SoundEvent.UNLOCK);
        if (listener != null) listener.onProgressChanged();
    }

    public Game(Progress progress) {
        this.progress = progress;
        this.totals = Achievements.LevelTotals.fromProgress(progress);
        // O menu abre no nível desbloqueado mais alto, onde o jogador ficou.
        menuSelected = progress.highestUnlocked();
        menuBlock = menuSelected / Progress.BLOCK_SIZE;
        long today = System.currentTimeMillis() / 86400000L;
        if (progress.firstPlayedDay == 0) progress.firstPlayedDay = today;
        progress.lastPlayedDay = today;
    }

    // ---------------- Menu ----------------

    public void selectLevel(int index) {
        if (index < 0 || index >= Progress.TOTAL_LEVELS) return;
        if (index / Progress.BLOCK_SIZE >= progress.visibleBlocks()) {
            lockedAttempt(index);
            return;
        }
        if (!progress.isUnlocked(index)) {
            lockedAttempt(index);
            return;
        }
        if (menuSelected != index) {
            menuSelected = index;
            menuBlock = index / Progress.BLOCK_SIZE;
            selectTimer = 0.35f;
            soundEvents.add(SoundEvent.SELECT);
        }
    }

    private void lockedAttempt(int index) {
        shakeLevel = index;
        shakeTimer = 0.45f;
        toast = "Bloqueado — passa o nível " + index + " primeiro";
        toastTimer = 2.2f;
        soundEvents.add(SoundEvent.DENIED);
    }

    public void menuMove(int delta) {
        int next = menuSelected + delta;
        if (next < 0) next = 0;
        if (next >= Progress.TOTAL_LEVELS) next = Progress.TOTAL_LEVELS - 1;
        selectLevel(next);
    }

    public void menuBlockMove(int delta) {
        int next = menuBlock + delta;
        if (next < 0 || next >= progress.visibleBlocks()) {
            soundEvents.add(SoundEvent.DENIED);
            return;
        }
        menuBlock = next;
        selectLevel(menuBlock * Progress.BLOCK_SIZE);
    }

    // ---------------- Começar / terminar níveis ----------------

    public void startLevel(int index) {
        if (!progress.isUnlocked(index)) {
            lockedAttempt(index);
            return;
        }
        level = LevelGenerator.generate(index);
        menuSelected = index;
        menuBlock = index / Progress.BLOCK_SIZE;
        lives = 3;
        fishCaught = 0;
        fishCombo = 0;
        score = 0;
        tookDamage = false;
        puddleDamage = false;
        respawnX = 90f;
        placeCatAt(respawnX);
        cameraX = 0f;
        photoMode = false;
        particles.clear();
        fadeTimer = 0.45f;
        levelIntroTimer = 1.7f;
        levelTimer = 0f;
        state = State.PLAYING;
    }

    private void placeCatAt(float x) {
        catX = x;
        catY = Level.GROUND_Y - catH;
        velX = 0f;
        velY = 0f;
        invulnerableTimer = 1.0f;
    }

    private void completeLevel() {
        int total = level.fish.size();
        float ratio = total == 0 ? 1f : (float) fishCaught / total;
        lastStars = ratio >= 0.85f ? 3 : (ratio >= 0.55f ? 2 : 1);
        score += 500 + lives * 100;
        boolean wasCompletedBefore = progress.completed[level.index];
        int prevBestScore = progress.bestScore[level.index];
        int prevBestFish = progress.bestFish[level.index];
        int timeCents = Math.round(levelTimer * 100f);
        lastUnlockedNew = progress.recordLevelResult(level.index, fishCaught, lastStars, score, timeCents);
        lastNewRecord = wasCompletedBefore && (score > prevBestScore || fishCaught > prevBestFish);

        // Conquistas derivadas desta tentativa.
        if (fishCaught >= total && total > 0) {
            totals.anyLevelClean = true;
            progress.nivelLimpo = true;
        }
        if (!puddleDamage) {
            totals.anyLevelNoPuddle = true;
            progress.semMolhar = true;
        }
        if (!tookDamage) {
            totals.anyLevelNoDamage = true;
            progress.intacta = true;
        }
        Achievements.LevelTotals fresh = Achievements.LevelTotals.fromProgress(progress);
        totals.threeStarLevels = fresh.threeStarLevels;
        totals.anyBlockPerfect = fresh.anyBlockPerfect;
        // Bloco limpo: todos os peixes dos 10 níveis (pelos melhores resultados).
        for (int b = 0; b < 3; b++) {
            boolean clean = true;
            for (int i = b * 10; i < b * 10 + 10; i++) {
                if (!progress.completed[i] || progress.bestFish[i] < LevelGenerator.generate(i).fish.size()) {
                    clean = false;
                }
            }
            if (clean) {
                totals.anyBlockClean = true;
                progress.blocoLimpo = true;
            }
        }

        spawnBurst(catX + catW / 2f, catY - 30f, 46,
                new int[]{0xFFFFC93C, 0xFFFF6B9D, 0xFF57A639, 0xFF4AA3DF, 0xFFFFFFFF},
                230f, 1.15f, 5f, 340f, 3);
        soundEvents.add(SoundEvent.WIN);
        soundEvents.add(SoundEvent.MEOW_PURR);
        say("Mrrp!");
        if (lastNewRecord) { toast = "Novo recorde!"; toastTimer = 1.8f; }
        if (lastUnlockedNew && level.index + 1 < Progress.TOTAL_LEVELS) {
            soundEvents.add(SoundEvent.UNLOCK);
        }
        if (listener != null) {
            listener.onProgressChanged();
            listener.onLevelCompleted(level.index);
        }
        state = (level.index == Progress.TOTAL_LEVELS - 1) ? State.VICTORY : State.LEVEL_COMPLETE;
    }

    public Achievements.LevelTotals totals() {
        return totals;
    }

    // ---------------- Música de fundo ----------------

    /** Faixa que deve estar a tocar: menu ou cenário do nível atual. */
    public int musicTrack() {
        if (state == State.MENU || level == null) return Music.MENU;
        return level.theme;
    }

    /** Volume efetivo da música: guardado, com mute e baixa na pausa. */
    public float musicVolume() {
        if (progress.muted) return 0f;
        float duck = (state == State.PAUSED || state == State.GAME_OVER) ? 0.35f : 1f;
        return progress.musicVolume * duck;
    }

    /** Ambiente da natureza: segue a faixa e o volume da música. */
    public int ambienceTrack() { return musicTrack(); }
    public float ambienceVolume() { return musicVolume() * 0.8f; }

    public void adjustVolume(int which, float delta) {
        if (which == 0) progress.musicVolume = clamp01(progress.musicVolume + delta);
        else progress.soundVolume = clamp01(progress.soundVolume + delta);
        if (listener != null) listener.onProgressChanged();
    }

    private static float clamp01(float v) { return Math.max(0f, Math.min(1f, v)); }

    /** Arrastar sliders de volume (rato ou dedo), coordenadas virtuais. */
    public boolean onPointerDown(float x, float y) {
        if (photoMode) return false; // sem botões de som/definições na foto
        if (state == State.MENU && inside(x, y, Renderer.SETTINGS_BTN_RECT)) {
            settingsOpen = !settingsOpen;
            confirmResetProgress = false;
            soundEvents.add(SoundEvent.SELECT);
            return true;
        }
        if (!settingsOpen) return false;
        boolean full = state == State.MENU; // no menu: ecrã de definições completo
        float[] mute = full ? Renderer.FULL_MUTE_RECT : Renderer.MUTE_RECT;
        float[] musicSlider = full ? Renderer.FULL_MUSIC_SLIDER_RECT : Renderer.MUSIC_SLIDER_RECT;
        float[] soundSlider = full ? Renderer.FULL_SOUND_SLIDER_RECT : Renderer.SOUND_SLIDER_RECT;
        float[] close = full ? Renderer.FULL_SETTINGS_CLOSE_RECT : Renderer.SETTINGS_CLOSE_RECT;
        float[] panel = full ? Renderer.FULL_SETTINGS_PANEL_RECT : Renderer.SETTINGS_PANEL_RECT;
        if (full && confirmResetProgress) {
            if (inside(x, y, Renderer.CONFIRM_RESET_RECT)) { resetProgress(); return true; }
            if (inside(x, y, Renderer.CANCEL_RESET_RECT)) {
                confirmResetProgress = false;
                soundEvents.add(SoundEvent.SELECT);
                return true;
            }
        } else if (full && inside(x, y, Renderer.RESET_PROGRESS_RECT)) {
            confirmResetProgress = true;
            soundEvents.add(SoundEvent.DENIED);
            return true;
        }
        if (inside(x, y, mute)) {
            progress.muted = !progress.muted;
            if (listener != null) listener.onProgressChanged();
            return true;
        }
        if (full && inside(x, y, Renderer.FULL_VIBRATION_RECT)) {
            progress.vibrationEnabled = !progress.vibrationEnabled;
            if (listener != null) listener.onProgressChanged();
            return true;
        }
        if (full && inside(x, y, Renderer.FULL_ASSIST_RECT)) {
            progress.assistEnabled = !progress.assistEnabled;
            if (listener != null) listener.onProgressChanged();
            return true;
        }
        if (inside(x, y, musicSlider)) { draggingSlider = 0; dragTo(x); return true; }
        if (inside(x, y, soundSlider)) { draggingSlider = 1; dragTo(x); return true; }
        if (inside(x, y, close)) { settingsOpen = false; confirmResetProgress = false; return true; }
        return inside(x, y, panel); // consome toques no painel
    }

    public boolean onPointerMove(float x, float y) {
        if (draggingSlider < 0) return false;
        dragTo(x);
        return true;
    }

    public void onPointerUp() { draggingSlider = -1; }

    private void dragTo(float x) {
        boolean full = state == State.MENU;
        float[] r = draggingSlider == 0
                ? (full ? Renderer.FULL_MUSIC_SLIDER_RECT : Renderer.MUSIC_SLIDER_RECT)
                : (full ? Renderer.FULL_SOUND_SLIDER_RECT : Renderer.SOUND_SLIDER_RECT);
        float v = clamp01((x - r[0]) / r[2]);
        if (draggingSlider == 0) progress.musicVolume = v; else progress.soundVolume = v;
        progress.muted = false;
        if (listener != null) listener.onProgressChanged();
    }

    // ---------------- Atualização ----------------

    public void update(float dt, Input input) {
        if (dt > 0.05f) dt = 0.05f; // ecrãs lentos não partem a física
        // Passos fixos (máx. 1/120 s): física igual a 60 ou 120 Hz.
        int steps = Math.max(1, (int) Math.ceil(dt / (1f / 120f)));
        float sub = dt / steps;
        for (int i = 0; i < steps; i++) updateStep(sub, input);
    }

    private void updateStep(float dt, Input input) {
        if (photoMode) { // cena congelada; só flash e toast avançam
            if (photoFlashTimer > 0) photoFlashTimer -= dt;
            if (toastTimer > 0) toastTimer -= dt;
            if (input.backPressed || input.pausePressed) exitPhotoMode();
            if (input.confirmPressed) takePhoto(false);
            input.clearPressed();
            return;
        }
        time += dt;
        updateParticles(dt);
        if (fadeTimer > 0) fadeTimer -= dt;
        if (hurtTimer > 0) hurtTimer -= dt;
        if (levelIntroTimer > 0) levelIntroTimer -= dt;
        if (selectTimer > 0) selectTimer -= dt;
        if (toastTimer > 0) toastTimer -= dt;
        if (shakeTimer > 0) shakeTimer -= dt;
        if (speechTimer > 0) speechTimer -= dt;
        if (fishComboTimer > 0) { fishComboTimer -= dt; if (fishComboTimer <= 0) fishCombo = 0; }

        switch (state) {
            case MENU -> updateMenu(input);
            case PLAYING -> updatePlaying(dt, input);
            case PAUSED -> {
                if (settingsOpen) {
                    if (input.pausePressed || input.backPressed) {
                        settingsOpen = false;
                        confirmResetProgress = false;
                    }
                } else {
                    if (input.pausePressed || input.confirmPressed) state = State.PLAYING;
                    if (input.backPressed) { state = State.MENU; fadeTimer = 0.35f; }
                }
            }
            case LEVEL_COMPLETE -> {
                if (input.confirmPressed) {
                    int next = level.index + 1;
                    if (next < Progress.TOTAL_LEVELS) startLevel(next);
                }
                if (input.backPressed) {
                    menuSelected = Math.min(level.index + 1, Progress.TOTAL_LEVELS - 1);
                    menuBlock = menuSelected / Progress.BLOCK_SIZE;
                    state = State.MENU;
                    fadeTimer = 0.35f;
                }
            }
            case GAME_OVER -> {
                if (input.confirmPressed) startLevel(level.index);
                if (input.backPressed) { state = State.MENU; fadeTimer = 0.35f; }
            }
            case VICTORY -> {
                if (input.confirmPressed || input.backPressed) { state = State.MENU; fadeTimer = 0.35f; }
            }
        }
        input.clearPressed();
    }

    private void updateMenu(Input input) {
        if (settingsOpen) {
            if (input.backPressed || input.pausePressed) {
                settingsOpen = false;
                confirmResetProgress = false;
            }
            if (input.left) adjustVolume(0, -0.05f);
            if (input.right) adjustVolume(0, 0.05f);
            if (input.down) adjustVolume(1, -0.05f);
            if (input.confirmPressed) adjustVolume(1, 0.05f);
            input.left = input.right = input.down = false;
            return;
        }
        if (input.left) { menuMove(-1); input.left = false; }
        if (input.right) { menuMove(1); input.right = false; }
        if (input.confirmPressed) startLevel(menuSelected);
    }

    private void updatePlaying(float dt, Input input) {
        if (input.pausePressed || input.backPressed) {
            state = State.PAUSED;
            return;
        }
        levelTimer += dt;
        // Dicas de tutorial nos primeiros níveis (apenas uma vez cada).
        if (levelTimer < 0.02f && toastTimer <= 0f) {
            if (level.index == 0) { toast = "Use ◀ ▶ para andar e ⤒ para saltar."; toastTimer = 4.5f; }
            else if (level.index == 1) { toast = "Pisa os cães por cima para os vencer."; toastTimer = 4.5f; }
            else if (level.index == 2) { toast = "Segure ▼ no ar para cair mais rápido."; toastTimer = 4.5f; }
        }
        if (invulnerableTimer > 0) invulnerableTimer -= dt;
        if (squash != 0) squash *= Math.max(0f, 1f - dt * 10f);

        // Plataformas móveis (vaivém horizontal) levam a Yang consigo.
        for (Level.Platform p : level.platforms) {
            p.dx = 0f;
            if (p.moving) {
                float oldX = p.x;
                p.x = p.baseX + (float) Math.sin(time * p.moveSpeed + p.phase) * p.moveRange;
                p.dx = p.x - oldX;
            }
        }
        if (standingOn != null && standingOn.moving) catX += standingOn.dx;

        // Andar.
        float targetVx = 0f;
        if (input.left) { targetVx = -MOVE_SPEED; facing = -1; }
        if (input.right) { targetVx = MOVE_SPEED; facing = 1; }
        float accel = onGround ? 2600f : 1700f;
        if (velX < targetVx) velX = Math.min(targetVx, velX + accel * dt);
        if (velX > targetVx) velX = Math.max(targetVx, velX - accel * dt);
        if (onGround && Math.abs(velX) > 20f) {
            runPhase += dt * Math.abs(velX) * 0.045f;
            stepTimer -= dt * Math.abs(velX);
            if (stepTimer <= 0) {
                stepTimer = 95f;
                soundEvents.add(SoundEvent.STEP);
                if (Math.abs(velX) > 190f) spawnDust(catX + catW / 2f - facing * 16f, catY + catH, 2, 14f);
            }
        }
        if (onGround && Math.abs(prevVelX) > 180f && Math.signum(velX) != Math.signum(prevVelX)
                && Math.abs(velX) > 40f) {
            soundEvents.add(SoundEvent.SKID);
            spawnDust(catX + catW / 2f, catY + catH, 6, 30f);
        }
        prevVelX = velX;

        // Valores de coyote time e jump buffer dependem da ajuda de salto.
        float coyoteTime = progress.assistEnabled ? COYOTE_TIME_ASSIST : COYOTE_TIME_NO_ASSIST;
        float jumpBuffer = progress.assistEnabled ? JUMP_BUFFER_ASSIST : JUMP_BUFFER_NO_ASSIST;

        // Salto: memória do botão + coyote time.
        if (input.jumpPressed) jumpBufferTimer = jumpBuffer;
        else if (jumpBufferTimer > 0) jumpBufferTimer -= dt;
        if (onGround) coyoteTimer = coyoteTime;
        else if (coyoteTimer > 0) coyoteTimer -= dt;

        boolean dropThrough = input.down && standingOn != null && !standingOn.ground;
        if (jumpBufferTimer > 0 && coyoteTimer > 0 && !dropThrough) {
            velY = -JUMP_SPEED;
            onGround = false;
            coyoteTimer = 0f;
            jumpBufferTimer = 0f;
            jumpCutDone = false;
            squash = 0.35f;
            spawnDust(catX + catW / 2f, catY + catH, 5, 34f);
            soundEvents.add(SoundEvent.JUMP);
        }
        // Salto variável: largar o botão a subir corta a subida.
        if (!input.jumpHeld && velY < -260f && !jumpCutDone) {
            velY = -260f;
            jumpCutDone = true;
        }

        // Gravidade: suspensão no topo e queda mais rápida.
        float gravity = GRAVITY;
        if (Math.abs(velY) < 120f && !onGround) gravity *= 0.55f;
        if (velY > 0) gravity *= 1.45f;
        if (input.down && !onGround) gravity *= 2.2f; // queda rápida
        velY = Math.min(MAX_FALL, velY + gravity * dt);

        // Mover e colidir, eixo a eixo.
        catX += velX * dt;
        if (catX < 0) catX = 0;
        if (catX > level.width - catW) catX = level.width - catW;

        float oldBottom = catY + catH;
        catY += velY * dt;
        boolean wasGround = onGround;
        onGround = false;
        standingOn = null;
        for (Level.Platform p : level.platforms) {
            if (p.fallen) continue; // plataforma desmoronada já não colide
            boolean overlapX = catX + catW > p.x + 4 && catX < p.x + p.w - 4;
            if (!overlapX) continue;
            float top = p.y;
            if (velY >= 0 && oldBottom <= top + 14f && catY + catH >= top) {
                if (dropThrough && !p.ground) continue;
                catY = top - catH;
                if (!wasGround && velY > 420f) {
                    squash = -0.3f;
                    spawnDust(catX + catW / 2f, top, velY > 780f ? 12 : 7, 52f);
                    soundEvents.add(SoundEvent.LAND);
                    if (velY > 780f) say("Miau!");
                }
                velY = 0f;
                onGround = true;
                standingOn = p;
            } else if (p.ground && velY < 0 && catY < top + p.h && catY + catH > top + p.h) {
                catY = top + p.h;
                velY = 0f;
            }
        }

        // Plataformas desmoronáveis: começam a cair quando pisadas.
        if (standingOn != null && standingOn.crumbling && !standingOn.fallen) {
            if (!standingOn.crumblingActive) {
                standingOn.crumblingActive = true;
                standingOn.crumbleTimer = 0.6f; // segundos até cair
                spawnDust(standingOn.x + standingOn.w / 2f, standingOn.y, 4, 24f);
                soundEvents.add(SoundEvent.SKID); // leve aviso de madeira a ranger
            } else {
                standingOn.crumbleTimer -= dt;
                if (standingOn.crumbleTimer <= 0f) {
                    standingOn.fallen = true;
                    standingOn.crumblingActive = false;
                    spawnBurst(standingOn.x + standingOn.w / 2f, standingOn.y, 14,
                            new int[]{0xFF8A5A33, 0xFF6B4226, 0xFFFFFFFF}, 150f, 0.7f, 5f, 160f, 0);
                    soundEvents.add(SoundEvent.DENIED);
                    say("Miau?!");
                    // A Yang estava em cima: cai com a plataforma.
                    if (standingOn != null) {
                        onGround = false;
                        standingOn = null;
                    }
                }
            }
        }

        // Cair num buraco.
        if (catY > Draw.HEIGHT + 160f) {
            loseLife("Miaaaau!");
            return;
        }

        updateDogs(dt);
        checkPickupsAndHazards();

        // Chegar à casinha.
        if (catX + catW >= level.goalX && onGround) {
            completeLevel();
            return;
        }

        // Câmara segue a Yang, antecipando a direção.
        float targetCam = catX - Draw.WIDTH * 0.38f + facing * 60f;
        targetCam = Math.max(0f, Math.min(level.width - Draw.WIDTH, targetCam));
        cameraX += (targetCam - cameraX) * Math.min(1f, dt * 6f);
    }

    private void updateDogs(float dt) {
        for (Level.Dog dog : level.dogs) {
            if (dog.stomped) {
                dog.stompTimer -= dt;
                if (dog.stompTimer <= 0) dog.stomped = false;
                continue;
            }
            dog.x += dog.dir * dog.speed * dt;
            if (dog.x < dog.minX) { dog.x = dog.minX; dog.dir = 1; }
            if (dog.x > dog.maxX) { dog.x = dog.maxX; dog.dir = -1; }
            // A Yang bufa quando um cão se aproxima (com cooldown temporal).
            if (dog.hissCooldown > 0) dog.hissCooldown -= dt;
            if (!dog.hissed && dog.hissCooldown <= 0 && Math.abs(dog.x - catX) < 150f && Math.abs(catY + catH - dog.y) < 60f) {
                dog.hissed = true;
                dog.hissCooldown = 3f; // 3 segundos de cooldown
                soundEvents.add(SoundEvent.BARK);
                soundEvents.add(SoundEvent.MEOW_HISS);
                say("Fssst!");
            }
            if (Math.abs(dog.x - catX) > 400f) dog.hissed = false; // distância aumentada
        }
    }

    private void checkPickupsAndHazards() {
        float cx = catX + catW / 2f;
        float cy = catY + catH / 2f;

        for (Level.Fish fish : level.fish) {
            if (!fish.taken && Math.abs(fish.x - cx) < 36f && Math.abs(fish.y - cy) < 40f) {
                fish.taken = true;
                fishCaught++;
                fishCombo++;
                fishComboTimer = 4f;
                progress.fishLifetime++;
                score += 50 + fishCombo * 10;
                spawnBurst(fish.x, fish.y, 12,
                        new int[]{0xFFFFC93C, 0xFFFF9F43, 0xFFFFFFFF}, 130f, 0.55f, 4f, 120f, 1);
                soundEvents.add(SoundEvent.FISH);
                soundEvents.add(SoundEvent.MEOW_HAPPY);
                say("Mrrp!");
                if (listener != null) listener.onProgressChanged();
            }
        }

        if (level.yarn != null && !level.yarn.taken
                && Math.abs(level.yarn.x - cx) < 40f && Math.abs(level.yarn.y - cy) < 44f) {
            level.yarn.taken = true;
            lives++;
            progress.yarnsCollected++;
            progress.bestYarn[level.index] = true; // marca novelo na melhor corrida
            score += 200;
            spawnBurst(level.yarn.x, level.yarn.y, 16,
                    new int[]{0xFFFF6B9D, 0xFFFF9EC4, 0xFFFFFFFF}, 110f, 0.9f, 6f, -70f, 2);
            soundEvents.add(SoundEvent.MEOW_PURR);
            say("Miau!");
            toast = "Vida extra! A Yang tem " + lives + " vidas";
            toastTimer = 2.2f;
            if (listener != null) listener.onProgressChanged();
        }

        for (Level.Checkpoint cp : level.checkpoints) {
            if (!cp.active && cx >= cp.x) {
                cp.active = true;
                respawnX = cp.x;
                soundEvents.add(SoundEvent.CHECKPOINT);
                soundEvents.add(SoundEvent.MEOW_PURR);
                soundEvents.add(SoundEvent.MEOW_HAPPY); // som extra de celebração
                // Partículas mais abundantes: duas explosões
                spawnBurst(cp.x + 20f, Level.GROUND_Y - 76f, 24,
                        new int[]{0xFF57A639, 0xFFFFC93C, 0xFF7DFFB2, 0xFFFFFFFF}, 160f, 0.9f, 5f, 80f, 3);
                spawnBurst(cp.x + 20f, Level.GROUND_Y - 76f, 12,
                        new int[]{0xFF57A639, 0xFFFFC93C}, 100f, 0.5f, 3f, -50f, 2);
                toast = "✦ Ponto de controlo! ✦";
                toastTimer = 2.0f;
            }
        }

        // Almofadas/molas lançam a Yang bem alto.
        for (Level.Cushion cushion : level.cushions) {
            if (cushion.squash > 0) cushion.squash = Math.max(0f, cushion.squash - 0.06f);
            boolean over = cx > cushion.x - 30f && cx < cushion.x + 30f;
            boolean touching = catY + catH >= Level.GROUND_Y - 26f && catY + catH <= Level.GROUND_Y + 6f;
            // Só ativar se estiver no chão ou a subir devagar (não a cair rápido)
            if (over && touching && (onGround || velY > -20f)) {
                velY = -1180f;
                onGround = false;
                jumpCutDone = true; // a mola manda: não cortar este salto
                cushion.squash = 1f;
                spawnBurst(cushion.x, Level.GROUND_Y - 26f, 10,
                        new int[]{0xFFFF6B9D, 0xFFFF9EC4, 0xFFFFFFFF}, 120f, 0.5f, 4f, 160f, 0);
                progress.cushionsUsed++;
                soundEvents.add(SoundEvent.BOUNCE);
                soundEvents.add(SoundEvent.MEOW_SURPRISE);
                say("Miau?!");
                if (listener != null) listener.onProgressChanged();
            }
        }

        if (invulnerableTimer > 0) return;

        // Poças: visíveis por cima do chão, tiram uma vida.
        if (onGround && standingOn != null && standingOn.ground) {
            for (Level.Puddle puddle : level.puddles) {
                if (cx > puddle.x + 4f && cx < puddle.x + puddle.w - 4f) {
                    puddleDamage = true;
                    soundEvents.add(SoundEvent.SPLASH);
                    loseLife("Fssst! Miaaaau!");
                    return;
                }
            }
        }

        // Cães: pisar por cima vence; tocar de lado perde vida.
        for (Level.Dog dog : level.dogs) {
            if (dog.stomped) continue;
            boolean overlapX = catX + catW > dog.x + 6 && catX < dog.x + 46f;
            boolean overlapY = catY + catH > dog.y - 34f && catY < dog.y;
            if (!overlapX || !overlapY) continue;
            if (velY > 60f && catY + catH < dog.y - 12f) {
                dog.stomped = true;
                dog.stompTimer = 4f;
                velY = -560f;
                progress.dogsStomped++;
                score += 100;
                spawnBurst(dog.x + 26f, dog.y - 34f, 16,
                        new int[]{0xFFFFC93C, 0xFFFFFFFF, 0xFFFF9F43}, 150f, 0.65f, 5f, 140f, 1);
                soundEvents.add(SoundEvent.STOMP);
                soundEvents.add(SoundEvent.MEOW_HAPPY);
                say("Mrrp!");
                if (listener != null) listener.onProgressChanged();
            } else {
                loseLife("Miaaaau!");
                return;
            }
        }
    }

    private void loseLife(String cry) {
        // Feedback antes do respawn: clarão vermelho + faíscas no sítio do dano.
        hurtTimer = 0.55f;
        shakeTimer = 0.22f;
        shakeLevel = -1; // shake da camara (nao e o abanão do tile no menu)
        spawnBurst(catX + catW / 2f, Math.min(catY + catH / 2f, Draw.HEIGHT - 30f), 18,
                new int[]{0xFFFF5A5A, 0xFFFF9EC4, 0xFFFFFFFF}, 170f, 0.6f, 4.5f, 200f, 1);
        lives--;
        tookDamage = true;
        fishCombo = 0;
        soundEvents.add(SoundEvent.MEOW_HURT);
        say(cry);
        if (lives <= 0) {
            soundEvents.add(SoundEvent.GAME_OVER);
            state = State.GAME_OVER;
        } else {
            placeCatAt(respawnX);
            cameraX = Math.max(0f, Math.min(level.width - Draw.WIDTH, respawnX - Draw.WIDTH * 0.38f));
        }
    }

    private void say(String text) {
        speech = text;
        speechTimer = 1.1f;
    }

    // ---------------- Ponteiro (rato/toque), coordenadas virtuais 960x540 ----------------

    /** Toque/clique simples. Devolve true se consumiu (menu, pausas, etc.). */
    public boolean onTap(float x, float y) {
        if (photoMode) {
            if (inside(x, y, Renderer.PHOTO_SAVE_RECT)) takePhoto(false);
            else if (inside(x, y, Renderer.PHOTO_SHARE_RECT)) takePhoto(true);
            else if (inside(x, y, Renderer.PHOTO_EXIT_RECT)) exitPhotoMode();
            return true;
        }
        if (onPointerDown(x, y)) { onPointerUp(); return true; }
        if (settingsOpen) return true;
        switch (state) {
            case MENU -> {
                // Botões Play Games, definições e modo foto.
                if (inside(x, y, Renderer.PHOTO_BTN_RECT)) { enterPhotoMode(); return true; }
                if (inside(x, y, Renderer.ACHIEVEMENTS_RECT)) { showAchievements(); return true; }
                if (inside(x, y, Renderer.LEADERBOARDS_RECT)) { showLeaderboards(); return true; }
                // Tiles do bloco visível.
                for (int i = 0; i < Progress.BLOCK_SIZE; i++) {
                    int index = menuBlock * Progress.BLOCK_SIZE + i;
                    float[] r = Renderer.tileRect(i, index == menuSelected);
                    if (inside(x, y, r)) {
                        if (index == menuSelected && progress.isUnlocked(index)) {
                            startLevel(index);
                        } else {
                            selectLevel(index);
                        }
                        return true;
                    }
                }
                // Setas de bloco.
                if (inside(x, y, Renderer.BLOCK_PREV_RECT)) { menuBlockMove(-1); return true; }
                if (inside(x, y, Renderer.BLOCK_NEXT_RECT)) { menuBlockMove(1); return true; }
                // Botão Jogar.
                if (inside(x, y, Renderer.PLAY_RECT)) { startLevel(menuSelected); return true; }
                return false;
            }
            case PAUSED -> {
                if (!settingsOpen && inside(x, y, Renderer.PHOTO_PAUSE_RECT)) {
                    enterPhotoMode();
                } else if (!settingsOpen) {
                    state = State.PLAYING;
                }
                return true;
            }
            case LEVEL_COMPLETE -> {
                int next = level.index + 1;
                if (next < Progress.TOTAL_LEVELS) startLevel(next);
                return true;
            }
            case GAME_OVER -> { startLevel(level.index); return true; }
            case VICTORY -> { state = State.MENU; return true; }
            default -> { return false; }
        }
    }

    private static boolean inside(float x, float y, float[] r) {
        return x >= r[0] && x <= r[0] + r[2] && y >= r[1] && y <= r[1] + r[3];
    }
}
