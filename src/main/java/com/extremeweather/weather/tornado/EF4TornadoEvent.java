package com.extremeweather.weather.tornado;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class EF4TornadoEvent extends BaseTornadoEvent {
    public EF4TornadoEvent(ServerLevel level, Vec3 position) {
        super(level, position, 1600, 45.0, 90.0, 4);
    }
    
    @Override
    protected void setEFRatingStats() {
        this.damageMultiplier = 2.0;
        this.blockDestructionChance = 0.85;
    }
}
