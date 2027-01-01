package com.monjeu.Model;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;


public abstract class Entity {

    protected Vector2 position = new Vector2();
    protected float angle = 0f;          // en degres
    protected Texture texture;

    public Entity(float x, float y, float angle) {
        this.position.set(x, y);
        this.angle = angle;
    }

    public Vector2 getPosition() { return position; }
    public float getAngle()      { return angle; }
    public Texture getTexture()  { return texture; }

    public void setTexture(Texture t) { this.texture = t; }

    public void onSpawn() { }

    public abstract void update(float delta);
}
