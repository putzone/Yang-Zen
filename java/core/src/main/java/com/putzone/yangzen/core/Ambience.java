package com.putzone.yangzen.core;

import java.util.Random;

/**
 * Sons da natureza sintetizados, um ambiente por cenário (e menu),
 * como no Space web: pássaros no jardim, ondas na praia, grilos à
 * noite, chuva na cidade, gotas na gruta, vento na neve/deserto...
 *
 * Sem ficheiros: rende um loop PCM determinístico que as plataformas
 * tocam em repetição. O volume acompanha o da música (como no Space).
 */
public class Ambience {
    public static final int SAMPLE_RATE = Music.SAMPLE_RATE;
    private static final double SECONDS = 12.0;

    /** Ambiente do menu: jardim calmo com pássaros. */
    public static short[] renderLoop(int trackId) {
        int theme = trackId == Music.MENU ? 0
                : ((trackId % Themes.ALL.length) + Themes.ALL.length) % Themes.ALL.length;
        int total = (int) (SECONDS * SAMPLE_RATE);
        double[] mix = new double[total];
        Random rng = new Random(777000L + theme * 131L);

        switch (theme) {
            case 0, 4, 7 -> { birds(mix, rng, 14); breeze(mix, rng, 0.05); }        // jardim/outono/rio
            case 1 -> { birds(mix, rng, 8); breeze(mix, rng, 0.07); }               // telhados
            case 2, 11 -> { crickets(mix, rng); breeze(mix, rng, 0.04); }           // noite/aurora
            case 3 -> { waves(mix); gulls(mix, rng); }                              // praia
            case 5, 6 -> breeze(mix, rng, 0.13);                                    // neve/deserto: vento
            case 8 -> { crickets(mix, rng); murmur(mix, rng); }                     // festa da aldeia
            case 9 -> drips(mix, rng);                                              // gruta
            case 10 -> rain(mix, rng);                                              // chuva
            case 12 -> { birds(mix, rng, 10); frogs(mix, rng); breeze(mix, rng, 0.04); } // lagoa
            case 13, 18 -> { birds(mix, rng, 16); breeze(mix, rng, 0.06); }         // girassóis/cerejeiras
            case 14 -> { murmur(mix, rng); birds(mix, rng, 6); }                    // mercado
            case 15 -> { waves(mix); drips(mix, rng); }                             // cascata
            case 16 -> { crickets(mix, rng); breeze(mix, rng, 0.09); }              // dunas ao luar
            case 17 -> breeze(mix, rng, 0.16);                                      // vulcão: vento quente
            case 19 -> { waves(mix); gulls(mix, rng); breeze(mix, rng, 0.05); }     // farol
            default -> breeze(mix, rng, 0.05);
        }

        double peak = 0;
        for (double v : mix) peak = Math.max(peak, Math.abs(v));
        double gain = peak > 0 ? 0.5 / peak : 1.0; // ambiente discreto
        short[] out = new short[total];
        for (int i = 0; i < total; i++) {
            out[i] = (short) Math.max(Short.MIN_VALUE,
                    Math.min(Short.MAX_VALUE, mix[i] * gain * Short.MAX_VALUE));
        }
        return out;
    }

    private static void chirp(double[] mix, double start, double f0, double f1,
                              double seconds, double volume) {
        int s = (int) (start * SAMPLE_RATE), n = (int) (seconds * SAMPLE_RATE);
        double phase = 0;
        for (int i = 0; i < n; i++) {
            double t = (double) i / n;
            double freq = f0 + (f1 - f0) * t + Math.sin(t * Math.PI * 6) * 180;
            phase += 2 * Math.PI * freq / SAMPLE_RATE;
            double env = Math.sin(Math.PI * t);
            mix[(s + i) % mix.length] += Math.sin(phase) * env * volume;
        }
    }

    private static void birds(double[] mix, Random rng, int count) {
        for (int i = 0; i < count; i++) {
            double at = rng.nextDouble() * SECONDS;
            int notes = 2 + rng.nextInt(3);
            for (int k = 0; k < notes; k++) {
                chirp(mix, at + k * 0.16, 2600 + rng.nextInt(1400),
                        3400 + rng.nextInt(1200), 0.11, 0.16);
            }
        }
    }

    private static void frogs(double[] mix, Random rng) {
        for (int i = 0; i < 8; i++) { // coaxar grave e curto da lagoa
            chirp(mix, rng.nextDouble() * SECONDS, 320 + rng.nextInt(120), 210, 0.18, 0.10);
        }
    }

    private static void gulls(double[] mix, Random rng) {
        for (int i = 0; i < 5; i++) {
            chirp(mix, rng.nextDouble() * SECONDS, 1500, 900, 0.45, 0.12);
        }
    }

    private static void crickets(double[] mix, Random rng) {
        for (int c = 0; c < 3; c++) {
            double freq = 4200 + c * 350, phase = rng.nextDouble() * 6;
            for (int i = 0; i < mix.length; i++) {
                double t = (double) i / SAMPLE_RATE;
                double pulse = Math.max(0, Math.sin(2 * Math.PI * (13 + c * 2) * t + phase));
                double gate = (Math.sin(2 * Math.PI * 0.23 * t + c * 2.1) > -0.2) ? 1 : 0.15;
                mix[i] += Math.sin(2 * Math.PI * freq * t) * pulse * pulse * gate * 0.045;
            }
        }
    }

    private static void noiseBed(double[] mix, Random rng, double volume,
                                 double lfoHz, double lfoDepth, double smoothing) {
        double last = 0;
        for (int i = 0; i < mix.length; i++) {
            double white = rng.nextDouble() * 2 - 1;
            last += (white - last) * smoothing;
            double t = (double) i / SAMPLE_RATE;
            double lfo = 1 - lfoDepth + lfoDepth * (0.5 + 0.5 * Math.sin(2 * Math.PI * lfoHz * t));
            mix[i] += last * volume * lfo;
        }
    }

    private static void breeze(double[] mix, Random rng, double volume) {
        noiseBed(mix, rng, volume, 0.09, 0.7, 0.012);
    }

    private static void waves(double[] mix) {
        noiseBed(mix, new Random(42), 0.34, 0.11, 0.85, 0.02);
    }

    private static void rain(double[] mix, Random rng) {
        noiseBed(mix, rng, 0.20, 0.05, 0.25, 0.35);
        for (int i = 0; i < 260; i++) { // pingos
            int s = rng.nextInt(mix.length);
            for (int k = 0; k < 90; k++) {
                mix[(s + k) % mix.length] += (rng.nextDouble() * 2 - 1) * (1 - k / 90.0) * 0.05;
            }
        }
    }

    private static void drips(double[] mix, Random rng) {
        noiseBed(mix, rng, 0.025, 0.04, 0.5, 0.008);
        for (int i = 0; i < 16; i++) {
            double at = rng.nextDouble() * SECONDS;
            chirp(mix, at, 1900 + rng.nextInt(700), 700, 0.16, 0.20); // plim com eco curto
            chirp(mix, at + 0.28, 1700, 650, 0.14, 0.08);
            chirp(mix, at + 0.56, 1600, 600, 0.12, 0.035);
        }
    }

    private static void murmur(double[] mix, Random rng) {
        noiseBed(mix, rng, 0.10, 0.6, 0.55, 0.03); // vozes distantes da festa
        for (int i = 0; i < 6; i++) {
            chirp(mix, rng.nextDouble() * SECONDS, 900 + rng.nextInt(500), 620, 0.3, 0.05);
        }
    }
}
