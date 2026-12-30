package com.putzone.yangzen.core;

import java.util.Random;

/**
 * Música de fundo sintetizada, uma faixa por cenário (e uma para o menu).
 *
 * Sem ficheiros de áudio: cada faixa é uma receita — nota base, escala,
 * andamento, densidade e uma semente que gera a melodia de forma
 * determinística (a mesma sempre que o jogo arranca). O núcleo rende o
 * loop completo para amostras PCM ({@link #renderLoop}) e cada
 * plataforma toca-o em repetição: AudioTrack no Android, Clip no PC.
 *
 * A melodia anda por graus vizinhos da escala pentatónica, por isso
 * soa sempre consonante; por baixo há um baixo simples e um acorde
 * suave que muda a cada 8 passos. Cenários noturnos são mais lentos
 * e graves, cenários de festa/praia mais rápidos e brilhantes.
 */
public class Music {
    /** Faixa do menu (as dos cenários são 0..19, como em Themes). */
    public static final int MENU = -1;
    public static final int SAMPLE_RATE = 22050;
    private static final int STEPS = 32; // colcheias por loop

    public static class Track {
        public final String name;
        public final int rootMidi;     // nota base da melodia
        public final int bpm;
        public final int[] scale;      // intervalos da escala (semitons)
        public final double density;   // probabilidade de nota em cada passo
        public final double brightness;// peso dos harmónicos (timbre)
        public final long seed;

        Track(String name, int rootMidi, int bpm, int[] scale,
              double density, double brightness, long seed) {
            this.name = name; this.rootMidi = rootMidi; this.bpm = bpm;
            this.scale = scale; this.density = density;
            this.brightness = brightness; this.seed = seed;
        }
    }

    private static final int[] PENTA_MAIOR = {0, 2, 4, 7, 9};
    private static final int[] PENTA_MENOR = {0, 3, 5, 7, 10};
    private static final int[] DORICO      = {0, 2, 3, 5, 7, 9, 10};

    /** Faixa do menu: calma, a convidar a jogar. */
    public static final Track MENU_TRACK =
            new Track("Menu", 69, 84, PENTA_MAIOR, 0.45, 0.25, 20261230L);

    /** Uma faixa por cenário, na mesma ordem de Themes.ALL. */
    public static final Track[] BY_THEME = {
        new Track("O Jardim",           72, 104, PENTA_MAIOR, 0.62, 0.35, 101L),
        new Track("Os Telhados",        69, 100, PENTA_MAIOR, 0.58, 0.40, 102L),
        new Track("Noite na Rua",       64,  76, PENTA_MENOR, 0.40, 0.18, 103L),
        new Track("Praia ao Amanhecer", 74, 108, PENTA_MAIOR, 0.60, 0.45, 104L),
        new Track("Floresta de Outono", 67,  92, DORICO,      0.52, 0.30, 105L),
        new Track("Neve na Montanha",   76,  88, PENTA_MAIOR, 0.42, 0.55, 106L),
        new Track("Deserto Dourado",    65,  96, PENTA_MENOR, 0.50, 0.32, 107L),
        new Track("Rio Calmo",          71,  90, PENTA_MAIOR, 0.48, 0.28, 108L),
        new Track("Festa da Aldeia",    72, 116, PENTA_MAIOR, 0.70, 0.50, 109L),
        new Track("Gruta dos Cristais", 62,  80, PENTA_MENOR, 0.38, 0.60, 110L),
        new Track("Chuva na Cidade",    66,  86, DORICO,      0.46, 0.22, 111L),
        new Track("Aurora",             68,  82, PENTA_MAIOR, 0.44, 0.48, 112L),
        new Track("Lagoa dos Nenúfares",70,  88, PENTA_MAIOR, 0.46, 0.30, 113L),
        new Track("Campo de Girassóis", 73, 106, PENTA_MAIOR, 0.62, 0.42, 114L),
        new Track("Mercado Colorido",   71, 112, DORICO,      0.66, 0.46, 115L),
        new Track("Cascata Escondida",  72,  94, PENTA_MAIOR, 0.50, 0.52, 116L),
        new Track("Dunas ao Luar",      63,  78, PENTA_MENOR, 0.40, 0.20, 117L),
        new Track("Vulcão Adormecido",  60,  84, PENTA_MENOR, 0.44, 0.26, 118L),
        new Track("Jardim de Cerejeiras",74,  90, PENTA_MAIOR, 0.48, 0.50, 119L),
        new Track("Farol à Beira-Mar",  67,  86, DORICO,      0.46, 0.34, 120L),
    };

