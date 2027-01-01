package com.putzone.yangzen.core;

/**
 * Primitivas de desenho que o núcleo pede à plataforma.
 *
 * O jogo desenha-se todo com estas operações simples, em coordenadas
 * virtuais de 960x540 (a área de jogo). No PC são implementadas com
 * Java2D (Graphics2D) e no Android com Canvas/Paint, e cada plataforma
 * escala para o ecrã real mantendo as proporções.
 *
 * As cores são números ARGB: 0xFFRRGGBB.
 */
public interface Draw {
    int WIDTH = 960;
    int HEIGHT = 540;

    void rect(float x, float y, float w, float h, int color);
    void roundRect(float x, float y, float w, float h, float radius, int color);
    void oval(float x, float y, float w, float h, int color);
    void circle(float cx, float cy, float r, int color);
    void line(float x1, float y1, float x2, float y2, float thickness, int color);
    void triangle(float x1, float y1, float x2, float y2, float x3, float y3, int color);

    /** Texto com tamanho em píxeis virtuais. align: 0 esquerda, 1 centro, 2 direita. */
    void text(String s, float x, float y, float size, int color, boolean bold, int align);

    /** Degradê vertical entre duas cores (para o céu). */
    void verticalGradient(float x, float y, float w, float h, int topColor, int bottomColor);

    /** Guarda/restaura transforma��o (para pequenos efeitos como abanǜo de cǽmara). */
    void save();
    void restore();
    void translate(float x, float y);
}
