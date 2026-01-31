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

public class HurricaneEvent extends WeatherEvent {
    private Random random;
    private double rotationAngle;
    private double eyeRadius;
    
    public HurricaneEvent(ServerLevel level, Vec3 position, int maxAge) {
        super(level, position, maxAge, 150.0); // Massive radius
        this.random = new Random();
        this.rotationAngle = 0.0;
        this.eyeRadius = 20.0; // Calm eye in the center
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
        
        // Hurricane moves slowly
        position = position.add(
            (random.nextDouble() - 0.5) * 0.15,
            0,
            (random.nextDouble() - 0.5) * 0.15
        );
        
        rotationAngle += 0.03; // Slow rotation
    }
    
    @Override
    protected void affectEntities() {
        getEntitiesInRadius().forEach(entity -> {
            Vec3 entityPos = entity.position();
            Vec3 diff = position.subtract(entityPos);
            double distance = diff.length();
            
            // Eye is calm
            if (distance < eyeRadius) {
                return;
            }
            
            if (distance < radius * intensity) {
                // Spiral inward motion
                double angle = Math.atan2(diff.z, diff.x) + rotationAngle;
                double windStrength = (1.0 - distance / radius) * 0.4 * intensity;
                
                // Stronger near eyewall
                if (distance < eyeRadius * 2) {
                    windStrength *= 2.0;
                }
                
                Vec3 motion = new Vec3(
                    Math.cos(angle) * windStrength,
                    windStrength * 0.5,
                    Math.sin(angle) * windStrength
                );
                
                entity.setDeltaMovement(entity.getDeltaMovement().add(motion));
                entity.hurtMarked = true;
                
                if (age % 40 == 0 && distance < radius * 0.6 * intensity) {
                    entity.hurt(level.damageSources().generic(), (float) (3.0 * intensity));
                }
            }
        });
    }
    
    @Override
    protected void affectBlocks() {
        // Lightning in outer bands
        if (age % 80 == 0 && intensity > 0.5) {
            for (int i = 0; i < 5; i++) {
                double angle = random.nextDouble() * Math.PI * 2;
                double dist = eyeRadius + random.nextDouble() * (radius - eyeRadius) * intensity;
                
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
        
        // Destroy blocks in eyewall and outer bands
        if (age % 15 == 0 && intensity > 0.6) {
            for (int i = 0; i < 10; i++) {
                double angle = random.nextDouble() * Math.PI * 2;
                double dist = eyeRadius + random.nextDouble() * (radius - eyeRadius) * intensity;
                
                BlockPos pos = new BlockPos(
                    (int) (position.x + Math.cos(angle) * dist),
                    (int) (position.y + random.nextDouble() * 20),
                    (int) (position.z + Math.sin(angle) * dist)
                );
                
                float hardness = level.getBlockState(pos).getDestroySpeed(level, pos);
                if (hardness < 4.0f && hardness >= 0 && !level.getBlockState(pos).isAir()) {
                    level.destroyBlock(pos, true);
                }
            }
        }
    }
    
    @Override
    protected void spawnParticles() {
        // Massive spiral cloud bands
        for (int i = 0; i < 150; i++) {
            double spiralDist = eyeRadius + random.nextDouble() * (radius - eyeRadius) * intensity;
            double spiralAngle = rotationAngle + (spiralDist / radius) * Math.PI * 4;
            
            double x = position.x + Math.cos(spiralAngle) * spiralDist;
            double y = position.y + 40 + random.nextDouble() * 40;
            double z = position.z + Math.sin(spiralAngle) * spiralDist;
            
            level.sendParticles(ParticleTypes.CLOUD, x, y, z, 1, 0.2, 0.2, 0.2, 0.1);
        }
        
        // Heavy rain
        for (int i = 0; i < 200; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dist = eyeRadius + random.nextDouble() * (radius - eyeRadius) * intensity;
            
            double x = position.x + Math.cos(angle) * dist;
            double y = position.y + 50 + random.nextDouble() * 30;
            double z = position.z + Math.sin(angle) * dist;
            
            level.sendParticles(ParticleTypes.RAIN, x, y, z, 1, 0, -2, 0, 0.8);
        }
        
        if (age % 100 == 0) {
            level.playSound(null, new BlockPos((int) position.x, (int) position.y, (int) position.z),
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 5.0f, 0.8f);
        }
    }
}
