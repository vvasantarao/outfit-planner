package outfitplanner;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

public class LaundrySchedule {
    private final LocalDate nextWash;

    public LaundrySchedule(DayOfWeek laundryDay, LocalDate planStart) {
        nextWash = planStart.with(TemporalAdjusters.nextOrSame(laundryDay));
    }

    public String label(LocalDate date) {
        if (date.isBefore(nextWash)) {
            return "before wash";
        }
        return date.isEqual(nextWash) ? "laundry day" : "after wash";
    }
}