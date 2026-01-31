package com.extremeweather.init;

import com.extremeweather.ExtremeWeatherMod;
import com.extremeweather.block.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ExtremeWeatherMod.MODID);
    
    public static final RegistryObject<Block> REINFORCED_BUNKER = BLOCKS.register("reinforced_bunker",
        () -> new BunkerBlock(BlockBehaviour.Properties.of()
            .strength(50.0f, 1200.0f)
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()));
    
    public static final RegistryObject<Block> SHELTER_DOOR = BLOCKS.register("shelter_door",
        () -> new ShelterDoorBlock(BlockBehaviour.Properties.of()
            .strength(30.0f, 600.0f)
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()
            .noOcclusion()));
}
