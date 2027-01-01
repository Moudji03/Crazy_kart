package com.monjeu.Model;

public class TrackZone extends Entity {

    public enum Type { BOOST, SLICK, HAZARD }

    private final Type type;
    private final float factor;   // multiplicateur appliqué au véhicule

    public TrackZone(float x, float y, Type type, float factor) {
        super(x, y, 0f);
        this.type = type;
        this.factor = factor;
    }

    public Type getType()    { return type; }
    public float getFactor() { return factor; }

    @Override
    public void update(float delta) { /* statique */ }
}
