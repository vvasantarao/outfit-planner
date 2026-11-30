package outfitplanner;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println(new WeatherClient().fetchForecastJson());
        } catch (IOException e) {
            System.err.println("Could not fetch the forecast: " + e);
            System.exit(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("The forecast request was interrupted.");
        }
    }
}