package outfitplanner;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

public class Main {
    private static final Path WARDROBE_FILE = Path.of("data", "wardrobe.json");

    public static void main(String[] args) {
        printWardrobe();
        printForecast();
    }

    private static void printWardrobe() {
        try {
            for (ClothingItem item : new WardrobeLoader().load(WARDROBE_FILE)) {
                System.out.println(item.description());
            }
        } catch (NoSuchFileException e) {
            exitWithError("Wardrobe file not found: " + WARDROBE_FILE);
        } catch (IOException | IllegalArgumentException e) {
            exitWithError("Could not load the wardrobe: " + e.getMessage());
        }
    }

    private static void printForecast() {
        try {
            String json = new WeatherClient().fetchForecastJson();
            for (DailyForecast forecast : new ForecastParser().parse(json)) {
                System.out.println(forecast.summary());
            }
        } catch (IOException | IllegalArgumentException e) {
            exitWithError("Could not get the forecast: " + e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            exitWithError("The forecast request was interrupted.");
        }
    }

    private static void exitWithError(String message) {
        System.err.println(message);
        System.exit(1);
    }
}