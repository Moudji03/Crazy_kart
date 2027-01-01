package com.monjeu.Engine;

import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Vector2;
import com.monjeu.Model.AICar;
import com.monjeu.Model.Checkpoint;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;

public class AISystem {


    private static class Ctl {
        int target = 0;
        int laps = 0;
        float age = 0f, stuck = 0f, reverse = 0f, lastSteer = 0f;
    }

    private static final int[] DX = {1, -1, 0, 0};
    private static final int[] DY = {0, 0, 1, -1};

    private final LevelData level;
    private final TiledMapTileLayer walls;
    private final int cols, rows;
    private final float tw, th;
    private final List<Checkpoint> route = new ArrayList<>();
    private final Map<AICar, Ctl> ctls = new HashMap<>();

    public AISystem(LevelData level) {
        this.level = level;
        this.walls = (TiledMapTileLayer) level.map.getLayers().get("collision");
        if (walls == null) throw new IllegalStateException("Calque 'collision' introuvable");
        this.cols = walls.getWidth();
        this.rows = walls.getHeight();
        this.tw = walls.getTileWidth();
        this.th = walls.getTileHeight();
        route.addAll(level.checkpoints);
        route.sort(Comparator.comparingInt(Checkpoint::getOrder));
    }



    public int getLaps(AICar e) {
        Ctl c = ctls.get(e);
        return c == null ? 0 : c.laps;
    }


    public boolean anyFinished(int totalLaps) {
        for (AICar e : level.enemies) {
            if (getLaps(e) >= totalLaps) return true;
        }
        return false;
    }

    // ---------- pilotage ----------

    public void update(float delta) {
        if (route.isEmpty()) return;
        for (AICar e : level.enemies) drive(e, delta);
    }

    private void drive(AICar e, float delta) {
        Ctl c = ctls.computeIfAbsent(e, k -> new Ctl());
        c.age += delta;
        Vector2 pos = e.getPosition();

        if (c.reverse > 0f) {
            c.reverse -= delta;
            e.accelerate(-1f, delta);
            e.turn(-c.lastSteer, delta);
            e.update(delta);
            return;
        }

        Checkpoint t = route.get(c.target);
        if (pos.dst(t.getPosition()) <= t.getRadius()) {
            c.target++;
            if (c.target >= route.size()) {
                c.target = 0;
                c.laps++;
            }
            t = route.get(c.target);
        }

        Vector2 aim = aimPoint(pos, t.getPosition());
        float desired = (float) Math.toDegrees(Math.atan2(aim.y - pos.y, aim.x - pos.x));
        float diff = ((desired - e.getAngle()) % 360f + 540f) % 360f - 180f;

        float steer = Math.max(-1f, Math.min(1f, diff / 25f));
        c.lastSteer = steer;
        e.turn(steer, delta);


        float gas = Math.abs(diff) > 50f ? (e.getSpeed() > 90f ? -0.4f : 0.3f) : 0.9f;
        e.accelerate(gas, delta);
        e.update(delta);

        // detection de blocage
        if (c.age > 2f && Math.abs(e.getSpeed()) < 25f) c.stuck += delta;
        else c.stuck = 0f;
        if (c.stuck > 1f) {
            c.stuck = 0f;
            c.reverse = 0.8f;
        }
    }


    private Vector2 aimPoint(Vector2 pos, Vector2 target) {
        int[][] dist = distances((int) (target.x / tw), (int) (target.y / th));
        int cx = (int) (pos.x / tw), cy = (int) (pos.y / th);
        if (!inside(cx, cy) || dist[cx][cy] < 0) return target;   // repli : ligne droite

        int[] n1 = nextCell(dist, cx, cy);
        if (n1 == null) return target;                            // deja sur la case cible
        int[] n2 = nextCell(dist, n1[0], n1[1]);
        boolean straight = n2 != null
            && n2[0] - n1[0] == n1[0] - cx
            && n2[1] - n1[1] == n1[1] - cy;
        int[] a = straight ? n2 : n1;
        return new Vector2((a[0] + 0.5f) * tw, (a[1] + 0.5f) * th);
    }


    private int[][] distances(int sx, int sy) {
        int[][] d = new int[cols][rows];
        for (int[] col : d) Arrays.fill(col, -1);
        if (!free(sx, sy)) return d;

        ArrayDeque<int[]> queue = new ArrayDeque<>();
        d[sx][sy] = 0;
        queue.add(new int[]{sx, sy});
        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            for (int k = 0; k < 4; k++) {
                int nx = cur[0] + DX[k], ny = cur[1] + DY[k];
                if (free(nx, ny) && d[nx][ny] < 0) {
                    d[nx][ny] = d[cur[0]][cur[1]] + 1;
                    queue.add(new int[]{nx, ny});
                }
            }
        }
        return d;
    }

    private int[] nextCell(int[][] d, int x, int y) {
        int best = d[x][y];
        int[] res = null;
        for (int k = 0; k < 4; k++) {
            int nx = x + DX[k], ny = y + DY[k];
            if (inside(nx, ny) && d[nx][ny] >= 0 && d[nx][ny] < best) {
                best = d[nx][ny];
                res = new int[]{nx, ny};
            }
        }
        return res;
    }

    private boolean inside(int x, int y) {
        return x >= 0 && y >= 0 && x < cols && y < rows;
    }

    private boolean free(int x, int y) {
        return inside(x, y) && walls.getCell(x, y) == null;
    }
}
