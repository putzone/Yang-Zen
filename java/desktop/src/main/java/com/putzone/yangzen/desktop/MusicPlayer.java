package com.putzone.yangzen.desktop;

import com.putzone.yangzen.core.Ambience;
import com.putzone.yangzen.core.Music;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

/**
 * Música de fundo no PC: toca em loop o PCM sintetizado pelo núcleo
 * (Music.renderLoop), uma faixa por cenário, com Clip do javax.sound.
 * Volume 0 (tecla M) pausa sem perder a posição.
 */
public class MusicPlayer {
    private final boolean ambience;
    public MusicPlayer() { this(false); }
    public MusicPlayer(boolean ambience) { this.ambience = ambience; }
    private Clip clip;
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
            if (clip == null) return;
            if (volume != currentVolume) {
                setGain(volume);
                currentVolume = volume;
            }
            if (volume > 0f && !playing) {
                clip.loop(Clip.LOOP_CONTINUOUSLY);
                playing = true;
            } else if (volume <= 0f && playing) {
                clip.stop();
                playing = false;
            }
        } catch (Exception ignored) {
            // Sem placa de som: o jogo continua em silêncio.
        }
    }

    private void startTrack(int trackId) throws Exception {
        stopClip();
        short[] pcm = ambience ? Ambience.renderLoop(trackId) : Music.renderLoop(trackId);
        byte[] bytes = new byte[pcm.length * 2];
        for (int i = 0; i < pcm.length; i++) {
            bytes[i * 2] = (byte) (pcm[i] & 0xFF);
            bytes[i * 2 + 1] = (byte) ((pcm[i] >> 8) & 0xFF);
        }
        AudioFormat format = new AudioFormat(Music.SAMPLE_RATE, 16, 1, true, false);
        clip = AudioSystem.getClip();
        clip.open(format, bytes, 0, bytes.length);
        playing = false;
    }

    private void setGain(float volume) {
        if (clip == null || !clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) return;
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float db = volume <= 0f ? gain.getMinimum()
                : (float) (20.0 * Math.log10(Math.min(1f, volume)));
        gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
    }

    public synchronized void stop() {
        stopClip();
        currentId = Integer.MIN_VALUE;
        currentVolume = -1f;
    }

    private void stopClip() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }
        playing = false;
    }
}
