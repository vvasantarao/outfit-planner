package outfitplanner;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class WardrobeStore {
    // Without disableHtmlEscaping, an apostrophe in a name would be saved as an unreadable code.
    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    public List<ClothingItem> load(Path file) throws IOException {
        String json = Files.readString(file);
        try {
            ClothingItem[] items = gson.fromJson(json, ClothingItem[].class);
            if (items == null || items.length == 0) {
                throw new IllegalArgumentException("Wardrobe is empty: " + file);
            }
            requireValid(items);
            return List.of(items);
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("Wardrobe is not valid JSON: " + file);
        }
    }

    public void save(Path file, List<ClothingItem> wardrobe) throws IOException {
        // Writing a copy first means a failed write cannot leave the real wardrobe half-written.
        Path temporaryFile = file.resolveSibling(file.getFileName() + ".tmp");
        Files.writeString(temporaryFile, gson.toJson(wardrobe) + System.lineSeparator());
        Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING);
    }

    // Reporting the position helps find the mistake in a hand-edited file.
    private void requireValid(ClothingItem[] items) {
        for (int index = 0; index < items.length; index++) {
            if (items[index] == null || !items[index].isValid()) {
                throw new IllegalArgumentException(
                        "Wardrobe item " + (index + 1) + " has a missing or invalid field");
            }
        }
    }
}