package com.modernvillagers.block;

import com.modernvillagers.ModernVillagersMod;
import com.modernvillagers.init.ModGuiHandler;
import com.modernvillagers.init.ModSounds;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.Random;

public class BlockFastFurnace extends BlockWorkstationBase {

    public static final PropertyBool LIT = PropertyBool.create("lit");
    private final boolean smoker;

    public BlockFastFurnace(String name, boolean smoker) {
        super(name, Material.ROCK, SoundType.STONE, 3.5F);
        this.smoker = smoker;
        this.setDefaultState(this.blockState.getBaseState()
            .withProperty(FACING, EnumFacing.NORTH)
            .withProperty(LIT, false));
    }

    public boolean isSmoker() {
        return smoker;
    }

    @Override
    public int getLightValue(IBlockState state) {
        return state.getValue(LIT) ? 13 : 0;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileEntityFastFurnace(smoker);
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!worldIn.isRemote) {
            playerIn.openGui(ModernVillagersMod.INSTANCE, ModGuiHandler.GUI_FAST_FURNACE, worldIn, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }

    @Override
    public void breakBlock(World worldIn, BlockPos pos, IBlockState state) {
        TileEntity te = worldIn.getTileEntity(pos);
        if (te instanceof TileEntityFastFurnace) {
            InventoryHelper.dropInventoryItems(worldIn, pos, (TileEntityFastFurnace) te);
            worldIn.updateComparatorOutputLevel(pos, this);
        }
        super.breakBlock(worldIn, pos, state);
    }

    @Override
    public boolean hasComparatorInputOverride(IBlockState state) {
        return true;
    }

    @Override
    public int getComparatorInputOverride(IBlockState blockState, World worldIn, BlockPos pos) {
        return Container.calcRedstone(worldIn.getTileEntity(pos));
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        EnumFacing facing = EnumFacing.byHorizontalIndex(meta & 3);
        boolean lit = (meta & 4) != 0;
        return this.getDefaultState().withProperty(FACING, facing).withProperty(LIT, lit);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() | (state.getValue(LIT) ? 4 : 0);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, LIT);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void randomDisplayTick(IBlockState stateIn, World worldIn, BlockPos pos, Random rand) {
        if (!stateIn.getValue(LIT)) return;
        EnumFacing facing = stateIn.getValue(FACING);
        double x = pos.getX() + 0.5;
        double y = pos.getY() + rand.nextDouble() * 6.0 / 16.0;
        double z = pos.getZ() + 0.5;
        double offset = 0.52;
        double spread = rand.nextDouble() * 0.6 - 0.3;

        if (rand.nextDouble() < 0.1) {
            worldIn.playSound(x, pos.getY(), z, smoker ? ModSounds.BLOCK_SMOKER_SMOKE : ModSounds.BLOCK_BLASTFURNACE_FIRE_CRACKLE, SoundCategory.BLOCKS, 1.0F, 1.0F, false);
        }

        double px = x, pz = z;
        switch (facing) {
            case WEST:  px = x - offset; pz = z + spread; break;
            case EAST:  px = x + offset; pz = z + spread; break;
            case NORTH: px = x + spread; pz = z - offset; break;
            case SOUTH: px = x + spread; pz = z + offset; break;
            default: break;
        }
        worldIn.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, px, y, pz, 0, 0, 0);
        worldIn.spawnParticle(EnumParticleTypes.FLAME, px, y, pz, 0, 0, 0);
    }
}
