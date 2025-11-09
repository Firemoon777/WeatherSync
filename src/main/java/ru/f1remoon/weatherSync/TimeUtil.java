package ru.f1remoon.weatherSync;

public class TimeUtil {
    public static final long SUNSET_TICK = 13702;
    public static final long SUNRISE_TICK = 22300;

    public static long midnightTick(WorldState state) {
        return TimeUtil.SUNSET_TICK + (SUNRISE_TICK - SUNSET_TICK) * (86400 - state.getSunsetOfDay()) / (86400 + state.getSunriseOfDay() - state.getSunsetOfDay());
    }
}
