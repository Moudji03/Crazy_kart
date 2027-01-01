package com.monjeu.Model;


public class GameConfig {


    private String map = "maps/circuit2.tmx";
    private String music = "race.ogg";
    private float musicVolume = 0.5f;

    public String getMap()        { return map; }
    public String getMusic()      { return music; }
    public float getMusicVolume() { return musicVolume; }
}
