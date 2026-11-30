package outfitplanner;

import java.time.LocalDate;

public record DailyForecast(LocalDate date, double high, double low, int rainChance) {

    public String weatherSummary() {
        return String.format("%d/%d°F, %d%% rain",
                Math.round(high), Math.round(low), rainChance);
    }
}