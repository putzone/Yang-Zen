package com.putzone.yangzen.core;

/**
 * Sons que o jogo pede à plataforma.
 *
 * O núcleo não toca sons: apenas regista eventos. No PC e no Android,
 * cada plataforma transforma estes eventos em som sintetizado.
 * Os miados são o coração do Yang Zen: alegres nas interações boas,
 * sofrido quando a Yang perde uma vida.
 */
public enum SoundEvent {
    MEOW_HAPPY,   // "Mrrp!" ao apanhar peixe ou pisar um cão
    MEOW_SURPRISE,// miado de surpresa na almofada/mola
    MEOW_PURR,    // ronronar no novelo e no ponto de controlo
    MEOW_HISS,    // bufar "Fssst!" quando um cão se aproxima
    MEOW_HURT,    // miado sofrido ao perder uma vida
    FISH,         // peixe apanhado (sobe de tom com o combo)
    STOMP,        // saltar em cima de um cão
    BOUNCE,       // almofada/mola
    SPLASH,       // cair numa poça
    CHECKPOINT,   // bandeira de ponto de controlo
    UNLOCK,       // nível ou bloco desbloqueado
    DENIED,       // tentar abrir nível bloqueado
    WIN,          // fim de nível
    GAME_OVER,
    SELECT,       // mexer no menu
    STEP,         // passinhos ao correr
    LAND,         // aterrar de um salto alto
    SKID,         // derrapar ao mudar de direção
    BARK,         // latido do cão que se aproxima
    JUMP,         // impulso do salto
    PHOTO_SHUTTER // clique do modo foto
}
