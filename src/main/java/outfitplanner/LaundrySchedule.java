package outfitplanner;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

public class LaundrySchedule {
    private final LocalDate nextWash;

    public LaundrySchedule(DayOfWeek laundryDay, LocalDate planStart) {
        nextWash = planStart.with(TemporalAdjusters.nextOrSame(laundryDay));
    }

    public LocalDate nextWash() {
        return nextWash;
    }

    public boolean isLaundryDay(LocalDate date) {
        return date.isEqual(nextWash);
    }
}