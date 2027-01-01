package com.modernvillagers.world.village;

import com.modernvillagers.villager.VillagerBiomeType;
import net.minecraft.block.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;

/**
 * Authentic 1.14+ block palettes for all 5 Overworld village biome types:
 * Plains, Desert, Savanna, Taiga, and Snowy.
 */
public class VillagePalette {

    public enum Style {
        PLAINS, DESERT, SAVANNA, TAIGA, SNOWY
    }

    public final Style style;
    public final VillagerBiomeType villagerBiome;
    public final boolean flatRoof; // Desert uses flat terraced sandstone roofs with parapets

    public final IBlockState foundation;
    public final IBlockState wallPrimary;
    public final IBlockState wallAccent;
    public final IBlockState pillar;
    public final IBlockState floor;
    public final IBlockState roofStairs;
    public final IBlockState roofSlab;
    public final IBlockState roofBlock;
    public final IBlockState pathBlock;
    public final IBlockState fence;
    public final Block doorBlock;
    public final IBlockState carpet;
    public final IBlockState stainedGlass;
    public final IBlockState lampHead;
    public final IBlockState awningA;
    public final IBlockState awningB;

    private VillagePalette(Style style, VillagerBiomeType vb, boolean flatRoof,
                           IBlockState foundation, IBlockState wallPrimary, IBlockState wallAccent,
                           IBlockState pillar, IBlockState floor,
                           IBlockState roofStairs, IBlockState roofSlab, IBlockState roofBlock,
                           IBlockState pathBlock, IBlockState fence, Block doorBlock,
                           IBlockState carpet, IBlockState stainedGlass, IBlockState lampHead,
                           IBlockState awningA, IBlockState awningB) {
        this.style = style;
        this.villagerBiome = vb;
        this.flatRoof = flatRoof;
        this.foundation = foundation;
        this.wallPrimary = wallPrimary;
        this.wallAccent = wallAccent;
        this.pillar = pillar;
        this.floor = floor;
        this.roofStairs = roofStairs;
        this.roofSlab = roofSlab;
        this.roofBlock = roofBlock;
        this.pathBlock = pathBlock;
        this.fence = fence;
        this.doorBlock = doorBlock;
        this.carpet = carpet;
        this.stainedGlass = stainedGlass;
        this.lampHead = lampHead;
        this.awningA = awningA;
        this.awningB = awningB;
    }

