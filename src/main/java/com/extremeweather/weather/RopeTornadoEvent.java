package com.extremeweather.weather;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

public class RopeTornadoEvent extends WeatherEvent {
    private double rotationAngle;
    private Random random;
    
    public RopeTornadoEvent(ServerLevel level, Vec3 position, int maxAge) {
        super(level, position, maxAge, 8.0); // Smaller radius than regular tornado
        this.rotationAngle = 0.0;
        this.random = new Random();
    }
    
    @Override
    protected void updateIntensity() {
        double ageRatio = (double) age / maxAge;
        if (ageRatio < 0.15) {
            intensity = ageRatio / 0.15;
        } else if (ageRatio > 0.85) {
            intensity = (1.0 - ageRatio) / 0.15;
        } else {
            intensity = 1.0;
        }
        
        // Rope tornadoes move more erratically
        position = position.add(
            (random.nextDouble() - 0.5) * 0.8,
            0,
            (random.nextDouble() - 0.5) * 0.8
        );
        
        rotationAngle += 0.4; // Faster rotation
    }
    
    @Override
    protected void affectEntities() {
        getEntitiesInRadius().forEach(entity -> {
            Vec3 entityPos = entity.position();
            Vec3 diff = position.subtract(entityPos);
            double distance = diff.length();
            
            if (distance < radius * intensity) {
                // More concentrated pull
                double pullStrength = (1.0 - distance / radius) * 0.5 * intensity;
                
                double angle = Math.atan2(diff.z, diff.x) + rotationAngle;
                Vec3 motion = new Vec3(
                    Math.cos(angle) * pullStrength,
                    pullStrength * 2.0, // Higher vertical lift
                    Math.sin(angle) * pullStrength
                );
                
                entity.setDeltaMovement(entity.getDeltaMovement().add(motion));
                entity.hurtMarked = true;
                
                if (age % 15 == 0 && distance < radius * 0.6 * intensity) {
                    entity.hurt(level.damageSources().generic(), (float) (5.0 * intensity));
                }
            }
        });
    }
    
    @Override
    protected void affectBlocks() {
        if (age % 8 == 0 && intensity > 0.6) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = random.nextDouble() * radius * 0.5 * intensity;
            
            BlockPos pos = new BlockPos(
                (int) (position.x + Math.cos(angle) * dist),
                (int) (position.y + random.nextDouble() * 5),
                (int) (position.z + Math.sin(angle) * dist)
            );
            
            if (level.getBlockState(pos).getDestroySpeed(level, pos) < 3.0f && 
                !level.getBlockState(pos).isAir()) {
                level.destroyBlock(pos, true);
            }
        }
    }
    
    @Override
    protected void spawnParticles() {
        // Thin, concentrated particle column
        for (int i = 0; i < 30; i++) {
            double spiralHeight = random.nextDouble() * 50;
            double spiralRadius = (radius * 0.6) * intensity; // Narrower
            double angle = rotationAngle + random.nextDouble() * Math.PI * 2;
            
            double x = position.x + Math.cos(angle) * spiralRadius;
            double y = position.y + spiralHeight;
            double z = position.z + Math.sin(angle) * spiralRadius;
            
            level.sendParticles(ParticleTypes.CLOUD, x, y, z, 1,
                0.05, 0.1, 0.05, 0.08);
        }
        
        if (age % 30 == 0) {
            level.playSound(null, new BlockPos((int) position.x, (int) position.y, (int) position.z),
                SoundEvents.WIND_CHARGE_THROW, SoundSource.WEATHER, 1.5f, 0.8f);
        }
    }
}
