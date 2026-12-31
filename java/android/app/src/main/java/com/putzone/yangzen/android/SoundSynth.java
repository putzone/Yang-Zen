package com.putzone.yangzen.android;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

import com.putzone.yangzen.core.SoundEvent;

import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Sons sintetizados no Android com AudioTrack, sem ficheiros de áudio.
 * Mesma ideia do PC: ondas sinusoidais com frequência a deslizar —
 * "Mrrp!" a subir, miado sofrido a descer a tremer.
 */
public class SoundSynth {
    private final ExecutorService pool = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "yang-zen-som");
        t.setDaemon(true);
        return t;
    });

    public void play(SoundEvent event, float volume, int fishCombo) {
        if (volume <= 0f) {
            return;
        }
        try {
            pool.execute(() -> {
            switch (event) {
                case MEOW_HAPPY -> tone(620, 980, 0.16, volume, 0);
                case MEOW_SURPRISE -> tone(700, 1250, 0.22, volume, 0);
                case MEOW_PURR -> tone(180, 150, 0.3, volume, 28);
                case MEOW_HISS -> noise(0.22, volume * 0.7f);
                case MEOW_HURT -> {
                    tone(1150, 420, 0.55, volume, 22);
                    tone(420, 300, 0.35, volume * 0.8f, 14);
                }
                case FISH -> tone(760 + Math.min(fishCombo, 12) * 45, 1180 + Math.min(fishCombo, 12) * 45, 0.12, volume, 0);
                case STOMP -> tone(300, 140, 0.14, volume, 0);
                case BOUNCE -> tone(240, 720, 0.2, volume, 0);
                case SPLASH -> noise(0.3, volume * 0.8f);
                case CHECKPOINT -> {
                    tone(880, 880, 0.12, volume, 0);
                    tone(1320, 1320, 0.18, volume, 0);
                }
                case UNLOCK -> {
                    tone(660, 660, 0.12, volume, 0);
                    tone(990, 990, 0.2, volume, 0);
                }
                case DENIED -> tone(220, 180, 0.16, volume, 0);
                case WIN -> {
                    tone(660, 660, 0.14, volume, 0);
                    tone(880, 880, 0.14, volume, 0);
                    tone(1100, 1320, 0.3, volume, 0);
                }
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
        } catch (RuntimeException ignored) {
            // Executor may be shutting down during teardown.
        }
    }

    public void release() {
        pool.shutdownNow();
    }

    private void tone(double freqStart, double freqEnd, double seconds, float volume, double vibratoHz) {
        int sampleRate = 44100;
        int samples = (int) (sampleRate * seconds);
        short[] buffer = new short[samples];
        double phase = 0;
        for (int i = 0; i < samples; i++) {
            double t = (double) i / samples;
            double freq = freqStart + (freqEnd - freqStart) * t;
            if (vibratoHz > 0) freq *= 1.0 + 0.05 * Math.sin(2 * Math.PI * vibratoHz * i / sampleRate);
            phase += 2 * Math.PI * freq / sampleRate;
            double envelope = Math.sin(Math.PI * Math.min(1.0, t * 1.15));
            buffer[i] = (short) (Math.sin(phase) * envelope * volume * 0.55 * Short.MAX_VALUE);
        }
        write(buffer, sampleRate);
    }

    private void noise(double seconds, float volume) {
        int sampleRate = 44100;
        int samples = (int) (sampleRate * seconds);
        short[] buffer = new short[samples];
        double last = 0;
        Random rng = new Random();
        for (int i = 0; i < samples; i++) {
            double t = (double) i / samples;
            double white = rng.nextDouble() * 2 - 1;
            last = last * 0.72 + white * 0.28;
            buffer[i] = (short) (last * Math.sin(Math.PI * t) * volume * 0.8 * Short.MAX_VALUE);
        }
        write(buffer, sampleRate);
    }

    private void write(short[] buffer, int sampleRate) {
        AudioTrack track = null;
        try {
            track = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build())
                    .setBufferSizeInBytes(buffer.length * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build();
            track.write(buffer, 0, buffer.length);
            track.play();
            Thread.sleep(buffer.length * 1000L / sampleRate + 60);
        } catch (Exception ignored) {
            // Sem som: o jogo continua na mesma.
        } finally {
            if (track != null) {
                try { track.stop(); } catch (Exception ignored) { }
                track.release();
            }
        }
    }
}

