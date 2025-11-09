package ru.f1remoon.weatherSync;

import org.bukkit.Location;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class WorldState {
    private static WorldState INSTANCE;

    private WorldState() {
    }

    public static WorldState getInstance() {
        if(INSTANCE == null) {
            INSTANCE = new WorldState();
        }

        return INSTANCE;
    }

    private boolean enabled;
    private String world;
    private long sunriseOfDay;
    private long sunsetOfDay;
    private Long debugTime;
    private WeatherEnum weather;
    private WeatherEnum previousWeather;
    private boolean weatherEnabled;
    private boolean weatherBiome;
    private Location start;
    private Location end;


    public long getSecondsOfDay() {
        if(debugTime != null) {
            return debugTime;
        }
        return LocalDateTime.now().toLocalTime().toSecondOfDay();
    }

    public long getSunriseOfDay() {
        return sunriseOfDay;
    }

    public long getSunsetOfDay() {
        return sunsetOfDay;
    }

    public void setSunrise(String data) {
        LocalTime localTime = LocalTime.parse(data, DateTimeFormatter.ofPattern("h:mm a"));
        sunriseOfDay = localTime.getHour() * 60 * 60 + localTime.getMinute() * 60;
    }

    public void setSunset(String data) {
        LocalTime localTime = LocalTime.parse(data, DateTimeFormatter.ofPattern("h:mm a"));
        sunsetOfDay = localTime.getHour() * 60 * 60 + localTime.getMinute() * 60;
    }

    public Long getDebugTime() {
        return debugTime;
    }

    public void setDebugTime(Long debugTime) {
        this.debugTime = debugTime;
    }

    public void setDebugTime(String debugTime) {
        if(debugTime.equals("@NONE")) {
            this.debugTime = null;
        } else {
            LocalTime localTime = LocalTime.parse(debugTime, DateTimeFormatter.ofPattern("h:mm a"));
            this.debugTime = localTime.getHour() * 60 * 60 + localTime.getMinute() * 60L;;

        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getWorld() {
        return world;
    }

    public void setWorld(String world) {
        this.world = world;
    }

    public WeatherEnum getWeather() {
        return weather;
    }

    public void setWeather(WeatherEnum weather) {
        this.previousWeather = this.weather;
        this.weather = weather;
    }

    public void setWeather(String weather) {
        this.previousWeather = this.weather;
        this.weather = WeatherEnum.valueOf(weather);
    }

    public WeatherEnum getPreviousWeather() {
        return previousWeather;
    }

    public boolean isWeatherEnabled() {
        return weatherEnabled;
    }

    public void setWeatherEnabled(boolean weatherEnabled) {
        this.weatherEnabled = weatherEnabled;
    }

    public boolean isWeatherBiome() {
        return weatherBiome && start != null && end != null;
    }

    public void setWeatherBiome(boolean weatherBiome) {
        this.weatherBiome = weatherBiome;
    }

    public Location getStart() {
        return start;
    }

    public void setStart(Location start) {
        this.start = start;
    }

    public Location getEnd() {
        return end;
    }

    public void setEnd(Location end) {
        this.end = end;
    }
}
