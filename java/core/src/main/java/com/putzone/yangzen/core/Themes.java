package com.putzone.yangzen.core;

/**
 * Cenários dos níveis: nome e cores.
 *
 * Há 20 cenários para os 30 níveis: os níveis 1 a 20 são todos em
 * lugares diferentes (o segundo bloco traz oito cenários novos) e o
 * bloco final regressa aos lugares do primeiro, como uma volta a casa. As cores são números ARGB
 * (alfa, vermelho, verde, azul), o formato que o Java2D e o Android
 * percebem os dois.
 */
public class Themes {
    public static class Theme {
        public final String name;
        public final int skyTop, skyBottom, hill, ground, groundTop, accent;
        public final boolean night;

        Theme(String name, int skyTop, int skyBottom, int hill,
              int ground, int groundTop, int accent, boolean night) {
            this.name = name;
            this.skyTop = skyTop; this.skyBottom = skyBottom; this.hill = hill;
            this.ground = ground; this.groundTop = groundTop; this.accent = accent;
            this.night = night;
        }
    }

    public static final Theme[] ALL = {
        new Theme("O Jardim",            0xFF7EC8F7, 0xFFDFF6FF, 0xFF8FD07A, 0xFF6B4A2B, 0xFF57A639, 0xFFFFC93C, false),
        new Theme("Os Telhados",         0xFFFF9E5E, 0xFFFFE3B3, 0xFFB5654D, 0xFF7A4A3A, 0xFFC96F4A, 0xFFFFD93C, false),
        new Theme("Noite na Rua",        0xFF141B3D, 0xFF2B3A6B, 0xFF1E2A4A, 0xFF333A4D, 0xFF4A5468, 0xFFFFE08A, true),
        new Theme("Praia ao Amanhecer",  0xFFFFD9A0, 0xFFFFF3D6, 0xFF7FD4C1, 0xFFE8C98A, 0xFFF7E3AC, 0xFFFF7B6B, false),
        new Theme("Floresta de Outono",  0xFFFFC98A, 0xFFFFEAD1, 0xFFD98A4A, 0xFF6B4226, 0xFFB5651D, 0xFFFF8C42, false),
        new Theme("Neve na Montanha",    0xFFBFE3FF, 0xFFF2FAFF, 0xFFDCEEFF, 0xFF8FA8BF, 0xFFFFFFFF, 0xFF6BB8FF, false),
        new Theme("Deserto Dourado",     0xFFFFB35E, 0xFFFFE8C2, 0xFFE8B86B, 0xFFD9A45B, 0xFFF2CE8F, 0xFF2E8B7A, false),
        new Theme("Rio Calmo",           0xFF8AD8F7, 0xFFE0F7FF, 0xFF6FCF97, 0xFF5B7A4A, 0xFF7FB069, 0xFF3A86FF, false),
        new Theme("Festa da Aldeia",     0xFF6B5CA5, 0xFFD9A0C9, 0xFF4A3F7A, 0xFF5A4A6B, 0xFF8A7CA8, 0xFFFFD93C, true),
        new Theme("Gruta dos Cristais",  0xFF1A1033, 0xFF33215E, 0xFF241547, 0xFF3A2A5E, 0xFF5E4A8A, 0xFF7DF9FF, true),
        new Theme("Chuva na Cidade",     0xFF5A6B7D, 0xFF9FB2C4, 0xFF46566B, 0xFF3D4652, 0xFF5A6B7D, 0xFFFFC93C, false),
        new Theme("Aurora",              0xFF0B2B3D, 0xFF1E6B6B, 0xFF123D4A, 0xFF2A4A5A, 0xFFDFF6FF, 0xFF7DFFB2, true),
        // Cenários novos do segundo bloco (níveis 13 a 20).
        new Theme("Lagoa dos Nenúfares", 0xFF7FD8D0, 0xFFE6FFF4, 0xFF4FA88A, 0xFF3E6B52, 0xFF6FCF97, 0xFFFF9EC4, false),
        new Theme("Campo de Girassóis",  0xFF8AD0F7, 0xFFFFF0C2, 0xFFC9A93C, 0xFF7A5A2B, 0xFFA8B93C, 0xFFFFC93C, false),
        new Theme("Mercado Colorido",    0xFFFFC98A, 0xFFFFF3D6, 0xFFB5654D, 0xFF8A5A44, 0xFFC98A6B, 0xFFFF6B9D, false),
        new Theme("Cascata Escondida",   0xFF6FC3DF, 0xFFDFF7FF, 0xFF3E7A6B, 0xFF4A5E52, 0xFF5E9E7A, 0xFF7DF9FF, false),
        new Theme("Dunas ao Luar",       0xFF2B2350, 0xFF5E4A8A, 0xFF4A3A6B, 0xFF6B5585, 0xFF9E86B8, 0xFFFFE08A, true),
        new Theme("Vulcão Adormecido",   0xFF4A2A33, 0xFFB5654D, 0xFF5E3A3A, 0xFF3A2A2E, 0xFF6B4A44, 0xFFFF7B3C, true),
        new Theme("Jardim de Cerejeiras",0xFFBFE3FF, 0xFFFFE6F2, 0xFF9ED07A, 0xFF6B4A2B, 0xFF7FB069, 0xFFFF9EC4, false),
        new Theme("Farol à Beira-Mar",   0xFF2B3A6B, 0xFFFF9E5E, 0xFF2E4A5E, 0xFF4A4238, 0xFF8A7A5E, 0xFFFFE08A, true),
    };

    public static Theme of(int levelIndex) {
        return ALL[levelIndex % ALL.length];
    }

    /** Nome do nível: cenário + número dentro do bloco quando repete. */
    public static String levelName(int levelIndex) {
        return of(levelIndex).name;
    }
}
