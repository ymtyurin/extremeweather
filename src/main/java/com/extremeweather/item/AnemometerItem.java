package com.extremeweather.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class AnemometerItem extends Item {
    public AnemometerItem(Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            Vec3 velocity = player.getDeltaMovement();
            double windSpeed = velocity.horizontalDistance() * 20.0; // Convert to blocks/sec
            
            if (level.isThundering()) {
                windSpeed += 10.0 + Math.random() * 15.0;
            } else if (level.isRaining()) {
                windSpeed += 3.0 + Math.random() * 5.0;
            }
            
            String condition;
            if (windSpeed > 40) {
                condition = "§4HURRICANE FORCE";
            } else if (windSpeed > 25) {
                condition = "§cSTORM FORCE";
            } else if (windSpeed > 15) {
                condition = "§6STRONG WINDS";
            } else if (windSpeed > 5) {
                condition = "§eMODERATE";
            } else {
                condition = "§aCALM";
            }
            
            player.displayClientMessage(Component.literal(
                String.format("§b[Anemometer] §f%.1f m/s - %s", windSpeed, condition)
            ), false);
        }
        
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }
}
