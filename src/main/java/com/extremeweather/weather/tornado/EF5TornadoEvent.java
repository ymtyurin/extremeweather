package com.extremeweather.weather.tornado;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class EF5TornadoEvent extends BaseTornadoEvent {
    public EF5TornadoEvent(ServerLevel level, Vec3 position) {
        super(level, position, 2000, 60.0, 120.0, 5);
    }
    
    @Override
    protected void setEFRatingStats() {
        this.damageMultiplier = 3.0;
        this.blockDestructionChance = 1.0;
    }
}
