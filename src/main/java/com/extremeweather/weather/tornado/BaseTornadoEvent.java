package com.extremeweather.weather.tornado;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import com.extremeweather.weather.WeatherEvent;

import java.util.Random;

public abstract class BaseTornadoEvent extends WeatherEvent {
    protected double rotationAngle;
    protected double height;
    protected Random random;
    protected int efRating;
    protected double damageMultiplier;
    protected double blockDestructionChance;
    
    public BaseTornadoEvent(ServerLevel level, Vec3 position, int maxAge, double radius, double height, int efRating) {
        super(level, position, maxAge, radius);
        this.height = height;
        this.rotationAngle = 0.0;
        this.random = new Random();
        this.efRating = efRating;
        setEFRatingStats();
    }
    
    protected abstract void setEFRatingStats();
    
    @Override
    protected void updateIntensity() {
        double ageRatio = (double) age / maxAge;
        if (ageRatio < 0.2) {
            intensity = ageRatio / 0.2;
        } else if (ageRatio > 0.8) {
            intensity = (1.0 - ageRatio) / 0.2;
        } else {
            intensity = 1.0;
        }
        
        position = position.add(
            (random.nextDouble() - 0.5) * (0.3 + efRating * 0.1),
            0,
            (random.nextDouble() - 0.5) * (0.3 + efRating * 0.1)
        );
        
        rotationAngle += 0.15 + (efRating * 0.05);
    }
    
    @Override
    protected void affectEntities() {
        getEntitiesInRadius().forEach(entity -> {
            Vec3 entityPos = entity.position();
            Vec3 diff = position.subtract(entityPos);
            double distance = diff.length();
            
            if (distance < radius * intensity) {
                double pullStrength = (1.0 - distance / radius) * (0.2 + efRating * 0.05) * intensity;
                
                double angle = Math.atan2(diff.z, diff.x) + rotationAngle;
                Vec3 motion = new Vec3(
                    Math.cos(angle) * pullStrength,
                    pullStrength * (1.2 + efRating * 0.3),
                    Math.sin(angle) * pullStrength
                );
                
                entity.setDeltaMovement(entity.getDeltaMovement().add(motion));
                entity.hurtMarked = true;
                
                if (age % (25 - efRating * 3) == 0 && distance < radius * 0.5 * intensity) {
                    entity.hurt(level.damageSources().generic(), 
                        (float) ((2.0 + efRating * 1.5) * damageMultiplier * intensity));
                }
            }
        });
    }
    
    @Override
    protected void affectBlocks() {
        if (age % (12 - efRating) == 0 && intensity > 0.4) {
            int blocksToDestroy = 1 + efRating;
            
            for (int i = 0; i < blocksToDestroy; i++) {
                if (random.nextDouble() > blockDestructionChance * intensity) continue;
                
                double angle = random.nextDouble() * Math.PI * 2;
                double dist = random.nextDouble() * radius * 0.8 * intensity;
                
                BlockPos pos = new BlockPos(
                    (int) (position.x + Math.cos(angle) * dist),
                    (int) (position.y + random.nextDouble() * (height * 0.3)),
                    (int) (position.z + Math.sin(angle) * dist)
                );
                
                float hardness = level.getBlockState(pos).getDestroySpeed(level, pos);
                float maxHardness = 1.0f + (efRating * 1.5f);
                
                if (hardness < maxHardness && hardness >= 0 && !level.getBlockState(pos).isAir()) {
                    level.destroyBlock(pos, true);
                }
            }
        }
    }
    
    @Override
    protected void spawnParticles() {
        int particleCount = 30 + (efRating * 15);
        
        for (int i = 0; i < particleCount; i++) {
            double spiralHeight = random.nextDouble() * height;
            double spiralRadius = (spiralHeight / height) * radius * intensity;
            double angle = rotationAngle + random.nextDouble() * Math.PI * 2;
            
            double x = position.x + Math.cos(angle) * spiralRadius;
            double y = position.y + spiralHeight;
            double z = position.z + Math.sin(angle) * spiralRadius;
            
            level.sendParticles(ParticleTypes.CLOUD, x, y, z, 1, 0.1, 0.1, 0.1, 0.05);
            
            if (efRating >= 3 && random.nextDouble() < 0.3) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 1, 0.1, 0.1, 0.1, 0.03);
            }
        }
        
        if (age % (50 - efRating * 5) == 0) {
            level.playSound(null, new BlockPos((int) position.x, (int) position.y, (int) position.z),
                SoundEvents.WIND_CHARGE_THROW, SoundSource.WEATHER, 
                1.0f + (efRating * 0.3f), 0.5f - (efRating * 0.05f));
        }
    }
    
    public int getEFRating() {
        return efRating;
    }
}
