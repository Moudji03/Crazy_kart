package com.monjeu.Engine;

import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Vector2;
import com.monjeu.Model.AICar;
import com.monjeu.Model.Vehicle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PhysicsSystem {

    private static final float CIRCLE_R = 24f;
    private static final float CIRCLE_OFFSET = 18f;
    private final LevelData level;
    private final TiledMapTileLayer walls;
    private final Map<Vehicle, Vector2> previous = new HashMap<>();

    public PhysicsSystem(LevelData level) {
        this.level = level;
        this.walls = (TiledMapTileLayer) level.map.getLayers().get("collision");
        if (walls == null) {
            throw new IllegalStateException("Calque 'collision' introuvable");
        }
    }

    /** A appeler AVANT de deplacer les voitures. */
    public void begin() {
        save(level.player);
        for (AICar e : level.enemies) save(e);
    }

    /** A appeler APRES les deplacements. */
    public void update(float delta) {
        List<Vehicle> all = new ArrayList<>();
        all.add(level.player);
        all.addAll(level.enemies);

        for (int i = 0; i < all.size(); i++) {
            for (int j = i + 1; j < all.size(); j++) {
                collide(all.get(i), all.get(j));
            }
        }
        for (Vehicle v : all) resolve(v);
    }



    private void collide(Vehicle a, Vehicle b) {
        Vector2[] ca = circles(a), cb = circles(b);
        float bestPen = 0f;
        Vector2 bestN = null;

        for (Vector2 p : ca) {
            for (Vector2 q : cb) {
                float d = p.dst(q);
                float pen = 2f * CIRCLE_R - d;
                if (pen > bestPen) {
                    bestPen = pen;
                    bestN = d < 0.001f ? new Vector2(1f, 0f) : new Vector2(p).sub(q).nor();
                }
            }
        }
        if (bestN == null) return;

        a.getPosition().mulAdd(bestN, bestPen / 2f);
        b.getPosition().mulAdd(bestN, -bestPen / 2f);
        a.scaleSpeed(0.95f);
        b.scaleSpeed(0.95f);
    }

    private Vector2[] circles(Vehicle v) {
        float rad = (float) Math.toRadians(v.getAngle());
        float dx = (float) Math.cos(rad) * CIRCLE_OFFSET;
        float dy = (float) Math.sin(rad) * CIRCLE_OFFSET;
        Vector2 p = v.getPosition();
        return new Vector2[]{
            new Vector2(p.x + dx, p.y + dy),
            new Vector2(p.x - dx, p.y - dy)
        };
    }

    // ---------- voiture contre murs ----------

    private void save(Vehicle v) {
        previous.computeIfAbsent(v, k -> new Vector2()).set(v.getPosition());
    }

    private void resolve(Vehicle v) {
        Vector2 old = previous.get(v);
        Vector2 p = v.getPosition();
        if (old == null || !isWall(p.x, p.y)) return;

        if (!isWall(p.x, old.y))      p.y = old.y;   // glisse en x
        else if (!isWall(old.x, p.y)) p.x = old.x;   // glisse en y
        else                          p.set(old);    // bloque
        v.scaleSpeed(0.5f);
    }

    private boolean isWall(float x, float y) {
        int tx = (int) Math.floor(x / walls.getTileWidth());
        int ty = (int) Math.floor(y / walls.getTileHeight());
        if (tx < 0 || ty < 0 || tx >= walls.getWidth() || ty >= walls.getHeight()) return true;
        return walls.getCell(tx, ty) != null;
    }
}
