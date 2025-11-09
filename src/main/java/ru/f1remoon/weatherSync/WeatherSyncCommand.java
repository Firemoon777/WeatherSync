package ru.f1remoon.weatherSync;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.Location;

public class WeatherSyncCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> createCommand() {
        // Корень команды
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("weathersync");

        // version
        LiteralArgumentBuilder<CommandSourceStack> version = Commands.literal("version")
                .executes(WeatherSyncCommand::version);
        root.then(version);

        // show
        LiteralArgumentBuilder<CommandSourceStack> show = Commands.literal("show")
                .requires(sender -> sender.getSender().hasPermission("weathersync.admin.show"))
                .executes(WeatherSyncCommand::show);
        root.then(show);

        // setSunset <time> <am/pm>
        LiteralArgumentBuilder<CommandSourceStack> setSunset = Commands.literal("setSunset")
                .requires(sender -> sender.getSender().hasPermission("weathersync.admin.set.sunset"))
                .then(
                        // Жадная строка, чтобы захватывать пробелы и двоеточия
                        Commands.argument("time", StringArgumentType.greedyString())
                                // Экзекутор подключен к последнему аргументу!
                                .executes(WeatherSyncCommand::setSunset)
                );
        root.then(setSunset);

        // setSunsrise <time> <am/pm>
        LiteralArgumentBuilder<CommandSourceStack> setSunrise = Commands.literal("setSunrise")
                .requires(sender -> sender.getSender().hasPermission("weathersync.admin.set.sunrise"))
                .then(
                        Commands.argument("time", StringArgumentType.greedyString())
                                .executes(WeatherSyncCommand::setSunrise)
                );
        root.then(setSunrise);

        // setDebugTime <time> <am/pm>
        LiteralArgumentBuilder<CommandSourceStack> setDebugTime = Commands.literal("setDebugTime")
                .requires(sender -> sender.getSender().hasPermission("weathersync.admin.set.debug"))
                .then(
                        Commands.argument("time", StringArgumentType.greedyString())
                                .executes(WeatherSyncCommand::setDebug)
                );
        root.then(setDebugTime);

        // setEnabled <bool>
        LiteralArgumentBuilder<CommandSourceStack> setEnabled = Commands.literal("setEnabled")
                .requires(sender -> sender.getSender().hasPermission("weathersync.admin.set.enabled"))
                .then(
                        Commands.argument("enabled", BoolArgumentType.bool())
                                .executes(WeatherSyncCommand::setEnabled)
                );
        root.then(setEnabled);

        // fetch
        LiteralArgumentBuilder<CommandSourceStack> fetch = Commands.literal("fetch")
                .requires(sender -> sender.getSender().hasPermission("weathersync.admin.fetch"))
                .executes(WeatherSyncCommand::fetch);
        root.then(fetch);

        // setWeather <string>
        LiteralArgumentBuilder<CommandSourceStack> setWeather = Commands.literal("setWeather")
                .requires(sender -> sender.getSender().hasPermission("weathersync.admin.set.weather"))
                .then(
                        Commands.argument("weather", StringArgumentType.greedyString())
                                .executes(WeatherSyncCommand::setWeather)
                );
        root.then(setWeather);

        return root;
    }

    private static int version(CommandContext<CommandSourceStack> ctx) {
        ctx.getSource().getSender().sendMessage("WeatherSync 1.0 dev");
        return Command.SINGLE_SUCCESS;
    }

    private static String formatTime(long secondsOfDay) {
        return String.format("%05d (%02d:%02d:%02d)", secondsOfDay, secondsOfDay / 3600, (secondsOfDay / 60) % 60, secondsOfDay % 60);
    }

    private static String formatLocation(Location l) {
        return String.format("%s %d %d %d", l.getWorld().getName(), l.getBlockX(), l.getBlockY(), l.getBlockZ());
    }

    private static int show(CommandContext<CommandSourceStack> ctx) {
        WorldState state = WorldState.getInstance();
        ctx.getSource().getSender().sendMessage("=== WeatherSync ===");
        ctx.getSource().getSender().sendMessage(
                String.format("Plugins enabled: %s", state.isEnabled() ? "yes" : "no")
        );
        ctx.getSource().getSender().sendMessage(
                String.format("Weather Sync: %s", state.isWeatherEnabled() ? "yes" : "no")
        );
        ctx.getSource().getSender().sendMessage(
                String.format("Weather Sync with Biomes: %s", state.isWeatherBiome() ? "yes" : "no")
        );
        ctx.getSource().getSender().sendMessage(
                String.format("- Location1: %s", formatLocation(state.getStart()))
        );
        ctx.getSource().getSender().sendMessage(
                String.format("- Location2: %s", formatLocation(state.getEnd()))
        );
        ctx.getSource().getSender().sendMessage(
                String.format("Current weather: %s", state.getWeather() != null ? state.getWeather().name() : "unknown")
        );
        ctx.getSource().getSender().sendMessage(
                String.format("Sunrise: %s", formatTime(state.getSunriseOfDay()))
        );
        ctx.getSource().getSender().sendMessage(
                String.format("Sunset : %s", formatTime(state.getSunsetOfDay()))
        );
        ctx.getSource().getSender().sendMessage(
                String.format("Current: %s", formatTime(state.getSecondsOfDay()))
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int setSunrise(CommandContext<CommandSourceStack> ctx) {
        String time = ctx.getArgument("time", String.class);

        WorldState state = WorldState.getInstance();
        state.setSunrise(time.toUpperCase());

        return Command.SINGLE_SUCCESS;
    }

    private static int setSunset(CommandContext<CommandSourceStack> ctx) {
        String time = ctx.getArgument("time", String.class);

        WorldState state = WorldState.getInstance();
        state.setSunset(time.toUpperCase());

        return Command.SINGLE_SUCCESS;
    }

    private static int setDebug(CommandContext<CommandSourceStack> ctx) {
        String time = ctx.getArgument("time", String.class);

        WorldState state = WorldState.getInstance();
        state.setDebugTime(time.toUpperCase());

        return Command.SINGLE_SUCCESS;
    }

    private static int setEnabled(CommandContext<CommandSourceStack> ctx) {
        Boolean enabled = ctx.getArgument("enabled", Boolean.class);

        WorldState state = WorldState.getInstance();
        state.setEnabled(enabled);

        return Command.SINGLE_SUCCESS;
    }

    private static int fetch(CommandContext<CommandSourceStack> ctx) {
        WorldState state = WorldState.getInstance();
        if(WeatherProvider.requestAstronomy()) {
            state.setSunrise(WeatherProvider.getSunrise());
            state.setSunset(WeatherProvider.getSunset());
        }
        if(WeatherProvider.requestWeather()) {
            state.setWeather(WeatherProvider.getWeather());
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int setWeather(CommandContext<CommandSourceStack> ctx) {
        String weather = ctx.getArgument("weather", String.class);
        WorldState state = WorldState.getInstance();
        state.setWeather(weather.toUpperCase());

        return Command.SINGLE_SUCCESS;
    }
}
