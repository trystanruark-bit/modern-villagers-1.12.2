package com.modernvillagers.block;

import com.modernvillagers.ModernVillagersMod;
import com.modernvillagers.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

public class BlockComposter extends Block {

    public static final PropertyInteger LEVEL = PropertyInteger.create("level", 0, 8);
    private static final Map<Item, Float> COMPOST_CHANCES = new HashMap<>();

    public BlockComposter() {
        super(Material.WOOD);
        this.setRegistryName(ModernVillagersMod.MODID, "composter");
        this.setTranslationKey(ModernVillagersMod.MODID + ".composter");
        this.setSoundType(SoundType.WOOD);
        this.setHardness(0.6F);
        this.setCreativeTab(ModernVillagersMod.CREATIVE_TAB);
        this.setDefaultState(this.blockState.getBaseState().withProperty(LEVEL, 0));
    }

    private static void initChances() {
        if (!COMPOST_CHANCES.isEmpty()) return;
        // 30%
        registerChance(Items.WHEAT_SEEDS, 0.3F);
        registerChance(Items.BEETROOT_SEEDS, 0.3F);
        registerChance(Items.MELON_SEEDS, 0.3F);
        registerChance(Items.PUMPKIN_SEEDS, 0.3F);
        registerChance(Item.getItemFromBlock(Blocks.SAPLING), 0.3F);
        registerChance(Item.getItemFromBlock(Blocks.LEAVES), 0.3F);
        registerChance(Item.getItemFromBlock(Blocks.LEAVES2), 0.3F);
        registerChance(Item.getItemFromBlock(Blocks.TALLGRASS), 0.3F);
        // 50%
        registerChance(Items.MELON, 0.5F);
        registerChance(Items.REEDS, 0.5F);
        registerChance(Item.getItemFromBlock(Blocks.CACTUS), 0.5F);
        registerChance(Item.getItemFromBlock(Blocks.VINE), 0.5F);
        // 65%
        registerChance(Items.APPLE, 0.65F);
        registerChance(Items.BEETROOT, 0.65F);
        registerChance(Items.CARROT, 0.65F);
        registerChance(Items.POTATO, 0.65F);
        registerChance(Items.WHEAT, 0.65F);
        registerChance(Items.NETHER_WART, 0.65F);
        registerChance(Item.getItemFromBlock(Blocks.PUMPKIN), 0.65F);
        registerChance(Item.getItemFromBlock(Blocks.MELON_BLOCK), 0.65F);
        registerChance(Item.getItemFromBlock(Blocks.RED_MUSHROOM), 0.65F);
        registerChance(Item.getItemFromBlock(Blocks.BROWN_MUSHROOM), 0.65F);
        registerChance(Item.getItemFromBlock(Blocks.YELLOW_FLOWER), 0.65F);
        registerChance(Item.getItemFromBlock(Blocks.RED_FLOWER), 0.65F);
        registerChance(Item.getItemFromBlock(Blocks.WATERLILY), 0.65F);
        // 85%
        registerChance(Items.BREAD, 0.85F);
        registerChance(Items.BAKED_POTATO, 0.85F);
        registerChance(Items.COOKIE, 0.85F);
        registerChance(Item.getItemFromBlock(Blocks.HAY_BLOCK), 0.85F);
        // 100%
        registerChance(Items.CAKE, 1.0F);
        registerChance(Items.PUMPKIN_PIE, 1.0F);
    }

    private static void registerChance(Item item, float chance) {
        if (item != null && item != Items.AIR) {
            COMPOST_CHANCES.put(item, chance);
        }
    }

    public static float getCompostChance(ItemStack stack) {
        initChances();
        if (stack.isEmpty()) return 0.0F;
        Float chance = COMPOST_CHANCES.get(stack.getItem());
        if (chance != null) return chance;
        if (stack.getItem() instanceof ItemFood) {
            return 0.5F;
        }
        return 0.0F;
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        int level = state.getValue(LEVEL);
        ItemStack held = playerIn.getHeldItem(hand);

        if (level == 8) {
            if (!worldIn.isRemote) {
                worldIn.setBlockState(pos, state.withProperty(LEVEL, 0), 3);
                EntityItem drop = new EntityItem(worldIn, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, new ItemStack(Items.DYE, 1, 15));
                worldIn.spawnEntity(drop);
                worldIn.playSound(null, pos, ModSounds.BLOCK_COMPOSTER_EMPTY, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            return true;
        }

        float chance = getCompostChance(held);
        if (chance > 0.0F) {
            if (!worldIn.isRemote) {
                if (!playerIn.capabilities.isCreativeMode) {
                    held.shrink(1);
                }
                if (worldIn.rand.nextFloat() < chance) {
                    int next = Math.min(8, level + 1);
                    worldIn.setBlockState(pos, state.withProperty(LEVEL, next), 3);
                    worldIn.playSound(null, pos, next == 8 ? ModSounds.BLOCK_COMPOSTER_READY : ModSounds.BLOCK_COMPOSTER_FILL_SUCCESS, SoundCategory.BLOCKS, 1.0F, 1.0F);
                } else {
                    worldIn.playSound(null, pos, ModSounds.BLOCK_COMPOSTER_FILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
                }
            } else {
                for (int i = 0; i < 6; i++) {
                    worldIn.spawnParticle(
                        EnumParticleTypes.VILLAGER_HAPPY,
                        pos.getX() + 0.2 + worldIn.rand.nextDouble() * 0.6,
                        pos.getY() + 0.85,
                        pos.getZ() + 0.2 + worldIn.rand.nextDouble() * 0.6,
                        0, 0.05, 0
                    );
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean hasComparatorInputOverride(IBlockState state) {
        return true;
    }

    @Override
    public int getComparatorInputOverride(IBlockState blockState, World worldIn, BlockPos pos) {
        return blockState.getValue(LEVEL);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(LEVEL, Math.min(8, Math.max(0, meta)));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(LEVEL);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, LEVEL);
    }
}
