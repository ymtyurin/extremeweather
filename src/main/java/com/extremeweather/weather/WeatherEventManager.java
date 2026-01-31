package com.extremeweather.weather;

import com.extremeweather.weather.tornado.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WeatherEventManager {
    private static final List<WeatherEvent> activeEvents = new ArrayList<>();
    private static final Random random = new Random();
    private static int tickCounter = 0;
    
    // Spawn chances (per 20 ticks when conditions are met)
    private static final double TORNADO_CHANCE = 0.002;
    private static final double ROPE_TORNADO_CHANCE = 0.0008;
    private static final double STORM_CHANCE = 0.002;
    private static final double SQUALL_CHANCE = 0.0015;
    private static final double FREEZE_STORM_CHANCE = 0.001;
    private static final double HURRICANE_CHANCE = 0.0003;
    private static final double BLIZZARD_CHANCE = 0.0012;
    private static final double DUST_STORM_CHANCE = 0.0015;
    private static final double HAILSTORM_CHANCE = 0.001;
    private static final double SUPERCELL_CHANCE = 0.0008;
    
    public static void tick(MinecraftServer server) {
        if (server == null) return;
        
        tickCounter++;
        
        // Clean up inactive events
        activeEvents.removeIf(event -> !event.isActive());
        
        // Tick all active events
        for (WeatherEvent event : activeEvents) {
            event.tick();
        }
        
        // Try to spawn new events every second
        if (tickCounter % 20 == 0) {
            for (ServerLevel level : server.getAllLevels()) {
                if (level.dimension() == ServerLevel.OVERWORLD) {
                    trySpawnWeatherEvents(level);
                }
            }
        }
    }
    
    private static void trySpawnWeatherEvents(ServerLevel level) {
        // Don't spawn too many events at once
        if (activeEvents.size() >= 8) return;
        
        // Only spawn during certain weather conditions
        boolean isRaining = level.isRaining();
        boolean isThundering = level.isThundering();
        
        // Get random position around a random player
        if (level.players().isEmpty()) return;
        
        var player = level.players().get(random.nextInt(level.players().size()));
        Vec3 spawnPos = player.position().add(
            (random.nextDouble() - 0.5) * 200,
            0,
            (random.nextDouble() - 0.5) * 200
        );
        
        // Find ground level
        int groundY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, 
            (int) spawnPos.x, (int) spawnPos.z);
        spawnPos = new Vec3(spawnPos.x, groundY, spawnPos.z);
        
        // Get biome info
        var biome = level.getBiome(player.blockPosition());
        boolean isColdBiome = biome.value().coldEnoughToSnow(player.blockPosition());
        boolean isDesertBiome = biome.value().getBaseTemperature() > 1.0f;
        
        // Spawn EF-scale tornadoes during thunderstorms (weighted toward lower ratings)
        if (isThundering && random.nextDouble() < TORNADO_CHANCE) {
            double roll = random.nextDouble();
            WeatherEvent tornado;
            
            if (roll < 0.35) {
                tornado = new EF0TornadoEvent(level, spawnPos);
            } else if (roll < 0.6) {
                tornado = new EF1TornadoEvent(level, spawnPos);
            } else if (roll < 0.8) {
                tornado = new EF2TornadoEvent(level, spawnPos);
            } else if (roll < 0.92) {
                tornado = new EF3TornadoEvent(level, spawnPos);
            } else if (roll < 0.98) {
                tornado = new EF4TornadoEvent(level, spawnPos);
            } else {
                tornado = new EF5TornadoEvent(level, spawnPos);
            }
            
            activeEvents.add(tornado);
            System.out.println("Spawned " + tornado.getClass().getSimpleName() + " at " + spawnPos);
        }
        
        // Spawn rope tornadoes during storms
        if (isThundering && random.nextDouble() < ROPE_TORNADO_CHANCE) {
            WeatherEvent ropeTornado = new RopeTornadoEvent(level, spawnPos, 800);
            activeEvents.add(ropeTornado);
            System.out.println("Spawned Rope Tornado at " + spawnPos);
        }
        
        // Spawn supercells (which can spawn their own tornadoes)
        if (isThundering && random.nextDouble() < SUPERCELL_CHANCE) {
            WeatherEvent supercell = new SupercellEvent(level, spawnPos, 3600); // 3 minutes
            activeEvents.add(supercell);
            System.out.println("Spawned Supercell at " + spawnPos);
        }
        
        // Spawn storms during rain
        if (isRaining && random.nextDouble() < STORM_CHANCE) {
            WeatherEvent storm = new StormEvent(level, spawnPos, 2400);
            activeEvents.add(storm);
            System.out.println("Spawned Storm at " + spawnPos);
        }
        
        // Spawn hurricanes (rare, in ocean biomes during storms)
        if (isThundering && random.nextDouble() < HURRICANE_CHANCE) {
            WeatherEvent hurricane = new HurricaneEvent(level, spawnPos, 6000); // 5 minutes
            activeEvents.add(hurricane);
            System.out.println("Spawned Hurricane at " + spawnPos);
        }
        
        // Spawn hailstorms during thunderstorms
        if (isThundering && random.nextDouble() < HAILSTORM_CHANCE) {
            WeatherEvent hailstorm = new HailstormEvent(level, spawnPos, 1200);
            activeEvents.add(hailstorm);
            System.out.println("Spawned Hailstorm at " + spawnPos);
        }
        
        // Spawn squalls during any weather
        if (random.nextDouble() < SQUALL_CHANCE) {
            WeatherEvent squall = new SquallEvent(level, spawnPos, 1000);
            activeEvents.add(squall);
            System.out.println("Spawned Squall at " + spawnPos);
        }
        
        // Spawn blizzards in cold biomes
        if (isColdBiome && random.nextDouble() < BLIZZARD_CHANCE) {
            WeatherEvent blizzard = new BlizzardEvent(level, spawnPos, 2400); // 2 minutes
            activeEvents.add(blizzard);
            System.out.println("Spawned Blizzard at " + spawnPos);
        }
        
        // Spawn freeze storms in cold biomes
        if (isColdBiome && random.nextDouble() < FREEZE_STORM_CHANCE) {
            WeatherEvent freezeStorm = new FreezeStormEvent(level, spawnPos, 1800);
            activeEvents.add(freezeStorm);
            System.out.println("Spawned Freeze Storm at " + spawnPos);
        }
        
        // Spawn dust storms in deserts
        if (isDesertBiome && random.nextDouble() < DUST_STORM_CHANCE) {
            WeatherEvent dustStorm = new DustStormEvent(level, spawnPos, 1500);
            activeEvents.add(dustStorm);
            System.out.println("Spawned Dust Storm at " + spawnPos);
        }
    }
    
    public static List<WeatherEvent> getActiveEvents() {
        return new ArrayList<>(activeEvents);
    }
    
    public static void clearAllEvents() {
        activeEvents.clear();
    }
}
