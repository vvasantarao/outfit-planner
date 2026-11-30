package outfitplanner;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigLoader {

    public Config load(Path file) throws IOException {
        String json = Files.readString(file);
        try {
            Config config = new Gson().fromJson(json, Config.class);
            if (config == null || !config.isValid()) {
                throw new IllegalArgumentException(
                        "Config needs a laundryDay, latitude and longitude with valid values: " + file);
            }
            return config;
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("Config is not valid JSON: " + file);
        }
    }
}