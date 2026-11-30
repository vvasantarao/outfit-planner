package outfitplanner;

import static org.junit.Assert.assertEquals;

import java.time.LocalDate;
import java.util.List;
import org.junit.Test;

public class PlanFormatterTest {
    private final DailyForecast forecast =
            new DailyForecast(LocalDate.of(2026, 12, 2), 55.7, 40.4, 0);

    @Test
    public void laundryDayIsMarkedAndTemperaturesAreRounded() {
        assertEquals("Wed Dec 2 [laundry day]: 56/40°F, 0% rain: no clean clothes",
                new PlanFormatter().dayLine(forecast, true, List.of()));
    }

    @Test
    public void ordinaryDayHasNoMarker() {
        assertEquals("Wed Dec 2: 56/40°F, 0% rain: no clean clothes",
                new PlanFormatter().dayLine(forecast, false, List.of()));
    }
}