package outfitplanner;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            String json = new WeatherClient().fetchForecastJson();
            for (DailyForecast forecast : new ForecastParser().parse(json)) {
                System.out.println(forecast.summary());
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Could not get the forecast: " + e);
            System.exit(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("The forecast request was interrupted.");
        }
    }
}