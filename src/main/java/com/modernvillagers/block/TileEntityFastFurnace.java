package com.modernvillagers.block;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

public class TileEntityFastFurnace extends TileEntity implements ITickable, ISidedInventory {

    private static final int[] SLOTS_TOP = new int[] { 0 };
    private static final int[] SLOTS_BOTTOM = new int[] { 2, 1 };
    private static final int[] SLOTS_SIDES = new int[] { 1 };

    private NonNullList<ItemStack> items = NonNullList.withSize(3, ItemStack.EMPTY);
    private boolean smoker;
    private int burnTime;
    private int currentItemBurnTime;
    private int cookTime;
    private int totalCookTime = 100; // 2x faster than vanilla furnace (200)

    public TileEntityFastFurnace() {
        this(true);
    }

    public TileEntityFastFurnace(boolean smoker) {
        this.smoker = smoker;
    }

    public boolean isSmoker() {
        return smoker;
    }

    public boolean isBurning() {
        return this.burnTime > 0;
    }

    public boolean canAcceptInput(ItemStack input) {
        if (input.isEmpty()) return false;
        ItemStack result = FurnaceRecipes.instance().getSmeltingResult(input);
        if (result.isEmpty()) return false;

        if (smoker) {
            return input.getItem() instanceof ItemFood || result.getItem() instanceof ItemFood
                || input.getItem() == Item.getItemFromBlock(Blocks.SPONGE);
        } else {
            // Blast furnace: ores, metal tools/armor, iron/gold nuggets
            if (input.getItem() instanceof ItemTool || input.getItem() instanceof ItemSword || input.getItem() instanceof ItemArmor) {
                return true;
            }
            int[] oreIds = OreDictionary.getOreIDs(input);
            for (int id : oreIds) {
                String name = OreDictionary.getOreName(id);
                if (name.startsWith("ore") || name.startsWith("dust")) {
                    return true;
                }
            }
            return input.getItem() == Item.getItemFromBlock(Blocks.IRON_ORE)
                || input.getItem() == Item.getItemFromBlock(Blocks.GOLD_ORE)
                || input.getItem() == Item.getItemFromBlock(Blocks.DIAMOND_ORE)
                || input.getItem() == Item.getItemFromBlock(Blocks.EMERALD_ORE)
                || input.getItem() == Item.getItemFromBlock(Blocks.REDSTONE_ORE)
                || input.getItem() == Item.getItemFromBlock(Blocks.LAPIS_ORE)
                || input.getItem() == Item.getItemFromBlock(Blocks.COAL_ORE)
                || input.getItem() == Item.getItemFromBlock(Blocks.QUARTZ_ORE);
        }
    }

    private boolean canSmelt() {
        ItemStack input = items.get(0);
        if (!canAcceptInput(input)) return false;
        ItemStack result = FurnaceRecipes.instance().getSmeltingResult(input);
        if (result.isEmpty()) return false;
        ItemStack output = items.get(2);
        if (output.isEmpty()) return true;
        if (!output.isItemEqual(result)) return false;
        int combined = output.getCount() + result.getCount();
        return combined <= getInventoryStackLimit() && combined <= output.getMaxStackSize();
    }

    private void smeltItem() {
        if (!canSmelt()) return;
        ItemStack input = items.get(0);
        ItemStack result = FurnaceRecipes.instance().getSmeltingResult(input);
        ItemStack output = items.get(2);
        if (output.isEmpty()) {
            items.set(2, result.copy());
        } else {
            output.grow(result.getCount());
        }
        input.shrink(1);
    }

