package outfitplanner;

import java.time.DayOfWeek;
import java.util.Arrays;

public class Config {
    private String laundryDay;
    private Double latitude;
    private Double longitude;

    public boolean isValid() {
        return isDayName(laundryDay)
                && isWithin(latitude, 90)
                && isWithin(longitude, 180);
    }

    public DayOfWeek laundryDay() {
        return DayOfWeek.valueOf(laundryDay.toUpperCase());
    }

    public double latitude() {
        return latitude;
    }

    public double longitude() {
        return longitude;
    }

    private static boolean isDayName(String name) {
        return name != null && Arrays.stream(DayOfWeek.values())
                .anyMatch(day -> day.name().equalsIgnoreCase(name));
    }

    private static boolean isWithin(Double value, double limit) {
        return value != null && value >= -limit && value <= limit;
    }
}