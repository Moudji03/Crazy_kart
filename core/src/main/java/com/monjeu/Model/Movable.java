package com.monjeu.Model;


public interface Movable {

    void update(float delta);

    float getSpeed();


    void accelerate(float amount, float delta);

    void turn(float amount, float delta);
}
