package com.modernvillagers.block;

import com.modernvillagers.ModernVillagersMod;
import com.modernvillagers.init.ModSounds;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class BlockLectern extends BlockWorkstationBase {

    public static final PropertyBool HAS_BOOK = PropertyBool.create("has_book");

    public BlockLectern() {
        super("lectern", Material.WOOD, SoundType.WOOD, 2.5F);
        this.setDefaultState(this.blockState.getBaseState()
            .withProperty(FACING, EnumFacing.NORTH)
            .withProperty(HAS_BOOK, false));
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) { return false; }

    @Override
    public boolean isFullCube(IBlockState state) { return false; }

    @Override
    public boolean hasTileEntity(IBlockState state) { return true; }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileEntityLectern();
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        TileEntity te = worldIn.getTileEntity(pos);
        if (!(te instanceof TileEntityLectern)) return false;
        TileEntityLectern lectern = (TileEntityLectern) te;
        ItemStack held = playerIn.getHeldItem(hand);

        if (!lectern.hasBook()) {
            if (held.getItem() == Items.WRITTEN_BOOK || held.getItem() == Items.WRITABLE_BOOK) {
                if (!worldIn.isRemote) {
                    ItemStack copy = held.copy();
                    copy.setCount(1);
                    lectern.setBook(copy);
                    if (!playerIn.capabilities.isCreativeMode) {
                        held.shrink(1);
                    }
                    worldIn.setBlockState(pos, state.withProperty(HAS_BOOK, true), 3);
                    worldIn.notifyBlockUpdate(pos, state, state.withProperty(HAS_BOOK, true), 3);
                    worldIn.playSound(null, pos, ModSounds.ITEM_BOOK_PUT, SoundCategory.BLOCKS, 1.0F, 1.0F);
                }
                return true;
            }
        } else {
            if (playerIn.isSneaking()) {
                if (!worldIn.isRemote) {
                    ItemStack book = lectern.removeBook();
                    if (!playerIn.inventory.addItemStackToInventory(book)) {
                        worldIn.spawnEntity(new EntityItem(worldIn, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, book));
                    }
                    worldIn.setBlockState(pos, state.withProperty(HAS_BOOK, false), 3);
                    worldIn.notifyBlockUpdate(pos, state, state.withProperty(HAS_BOOK, false), 3);
                    worldIn.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 0.7F, 1.0F);
                }
                return true;
            } else {
                // Open the book GUI on the client for reading!
                if (worldIn.isRemote) {
                    ModernVillagersMod.PROXY.openLecternBook(playerIn, lectern.getBook());
                } else {
                    worldIn.playSound(null, pos, ModSounds.ITEM_BOOK_PAGE_TURN, SoundCategory.BLOCKS, 0.8F, 1.0F);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public void breakBlock(World worldIn, BlockPos pos, IBlockState state) {
        TileEntity te = worldIn.getTileEntity(pos);
        if (te instanceof TileEntityLectern && ((TileEntityLectern) te).hasBook()) {
            ItemStack book = ((TileEntityLectern) te).removeBook();
            worldIn.spawnEntity(new EntityItem(worldIn, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, book));
        }
        super.breakBlock(worldIn, pos, state);
    }

    @Override
    public boolean hasComparatorInputOverride(IBlockState state) { return true; }

    @Override
    public int getComparatorInputOverride(IBlockState blockState, World worldIn, BlockPos pos) {
        return blockState.getValue(HAS_BOOK) ? 15 : 0;
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        EnumFacing facing = EnumFacing.byHorizontalIndex(meta & 3);
        boolean hasBook = (meta & 4) != 0;
        return this.getDefaultState().withProperty(FACING, facing).withProperty(HAS_BOOK, hasBook);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() | (state.getValue(HAS_BOOK) ? 4 : 0);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, HAS_BOOK);
    }
}
