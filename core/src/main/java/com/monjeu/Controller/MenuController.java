package com.monjeu.Controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

public class MenuController {


    public boolean isConfirmPressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Input.Keys.SPACE);
    }

    public boolean isQuitPressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE);
    }

    public boolean isMusicTogglePressed() {
        return Gdx.input.isKeyJustPressed(Input.Keys.M);
    }
}
