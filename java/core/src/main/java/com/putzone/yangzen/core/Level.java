package com.putzone.yangzen.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Dados de um nível: plataformas, peixes, cães, poças, almofadas,
 * pontos de controlo, novelo de vida extra e a casinha no fim.
 *
 * As coordenadas são em "píxeis do mundo": x cresce para a direita,
 * y cresce para baixo. O chão principal fica em y = GROUND_Y.
 */
public class Level {
    public static final float GROUND_Y = 460f; // topo do chão

    public final int index;        // 0..29
    public final String name;
    public final int theme;        // índice do cenário (ver Themes)
    public final float width;      // comprimento total do nível
    public final float goalX;      // onde está a casinha

    public final List<Platform> platforms = new ArrayList<>();
    public final List<Fish> fish = new ArrayList<>();
    public final List<Dog> dogs = new ArrayList<>();
    public final List<Puddle> puddles = new ArrayList<>();
    public final List<Cushion> cushions = new ArrayList<>();
    public final List<Checkpoint> checkpoints = new ArrayList<>();
    public Yarn yarn; // pode ser null

    public Level(int index, String name, int theme, float width, float goalX) {
        this.index = index;
        this.name = name;
        this.theme = theme;
        this.width = width;
        this.goalX = goalX;
    }

    /** Posição dentro do bloco de 10: 0 = fácil, 9 = o mais difícil do bloco. */
    public int positionInBlock() {
        return index % Progress.BLOCK_SIZE;
    }

    public String difficultyLabel() {
        int p = positionInBlock();
        if (p <= 2) return "Fácil";
        if (p <= 6) return "Médio";
        return "Difícil";
    }

    /** Patinhas de dificuldade, 1 a 5, conforme a posição no bloco. */
    public int difficultyPaws() {
        return 1 + positionInBlock() * 4 / 9;
    }

    // ---------- Peças do nível (classes pequenas e simples) ----------

    public static class Platform {
        public float x, y, w, h;
        public boolean ground;      // chão principal (não é atravessável por baixo)
        public boolean moving;      // plataforma móvel
        public float moveRange;     // distância que percorre
        public float moveSpeed;     // velocidade do vaivém
        public float baseX;         // posição inicial (para o vaivém)
        public float phase;         // fase inicial do vaivém
        public float dx;            // quanto se mexeu neste instante (para levar a Yang)
        public boolean crumbling;   // desmorona quando pisada (só plataformas flutuantes)
        public float crumbleTimer;  // tempo restante antes de cair (segundos)
        public boolean crumblingActive; // já começou a desmoronar (piscar)
        public boolean fallen;      // já caiu (não colide nem se desenha)

        public Platform(float x, float y, float w, float h, boolean ground) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.ground = ground;
            this.baseX = x;
        }
    }

    public static class Fish {
        public float x, y;
        public boolean taken;
        public Fish(float x, float y) { this.x = x; this.y = y; }
    }

    public static class Dog {
        public float x, y;          // y = topo do chão onde anda
        public float minX, maxX;    // patrulha entre estes limites
        public float speed;
        public int dir = 1;
        public boolean stomped;
        public float stompTimer;    // tempo até voltar a levantar-se
        public boolean hissed;      // a Yang já bufou para este cão?
        public float hissCooldown;  // cooldown temporal para não bufar repetidamente
        public Dog(float x, float minX, float maxX, float speed) {
            this.x = x; this.y = GROUND_Y; this.minX = minX; this.maxX = maxX; this.speed = speed;
        }
    }

    public static class Puddle {
        public float x, w; // sobre o chão, em y = GROUND_Y
        public Puddle(float x, float w) { this.x = x; this.w = w; }
    }

    public static class Cushion {
        public float x; // sobre o chão; lança a Yang para cima
        public float squash; // animação de compressão
        public Cushion(float x) { this.x = x; }
    }

    public static class Checkpoint {
        public float x;
        public boolean active;
        public Checkpoint(float x) { this.x = x; }
    }

    public static class Yarn {
        public float x, y;
        public boolean taken;
        public Yarn(float x, float y) { this.x = x; this.y = y; }
    }
}
