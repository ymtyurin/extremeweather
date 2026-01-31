package com.extremeweather.weather;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

public class StormEvent extends WeatherEvent {
    private Random random;
    private int lightningTimer;
    
    public StormEvent(ServerLevel level, Vec3 position, int maxAge) {
        super(level, position, maxAge, 50.0);
        this.random = new Random();
        this.lightningTimer = 0;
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
        
        // Storm moves slowly
        position = position.add(
            (random.nextDouble() - 0.5) * 0.3,
            0,
            (random.nextDouble() - 0.5) * 0.3
        );
        
        lightningTimer++;
    }
    
    @Override
    protected void affectEntities() {
        getEntitiesInRadius().forEach(entity -> {
            Vec3 entityPos = entity.position();
            double distance = position.subtract(entityPos).length();
            
            if (distance < radius * intensity) {
                // Strong wind pushes entities
                Vec3 pushDir = entityPos.subtract(position).normalize();
                double pushStrength = (1.0 - distance / radius) * 0.15 * intensity;
                
                entity.setDeltaMovement(entity.getDeltaMovement().add(
                    pushDir.x * pushStrength,
                    0,
                    pushDir.z * pushStrength
                ));
                entity.hurtMarked = true;
            }
        });
    }
    
    @Override
    protected void affectBlocks() {
        // Spawn lightning
        if (lightningTimer >= 60 && intensity > 0.5) {
            lightningTimer = 0;
            
            for (int i = 0; i < (int) (3 * intensity); i++) {
                double angle = random.nextDouble() * Math.PI * 2;
                double dist = random.nextDouble() * radius * intensity;
                
                BlockPos strikePos = new BlockPos(
                    (int) (position.x + Math.cos(angle) * dist),
                    (int) position.y,
                    (int) (position.z + Math.sin(angle) * dist)
                );
                
                // Find ground level
                strikePos = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, strikePos);
                
                LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level);
                if (lightning != null) {
                    lightning.moveTo(Vec3.atBottomCenterOf(strikePos));
                    level.addFreshEntity(lightning);
                }
            }
        }
        
        // Heavy rain effect - occasionally put out fires
        if (age % 20 == 0) {
            for (int i = 0; i < 5; i++) {
                double angle = random.nextDouble() * Math.PI * 2;
                double dist = random.nextDouble() * radius * intensity;
                
                BlockPos pos = new BlockPos(
                    (int) (position.x + Math.cos(angle) * dist),
                    (int) (position.y + random.nextDouble() * 20),
                    (int) (position.z + Math.sin(angle) * dist)
                );
                
                if (level.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.FIRE)) {
                    level.removeBlock(pos, false);
                }
            }
        }
    }
    
    @Override
    protected void spawnParticles() {
        // Rain particles
        for (int i = 0; i < 100; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = random.nextDouble() * radius * intensity;
            
            double x = position.x + Math.cos(angle) * dist;
            double y = position.y + 40 + random.nextDouble() * 20;
            double z = position.z + Math.sin(angle) * dist;
            
            level.sendParticles(ParticleTypes.RAIN, x, y, z, 1,
                0, -1, 0, 0.5);
        }
        
        // Wind particles
        for (int i = 0; i < 20; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = random.nextDouble() * radius * intensity;
            
            double x = position.x + Math.cos(angle) * dist;
            double y = position.y + random.nextDouble() * 30;
            double z = position.z + Math.sin(angle) * dist;
            
            level.sendParticles(ParticleTypes.CLOUD, x, y, z, 1,
                Math.cos(angle) * 0.5, 0, Math.sin(angle) * 0.5, 0.2);
        }
        
        if (age % 60 == 0) {
            level.playSound(null, new BlockPos((int) position.x, (int) position.y, (int) position.z),
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 3.0f, 1.0f);
        }
    }
}
