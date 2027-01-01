package com.monjeu.View;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;


public class TitleScreen {

    private static final float WIDTH = 1280f;
    private static final float HEIGHT = 720f;
    private static final String HELP = "ENTREE : jouer   |   M : musique   |   ECHAP : quitter";

    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();
    private final Texture image = new Texture(Gdx.files.internal("title.png"));

    private float time = 0f;

    public TitleScreen() {
        image.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        font.getData().setScale(2.4f);
        batch.getProjectionMatrix().setToOrtho2D(0, 0, WIDTH, HEIGHT);
    }

    public void render(float delta) {
        time += delta;
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.begin();
        batch.draw(image, 0, 0, WIDTH, HEIGHT);
        if (time % 1f < 0.65f) drawHelp();   // texte clignotant
        batch.end();
    }

    private void drawHelp() {
        font.setColor(0f, 0f, 0f, 1f);       // ombre
        font.draw(batch, HELP, 3, 49, WIDTH, Align.center, false);
        font.setColor(1f, 1f, 1f, 1f);
        font.draw(batch, HELP, 0, 52, WIDTH, Align.center, false);
    }

    public void dispose() {
        batch.dispose();
        font.dispose();
        image.dispose();
    }
}
