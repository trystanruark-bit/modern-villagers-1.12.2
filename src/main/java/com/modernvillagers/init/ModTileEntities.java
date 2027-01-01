package com.modernvillagers.init;

import com.modernvillagers.ModernVillagersMod;
import com.modernvillagers.block.TileEntityBarrel;
import com.modernvillagers.block.TileEntityBell;
import com.modernvillagers.block.TileEntityFastFurnace;
import com.modernvillagers.block.TileEntityLectern;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;

public class ModTileEntities {

    public static void registerTileEntities() {
        GameRegistry.registerTileEntity(TileEntityBarrel.class, new ResourceLocation(ModernVillagersMod.MODID, "barrel"));
        GameRegistry.registerTileEntity(TileEntityFastFurnace.class, new ResourceLocation(ModernVillagersMod.MODID, "fast_furnace"));
        GameRegistry.registerTileEntity(TileEntityLectern.class, new ResourceLocation(ModernVillagersMod.MODID, "lectern"));
        GameRegistry.registerTileEntity(TileEntityBell.class, new ResourceLocation(ModernVillagersMod.MODID, "bell"));
    }
}
