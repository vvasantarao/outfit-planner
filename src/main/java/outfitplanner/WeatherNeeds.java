package outfitplanner;

public record WeatherNeeds(int warmth, boolean needsJacket, boolean needsWaterproof) {
    private static final int WARM_DAY_HIGH = 65;
    private static final int COLD_DAY_HIGH = 45;
    private static final int JACKET_BELOW_HIGH = 55;
    private static final int RAIN_LIKELY_PERCENT = 50;

    private static final int LIGHT = 1;
    private static final int MEDIUM = 2;
    private static final int HEAVY = 3;

    public static WeatherNeeds from(DailyForecast forecast) {
        long high = Math.round(forecast.high());
        return new WeatherNeeds(warmthFor(high),
                high < JACKET_BELOW_HIGH,
                forecast.rainChance() >= RAIN_LIKELY_PERCENT);
    }

    private static int warmthFor(long high) {
        if (high >= WARM_DAY_HIGH) {
            return LIGHT;
        }
        return high >= COLD_DAY_HIGH ? MEDIUM : HEAVY;
    }
}