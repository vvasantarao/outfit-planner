package outfitplanner;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.SerializedName;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ForecastParser {

    // These mirror only the parts of the API response we use; Gson skips the rest.
    private static class Response {
        Daily daily;
    }

    private static class Daily {
        List<String> time;
        @SerializedName("temperature_2m_max")
        List<Double> highs;
        @SerializedName("temperature_2m_min")
        List<Double> lows;
        @SerializedName("precipitation_probability_max")
        List<Integer> rainChances;
    }

    public List<DailyForecast> parse(String json) {
        try {
            Response response = new Gson().fromJson(json, Response.class);
            if (response == null || response.daily == null) {
                throw invalidForecast("no daily data");
            }
            return toForecasts(response.daily);
        } catch (JsonParseException | DateTimeParseException e) {
            throw invalidForecast("unreadable data");
        }
    }

    // The API sends one list per field, so the same position in each list is one day.
    private List<DailyForecast> toForecasts(Daily daily) {
        if (daily.time == null || daily.time.isEmpty()) {
            throw invalidForecast("no dates");
        }
        int days = daily.time.size();
        requireComplete(daily.highs, days, "high temperatures");
        requireComplete(daily.lows, days, "low temperatures");
        requireComplete(daily.rainChances, days, "rain chances");

        List<DailyForecast> forecasts = new ArrayList<>();
        for (int day = 0; day < days; day++) {
            String date = daily.time.get(day);
            if (date == null) {
                throw invalidForecast("a date is missing");
            }
            forecasts.add(new DailyForecast(LocalDate.parse(date),
                    daily.highs.get(day), daily.lows.get(day), daily.rainChances.get(day)));
        }
        return forecasts;
    }

    // Gson leaves absent values as null, which would otherwise crash later with no explanation.
    private void requireComplete(List<?> values, int expectedSize, String name) {
        if (values == null || values.size() != expectedSize
                || values.stream().anyMatch(value -> value == null)) {
            throw invalidForecast("incomplete " + name);
        }
    }

    private IllegalArgumentException invalidForecast(String reason) {
        return new IllegalArgumentException("Invalid forecast: " + reason);
    }
}