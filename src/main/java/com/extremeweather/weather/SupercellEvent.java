package com.extremeweather.weather;

import com.extremeweather.weather.tornado.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SupercellEvent extends WeatherEvent {
    private Random random;
    private int tornadoSpawnTimer;
    private List<BaseTornadoEvent> spawnedTornadoes;
    
    public SupercellEvent(ServerLevel level, Vec3 position, int maxAge) {
        super(level, position, maxAge, 80.0);
        this.random = new Random();
        this.tornadoSpawnTimer = 0;
        this.spawnedTornadoes = new ArrayList<>();
    }
    
    @Override
    protected void updateIntensity() {
        double ageRatio = (double) age / maxAge;
        if (ageRatio < 0.25) {
            intensity = ageRatio / 0.25;
        } else if (ageRatio > 0.75) {
            intensity = (1.0 - ageRatio) / 0.25;
        } else {
            intensity = 1.0;
        }
        
        position = position.add(
            (random.nextDouble() - 0.5) * 0.4,
            0,
            (random.nextDouble() - 0.5) * 0.4
        );
        
        tornadoSpawnTimer++;
        
        // Spawn tornadoes from the supercell
        if (tornadoSpawnTimer >= 400 && intensity > 0.7 && spawnedTornadoes.size() < 3) {
            tornadoSpawnTimer = 0;
            spawnTornado();
        }
    }
    
    private void spawnTornado() {
        double angle = random.nextDouble() * Math.PI * 2;
        double dist = random.nextDouble() * radius * 0.6;
        Vec3 tornadoPos = position.add(
            Math.cos(angle) * dist,
            0,
            Math.sin(angle) * dist
        );
        
        // Random EF rating weighted toward lower ratings
        double roll = random.nextDouble();
        BaseTornadoEvent tornado;
        
        if (roll < 0.3) {
            tornado = new EF0TornadoEvent(level, tornadoPos);
        } else if (roll < 0.5) {
            tornado = new EF1TornadoEvent(level, tornadoPos);
        } else if (roll < 0.7) {
            tornado = new EF2TornadoEvent(level, tornadoPos);
        } else if (roll < 0.85) {
            tornado = new EF3TornadoEvent(level, tornadoPos);
        } else if (roll < 0.95) {
            tornado = new EF4TornadoEvent(level, tornadoPos);
        } else {
            tornado = new EF5TornadoEvent(level, tornadoPos);
        }
        
        spawnedTornadoes.add(tornado);
        System.out.println("Supercell spawned EF" + tornado.getEFRating() + " tornado at " + tornadoPos);
    }
    
    @Override
    public void tick() {
        super.tick();
        
        // Tick spawned tornadoes
        spawnedTornadoes.forEach(BaseTornadoEvent::tick);
        spawnedTornadoes.removeIf(t -> !t.isActive());
    }
    
    @Override
    protected void affectEntities() {
        getEntitiesInRadius().forEach(entity -> {
            Vec3 entityPos = entity.position();
            double distance = position.subtract(entityPos).length();
            
            if (distance < radius * intensity) {
                Vec3 pushDir = entityPos.subtract(position).normalize();
                double pushStrength = (1.0 - distance / radius) * 0.2 * intensity;
                
                entity.setDeltaMovement(entity.getDeltaMovement().add(
                    pushDir.x * pushStrength,
                    pushStrength * 0.3,
                    pushDir.z * pushStrength
                ));
                entity.hurtMarked = true;
            }
        });
    }
    
    @Override
    protected void affectBlocks() {
        // Frequent lightning
        if (age % 40 == 0 && intensity > 0.5) {
            for (int i = 0; i < 8; i++) {
                double angle = random.nextDouble() * Math.PI * 2;
                double dist = random.nextDouble() * radius * intensity;
                
                BlockPos strikePos = new BlockPos(
                    (int) (position.x + Math.cos(angle) * dist),
                    (int) position.y,
                    (int) (position.z + Math.sin(angle) * dist)
                );
                
                strikePos = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, strikePos);
                
                LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level);
                if (lightning != null) {
                    lightning.moveTo(Vec3.atBottomCenterOf(strikePos));
                    level.addFreshEntity(lightning);
                }
            }
        }
    }
    
    @Override
    protected void spawnParticles() {
        // Rotating wall cloud
        for (int i = 0; i < 100; i++) {
            double angle = (age * 0.05) + (i / 100.0) * Math.PI * 2;
            double dist = radius * 0.4 + random.nextDouble() * radius * 0.3;
            
            double x = position.x + Math.cos(angle) * dist * intensity;
            double y = position.y + 30 + random.nextDouble() * 30;
            double z = position.z + Math.sin(angle) * dist * intensity;
            
            level.sendParticles(ParticleTypes.CLOUD, x, y, z, 1,
                -Math.sin(angle) * 0.3, -0.1, Math.cos(angle) * 0.3, 0.1);
        }
        
        // Heavy rain
        for (int i = 0; i < 60; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = random.nextDouble() * radius * intensity;
            
            double x = position.x + Math.cos(angle) * dist;
            double y = position.y + 40 + random.nextDouble() * 20;
            double z = position.z + Math.sin(angle) * dist;
            
            level.sendParticles(ParticleTypes.RAIN, x, y, z, 1, 0, -1.5, 0, 0.6);
        }
        
        if (age % 60 == 0) {
            level.playSound(null, new BlockPos((int) position.x, (int) position.y, (int) position.z),
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 4.0f, 0.9f);
        }
    }
    
    public List<BaseTornadoEvent> getSpawnedTornadoes() {
        return spawnedTornadoes;
    }
}
