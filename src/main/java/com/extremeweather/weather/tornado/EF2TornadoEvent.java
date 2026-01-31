package com.extremeweather.weather.tornado;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class EF2TornadoEvent extends BaseTornadoEvent {
    public EF2TornadoEvent(ServerLevel level, Vec3 position) {
        super(level, position, 1200, 25.0, 60.0, 2);
    }
    
    @Override
    protected void setEFRatingStats() {
        this.damageMultiplier = 1.0;
        this.blockDestructionChance = 0.55;
    }
}
