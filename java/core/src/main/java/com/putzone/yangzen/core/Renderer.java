package com.putzone.yangzen.core;

/**
 * Desenha o jogo todo com as primitivas de Draw.
 *
 * Gráficos aproximados aos do Space web Yang Zen: céu vivo em
 * degradê com nuvens à deriva, pássaros, estrelas cadentes e
 * partículas próprias de cada cenário (pétalas, folhas, neve,
 * chuva, confetes, pirilampos, aurora...), colinas em três camadas
 * com árvores/casas/cristais, plataformas com relva ondulada,
 * flores a abanar e sombras suaves, e a Yang e os cães com
 * animação mais rica (cauda em onda, galope, orelhas, bochechas).
 *
 * Menu estilo PlayStation: fila horizontal de tiles quadrados sobre o
 * cenário do nível selecionado, tile focado maior com contorno branco
 * e brilho, título grande por baixo, botão Jogar em pílula branca e
 * os símbolos △○×□ discretos no fundo. Só aparecem os 10 níveis do
 * bloco atual; os bloqueados ficam a cinzento com cadeado.
 *
 * Tudo é determinístico (hash da posição no mundo) e limitado em
 * quantidade, para manter o desempenho no telemóvel.
 */
public class Renderer {
    // Retângulos partilhados com a deteção de toques no Game.
    public static final float[] PLAY_RECT = {380, 428, 200, 52};
    public static final float[] BLOCK_PREV_RECT = {24, 196, 44, 64};
    public static final float[] BLOCK_NEXT_RECT = {892, 196, 44, 64};
    // Painel de volume (sliders deslizáveis, como no Space).
    public static final float[] SETTINGS_PANEL_RECT = {280, 150, 400, 250};
    public static final float[] MUSIC_SLIDER_RECT = {330, 232, 300, 34};
    public static final float[] SOUND_SLIDER_RECT = {330, 302, 300, 34};
    public static final float[] MUTE_RECT = {330, 348, 150, 38};
    public static final float[] SETTINGS_CLOSE_RECT = {496, 348, 134, 38};
    // Botões do menu: conquistas/tabelas Play Games e definições.
    public static final float[] ACHIEVEMENTS_RECT = {138, 428, 222, 52};
    public static final float[] LEADERBOARDS_RECT = {600, 428, 222, 52};
    public static final float[] SETTINGS_BTN_RECT = {832, 66, 52, 52};
    // Ecrã de definições completo (só no menu).
    public static final float[] FULL_SETTINGS_PANEL_RECT = {250, 52, 460, 448};
    public static final float[] FULL_MUSIC_SLIDER_RECT = {330, 150, 300, 34};
    public static final float[] FULL_SOUND_SLIDER_RECT = {330, 218, 300, 34};
    public static final float[] FULL_MUTE_RECT = {330, 272, 300, 42};
    public static final float[] FULL_VIBRATION_RECT = {330, 326, 300, 42};
    public static final float[] FULL_ASSIST_RECT = {330, 380, 300, 42};
    public static final float[] RESET_PROGRESS_RECT = {330, 434, 300, 42};
    public static final float[] CONFIRM_RESET_RECT = {330, 434, 145, 42};
    public static final float[] CANCEL_RESET_RECT = {485, 434, 145, 42};
    public static final float[] FULL_SETTINGS_CLOSE_RECT = {405, 480, 150, 42};
    // Modo foto: botão no menu, botão na pausa e barra de ações da foto.
    public static final float[] PHOTO_BTN_RECT = {768, 66, 52, 52};
    public static final float[] PHOTO_PAUSE_RECT = {360, 448, 240, 46};
    public static final float[] PHOTO_SAVE_RECT = {212, 478, 168, 48};
    public static final float[] PHOTO_SHARE_RECT = {396, 478, 168, 48};
    public static final float[] PHOTO_EXIT_RECT = {580, 478, 168, 48};

    /** Retângulo do tile i (0..9) no menu. */
    public static float[] tileRect(int i, boolean selected) {
        float size = selected ? 86f : 68f;
        float gap = 10f;
        float totalW = 10 * 68f + 9 * gap;
        float startX = (Draw.WIDTH - totalW) / 2f;
        float x = startX + i * (68f + gap) - (selected ? 9f : 0f);
        float y = 196f - (selected ? 18f : 0f);
        return new float[]{x, y, size, size};
    }

    public static void draw(Game g, Draw d) {
        if (g.photoMode) { // cena congelada, sem HUD: só a barra da foto
            drawLevel(g, d);
            if (!g.photoCapture) drawPhotoBar(g, d);
            if (!g.photoCapture && g.toastTimer > 0 && !g.toast.isEmpty()) {
                float w = 460f;
                d.roundRect((Draw.WIDTH - w) / 2f, 52f, w, 40f, 20f, 0xDD1A1A2E);
                d.text(g.toast, Draw.WIDTH / 2f, 78f, 18f, 0xFFFFFFFF, true, 1);
            }
            if (!g.photoCapture && g.photoFlashTimer > 0) {
                int a = (int) (0xCC * Math.min(1f, g.photoFlashTimer / 0.35f));
                d.rect(0, 0, Draw.WIDTH, Draw.HEIGHT, (a << 24) | 0xFFFFFF);
            }
            return;
        }
        switch (g.state) {
            case MENU -> drawMenu(g, d);
            default -> {
                drawLevel(g, d);
                drawHud(g, d);
                if (g.state == Game.State.PAUSED) drawPause(g, d);
                if (g.state == Game.State.LEVEL_COMPLETE) drawLevelComplete(g, d);
                if (g.state == Game.State.GAME_OVER) drawGameOver(g, d);
                if (g.state == Game.State.VICTORY) drawVictory(g, d);
            }
        }
        if (g.state == Game.State.MENU) { drawSettingsButton(g, d); drawPhotoButton(g, d); }
        if (g.settingsOpen) drawSettings(g, d);
        drawOverlays(g, d);
        if (g.toastTimer > 0 && !g.toast.isEmpty()) {
            float w = 420f;
            float pop = Math.min(1f, g.toastTimer * 4f);
            d.roundRect((Draw.WIDTH - w) / 2f, 62f - pop * 6f, w, 40f, 20f, 0xDD1A1A2E);
            d.roundRect((Draw.WIDTH - w) / 2f + 3f, 65f - pop * 6f, w - 6f, 14f, 7f, 0x22FFFFFF);
            d.text(g.toast, Draw.WIDTH / 2f, 88f - pop * 6f, 19f, 0xFFFFFFFF, true, 1);
        }
    }

    /** Vinheta de dano, cartão de entrada do nível e fade de transição. */
    private static void drawOverlays(Game g, Draw d) {
        if (g.hurtTimer > 0) {
            float k = Math.min(1f, g.hurtTimer / 0.55f);
            for (int band = 0; band < 4; band++) { // vinheta suave, sem arestas duras
                int a = (int) (0x3D * k * (4 - band) / 4f);
                float inset = band * 22f;
                int c = alpha(0xFFFF2E2E, a);
                d.rect(inset, inset, Draw.WIDTH - inset * 2f, 24f, c);
                d.rect(inset, Draw.HEIGHT - inset - 24f, Draw.WIDTH - inset * 2f, 24f, c);
                d.rect(inset, inset, 26f, Draw.HEIGHT - inset * 2f, c);
                d.rect(Draw.WIDTH - inset - 26f, inset, 26f, Draw.HEIGHT - inset * 2f, c);
            }
        }
        if (g.state == Game.State.PLAYING && g.level != null && g.levelIntroTimer > 0) {
            float t = g.levelIntroTimer; // 1.7 -> 0
            float in = Math.min(1f, (1.7f - t) / 0.35f);
            float out = Math.min(1f, t / 0.45f);
            float k = Math.min(in, out);
            float slide = (1f - in) * -46f;
            int a = (int) (0xE6 * k);
            float w = 430f, x = Draw.WIDTH / 2f - w / 2f, y = 74f + slide;
            d.roundRect(x + 3f, y + 5f, w, 58f, 18f, alpha(0xFF000000, a / 3));
            d.roundRect(x, y, w, 58f, 18f, alpha(0xFF1A1A2E, a));
            d.roundRect(x + 8f, y + 5f, w - 16f, 20f, 10f, alpha(0xFFFFFFFF, a / 6));
            d.text("Nível " + (g.level.index + 1) + " · " + g.level.name,
                    Draw.WIDTH / 2f, y + 38f, 26f, alpha(0xFFFFFFFF, a), true, 1);
        }
        if (g.fadeTimer > 0) {
            int a = (int) (0xFF * Math.min(1f, g.fadeTimer / 0.45f));
            d.rect(0, 0, Draw.WIDTH, Draw.HEIGHT, alpha(0xFF0B0B18, a));
        }
    }

    /** Partículas de feedback em coordenadas do mundo. */
    private static void drawParticles(Game g, Draw d) {
        for (Game.Particle pt : g.particles) {
            float x = pt.x - g.cameraX;
            if (x < -30f || x > Draw.WIDTH + 30f) continue;
            float k = Math.max(0f, pt.life / pt.maxLife);
            int a = (int) (0xE6 * k);
            int c = alpha(pt.color, a);
            float sz = pt.size * (0.5f + 0.5f * k);
            switch (pt.shape) {
                case 1 -> { // faísca em cruz
                    d.line(x - sz, pt.y, x + sz, pt.y, 2.4f, c);
                    d.line(x, pt.y - sz, x, pt.y + sz, 2.4f, c);
                    d.circle(x, pt.y, sz * 0.32f, alpha(0xFFFFFFFF, a));
                }
                case 2 -> d.text("♥", x, pt.y, sz * 2.4f, c, true, 1);
                case 3 -> d.rect(x - sz / 2f, pt.y - sz / 4f, sz, sz * (0.3f + 0.7f * k), c);
                default -> d.circle(x, pt.y, sz, alpha(pt.color, a / 2));
            }
        }
    }

    // ---------------- Utilidades de cor e acaso determinístico ----------------

