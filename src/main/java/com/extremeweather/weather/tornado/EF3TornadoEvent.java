package com.extremeweather.weather.tornado;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class EF3TornadoEvent extends BaseTornadoEvent {
    public EF3TornadoEvent(ServerLevel level, Vec3 position) {
        super(level, position, 1400, 35.0, 75.0, 3);
    }
    
    @Override
    protected void setEFRatingStats() {
        this.damageMultiplier = 1.5;
        this.blockDestructionChance = 0.7;
    }
}
