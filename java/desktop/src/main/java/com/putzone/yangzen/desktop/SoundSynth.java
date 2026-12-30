package com.putzone.yangzen.desktop;

import com.putzone.yangzen.core.SoundEvent;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Sons sintetizados no PC, sem ficheiros de áudio.
 *
 * Cada som é uma onda sinusoidal cuja frequência desliza (glissando):
 * o "Mrrp!" sobe depressa, o miado sofrido desce a tremer. É a mesma
 * ideia da versão web, agora em Java com javax.sound.
 */
public class SoundSynth {
    private final ExecutorService pool = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "yang-zen-som");
        t.setDaemon(true);
        return t;
    });

    public void play(SoundEvent event, float volume, int fishCombo) {
        if (volume <= 0f) return;
        pool.execute(() -> {
            switch (event) {
                case MEOW_HAPPY -> tone(620, 980, 0.16, volume, 0);
                case MEOW_SURPRISE -> tone(700, 1250, 0.22, volume, 0);
                case MEOW_PURR -> { tone(180, 150, 0.3, volume, 28); }
                case MEOW_HISS -> noise(0.22, volume * 0.7f);
                case MEOW_HURT -> { tone(1150, 420, 0.55, volume, 22); tone(420, 300, 0.35, volume * 0.8f, 14); }
                case FISH -> tone(760 + Math.min(fishCombo, 12) * 45, 1180 + Math.min(fishCombo, 12) * 45, 0.12, volume, 0);
                case STOMP -> tone(300, 140, 0.14, volume, 0);
                case BOUNCE -> tone(240, 720, 0.2, volume, 0);
                case SPLASH -> noise(0.3, volume * 0.8f);
                case CHECKPOINT -> { tone(880, 880, 0.12, volume, 0); tone(1320, 1320, 0.18, volume, 0); }
                case UNLOCK -> { tone(660, 660, 0.12, volume, 0); tone(990, 990, 0.2, volume, 0); }
                case DENIED -> tone(220, 180, 0.16, volume, 0);
                case WIN -> { tone(660, 660, 0.14, volume, 0); tone(880, 880, 0.14, volume, 0); tone(1100, 1320, 0.3, volume, 0); }
                case GAME_OVER -> tone(520, 240, 0.7, volume, 8);
                case SELECT -> tone(540, 640, 0.06, volume * 0.6f, 0);
                case STEP -> noise(0.05, volume * 0.18f);
                case LAND -> noise(0.12, volume * 0.45f);
                case SKID -> noise(0.16, volume * 0.3f);
                case BARK -> { tone(320, 180, 0.09, volume * 0.8f, 30); tone(340, 190, 0.09, volume * 0.7f, 30); }
                case JUMP -> tone(420, 760, 0.12, volume * 0.35f, 0);
                case PHOTO_SHUTTER -> { noise(0.05, volume * 0.8f); tone(1500, 900, 0.07, volume * 0.5f, 0); }
            }
        });
    }

    /** Tom sinusoidal de freqStart para freqEnd, com tremor opcional (vibrato em Hz). */
    private void tone(double freqStart, double freqEnd, double seconds, float volume, double vibratoHz) {
        int sampleRate = 44100;
        int samples = (int) (sampleRate * seconds);
        byte[] buffer = new byte[samples * 2];
        double phase = 0;
        for (int i = 0; i < samples; i++) {
            double t = (double) i / samples;
            double freq = freqStart + (freqEnd - freqStart) * t;
            if (vibratoHz > 0) freq *= 1.0 + 0.05 * Math.sin(2 * Math.PI * vibratoHz * i / sampleRate);
            phase += 2 * Math.PI * freq / sampleRate;
            double envelope = Math.sin(Math.PI * Math.min(1.0, t * 1.15));
            short value = (short) (Math.sin(phase) * envelope * volume * 0.55 * Short.MAX_VALUE);
            buffer[i * 2] = (byte) (value & 0xFF);
            buffer[i * 2 + 1] = (byte) ((value >> 8) & 0xFF);
        }
        write(buffer, sampleRate);
    }

    /** Ruído filtrado simples, para o bufar e o salpico. */
    private void noise(double seconds, float volume) {
        int sampleRate = 44100;
        int samples = (int) (sampleRate * seconds);
        byte[] buffer = new byte[samples * 2];
        double last = 0;
        java.util.Random rng = new java.util.Random();
        for (int i = 0; i < samples; i++) {
            double t = (double) i / samples;
            double white = rng.nextDouble() * 2 - 1;
            last = last * 0.72 + white * 0.28; // suaviza o ruído
            double envelope = Math.sin(Math.PI * t);
            short value = (short) (last * envelope * volume * 0.8 * Short.MAX_VALUE);
            buffer[i * 2] = (byte) (value & 0xFF);
            buffer[i * 2 + 1] = (byte) ((value >> 8) & 0xFF);
        }
        write(buffer, sampleRate);
    }

    private void write(byte[] buffer, int sampleRate) {
        try {
            AudioFormat format = new AudioFormat(sampleRate, 16, 1, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                line.open(format);
                line.start();
                line.write(buffer, 0, buffer.length);
                line.drain();
            }
        } catch (Exception ignored) {
            // Sem placa de som: o jogo continua em silêncio.
        }
    }
}
