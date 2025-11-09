package ru.f1remoon.weatherSync;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class WeatherProvider {
    public static String API_KEY;
    public static String CITY;

    public final static String BASE_URL = "https://api.weatherapi.com/v1/";
    public final static String ASTRONOMY_JSON = "astronomy.json";
    public final static String CURRENT_JSON = "current.json";

    private static String sunset;
    private static String sunrise;

    private static WeatherEnum weather;

    private static final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    public static boolean requestAstronomy() {
        if(API_KEY == null || API_KEY.length() < 5) {
            return false;
        }

        String uriString = String.format("%s%s?key=%s&q=%s", BASE_URL, ASTRONOMY_JSON, API_KEY, CITY);
        URI uri = URI.create(uriString);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .header("Content-Type", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println(response.statusCode());
            System.out.println(response.body());
            JsonParser parser = new JsonParser();
            JsonObject root = (JsonObject)parser.parse(response.body());
            JsonObject astronomy = root.getAsJsonObject("astronomy");
            JsonObject astro = astronomy.getAsJsonObject("astro");
            sunset = astro.get("sunset").getAsString();
            sunrise = astro.get("sunrise").getAsString();
            return true;
        } catch (IOException | InterruptedException ignored) {

        }
        return false;
    }

    public static boolean requestWeather() {
        if(API_KEY == null || API_KEY.length() < 5) {
            return false;
        }
        String uriString = String.format("%s%s?key=%s&q=%s", BASE_URL, CURRENT_JSON, API_KEY, CITY);
        URI uri = URI.create(uriString);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .header("Content-Type", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println(response.statusCode());
            System.out.println(response.body());
            JsonParser parser = new JsonParser();
            JsonObject root = (JsonObject)parser.parse(response.body());
            JsonObject current = root.getAsJsonObject("current");
            JsonObject condition = current.getAsJsonObject("condition");
            Integer code = condition.get("code").getAsInt();

            switch (code) {
                case 1000: // Sunny
                case 1003: // Partly Cloud
                case 1006: // Cloudy
                    weather = WeatherEnum.SUN;
                    break;
                case 1183: // Light rain
                case 1186: // Moderate rain at times
                case 1189: // Moderate rain
                case 1192: // Heavy rain at times
                case 1195: // Heavy rain
                    weather = WeatherEnum.RAIN;
                    break;
                case 1114: // Blowing snow
                case 1204: // Light sleet
                case 1207: // Moderate or heavy sleet
                case 1210: // Patchy light snow
                case 1213: // Light snow
                case 1216: // Patchy moderate snow
                case 1219: // Moderate snow
                case 1222: // Patchy heavy snow
                case 1225: // Heavy snow
                    weather = WeatherEnum.SNOW;
                    break;
                case 1009: // Overcast
                case 1030: // Mist
                case 1135: // Fog
                case 1147: // Freezing fog
                    weather = WeatherEnum.OVERCAST;
                    break;
                default:
                    weather = WeatherEnum.SUN;
                    break;
            }

            return true;
        } catch (IOException | InterruptedException ignored) {

        }
        return false;
    }

    public static String getSunset() {
        return sunset;
    }

    public static String getSunrise() {
        return sunrise;
    }

    public static WeatherEnum getWeather() {
        return weather;
    }
}
