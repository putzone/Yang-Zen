package com.putzone.yangzen.android;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

import com.putzone.yangzen.core.Music;
import com.putzone.yangzen.core.Ambience;

/**
 * Música de fundo no Android: toca em loop o PCM sintetizado pelo
 * núcleo (Music.renderLoop), uma faixa por cenário.
 *
 * A plataforma só diz qual a faixa e o volume desejados (update);
 * trocar de faixa rende o loop novo e substitui o AudioTrack.
 * Volume 0 (mute) pausa a reprodução sem perder a posição.
 */
public class MusicPlayer {
    private final boolean ambience;
    public MusicPlayer() { this(false); }
    public MusicPlayer(boolean ambience) { this.ambience = ambience; }
    private AudioTrack track;
    private int currentId = Integer.MIN_VALUE;
    private float currentVolume = -1f;
    private boolean playing = false;

    public synchronized void update(int trackId, float volume) {
        try {
            if (trackId != currentId) {
                startTrack(trackId);
                currentId = trackId;
                currentVolume = -1f;
            }
            if (track == null) return;
            if (volume != currentVolume) {
                track.setVolume(Math.max(0f, Math.min(1f, volume)));
                currentVolume = volume;
            }
            if (volume > 0f && !playing) {
                track.play();
                playing = true;
            } else if (volume <= 0f && playing) {
                track.pause();
                playing = false;
            }
        } catch (Exception ignored) {
            // Sem música: o jogo continua na mesma.
        }
    }

    private void startTrack(int trackId) {
        stopTrack();
        short[] pcm = ambience ? Ambience.renderLoop(trackId) : Music.renderLoop(trackId);
        track = new AudioTrack.Builder()
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build())
                .setAudioFormat(new AudioFormat.Builder()
                        .setSampleRate(Music.SAMPLE_RATE)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build())
                .setBufferSizeInBytes(pcm.length * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build();
        track.write(pcm, 0, pcm.length);
        track.setLoopPoints(0, pcm.length, -1); // repetir para sempre
        playing = false;
    }

    public synchronized void pause() {
        if (track != null && playing) {
            try { track.pause(); } catch (Exception ignored) { }
            playing = false;
        }
    }

    public synchronized void resume() {
        if (track != null && !playing && currentVolume > 0f) {
            try { track.play(); } catch (Exception ignored) { }
            playing = true;
        }
    }

    public synchronized void stop() {
        stopTrack();
        currentId = Integer.MIN_VALUE;
        currentVolume = -1f;
    }

    private void stopTrack() {
        if (track != null) {
            try { track.pause(); track.flush(); } catch (Exception ignored) { }
            track.release();
            track = null;
        }
        playing = false;
    }
}

