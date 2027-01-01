package com.monjeu.Engine;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;

public class AudioManager {

    private final Music music;

    public AudioManager(String file, float volume) {
        music = Gdx.audio.newMusic(Gdx.files.internal(file));
        music.setLooping(true);
        music.setVolume(volume);
        music.play();
    }


    public void toggle() {
        if (music.isPlaying()) music.pause();
        else music.play();
    }

    public void dispose() {
        music.dispose();
    }
}
