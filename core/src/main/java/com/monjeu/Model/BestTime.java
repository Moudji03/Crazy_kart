package com.monjeu.Model;


public class BestTime {

    private String map = "";
    private float seconds = 0f;


    public BestTime() { }

    public BestTime(String map, float seconds) {
        this.map = map;
        this.seconds = seconds;
    }

    public String getMap()    { return map; }
    public float getSeconds() { return seconds; }
    public boolean exists()   { return seconds > 0f; }

    /** Vrai si ce temps bat le record  */
    public boolean isBeatenBy(float time) {
        return !exists() || time < seconds;
    }
}
