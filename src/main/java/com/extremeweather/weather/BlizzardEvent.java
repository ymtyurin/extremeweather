package com.extremeweather.weather;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

public class BlizzardEvent extends WeatherEvent {
    private Vec3 windDirection;
    private Random random;
    
    public BlizzardEvent(ServerLevel level, Vec3 position, int maxAge) {
        super(level, position, maxAge, 60.0);
        this.random = new Random();
        double angle = random.nextDouble() * Math.PI * 2;
        this.windDirection = new Vec3(Math.cos(angle), 0, Math.sin(angle));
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
        
        position = position.add(windDirection.scale(0.5));
    }
    
    @Override
    protected void affectEntities() {
        getEntitiesInRadius().forEach(entity -> {
            Vec3 entityPos = entity.position();
            double distance = position.subtract(entityPos).length();
            
            if (distance < radius * intensity) {
                // Strong wind push
                double windStrength = (1.0 - distance / radius) * 0.5 * intensity;
                entity.setDeltaMovement(entity.getDeltaMovement().add(
                    windDirection.x * windStrength,
                    0,
                    windDirection.z * windStrength
                ));
                
                if (entity instanceof LivingEntity livingEntity) {
                    livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
                    livingEntity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                    
                    if (age % 50 == 0) {
                        livingEntity.hurt(level.damageSources().freeze(), (float) (2.5 * intensity));
                        livingEntity.setTicksFrozen(Math.min(livingEntity.getTicksFrozen() + 120, 350));
                    }
                }
            }
        });
    }
    
    @Override
    protected void affectBlocks() {
        if (age % 8 == 0) {
            for (int i = 0; i < (int) (12 * intensity); i++) {
                double angle = random.nextDouble() * Math.PI * 2;
                double dist = random.nextDouble() * radius * intensity;
                
                BlockPos pos = new BlockPos(
                    (int) (position.x + Math.cos(angle) * dist),
                    (int) (position.y + random.nextDouble() * 5),
                    (int) (position.z + Math.sin(angle) * dist)
                );
                
                if (level.getBlockState(pos).is(Blocks.WATER)) {
                    level.setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState());
                }
                
                BlockPos above = pos.above();
                if (level.getBlockState(above).isAir() && level.getBlockState(pos).isSolid() 
                    && random.nextDouble() < 0.4 * intensity) {
                    level.setBlockAndUpdate(above, Blocks.SNOW.defaultBlockState());
                }
            }
        }
    }
    
    @Override
    protected void spawnParticles() {
        // Heavy snow
        for (int i = 0; i < 120; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = random.nextDouble() * radius * intensity;
            
            double x = position.x + Math.cos(angle) * dist;
            double y = position.y + 30 + random.nextDouble() * 20;
            double z = position.z + Math.sin(angle) * dist;
            
            level.sendParticles(ParticleTypes.SNOWFLAKE, x, y, z, 1,
                windDirection.x * 0.8, -0.8, windDirection.z * 0.8, 0.2);
        }
        
        // Whiteout effect
        for (int i = 0; i < 80; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = random.nextDouble() * radius * intensity;
            
            double x = position.x + Math.cos(angle) * dist;
            double y = position.y + random.nextDouble() * 30;
            double z = position.z + Math.sin(angle) * dist;
            
            level.sendParticles(ParticleTypes.WHITE_SMOKE, x, y, z, 1,
                windDirection.x * 0.5, 0, windDirection.z * 0.5, 0.15);
        }
        
        if (age % 70 == 0) {
            level.playSound(null, new BlockPos((int) position.x, (int) position.y, (int) position.z),
                SoundEvents.WIND_CHARGE_THROW, SoundSource.WEATHER, 3.0f, 0.3f);
        }
    }
}
