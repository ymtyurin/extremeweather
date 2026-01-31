package com.extremeweather.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class BarometerItem extends Item {
    public BarometerItem(Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            float pressure = 1013.25f; // Base pressure
            
            if (level.isThundering()) {
                pressure -= 50.0f;
            } else if (level.isRaining()) {
                pressure -= 20.0f;
            }
            
            // Altitude adjustment
            pressure -= (player.getY() - 64) * 0.12f;
            
            String condition;
            if (pressure < 980) {
                condition = "§4SEVERE STORM";
            } else if (pressure < 1000) {
                condition = "§cSTORMY";
            } else if (pressure < 1020) {
                condition = "§eFAIR";
            } else {
                condition = "§aCLEAR";
            }
            
            player.displayClientMessage(Component.literal(
                String.format("§b[Barometer] §f%.1f hPa - %s", pressure, condition)
            ), false);
        }
        
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }
}
