package outfitplanner;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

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
            System.err.println("Could not get the forecast: " + e);
            return typedForecasts();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            exitWithError("The forecast request was interrupted.");
        }
        return null; 
    }

    private static List<DailyForecast> typedForecasts() {
        ManualForecastReader reader = new ManualForecastReader(
                new BufferedReader(new InputStreamReader(System.in)), System.out);
        try {
            List<DailyForecast> forecasts = reader.read(LocalDate.now());
            if (!forecasts.isEmpty()) {
                return forecasts;
            }
            exitWithError("No forecast entered, so no plan was made.");
        } catch (IOException e) {
            exitWithError("Could not read the typed forecast: " + e);
        }
        return null; // Never reached, for the same reason as in loadOrExit.
    }

    private static void printWeek(Config config, List<DailyForecast> forecasts,
            WardrobeStore store, List<ClothingItem> wardrobe, boolean wearToday) {
        LocalDate today = forecasts.get(0).date();
        LaundrySchedule schedule = new LaundrySchedule(config.laundryDay(), today);
        WearTracker tracker = new WearTracker(wardrobe, schedule);
        PlanFormatter formatter = new PlanFormatter();

        System.out.println(formatter.header(schedule.nextWash()));
        for (DailyForecast forecast : forecasts) {
            DayPlan plan = tracker.wearOn(forecast);
            System.out.println(formatter.dayLine(
                    forecast, schedule.isLaundryDay(forecast.date()), plan.outfit()));
            plan.warnings().forEach(
                    warning -> System.out.println(formatter.warningLine(warning)));
            if (wearToday && forecast.date().isEqual(today)) {
                saveOrExit(store, wardrobe);
            }
        }
        if (wearToday) {
            System.out.println("Saved: recorded that you are wearing today's outfit.");
        }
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