    public static final VillagePalette PLAINS = new VillagePalette(
        Style.PLAINS, VillagerBiomeType.PLAINS, false,
        Blocks.COBBLESTONE.getDefaultState(),
        Blocks.PLANKS.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.OAK),
        Blocks.COBBLESTONE.getDefaultState(),
        Blocks.LOG.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.OAK),
        Blocks.PLANKS.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.OAK),
        Blocks.OAK_STAIRS.getDefaultState(),
        Blocks.WOODEN_SLAB.getDefaultState().withProperty(BlockWoodSlab.VARIANT, BlockPlanks.EnumType.OAK),
        Blocks.PLANKS.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.OAK),
        Blocks.GRASS_PATH.getDefaultState(),
        Blocks.OAK_FENCE.getDefaultState(),
        Blocks.OAK_DOOR,
        Blocks.CARPET.getDefaultState().withProperty(BlockCarpet.COLOR, EnumDyeColor.YELLOW),
        Blocks.STAINED_GLASS_PANE.getDefaultState().withProperty(BlockStainedGlassPane.COLOR, EnumDyeColor.YELLOW),
        Blocks.WOOL.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.BLACK),
        Blocks.WOOL.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.WHITE),
        Blocks.WOOL.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.YELLOW)
    );

    public static final VillagePalette DESERT = new VillagePalette(
        Style.DESERT, VillagerBiomeType.DESERT, true,
        Blocks.SANDSTONE.getDefaultState().withProperty(BlockSandStone.TYPE, BlockSandStone.EnumType.DEFAULT),
        Blocks.SANDSTONE.getDefaultState().withProperty(BlockSandStone.TYPE, BlockSandStone.EnumType.SMOOTH),
        Blocks.SANDSTONE.getDefaultState().withProperty(BlockSandStone.TYPE, BlockSandStone.EnumType.CHISELED),
        Blocks.SANDSTONE.getDefaultState().withProperty(BlockSandStone.TYPE, BlockSandStone.EnumType.CHISELED),
        Blocks.SANDSTONE.getDefaultState().withProperty(BlockSandStone.TYPE, BlockSandStone.EnumType.SMOOTH),
        Blocks.SANDSTONE_STAIRS.getDefaultState(),
        Blocks.STONE_SLAB.getDefaultState().withProperty(BlockStoneSlab.VARIANT, BlockStoneSlab.EnumType.SAND),
        Blocks.SANDSTONE.getDefaultState().withProperty(BlockSandStone.TYPE, BlockSandStone.EnumType.SMOOTH),
        Blocks.SANDSTONE.getDefaultState().withProperty(BlockSandStone.TYPE, BlockSandStone.EnumType.SMOOTH),
        Blocks.BIRCH_FENCE.getDefaultState(),
        Blocks.JUNGLE_DOOR,
        Blocks.CARPET.getDefaultState().withProperty(BlockCarpet.COLOR, EnumDyeColor.LIME),
        Blocks.STAINED_GLASS_PANE.getDefaultState().withProperty(BlockStainedGlassPane.COLOR, EnumDyeColor.ORANGE),
        Blocks.SANDSTONE.getDefaultState().withProperty(BlockSandStone.TYPE, BlockSandStone.EnumType.CHISELED),
        Blocks.STAINED_HARDENED_CLAY.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.ORANGE),
        Blocks.STAINED_HARDENED_CLAY.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.LIME)
    );

    public static final VillagePalette SAVANNA = new VillagePalette(
        Style.SAVANNA, VillagerBiomeType.SAVANNA, false,
        Blocks.COBBLESTONE.getDefaultState(),
        Blocks.PLANKS.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.ACACIA),
        Blocks.STAINED_HARDENED_CLAY.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.ORANGE),
        Blocks.LOG2.getDefaultState().withProperty(BlockNewLog.VARIANT, BlockPlanks.EnumType.ACACIA),
        Blocks.PLANKS.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.ACACIA),
        Blocks.ACACIA_STAIRS.getDefaultState(),
        Blocks.WOODEN_SLAB.getDefaultState().withProperty(BlockWoodSlab.VARIANT, BlockPlanks.EnumType.ACACIA),
        Blocks.PLANKS.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.ACACIA),
        Blocks.GRASS_PATH.getDefaultState(),
        Blocks.ACACIA_FENCE.getDefaultState(),
        Blocks.ACACIA_DOOR,
        Blocks.CARPET.getDefaultState().withProperty(BlockCarpet.COLOR, EnumDyeColor.ORANGE),
        Blocks.STAINED_GLASS_PANE.getDefaultState().withProperty(BlockStainedGlassPane.COLOR, EnumDyeColor.YELLOW),
        Blocks.STAINED_HARDENED_CLAY.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.RED),
        Blocks.STAINED_HARDENED_CLAY.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.YELLOW),
        Blocks.STAINED_HARDENED_CLAY.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.RED)
    );

    public static final VillagePalette TAIGA = new VillagePalette(
        Style.TAIGA, VillagerBiomeType.TAIGA, false,
        Blocks.MOSSY_COBBLESTONE.getDefaultState(),
        Blocks.PLANKS.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.SPRUCE),
        Blocks.COBBLESTONE.getDefaultState(),
        Blocks.LOG.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.SPRUCE),
        Blocks.PLANKS.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.SPRUCE),
        Blocks.SPRUCE_STAIRS.getDefaultState(),
        Blocks.WOODEN_SLAB.getDefaultState().withProperty(BlockWoodSlab.VARIANT, BlockPlanks.EnumType.SPRUCE),
        Blocks.PLANKS.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.SPRUCE),
        Blocks.GRASS_PATH.getDefaultState(),
        Blocks.SPRUCE_FENCE.getDefaultState(),
        Blocks.SPRUCE_DOOR,
        Blocks.CARPET.getDefaultState().withProperty(BlockCarpet.COLOR, EnumDyeColor.RED),
        Blocks.STAINED_GLASS_PANE.getDefaultState().withProperty(BlockStainedGlassPane.COLOR, EnumDyeColor.BROWN),
        Blocks.COBBLESTONE.getDefaultState(),
        Blocks.WOOL.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.RED),
        Blocks.WOOL.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.WHITE)
    );

    public static final VillagePalette SNOWY = new VillagePalette(
        Style.SNOWY, VillagerBiomeType.SNOW, false,
        Blocks.COBBLESTONE.getDefaultState(),
        Blocks.SNOW.getDefaultState(),
        Blocks.PLANKS.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.SPRUCE),
        Blocks.LOG.getDefaultState().withProperty(BlockOldLog.VARIANT, BlockPlanks.EnumType.SPRUCE),
        Blocks.PLANKS.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.SPRUCE),
        Blocks.SPRUCE_STAIRS.getDefaultState(),
        Blocks.WOODEN_SLAB.getDefaultState().withProperty(BlockWoodSlab.VARIANT, BlockPlanks.EnumType.SPRUCE),
        Blocks.SNOW.getDefaultState(),
        Blocks.GRASS_PATH.getDefaultState(),
        Blocks.SPRUCE_FENCE.getDefaultState(),
        Blocks.SPRUCE_DOOR,
        Blocks.CARPET.getDefaultState().withProperty(BlockCarpet.COLOR, EnumDyeColor.LIGHT_BLUE),
        Blocks.STAINED_GLASS_PANE.getDefaultState().withProperty(BlockStainedGlassPane.COLOR, EnumDyeColor.LIGHT_BLUE),
        Blocks.PACKED_ICE.getDefaultState(),
        Blocks.WOOL.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.BLUE),
        Blocks.WOOL.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.WHITE)
    );

    public static VillagePalette fromBiome(Biome biome) {
        if (biome == null) return null;
        if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.OCEAN)
            || BiomeDictionary.hasType(biome, BiomeDictionary.Type.RIVER)
            || BiomeDictionary.hasType(biome, BiomeDictionary.Type.SWAMP)
            || BiomeDictionary.hasType(biome, BiomeDictionary.Type.MOUNTAIN)
            || BiomeDictionary.hasType(biome, BiomeDictionary.Type.FOREST)
            || BiomeDictionary.hasType(biome, BiomeDictionary.Type.JUNGLE)) {
            return null;
        }
        if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.SANDY)) return DESERT;
        if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.SAVANNA)) return SAVANNA;
        if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.SNOWY)) return SNOWY;
        if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.CONIFEROUS)) return TAIGA;
        if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.PLAINS)) return PLAINS;
        return null;
    }
}
