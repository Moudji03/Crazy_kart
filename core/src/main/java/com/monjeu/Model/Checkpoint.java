package com.monjeu.Model;

public class Checkpoint extends Entity {

    private final int order;
    private final boolean finish;
    private final float radius;

    public Checkpoint(float x, float y, int order, boolean finish, float radius) {
        super(x, y, 0f);
        this.order = order;
        this.finish = finish;
        this.radius = radius;
    }

    public int getOrder()     { return order; }
    public boolean isFinish() { return finish; }
    public float getRadius()  { return radius; }

    @Override
    public void update(float delta) { /* statique */ }
}