    public static Track track(int id) {
        return id == MENU ? MENU_TRACK : BY_THEME[id % BY_THEME.length];
    }

    /** Duração do loop em segundos. */
    public static double loopSeconds(Track t) {
        return STEPS * 60.0 / t.bpm / 2.0;
    }

    private static double freq(int midi) {
        return 440.0 * Math.pow(2.0, (midi - 69) / 12.0);
    }

    /**
     * Rende o loop completo em PCM 16-bit mono.
     * O fim liga ao início sem clique: cada nota tem envelope próprio
     * e as caudas que passam do fim são somadas no princípio.
     */
    public static short[] renderLoop(int trackId) {
        Track t = track(trackId);
        int total = (int) (loopSeconds(t) * SAMPLE_RATE);
        double[] mix = new double[total];
        double stepSec = 60.0 / t.bpm / 2.0;

        // Melodia: passeio por graus vizinhos, com pausas.
        Random rng = new Random(t.seed);
        int degree = t.scale.length; // começa uma oitava acima da base
        for (int s = 0; s < STEPS; s++) {
            if (rng.nextDouble() > t.density) continue;
            degree += rng.nextInt(5) - 2;
            int maxDegree = t.scale.length * 2 - 1;
            if (degree < 0) degree = 1;
            if (degree > maxDegree) degree = maxDegree - 1;
            int midi = t.rootMidi + t.scale[degree % t.scale.length]
                    + 12 * (degree / t.scale.length);
            double len = stepSec * (rng.nextDouble() < 0.25 ? 1.9 : 0.95);
            addTone(mix, s * stepSec, freq(midi), len, 0.34, t.brightness);
        }

        // Baixo e acorde: progressão I–vi–IV–V em graus da escala,
        // um acorde a cada 8 passos (2 tempos... 4 colcheias x2).
        int[] chords = {0, 5, 3, 4}; // graus (podem sair da escala: usa módulo+oitava)
        for (int bar = 0; bar < 4; bar++) {
            int chordDegree = chords[bar];
            int rootMidi = t.rootMidi - 12 + scaleNote(t, chordDegree);
            double start = bar * 8 * stepSec;
            // Baixo nos tempos fortes.
            for (int beat = 0; beat < 4; beat++) {
                addTone(mix, start + beat * 2 * stepSec, freq(rootMidi - 12),
                        stepSec * 1.8, 0.30, 0.08);
            }
            // Acorde suave (fundamental, terça da escala, quinta).
            addTone(mix, start, freq(rootMidi), stepSec * 8, 0.10, 0.12);
            addTone(mix, start, freq(rootMidi + scaleNote(t, chordDegree + 2)
                    - scaleNote(t, chordDegree)), stepSec * 8, 0.08, 0.12);
            addTone(mix, start, freq(rootMidi + 7), stepSec * 8, 0.08, 0.12);
        }

        // Normalizar para não distorcer nem ficar baixo demais.
        double peak = 0;
        for (double v : mix) peak = Math.max(peak, Math.abs(v));
        double gain = peak > 0 ? 0.82 / peak : 1.0;
        short[] out = new short[total];
        for (int i = 0; i < total; i++) {
            out[i] = (short) Math.max(Short.MIN_VALUE,
                    Math.min(Short.MAX_VALUE, mix[i] * gain * Short.MAX_VALUE));
        }
        return out;
    }

    /** Semitons de um grau da escala (graus fora do intervalo sobem oitavas). */
    private static int scaleNote(Track t, int degree) {
        int len = t.scale.length;
        return t.scale[((degree % len) + len) % len] + 12 * Math.floorDiv(degree, len);
    }

    /** Soma uma nota sinusoidal com harmónicos e envelope suave ao mix. */
    private static void addTone(double[] mix, double startSec, double freq,
                                double seconds, double volume, double brightness) {
        int start = (int) (startSec * SAMPLE_RATE);
        int samples = (int) (seconds * SAMPLE_RATE);
        for (int i = 0; i < samples; i++) {
            double t = (double) i / samples;
            double envelope = Math.min(1.0, t * 12) * Math.pow(1.0 - t, 1.4);
            double phase = 2 * Math.PI * freq * i / SAMPLE_RATE;
            double v = Math.sin(phase)
                    + brightness * 0.5 * Math.sin(2 * phase)
                    + brightness * 0.22 * Math.sin(3 * phase);
            int idx = (start + i) % mix.length; // cauda volta ao início: loop sem clique
            mix[idx] += v * envelope * volume;
        }
    }
}
