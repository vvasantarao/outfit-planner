package outfitplanner;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ManualForecastReader {
    private static final int MAX_DAYS = 7;
    private static final double LOWEST_TEMPERATURE = -150;
    private static final double HIGHEST_TEMPERATURE = 150;

    private final BufferedReader input;
    private final PrintStream output;

    public ManualForecastReader(BufferedReader input, PrintStream output) {
        this.input = input;
        this.output = output;
    }

    public List<DailyForecast> read(LocalDate firstDay) throws IOException {
        output.println("Type each day's forecast as: high low rain-chance (for example: 50 40 80)");
        output.println("Temperatures are in °F. Press Enter on an empty line to finish.");

        List<DailyForecast> forecasts = new ArrayList<>();
        while (forecasts.size() < MAX_DAYS) {
            LocalDate date = firstDay.plusDays(forecasts.size());
            output.print(date + ": ");
            output.flush();
            String line = input.readLine();
            if (line == null || line.isBlank()) {
                break;
            }
            try {
                forecasts.add(parse(date, line));
            } catch (IllegalArgumentException e) {
                output.println("Please enter three numbers: high, low (not above the high), "
                        + "and a whole rain chance from 0 to 100.");
            }
        }
        return forecasts;
    }

    private DailyForecast parse(LocalDate date, String line) {
        String[] parts = line.trim().split("\\s+");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Expected three values");
        }
        double high = Double.parseDouble(parts[0]);
        double low = Double.parseDouble(parts[1]);
        int rainChance = Integer.parseInt(parts[2]);
        if (!isTemperature(high) || !isTemperature(low) || low > high
                || rainChance < 0 || rainChance > 100) {
            throw new IllegalArgumentException("Value out of range");
        }
        return new DailyForecast(date, high, low, rainChance);
    }

    private boolean isTemperature(double value) {
        return value >= LOWEST_TEMPERATURE && value <= HIGHEST_TEMPERATURE;
    }
}