    private static int mix(int a, int b, float t) {
        int aa = (a >>> 24) & 0xFF, ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF, br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        return ((int) (aa + (ba - aa) * t) << 24) | ((int) (ar + (br - ar) * t) << 16)
                | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    private static int alpha(int color, int a) {
        return (a << 24) | (color & 0x00FFFFFF);
    }

    /** Pseudo-aleatório estável entre 0 e 1 a partir de um inteiro. */
    private static float hash(int n) {
        int x = n * 1103515245 + 12345;
        x = (x >>> 16) ^ x;
        x = x * 1103515245 + 12345;
        return ((x >>> 9) & 0x7FFFFF) / (float) 0x800000;
    }

    private static float wrap(float v, float period) {
        float r = v % period;
        return r < 0 ? r + period : r;
    }

    // ---------------- Menu estilo PlayStation ----------------

    private static void drawMenu(Game g, Draw d) {
        Themes.Theme theme = Themes.of(g.menuSelected);
        int themeIndex = g.menuSelected % Themes.ALL.length;
        drawBackground(d, theme, themeIndex, 0f, g.time);
        // Símbolos discretos no fundo.
        int ghost = theme.night ? 0x22FFFFFF : 0x22000000;
        d.text("△", 90, 130, 64, ghost, true, 1);
        d.text("○", 870, 120, 64, ghost, true, 1);
        d.text("×", 150, 470, 64, ghost, true, 1);
        d.text("□", 820, 480, 64, ghost, true, 1);

        int ink = theme.night ? 0xFFFFFFFF : 0xFF1A1A2E;
        // Título com sombra e brilho, como no Space.
        d.text("Yang Zen", Draw.WIDTH / 2f + 3f, 69f, 48f, 0x55000000, true, 1);
        d.text("Yang Zen", Draw.WIDTH / 2f, 66f, 48f, ink, true, 1);
        d.text("A Yang, a gata branca de olhos verdes", Draw.WIDTH / 2f, 94f, 18f, ink, false, 1);
        String blockLabel = "Bloco " + (g.menuBlock + 1) + " de " + g.progress.visibleBlocks()
                + " · Níveis " + (g.menuBlock * 10 + 1) + "–" + (g.menuBlock * 10 + 10);
        d.roundRect(Draw.WIDTH / 2f - 150f, 112f, 300f, 56f, 18f, theme.night ? 0x661A1A2E : 0x66FFFFFF);
        d.text(blockLabel, Draw.WIDTH / 2f, 136f, 20f, ink, true, 1);
        String done = g.progress.completedCount() + " de 30 completos · "
                + g.progress.totalStars() + " ★";
        d.text(done, Draw.WIDTH / 2f, 160f, 16f, ink, false, 1);

        // Setas de bloco (só para blocos já desbloqueados).
        if (g.menuBlock > 0) d.text("‹", 46, 242, 52, ink, true, 1);
        if (g.menuBlock < g.progress.visibleBlocks() - 1) d.text("›", 914, 242, 52, ink, true, 1);

        // Tiles dos 10 níveis do bloco, cada um uma mini-cena do cenário.
        for (int i = 0; i < Progress.BLOCK_SIZE; i++) {
            int index = g.menuBlock * Progress.BLOCK_SIZE + i;
            boolean selected = index == g.menuSelected;
            boolean unlocked = g.progress.isUnlocked(index);
            float[] r = tileRect(i, selected);
            float x = r[0], y = r[1], s = r[2];
            if (index == g.shakeLevel && g.shakeTimer > 0) {
                x += (float) Math.sin(g.time * 60f) * 4f;
            }
            Themes.Theme t = Themes.of(index);
            if (selected) { // levanta e cresce um nadinha ao ser escolhido
                float lift = g.selectTimer > 0 ? (float) Math.sin(g.selectTimer / 0.35f * Math.PI) : 0f;
                float grow = 1f + lift * 0.07f + (float) Math.sin(g.time * 2.6f) * 0.012f;
                float ns = s * grow;
                x -= (ns - s) / 2f; y -= (ns - s) / 2f + lift * 5f; s = ns;
            }
            // Sombra projetada + extrusão 3D do tile (lado e base escuros).
            d.oval(x + 2f, y + s + 4f, s, 12f, 0x33000000);
            d.triangle(x + s, y + 6f, x + s + 6f, y - 3f, x + s + 6f, y + s - 2f, 0xFF23233A);
            d.triangle(x + s, y + 6f, x + s, y + s, x + s + 6f, y + s - 2f, 0xFF23233A);
            d.triangle(x + 6f, y + s, x + s, y + s, x + s + 6f, y + s - 2f, 0xFF17172B);
            d.triangle(x + 6f, y + s, x + 15f, y + s - 9f, x + s + 6f, y + s - 2f, 0xFF17172B);
            d.roundRect(x + 3f, y + 5f, s, s, 12f, 0x33000000);
            if (unlocked) {
                d.verticalGradient(x, y, s, s * 0.8f, t.skyTop, t.skyBottom);
                d.roundRect(x, y, s, s, 12f, 0x00000000);
                if (t.night) {
                    for (int st = 0; st < 6; st++) {
                        d.circle(x + s * (0.12f + hash(index * 31 + st) * 0.76f),
                                y + s * (0.1f + hash(index * 57 + st) * 0.3f), 1.6f, 0xCCFFFFFF);
                    }
                }
                d.circle(x + s * 0.78f, y + s * 0.24f, s * 0.16f, alpha(t.accent, 0x55));
                d.circle(x + s * 0.78f, y + s * 0.24f, s * 0.11f, t.accent);
                d.oval(x + 3f, y + s * 0.52f, s * 0.72f, s * 0.4f, mix(t.hill, t.skyBottom, 0.35f));
                d.oval(x + s * 0.34f, y + s * 0.58f, s * 0.62f, s * 0.38f, t.hill);
                d.rect(x + 2f, y + s * 0.78f, s - 4f, s * 0.2f, t.ground);
                d.rect(x + 2f, y + s * 0.78f, s - 4f, s * 0.07f, t.groundTop);
                float bob = selected ? (float) Math.abs(Math.sin(g.time * 4f)) * 3f : 0f;
                drawCat(d, x + s * 0.5f, y + s * 0.8f - bob, 0.55f, 1,
                        selected ? g.time * 6f : 0f, bob > 1.5f, false);
            } else {
                d.verticalGradient(x, y, s, s, 0xFF454B59, 0xFF2E333F);
                drawLock(d, x + s / 2f, y + s / 2f - 4f, s * 0.36f);
            }
            if (selected) {
                // Contorno branco com brilho pulsante.
                int glow = alpha(0xFFFFFFFF, 0x66 + (int) (0x33 * Math.sin(g.time * 4f)));
                for (float o : new float[]{7f, 3.5f}) {
                    int c = o > 4f ? glow : 0xFFFFFFFF;
                    d.line(x - o, y - o, x + s + o, y - o, 3.5f, c);
                    d.line(x - o, y + s + o, x + s + o, y + s + o, 3.5f, c);
                    d.line(x - o, y - o, x - o, y + s + o, 3.5f, c);
                    d.line(x + s + o, y - o, x + s + o, y + s + o, 3.5f, c);
                }
            }
            if (selected && unlocked) { // faíscas a subir à volta do tile escolhido
                for (int sp = 0; sp < 6; sp++) {
                    float ph = wrap(g.time * 0.55f + sp / 6f, 1f);
                    float sx = x + s * (0.08f + hash(sp * 37 + index) * 0.84f)
                            + (float) Math.sin(g.time * 3f + sp * 2f) * 3f;
                    float sy = y + s - ph * (s + 26f);
                    d.circle(sx, sy, 2.6f * (1f - ph) + 0.8f,
                            alpha(0xFFFFC93C, (int) (0xCC * (1f - ph))));
                }
            }
            d.text(String.valueOf(index + 1), x + s / 2f, y + s + 22f, 17f, ink, true, 1);
            if (g.progress.completed[index]) {
                d.roundRect(x + s / 2f - 26f, y + 4f, 52f, 20f, 10f, 0xAA1A1A2E);
                d.text("★".repeat(Math.max(1, g.progress.stars[index])),
                        x + s / 2f, y + 19f, 14f, 0xFFFFC93C, true, 1);
                // Indicador de novelo apanhado na melhor corrida
                if (g.progress.bestYarn[index]) {
                    d.text("🧶", x + s / 2f + 28f, y + 19f, 14f, 0xFFFF9EC4, true, 0);
                }
            }
        }

        // Detalhe do nível selecionado.
        Level sel = LevelGenerator.generate(g.menuSelected);
        String title = "Nível " + (g.menuSelected + 1) + " · " + sel.name;
        d.text(title, Draw.WIDTH / 2f + 2f, 350f, 30f, 0x44000000, true, 1);
        d.text(title, Draw.WIDTH / 2f, 348f, 30f, ink, true, 1);
        String chips = sel.fish.size() + " peixes · Patinhas " + "●".repeat(sel.difficultyPaws()) + "○".repeat(5 - sel.difficultyPaws())
                + " " + sel.difficultyLabel();
        if (g.progress.completed[g.menuSelected]) {
            chips += " · Melhor: " + g.progress.bestFish[g.menuSelected] + "/" + sel.fish.size() + " peixes";
        } else if (!g.progress.isUnlocked(g.menuSelected)) {
            chips = "Passa o nível " + g.menuSelected + " para desbloquear";
        }
        d.roundRect(Draw.WIDTH / 2f - 230f, 358f, 460f, 34f, 17f, theme.night ? 0x661A1A2E : 0x66FFFFFF);
        d.text(chips, Draw.WIDTH / 2f, 380f, 18f, ink, false, 1);

        drawForeground(d, theme, themeIndex, 0f, g.time);
        // Botão Jogar em pílula branca, a pulsar de leve.
        float pulse = 1f + (float) Math.sin(g.time * 3f) * 0.015f;
        float bw = PLAY_RECT[2] * pulse, bh = PLAY_RECT[3] * pulse;
        float bx = Draw.WIDTH / 2f - bw / 2f, by = PLAY_RECT[1] + PLAY_RECT[3] / 2f - bh / 2f;
        d.roundRect(bx + 3f, by + 6f, bw, bh, bh / 2f, 0x44000000);
        d.roundRect(bx, by, bw, bh, bh / 2f, 0xFFFFFFFF);
        d.roundRect(bx + 8f, by + 5f, bw - 16f, bh * 0.38f, bh * 0.19f, 0xFFF2F2F7);
        d.text("▶  Jogar", Draw.WIDTH / 2f, PLAY_RECT[1] + 35f, 24f, 0xFF1A1A2E, true, 1);
        // Botões Play Games, um de cada lado do Jogar.
        drawMenuButton(d, ACHIEVEMENTS_RECT, "★  Conquistas");
        drawMenuButton(d, LEADERBOARDS_RECT, "♛  Tabelas");
        d.text("Setas escolhem · Enter joga · 📷 modo foto · ⚙ definições", Draw.WIDTH / 2f, 516f, 15f, ink, false, 1);
    }

    private static void drawLock(Draw d, float cx, float cy, float s) {
        d.roundRect(cx - s / 2f, cy - s * 0.1f, s, s * 0.8f, 6f, 0xFF9AA3B2);
        d.roundRect(cx - s / 2f, cy - s * 0.1f, s, s * 0.28f, 6f, 0xFFB7C0CF);
        d.oval(cx - s * 0.32f, cy - s * 0.75f, s * 0.64f, s * 0.8f, 0xFF9AA3B2);
        d.oval(cx - s * 0.18f, cy - s * 0.6f, s * 0.36f, s * 0.5f, 0xFF3A3F4A);
        d.circle(cx, cy + s * 0.2f, s * 0.11f, 0xFF3A3F4A);
        d.rect(cx - s * 0.035f, cy + s * 0.2f, s * 0.07f, s * 0.22f, 0xFF3A3F4A);
    }

    // ---------------- Céu vivo e cenário de fundo ----------------

    private static void drawBackground(Draw d, Themes.Theme theme, int themeIndex, float cam, float time) {
        // Céu em degradê de três tons, como no Space.
        int mid = mix(theme.skyTop, theme.skyBottom, 0.55f);
        d.verticalGradient(0, 0, Draw.WIDTH, Draw.HEIGHT * 0.55f, theme.skyTop, mid);
        d.verticalGradient(0, Draw.HEIGHT * 0.55f, Draw.WIDTH, Draw.HEIGHT * 0.45f, mid, theme.skyBottom);

        boolean cave = themeIndex == 9;
        if (theme.night && !cave) drawStars(d, cam, time);
        if (themeIndex == 11) drawAurora(d, time);
        if (!cave) drawSunMoon(d, theme, time);
        if (!cave) drawClouds(d, theme, themeIndex, cam, time);
        if (!theme.night && themeIndex != 10) drawBirds(d, cam, time);
        if (!cave) drawFarMountains(d, theme, cam, time);
        drawHills(d, theme, themeIndex, cam, time);
        // Névoa atmosférica sobre a base das colinas: separa os planos.
        d.verticalGradient(0, 372f, Draw.WIDTH, 96f,
                alpha(theme.skyBottom, 0), alpha(theme.skyBottom, theme.night ? 0x40 : 0x59));
        if (cave) drawCrystals(d, theme, cam, time);
    }

    /** Cordilheira longínqua, enorme e pálida (parallax quase parado = longe). */
    private static void drawFarMountains(Draw d, Themes.Theme theme, float cam, float time) {
        int far = mix(theme.hill, theme.skyBottom, 0.72f);
        int farDark = mix(theme.hill, theme.skyBottom, 0.58f);
        float spacing = 340f;
        int start = (int) Math.floor((cam * 0.05f) / spacing) - 1;
        for (int k = start; k < start + 5; k++) {
            float x = k * spacing + hash(k * 7 + 3) * 90f - cam * 0.05f;
            float h = 215f + hash(k * 13 + 1) * 95f;
            float w = 330f + hash(k * 19) * 130f;
            float base = 468f;
            d.triangle(x - w / 2f, base, x + w / 2f, base, x, base - h, far);
            d.triangle(x, base - h, x + w / 2f, base, x + w * 0.12f, base, farDark); // face em sombra
            d.triangle(x - w * 0.13f, base - h * 0.78f, x + w * 0.13f, base - h * 0.78f,
                    x, base - h, alpha(0xFFFFFFFF, theme.night ? 0x66 : 0xB3)); // pico claro
        }
    }

    private static void drawSunMoon(Draw d, Themes.Theme theme, float time) {
        float cx = 830f, cy = 84f;
        if (theme.night) {
            d.circle(cx, cy, 52f, 0x22FFF7D6);
            d.circle(cx, cy, 42f, 0x33FFF7D6);
            d.circle(cx, cy, 34f, 0xFFF7F3D6);
            d.circle(cx - 6f, cy - 4f, 6f, 0xFFE8E0BC);
            d.circle(cx + 10f, cy + 12f, 4.5f, 0xFFE8E0BC);
            d.circle(cx + 4f, cy - 16f, 3.5f, 0xFFE8E0BC);
            d.circle(cx - 16f, cy - 10f, 30f, theme.skyTop);
        } else {
            // Raios a rodar devagar e halo a respirar.
            float glow = 58f + (float) Math.sin(time * 1.6f) * 5f;
            d.circle(cx, cy, glow, 0x33FFE08A);
            d.circle(cx, cy, 48f, 0x44FFE08A);
            for (int i = 0; i < 12; i++) {
                double a = time * 0.12 + i * Math.PI / 6.0;
                float x1 = cx + (float) Math.cos(a) * 44f, y1 = cy + (float) Math.sin(a) * 44f;
                float x2 = cx + (float) Math.cos(a) * 58f, y2 = cy + (float) Math.sin(a) * 58f;
                d.line(x1, y1, x2, y2, 5f, 0x66FFC93C);
            }
            d.circle(cx, cy, 38f, 0xFFFFE08A);
            d.circle(cx, cy, 30f, 0xFFFFC93C);
            d.circle(cx - 9f, cy - 10f, 11f, 0xFFFFD93C);
        }
    }

    private static void drawStars(Draw d, float cam, float time) {
        for (int i = 0; i < 56; i++) {
            float x = wrap(i * 173f - cam * 0.08f, Draw.WIDTH);
            float y = (i * 97f) % 300f + 14f;
            float tw = 1.4f + (float) Math.sin(time * 3f + i * 1.7f) * 0.9f;
            d.circle(x, y, Math.max(0.6f, tw), alpha(0xFFFFFFFF, 0x99 + (int) (0x55 * Math.sin(time * 2f + i))));
            if (i % 17 == 0) { // estrela maior com brilho em cruz
                d.line(x - 6f, y, x + 6f, y, 1.6f, 0x88FFFFFF);
                d.line(x, y - 6f, x, y + 6f, 1.6f, 0x88FFFFFF);
            }
        }
        // Estrela cadente de vez em quando.
        float cycle = wrap(time, 7f);
        if (cycle < 0.9f) {
            float p = cycle / 0.9f;
            float sx = 180f + hash((int) (time / 7f)) * 500f + p * 260f;
            float sy = 40f + hash((int) (time / 7f) + 9) * 90f + p * 130f;
            for (int i = 0; i < 6; i++) {
                float f = i / 6f;
                d.circle(sx - f * 70f, sy - f * 35f, 3f - f * 2.2f, alpha(0xFFFFFFFF, (int) (0xDD * (1f - f))));
            }
        }
    }

    private static void drawAurora(Draw d, float time) {
        // Fitas lentas de luz verde e violeta sobre as montanhas.
        for (int band = 0; band < 3; band++) {
            int color = band == 1 ? 0x16B388FF : 0x1A7DFFB2;
            for (int i = 0; i < 26; i++) {
                float x = i * 38f;
                float y = 60f + band * 34f + (float) Math.sin(time * 0.5f + i * 0.45f + band * 1.6f) * 22f;
                d.oval(x - 30f, y, 90f, 17f + band * 6f, color);
            }
        }
    }

    private static void drawClouds(Draw d, Themes.Theme theme, int themeIndex, float cam, float time) {
        int base = themeIndex == 10 ? 0xFF6B7B8D : (theme.night ? 0xFF2B3A6B : 0xFFFFFFFF);
        for (int i = 0; i < 7; i++) {
            float depth = i % 2 == 0 ? 0.45f : 1f; // dois planos de nuvens
            float speed = (4f + hash(i * 7 + 1) * 7f) * depth;
            float x = wrap(i * 210f + hash(i * 13) * 120f - cam * (0.05f + depth * 0.11f) + time * speed, Draw.WIDTH + 260f) - 130f;
            float y = 34f + hash(i * 29) * 130f;
            float s = (0.7f + hash(i * 41) * 0.8f) * (0.55f + depth * 0.6f);
            int c = alpha(base, theme.night ? 0x99 : 0xD9);
            int shade = alpha(mix(base, theme.skyTop, 0.35f), theme.night ? 0x88 : 0xB3);
            d.oval(x - 46f * s, y + 8f * s, 92f * s, 30f * s, shade);
            d.oval(x - 52f * s, y, 72f * s, 34f * s, c);
            d.oval(x - 22f * s, y - 16f * s, 58f * s, 40f * s, c);
            d.oval(x + 14f * s, y - 6f * s, 56f * s, 32f * s, c);
            d.oval(x - 30f * s, y + 12f * s, 76f * s, 20f * s, c);
        }
    }

    private static void drawBirds(Draw d, float cam, float time) {
        for (int i = 0; i < 3; i++) {
            float x = wrap(i * 340f + time * (16f + i * 5f) - cam * 0.2f, Draw.WIDTH + 160f) - 80f;
            float y = 70f + i * 36f + (float) Math.sin(time * 1.3f + i * 2f) * 9f;
            float flap = (float) Math.sin(time * 9f + i * 1.8f) * 6f;
            int c = 0xAA2B3A4A;
            d.line(x - 13f, y - flap, x, y + 2f, 3f, c);
            d.line(x, y + 2f, x + 13f, y - flap, 3f, c);
        }
    }

    private static void drawCrystals(Draw d, Themes.Theme theme, float cam, float time) {
        // Gruta: cristais a brilhar no escuro, atrás e à frente.
        for (int i = 0; i < 14; i++) {
            float wx = i * 190f + hash(i * 17) * 90f;
            float x = wrap(wx - cam * 0.35f, Draw.WIDTH + 240f) - 120f;
            float h = 60f + hash(i * 23) * 110f;
            float pulse = 0.75f + 0.25f * (float) Math.sin(time * 2f + i * 1.9f);
            int glow = alpha(theme.accent, (int) (0x33 * pulse));
            d.circle(x, Level.GROUND_Y - h * 0.5f, h * 0.3f, glow);
            d.triangle(x - 16f, Level.GROUND_Y, x + 16f, Level.GROUND_Y, x, Level.GROUND_Y - h,
                    mix(theme.groundTop, theme.accent, 0.35f));
            d.triangle(x - 4f, Level.GROUND_Y, x + 10f, Level.GROUND_Y, x + 2f, Level.GROUND_Y - h * 0.72f,
                    alpha(theme.accent, 0xCC));
            // Estalactites no teto.
            float th = 40f + hash(i * 37) * 70f;
            d.triangle(x - 13f, 0f, x + 13f, 0f, x, th, mix(theme.hill, theme.accent, 0.18f));
        }
    }

    private static void drawHills(Draw d, Themes.Theme theme, int themeIndex, float cam, float time) {
        // Quatro camadas de colinas com parallax e escala crescentes (2.5D).
        for (int layer = 0; layer < 4; layer++) {
            float parallax = 0.08f + layer * 0.15f;
            float offset = -wrap(cam * parallax, 480f);
            int color = layer == 0 ? mix(theme.hill, theme.skyBottom, 0.55f)
                    : layer == 1 ? mix(theme.hill, theme.skyBottom, 0.34f)
                    : layer == 2 ? mix(theme.hill, theme.skyBottom, 0.15f) : theme.hill;
            float baseY = 414f + layer * 27f;
            float hillH = 252f - layer * 36f;
            for (int i = -1; i < 4; i++) {
                float hx = offset + i * 480f - 60f;
                d.oval(hx, baseY - hillH, 560f, hillH * 1.15f, color);
                if ((themeIndex == 5 || themeIndex == 11) && layer == 0) { // neve no topo da colina
                    d.oval(hx + 218f, baseY - hillH + 2f, 124f, 34f, 0xCCFFFFFF);
                }
            }
            // Fila intermédia de cenário, mais pequena e pálida (plano do meio).
            if (layer == 2 && themeIndex != 9) {
                float spacing = 210f;
                int start = (int) Math.floor((cam * parallax) / spacing) - 1;
                for (int k = start; k < start + 7; k++) {
                    float x = k * spacing + hash(k * 23 + themeIndex) * 80f - cam * parallax;
                    if (x < -80f || x > Draw.WIDTH + 80f) continue;
                    drawScenery(d, theme, themeIndex, x, 468f, 0.5f + hash(k * 29) * 0.25f, k + 500, time);
                }
            }
            // Decorações da camada da frente: árvores, casas, cactos...
            if (layer == 3 && themeIndex != 9) {
                float spacing = 150f;
                int start = (int) Math.floor((cam * parallax) / spacing) - 1;
                for (int k = start; k < start + 9; k++) {
                    float x = k * spacing + hash(k * 3 + themeIndex) * 70f - cam * parallax;
                    if (x < -80f || x > Draw.WIDTH + 80f) continue;
                    float y = 492f + hash(k * 5) * 10f;
                    drawScenery(d, theme, themeIndex, x, y, 0.8f + hash(k * 11) * 0.5f, k, time);
                }
            }
        }
    }

    private static void drawScenery(Draw d, Themes.Theme theme, int themeIndex,
                                    float x, float groundY, float s, int seed, float time) {
        int dark = mix(theme.hill, 0xFF000000, 0.28f);
        switch (themeIndex) {
            case 1, 2, 10 -> { // telhados / rua / cidade: casinhas com janelas acesas
                float w = 54f * s, h = (44f + hash(seed) * 30f) * s;
                d.rect(x - w / 2f, groundY - h, w, h, dark);
                d.triangle(x - w / 2f - 5f, groundY - h, x + w / 2f + 5f, groundY - h,
                        x, groundY - h - 20f * s, mix(dark, 0xFF000000, 0.2f));
                for (int wy = 0; wy < 2; wy++) {
                    for (int wx = 0; wx < 2; wx++) {
                        boolean lit = hash(seed * 7 + wy * 3 + wx) > 0.45f;
                        d.rect(x - w * 0.3f + wx * w * 0.38f, groundY - h + 10f * s + wy * 20f * s,
                                9f * s, 11f * s, lit ? 0xFFFFE08A : alpha(0xFF000000, 0x55));
                    }
                }
            }
            case 3 -> { // praia: palmeira a abanar
                float sway = (float) Math.sin(time * 1.4f + seed) * 4f;
                d.line(x, groundY, x + sway, groundY - 58f * s, 7f * s, 0xFF8A6A45);
                for (int i = 0; i < 5; i++) {
                    double a = Math.PI * (0.08 + i * 0.21);
                    d.line(x + sway, groundY - 58f * s,
                            x + sway + (float) Math.cos(a) * 34f * s,
                            groundY - 58f * s - (float) Math.sin(a) * 20f * s + 8f * s, 5f * s, 0xFF3E9E6B);
                }
            }
            case 5, 11 -> { // neve / aurora: pinheiros
                d.rect(x - 3f * s, groundY - 14f * s, 6f * s, 14f * s, 0xFF5A4230);
                for (int i = 0; i < 3; i++) {
                    float w = (44f - i * 11f) * s, y = groundY - 12f * s - i * 20f * s;
                    d.triangle(x - w / 2f, y, x + w / 2f, y, x, y - 30f * s,
                            mix(0xFF2E6B5E, theme.hill, 0.25f));
                    d.triangle(x - w * 0.22f, y - 16f * s, x + w * 0.22f, y - 16f * s, x, y - 30f * s, 0xCCFFFFFF);
                }
            }
            case 6, 16 -> { // deserto / dunas ao luar: cato
                d.roundRect(x - 7f * s, groundY - 52f * s, 14f * s, 52f * s, 7f * s, 0xFF2E8B7A);
                d.roundRect(x - 20f * s, groundY - 40f * s, 10f * s, 22f * s, 5f * s, 0xFF2E8B7A);
                d.roundRect(x + 11f * s, groundY - 46f * s, 10f * s, 26f * s, 5f * s, 0xFF2E8B7A);
                d.circle(x, groundY - 56f * s, 5f * s, 0xFFFF6B9D);
            }
            case 8 -> { // festa: poste com bandeirinhas
                d.line(x, groundY, x, groundY - 66f * s, 5f * s, 0xFF4A3F7A);
                int[] cols = {0xFFFF6B9D, 0xFFFFC93C, 0xFF6BB8FF, 0xFF7DFFB2};
                for (int i = 0; i < 4; i++) {
                    float fx = x + 4f + i * 15f * s;
                    float fy = groundY - 64f * s + (float) Math.sin(time * 3f + seed + i) * 2.5f + i * 2f;
                    d.triangle(fx, fy, fx + 12f * s, fy + 2f, fx + 6f * s, fy + 13f * s, cols[(seed + i) & 3]);
                }
                d.circle(x, groundY - 70f * s, 6f * s, 0x66FFC93C);
                d.circle(x, groundY - 70f * s, 3.5f * s, 0xFFFFC93C);
            }
            case 12 -> { // lagoa: juncos com nenúfares
                for (int i = -1; i <= 1; i++) {
                    float sway = (float) Math.sin(time * 1.6f + seed + i) * 3f;
                    d.line(x + i * 14f * s, groundY, x + i * 14f * s + sway, groundY - 52f * s, 4f * s, 0xFF3E8B5E);
                    d.roundRect(x + i * 14f * s + sway - 4f * s, groundY - 66f * s, 8f * s, 18f * s, 4f * s, 0xFF8A5A33);
                }
                d.oval(x - 24f * s, groundY - 8f * s, 48f * s, 11f * s, 0xFF4FA88A);
                d.circle(x + 8f * s, groundY - 12f * s, 6f * s, 0xFFFF9EC4);
                d.circle(x + 8f * s, groundY - 12f * s, 2.6f * s, 0xFFFFE08A);
            }
            case 13 -> { // girassol alto a seguir o sol
                float sway = (float) Math.sin(time * 1.3f + seed) * 3f;
                d.line(x, groundY, x + sway, groundY - 62f * s, 5f * s, 0xFF4E7A2E);
                d.oval(x - 18f * s, groundY - 34f * s, 20f * s, 9f * s, 0xFF5E9E3C);
                d.oval(x + 2f * s, groundY - 44f * s, 20f * s, 9f * s, 0xFF5E9E3C);
                for (int i = 0; i < 10; i++) {
                    double a = i * Math.PI / 5.0;
                    d.circle(x + sway + (float) Math.cos(a) * 15f * s,
                            groundY - 70f * s + (float) Math.sin(a) * 15f * s, 7f * s, 0xFFFFC93C);
                }
                d.circle(x + sway, groundY - 70f * s, 12f * s, 0xFF6B4226);
                d.circle(x + sway - 4f * s, groundY - 73f * s, 2f * s, 0xFF8A5A33);
                d.circle(x + sway + 4f * s, groundY - 67f * s, 2f * s, 0xFF8A5A33);
            }
            case 14 -> { // banca de mercado com toldo às riscas
                float w = 62f * s, h = 40f * s;
                d.rect(x - w / 2f, groundY - h, w, h, 0xFFA87A52);
                for (int i = 0; i < 5; i++) {
                    d.triangle(x - w / 2f - 4f + i * (w + 8f) / 5f, groundY - h,
                            x - w / 2f - 4f + (i + 1) * (w + 8f) / 5f, groundY - h,
                            x - w / 2f - 4f + (i + 0.5f) * (w + 8f) / 5f, groundY - h - 18f * s,
                            i % 2 == 0 ? 0xFFFF6B9D : 0xFFFFFFFF);
                }
                int[] fruit = {0xFFFF7B3C, 0xFFE5484D, 0xFFFFC93C, 0xFF7DFFB2};
                for (int i = 0; i < 4; i++) {
                    d.circle(x - w * 0.32f + i * w * 0.21f, groundY - h + 14f * s, 6f * s, fruit[(seed + i) & 3]);
                    d.circle(x - w * 0.32f + i * w * 0.21f, groundY - h + 26f * s, 6f * s, fruit[(seed + i + 2) & 3]);
                }
            }
            case 15 -> { // cascata entre rochas, com espuma
                d.triangle(x - 34f * s, groundY, x - 6f * s, groundY, x - 20f * s, groundY - 84f * s, 0xFF5E6B62);
                d.triangle(x + 34f * s, groundY, x + 6f * s, groundY, x + 20f * s, groundY - 84f * s, 0xFF4A5E52);
                float flow = wrap(time * 90f + seed * 31f, 26f);
                d.rect(x - 11f * s, groundY - 84f * s, 22f * s, 84f * s, 0xCCBFEFFF);
                for (int i = 0; i < 4; i++) {
                    float yy = groundY - 84f * s + wrap(i * 26f + flow, 84f * s);
                    d.line(x - 7f * s, yy, x - 7f * s, yy + 12f * s, 3f * s, 0xEEFFFFFF);
                    d.line(x + 6f * s, yy + 6f * s, x + 6f * s, yy + 18f * s, 3f * s, 0xAAFFFFFF);
                }
                d.oval(x - 30f * s, groundY - 10f * s, 60f * s, 13f * s, 0xDDFFFFFF);
                d.oval(x - 18f * s, groundY - 14f * s, 36f * s, 10f * s, 0x99BFEFFF);
            }
            case 17 -> { // rocha vulcânica com fenda de lava a pulsar
                d.triangle(x - 34f * s, groundY, x + 34f * s, groundY, x, groundY - 58f * s, 0xFF3A2A2E);
                d.triangle(x - 13f * s, groundY - 34f * s, x + 13f * s, groundY - 34f * s,
                        x, groundY - 58f * s, 0xFF57424A);
                float pulse = 0.6f + 0.4f * (float) Math.sin(time * 2.6f + seed);
                int lava = alpha(0xFFFF7B3C, (int) (0xFF * pulse));
                d.line(x, groundY - 52f * s, x - 6f * s, groundY - 28f * s, 4f * s, lava);
                d.line(x - 6f * s, groundY - 28f * s, x + 4f * s, groundY - 8f * s, 3.4f * s, lava);
                d.circle(x, groundY - 56f * s, 9f * s, alpha(0xFFFF7B3C, (int) (0x55 * pulse)));
            }
            case 19 -> { // farol com feixe a rodar
                float h = 92f * s;
                d.rect(x - 11f * s, groundY - h, 22f * s, h, 0xFFFFFFFF);
                d.rect(x - 11f * s, groundY - h * 0.72f, 22f * s, h * 0.18f, 0xFFE5484D);
                d.rect(x - 11f * s, groundY - h * 0.36f, 22f * s, h * 0.18f, 0xFFE5484D);
                d.triangle(x - 15f * s, groundY - h, x + 15f * s, groundY - h, x, groundY - h - 16f * s, 0xFF2B3A4A);
                float beam = (float) Math.sin(time * 0.7f + seed);
                d.triangle(x, groundY - h + 4f * s, x + beam * 120f * s, groundY - h - 26f * s,
                        x + beam * 120f * s, groundY - h + 30f * s, 0x2BFFE08A);
                d.circle(x, groundY - h + 4f * s, 13f * s, 0x44FFE08A);
                d.circle(x, groundY - h + 4f * s, 6f * s, 0xFFFFE08A);
            }
            default -> { // jardim / floresta / rio / cerejeiras: árvore redonda
                d.rect(x - 4f * s, groundY - 30f * s, 8f * s, 30f * s, 0xFF6B4A2B);
                int leaf = themeIndex == 4 ? 0xFFD96C2E
                        : themeIndex == 18 ? 0xFFFF9EC4
                        : mix(theme.groundTop, 0xFF1E6B3A, 0.35f);
                float sway = (float) Math.sin(time * 1.2f + seed * 1.7f) * 2f;
                d.circle(x + sway, groundY - 52f * s, 26f * s, leaf);
                d.circle(x - 18f * s + sway, groundY - 38f * s, 18f * s, mix(leaf, theme.skyBottom, 0.18f));
                d.circle(x + 18f * s + sway, groundY - 38f * s, 18f * s, mix(leaf, 0xFF000000, 0.12f));
                if (themeIndex != 4 && themeIndex != 18) {
                    for (int i = 0; i < 4; i++) {
                        d.circle(x + (hash(seed * 13 + i) - 0.5f) * 40f * s,
                                groundY - (40f + hash(seed * 19 + i) * 24f) * s, 3f * s, 0xFFFF6B9D);
                    }
                }
            }
        }
    }

    /** Partículas ambientes próprias de cada cenário, como no Space. */
    private static void drawAmbient(Draw d, int themeIndex, float cam, float time) {
        int count = themeIndex == 10 ? 58 : 26;
        for (int i = 0; i < count; i++) {
            float seedA = hash(i * 101 + themeIndex * 7);
            float seedB = hash(i * 57 + 3);
            switch (themeIndex) {
                case 10 -> { // chuva inclinada
                    float x = wrap(seedA * 1100f - cam * 0.6f - time * 190f, Draw.WIDTH + 80f) - 40f;
                    float y = wrap(seedB * 620f + time * 560f, 620f) - 40f;
                    d.line(x, y, x - 5f, y + 17f, 2f, 0x88BFE3FF);
                }
                case 5, 11 -> { // neve a cair e a balançar
                    float x = wrap(seedA * 1040f - cam * 0.4f + (float) Math.sin(time + i) * 16f, Draw.WIDTH + 40f) - 20f;
                    float y = wrap(seedB * 580f + time * (26f + seedA * 30f), 580f) - 20f;
                    d.circle(x, y, 1.8f + seedB * 2.4f, 0xDDFFFFFF);
                }
                case 2, 9, 16 -> { // pirilampos / motas a brilhar
                    float x = wrap(seedA * 1040f - cam * 0.5f + (float) Math.sin(time * 0.7f + i * 2.1f) * 26f, Draw.WIDTH + 40f) - 20f;
                    float y = 190f + seedB * 250f + (float) Math.cos(time * 0.9f + i * 1.7f) * 16f;
                    float glow = 0.5f + 0.5f * (float) Math.sin(time * 2.4f + i * 2.7f);
                    int c = themeIndex == 9 ? 0xFF7DF9FF : 0xFFFFE08A;
                    d.circle(x, y, 6f, alpha(c, (int) (0x33 * glow)));
                    d.circle(x, y, 2.2f, alpha(c, (int) (0xEE * glow)));
                }
                case 4, 0, 18 -> { // folhas de outono / pétalas a tombar
                    float x = wrap(seedA * 1100f - cam * 0.5f - time * 34f + (float) Math.sin(time * 1.8f + i) * 20f, Draw.WIDTH + 60f) - 30f;
                    float y = wrap(seedB * 600f + time * (30f + seedA * 26f), 600f) - 30f;
                    int c = themeIndex == 4 ? (i % 2 == 0 ? 0xFFE07B39 : 0xFFC94F4F) : 0xFFFFB7D5;
                    float tumble = (float) Math.abs(Math.sin(time * 3f + i * 1.9f));
                    d.oval(x - 5f, y - 3f, 10f, 3f + tumble * 5f, alpha(c, 0xCC));
                }
                case 8, 14 -> { // confetes da festa / do mercado
                    float x = wrap(seedA * 1040f - cam * 0.5f + (float) Math.sin(time * 2f + i) * 18f, Draw.WIDTH + 40f) - 20f;
                    float y = wrap(seedB * 600f + time * (36f + seedA * 30f), 600f) - 30f;
                    int[] cols = {0xFFFF6B9D, 0xFFFFC93C, 0xFF6BB8FF, 0xFF7DFFB2, 0xFFB388FF};
                    d.rect(x, y, 7f, 3f + (float) Math.abs(Math.sin(time * 4f + i)) * 5f, alpha(cols[i % 5], 0xDD));
                }
                case 17 -> { // brasas do vulcão a subir
                    float x = wrap(seedA * 1040f - cam * 0.45f + (float) Math.sin(time * 2f + i) * 14f, Draw.WIDTH + 40f) - 20f;
                    float y = Draw.HEIGHT - wrap(seedB * 560f + time * (34f + seedA * 36f), 560f);
                    float glow = 0.5f + 0.5f * (float) Math.sin(time * 5f + i * 2.9f);
                    d.circle(x, y, 5f, alpha(0xFFFF7B3C, (int) (0x44 * glow)));
                    d.circle(x, y, 2.1f, alpha(0xFFFFC93C, (int) (0xEE * glow)));
                }
                default -> { // brilhos suaves (praia, rio, deserto, telhados, lagoa, cascata, farol)
                    float x = wrap(seedA * 1040f - cam * 0.45f + time * 12f, Draw.WIDTH + 40f) - 20f;
                    float y = 120f + seedB * 330f + (float) Math.sin(time * 1.1f + i * 2.3f) * 12f;
                    float glow = 0.4f + 0.6f * (float) Math.abs(Math.sin(time * 1.8f + i * 1.3f));
                    d.circle(x, y, 2.4f, alpha(0xFFFFFFFF, (int) (0xAA * glow)));
                }
            }
        }
    }

    /** Primeiro plano desfocado (formas grandes e translúcidas, parallax rápido). */
    private static void drawForeground(Draw d, Themes.Theme theme, int themeIndex, float cam, float time) {
        int blur = alpha(mix(theme.hill, 0xFF000000, 0.45f), theme.night ? 0x59 : 0x40);
        // Folhagem/rochas enormes a passar rente à câmara, só no fundo do ecrã.
        float bSpacing = 330f;
        int bStart = (int) Math.floor((cam * 1.5f) / bSpacing) - 1;
        for (int k = bStart; k < bStart + 5; k++) {
            float x = k * bSpacing + hash(k * 31) * 130f - cam * 1.5f;
            float r = 62f + hash(k * 37) * 58f;
            float cy = Draw.HEIGHT + r * 0.42f;
            for (int pass = 0; pass < 3; pass++) { // cópias deslocadas = desfoque
                float o = (pass - 1) * 7f;
                d.circle(x + o, cy + o * 0.4f, r, alpha(blur, 0x2E));
                d.circle(x + r * 0.75f + o, cy + 12f, r * 0.62f, alpha(blur, 0x2E));
            }
        }
        // Ramo desfocado a entrar de vez em quando pelo canto superior.
        float branchX = wrap(-cam * 1.35f, 1500f) - 240f;
        if (branchX > -260f && branchX < Draw.WIDTH + 60f) {
            for (int pass = 0; pass < 3; pass++) {
                float o = (pass - 1) * 6f;
                d.line(branchX + o, -12f, branchX + 190f + o, 44f, 15f, alpha(blur, 0x30));
                for (int leaf = 0; leaf < 5; leaf++) {
                    float lx = branchX + 36f + leaf * 38f + o;
                    float ly = 6f + leaf * 9f + (float) Math.sin(time * 1.6f + leaf) * 3f;
                    d.oval(lx - 24f, ly, 52f, 26f, alpha(blur, 0x30));
                }
            }
        }
        int c = alpha(mix(theme.hill, 0xFF000000, 0.4f), theme.night ? 0x77 : 0x55);
        float spacing = 46f;
        int start = (int) Math.floor((cam * 1.4f) / spacing) - 1;
        for (int k = start; k < start + 24; k++) {
            float x = k * spacing + hash(k * 7) * 22f - cam * 1.4f;
            float h = 10f + hash(k * 13) * 18f;
            float sway = (float) Math.sin(time * 2f + k * 1.4f) * 3f;
            d.triangle(x - 7f, Draw.HEIGHT + 2f, x + 7f, Draw.HEIGHT + 2f, x + sway, Draw.HEIGHT - h, c);
            d.triangle(x + 6f, Draw.HEIGHT + 2f, x + 17f, Draw.HEIGHT + 2f,
                    x + 12f + sway, Draw.HEIGHT - h * 0.7f, c);
        }
        // Vinheta suave nos cantos.
        d.rect(0, 0, Draw.WIDTH, 26f, 0x14000000);
        d.rect(0, Draw.HEIGHT - 30f, Draw.WIDTH, 30f, 0x1A000000);
        d.rect(0, 0, 22f, Draw.HEIGHT, 0x10000000);
        d.rect(Draw.WIDTH - 22f, 0, 22f, Draw.HEIGHT, 0x10000000);
    }

    // ---------------- Nível ----------------

    private static void drawLevel(Game g, Draw d) {
        Level level = g.level;
        Themes.Theme theme = Themes.ALL[level.theme];
        float cam = g.cameraX;
        float shakeX = 0f;
        float shakeY = 0f;
        if (g.shakeTimer > 0 && g.shakeLevel < 0) {
            float k = Math.min(1f, g.shakeTimer / 0.22f);
            shakeX = (float) Math.sin(g.time * 90f) * 7f * k;
            shakeY = (float) Math.cos(g.time * 110f) * 4f * k;
        }
        d.save();
        if (shakeX != 0f || shakeY != 0f) d.translate(shakeX, shakeY);
        drawBackground(d, theme, level.theme, cam, g.time);

        // Plataformas e chão.
        for (Level.Platform p : level.platforms) {
            float x = p.x - cam;
            if (x + p.w < -40 || x > Draw.WIDTH + 40) continue;
            drawPlatform(d, theme, level.theme, p, x, g.time);
        }

        // Poças bem visíveis por cima do chão, com rebordo molhado e ondinhas.
        for (Level.Puddle puddle : level.puddles) {
            float x = puddle.x - cam;
            if (x + puddle.w < 0 || x > Draw.WIDTH) continue;
            d.oval(x - 7, Level.GROUND_Y - 8, puddle.w + 14, 19f, 0xFF2E4A5E);
            d.oval(x, Level.GROUND_Y - 6, puddle.w, 15f, 0xFF4AA3DF);
            d.oval(x + 4, Level.GROUND_Y - 4, puddle.w - 8, 9f, 0xFF6BB8E8);
            float ripple = wrap(g.time * 0.5f + puddle.x * 0.01f, 1f);
            d.oval(x + puddle.w * 0.5f - ripple * puddle.w * 0.32f, Level.GROUND_Y - 4,
                    ripple * puddle.w * 0.64f, 5f, alpha(0xFFBFE3FF, (int) (0x99 * (1f - ripple))));
            float streak = wrap(g.time * 26f + puddle.x, puddle.w);
            d.oval(x + streak, Level.GROUND_Y - 3.5f, 20f, 3.5f, 0x99DFF3FF);
        }

        // Almofadas/molas com mola, brilho e setas a indicar o salto.
        for (Level.Cushion cushion : level.cushions) {
            float x = cushion.x - cam;
            if (x < -60 || x > Draw.WIDTH + 60) continue;
            float squashY = cushion.squash * 10f;
            float breathe = cushion.squash > 0 ? 0f : (float) Math.sin(g.time * 3f + cushion.x) * 1.6f;
            d.oval(x - 30, Level.GROUND_Y - 4, 60, 10f, 0x33000000);
            // Mola por baixo.
            for (int i = 0; i < 3; i++) {
                float yy = Level.GROUND_Y - 3f - i * 4f;
                d.line(x - 14f, yy, x + 14f, yy - 3f, 2.6f, 0xFF8A8F98);
            }
            d.roundRect(x - 30, Level.GROUND_Y - 26 + squashY + breathe, 60, 24 - squashY, 11f, 0xFFFF6B9D);
            d.roundRect(x - 30, Level.GROUND_Y - 26 + squashY + breathe, 60, 10f, 6f, 0xFFFF9EC4);
            d.circle(x, Level.GROUND_Y - 15 + squashY + breathe, 4f, 0xFFD94F7E);
            // Setinhas a subir.
            float up = wrap(g.time * 1.4f + cushion.x * 0.02f, 1f);
            int ac = alpha(0xFFFFFFFF, (int) (0xCC * (1f - up)));
            float ay = Level.GROUND_Y - 38f - up * 22f;
            d.line(x - 9f, ay + 8f, x, ay, 3.5f, ac);
            d.line(x, ay, x + 9f, ay + 8f, 3.5f, ac);
        }

        // Pontos de controlo (bandeiras com patinha).
        for (Level.Checkpoint cp : level.checkpoints) {
            float x = cp.x - cam;
            if (x < -60 || x > Draw.WIDTH + 60) continue;
            d.oval(x - 14, Level.GROUND_Y - 4, 28, 8f, 0x33000000);
            d.line(x, Level.GROUND_Y, x, Level.GROUND_Y - 94f, 5f, 0xFF6B4A2B);
            d.circle(x, Level.GROUND_Y - 97f, 5f, 0xFFFFC93C);
            int flag = cp.active ? 0xFF57A639 : 0xFFB9C0CC;
            if (cp.active) d.circle(x + 22f, Level.GROUND_Y - 76f, 26f, 0x3357A639);
            // Tecido com onda a viajar.
            for (int i = 0; i < 4; i++) {
                float fx = x + i * 11f;
                float wave = (float) Math.sin(g.time * 7f + cp.x * 0.05f - i * 0.9f) * (2f + i * 1.4f);
                float fh = 34f - i * 5f;
                d.rect(fx, Level.GROUND_Y - 92f + wave, 11.5f, fh, mix(flag, 0xFF000000, i * 0.07f));
            }
            // Patinha na bandeira.
            float px = x + 15f, py = Level.GROUND_Y - 74f + (float) Math.sin(g.time * 7f + cp.x * 0.05f - 1.2f) * 3f;
            d.oval(px - 5f, py - 2f, 10f, 8f, 0xEEFFFFFF);
            d.circle(px - 6f, py - 6f, 2.6f, 0xEEFFFFFF);
            d.circle(px, py - 8f, 2.6f, 0xEEFFFFFF);
            d.circle(px + 6f, py - 6f, 2.6f, 0xEEFFFFFF);
        }

        // Casinha no fim.
        drawHouse(d, level.goalX - cam, theme, g.time);

        // Peixes a brilhar e a abanar a cauda.
        for (Level.Fish fish : level.fish) {
            if (fish.taken) continue;
            float x = fish.x - cam;
            if (x < -40 || x > Draw.WIDTH + 40) continue;
            float bob = (float) Math.sin(g.time * 3f + fish.x * 0.05f) * 4f;
            drawFish(d, x, fish.y + bob, g.time + fish.x * 0.1f);
        }

        // Novelo de vida extra.
        if (level.yarn != null && !level.yarn.taken) {
            float x = level.yarn.x - cam;
            if (x > -60 && x < Draw.WIDTH + 60) {
                float bob = (float) Math.sin(g.time * 2.4f) * 5f;
                float cy = level.yarn.y + bob;
                d.circle(x, cy, 30f, 0x33FF6B9D);
                d.circle(x, cy, 20f, 0xFFFF6B9D);
                d.circle(x - 6f, cy - 7f, 7f, 0xFFFF9EC4);
                for (int i = -2; i <= 2; i++) {
                    d.line(x - 17f, cy + i * 7f, x + 17f, cy - i * 7f, 2.6f, 0xFFD94F7E);
                    d.line(x + i * 7f, cy - 17f, x - i * 7f, cy + 17f, 2.2f, 0xFFE85D8E);
                }
                // Fio solto a ondular.
                float w1 = (float) Math.sin(g.time * 4f) * 6f;
                d.line(x + 16f, cy + 12f, x + 30f, cy + 20f + w1, 3f, 0xFFFF6B9D);
                d.line(x + 30f, cy + 20f + w1, x + 42f, cy + 14f - w1, 3f, 0xFFFF6B9D);
                float hp = 1f + (float) Math.sin(g.time * 5f) * 0.15f;
                d.text("♥", x, cy - 30f, 20f * hp, 0xFFFF6B9D, true, 1);
            }
        }

        // Cães.
        for (Level.Dog dog : level.dogs) {
            float x = dog.x - cam;
            if (x < -90 || x > Draw.WIDTH + 90) continue;
            drawDog(d, x + 26f, dog.y, dog.dir, g.time, dog.stomped, dog.hissed);
        }

        drawAmbient(d, level.theme, cam, g.time);

        // A Yang (pisca quando invulnerável).
        boolean blink = g.invulnerableTimer > 0 && ((int) (g.time * 12f) % 2 == 0)
                && g.state == Game.State.PLAYING;
        if (!blink) {
            // Pequeno tremor de susto logo apos perder vida (feedback claro mas suave).
            float hurtJitter = g.hurtTimer > 0 ? (float) Math.sin(g.time * 70f) * 2.2f * Math.min(1f, g.hurtTimer / 0.35f) : 0f;
            float cx = g.catX - cam + g.catW / 2f + hurtJitter;
            float feetY = g.catY + g.catH;
            // Sombra dinâmica: encolhe e clareia quando a Yang sobe.
            float groundBelow = groundBelow(g);
            float height = Math.max(0f, groundBelow - feetY);
            float shadowScale = Math.max(0.35f, 1f - height / 320f);
            float proj = Math.min(46f, height * 0.16f); // sombra projetada p/ o lado
            d.oval(cx - 30f * shadowScale + proj, groundBelow + 5f, 60f * shadowScale, 13f * shadowScale,
                    alpha(0xFF000000, (int) (0x2E * shadowScale)));
            d.oval(cx - 24f * shadowScale + proj * 0.7f, groundBelow + 3f, 48f * shadowScale, 10f * shadowScale,
                    alpha(0xFF000000, (int) (0x55 * shadowScale)));
            // Esticar com a velocidade vertical, além do squash.
            float stretch = g.onGround ? 0f : Math.max(-0.18f, Math.min(0.22f, -g.velY / 4200f));
            float airPose = g.onGround ? 0f : Math.max(-1f, Math.min(1f, -g.velY / 760f));
            drawCat(d, cx, feetY, 1f + g.squash * 0.4f + stretch, g.facing, g.runPhase,
                    !g.onGround, g.speechTimer > 0, g.time, Math.abs(g.velX) > 30f && g.onGround, airPose);
            if (g.speechTimer > 0 && !g.speech.isEmpty()) {
                float w = 34f + g.speech.length() * 11f;
                float by = g.catY - 56f + (float) Math.sin(g.time * 6f) * 2f;
                d.roundRect(cx - w / 2f + 2f, by + 3f, w, 32f, 14f, 0x33000000);
                d.roundRect(cx - w / 2f, by, w, 32f, 14f, 0xFFFFFFFF);
                d.triangle(cx - 6f, by + 30f, cx + 8f, by + 30f, cx, by + 42f, 0xFFFFFFFF);
                d.text(g.speech, cx, by + 22f, 17f, 0xFF1A1A2E, true, 1);
            }
        }
        drawParticles(g, d);
        drawForeground(d, theme, level.theme, cam, g.time);
        d.restore();
    }

    /** Y da plataforma mais alta por baixo da Yang (para a sombra). */
    private static float groundBelow(Game g) {
        float cx = g.catX + g.catW / 2f;
        float feet = g.catY + g.catH;
        float best = Level.GROUND_Y;
        float bestDist = Float.MAX_VALUE;
        for (Level.Platform p : g.level.platforms) {
            if (cx >= p.x && cx <= p.x + p.w && p.y >= feet - 6f && p.y - feet < bestDist) {
                bestDist = p.y - feet;
                best = p.y;
            }
        }
        return best;
    }

    private static void drawPlatform(Draw d, Themes.Theme theme, int themeIndex,
                                     Level.Platform p, float x, float time) {
        if (p.fallen) return; // plataforma desmoronada desaparece
        boolean wooden = !p.ground;
        float depth = wooden ? 15f : 20f;      // espessura 3D (para trás e para cima)
        float lift = depth * 0.62f;
        // Sombra projetada no plano de trás, deslocada e suave.
        if (wooden) {
            d.oval(x + 18f, p.y + p.h + 20f, p.w - 8f, 16f, 0x1F000000);
            d.oval(x + 12f, p.y + p.h + 16f, p.w - 16f, 13f, 0x2E000000);
        }
        int body = wooden ? 0xFF8A5A33 : theme.ground;
        int bodyDark = mix(body, 0xFF000000, 0.28f);
        // Plataforma desmoronando: pisca entre amarelo e branco, com rachaduras.
        if (p.crumbling && p.crumblingActive && !p.fallen) {
            float k = 1f - Math.min(1f, p.crumbleTimer / 0.6f); // 0 → 1 à medida que cai
            boolean blink = ((int) (time * 20f) % 2 == 0) || k > 0.7f;
            if (blink) {
                body = 0xFFFFD966; // amarelo claro ao desmoronar
                bodyDark = 0xFFFFB347;
            }
            // Rachaduras na superfície, a alargar perto do fim.
            for (int c = 0; c < 3; c++) {
                float cx = x + 14f + c * (p.w - 28f) / 2f;
                float cy = p.y + 10f + k * 10f;
                d.line(cx, cy, cx + 16f * k, cy + 6f * k, 2.2f, 0xFF4A3423);
            }
        }
        // Face lateral direita (a mais escura) — dá o volume.
        d.triangle(x + p.w, p.y, x + p.w + depth, p.y - lift, x + p.w + depth, p.y - lift + p.h, bodyDark);
        d.triangle(x + p.w, p.y, x + p.w, p.y + p.h, x + p.w + depth, p.y - lift + p.h, bodyDark);
        // Frente.
        d.rect(x, p.y, p.w, p.h, body);
        d.verticalGradient(x, p.y + p.h * 0.45f, p.w, p.h * 0.55f, alpha(bodyDark, 0), alpha(bodyDark, 0x99));
        if (wooden) {
            // Tábuas com veios e pregos.
            for (float px = x + 26f; px < x + p.w - 6f; px += 30f) {
                d.line(px, p.y + 13f, px, p.y + p.h - 3f, 2.4f, 0xFF6B4226);
            }
            d.line(x + 4f, p.y + p.h - 5f, x + p.w - 4f, p.y + p.h - 5f, 2.4f, 0xFF6B4226);
            d.circle(x + 10f, p.y + p.h - 9f, 2.4f, 0xFF4A3423);
            d.circle(x + p.w - 10f, p.y + p.h - 9f, 2.4f, 0xFF4A3423);
        } else {
            // Pedrinhas e manchas na terra, estáveis no mundo.
            int start = (int) Math.floor(p.x / 52f);
            int end = (int) Math.ceil((p.x + p.w) / 52f);
            for (int k = start; k <= end; k++) {
                float sx = k * 52f + hash(k * 3 + 1) * 34f - (p.x - x);
                if (sx < x + 6f || sx > x + p.w - 6f) continue;
                float sy = p.y + 30f + hash(k * 7 + 2) * Math.max(8f, p.h - 48f);
                d.oval(sx, sy, 9f + hash(k * 11) * 13f, 6f + hash(k * 13) * 7f,
                        alpha(mix(body, 0xFFFFFFFF, 0.16f), 0x88));
                d.oval(sx + 16f, sy + 14f, 6f, 4f, alpha(bodyDark, 0x88));
            }
        }
        // Perspetiva subtil na frente do chão: estratos a espaçar e costuras inclinadas.
        if (!wooden) {
            float[] strata = {0.34f, 0.55f, 0.78f};
            for (float f : strata) {
                d.line(x, p.y + p.h * f, x + p.w, p.y + p.h * f, 2.4f, alpha(bodyDark, 0x66));
            }
            int sStart = (int) Math.floor(p.x / 150f);
            int sEnd = (int) Math.ceil((p.x + p.w) / 150f);
            for (int k = sStart; k <= sEnd; k++) {
                float sx = k * 150f - (p.x - x);
                if (sx < x - 30f || sx > x + p.w + 30f) continue;
                d.line(sx, p.y + p.h, sx + 34f, p.y + 14f, 2.6f, alpha(bodyDark, 0x4D));
            }
        }
        // Superfície de cima em perspetiva (paralelogramo para trás).
        int topFace = mix(theme.groundTop, theme.skyBottom, 0.14f);
        d.triangle(x, p.y, x + depth, p.y - lift, x + p.w + depth, p.y - lift, topFace);
        d.triangle(x, p.y, x + p.w, p.y, x + p.w + depth, p.y - lift, topFace);
        d.line(x + depth, p.y - lift, x + p.w + depth, p.y - lift, 3f,
                mix(theme.groundTop, 0xFFFFFFFF, 0.35f)); // aresta de trás a apanhar luz
        // Topo: faixa com borda ondulada (relva/neve/areia conforme o cenário).
        float topH = wooden ? 11f : 15f;
        d.rect(x, p.y, p.w, topH, theme.groundTop);
        d.rect(x, p.y, p.w, 4f, mix(theme.groundTop, 0xFFFFFFFF, 0.3f));
        for (float sx = x + 4f; sx < x + p.w; sx += 17f) {
            d.circle(sx, p.y + topH - 1f, 8.5f, theme.groundTop);
        }
        if (p.moving) {
            float glow = 0.6f + 0.4f * (float) Math.sin(time * 5f + p.phase);
            d.rect(x + 6, p.y + p.h - 6, p.w - 12, 4f, alpha(theme.accent, (int) (0xFF * glow)));
            d.oval(x + 10f, p.y + p.h + 4f, p.w - 20f, 10f, alpha(theme.accent, 0x33));
        }
        // Tufos e flores a abanar na brisa (não na gruta nem na neve).
        if (themeIndex != 9 && themeIndex != 5 && themeIndex != 11 && themeIndex != 17) {
            int start = (int) Math.floor(p.x / 64f);
            int end = (int) Math.ceil((p.x + p.w) / 64f);
            for (int k = start; k <= end; k++) {
                if (hash(k * 17 + themeIndex) < 0.38f) continue;
                float sx = k * 64f + hash(k * 19) * 40f - (p.x - x);
                if (sx < x + 8f || sx > x + p.w - 8f) continue;
                float sway = (float) Math.sin(time * 2.6f + k * 1.7f) * 3f;
                int blade = mix(theme.groundTop, 0xFF14532D, 0.4f);
                d.line(sx, p.y + 2f, sx - 5f + sway, p.y - 11f, 2.6f, blade);
                d.line(sx + 4f, p.y + 2f, sx + 4f + sway, p.y - 14f, 2.6f, blade);
                d.line(sx + 8f, p.y + 2f, sx + 13f + sway, p.y - 10f, 2.6f, blade);
                if (hash(k * 23) > 0.55f) { // florinha
                    int[] cols = {0xFFFF6B9D, 0xFFFFC93C, 0xFFFFFFFF, 0xFFB388FF};
                    int fc = cols[(k & 3 + 4) % 4];
                    float fx = sx + 4f + sway, fy = p.y - 16f;
                    for (int petal = 0; petal < 5; petal++) {
                        double a = petal * Math.PI * 2.0 / 5.0;
                        d.circle(fx + (float) Math.cos(a) * 4f, fy + (float) Math.sin(a) * 4f, 3.2f, fc);
                    }
                    d.circle(fx, fy, 2.8f, 0xFFFFC93C);
                }
            }
        }
    }

    private static void drawHouse(Draw d, float x, Themes.Theme theme, float time) {
        if (x < -240 || x > Draw.WIDTH + 240) return;
        float gy = Level.GROUND_Y;
        // Caminho de pedras e flores à porta.
        for (int i = 0; i < 4; i++) {
            d.oval(x + 30f + i * 6f - i * 26f, gy - 3f, 30f - i * 3f, 8f, 0xFFB9C0CC);
        }
        d.oval(x - 16f, gy - 6f, 170f, 14f, 0x33000000);
        // Chaminé com fumo a subir.
        d.rect(x + 88f, gy - 158f, 20f, 44f, 0xFF9A5A4A);
        d.rect(x + 84f, gy - 164f, 28f, 9f, 0xFF7A4538);
        for (int i = 0; i < 4; i++) {
            float p = wrap(time * 0.22f + i * 0.25f, 1f);
            float sx = x + 98f + p * 34f + (float) Math.sin(time * 2f + i * 2f) * 5f;
            float sy = gy - 172f - p * 62f;
            d.circle(sx, sy, 7f + p * 13f, alpha(0xFFFFFFFF, (int) (0x99 * (1f - p))));
        }
        // Paredes com sombra lateral e tábuas.
        d.rect(x, gy - 104f, 128f, 104f, 0xFFFFF3E0);
        d.rect(x + 104f, gy - 104f, 24f, 104f, 0xFFF0DDBE);
        for (int i = 1; i < 4; i++) d.line(x + 4f, gy - 104f + i * 26f, x + 124f, gy - 104f + i * 26f, 2f, 0xFFE8D3B0);
        // Telhado com telhas.
        d.triangle(x - 16f, gy - 102f, x + 144f, gy - 102f, x + 64f, gy - 172f, 0xFFC94F4F);
        d.triangle(x + 64f, gy - 172f, x + 144f, gy - 102f, x + 96f, gy - 102f, 0xFFB03E3E);
        for (int i = 0; i < 3; i++) {
            float yy = gy - 122f - i * 17f;
            float inset = 18f + i * 19f;
            d.line(x - 8f + inset * 0.55f, yy, x + 136f - inset * 0.55f, yy, 3f, 0xFFA83A3A);
        }
        d.circle(x + 64f, gy - 172f, 6f, 0xFF8A2F2F);
        // Porta em arco, janelas acesas com cortinas.
        d.roundRect(x + 44f, gy - 70f, 42f, 70f, 16f, 0xFF6B4A2B);
        d.roundRect(x + 50f, gy - 64f, 30f, 58f, 12f, 0xFF7A5636);
        d.circle(x + 76f, gy - 34f, 4.5f, 0xFFFFC93C);
        d.oval(x + 56f, gy - 56f, 18f, 22f, 0xFFFFE08A); // janelinha da porta
        for (float wx : new float[]{x + 13f, x + 91f}) {
            d.circle(wx + 13f, gy - 70f, 24f, 0x33FFC93C);
            d.roundRect(wx - 3f, gy - 88f, 32f, 32f, 5f, 0xFF8A5A33);
            d.rect(wx, gy - 85f, 26f, 26f, 0xFFFFE08A);
            d.rect(wx, gy - 85f, 8f, 26f, 0xFFFF9EC4);
            d.rect(wx + 18f, gy - 85f, 8f, 26f, 0xFFFF9EC4);
            d.line(wx + 13f, gy - 85f, wx + 13f, gy - 59f, 2.5f, 0xFF8A5A33);
            d.roundRect(wx - 5f, gy - 58f, 36f, 7f, 3f, 0xFF8A5A33);
            d.circle(wx + 4f, gy - 60f, 4f, 0xFFFF6B9D);
            d.circle(wx + 22f, gy - 60f, 4f, 0xFFFFC93C);
        }
        // Lanterna acesa a balançar.
        float swing = (float) Math.sin(time * 2.2f) * 4f;
        d.line(x + 64f, gy - 104f, x + 64f + swing, gy - 88f, 2.5f, 0xFF4A3423);
        float glow = 13f + (float) Math.sin(time * 5f) * 2.5f;
        d.circle(x + 64f + swing, gy - 82f, glow, 0x55FFC93C);
        d.roundRect(x + 58f + swing, gy - 90f, 12f, 16f, 4f, 0xFF4A3423);
        d.circle(x + 64f + swing, gy - 82f, 4.5f, 0xFFFFE08A);
    }

    private static void drawFish(Draw d, float x, float y) {
        drawFish(d, x, y, 0f);
    }

    private static void drawFish(Draw d, float x, float y, float phase) {
        float wag = (float) Math.sin(phase * 7f) * 4f;
        float pulse = 1f + (float) Math.sin(phase * 3.2f) * 0.07f;
        d.circle(x, y, 24f * pulse, 0x14FFC93C); // halo dourado a respirar
        d.circle(x, y, 19f * pulse, 0x1FFFC93C);
        // Bolhinha a subir de vez em quando.
        float bub = wrap(phase * 0.45f, 1f);
        if (bub < 0.8f) {
            d.circle(x - 16f + (float) Math.sin(phase * 5f) * 2f, y - 10f - bub * 26f,
                    2f + bub * 2.4f, alpha(0xFFBFE3FF, (int) (0xAA * (1f - bub))));
        }
        // Sombrazinha projetada por baixo.
        d.oval(x - 13f, y + 15f, 30f, 7f, 0x22000000);
        d.triangle(x + 11f, y, x + 27f, y - 12f + wag, x + 27f, y + 12f + wag, 0xFFFF7B2E);
        d.oval(x - 18f, y - 11f, 36f, 22f, 0xFFFF9F43);
        d.oval(x - 18f, y - 11f, 36f, 11f, 0xFFFFB35E);
        d.oval(x - 14f, y + 2f, 24f, 8f, 0xFFFFE3B3); // barriga clara
        d.line(x + 1f, y - 9f, x + 1f, y + 9f, 3f, 0xFFFF7B2E);
        d.line(x + 8f, y - 7f, x + 8f, y + 7f, 2.6f, 0xFFFF7B2E);
        float fin = (float) Math.sin(phase * 10f) * 3f;
        d.triangle(x - 2f, y - 10f, x + 7f, y - 10f, x + 2f + fin, y - 17f, 0xFFFF7B2E); // barbatana a bater
        d.triangle(x - 4f, y + 8f, x + 4f, y + 8f, x - fin, y + 15f, 0xFFFF7B2E);
        d.circle(x - 9f, y - 2f, 3.6f, 0xFF1A1A2E);
        d.circle(x - 10f, y - 3.5f, 1.4f, 0xFFFFFFFF);
        // Brilho que pisca.
        float sparkle = (float) Math.abs(Math.sin(phase * 2.6f));
        if (sparkle > 0.88f) {
            float sx = x - 14f, sy = y - 14f;
            d.line(sx - 6f, sy, sx + 6f, sy, 2f, 0xEEFFFFFF);
            d.line(sx, sy - 6f, sx, sy + 6f, 2f, 0xEEFFFFFF);
        }
    }

    /** A Yang: branca, olhos verdes, coleira castanha. cx/feetY = centro e pés. */
    static void drawCat(Draw d, float cx, float feetY, float scale, int facing,
                        float runPhase, boolean airborne, boolean mouthOpen) {
        drawCat(d, cx, feetY, scale, facing, runPhase, airborne, mouthOpen, 0f, runPhase != 0f);
    }

    static void drawCat(Draw d, float cx, float feetY, float scale, int facing,
                        float runPhase, boolean airborne, boolean mouthOpen,
                        float time, boolean running) {
        drawCat(d, cx, feetY, scale, facing, runPhase, airborne, mouthOpen, time, running, 0f);
    }

    /** airPose: 1 a subir depressa, -1 a cair depressa, 0 no chão. */
    static void drawCat(Draw d, float cx, float feetY, float scale, int facing,
                        float runPhase, boolean airborne, boolean mouthOpen,
                        float time, boolean running, float airPose) {
        float s = scale;
        float breathe = (!running && !airborne && time > 0)
                ? (float) Math.sin(time * 2.6f) * 0.02f : 0f; // respiração parada
        float bodyW = 48f * s * (1f + breathe + (running ? 0.05f : 0f)
                + Math.max(0f, airPose) * 0.08f);
        float bodyH = 29f * s * (1f - breathe - Math.max(0f, airPose) * 0.05f);
        float bob = running && !airborne ? (float) Math.abs(Math.sin(runPhase)) * 3.5f * s : 0f;
        float bodyY = feetY - bodyH - 11f * s - bob;
        int fur = 0xFFFFFFFF;
        int furShade = 0xFFE9E2D4;
        int furFar = 0xFFDDD5C4;
        // Cauda segmentada: onda a viajar da base à ponta.
        float tailBaseX = cx - facing * bodyW * 0.46f;
        float tailBaseY = bodyY + 9f * s;
        float px = tailBaseX, py = tailBaseY;
        for (int i = 1; i <= 4; i++) {
            float f = i / 4f;
            float wave = (float) Math.sin(runPhase * 1.6f + time * 3f - f * 3.2f) * 7f * s * f;
            float nx = tailBaseX - facing * (10f + f * 22f) * s;
            float ny = tailBaseY - f * 30f * s + wave;
            d.line(px, py, nx, ny, (8f - f * 3f) * s, i == 4 ? furShade : fur);
            px = nx; py = ny;
        }
        // Pernas afastadas (galope: pares juntos), mais escuras.
        // No ar: a subir recolhe as patas; a cair abre-as para aterrar.
        float legSwing = airborne ? (airPose > 0 ? 13f * s : 5f * s)
                : (running ? (float) Math.sin(runPhase) * 12f * s : 0f);
        float legLift = airborne ? (airPose > 0 ? 11f * s : 1f * s)
                : (running ? Math.max(0f, (float) Math.sin(runPhase + 1.2f)) * 5f * s : 0f);
        d.line(cx - 13f * s, bodyY + bodyH - 5f * s, cx - 13f * s + legSwing * 0.85f, feetY - legLift, 7f * s, furFar);
        d.line(cx + 13f * s, bodyY + bodyH - 5f * s, cx + 13f * s - legSwing * 0.85f, feetY - (running ? 5f * s - legLift : 0f), 7f * s, furFar);
        // Corpo com sombreado suave e barriga.
        d.oval(cx - bodyW / 2f, bodyY, bodyW, bodyH, fur);
        d.oval(cx - bodyW / 2f + 3f * s, bodyY + bodyH * 0.52f, bodyW - 6f * s, bodyH * 0.46f, furShade);
        d.oval(cx - bodyW * 0.34f, bodyY + 2f * s, bodyW * 0.6f, bodyH * 0.36f, 0xFFFFFFFF);
        // Luz de contorno no dorso e sombra suave da cabeça: volume.
        d.oval(cx - bodyW * 0.42f, bodyY + 1f * s, bodyW * 0.8f, bodyH * 0.3f, 0x66FFF6E0);
        d.oval(cx + facing * bodyW * 0.2f, bodyY + bodyH * 0.3f, bodyW * 0.34f, bodyH * 0.5f, 0x1A8A7A5E);
        // Peito felpudo.
        float chestX = cx + facing * bodyW * 0.36f;
        d.circle(chestX, bodyY + bodyH * 0.62f, 10f * s, fur);
        d.circle(chestX - facing * 6f * s, bodyY + bodyH * 0.78f, 8f * s, fur);
        // Pernas próximas.
        d.line(cx - 15f * s, bodyY + bodyH - 4f * s, cx - 15f * s - legSwing, feetY - (running ? 5f * s - legLift : 0f), 7.5f * s, fur);
        d.line(cx + 15f * s, bodyY + bodyH - 4f * s, cx + 15f * s + legSwing, feetY - legLift, 7.5f * s, fur);
        d.oval(cx - 15f * s - legSwing - 5f * s, feetY - 5f * s - (running ? 5f * s - legLift : 0f), 11f * s, 6f * s, fur);
        d.oval(cx + 15f * s + legSwing - 5f * s, feetY - 5f * s - legLift, 11f * s, 6f * s, fur);
        // Cabeça, com inclinação curiosa quando parada.
        float headR = 17.5f * s;
        float headX = cx + facing * (bodyW / 2f - 1f * s);
        float headY = bodyY + 1f * s - bob * 0.4f;
        float earFlop = airborne ? (3f - airPose * 4f) * s : (running ? (float) Math.sin(runPhase * 2f) * 2f * s : 0f);
        float twitch = (time > 0 && wrap(time, 4.7f) < 0.18f) ? 2.5f * s : 0f;
        // Orelhas com interior rosa.
        d.triangle(headX - headR * 0.82f, headY - headR * 0.45f,
                headX - headR * 0.22f, headY - headR * 0.78f,
                headX - headR * 0.58f, headY - headR * 1.5f + earFlop + twitch, fur);
        d.triangle(headX + headR * 0.22f, headY - headR * 0.78f,
                headX + headR * 0.88f, headY - headR * 0.4f,
                headX + headR * 0.62f, headY - headR * 1.5f + earFlop, fur);
        d.triangle(headX - headR * 0.62f, headY - headR * 0.62f,
                headX - headR * 0.36f, headY - headR * 0.76f,
                headX - headR * 0.54f, headY - headR * 1.22f + earFlop + twitch, 0xFFFFB7D5);
        d.triangle(headX + headR * 0.4f, headY - headR * 0.76f,
                headX + headR * 0.68f, headY - headR * 0.56f,
                headX + headR * 0.6f, headY - headR * 1.22f + earFlop, 0xFFFFB7D5);
        d.circle(headX, headY, headR, fur);
        d.oval(headX - headR * 0.7f, headY + headR * 0.45f, headR * 1.4f, headR * 0.55f, furShade);
        // Bochecha rosada e focinho.
        d.circle(headX + facing * headR * 0.52f, headY + headR * 0.34f, 5f * s, 0x55FF9EC4);
        d.oval(headX + facing * headR * 0.42f - 8f * s, headY + headR * 0.18f, 17f * s, 13f * s, 0xFFFFFBF2);
        // Coleira castanha com guizo a balançar.
        float bellSwing = (float) Math.sin(runPhase * 2f + time * 4f) * 2.5f * s;
        d.line(headX - headR * 0.55f, headY + headR * 0.78f,
                headX + headR * 0.55f, headY + headR * 0.78f, 6.5f * s, 0xFF8A5A33);
        d.circle(headX + facing * 4f * s + bellSwing, headY + headR * 0.98f, 4.8f * s, 0xFFFFC93C);
        d.circle(headX + facing * 4f * s + bellSwing - 1.5f * s, headY + headR * 0.92f, 1.6f * s, 0xFFFFE8A0);
        // Olho verde grande com brilho; pisca de vez em quando.
        boolean blinkEye = time > 0 && wrap(time + 1.3f, 3.9f) < 0.13f && !mouthOpen;
        float eyeX = headX + facing * headR * 0.4f, eyeY = headY - headR * 0.14f;
        if (blinkEye) {
            d.line(eyeX - 4f * s, eyeY, eyeX + 4f * s, eyeY, 2.4f * s, 0xFF2E9E5B);
        } else {
            float eyeR = (4.8f + (airPose < -0.45f ? 1.3f : 0f)) * s; // arregala a cair
            d.circle(eyeX, eyeY, eyeR, 0xFF2E9E5B);
            d.circle(eyeX, eyeY, eyeR * 0.44f, 0xFF12351F);
            d.circle(eyeX - facing * 1.6f * s, eyeY - 1.8f * s, 1.5f * s, 0xFFFFFFFF);
        }
        // Nariz rosa e boca.
        d.triangle(headX + facing * headR * 0.76f, headY + headR * 0.2f,
                headX + facing * headR * 1.0f, headY + headR * 0.2f,
                headX + facing * headR * 0.88f, headY + headR * 0.42f, 0xFFFF8FA3);
        if (mouthOpen) {
            d.oval(headX + facing * headR * 0.52f - 5.5f * s, headY + headR * 0.4f,
                    11f * s, 9f * s, 0xFF8A3B4F);
            d.oval(headX + facing * headR * 0.52f - 3.5f * s, headY + headR * 0.52f,
                    7f * s, 4.5f * s, 0xFFFF8FA3);
        } else {
            d.line(headX + facing * headR * 0.88f, headY + headR * 0.42f,
                    headX + facing * headR * 0.72f, headY + headR * 0.56f, 1.8f * s, 0xFFB07A8A);
        }
        // Bigodes.
        for (int i = 0; i < 3; i++) {
            float wy = headY + headR * (0.24f + i * 0.13f);
            d.line(headX + facing * headR * 0.66f, wy,
                    headX + facing * headR * 1.55f, wy + (i - 1) * 3.5f * s, 1.5f * s, 0xFFC9CFDA);
        }
    }

    private static void drawDog(Draw d, float cx, float groundY, int dir, float time, boolean stomped) {
        drawDog(d, cx, groundY, dir, time, stomped, false);
    }

    private static void drawDog(Draw d, float cx, float groundY, int dir, float time,
                                boolean stomped, boolean alert) {
        float bodyW = 54f, bodyH = stomped ? 16f : 31f;
        float trotPhase = time * 14f + cx * 0.08f;
        float bob = stomped ? 0f : (float) Math.abs(Math.sin(trotPhase)) * 3f;
        float bodyY = groundY - bodyH - 12f - bob;
        int coat = 0xFFC98A54, coatDark = 0xFFA96F3E, cream = 0xFFE8C39A;
        // Sombra projetada deslocada + contacto.
        d.oval(cx - 24f, groundY + 4f, 62f, 11f, 0x22000000);
        d.oval(cx - 28f, groundY + 2f, 56f, 10f, 0x33000000);
        if (!stomped) { // poeira das patas ao trotar
            for (int i = 0; i < 3; i++) {
                float ph = wrap(time * 2.2f + i / 3f + cx * 0.01f, 1f);
                d.circle(cx - dir * (14f + ph * 26f), groundY - 2f - ph * 9f,
                        2.5f + ph * 4f, alpha(0xFFFFFFFF, (int) (0x59 * (1f - ph))));
            }
        }
        if (alert && !stomped) { // viu a Yang!
            float pop = 1f + (float) Math.abs(Math.sin(time * 9f)) * 0.25f;
            d.text("!", cx + dir * 30f, bodyY - 26f, 26f * pop, 0xFFE5484D, true, 1);
        }
        // Cauda a abanar depressa.
        float wag = stomped ? 0f : (float) Math.sin(time * 18f + cx) * 7f;
        d.line(cx - dir * bodyW * 0.46f, bodyY + 7f, cx - dir * (bodyW * 0.46f + 17f),
                bodyY - 13f + wag, 7f, coatDark);
        d.circle(cx - dir * (bodyW * 0.46f + 17f), bodyY - 13f + wag, 4.5f, cream);
        // Pernas a trotar (pares alternados).
        float trot = stomped ? 0f : (float) Math.sin(trotPhase) * 8f;
        d.line(cx - 16f, bodyY + bodyH - 3f, cx - 16f + trot, groundY, 8f, coatDark);
        d.line(cx + 16f, bodyY + bodyH - 3f, cx + 16f - trot, groundY, 8f, coatDark);
        d.line(cx - 18f, bodyY + bodyH - 3f, cx - 18f - trot, groundY, 8.5f, coat);
        d.line(cx + 18f, bodyY + bodyH - 3f, cx + 18f + trot, groundY, 8.5f, coat);
        // Corpo com mancha de sela e barriga clara.
        d.oval(cx - bodyW / 2f, bodyY, bodyW, bodyH, coat);
        d.oval(cx - bodyW * 0.36f, bodyY - 2f, bodyW * 0.62f, bodyH * 0.52f, coatDark);
        d.oval(cx - bodyW * 0.34f, bodyY + bodyH * 0.55f, bodyW * 0.68f, bodyH * 0.42f, cream);
        d.oval(cx - bodyW * 0.4f, bodyY + 1f, bodyW * 0.72f, bodyH * 0.26f, 0x40FFE8C9); // luz no dorso
        // Coleira com medalha.
        float neckX = cx + dir * (bodyW / 2f - 8f);
        d.line(neckX, bodyY + 2f, neckX + dir * 3f, bodyY + bodyH * 0.72f, 6f, 0xFFC94F4F);
        d.circle(neckX + dir * 4f, bodyY + bodyH * 0.78f, 4f, 0xFFFFC93C);
        // Cabeça.
        float headX = cx + dir * (bodyW / 2f - 1f);
        float headY = bodyY + 3f;
        d.circle(headX, headY, 16.5f, coat);
        d.oval(headX - 9f, headY - 15f, 17f, 10f, coatDark); // mancha na testa
        d.oval(headX + dir * 9f - 12f, headY + 1f, 24f, 15f, cream); // focinho
        d.circle(headX + dir * 19f, headY + 5f, 4.4f, 0xFF1A1A2E);   // nariz
        d.circle(headX + dir * 17.5f, headY + 3.5f, 1.5f, 0xFFFFFFFF);
        // Orelha caída a saltar com o trote.
        float earBounce = stomped ? 0f : (float) Math.sin(trotPhase + 0.8f) * 3.5f;
        d.oval(headX - 13f, headY - 19f + earBounce, 14f, 24f, 0xFF8A5A33);
        d.oval(headX - 10f, headY - 15f + earBounce, 8f, 17f, 0xFFA96F3E);
        if (stomped) {
            // Estrelas tontas a girar por cima.
            for (int i = 0; i < 3; i++) {
                double a = time * 5f + i * Math.PI * 2.0 / 3.0;
                float sx = cx + (float) Math.cos(a) * 24f;
                float sy = bodyY - 20f + (float) Math.sin(a) * 7f;
                d.text("✦", sx, sy, 17f, 0xFFFFC93C, true, 1);
            }
            d.line(headX + dir * 1f, headY - 7f, headX + dir * 10f, headY + 1f, 3f, 0xFF1A1A2E);
            d.line(headX + dir * 10f, headY - 7f, headX + dir * 1f, headY + 1f, 3f, 0xFF1A1A2E);
            d.oval(headX + dir * 12f - 5f, headY + 11f, 11f, 8f, 0xFFFF8FA3); // língua de fora, tonto
        } else {
            // Olho zangado com sobrancelha.
            d.circle(headX + dir * 5f, headY - 4f, 3.6f, 0xFF1A1A2E);
            d.circle(headX + dir * 3.8f, headY - 5.4f, 1.2f, 0xFFFFFFFF);
            d.line(headX + dir * 0f, headY - 12f, headX + dir * 11f, headY - 8f, 3.4f, 0xFF6B4226);
            // Língua a arfar.
            float pant = 12f + (float) Math.sin(time * 16f + cx) * 2.5f;
            d.roundRect(headX + dir * 13f - 4.5f, headY + 11f, 9.5f, pant, 4.5f, 0xFFFF8FA3);
            d.line(headX + dir * 13f, headY + 13f, headX + dir * 13f, headY + 11f + pant - 3f, 1.8f, 0xFFE56B84);
        }
    }

    // ---------------- HUD e ecrãs ----------------

    private static void drawHud(Game g, Draw d) {
        // Pílula esquerda: vidas, peixes e pontos.
        d.roundRect(14, 14, 304, 46, 23f, 0x33000000);
        d.roundRect(14, 12, 304, 46, 23f, 0xB31A1A2E);
        d.roundRect(20, 15, 292, 16, 8f, 0x22FFFFFF);
        int hearts = Math.max(3, g.lives);
        for (int i = 0; i < hearts; i++) {
            boolean full = i < g.lives;
            float pulse = full && g.lives == 1 ? 1f + (float) Math.sin(g.time * 7f) * 0.18f : 1f;
            d.text("♥", 42 + i * 27, 45, 25f * pulse, full ? 0xFFFF6B9D : 0x55FFFFFF, true, 1);
        }
        drawFish(d, 152, 35, g.time * 0.7f);
        d.text(g.fishCaught + "/" + g.level.fish.size(), 182, 44, 20f, 0xFFFFFFFF, true, 0);
        if (g.fishCombo >= 2 && g.fishComboTimer > 0f) {
            float pop = 1f + 0.12f * (float) Math.sin(g.time * 10f);
            int a = (int) (0xFF * Math.min(1f, g.fishComboTimer / 0.35f));
            d.text("x" + g.fishCombo, 232, 42, 16f * pop, (a << 24) | 0x00FFC93C, true, 1);
        }
        d.text(String.valueOf(g.score), 302, 44, 20f, 0xFFFFC93C, true, 2);
        // Pílula direita: nível.
        String label = "Nível " + (g.level.index + 1) + " · " + g.level.name;
        d.roundRect(Draw.WIDTH - 318, 14, 304, 46, 23f, 0x33000000);
        d.roundRect(Draw.WIDTH - 318, 12, 304, 46, 23f, 0xB31A1A2E);
        d.roundRect(Draw.WIDTH - 312, 15, 292, 16, 8f, 0x22FFFFFF);
        d.text(label, Draw.WIDTH - 166, 44, 18f, 0xFFFFFFFF, true, 1);
        // Tempo do nível (canto direito, abaixo do nome) — com centésimos.
        int totalCents = (int) (g.levelTimer * 100f);
        int m = totalCents / 6000;
        int s = (totalCents % 6000) / 100;
        int cs = totalCents % 100;
        String t = (m < 10 ? "0" : "") + m + ":" + (s < 10 ? "0" : "") + s + "." + (cs < 10 ? "0" : "") + cs;
        d.text("⏱ " + t, Draw.WIDTH - 30, 64, 18f, 0xFFFFFFFF, true, 2);
        // Barra de progresso até à casinha, ao centro.
        float prog = Math.max(0f, Math.min(1f, g.catX / Math.max(1f, g.level.goalX)));
        float bw = 220f, bx = Draw.WIDTH / 2f - bw / 2f;
        d.roundRect(bx - 4f, 18f, bw + 8f, 20f, 10f, 0x881A1A2E);
        d.roundRect(bx, 22f, bw, 12f, 6f, 0x55FFFFFF);
        if (prog > 0.01f) d.roundRect(bx, 22f, Math.max(12f, bw * prog), 12f, 6f, 0xFF57A639);
        d.text("⌂", bx + bw + 18f, 36f, 20f, 0xFFFFFFFF, true, 1);
        drawCat(d, bx + bw * prog, 40f, 0.32f, 1, g.runPhase, false, false, g.time, Math.abs(g.velX) > 30f);
    }

    private static void panel(Draw d, Game g, String title, String[] lines, String footer) {
        d.rect(0, 0, Draw.WIDTH, Draw.HEIGHT, 0x99000000);
        d.roundRect(244, 126, 480, 300, 26f, 0x55000000);
        d.verticalGradient(240, 120, 480, 300, 0xFF262645, 0xFF17172B);
        d.roundRect(240, 120, 480, 300, 26f, 0x00000000);
        d.line(258, 122, 702, 122, 3f, 0x44FFFFFF);
        // Yang a espreitar no topo do painel.
        drawCat(d, Draw.WIDTH / 2f, 138f, 0.85f, 1, 0f, false, true, g.time, false);
        d.text(title, Draw.WIDTH / 2f, 196f, 32f, 0xFFFFFFFF, true, 1);
        float y = 238f;
        for (String line : lines) {
            if (line == null || line.isEmpty()) continue;
            boolean stars = line.indexOf((char)0x2605) >= 0;
            boolean record = line.startsWith("Novo recorde");
            int size = stars ? 34 : 20;
            int color = stars ? 0xFFFFC93C : (record ? 0xFF7DFFB2 : 0xFFE8E8F2);
            d.text(line, Draw.WIDTH / 2f, y, size, color, stars || record, 1);
            y += stars ? 42f : 34f;
        }
        float pulse = 1f + (float) Math.sin(g.time * 3.5f) * 0.02f;
        float bw = 220f * pulse, bh = 48f * pulse;
        d.roundRect(Draw.WIDTH / 2f - bw / 2f + 3f, 356f + 5f, bw, bh, bh / 2f, 0x44000000);
        d.roundRect(Draw.WIDTH / 2f - bw / 2f, 356f, bw, bh, bh / 2f, 0xFFFFFFFF);
        d.text(footer, Draw.WIDTH / 2f, 388f, 21f, 0xFF1A1A2E, true, 1);
    }

    private static void drawPause(Game g, Draw d) {
        panel(d, g, "Pausa", new String[]{
            "A Yang está a descansar um bocadinho.",
            "Nível " + (g.level.index + 1) + " · " + g.level.name,
        }, "Continuar");
        float[] r = PHOTO_PAUSE_RECT;
        d.roundRect(r[0] + 3f, r[1] + 5f, r[2], r[3], r[3] / 2f, 0x44000000);
        d.roundRect(r[0], r[1], r[2], r[3], r[3] / 2f, 0xFF1A1A2E);
        d.text("📷  Modo foto", r[0] + r[2] / 2f, r[1] + 31f, 20f, 0xFFFFC93C, true, 1);
    }

    private static void drawPhotoButton(Game g, Draw d) {
        float[] r = PHOTO_BTN_RECT;
        d.circle(r[0] + r[2] / 2f, r[1] + r[3] / 2f, r[2] / 2f, 0xB31A1A2E);
        d.text("📷", r[0] + r[2] / 2f, r[1] + 37f, 24f, 0xFFFFFFFF, true, 1);
    }

    /** Barra mínima do modo foto (não entra na captura: ver Game.photoCapture). */
    private static void drawPhotoBar(Game g, Draw d) {
        d.roundRect(196, 468, 568, 68, 34f, 0xAA1A1A2E);
        drawMenuButton(d, PHOTO_SAVE_RECT, "📷  Guardar");
        drawMenuButton(d, PHOTO_SHARE_RECT, "Partilhar");
        drawMenuButton(d, PHOTO_EXIT_RECT, "Sair");
        d.text("Modo foto · " + g.level.name, 24, 38, 18f, 0xFFFFFFFF, true, 0);
    }

    private static void drawLevelComplete(Game g, Draw d) {
        String unlock = g.lastUnlockedNew
                ? "Nível " + (g.level.index + 2) + " desbloqueado!"
                : "Bom trabalho, Yang!";
        if (g.level.index == 9 || g.level.index == 19) {
            unlock = "Bloco seguinte desbloqueado!";
        }
        // Confetes a cair atrás do painel.
        for (int i = 0; i < 40; i++) {
            float x = wrap(hash(i * 31) * 1000f + (float) Math.sin(g.time * 2f + i) * 16f, Draw.WIDTH);
            float y = wrap(hash(i * 47) * 580f + g.time * (44f + hash(i * 7) * 40f), 580f) - 20f;
            int[] cols = {0xFFFF6B9D, 0xFFFFC93C, 0xFF6BB8FF, 0xFF7DFFB2};
            d.rect(x, y, 8f, 4f + (float) Math.abs(Math.sin(g.time * 5f + i)) * 6f, cols[i % 4]);
        }
        int totalCents = (int) (g.levelTimer * 100f);
        int m = totalCents / 6000;
        int s = (totalCents % 6000) / 100;
        int cs = totalCents % 100;
        String t = (m < 10 ? "0" : "") + m + ":" + (s < 10 ? "0" : "") + s + "." + (cs < 10 ? "0" : "") + cs;
        String ptsLine = "Peixes: " + g.fishCaught + "/" + g.level.fish.size()
                + " · Pontos: " + g.score + " · Tempo: " + t;
        int prevBest = g.progress.bestTime[g.level.index];
        String bestLine = "";
        if (prevBest > 0) {
            int pm = prevBest / 6000;
            int ps = (prevBest % 6000) / 100;
            int pcs = prevBest % 100;
            bestLine = "Melhor tempo: " + (pm < 10 ? "0" : "") + pm + ":" + (ps < 10 ? "0" : "") + ps + "." + (pcs < 10 ? "0" : "") + pcs;
        }
        panel(d, g, "A Yang chegou à casinha!", new String[]{
            "★".repeat(g.lastStars) + "☆".repeat(3 - g.lastStars),
            ptsLine,
            bestLine.isEmpty() ? null : bestLine,
            unlock,
            g.lastNewRecord ? "Novo recorde!" : "",
        }, "Nível seguinte");
    }

    private static void drawGameOver(Game g, Draw d) {
        panel(d, g, "A Yang ficou sem vidas…", new String[]{
            "…mas as gatas têm sete!",
            "Peixes apanhados: " + g.fishCaught,
        }, "Tentar outra vez");
    }

    private static void drawVictory(Game g, Draw d) {
        int totalTime = g.progress.totalBestTime();
        int m = totalTime / 6000;
        int s = (totalTime % 6000) / 100;
        int cs = totalTime % 100;
        String timeStr = (m < 10 ? "0" : "") + m + ":" + (s < 10 ? "0" : "") + s + "." + (cs < 10 ? "0" : "") + cs;
        panel(d, g, "Yang Zen completo!", new String[]{
            "★★★",
            "A Yang terminou os 30 níveis e chegou a casa.",
            "Estrelas: " + g.progress.totalStars() + "/90"
                    + " · Peixes: " + g.progress.totalBestFish()
                    + " · Tempo total: " + timeStr,
        }, "Voltar ao menu");
    }

    // ---------------- Painel de volume ----------------

    private static void drawMenuButton(Draw d, float[] r, String label) {
        d.roundRect(r[0] + 3f, r[1] + 6f, r[2], r[3], r[3] / 2f, 0x44000000);
        d.roundRect(r[0], r[1], r[2], r[3], r[3] / 2f, 0xFF1A1A2E);
        d.roundRect(r[0] + 8f, r[1] + 5f, r[2] - 16f, r[3] * 0.38f, r[3] * 0.19f, 0x33FFFFFF);
        d.text(label, r[0] + r[2] / 2f, r[1] + 35f, 21f, 0xFFFFC93C, true, 1);
    }

    private static void drawSettingsButton(Game g, Draw d) {
        float[] r = SETTINGS_BTN_RECT;
        d.circle(r[0] + r[2] / 2f, r[1] + r[3] / 2f, r[2] / 2f, 0xB31A1A2E);
        d.text("⚙", r[0] + r[2] / 2f, r[1] + 37f, 27f, 0xFFFFFFFF, true, 1);
    }

    private static void drawSettings(Game g, Draw d) {
        if (g.state == Game.State.MENU) { drawFullSettings(g, d); return; }
        d.rect(0, 0, Draw.WIDTH, Draw.HEIGHT, 0x88000000);
        float[] p = SETTINGS_PANEL_RECT;
        d.verticalGradient(p[0], p[1], p[2], p[3], 0xFF262645, 0xFF17172B);
        d.roundRect(p[0], p[1], p[2], p[3], 24f, 0x00000000);
        d.line(p[0] + 20, p[1] + 3, p[0] + p[2] - 20, p[1] + 3, 3f, 0x44FFFFFF);
        d.text("Volume", Draw.WIDTH / 2f, p[1] + 44f, 28f, 0xFFFFFFFF, true, 1);
        drawSlider(d, "Música", MUSIC_SLIDER_RECT, g.progress.musicVolume, g.progress.muted);
        drawSlider(d, "Sons", SOUND_SLIDER_RECT, g.progress.soundVolume, g.progress.muted);
        float[] m = MUTE_RECT, c = SETTINGS_CLOSE_RECT;
        d.roundRect(m[0], m[1], m[2], m[3], m[3] / 2f, g.progress.muted ? 0xFFFF6B9D : 0x33FFFFFF);
        d.text(g.progress.muted ? "Silenciado" : "Silenciar tudo", m[0] + m[2] / 2f, m[1] + 26f,
                17f, 0xFFFFFFFF, true, 1);
        d.roundRect(c[0], c[1], c[2], c[3], c[3] / 2f, 0xFFFFFFFF);
        d.text("Fechar", c[0] + c[2] / 2f, c[1] + 26f, 17f, 0xFF1A1A2E, true, 1);
    }

    /** Ecrã de definições do menu: volumes, silenciar, apagar progresso e créditos. */
    private static void drawFullSettings(Game g, Draw d) {
        d.rect(0, 0, Draw.WIDTH, Draw.HEIGHT, 0x99000000);
        float[] p = FULL_SETTINGS_PANEL_RECT;
        d.roundRect(p[0] + 4f, p[1] + 8f, p[2], p[3], 26f, 0x55000000);
        d.verticalGradient(p[0], p[1], p[2], p[3], 0xFF262645, 0xFF17172B);
        d.roundRect(p[0], p[1], p[2], p[3], 26f, 0x00000000);
        d.line(p[0] + 20, p[1] + 3, p[0] + p[2] - 20, p[1] + 3, 3f, 0x44FFFFFF);
        d.text("⚙  Definições", Draw.WIDTH / 2f, p[1] + 48f, 30f, 0xFFFFFFFF, true, 1);
        drawSlider(d, "Música", FULL_MUSIC_SLIDER_RECT, g.progress.musicVolume, g.progress.muted);
        drawSlider(d, "Sons", FULL_SOUND_SLIDER_RECT, g.progress.soundVolume, g.progress.muted);

        // Vibração toggle
        float[] v = FULL_VIBRATION_RECT;
        d.roundRect(v[0], v[1], v[2], v[3], v[3] / 2f, g.progress.vibrationEnabled ? 0xFF57A639 : 0x33FFFFFF);
        d.text(g.progress.vibrationEnabled ? "Vibração: ligada" : "Vibração: desligada",
                v[0] + v[2] / 2f, v[1] + 28f, 18f, 0xFFFFFFFF, true, 1);

        // Ajuda de salto (coyote + jump buffer) toggle
        float[] a = FULL_ASSIST_RECT;
        d.roundRect(a[0], a[1], a[2], a[3], a[3] / 2f, g.progress.assistEnabled ? 0xFF57A639 : 0x33FFFFFF);
        d.text(g.progress.assistEnabled ? "Ajuda de salto: ligada" : "Ajuda de salto: desligada",
                a[0] + a[2] / 2f, a[1] + 28f, 18f, 0xFFFFFFFF, true, 1);

        float[] m = FULL_MUTE_RECT;
        if (g.confirmResetProgress) {
            d.text("Apagar níveis, estrelas e pontos?", Draw.WIDTH / 2f,
                    m[1] + 28f, 19f, 0xFFFF6B9D, true, 1);
        } else {
            d.roundRect(m[0], m[1], m[2], m[3], m[3] / 2f, g.progress.muted ? 0xFFFF6B9D : 0x33FFFFFF);
            d.text(g.progress.muted ? "Silenciado — tocar para ouvir" : "Silenciar tudo",
                    m[0] + m[2] / 2f, m[1] + 28f, 18f, 0xFFFFFFFF, true, 1);
        }

        if (g.confirmResetProgress) {
            float[] yes = CONFIRM_RESET_RECT, no = CANCEL_RESET_RECT;
            d.roundRect(yes[0], yes[1], yes[2], yes[3], yes[3] / 2f, 0xFFE5484D);
            d.text("Sim, apagar", yes[0] + yes[2] / 2f, yes[1] + 28f, 18f, 0xFFFFFFFF, true, 1);
            d.roundRect(no[0], no[1], no[2], no[3], no[3] / 2f, 0x33FFFFFF);
            d.text("Cancelar", no[0] + no[2] / 2f, no[1] + 28f, 18f, 0xFFFFFFFF, true, 1);
        } else {
            float[] r = RESET_PROGRESS_RECT;
            d.roundRect(r[0], r[1], r[2], r[3], r[3] / 2f, 0x33E5484D);
            d.text("Apagar progresso", r[0] + r[2] / 2f, r[1] + 28f, 18f, 0xFFFF8FA3, true, 1);
        }

        d.text("Yang Zen · um jogo PutZone", Draw.WIDTH / 2f, 398f, 18f, 0xFFFFC93C, true, 1);
        d.text("Com a Yang, a gata branca de olhos verdes.", Draw.WIDTH / 2f, 420f, 15f, 0xFFB9BCD6, false, 1);
        float[] c = FULL_SETTINGS_CLOSE_RECT;
        d.roundRect(c[0], c[1], c[2], c[3], c[3] / 2f, 0xFFFFFFFF);
        d.text("Fechar", c[0] + c[2] / 2f, c[1] + 28f, 18f, 0xFF1A1A2E, true, 1);
    }

    private static void drawSlider(Draw d, String label, float[] r, float value, boolean muted) {
        d.text(label, r[0], r[1] - 8f, 18f, 0xFFE8E8F2, true, 0);
        d.text(Math.round(value * 100) + "%", r[0] + r[2], r[1] - 8f, 18f, 0xFFFFC93C, true, 2);
        float cy = r[1] + r[3] / 2f;
        d.roundRect(r[0], cy - 6f, r[2], 12f, 6f, 0x44FFFFFF);
        int fill = muted ? 0xFF8A8FA3 : 0xFF57A639;
        if (value > 0.01f) d.roundRect(r[0], cy - 6f, Math.max(12f, r[2] * value), 12f, 6f, fill);
        float kx = r[0] + r[2] * value;
        d.circle(kx, cy, 17f, 0x33000000);
        d.circle(kx, cy - 2f, 16f, 0xFFFFFFFF);
        d.circle(kx, cy - 2f, 7f, fill);
    }
}
