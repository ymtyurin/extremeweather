# Extreme Weather Mod for Minecraft Forge 1.21.1

A comprehensive weather mod that adds realistic and dangerous weather events to Minecraft.

## Features

### Weather Events

#### Tornadoes (EF0-EF5 Scale)
- **EF0**: Small tornadoes with light damage (15m radius, 40s duration)
- **EF1**: Moderate tornadoes (20m radius, 50s duration)
- **EF2**: Significant tornadoes (25m radius, 60s duration)
- **EF3**: Severe tornadoes (35m radius, 70s duration)
- **EF4**: Devastating tornadoes (45m radius, 80s duration)
- **EF5**: Catastrophic tornadoes (60m radius, 100s duration)
- Spiral motion pulling entities upward
- Block destruction based on EF rating
- Damage increases with proximity to center

#### Rope Tornadoes
- Smaller, more concentrated tornadoes (8m radius)
- Faster rotation and erratic movement
- High vertical lift
- 40 second duration

#### Hurricanes
- Massive rotating storm systems (150m radius)
- Calm eye in center (20m)
- Intense eyewall with strongest winds
- Frequent lightning strikes
- 5 minute duration
- Spiral rain bands

#### Supercells
- Large thunderstorm complexes (80m radius)
- Can spawn multiple tornadoes (EF0-EF5)
- Rotating wall clouds
- Heavy lightning activity
- 3 minute duration

#### Storms
- Standard severe thunderstorms (50m radius)
- Multiple lightning strikes
- Heavy rain and wind
- 2 minute duration

#### Blizzards
- Cold weather storms (60m radius)
- Heavy snowfall
- Whiteout conditions (blindness effect)
- Freezing damage and slowness
- Freezes water to ice
- Creates snow layers

#### Freeze Storms
- Extreme cold events (45m radius)
- Applies freezing and slowness effects
- Converts water to ice, lava to obsidian
- Creates snow layers
- 90 second duration

#### Dust Storms
- Desert sandstorms (70m radius)
- Reduced visibility (blindness)
- Wind pushing entities
- Sand particle effects
- Destroys light blocks

#### Hailstorms
- Falling ice blocks (50m radius)
- Hail damages entities and blocks
- Breaks weak blocks
- 60 second duration

#### Squalls
- Directional wind bursts (40m radius)
- Strong horizontal wind
- Destroys light blocks
- 50 second duration

### Items

#### Weather Radar
- Detects all active weather events
- Shows distance and direction
- Right-click to scan area

#### NWS Alert Tablet
- National Weather Service style warnings
- Different alert levels based on severity
- Tornado Emergency for EF4-EF5
- PDS warnings for EF2-EF3
- Hurricane and severe storm warnings
- Plays alarm sound
- Shows distance to threats

#### Barometer
- Measures atmospheric pressure
- Indicates storm conditions
- Altitude adjusted readings

#### Anemometer
- Measures wind speed
- Shows wind conditions (calm to hurricane force)
- Real-time readings

#### Thermometer
- Measures temperature in Celsius and Fahrenheit
- Shows weather conditions based on temp

### Blocks

#### Reinforced Bunker
- Extremely high blast resistance (1200)
- Hardness: 50
- Protection from weather events
- Metal construction

#### Shelter Door
- Heavy duty door (600 blast resistance)
- Hardness: 30
- Iron-based door

## Building the Mod

```bash
cd extremeweather
gradlew build
```

The compiled JAR will be in `build/libs/`

## Running in Development

```bash
gradlew runClient
```

## Installation

1. Install Minecraft 1.21.1
2. Install Forge 1.21.1 (version 52.0.29 or higher)
3. Place the mod JAR in your `mods` folder
4. Launch Minecraft

## Gameplay Tips

1. **Craft detection items** to monitor weather conditions
2. **Use the Weather Radar** to track incoming storms
3. **Check the NWS Tablet** for severe weather warnings
4. **Build bunkers** in tornado-prone areas
5. **Take shelter immediately** when warnings are issued
6. **EF5 tornadoes** can destroy almost any block - seek underground shelter
7. **Hurricanes** have a calm eye - don't be fooled
8. **Supercells** can spawn multiple tornadoes
9. **Blizzards** cause whiteout - stay indoors
10. **Dust storms** reduce visibility in deserts

## Weather Spawn Conditions

- **Tornadoes**: During thunderstorms
- **Hurricanes**: During severe thunderstorms (rare)
- **Supercells**: During thunderstorms
- **Storms**: During rain
- **Blizzards**: In cold biomes
- **Freeze Storms**: In cold biomes
- **Dust Storms**: In desert biomes
- **Hailstorms**: During thunderstorms
- **Squalls**: Any weather
- **Rope Tornadoes**: During storms

## Technical Details

- Mod ID: `extremeweather`
- Version: 1.0.0
- Forge Version: 1.21.1-52.0.29
- Java Version: 21

## Credits

Created for Minecraft Forge 1.21.1
All weather systems designed for realistic behavior and game balance.
