package com.modernvillagers.block;

import com.modernvillagers.init.ModBlocks;
import com.modernvillagers.init.ModSounds;
import com.modernvillagers.villager.IModernVillager;
import com.modernvillagers.villager.ModernVillagerProvider;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class BlockBell extends BlockWorkstationBase {

    private static final AxisAlignedBB BELL_AABB = new AxisAlignedBB(0.2, 0.0, 0.2, 0.8, 0.9, 0.8);

    public BlockBell() {
        super("bell", Material.IRON, SoundType.ANVIL, 5.0F);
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
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return BELL_AABB;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileEntityBell();
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ringBell(worldIn, pos, playerIn.getHorizontalFacing());
        return true;
    }

    @Override
    public void onBlockClicked(World worldIn, BlockPos pos, EntityPlayer playerIn) {
        ringBell(worldIn, pos, playerIn.getHorizontalFacing());
    }

    @Override
    public void onEntityCollision(World worldIn, BlockPos pos, IBlockState state, Entity entityIn) {
        if (entityIn instanceof EntityArrow && !worldIn.isRemote) {
            ringBell(worldIn, pos, entityIn.getHorizontalFacing());
        }
    }

    @Override
    public boolean eventReceived(IBlockState state, World worldIn, BlockPos pos, int id, int param) {
        super.eventReceived(state, worldIn, pos, id, param);
        TileEntity te = worldIn.getTileEntity(pos);
        return te != null && te.receiveClientEvent(id, param);
    }

    public static void ringBell(World worldIn, BlockPos pos, EnumFacing direction) {
        if (!worldIn.isRemote) {
            worldIn.playSound(null, pos, ModSounds.BLOCK_BELL_USE, SoundCategory.BLOCKS, 2.0F, 1.0F);
            worldIn.addBlockEvent(pos, ModBlocks.BELL, 1, direction.getHorizontalIndex());

            // Alert nearby villagers within 48 blocks to run indoors / to their beds
            AxisAlignedBB box = new AxisAlignedBB(pos).grow(48.0);
            List<EntityVillager> villagers = worldIn.getEntitiesWithinAABB(EntityVillager.class, box);
            long alarmUntil = worldIn.getTotalWorldTime() + 600L; // 30 seconds
            for (EntityVillager villager : villagers) {
                IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
                if (data != null) {
                    data.setBellPos(pos);
                    data.setPanicUntilTick(alarmUntil);
                }
            }
        }
    }
}
