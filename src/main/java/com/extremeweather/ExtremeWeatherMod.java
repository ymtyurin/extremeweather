package com.extremeweather;

import com.extremeweather.init.ModBlocks;
import com.extremeweather.init.ModItems;
import com.extremeweather.weather.WeatherEventManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ExtremeWeatherMod.MODID)
public class ExtremeWeatherMod {
    public static final String MODID = "extremeweather";
    
    public ExtremeWeatherMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::commonSetup);
        
        ModItems.ITEMS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        
        MinecraftForge.EVENT_BUS.register(this);
    }
    
    private void commonSetup(final FMLCommonSetupEvent event) {
        System.out.println("Extreme Weather Mod initialized!");
        System.out.println("Features: EF0-EF5 Tornadoes, Hurricanes, Supercells, Blizzards, Dust Storms, Hailstorms");
    }
    
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            WeatherEventManager.tick(event.getServer());
        }
    }
}
