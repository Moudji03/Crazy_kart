package com.monjeu;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.monjeu.Controller.MenuController;
import com.monjeu.Controller.PlayerController;
import com.monjeu.Engine.AISystem;
import com.monjeu.Engine.AudioManager;
import com.monjeu.Engine.JsonStorage;
import com.monjeu.Engine.LevelData;
import com.monjeu.Engine.MapLoader;
import com.monjeu.Engine.PhysicsSystem;
import com.monjeu.Engine.RaceSystem;
import com.monjeu.Model.BestTime;
import com.monjeu.Model.GameConfig;
import com.monjeu.Model.RaceState;
import com.monjeu.View.RaceRenderer;
import com.monjeu.View.TitleScreen;


public class MainGame extends ApplicationAdapter {

    private enum State { TITLE, COUNTDOWN, RACING, FINISHED }

    private static final float COUNT_STEP = 1f;
    private static final float GO_DISPLAY = 1f;
    private static final float RESULT_DELAY = 1.5f;


    private final MenuController menu = new MenuController();
    private JsonStorage storage;
    private GameConfig config;
    private AudioManager audio;
    private TitleScreen titleScreen;
    private BestTime bestTime;


    private PlayerController playerController;
    private LevelData level;
    private RaceRenderer renderer;
    private RaceSystem race;
    private PhysicsSystem physics;
    private AISystem ai;

    private State state;
    private float stateTime;
    private boolean playerWon;

    @Override
    public void create() {
        storage = new JsonStorage();
        config = storage.loadConfig();
        bestTime = storage.loadBestTime(config.getMap());
        audio = new AudioManager(config.getMusic(), config.getMusicVolume());
        titleScreen = new TitleScreen();
        startRace();
        state = State.TITLE;
    }

    private void startRace() {
        level = new MapLoader().load(config.getMap());
        renderer = new RaceRenderer(level);
        race = new RaceSystem(level);
        physics = new PhysicsSystem(level);
        ai = new AISystem(level);
        playerController = new PlayerController(level.player);
        state = State.COUNTDOWN;
        stateTime = 0f;
        playerWon = false;
        renderer.resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    private void restart() {
        renderer.dispose();
        level.map.dispose();
        startRace();
    }

    @Override
    public void resize(int width, int height) {
        renderer.resize(width, height);
    }

    @Override
    public void render() {
        float delta = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);
        if (menu.isMusicTogglePressed()) audio.toggle();

        if (state == State.TITLE) {
            updateTitle(delta);
            return;
        }

        stateTime += delta;
        switch (state) {
            case COUNTDOWN: updateCountdown(); break;
            case RACING:    updateRacing(delta); break;
            case FINISHED:  updateFinished(); break;
            default: break;
        }

        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        renderer.render();
    }

    // accueil

    private void updateTitle(float delta) {
        titleScreen.render(delta);
        if (menu.isQuitPressed()) Gdx.app.exit();
        else if (menu.isConfirmPressed()) state = State.COUNTDOWN;
    }



    private void updateCountdown() {
        int step = (int) (stateTime / COUNT_STEP);   // 0, 1, 2
        if (step >= 3) {
            state = State.RACING;
            stateTime = 0f;
            return;
        }
        renderer.clearOverlay();
        renderer.lightsRed = step + 1;               // 1, 2, puis 3 feux rouges
        renderer.bigText = String.valueOf(3 - step);
        renderer.hintText = "PRET ?";
    }



    private void updateRacing(float delta) {
        renderer.clearOverlay();
        if (stateTime < GO_DISPLAY) {
            renderer.lightGreen = true;
            renderer.bigText = "GO !";
        }

        physics.begin();
        playerController.update(delta);
        level.player.update(delta);
        ai.update(delta);
        physics.update(delta);
        race.update(delta);

        RaceState s = level.raceState;
        boolean playerDone = s.isFinished();
        boolean aiDone = ai.anyFinished(s.getTotalLaps());
        if (playerDone || aiDone) {
            playerWon = playerDone;
            if (playerWon) saveIfRecord(s.getChrono());
            state = State.FINISHED;
            stateTime = 0f;
        }
    }

    private void saveIfRecord(float time) {
        if (!bestTime.isBeatenBy(time)) return;
        bestTime = new BestTime(config.getMap(), time);
        storage.saveBestTime(bestTime);
    }



    private void updateFinished() {
        renderer.clearOverlay();
        renderer.dim = true;
        renderer.bigText = "FINISH !";
        if (stateTime > RESULT_DELAY) {
            renderer.resultText = playerWon ? "GAGNE !" : "PERDU !";
            renderer.win = playerWon;
            String record = bestTime.exists()
                ? String.format("   |   Record %.1f s", bestTime.getSeconds()) : "";
            renderer.hintText = String.format("Temps %.1f s", level.raceState.getChrono())
                + record + "   |   ENTREE : rejouer   |   ECHAP : quitter";
        }

        if (menu.isQuitPressed()) Gdx.app.exit();
        else if (menu.isConfirmPressed()) restart();
    }

    @Override
    public void dispose() {
        renderer.dispose();
        level.map.dispose();
        titleScreen.dispose();
        audio.dispose();
    }
}
