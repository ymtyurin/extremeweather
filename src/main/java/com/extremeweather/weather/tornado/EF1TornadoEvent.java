package com.extremeweather.weather.tornado;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class EF1TornadoEvent extends BaseTornadoEvent {
    public EF1TornadoEvent(ServerLevel level, Vec3 position) {
        super(level, position, 1000, 20.0, 50.0, 1);
    }
    
    @Override
    protected void setEFRatingStats() {
        this.damageMultiplier = 0.7;
        this.blockDestructionChance = 0.4;
    }
}
