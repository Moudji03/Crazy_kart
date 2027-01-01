package com.monjeu.Engine;

import com.badlogic.gdx.math.Vector2;
import com.monjeu.Model.Checkpoint;
import com.monjeu.Model.RaceState;


public class RaceSystem {


    private static final String FINISH_MARGIN_PROPERTY = "finishMargin";
    private static final float DEFAULT_FINISH_MARGIN = 40f;

    private final LevelData level;
    private final float finishMargin;


    private final Vector2 finishDir = new Vector2();
    private boolean approachingFinish = false;

    public RaceSystem(LevelData level) {
        this.level = level;
        this.finishMargin = level.map.getProperties()
            .get(FINISH_MARGIN_PROPERTY, DEFAULT_FINISH_MARGIN, Float.class);
    }

    public void update(float delta) {
        RaceState state = level.raceState;
        if (state.isFinished()) return;

        state.update(delta);

        Vector2 p = level.player.getPosition();
        for (Checkpoint c : level.checkpoints) {
            if (c.getOrder() != state.getNextCheckpointOrder()) continue;

            boolean reached = c.isFinish() ? hasCrossedFinish(c, p) : isInZone(c, p);
            if (reached) {
                approachingFinish = false;
                state.registerCheckpoint(c);
                break;
            }
        }
    }

    private boolean isInZone(Checkpoint c, Vector2 p) {
        return p.dst(c.getPosition()) <= c.getRadius();
    }

    /** Vrai quand la voiture a entierement depasse la ligne. */
    private boolean hasCrossedFinish(Checkpoint c, Vector2 p) {
        boolean inZone = isInZone(c, p);

        if (!approachingFinish) {
            if (!inZone) return false;
            memorizeDirection();
            approachingFinish = true;
        }


        float passed = (p.x - c.getPosition().x) * finishDir.x
                     + (p.y - c.getPosition().y) * finishDir.y;

        // Demi-tour avant la ligne : on annule l'approche
        if (!inZone && passed < 0) {
            approachingFinish = false;
            return false;
        }
        return passed >= finishMargin;
    }


    private void memorizeDirection() {
        double rad = Math.toRadians(level.player.getAngle());
        float sens = level.player.getSpeed() < 0 ? -1f : 1f;
        float dx = (float) Math.cos(rad) * sens;
        float dy = (float) Math.sin(rad) * sens;

        if (Math.abs(dx) >= Math.abs(dy)) finishDir.set(Math.signum(dx), 0f);
        else                              finishDir.set(0f, Math.signum(dy));
    }
}
