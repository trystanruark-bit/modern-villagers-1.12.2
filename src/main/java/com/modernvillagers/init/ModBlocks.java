package com.modernvillagers.init;

import com.modernvillagers.ModernVillagersMod;
import com.modernvillagers.block.*;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = ModernVillagersMod.MODID)
public class ModBlocks {

    public static final List<Block> ALL_BLOCKS = new ArrayList<>();

    public static Block LECTERN;
    public static Block COMPOSTER;
    public static Block BARREL;
    public static Block SMOKER;
    public static Block BLAST_FURNACE;
    public static Block CARTOGRAPHY_TABLE;
    public static Block FLETCHING_TABLE;
    public static Block GRINDSTONE;
    public static Block LOOM;
    public static Block SMITHING_TABLE;
    public static Block STONECUTTER;
    public static Block BELL;

    private static boolean initialized = false;

    public static void init() {
        if (initialized) return;
        initialized = true;

        LECTERN = register(new BlockLectern());
        COMPOSTER = register(new BlockComposter());
        BARREL = register(new BlockBarrel());
        SMOKER = register(new BlockFastFurnace("smoker", true));
        BLAST_FURNACE = register(new BlockFastFurnace("blast_furnace", false));
        CARTOGRAPHY_TABLE = register(new BlockGuiWorkstation("cartography_table", Material.WOOD, SoundType.WOOD, 2.5F, ModGuiHandler.GUI_CARTOGRAPHY));
        FLETCHING_TABLE = register(new BlockWorkstationBase("fletching_table", Material.WOOD, SoundType.WOOD, 2.5F));
        GRINDSTONE = register(new BlockGuiWorkstation("grindstone", Material.ROCK, SoundType.STONE, 2.0F, ModGuiHandler.GUI_GRINDSTONE, true, false));
        LOOM = register(new BlockGuiWorkstation("loom", Material.WOOD, SoundType.WOOD, 2.5F, ModGuiHandler.GUI_LOOM));
        SMITHING_TABLE = register(new BlockGuiWorkstation("smithing_table", Material.WOOD, SoundType.WOOD, 2.5F, ModGuiHandler.GUI_SMITHING));
        STONECUTTER = register(new BlockGuiWorkstation("stonecutter", Material.ROCK, SoundType.STONE, 3.5F, ModGuiHandler.GUI_STONECUTTER, true, true));
        BELL = register(new BlockBell());
    }

    private static Block register(Block block) {
        ALL_BLOCKS.add(block);
        return block;
    }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        init();
        for (Block block : ALL_BLOCKS) {
            event.getRegistry().register(block);
        }
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        init();
        for (Block block : ALL_BLOCKS) {
            ItemBlock itemBlock = new ItemBlock(block);
            itemBlock.setRegistryName(block.getRegistryName());
            event.getRegistry().register(itemBlock);
        }
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        for (Block block : ALL_BLOCKS) {
            Item item = Item.getItemFromBlock(block);
            ModelLoader.setCustomModelResourceLocation(
                item, 0,
                new ModelResourceLocation(block.getRegistryName(), "inventory")
            );
        }
    }
}
