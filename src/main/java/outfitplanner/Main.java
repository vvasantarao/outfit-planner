package outfitplanner;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

public class Main {
    private static final Path CONFIG_FILE = Path.of("data", "config.json");
    private static final Path WARDROBE_FILE = Path.of("data", "wardrobe.json");

    private interface FileLoader<T> {
        T load(Path file) throws IOException;
    }

    public static void main(String[] args) {
        Config config = loadOrExit(CONFIG_FILE, new ConfigLoader()::load);
        List<ClothingItem> wardrobe = loadOrExit(WARDROBE_FILE, new WardrobeLoader()::load);

        wardrobe.forEach(item -> System.out.println(item.description()));
        printForecast(config);
    }

    private static <T> T loadOrExit(Path file, FileLoader<T> loader) {
        try {
            return loader.load(file);
        } catch (NoSuchFileException e) {
            exitWithError("File not found: " + file);
        } catch (IOException | IllegalArgumentException e) {
            exitWithError("Could not load " + file + ": " + e.getMessage());
        }
        return null; 
    }

    private static void printForecast(Config config) {
        try {
            String json = new WeatherClient()
                    .fetchForecastJson(config.latitude(), config.longitude());
            List<DailyForecast> forecasts = new ForecastParser().parse(json);
            LaundrySchedule schedule =
                    new LaundrySchedule(config.laundryDay(), forecasts.get(0).date());
            for (DailyForecast forecast : forecasts) {
                System.out.println(forecast.summary() + " (" + schedule.label(forecast.date()) + ")");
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