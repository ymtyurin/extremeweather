package com.extremeweather.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

public class ThermometerItem extends Item {
    public ThermometerItem(Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide()) {
            var biome = level.getBiome(player.blockPosition());
            float temp = biome.value().getBaseTemperature();
            
            // Convert to Celsius (approximate)
            float celsius = (temp * 25.0f) + 10.0f;
            float fahrenheit = (celsius * 9.0f / 5.0f) + 32.0f;
            
            String condition;
            if (celsius > 35) {
                condition = "§4EXTREME HEAT";
            } else if (celsius > 25) {
                condition = "§6HOT";
            } else if (celsius > 15) {
                condition = "§aMILD";
            } else if (celsius > 0) {
                condition = "§bCOOL";
            } else {
                condition = "§9FREEZING";
            }
            
            player.displayClientMessage(Component.literal(
                String.format("§b[Thermometer] §f%.1f°C (%.1f°F) - %s", celsius, fahrenheit, condition)
            ), false);
        }
        
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }
}
