package com.modernvillagers.block;

import com.modernvillagers.ModernVillagersMod;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class BlockGuiWorkstation extends BlockWorkstationBase {

    private static final AxisAlignedBB SLAB_AABB = new AxisAlignedBB(0.0, 0.0, 0.0, 1.0, 0.5625, 1.0);
    private final int guiId;
    private final boolean nonFullCube;
    private final boolean slabBounds;

    public BlockGuiWorkstation(String name, Material material, SoundType sound, float hardness, int guiId) {
        this(name, material, sound, hardness, guiId, false, false);
    }

    public BlockGuiWorkstation(String name, Material material, SoundType sound, float hardness, int guiId, boolean nonFullCube, boolean slabBounds) {
        super(name, material, sound, hardness);
        this.guiId = guiId;
        this.nonFullCube = nonFullCube;
        this.slabBounds = slabBounds;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return !nonFullCube;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return !nonFullCube;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return slabBounds ? SLAB_AABB : FULL_BLOCK_AABB;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public BlockRenderLayer getRenderLayer() {
        return nonFullCube ? BlockRenderLayer.CUTOUT : BlockRenderLayer.SOLID;
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!worldIn.isRemote) {
            playerIn.openGui(ModernVillagersMod.INSTANCE, guiId, worldIn, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }
}
