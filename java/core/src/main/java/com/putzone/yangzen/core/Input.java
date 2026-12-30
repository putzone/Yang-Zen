package com.putzone.yangzen.core;

/**
 * Estado dos controlos num instante.
 *
 * O núcleo do jogo não sabe se as teclas vêm do teclado do PC ou dos
 * botões táteis do Android: cada plataforma preenche este objeto e o
 * jogo lê-o. Assim a lógica é exatamente a mesma nos dois lados.
 */
public class Input {
    public boolean left;        // andar para a esquerda (segurado)
    public boolean right;       // andar para a direita (segurado)
    public boolean down;        // descer / queda rápida (segurado)
    public boolean jumpHeld;    // botão de salto segurado
    public boolean jumpPressed; // botão de salto carregado neste instante
    public boolean pausePressed;
    public boolean confirmPressed; // Enter / tocar em Jogar
    public boolean backPressed;    // Esc / botão voltar

    /** Limpa os sinais de "carregado agora" depois de cada atualização. */
    public void clearPressed() {
        jumpPressed = false;
        pausePressed = false;
        confirmPressed = false;
        backPressed = false;
    }
}
