package com.extremeweather.weather;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

public class DustStormEvent extends WeatherEvent {
    private Vec3 windDirection;
    private Random random;
    
    public DustStormEvent(ServerLevel level, Vec3 position, int maxAge) {
        super(level, position, maxAge, 70.0);
        this.random = new Random();
        double angle = random.nextDouble() * Math.PI * 2;
        this.windDirection = new Vec3(Math.cos(angle), 0, Math.sin(angle));
    }
    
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
        
        position = position.add(windDirection.scale(0.6));
    }
    
    @Override
    protected void affectEntities() {
        getEntitiesInRadius().forEach(entity -> {
            Vec3 entityPos = entity.position();
            double distance = position.subtract(entityPos).length();
            
            if (distance < radius * intensity) {
                double windStrength = (1.0 - distance / radius) * 0.45 * intensity;
                entity.setDeltaMovement(entity.getDeltaMovement().add(
                    windDirection.x * windStrength,
                    0,
                    windDirection.z * windStrength
                ));
                
                if (entity instanceof LivingEntity livingEntity) {
                    livingEntity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 1));
                    livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                    
                    if (age % 40 == 0) {
                        livingEntity.hurt(level.damageSources().generic(), (float) (1.5 * intensity));
                    }
                }
            }
        });
    }
    
    @Override
    protected void affectBlocks() {
        if (age % 12 == 0 && intensity > 0.5) {
            for (int i = 0; i < 3; i++) {
                double angle = random.nextDouble() * Math.PI * 2;
                double dist = random.nextDouble() * radius * 0.5 * intensity;
                
                BlockPos pos = new BlockPos(
                    (int) (position.x + Math.cos(angle) * dist),
                    (int) (position.y + random.nextDouble() * 10),
                    (int) (position.z + Math.sin(angle) * dist)
                );
                
                if (level.getBlockState(pos).getDestroySpeed(level, pos) < 0.8f && 
                    !level.getBlockState(pos).isAir()) {
                    level.destroyBlock(pos, true);
                }
            }
        }
    }
    
    @Override
    protected void spawnParticles() {
        // Dense dust clouds
        for (int i = 0; i < 100; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = random.nextDouble() * radius * intensity;
            
            double x = position.x + Math.cos(angle) * dist;
            double y = position.y + random.nextDouble() * 25;
            double z = position.z + Math.sin(angle) * dist;
            
            level.sendParticles(ParticleTypes.POOF, x, y, z, 1,
                windDirection.x * 0.6, 0.1, windDirection.z * 0.6, 0.4);
        }
        
        // Sand particles
        for (int i = 0; i < 60; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = random.nextDouble() * radius * intensity;
            
            double x = position.x + Math.cos(angle) * dist;
            double y = position.y + random.nextDouble() * 15;
            double z = position.z + Math.sin(angle) * dist;
            
            level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 1,
                windDirection.x * 0.8, 0.05, windDirection.z * 0.8, 0.3);
        }
        
        if (age % 60 == 0) {
            level.playSound(null, new BlockPos((int) position.x, (int) position.y, (int) position.z),
                SoundEvents.WIND_CHARGE_THROW, SoundSource.WEATHER, 2.5f, 0.6f);
        }
    }
}
