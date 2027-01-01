package com.monjeu.Engine;

import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.math.Vector2;
import com.monjeu.Model.*;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

public class EntityFactory {

    private final Map<String, BiFunction<Vector2, MapProperties, Entity>> builders = new HashMap<>();

    public EntityFactory() {
        register("playerCar",  (pos, p) -> buildVehicle(new PlayerCar(pos.x, pos.y, getFloat(p, "angle", 0f)), p));
        register("enemyCar",   (pos, p) -> buildVehicle(new AICar(pos.x, pos.y, getFloat(p, "angle", 0f), null), p));
        register("checkpoint", (pos, p) -> new Checkpoint(pos.x, pos.y,
            getInt(p, "order", 1),
            getBool(p, "isFinish", false),
            getFloat(p, "radius", 150f)));
        register("zone",       (pos, p) -> new TrackZone(pos.x, pos.y, TrackZone.Type.HAZARD,
            getFloat(p, "factor", 1f)));
    }

    public void register(String type, BiFunction<Vector2, MapProperties, Entity> builder) {
        builders.put(type, builder);
    }

    public Entity create(String type, Vector2 pos, MapProperties props) {
        BiFunction<Vector2, MapProperties, Entity> b = builders.get(type);
        if (b == null) return null;          // type inconnu : objet ignore
        Entity e = b.apply(pos, props);
        e.onSpawn();
        return e;
    }

    // --- helpers ---

    private static Vehicle buildVehicle(Vehicle v, MapProperties p) {
        v.setMaxSpeed(getFloat(p, "maxSpeed", 300f));
        v.setAcceleration(getFloat(p, "acceleration", 400f));
        v.setGrip(getFloat(p, "grip", 1f));
        v.setTurnSpeed(getFloat(p, "turnSpeed", 150f));
        return v;
    }

    private static float getFloat(MapProperties p, String key, float def) {
        Object o = p.get(key);
        return o == null ? def : Float.parseFloat(o.toString().replace(',', '.'));
    }

    private static int getInt(MapProperties p, String key, int def) {
        Object o = p.get(key);
        return o == null ? def : (int) Float.parseFloat(o.toString().replace(',', '.'));
    }

    private static boolean getBool(MapProperties p, String key, boolean def) {
        Object o = p.get(key);
        return o == null ? def : Boolean.parseBoolean(o.toString());
    }
}
