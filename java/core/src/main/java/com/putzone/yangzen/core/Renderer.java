package com.putzone.yangzen.core;

/**
 * Desenha o jogo todo com as primitivas de Draw.
 *
 * Menu estilo PlayStation: fila horizontal de tiles quadrados sobre o
 * cenário do nível selecionado, tile focado maior com contorno branco
 * e brilho, título grande por baixo, botão Jogar em pílula branca e
 * os símbolos △○×□ discretos no fundo. Só aparecem os 10 níveis do
 * bloco atual; os bloqueados ficam a cinzento com cadeado.
 */
public class Renderer {
    // Retângulos partilhados com a deteção de toques no Game.
    public static final float[] PLAY_RECT = {380, 428, 200, 52};
    public static final float[] BLOCK_PREV_RECT = {24, 196, 44, 64};
    public static final float[] BLOCK_NEXT_RECT = {892, 196, 44, 64};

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
        if (g.toastTimer > 0 && !g.toast.isEmpty()) {
            float w = 420f;
            d.roundRect((Draw.WIDTH - w) / 2f, 18f, w, 40f, 20f, 0xCC1A1A2E);
            d.text(g.toast, Draw.WIDTH / 2f, 44f, 19f, 0xFFFFFFFF, true, 1);
        }
    }

    // ---------------- Menu estilo PlayStation ----------------

    private static void drawMenu(Game g, Draw d) {
        Themes.Theme theme = Themes.of(g.menuSelected);
        d.verticalGradient(0, 0, Draw.WIDTH, Draw.HEIGHT, theme.skyTop, theme.skyBottom);
        drawHills(d, theme, 0f, g.time);
        // Símbolos discretos no fundo.
        int ghost = theme.night ? 0x22FFFFFF : 0x22000000;
        d.text("△", 90, 130, 64, ghost, true, 1);
        d.text("○", 870, 120, 64, ghost, true, 1);
        d.text("×", 150, 470, 64, ghost, true, 1);
        d.text("□", 820, 480, 64, ghost, true, 1);

        int ink = theme.night ? 0xFFFFFFFF : 0xFF1A1A2E;
        d.text("Yang Zen", Draw.WIDTH / 2f, 66f, 46f, ink, true, 1);
        d.text("A Yang, a gata branca de olhos verdes", Draw.WIDTH / 2f, 94f, 18f, ink, false, 1);
        String blockLabel = "Bloco " + (g.menuBlock + 1) + " de " + g.progress.visibleBlocks()
                + " · Níveis " + (g.menuBlock * 10 + 1) + "–" + (g.menuBlock * 10 + 10);
        d.text(blockLabel, Draw.WIDTH / 2f, 142f, 20f, ink, true, 1);
        String done = g.progress.completedCount() + " de 30 completos · "
                + g.progress.totalStars() + " estrelas";
        d.text(done, Draw.WIDTH / 2f, 164f, 16f, ink, false, 1);

        // Setas de bloco (só para blocos já desbloqueados).
        if (g.menuBlock > 0) d.text("‹", 46, 242, 52, ink, true, 1);
        if (g.menuBlock < g.progress.visibleBlocks() - 1) d.text("›", 914, 242, 52, ink, true, 1);

        // Tiles dos 10 níveis do bloco.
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
            if (unlocked) {
                d.roundRect(x, y, s, s, 10f, t.skyBottom);
                d.circle(x + s * 0.78f, y + s * 0.24f, s * 0.13f, t.accent);
                d.oval(x + s * 0.05f, y + s * 0.52f, s * 0.9f, s * 0.42f, t.hill);
                d.rect(x + 3f, y + s * 0.78f, s - 6f, s * 0.19f, t.groundTop);
                drawCat(d, x + s * 0.5f, y + s * 0.78f, 0.55f, 1, 0f, false, false);
            } else {
                d.roundRect(x, y, s, s, 10f, 0xFF3A3F4A);
                drawLock(d, x + s / 2f, y + s / 2f - 4f, s * 0.36f);
            }
            if (selected) {
                // Contorno branco com brilho: desenhar moldura por linhas.
                d.line(x - 3, y - 3, x + s + 3, y - 3, 4f, 0xFFFFFFFF);
                d.line(x - 3, y + s + 3, x + s + 3, y + s + 3, 4f, 0xFFFFFFFF);
                d.line(x - 3, y - 3, x - 3, y + s + 3, 4f, 0xFFFFFFFF);
                d.line(x + s + 3, y - 3, x + s + 3, y + s + 3, 4f, 0xFFFFFFFF);
            }
            d.text(String.valueOf(index + 1), x + s / 2f, y + s + 22f, 17f, ink, true, 1);
            if (g.progress.completed[index]) {
                d.text("★".repeat(Math.max(1, g.progress.stars[index])),
                        x + s / 2f, y + 20f, 15f, 0xFFFFC93C, true, 1);
            }
        }

        // Detalhe do nível selecionado.
        Level sel = LevelGenerator.generate(g.menuSelected);
        String title = "Nível " + (g.menuSelected + 1) + " · " + sel.name;
        d.text(title, Draw.WIDTH / 2f, 348f, 30f, ink, true, 1);
        String chips = sel.fish.size() + " peixes · Patinhas " + "●".repeat(sel.difficultyPaws()) + "○".repeat(5 - sel.difficultyPaws())
                + " " + sel.difficultyLabel();
        if (g.progress.completed[g.menuSelected]) {
            chips += " · Melhor: " + g.progress.bestFish[g.menuSelected] + "/" + sel.fish.size() + " peixes";
        } else if (!g.progress.isUnlocked(g.menuSelected)) {
            chips = "Passa o nível " + g.menuSelected + " para desbloquear";
        }
        d.text(chips, Draw.WIDTH / 2f, 378f, 18f, ink, false, 1);

        // Botão Jogar em pílula branca.
        d.roundRect(PLAY_RECT[0], PLAY_RECT[1], PLAY_RECT[2], PLAY_RECT[3], 26f, 0xFFFFFFFF);
        d.text("▶  Jogar", Draw.WIDTH / 2f, PLAY_RECT[1] + 35f, 24f, 0xFF1A1A2E, true, 1);
        d.text("Setas escolhem · Enter joga · M silencia", Draw.WIDTH / 2f, 516f, 15f, ink, false, 1);
    }

    private static void drawLock(Draw d, float cx, float cy, float s) {
        d.roundRect(cx - s / 2f, cy - s * 0.1f, s, s * 0.8f, 6f, 0xFF9AA3B2);
        d.oval(cx - s * 0.32f, cy - s * 0.75f, s * 0.64f, s * 0.8f, 0xFF9AA3B2);
        d.oval(cx - s * 0.18f, cy - s * 0.6f, s * 0.36f, s * 0.5f, 0xFF3A3F4A);
        d.circle(cx, cy + s * 0.22f, s * 0.11f, 0xFF3A3F4A);
    }

    // ---------------- Nível ----------------

    private static void drawLevel(Game g, Draw d) {
        Level level = g.level;
        Themes.Theme theme = Themes.ALL[level.theme];
        d.verticalGradient(0, 0, Draw.WIDTH, Draw.HEIGHT, theme.skyTop, theme.skyBottom);
        drawHills(d, theme, g.cameraX, g.time);
        if (theme.night) drawStars(d, g.cameraX, g.time);

        float cam = g.cameraX;

        // Plataformas e chão.
        for (Level.Platform p : level.platforms) {
            float x = p.x - cam;
            if (x + p.w < -40 || x > Draw.WIDTH + 40) continue;
            d.rect(x, p.y, p.w, p.h, theme.ground);
            d.rect(x, p.y, p.w, 14f, theme.groundTop);
            if (p.moving) {
                d.rect(x + 6, p.y + p.h - 6, p.w - 12, 4f, theme.accent);
            }
        }

        // Poças bem visíveis por cima do chão, com rebordo molhado escuro.
        for (Level.Puddle puddle : level.puddles) {
            float x = puddle.x - cam;
            if (x + puddle.w < 0 || x > Draw.WIDTH) continue;
            d.oval(x - 6, Level.GROUND_Y - 7, puddle.w + 12, 18f, 0xFF2E4A5E);
            d.oval(x, Level.GROUND_Y - 5, puddle.w, 14f, 0xFF4AA3DF);
            d.oval(x + puddle.w * 0.2f, Level.GROUND_Y - 3, puddle.w * 0.35f, 6f, 0xFFBFE3FF);
        }

        // Almofadas/molas.
        for (Level.Cushion cushion : level.cushions) {
            float x = cushion.x - cam;
            if (x < -60 || x > Draw.WIDTH + 60) continue;
            float squashY = cushion.squash * 10f;
            d.roundRect(x - 30, Level.GROUND_Y - 24 + squashY, 60, 24 - squashY, 10f, 0xFFFF6B9D);
            d.roundRect(x - 30, Level.GROUND_Y - 24 + squashY, 60, 9f, 5f, 0xFFFF9EC4);
            d.line(x - 16, Level.GROUND_Y - 2, x + 16, Level.GROUND_Y - 2, 3f, 0xFF8A8F98);
        }

        // Pontos de controlo (bandeiras).
        for (Level.Checkpoint cp : level.checkpoints) {
            float x = cp.x - cam;
            if (x < -60 || x > Draw.WIDTH + 60) continue;
            d.line(x, Level.GROUND_Y, x, Level.GROUND_Y - 92f, 5f, 0xFF6B4A2B);
            int flag = cp.active ? 0xFF57A639 : 0xFFB9C0CC;
            float wave = (float) Math.sin(g.time * 6f + cp.x) * 4f;
            d.triangle(x, Level.GROUND_Y - 92f, x, Level.GROUND_Y - 58f,
                    x + 46f, Level.GROUND_Y - 75f + wave, flag);
        }

        // Casinha no fim.
        drawHouse(d, level.goalX - cam, theme, g.time);

        // Peixes a brilhar.
        for (Level.Fish fish : level.fish) {
            if (fish.taken) continue;
            float x = fish.x - cam;
            if (x < -40 || x > Draw.WIDTH + 40) continue;
            float bob = (float) Math.sin(g.time * 3f + fish.x * 0.05f) * 4f;
            drawFish(d, x, fish.y + bob);
        }

        // Novelo de vida extra.
        if (level.yarn != null && !level.yarn.taken) {
            float x = level.yarn.x - cam;
            if (x > -60 && x < Draw.WIDTH + 60) {
                float bob = (float) Math.sin(g.time * 2.4f) * 5f;
                d.circle(x, level.yarn.y + bob, 20f, 0xFFFF6B9D);
                d.line(x - 16, level.yarn.y + bob - 8, x + 16, level.yarn.y + bob + 8, 3f, 0xFFD94F7E);
                d.line(x - 16, level.yarn.y + bob + 8, x + 16, level.yarn.y + bob - 8, 3f, 0xFFD94F7E);
                d.text("♥", x, level.yarn.y + bob - 28f, 20f, 0xFFFF6B9D, true, 1);
            }
        }

        // Cães.
        for (Level.Dog dog : level.dogs) {
            float x = dog.x - cam;
            if (x < -90 || x > Draw.WIDTH + 90) continue;
            drawDog(d, x + 26f, dog.y, dog.dir, g.time, dog.stomped);
        }

        // A Yang (pisca quando invulnerável).
        boolean blink = g.invulnerableTimer > 0 && ((int) (g.time * 12f) % 2 == 0)
                && g.state == Game.State.PLAYING;
        if (!blink) {
            float cx = g.catX - cam + g.catW / 2f;
            float feetY = g.catY + g.catH;
            // Sombra dinâmica.
            d.oval(cx - 24, Math.min(Level.GROUND_Y + 6f, feetY + 30f), 48, 10f, 0x33000000);
            drawCat(d, cx, feetY, 1f + g.squash * 0.4f, g.facing, g.runPhase,
                    !g.onGround, g.speechTimer > 0);
            if (g.speechTimer > 0 && !g.speech.isEmpty()) {
                float w = 30f + g.speech.length() * 11f;
                d.roundRect(cx - w / 2f, g.catY - 52f, w, 32f, 14f, 0xFFFFFFFF);
                d.text(g.speech, cx, g.catY - 30f, 17f, 0xFF1A1A2E, true, 1);
            }
        }
    }

    private static void drawHills(Draw d, Themes.Theme theme, float cam, float time) {
        // Sol ou lua.
        if (theme.night) {
            d.circle(830, 84, 34f, 0xFFF7F3D6);
            d.circle(814, 74, 30f, theme.skyTop);
        } else {
            d.circle(830, 84, 38f, 0xFFFFE08A);
            d.circle(830, 84, 30f, 0xFFFFC93C);
        }
        // Colinas em duas camadas com parallax.
        for (int layer = 0; layer < 2; layer++) {
            float offset = -(cam * (0.18f + layer * 0.16f)) % 480f;
            int color = layer == 0 ? theme.hill : theme.groundTop;
            float baseY = layer == 0 ? 470f : 505f;
            for (int i = -1; i < 4; i++) {
                d.oval(offset + i * 480f - 60f, baseY - 150f, 560f, 260f, color);
            }
        }
    }

    private static void drawStars(Draw d, float cam, float time) {
        for (int i = 0; i < 70; i++) {
            float x = (i * 173f - cam * 0.1f) % Draw.WIDTH;
            if (x < 0) x += Draw.WIDTH;
            float y = (i * 97f) % 300f + 16f;
            float tw = 1.6f + (float) Math.sin(time * 3f + i) * 0.9f;
            d.circle(x, y, tw, 0xFFFFFFFF);
        }
    }

    private static void drawHouse(Draw d, float x, Themes.Theme theme, float time) {
        if (x < -220 || x > Draw.WIDTH + 220) return;
        float gy = Level.GROUND_Y;
        d.rect(x, gy - 104f, 128f, 104f, 0xFFFFF3E0);
        d.triangle(x - 14f, gy - 104f, x + 142f, gy - 104f, x + 64f, gy - 168f, 0xFFC94F4F);
        d.roundRect(x + 46f, gy - 66f, 38f, 66f, 8f, 0xFF6B4A2B);
        d.circle(x + 76f, gy - 34f, 4f, 0xFFFFC93C);
        d.rect(x + 14f, gy - 84f, 26f, 26f, 0xFFFFE08A);
        d.rect(x + 90f, gy - 84f, 26f, 26f, 0xFFFFE08A);
        // Lanterna acesa.
        float glow = 10f + (float) Math.sin(time * 5f) * 2f;
        d.circle(x + 64f, gy - 84f, glow, 0x66FFC93C);
        d.circle(x + 64f, gy - 84f, 5f, 0xFFFFC93C);
    }

    private static void drawFish(Draw d, float x, float y) {
        d.oval(x - 17, y - 10, 34, 20, 0xFFFF9F43);
        d.triangle(x + 12, y, x + 26, y - 11, x + 26, y + 11, 0xFFFF7B2E);
        d.circle(x - 8, y - 2, 3.2f, 0xFF1A1A2E);
        d.line(x + 2, y - 8, x + 2, y + 8, 2.5f, 0xFFFF7B2E);
    }

    /** A Yang: branca, olhos verdes, coleira castanha. cx/feetY = centro e pés. */
    static void drawCat(Draw d, float cx, float feetY, float scale, int facing,
                        float runPhase, boolean airborne, boolean mouthOpen) {
        float s = scale;
        float bodyW = 46f * s, bodyH = 28f * s;
        float bodyY = feetY - bodyH - 10f * s;
        // Cauda ondulante.
        float tailBaseX = cx - facing * bodyW * 0.48f;
        float wag = (float) Math.sin(runPhase * 2f) * 6f * s;
        d.line(tailBaseX, bodyY + 8f * s, tailBaseX - facing * 18f * s,
                bodyY - 14f * s + wag, 7f * s, 0xFFFFFFFF);
        d.line(tailBaseX - facing * 18f * s, bodyY - 14f * s + wag,
                tailBaseX - facing * 26f * s, bodyY - 30f * s + wag * 1.6f, 6f * s, 0xFFFFFFFF);
        // Pernas a galopar.
        float legSwing = airborne ? 8f * s : (float) Math.sin(runPhase) * 10f * s;
        d.line(cx - 14f * s, bodyY + bodyH - 4f * s, cx - 14f * s + legSwing, feetY, 7f * s, 0xFFFFFFFF);
        d.line(cx + 14f * s, bodyY + bodyH - 4f * s, cx + 14f * s - legSwing, feetY, 7f * s, 0xFFFFFFFF);
        // Corpo.
        d.oval(cx - bodyW / 2f, bodyY, bodyW, bodyH, 0xFFFFFFFF);
        d.oval(cx - bodyW / 2f, bodyY, bodyW, bodyH * 0.45f, 0xFFF2EDE4);
        // Cabeça.
        float headR = 17f * s;
        float headX = cx + facing * (bodyW / 2f - 2f * s);
        float headY = bodyY + 2f * s;
        // Orelhas.
        d.triangle(headX - headR * 0.8f, headY - headR * 0.5f,
                headX - headR * 0.25f, headY - headR * 0.75f,
                headX - headR * 0.55f, headY - headR * 1.45f, 0xFFFFFFFF);
        d.triangle(headX + headR * 0.25f, headY - headR * 0.75f,
                headX + headR * 0.85f, headY - headR * 0.45f,
                headX + headR * 0.6f, headY - headR * 1.45f, 0xFFFFFFFF);
        d.circle(headX, headY, headR, 0xFFFFFFFF);
        // Coleira castanha com guizo.
        d.line(headX - headR * 0.75f, headY + headR * 0.72f,
                headX + headR * 0.75f, headY + headR * 0.72f, 6f * s, 0xFF8A5A33);
        d.circle(headX + facing * 4f * s, headY + headR * 0.95f, 4.5f * s, 0xFFFFC93C);
        // Olho verde e focinho.
        d.circle(headX + facing * headR * 0.42f, headY - headR * 0.12f, 4.2f * s, 0xFF2E9E5B);
        d.circle(headX + facing * headR * 0.42f, headY - headR * 0.12f, 1.8f * s, 0xFF1A1A2E);
        d.triangle(headX + facing * headR * 0.78f, headY + headR * 0.22f,
                headX + facing * headR * 1.0f, headY + headR * 0.22f,
                headX + facing * headR * 0.89f, headY + headR * 0.42f, 0xFFFF9EC4);
        if (mouthOpen) {
            d.oval(headX + facing * headR * 0.55f - 5f * s, headY + headR * 0.42f,
                    10f * s, 8f * s, 0xFF8A3B4F);
        }
        // Bigodes.
        d.line(headX + facing * headR * 0.7f, headY + headR * 0.3f,
                headX + facing * headR * 1.5f, headY + headR * 0.18f, 1.6f * s, 0xFFB9C0CC);
        d.line(headX + facing * headR * 0.7f, headY + headR * 0.42f,
                headX + facing * headR * 1.5f, headY + headR * 0.5f, 1.6f * s, 0xFFB9C0CC);
    }

    private static void drawDog(Draw d, float cx, float groundY, int dir, float time, boolean stomped) {
        float bodyW = 52f, bodyH = stomped ? 16f : 30f;
        float bodyY = groundY - bodyH - 12f;
        float trot = stomped ? 0f : (float) Math.sin(time * 14f + cx * 0.1f) * 7f;
        // Cauda a abanar.
        d.line(cx - dir * bodyW * 0.48f, bodyY + 6f, cx - dir * (bodyW * 0.48f + 16f),
                bodyY - 12f + trot, 6f, 0xFFB07A45);
        // Pernas.
        d.line(cx - 16, bodyY + bodyH - 2, cx - 16 + trot, groundY, 8f, 0xFFB07A45);
        d.line(cx + 16, bodyY + bodyH - 2, cx + 16 - trot, groundY, 8f, 0xFFB07A45);
        // Corpo e cabeça.
        d.oval(cx - bodyW / 2f, bodyY, bodyW, bodyH, 0xFFC98A54);
        float headX = cx + dir * (bodyW / 2f - 2f);
        float headY = bodyY + 4f;
        d.circle(headX, headY, 16f, 0xFFC98A54);
        d.oval(headX + dir * 8f - 11f, headY + 2f, 22f, 14f, 0xFFE0B183); // focinho
        d.circle(headX + dir * 17f, headY + 6f, 4f, 0xFF1A1A2E);          // nariz
        d.oval(headX - 12f, headY - 18f, 13f, 22f, 0xFF8A5A33);           // orelha caída
        if (stomped) {
            d.text("✦ ✦", cx, bodyY - 16f, 18f, 0xFFFFC93C, true, 1);
            d.line(headX + dir * 2f, headY - 6f, headX + dir * 10f, headY + 2f, 3f, 0xFF1A1A2E);
            d.line(headX + dir * 10f, headY - 6f, headX + dir * 2f, headY + 2f, 3f, 0xFF1A1A2E);
        } else {
            d.circle(headX + dir * 5f, headY - 4f, 3.4f, 0xFF1A1A2E);
            // Língua de fora.
            d.roundRect(headX + dir * 12f - 4f, headY + 12f, 9f, 13f, 4f, 0xFFFF8FA3);
        }
    }

    // ---------------- HUD e ecrãs ----------------

    private static void drawHud(Game g, Draw d) {
        d.roundRect(14, 12, 300, 44, 22f, 0xAA1A1A2E);
        d.text("♥".repeat(Math.max(0, g.lives)), 30, 43, 24f, 0xFFFF6B9D, true, 0);
        drawFish(d, 150, 34);
        d.text(g.fishCaught + "/" + g.level.fish.size(), 178, 43, 20f, 0xFFFFFFFF, true, 0);
        d.text(String.valueOf(g.score), 300, 43, 20f, 0xFFFFC93C, true, 2);
        String label = "Nível " + (g.level.index + 1) + " · " + g.level.name;
        d.roundRect(Draw.WIDTH - 314, 12, 300, 44, 22f, 0xAA1A1A2E);
        d.text(label, Draw.WIDTH - 164, 43, 18f, 0xFFFFFFFF, true, 1);
    }

    private static void panel(Draw d, String title, String[] lines, String footer) {
        d.rect(0, 0, Draw.WIDTH, Draw.HEIGHT, 0x99000000);
        d.roundRect(240, 120, 480, 300, 24f, 0xFF1E1E33);
        d.text(title, Draw.WIDTH / 2f, 186f, 34f, 0xFFFFFFFF, true, 1);
        float y = 232f;
        for (String line : lines) {
            d.text(line, Draw.WIDTH / 2f, y, 20f, 0xFFE8E8F2, false, 1);
            y += 34f;
        }
        d.roundRect(380, 356, 200, 48, 24f, 0xFFFFFFFF);
        d.text(footer, Draw.WIDTH / 2f, 388f, 21f, 0xFF1A1A2E, true, 1);
    }

    private static void drawPause(Game g, Draw d) {
        panel(d, "Pausa", new String[]{
            "A Yang está a descansar um bocadinho.",
            "Nível " + (g.level.index + 1) + " · " + g.level.name,
        }, "Continuar");
    }

    private static void drawLevelComplete(Game g, Draw d) {
        String unlock = g.lastUnlockedNew
                ? "Nível " + (g.level.index + 2) + " desbloqueado!"
                : "Bom trabalho, Yang!";
        if (g.level.index == 9 || g.level.index == 19) {
            unlock = "Bloco seguinte desbloqueado!";
        }
        panel(d, "A Yang chegou à casinha!", new String[]{
            "★".repeat(g.lastStars) + "☆".repeat(3 - g.lastStars),
            "Peixes: " + g.fishCaught + "/" + g.level.fish.size()
                    + " · Pontos: " + g.score,
            unlock,
        }, "Nível seguinte");
    }

    private static void drawGameOver(Game g, Draw d) {
        panel(d, "A Yang ficou sem vidas…", new String[]{
            "…mas as gatas têm sete!",
            "Peixes apanhados: " + g.fishCaught,
        }, "Tentar outra vez");
    }

    private static void drawVictory(Game g, Draw d) {
        panel(d, "Yang Zen completo!", new String[]{
            "A Yang terminou os 30 níveis e chegou a casa.",
            "Estrelas: " + g.progress.totalStars() + "/90"
                    + " · Peixes: " + g.progress.totalBestFish(),
        }, "Voltar ao menu");
    }
}
