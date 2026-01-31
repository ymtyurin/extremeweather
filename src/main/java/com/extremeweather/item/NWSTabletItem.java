package com.extremeweather.item;

import com.extremeweather.weather.WeatherEventManager;
import com.extremeweather.weather.WeatherEvent;
import com.extremeweather.weather.tornado.*;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class NWSTabletItem extends Item {
    public NWSTabletItem(Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            var events = WeatherEventManager.getActiveEvents();
            Vec3 playerPos = player.position();
            
            boolean hasWarnings = false;
            
            for (WeatherEvent event : events) {
                Vec3 eventPos = event.getPosition();
                double distance = eventPos.subtract(playerPos).length();
                
                // Only warn if within 500 blocks
                if (distance < 500) {
                    hasWarnings = true;
                    String warning = generateWarning(event, distance);
                    player.displayClientMessage(Component.literal(warning), false);
                    
                    // Play alarm sound
                    level.playSound(null, player.blockPosition(), 
                        SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1.0f, 0.5f);
                }
            }
            
            if (!hasWarnings) {
                player.displayClientMessage(Component.literal("§a[NWS] No active warnings in your area"), false);
            }
        }
        
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }
    
    private String generateWarning(WeatherEvent event, double distance) {
        String eventType = event.getClass().getSimpleName().replace("Event", "");
        String severity = "§c";
        String warningType = "WARNING";
        
        if (event instanceof BaseTornadoEvent tornado) {
            int ef = tornado.getEFRating();
            if (ef >= 4) {
                severity = "§4§l";
                warningType = "TORNADO EMERGENCY";
            } else if (ef >= 2) {
                severity = "§c§l";
                warningType = "TORNADO WARNING - PDS";
            } else {
                severity = "§6";
                warningType = "TORNADO WARNING";
            }
            eventType = "EF" + ef + " Tornado";
        } else if (eventType.contains("Hurricane")) {
            severity = "§4§l";
            warningType = "HURRICANE WARNING";
        } else if (eventType.contains("Supercell")) {
            severity = "§c";
            warningType = "SEVERE THUNDERSTORM WARNING";
        }
        
        return String.format("%s[NWS] %s§r\n§f%s detected %.0fm away\n§eTAKE SHELTER IMMEDIATELY!", 
            severity, warningType, eventType, distance);
    }
}
