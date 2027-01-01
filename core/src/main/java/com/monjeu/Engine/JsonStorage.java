package com.monjeu.Engine;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import com.monjeu.Model.BestTime;
import com.monjeu.Model.GameConfig;

/** Lit et ecrit les fichiers JSON du jeu. */
public class JsonStorage {

    private static final String CONFIG_FILE = "config.json";
    private static final String BEST_TIME_FILE = "best_time.json";

    private final Json json = new Json();

    public JsonStorage() {
        json.setOutputType(JsonWriter.OutputType.json);
    }

    public GameConfig loadConfig() {
        return json.fromJson(GameConfig.class, Gdx.files.internal(CONFIG_FILE));
    }

    public BestTime loadBestTime(String map) {
        FileHandle file = Gdx.files.local(BEST_TIME_FILE);
        if (file.exists()) {
            BestTime saved = json.fromJson(BestTime.class, file);
            if (saved != null && map.equals(saved.getMap())) return saved;
        }
        return new BestTime(map, 0f);
    }

    public void saveBestTime(BestTime best) {
        Gdx.files.local(BEST_TIME_FILE).writeString(json.prettyPrint(best), false);
    }
}
