package ru.f1remoon.weatherSync;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;

import java.sql.Time;
import java.util.List;

import static java.lang.Math.max;
import static java.lang.Math.min;

public final class WeatherSync extends JavaPlugin {

    private BukkitTask sun;

    private Location locationFromConfig(String world, List<Integer> coords) {
        if(coords == null) {
            return null;
        }
        if(coords.size() != 3) {
            return null;
        }

        World w = Bukkit.getWorld(world);
        if(w == null) {
            return null;
        }

        return new Location(w, coords.get(0), coords.get(1), coords.get(2));
    }

    @Override
    public void onEnable() {
        // Создаем файл конфигурации, если его нет
        saveDefaultConfig();

        WeatherProvider.API_KEY = getConfig().getString("api-key");
        WeatherProvider.CITY = getConfig().getString("city");

        // Настраиваем состояние мира
        WorldState s = WorldState.getInstance();
        s.setWorld(getConfig().getString("world", "world"));
        s.setEnabled(getConfig().getBoolean("enabled", true));
        s.setWeather(WeatherEnum.SUN);
        s.setWeatherEnabled(getConfig().getBoolean("weather-enabled", false));
        s.setWeatherBiome(getConfig().getBoolean("weather-biome-enabled", false));

        s.setStart(locationFromConfig(s.getWorld(), getConfig().getIntegerList("weather-biome-location-1")));
        s.setEnd(locationFromConfig(s.getWorld(), getConfig().getIntegerList("weather-biome-location-2")));

        // Регистрируем команду
        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, commands -> {
            commands.registrar().register(WeatherSyncCommand.createCommand().build());
        });

        // Регистрируем двигатель небосвода
        BukkitScheduler scheduler = this.getServer().getScheduler();
        sun = scheduler.runTaskTimer(this, /* Lambda: */ () -> {
            WorldState state = WorldState.getInstance();

            if(!state.isEnabled()) {
                return;
            }

            World world = this.getServer().getWorld(state.getWorld());
            if(world == null) {
                return;
            }

            if(state.getSunriseOfDay() == 0 || state.getSunsetOfDay() == 0) {
                // Не инициализировано
                return;
            }

            if(state.getSunsetOfDay() <= state.getSunriseOfDay()) {
                this.getLogger().warning(String.format("Sunset (%d) before sunrise (%d)!", state.getSunsetOfDay(), state.getSunriseOfDay()));
                return;
            }

            long newWorldTime = 0;
            long midnightTick = TimeUtil.midnightTick(state);

            if(state.getSecondsOfDay() <= state.getSunriseOfDay()) {
                // От полуночи до рассвета
                newWorldTime = midnightTick + (TimeUtil.SUNRISE_TICK - midnightTick) * state.getSecondsOfDay() / state.getSunriseOfDay();
            } else if(state.getSunriseOfDay() <= state.getSecondsOfDay() && state.getSecondsOfDay() <= state.getSunsetOfDay()) {
                // От рассвета до заката
                newWorldTime = TimeUtil.SUNRISE_TICK + (24000 + TimeUtil.SUNSET_TICK - TimeUtil.SUNRISE_TICK) * (state.getSecondsOfDay() - state.getSunriseOfDay()) / (state.getSunsetOfDay() - state.getSunriseOfDay());
                newWorldTime = newWorldTime % 24000;
            } else {
                // От заката до полуночи
                newWorldTime = TimeUtil.SUNSET_TICK + (midnightTick - TimeUtil.SUNSET_TICK) * (state.getSecondsOfDay() - state.getSunsetOfDay()) / (86400 - state.getSunsetOfDay());
            }

            // Назначаем время в мире
            world.setFullTime(newWorldTime);

            // Назначаем погоду
            if(state.isEnabled() && state.getWeather() != null && !state.getWeather().equals(state.getPreviousWeather())) {
                System.out.printf("Prev: %s, current: %s\n", state.getPreviousWeather(), state.getWeather());

                if(state.isWeatherBiome()) {
                    // Смена биома
                    for(int x = min(state.getStart().getBlockX(), state.getEnd().getBlockX()); x <= max(state.getStart().getBlockX(), state.getEnd().getBlockX()); x++) {
                        for(int z = min(state.getStart().getBlockZ(), state.getEnd().getBlockZ()); z <= max(state.getStart().getBlockZ(), state.getEnd().getBlockZ()); z++) {
                            Biome biome;
                            switch (state.getWeather()) {
                                case OVERCAST -> biome = Biome.DESERT;
                                case SNOW -> biome = Biome.SNOWY_TAIGA;
                                default -> biome = Biome.FOREST;
                            }

                            for(int y = min(state.getStart().getBlockY(), state.getEnd().getBlockY()); y <= max(state.getStart().getBlockY(), state.getEnd().getBlockY()); y++) {
                                world.setBiome(x, y, z, biome);
                            }
                        }
                    }
                }

                switch (state.getWeather()) {
                    default:
                    case SUN:
                        world.setStorm(false);
                        world.setThundering(false);
                        break;
                    case OVERCAST:
                    case RAIN:
                    case SNOW:
                        world.setStorm(true);
                        world.setThundering(false);
                        break;
                    case THUNDER:
                        world.setStorm(true);
                        world.setThundering(true);
                        break;
                }

                state.setWeather(state.getWeather());
            }
        }, /* delay */ 0, /* period */ 1);

        scheduler.runTaskTimerAsynchronously(this, () -> {
            WorldState state = WorldState.getInstance();
            if(WeatherProvider.requestAstronomy()) {
                state.setSunrise(WeatherProvider.getSunrise());
                state.setSunset(WeatherProvider.getSunset());
            }
            if(WeatherProvider.requestWeather()) {
                state.setWeather(WeatherProvider.getWeather());
            }
        }, /* delay */0, /* period */ getConfig().getInt("fetch-time", 72000));
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        sun.cancel();
    }
}
