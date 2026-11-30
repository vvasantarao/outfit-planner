package outfitplanner;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class PlanFormatter {
    private static final DateTimeFormatter DAY_FORMAT =
            DateTimeFormatter.ofPattern("EEE MMM d", Locale.US);

    public String header(LocalDate nextWash) {
        return "Weekly outfit plan (next laundry day: " + DAY_FORMAT.format(nextWash) + ")";
    }

    public String dayLine(DailyForecast forecast, boolean laundryDay, List<ClothingItem> outfit) {
        String marker = laundryDay ? " [laundry day]" : "";
        return DAY_FORMAT.format(forecast.date()) + marker + ": "
                + forecast.weatherSummary() + ": " + describe(outfit);
    }

    public String warningLine(String warning) {
        return "  ! " + warning;
    }

    private String describe(List<ClothingItem> outfit) {
        if (outfit.isEmpty()) {
            return "no clean clothes";
        }
        return outfit.stream().map(ClothingItem::name).collect(Collectors.joining(", "));
    }
}