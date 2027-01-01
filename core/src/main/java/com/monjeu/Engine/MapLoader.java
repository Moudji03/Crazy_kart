package com.monjeu.Engine;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Vector2;
import com.monjeu.Model.*;
import com.badlogic.gdx.Gdx;

public class MapLoader {

    private final EntityFactory factory = new EntityFactory();

    public LevelData load(String path) {
        LevelData data = new LevelData();
        data.map = new TmxMapLoader().load(path);

        MapLayer entities = data.map.getLayers().get("entites");
        if (entities == null) {
            throw new IllegalStateException("Calque 'entites' introuvable dans " + path);
        }

        for (MapObject obj : entities.getObjects()) {
            MapProperties props = obj.getProperties();
            String type = props.get("type", "", String.class).trim();
            if (type.isEmpty()) {
                type = props.get("class", "", String.class).trim();
            }
            if (type.isEmpty()) {
                Gdx.app.log("MapLoader", "Objet sans type ignore : " + obj.getName());
                continue;
            }

            Entity e = factory.create(type, getPosition(obj), props);
            if (e == null) {
                Gdx.app.log("MapLoader", "Type inconnu '" + type + "' pour l'objet " + obj.getName());
            } else if (e instanceof PlayerCar)  data.player = (PlayerCar) e;
            else if (e instanceof AICar)        data.enemies.add((AICar) e);
            else if (e instanceof Checkpoint)   data.checkpoints.add((Checkpoint) e);
            else if (e instanceof TrackZone)    data.zones.add((TrackZone) e);
        }

        if (data.player == null) {
            throw new IllegalStateException("Aucun objet de type 'playerCar' dans " + path);
        }

        Object lapsProp = data.map.getProperties().get("totalLaps");
        int laps = lapsProp == null ? 3 : (int) Float.parseFloat(lapsProp.toString());
        data.raceState = new RaceState(laps);
        return data;
    }

    private Vector2 getPosition(MapObject obj) {
        if (obj instanceof RectangleMapObject) {
            RectangleMapObject r = (RectangleMapObject) obj;
            return new Vector2(r.getRectangle().x + r.getRectangle().width / 2f,
                r.getRectangle().y + r.getRectangle().height / 2f);
        }
        return new Vector2(
            obj.getProperties().get("x", 0f, Float.class),
            obj.getProperties().get("y", 0f, Float.class));
    }
}
