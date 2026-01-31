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

public class FreezeStormEvent extends WeatherEvent {
    private Random random;
    
    public FreezeStormEvent(ServerLevel level, Vec3 position, int maxAge) {
        super(level, position, maxAge, 45.0);
        this.random = new Random();
    }
    
    @Override
    protected void updateIntensity() {
        double ageRatio = (double) age / maxAge;
        if (ageRatio < 0.3) {
            intensity = ageRatio / 0.3;
        } else if (ageRatio > 0.7) {
            intensity = (1.0 - ageRatio) / 0.3;
        } else {
            intensity = 1.0;
        }
        
        // Freeze storm moves slowly
        position = position.add(
            (random.nextDouble() - 0.5) * 0.2,
            0,
            (random.nextDouble() - 0.5) * 0.2
        );
    }
    
    @Override
    protected void affectEntities() {
        getEntitiesInRadius().forEach(entity -> {
            Vec3 entityPos = entity.position();
            double distance = position.subtract(entityPos).length();
            
            if (distance < radius * intensity) {
                // Apply slowness and damage
                if (entity instanceof LivingEntity livingEntity) {
                    livingEntity.addEffect(new MobEffectInstance(
                        MobEffects.MOVEMENT_SLOWDOWN, 
                        100, 
                        (int) (2 * intensity)
                    ));
                    
                    // Freezing damage
                    if (age % 40 == 0) {
                        livingEntity.hurt(level.damageSources().freeze(), (float) (3.0 * intensity));
                        livingEntity.setTicksFrozen(Math.min(livingEntity.getTicksFrozen() + 100, 300));
                    }
                }
                
                // Slow down movement
                double slowFactor = 0.9 - (0.3 * intensity);
                entity.setDeltaMovement(entity.getDeltaMovement().scale(slowFactor));
            }
        });
    }
    
    @Override
    protected void affectBlocks() {
        if (age % 10 == 0) {
            for (int i = 0; i < (int) (8 * intensity); i++) {
                double angle = random.nextDouble() * Math.PI * 2;
                double dist = random.nextDouble() * radius * intensity;
                
                BlockPos pos = new BlockPos(
                    (int) (position.x + Math.cos(angle) * dist),
                    (int) (position.y + random.nextDouble() * 5),
                    (int) (position.z + Math.sin(angle) * dist)
                );
                
                // Freeze water
                if (level.getBlockState(pos).is(Blocks.WATER)) {
                    level.setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState());
                }
                
                // Turn lava to obsidian
                if (level.getBlockState(pos).is(Blocks.LAVA)) {
                    level.setBlockAndUpdate(pos, Blocks.OBSIDIAN.defaultBlockState());
                }
                
                // Place snow on top of blocks
                BlockPos above = pos.above();
                if (level.getBlockState(above).isAir() && 
                    level.getBlockState(pos).isSolid() && 
                    random.nextDouble() < 0.3 * intensity) {
                    level.setBlockAndUpdate(above, Blocks.SNOW.defaultBlockState());
                }
            }
        }
    }
    
    @Override
    protected void spawnParticles() {
        // Snowflakes
        for (int i = 0; i < 80; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = random.nextDouble() * radius * intensity;
            
            double x = position.x + Math.cos(angle) * dist;
            double y = position.y + 30 + random.nextDouble() * 20;
            double z = position.z + Math.sin(angle) * dist;
            
            level.sendParticles(ParticleTypes.SNOWFLAKE, x, y, z, 1,
                (random.nextDouble() - 0.5) * 0.2, -0.5, (random.nextDouble() - 0.5) * 0.2, 0.1);
        }
        
        // Ice crystals
        for (int i = 0; i < 40; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = random.nextDouble() * radius * intensity;
            
            double x = position.x + Math.cos(angle) * dist;
            double y = position.y + random.nextDouble() * 25;
            double z = position.z + Math.sin(angle) * dist;
            
            level.sendParticles(ParticleTypes.ITEM_SNOWBALL, x, y, z, 1,
                0, 0, 0, 0.05);
        }
        
        // Cold mist at ground level
        for (int i = 0; i < 30; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = random.nextDouble() * radius * intensity;
            
            double x = position.x + Math.cos(angle) * dist;
            double y = position.y + 1;
            double z = position.z + Math.sin(angle) * dist;
            
            level.sendParticles(ParticleTypes.WHITE_SMOKE, x, y, z, 1,
                0, 0.1, 0, 0.02);
        }
        
        if (age % 80 == 0) {
            level.playSound(null, new BlockPos((int) position.x, (int) position.y, (int) position.z),
                SoundEvents.POWDER_SNOW_STEP, SoundSource.WEATHER, 2.0f, 0.5f);
        }
    }
}