    @Override
    public void update() {
        boolean wasBurning = isBurning();
        boolean dirty = false;

        if (isBurning()) {
            burnTime--;
        }

        if (!world.isRemote) {
            ItemStack fuel = items.get(1);
            if (isBurning() || (!fuel.isEmpty() && !items.get(0).isEmpty())) {
                if (!isBurning() && canSmelt()) {
                    // Half fuel duration for 2x cooking speed (same items smelted per fuel as vanilla)
                    int rawBurn = TileEntityFurnace.getItemBurnTime(fuel);
                    burnTime = rawBurn > 0 ? Math.max(1, rawBurn / 2) : 0;
                    currentItemBurnTime = burnTime;
                    if (isBurning()) {
                        dirty = true;
                        if (!fuel.isEmpty()) {
                            Item fuelItem = fuel.getItem();
                            fuel.shrink(1);
                            if (fuel.isEmpty()) {
                                items.set(1, fuelItem.getContainerItem(fuel));
                            }
                        }
                    }
                }

                if (isBurning() && canSmelt()) {
                    cookTime++;
                    if (cookTime >= totalCookTime) {
                        cookTime = 0;
                        smeltItem();
                        dirty = true;
                    }
                } else {
                    cookTime = 0;
                }
            } else if (!isBurning() && cookTime > 0) {
                cookTime = Math.max(0, cookTime - 2);
            }

            if (wasBurning != isBurning()) {
                dirty = true;
                IBlockState state = world.getBlockState(pos);
                if (state.getBlock() instanceof BlockFastFurnace) {
                    world.setBlockState(pos, state.withProperty(BlockFastFurnace.LIT, isBurning()), 3);
                }
            }
        }

        if (dirty) {
            markDirty();
        }
    }

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    @Override
    public int getSizeInventory() { return 3; }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : items) if (!s.isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getStackInSlot(int index) { return items.get(index); }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        return ItemStackHelper.getAndSplit(items, index, count);
    }

    @Override
    public ItemStack removeStackFromSlot(int index) {
        return ItemStackHelper.getAndRemove(items, index);
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        ItemStack existing = items.get(index);
        boolean same = !stack.isEmpty() && stack.isItemEqual(existing) && ItemStack.areItemStackTagsEqual(stack, existing);
        items.set(index, stack);
        if (stack.getCount() > getInventoryStackLimit()) stack.setCount(getInventoryStackLimit());
        if (index == 0 && !same) {
            cookTime = 0;
            markDirty();
        }
    }

    @Override
    public int getInventoryStackLimit() { return 64; }

    @Override
    public boolean isUsableByPlayer(EntityPlayer player) {
        return world.getTileEntity(pos) == this && player.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    @Override
    public void openInventory(EntityPlayer player) {}

    @Override
    public void closeInventory(EntityPlayer player) {}

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        if (index == 2) return false;
        if (index == 1) return TileEntityFurnace.isItemFuel(stack) || stack.getItem() == Items.BUCKET;
        return canAcceptInput(stack);
    }

    @Override
    public int getField(int id) {
        switch (id) {
            case 0: return burnTime;
            case 1: return currentItemBurnTime;
            case 2: return cookTime;
            case 3: return totalCookTime;
            default: return 0;
        }
    }

    @Override
    public void setField(int id, int value) {
        switch (id) {
            case 0: burnTime = value; break;
            case 1: currentItemBurnTime = value; break;
            case 2: cookTime = value; break;
            case 3: totalCookTime = value; break;
            default: break;
        }
    }

    @Override
    public int getFieldCount() { return 4; }

    @Override
    public void clear() { items.clear(); }

    @Override
    public String getName() {
        return smoker ? "container.modernvillagers.smoker" : "container.modernvillagers.blast_furnace";
    }

    @Override
    public boolean hasCustomName() { return false; }

    @Override
    public ITextComponent getDisplayName() {
        return new TextComponentTranslation(getName());
    }

    @Override
    public int[] getSlotsForFace(EnumFacing side) {
        if (side == EnumFacing.DOWN) return SLOTS_BOTTOM;
        return side == EnumFacing.UP ? SLOTS_TOP : SLOTS_SIDES;
    }

    @Override
    public boolean canInsertItem(int index, ItemStack itemStackIn, EnumFacing direction) {
        return isItemValidForSlot(index, itemStackIn);
    }

    @Override
    public boolean canExtractItem(int index, ItemStack stack, EnumFacing direction) {
        if (direction == EnumFacing.DOWN && index == 1) {
            return stack.getItem() == Items.BUCKET;
        }
        return true;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        items = NonNullList.withSize(3, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(compound, items);
        smoker = compound.getBoolean("Smoker");
        burnTime = compound.getInteger("BurnTime");
        currentItemBurnTime = compound.getInteger("CurrentItemBurnTime");
        cookTime = compound.getInteger("CookTime");
        totalCookTime = compound.hasKey("TotalCookTime") ? compound.getInteger("TotalCookTime") : 100;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        ItemStackHelper.saveAllItems(compound, items);
        compound.setBoolean("Smoker", smoker);
        compound.setInteger("BurnTime", burnTime);
        compound.setInteger("CurrentItemBurnTime", currentItemBurnTime);
        compound.setInteger("CookTime", cookTime);
        compound.setInteger("TotalCookTime", totalCookTime);
        return compound;
    }
}
