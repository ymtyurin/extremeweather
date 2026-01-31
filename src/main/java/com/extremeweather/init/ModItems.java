package com.extremeweather.init;

import com.extremeweather.ExtremeWeatherMod;
import com.extremeweather.item.*;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ExtremeWeatherMod.MODID);
    
    public static final RegistryObject<Item> WEATHER_RADAR = ITEMS.register("weather_radar",
        () -> new WeatherRadarItem(new Item.Properties().stacksTo(1)));
    
    public static final RegistryObject<Item> NWS_TABLET = ITEMS.register("nws_tablet",
        () -> new NWSTabletItem(new Item.Properties().stacksTo(1)));
    
    public static final RegistryObject<Item> BAROMETER = ITEMS.register("barometer",
        () -> new BarometerItem(new Item.Properties().stacksTo(1)));
    
    public static final RegistryObject<Item> ANEMOMETER = ITEMS.register("anemometer",
        () -> new AnemometerItem(new Item.Properties().stacksTo(1)));
    
    public static final RegistryObject<Item> THERMOMETER = ITEMS.register("thermometer",
        () -> new ThermometerItem(new Item.Properties().stacksTo(1)));
}
