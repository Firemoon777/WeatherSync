# WeatherSync

Minecraft Paper plugin for synchronizing in-game day cycle and weather with real one in specified place.

Plugin may be useful for small open lobbies in Minecraft network. 

Requirements:

- weatherapi.com API token (free plan is ok)
- Paper-based minecraft server 1.21.5+. Spigot is not supported. Any forks may work, but also may not work with plugins.
- Disable gamerules `doDaylightCycle` and `doWeatherCycle` in game.

Plugin provides 5 weathers:
- sunny
- rain
- snow
- thunder
- overcast

Plugin changes biome within specified area defined by two locations in config file. Changing biome is feature is **NOT** recommended outside hubs/lobbies.

# Commands
- `/weathersync show`
- `/weathersync fetch` - renew weather info from weather provider. Executed in main thread :( 