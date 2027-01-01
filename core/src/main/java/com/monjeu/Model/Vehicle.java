package com.monjeu.Model;


public abstract class Vehicle extends Entity implements Movable {

    protected float speed = 0f;
    protected float maxSpeed = 300f;
    protected float maxReverse = 120f;
    protected float acceleration = 400f;
    protected float friction = 0.98f;
    protected float grip = 1f;
    protected float turnSpeed = 90f;

    public Vehicle(float x, float y, float angle) {
        super(x, y, angle);
    }

    @Override
    public void accelerate(float amount, float delta) {
        speed += amount * acceleration * delta;
        speed = Math.max(-maxReverse, Math.min(speed, maxSpeed));
    }

    @Override
    public void turn(float amount, float delta) {

        float gripFactor = 0.4f + 0.6f * Math.abs(speed) / maxSpeed;
        angle += turnSpeed * amount * gripFactor * grip * delta;
    }

    @Override
    public void update(float delta) {
        float rad = (float) Math.toRadians(angle);
        position.x += (float) Math.cos(rad) * speed * delta;
        position.y += (float) Math.sin(rad) * speed * delta;

        speed *= (float) Math.pow(friction, delta * 60f);
    }

    @Override
    public float getSpeed() { return speed; }

    // Setters utilises par l'EntityFactory
    public void setMaxSpeed(float v)     { maxSpeed = v; }
    public void setAcceleration(float v) { acceleration = v; }
    public void setGrip(float v)         { grip = v; }
    public void setTurnSpeed(float v)    { turnSpeed = v; }
    public void setFriction(float v)     { friction = v; }

    //  Utilise par PhysicsSystem (ralentissement sur l'herbe)
    public void scaleSpeed(float factor) { speed *= factor; }
}
