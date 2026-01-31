package com.extremeweather.weather;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

public class TornadoEvent extends WeatherEvent {
    private double rotationAngle;
    private double height;
    private Random random;
    
    public TornadoEvent(ServerLevel level, Vec3 position, int maxAge) {
        super(level, position, maxAge, 30.0);
        this.height = 60.0;
        this.rotationAngle = 0.0;
        this.random = new Random();
    }
    
    @Override
    protected void updateIntensity() {
        // Ramp up intensity in first 20%, maintain, then ramp down in last 20%
        double ageRatio = (double) age / maxAge;
        if (ageRatio < 0.2) {
            intensity = ageRatio / 0.2;
        } else if (ageRatio > 0.8) {
            intensity = (1.0 - ageRatio) / 0.2;
        } else {
            intensity = 1.0;
        }
        
        // Move tornado randomly
        position = position.add(
            (random.nextDouble() - 0.5) * 0.5,
            0,
            (random.nextDouble() - 0.5) * 0.5
        );
        
        rotationAngle += 0.2;
    }
    
    @Override
    protected void affectEntities() {
        getEntitiesInRadius().forEach(entity -> {
            Vec3 entityPos = entity.position();
            Vec3 diff = position.subtract(entityPos);
            double distance = diff.length();
            
            if (distance < radius * intensity) {
                double pullStrength = (1.0 - distance / radius) * 0.3 * intensity;
                
                // Spiral upward motion
                double angle = Math.atan2(diff.z, diff.x) + rotationAngle;
                Vec3 motion = new Vec3(
                    Math.cos(angle) * pullStrength,
                    pullStrength * 1.5,
                    Math.sin(angle) * pullStrength
                );
                
                entity.setDeltaMovement(entity.getDeltaMovement().add(motion));
                entity.hurtMarked = true;
                
                // Damage entities
                if (age % 20 == 0 && distance < radius * 0.5 * intensity) {
                    entity.hurt(level.damageSources().generic(), (float) (4.0 * intensity));
                }
            }
        });
    }
    
    @Override
    protected void affectBlocks() {
        if (age % 10 == 0 && intensity > 0.5) {
            for (int i = 0; i < 3; i++) {
                double angle = random.nextDouble() * Math.PI * 2;
                double dist = random.nextDouble() * radius * 0.7 * intensity;
                
                BlockPos pos = new BlockPos(
                    (int) (position.x + Math.cos(angle) * dist),
                    (int) (position.y + random.nextDouble() * 10),
                    (int) (position.z + Math.sin(angle) * dist)
                );
                
                // Destroy weak blocks
                if (level.getBlockState(pos).getDestroySpeed(level, pos) < 5.0f && 
                    !level.getBlockState(pos).isAir()) {
                    level.destroyBlock(pos, true);
                }
            }
        }
    }
    
    @Override
    protected void spawnParticles() {
        // Spawn spiral particles
        for (int i = 0; i < 50; i++) {
            double spiralHeight = random.nextDouble() * height;
            double spiralRadius = (spiralHeight / height) * radius * intensity;
            double angle = rotationAngle + random.nextDouble() * Math.PI * 2;
            
            double x = position.x + Math.cos(angle) * spiralRadius;
            double y = position.y + spiralHeight;
            double z = position.z + Math.sin(angle) * spiralRadius;
            
            level.sendParticles(ParticleTypes.CLOUD, x, y, z, 1,
                0.1, 0.1, 0.1, 0.05);
        }
        
        // Sound effect
        if (age % 40 == 0) {
            level.playSound(null, new BlockPos((int) position.x, (int) position.y, (int) position.z),
                SoundEvents.WIND_CHARGE_THROW, SoundSource.WEATHER, 2.0f, 0.5f);
        }
    }
}
