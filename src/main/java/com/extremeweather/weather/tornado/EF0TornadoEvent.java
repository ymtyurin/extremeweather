package com.extremeweather.weather.tornado;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class EF0TornadoEvent extends BaseTornadoEvent {
    public EF0TornadoEvent(ServerLevel level, Vec3 position) {
        super(level, position, 800, 15.0, 40.0, 0);
    }
    
    @Override
    protected void setEFRatingStats() {
        this.damageMultiplier = 0.5;
        this.blockDestructionChance = 0.3;
    }
}
