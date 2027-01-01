package com.monjeu.View;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.monjeu.Engine.LevelData;
import com.monjeu.Model.AICar;
import com.monjeu.Model.Checkpoint;
import com.monjeu.Model.RaceState;
import com.monjeu.Model.Vehicle;

public class RaceRenderer {

    private static final String PLAYER_SPRITE = "kenney_racing-pack/PNG/Cars/car_blue_1.png";
    private static final String ENEMY_SPRITE  = "kenney_racing-pack/PNG/Cars/car_red_1.png";
    private static final float SPRITE_OFFSET = -90f;   // les sprites regardent vers le haut
    private static final float VIEW_W = 1280, VIEW_H = 720;
    private static final float CAR_W = 44, CAR_H = 81;


    public int lightsRed = 0;          // 0 à 3 feux rouges allumés
    public boolean lightGreen = false; // les 3 feux verts
    public String bigText = "";
    public String resultText = "";
    public String hintText = "";
    public boolean win = false;
    public boolean dim = false;        // assombrit l'écran

    public void clearOverlay() {
        lightsRed = 0;
        lightGreen = false;
        bigText = "";
        resultText = "";
        hintText = "";
        win = false;
        dim = false;
    }

    private final LevelData level;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport = new FitViewport(VIEW_W, VIEW_H, camera);
    private final OrthographicCamera hudCamera = new OrthographicCamera();
    private final OrthogonalTiledMapRenderer mapRenderer;
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();
    private final BitmapFont bigFont = new BitmapFont();
    private final BitmapFont resultFont = new BitmapFont();
    private final GlyphLayout layout = new GlyphLayout();
    private final Texture playerTex;
    private final Texture enemyTex;
    private final float mapW, mapH;

    public RaceRenderer(LevelData level) {
        this.level = level;
        this.mapRenderer = new OrthogonalTiledMapRenderer(level.map);
        MapProperties mp = level.map.getProperties();
        this.mapW = mp.get("width", Integer.class) * mp.get("tilewidth", Integer.class);
        this.mapH = mp.get("height", Integer.class) * mp.get("tileheight", Integer.class);
        this.hudCamera.setToOrtho(false, VIEW_W, VIEW_H);
        this.font.getData().setScale(2f);
        this.bigFont.getData().setScale(7f);
        this.resultFont.getData().setScale(4.5f);
        this.playerTex = load(PLAYER_SPRITE);
        this.enemyTex = load(ENEMY_SPRITE);
    }

    private Texture load(String path) {
        if (!Gdx.files.internal(path).exists()) {
            Gdx.app.log("RaceRenderer", "Sprite introuvable : " + path);
            return null;
        }
        return new Texture(Gdx.files.internal(path));
    }

    public void resize(int width, int height) {
        viewport.update(width, height);
    }

    public void render() {
        Vector2 p = level.player.getPosition();
        float halfW = VIEW_W / 2f, halfH = VIEW_H / 2f;
        camera.position.set(
            MathUtils.clamp(p.x, halfW, Math.max(halfW, mapW - halfW)),
            MathUtils.clamp(p.y, halfH, Math.max(halfH, mapH - halfH)), 0);
        camera.update();

        viewport.apply();
        mapRenderer.setView(camera);
        mapRenderer.render();


        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (Checkpoint c : level.checkpoints) {
            if (c.isFinish()) shapes.setColor(1f, 1f, 1f, 1f);
            else shapes.setColor(1f, 0.85f, 0f, 1f);
            shapes.circle(c.getPosition().x, c.getPosition().y, 18);
        }
        if (enemyTex == null) {
            shapes.setColor(0.9f, 0.2f, 0.2f, 1f);
            for (AICar e : level.enemies) drawRect(e);
        }
        if (playerTex == null) {
            shapes.setColor(0.2f, 0.5f, 1f, 1f);
            drawRect(level.player);
        }
        shapes.end();

        // voitures
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        if (enemyTex != null) {
            for (AICar e : level.enemies) drawSprite(enemyTex, e);
        }
        if (playerTex != null) drawSprite(playerTex, level.player);
        batch.end();

        // HUD
        RaceState s = level.raceState;
        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        float y = VIEW_H - 25;
        if (s.getTotalLaps() > 1) {
            font.draw(batch, "Tour " + Math.min(s.getCurrentLap(), s.getTotalLaps())
                + " / " + s.getTotalLaps(), 30, y);
            y -= 40;
        }
        font.draw(batch, String.format("Temps %.1f s", s.getChrono()), 30, y);
        y -= 40;
        font.draw(batch, "Vitesse " + (int) Math.abs(level.player.getSpeed()), 30, y);
        batch.end();

        drawOverlay();
    }



    private void drawOverlay() {
        boolean lights = lightsRed > 0 || lightGreen;
        boolean text = !bigText.isEmpty() || !resultText.isEmpty() || !hintText.isEmpty();
        if (!dim && !lights && !text) return;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapes.setProjectionMatrix(hudCamera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        if (dim) {
            shapes.setColor(0f, 0f, 0f, 0.55f);
            shapes.rect(0, 0, VIEW_W, VIEW_H);
        }
        if (lights) {
            float cx = VIEW_W / 2f, cy = VIEW_H - 80f;
            shapes.setColor(0.07f, 0.07f, 0.07f, 1f);
            shapes.rect(cx - 150, cy - 55, 300, 110);
            for (int i = 0; i < 3; i++) {
                if (lightGreen)         shapes.setColor(0.1f, 0.9f, 0.25f, 1f);
                else if (i < lightsRed) shapes.setColor(0.95f, 0.1f, 0.1f, 1f);
                else                    shapes.setColor(0.25f, 0.25f, 0.25f, 1f);
                shapes.circle(cx - 90 + i * 90, cy, 38);
            }
        }
        shapes.end();

        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        drawCentered(bigFont, bigText, VIEW_H / 2f + 70);
        resultFont.setColor(win ? new Color(0.2f, 0.95f, 0.3f, 1f) : new Color(0.95f, 0.25f, 0.2f, 1f));
        drawCentered(resultFont, resultText, VIEW_H / 2f - 60);
        resultFont.setColor(Color.WHITE);
        drawCentered(font, hintText, VIEW_H / 2f - 170);
        batch.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void drawCentered(BitmapFont f, String text, float y) {
        if (text == null || text.isEmpty()) return;
        layout.setText(f, text);
        f.draw(batch, layout, (VIEW_W - layout.width) / 2f, y);
    }

    // ---------- voitures ----------

    private void drawSprite(Texture tex, Vehicle v) {
        batch.draw(tex,
            v.getPosition().x - CAR_W / 2, v.getPosition().y - CAR_H / 2,
            CAR_W / 2, CAR_H / 2, CAR_W, CAR_H, 1f, 1f,
            v.getAngle() + SPRITE_OFFSET,
            0, 0, tex.getWidth(), tex.getHeight(), false, false);
    }

    private void drawRect(Vehicle v) {
        float w = CAR_H, h = CAR_W;
        shapes.rect(v.getPosition().x - w / 2, v.getPosition().y - h / 2,
            w / 2, h / 2, w, h, 1f, 1f, v.getAngle());
    }

    public void dispose() {
        mapRenderer.dispose();
        shapes.dispose();
        batch.dispose();
        font.dispose();
        bigFont.dispose();
        resultFont.dispose();
        if (playerTex != null) playerTex.dispose();
        if (enemyTex != null) enemyTex.dispose();
    }
}
