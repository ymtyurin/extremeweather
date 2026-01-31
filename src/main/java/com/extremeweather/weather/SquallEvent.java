package com.extremeweather.weather;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

public class SquallEvent extends WeatherEvent {
    private Vec3 windDirection;
    private Random random;
    
    public SquallEvent(ServerLevel level, Vec3 position, int maxAge) {
        super(level, position, maxAge, 40.0);
        this.random = new Random();
        
        // Random wind direction
        double angle = random.nextDouble() * Math.PI * 2;
        this.windDirection = new Vec3(Math.cos(angle), 0, Math.sin(angle));
    }
    
    @Override
    protected void updateIntensity() {
        double ageRatio = (double) age / maxAge;
        if (ageRatio < 0.1) {
            intensity = ageRatio / 0.1;
        } else if (ageRatio > 0.9) {
            intensity = (1.0 - ageRatio) / 0.1;
        } else {
            intensity = 1.0;
        }
        
        // Squall moves in wind direction
        position = position.add(windDirection.scale(0.7));
    }
    
    @Override
    protected void affectEntities() {
        getEntitiesInRadius().forEach(entity -> {
            Vec3 entityPos = entity.position();
            double distance = position.subtract(entityPos).length();
            
            if (distance < radius * intensity) {
                // Strong directional wind
                double windStrength = (1.0 - distance / radius) * 0.6 * intensity;
                
                entity.setDeltaMovement(entity.getDeltaMovement().add(
                    windDirection.x * windStrength,
                    0.1 * windStrength,
                    windDirection.z * windStrength
                ));
                entity.hurtMarked = true;
                
                // Damage from debris
                if (age % 30 == 0 && distance < radius * 0.4 * intensity) {
                    entity.hurt(level.damageSources().generic(), (float) (2.0 * intensity));
                }
            }
        });
    }
    
    @Override
    protected void affectBlocks() {
        if (age % 15 == 0 && intensity > 0.6) {
            for (int i = 0; i < 2; i++) {
                double angle = random.nextDouble() * Math.PI * 2;
                double dist = random.nextDouble() * radius * 0.6 * intensity;
                
                BlockPos pos = new BlockPos(
                    (int) (position.x + Math.cos(angle) * dist),
                    (int) (position.y + random.nextDouble() * 15),
                    (int) (position.z + Math.sin(angle) * dist)
                );
                
                // Destroy light blocks like leaves, flowers, etc.
                if (level.getBlockState(pos).getDestroySpeed(level, pos) < 1.5f && 
                    !level.getBlockState(pos).isAir()) {
                    level.destroyBlock(pos, true);
                }
            }
        }
    }
    
    @Override
    protected void spawnParticles() {
        // Strong wind particles moving in direction
        for (int i = 0; i < 60; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = random.nextDouble() * radius * intensity;
            
            double x = position.x + Math.cos(angle) * dist;
            double y = position.y + random.nextDouble() * 25;
            double z = position.z + Math.sin(angle) * dist;
            
            level.sendParticles(ParticleTypes.CLOUD, x, y, z, 1,
                windDirection.x, 0, windDirection.z, 0.5);
        }
        
        // Dust particles at ground level
        for (int i = 0; i < 30; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = random.nextDouble() * radius * intensity;
            
            double x = position.x + Math.cos(angle) * dist;
            double y = position.y + 2;
            double z = position.z + Math.sin(angle) * dist;
            
            level.sendParticles(ParticleTypes.POOF, x, y, z, 1,
                windDirection.x * 0.3, 0.1, windDirection.z * 0.3, 0.3);
        }
        
        if (age % 50 == 0) {
            level.playSound(null, new BlockPos((int) position.x, (int) position.y, (int) position.z),
                SoundEvents.WIND_CHARGE_THROW, SoundSource.WEATHER, 2.5f, 0.7f);
        }
    }
}
