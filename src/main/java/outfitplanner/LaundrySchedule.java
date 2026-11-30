package outfitplanner;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

public class LaundrySchedule {
    private final LocalDate nextWash;

    public LaundrySchedule(DayOfWeek laundryDay, LocalDate planStart) {
        // "OrSame" so that a plan starting on laundry day counts today's wash, not next week's.
        nextWash = planStart.with(TemporalAdjusters.nextOrSame(laundryDay));
    }

    public boolean isLaundryDay(LocalDate date) {
        return date.isEqual(nextWash);
    }

    public String label(LocalDate date) {
        if (date.isBefore(nextWash)) {
            return "before wash";
        }
        return isLaundryDay(date) ? "laundry day" : "after wash";
    }
}