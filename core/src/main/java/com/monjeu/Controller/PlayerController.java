package com.monjeu.Controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.monjeu.Model.Vehicle;

public class PlayerController {

    private final Vehicle vehicle;

    public PlayerController(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public void update(float delta) {
        float gas = axis(Input.Keys.UP, Input.Keys.W, Input.Keys.DOWN, Input.Keys.S);
        float steer = axis(Input.Keys.LEFT, Input.Keys.A, Input.Keys.RIGHT, Input.Keys.D);
        vehicle.accelerate(gas, delta);
        vehicle.turn(steer, delta);
    }

    /** Renvoie 1, -1 ou 0 selon les touches enfoncees  */
    private float axis(int plus1, int plus2, int minus1, int minus2) {
        float value = 0f;
        if (Gdx.input.isKeyPressed(plus1) || Gdx.input.isKeyPressed(plus2)) value += 1f;
        if (Gdx.input.isKeyPressed(minus1) || Gdx.input.isKeyPressed(minus2)) value -= 1f;
        return value;
    }
}
