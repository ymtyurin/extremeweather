package com.extremeweather.weather;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

public class HailstormEvent extends WeatherEvent {
    private Random random;
    
    public HailstormEvent(ServerLevel level, Vec3 position, int maxAge) {
        super(level, position, maxAge, 50.0);
        this.random = new Random();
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
        
        position = position.add(
            (random.nextDouble() - 0.5) * 0.3,
            0,
            (random.nextDouble() - 0.5) * 0.3
        );
    }
    
    @Override
    protected void affectEntities() {
        getEntitiesInRadius().forEach(entity -> {
            Vec3 entityPos = entity.position();
            double distance = position.subtract(entityPos).length();
            
            if (distance < radius * intensity && random.nextDouble() < 0.05) {
                entity.hurt(level.damageSources().generic(), (float) (3.0 * intensity));
            }
        });
    }
    
    @Override
    protected void affectBlocks() {
        // Spawn falling ice blocks as hail
        if (age % 5 == 0 && intensity > 0.4) {
            int hailCount = (int) (5 * intensity);
            
            for (int i = 0; i < hailCount; i++) {
                double angle = random.nextDouble() * Math.PI * 2;
                double dist = random.nextDouble() * radius * intensity;
                
                BlockPos pos = new BlockPos(
                    (int) (position.x + Math.cos(angle) * dist),
                    (int) (position.y + 40),
                    (int) (position.z + Math.sin(angle) * dist)
                );
                
                FallingBlockEntity hail = FallingBlockEntity.fall(level, pos, Blocks.ICE.defaultBlockState());
                hail.setHurtsEntities(4.0f, 20);
            }
        }
        
        // Damage weak blocks
        if (age % 15 == 0) {
            for (int i = 0; i < 5; i++) {
                double angle = random.nextDouble() * Math.PI * 2;
                double dist = random.nextDouble() * radius * intensity;
                
                BlockPos pos = new BlockPos(
                    (int) (position.x + Math.cos(angle) * dist),
                    (int) position.y,
                    (int) (position.z + Math.sin(angle) * dist)
                );
                
                pos = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, pos);
                
                if (level.getBlockState(pos).getDestroySpeed(level, pos) < 1.0f && 
                    !level.getBlockState(pos).isAir()) {
                    level.destroyBlock(pos, false);
                }
            }
        }
    }
    
    @Override
    protected void spawnParticles() {
        // Hail particles
        for (int i = 0; i < 80; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = random.nextDouble() * radius * intensity;
            
            double x = position.x + Math.cos(angle) * dist;
            double y = position.y + 45 + random.nextDouble() * 15;
            double z = position.z + Math.sin(angle) * dist;
            
            level.sendParticles(ParticleTypes.ITEM_SNOWBALL, x, y, z, 1,
                (random.nextDouble() - 0.5) * 0.3, -1.5, (random.nextDouble() - 0.5) * 0.3, 0.5);
        }
        
        // Storm clouds
        for (int i = 0; i < 40; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = random.nextDouble() * radius * intensity;
            
            double x = position.x + Math.cos(angle) * dist;
            double y = position.y + 50 + random.nextDouble() * 20;
            double z = position.z + Math.sin(angle) * dist;
            
            level.sendParticles(ParticleTypes.CLOUD, x, y, z, 1, 0.1, 0, 0.1, 0.05);
        }
        
        if (age % 30 == 0) {
            level.playSound(null, new BlockPos((int) position.x, (int) position.y, (int) position.z),
                SoundEvents.GLASS_BREAK, SoundSource.WEATHER, 1.5f, 0.8f);
        }
    }
}
