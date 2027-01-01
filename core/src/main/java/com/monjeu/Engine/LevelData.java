package com.monjeu.Engine;

import com.badlogic.gdx.maps.tiled.TiledMap;
import com.monjeu.Model.*;
import java.util.ArrayList;
import java.util.List;

public class LevelData {
    public TiledMap map;
    public PlayerCar player;
    public final List<AICar> enemies = new ArrayList<>();
    public final List<Checkpoint> checkpoints = new ArrayList<>();
    public final List<TrackZone> zones = new ArrayList<>();
    public RaceState raceState;
}
