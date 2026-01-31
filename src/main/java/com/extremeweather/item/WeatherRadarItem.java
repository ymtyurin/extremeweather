package com.extremeweather.item;

import com.extremeweather.weather.WeatherEventManager;
import com.extremeweather.weather.WeatherEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class WeatherRadarItem extends Item {
    public WeatherRadarItem(Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            var events = WeatherEventManager.getActiveEvents();
            
            if (events.isEmpty()) {
                player.displayClientMessage(Component.literal("§a[RADAR] No severe weather detected"), false);
            } else {
                player.displayClientMessage(Component.literal("§c[RADAR] §l" + events.size() + " ACTIVE WEATHER EVENT(S)"), false);
                
                for (WeatherEvent event : events) {
                    Vec3 pos = event.getPosition();
                    Vec3 playerPos = player.position();
                    double distance = pos.subtract(playerPos).length();
                    
                    String eventType = event.getClass().getSimpleName().replace("Event", "");
                    String direction = getDirection(playerPos, pos);
                    
                    player.displayClientMessage(Component.literal(
                        String.format("§e%s §r%.0fm %s", eventType, distance, direction)
                    ), false);
                }
            }
        }
        
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }
    
    private String getDirection(Vec3 from, Vec3 to) {
        double dx = to.x - from.x;
        double dz = to.z - from.z;
        double angle = Math.toDegrees(Math.atan2(dz, dx));
        
        if (angle < 0) angle += 360;
        
        if (angle >= 337.5 || angle < 22.5) return "E";
        if (angle >= 22.5 && angle < 67.5) return "SE";
        if (angle >= 67.5 && angle < 112.5) return "S";
        if (angle >= 112.5 && angle < 157.5) return "SW";
        if (angle >= 157.5 && angle < 202.5) return "W";
        if (angle >= 202.5 && angle < 247.5) return "NW";
        if (angle >= 247.5 && angle < 292.5) return "N";
        return "NE";
    }
}
