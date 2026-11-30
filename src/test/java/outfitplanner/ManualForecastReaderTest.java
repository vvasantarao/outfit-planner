package outfitplanner;

import static org.junit.Assert.assertEquals;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.time.LocalDate;
import java.util.List;
import org.junit.Test;

public class ManualForecastReaderTest {
    private static final LocalDate FIRST_DAY = LocalDate.of(2026, 12, 31);

    @Test
    public void readsDaysInOrderUntilEmptyLine() throws IOException {
        assertEquals(List.of(
                        new DailyForecast(FIRST_DAY, 50, 40, 80),
                        new DailyForecast(FIRST_DAY.plusDays(1), 45.5, 30, 0)),
                read("50 40 80\n  45.5   30 0 \n\n99 90 0\n"));
    }

    @Test
    public void skipsBadLinesWithoutSkippingDays() throws IOException {
        String badLines = "warm\n50 40\n40 50 0\n50 40 101\n50 40 2.5\nNaN 40 0\n";
        assertEquals(List.of(new DailyForecast(FIRST_DAY, 50, 40, 80)),
                read(badLines + "50 40 80\n"));
    }

    @Test
    public void noInputGivesNoDays() throws IOException {
        assertEquals(List.of(), read(""));
    }

    @Test
    public void stopsAfterSevenDays() throws IOException {
        assertEquals(7, read("50 40 0\n".repeat(9)).size());
    }

    private List<DailyForecast> read(String typed) throws IOException {
        PrintStream discarded = new PrintStream(OutputStream.nullOutputStream());
        return new ManualForecastReader(new BufferedReader(new StringReader(typed)), discarded)
                .read(FIRST_DAY);
    }
}