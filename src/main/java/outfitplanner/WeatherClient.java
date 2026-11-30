package outfitplanner;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class WeatherClient {
    private static final String FORECAST_URL =
            "https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s"
            + "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max"
            + "&temperature_unit=fahrenheit&timezone=auto&forecast_days=7";

    // Without a limit, a stalled network could leave the program waiting indefinitely.
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(TIMEOUT)
            .build();

    public String fetchForecastJson(double latitude, double longitude)
            throws IOException, InterruptedException {
        // %s keeps a decimal point in every locale, whereas %f could produce a comma.
        String url = String.format(FORECAST_URL, latitude, longitude);
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(TIMEOUT)
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // HttpClient does not throw on HTTP error codes, so they must be checked here.
        if (response.statusCode() != 200) {
            throw new IOException("Weather service returned HTTP " + response.statusCode());
        }
        return response.body();
    }
}