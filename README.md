# Client Weather

A small client-side Fabric mod for Minecraft **26.1 and newer** that lets you change the weather you *see*, with one command. Its main use: make it snow everywhere, in every biome, on any server.

Everything is visual only. The server (or the integrated singleplayer server) is not touched: crops, mob spawning, snow layers on the ground and so on still follow the real weather.

## Features

- Force snowfall, rain, thunderstorm, blizzard or clear skies, regardless of biome
- Snow falls even in biomes that normally only get rain (deserts and other dry biomes included)
- Adjustable intensity
- Smooth fade between modes (about 4 seconds)
- The chosen mode is saved and restored on the next start
- No server-side mod needed, works on any server

## Commands

In-game messages are in German.

| Command | Effect |
|---|---|
| `/cweather snow` (alias `snowfall`) | Snowfall everywhere |
| `/cweather blizzard` | Snowfall with a dark thunderstorm sky |
| `/cweather rain` | Rain everywhere, including snowy biomes |
| `/cweather thunder` | Rain with a dark thunderstorm sky |
| `/cweather clear` | No precipitation, even if it rains on the server |
| `/cweather server` (alias `reset`) | Back to the real weather |
| `/cweather intensity <1-100>` | Precipitation strength in percent |
| `/snowfall` | Toggle between snowfall and server weather |
| `/cweather` | Show the current mode |

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for your Minecraft version.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) into your `mods` folder (only its command module is needed).
3. Download `clientweather-<version>.jar` from [Releases](https://github.com/FelixTPG/ClientWeatherChanger/releases) and put it into your `mods` folder.

Requires Java 25, like Minecraft 26.x itself.

## Configuration

The current state is stored in `config/clientweather.properties`:

```properties
mode=snow
intensity=1.00
```

Valid modes: `server`, `clear`, `rain`, `snow`, `thunder`, `blizzard`. Normally you don't need to edit this file; the commands write it.

## Limitations

- No snow layers on the ground and no frozen water: those are blocks and come from the server. For a real winter world, use a world generation data pack instead.
- `thunder` and `blizzard` only darken the sky. Lightning is spawned by the server, so there are no bolts or flashes.
- No weather in the Nether or the End, just like in vanilla.
- Other players only see your weather if they have the mod and the same mode set.

## How it works

Three small mixins:

- `LevelMixin` overrides `getRainLevel` / `getThunderLevel`, but only on the client's `ClientLevel`. This controls how strong precipitation is and how dark the sky gets.
- `ClientLevelMixin` (26.2+) and `WeatherEffectRendererMixin` (26.1) override the precipitation type per position. Mojang moved this method from the renderer to `ClientLevel` in 26.2, so the mod targets both with `require = 0`; whichever exists gets patched.

Minecraft 26.x is no longer obfuscated, so the mixins target Mojang's own names and no mappings are involved.

## Building

```sh
./gradlew build
```

Needs JDK 25. The jar ends up in `build/libs/`. It is compiled against Minecraft 26.3; `fabric.mod.json` declares `>=26.1`.

## Releases

Every push to `main` builds the mod and publishes it as GitHub release `v<version>`, with the version taken from `gradle.properties`. Pushing without a version bump replaces the release of the current version; bump `version` to keep the old one.

## License

[MIT](LICENSE)
