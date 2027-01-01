package com.monjeu.Model;

import com.badlogic.gdx.math.Vector2;

public class AICar extends Vehicle {

    private Vector2[] waypoints;
    private int targetIndex = 0;

    public AICar(float x, float y, float angle, Vector2[] waypoints) {
        super(x, y, angle);
        this.waypoints = waypoints;
    }

    public void setWaypoints(Vector2[] pts) { this.waypoints = pts; }

    @Override
    public void update(float delta) {
        if (waypoints != null && waypoints.length > 0) {
            Vector2 target = waypoints[targetIndex];
            float dx = target.x - position.x;
            float dy = target.y - position.y;


            float desired = (float) Math.toDegrees(Math.atan2(dy, dx));
            float diff = ((desired - angle + 540f) % 360f) - 180f;


            turn(diff / 90f, delta);


            if (Math.abs(diff) > 30f) accelerate(-0.5f, delta);
            else                      accelerate(1f, delta);


            if (Math.hypot(dx, dy) < 60f) {
                targetIndex = (targetIndex + 1) % waypoints.length;
            }
        }
        super.update(delta);
    }
}
