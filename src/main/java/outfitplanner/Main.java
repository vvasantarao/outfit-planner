package outfitplanner;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class Main {
    private static final Path CONFIG_FILE = Path.of("data", "config.json");
    private static final Path WARDROBE_FILE = Path.of("data", "wardrobe.json");

    private static final String WEAR_COMMAND = "wear";

    private interface FileLoader<T> {
        T load(Path file) throws IOException;
    }

    public static void main(String[] args) {
        boolean wearToday = args.length == 1 && args[0].equals(WEAR_COMMAND);
        if (args.length > 0 && !wearToday) {
            exitWithError("Unknown command. Run with no arguments to preview, or with: " + WEAR_COMMAND);
        }
        Config config = loadOrExit(CONFIG_FILE, new ConfigLoader()::load);
        WardrobeStore store = new WardrobeStore();
        List<ClothingItem> wardrobe = loadOrExit(WARDROBE_FILE, store::load);

        printWeek(config, fetchForecasts(config), store, wardrobe, wearToday);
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

    private static List<DailyForecast> fetchForecasts(Config config) {
        try {
            String json = new WeatherClient()
                    .fetchForecastJson(config.latitude(), config.longitude());
            return new ForecastParser().parse(json);
        } catch (IOException | IllegalArgumentException e) {
            exitWithError("Could not get the forecast: " + e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            exitWithError("The forecast request was interrupted.");
        }
        return null; 
    }

    private static void printWeek(Config config, List<DailyForecast> forecasts,
            WardrobeStore store, List<ClothingItem> wardrobe, boolean wearToday) {
        // The first forecast date is "today" at the configured location.
        LocalDate today = forecasts.get(0).date();
        LaundrySchedule schedule = new LaundrySchedule(config.laundryDay(), today);
        WearTracker tracker = new WearTracker(wardrobe, schedule);

        for (DailyForecast forecast : forecasts) {
            List<ClothingItem> outfit = tracker.wearOn(forecast.date());
            System.out.println(forecast.summary() + " (" + schedule.label(forecast.date()) + "): "
                    + describe(outfit));
            if (wearToday && forecast.date().isEqual(today)) {
                saveOrExit(store, wardrobe);
                System.out.println("Saved: today's outfit is now marked dirty.");
            }
        }
    }

    private static String describe(List<ClothingItem> outfit) {
        if (outfit.isEmpty()) {
            return "no clean clothes";
        }
        return outfit.stream().map(ClothingItem::name).collect(Collectors.joining(", "));
    }

    private static void saveOrExit(WardrobeStore store, List<ClothingItem> wardrobe) {
        try {
            store.save(WARDROBE_FILE, wardrobe);
        } catch (IOException e) {
            exitWithError("Could not save " + WARDROBE_FILE + ": " + e);
        }
    }

    private static void exitWithError(String message) {
        System.err.println(message);
        System.exit(1);
    }
}