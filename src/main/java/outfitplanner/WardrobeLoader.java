package outfitplanner;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class WardrobeLoader {

    public List<ClothingItem> load(Path file) throws IOException {
        String json = Files.readString(file);
        try {
            ClothingItem[] items = new Gson().fromJson(json, ClothingItem[].class);
            if (items == null || items.length == 0) {
                throw new IllegalArgumentException("Wardrobe is empty: " + file);
            }
            requireValid(items);
            return List.of(items);
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("Wardrobe is not valid JSON: " + file);
        }
    }

    private void requireValid(ClothingItem[] items) {
        for (int index = 0; index < items.length; index++) {
            if (items[index] == null || !items[index].isValid()) {
                throw new IllegalArgumentException(
                        "Wardrobe item " + (index + 1) + " has a missing or invalid field");
            }
        }
    }
}