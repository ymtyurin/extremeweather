package com.extremeweather.weather;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public abstract class WeatherEvent {
    protected ServerLevel level;
    protected Vec3 position;
    protected int age;
    protected int maxAge;
    protected boolean active;
    protected double radius;
    protected double intensity;
    
    public WeatherEvent(ServerLevel level, Vec3 position, int maxAge, double radius) {
        this.level = level;
        this.position = position;
        this.maxAge = maxAge;
        this.radius = radius;
        this.age = 0;
        this.active = true;
        this.intensity = 1.0;
    }
    
    public void tick() {
        if (!active) return;
        
        age++;
        if (age >= maxAge) {
            active = false;
            return;
        }
        
        updateIntensity();
        affectEntities();
        affectBlocks();
        spawnParticles();
    }
    
    protected abstract void updateIntensity();
    protected abstract void affectEntities();
    protected abstract void affectBlocks();
    protected abstract void spawnParticles();
    
    protected List<Entity> getEntitiesInRadius() {
        AABB bounds = new AABB(
            position.x - radius, position.y - radius, position.z - radius,
            position.x + radius, position.y + radius, position.z + radius
        );
        return level.getEntities(null, bounds);
    }
    
    public boolean isActive() {
        return active;
    }
    
    public Vec3 getPosition() {
        return position;
    }
    
    public void setPosition(Vec3 position) {
        this.position = position;
    }
}
