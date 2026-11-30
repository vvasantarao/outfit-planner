package outfitplanner;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

public record DailyForecast(LocalDate date, double high, double low, int rainChance) {

    public String summary() {
        String day = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.US);
        return String.format("%s: %d/%d°F, %d%% rain",
                day, Math.round(high), Math.round(low), rainChance);
    }
}