package com.modernvillagers.inventory;

import com.modernvillagers.init.ModBlocks;
import com.modernvillagers.init.ModSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ContainerStonecutter extends Container {

    private final IInventory inputInv = new InventoryBasic("Stonecutter", true, 1) {
        @Override
        public void markDirty() {
            super.markDirty();
            ContainerStonecutter.this.onCraftMatrixChanged(this);
        }
    };
    private final IInventory outputInv = new InventoryCraftResult();
    private final World world;
    private final BlockPos pos;
    private List<ItemStack> availableResults = Collections.emptyList();
    private int selectedIndex = -1;

    public ContainerStonecutter(InventoryPlayer playerInv, World world, BlockPos pos) {
        this.world = world;
        this.pos = pos;

        this.addSlotToContainer(new Slot(inputInv, 0, 20, 33));
        this.addSlotToContainer(new Slot(outputInv, 0, 143, 33) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public ItemStack onTake(EntityPlayer thePlayer, ItemStack stack) {
                inputInv.decrStackSize(0, 1);
                if (!world.isRemote) {
                    world.playSound(null, pos, ModSounds.UI_STONECUTTER_TAKE_RESULT, SoundCategory.BLOCKS, 1.0F, 1.0F);
                }
                updateResultSlot();
                return stack;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    public List<ItemStack> getAvailableResults() {
        return availableResults;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void selectRecipe(int index) {
        if (index >= 0 && index < availableResults.size()) {
            this.selectedIndex = index;
            updateResultSlot();
        }
    }

    @Override
    public void onCraftMatrixChanged(IInventory inventoryIn) {
        super.onCraftMatrixChanged(inventoryIn);
        ItemStack input = inputInv.getStackInSlot(0);
        availableResults = getStonecuttingOutputs(input);
        if (selectedIndex >= availableResults.size()) {
            selectedIndex = availableResults.isEmpty() ? -1 : 0;
        } else if (selectedIndex < 0 && !availableResults.isEmpty()) {
            selectedIndex = 0;
        }
        updateResultSlot();
    }

    private void updateResultSlot() {
        if (inputInv.getStackInSlot(0).isEmpty() || selectedIndex < 0 || selectedIndex >= availableResults.size()) {
            outputInv.setInventorySlotContents(0, ItemStack.EMPTY);
        } else {
            outputInv.setInventorySlotContents(0, availableResults.get(selectedIndex).copy());
        }
    }

    public static List<ItemStack> getStonecuttingOutputs(ItemStack input) {
        if (input.isEmpty()) return Collections.emptyList();
        List<ItemStack> list = new ArrayList<>();
        Item item = input.getItem();
        int meta = input.getMetadata();

        if (item == Item.getItemFromBlock(Blocks.STONE) && meta == 0) {
            list.add(new ItemStack(Blocks.STONE_SLAB, 2, 0));
            list.add(new ItemStack(Blocks.STONEBRICK, 1, 0));
            list.add(new ItemStack(Blocks.STONE_SLAB, 2, 5));
            list.add(new ItemStack(Blocks.STONE_BRICK_STAIRS, 1));
            list.add(new ItemStack(Blocks.STONEBRICK, 1, 3));
        } else if (item == Item.getItemFromBlock(Blocks.COBBLESTONE)) {
            list.add(new ItemStack(Blocks.STONE_SLAB, 2, 3));
            list.add(new ItemStack(Blocks.STONE_STAIRS, 1));
            list.add(new ItemStack(Blocks.COBBLESTONE_WALL, 1, 0));
        } else if (item == Item.getItemFromBlock(Blocks.STONEBRICK) && meta == 0) {
            list.add(new ItemStack(Blocks.STONE_SLAB, 2, 5));
            list.add(new ItemStack(Blocks.STONE_BRICK_STAIRS, 1));
            list.add(new ItemStack(Blocks.STONEBRICK, 1, 3));
        } else if (item == Item.getItemFromBlock(Blocks.SANDSTONE) && meta == 0) {
            list.add(new ItemStack(Blocks.STONE_SLAB, 2, 1));
            list.add(new ItemStack(Blocks.SANDSTONE_STAIRS, 1));
            list.add(new ItemStack(Blocks.SANDSTONE, 1, 1));
            list.add(new ItemStack(Blocks.SANDSTONE, 1, 2));
        } else if (item == Item.getItemFromBlock(Blocks.RED_SANDSTONE) && meta == 0) {
            list.add(new ItemStack(Blocks.STONE_SLAB2, 2, 0));
            list.add(new ItemStack(Blocks.RED_SANDSTONE_STAIRS, 1));
            list.add(new ItemStack(Blocks.RED_SANDSTONE, 1, 1));
            list.add(new ItemStack(Blocks.RED_SANDSTONE, 1, 2));
        } else if (item == Item.getItemFromBlock(Blocks.BRICK_BLOCK)) {
            list.add(new ItemStack(Blocks.STONE_SLAB, 2, 4));
            list.add(new ItemStack(Blocks.BRICK_STAIRS, 1));
        } else if (item == Item.getItemFromBlock(Blocks.NETHER_BRICK)) {
            list.add(new ItemStack(Blocks.STONE_SLAB, 2, 6));
            list.add(new ItemStack(Blocks.NETHER_BRICK_STAIRS, 1));
            list.add(new ItemStack(Blocks.NETHER_BRICK_FENCE, 1));
        } else if (item == Item.getItemFromBlock(Blocks.QUARTZ_BLOCK) && meta == 0) {
            list.add(new ItemStack(Blocks.STONE_SLAB, 2, 7));
            list.add(new ItemStack(Blocks.QUARTZ_STAIRS, 1));
            list.add(new ItemStack(Blocks.QUARTZ_BLOCK, 1, 1));
            list.add(new ItemStack(Blocks.QUARTZ_BLOCK, 1, 2));
        } else if (item == Item.getItemFromBlock(Blocks.PURPUR_BLOCK)) {
            list.add(new ItemStack(Blocks.PURPUR_SLAB, 2));
            list.add(new ItemStack(Blocks.PURPUR_STAIRS, 1));
            list.add(new ItemStack(Blocks.PURPUR_PILLAR, 1));
        } else if (item == Item.getItemFromBlock(Blocks.STONE) && (meta == 1 || meta == 3 || meta == 5)) {
            // Granite / Diorite / Andesite -> Polished
            list.add(new ItemStack(Blocks.STONE, 1, meta + 1));
        }
        return list;
    }

    @Override
    public void onContainerClosed(EntityPlayer playerIn) {
        super.onContainerClosed(playerIn);
        if (!world.isRemote) {
            this.clearContainer(playerIn, world, inputInv);
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return world.getBlockState(pos).getBlock() == ModBlocks.STONECUTTER
            && playerIn.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            result = stack.copy();
            if (index == 1) {
                if (!this.mergeItemStack(stack, 2, 38, true)) return ItemStack.EMPTY;
                slot.onSlotChange(stack, result);
            } else if (index == 0) {
                if (!this.mergeItemStack(stack, 2, 38, false)) return ItemStack.EMPTY;
            } else if (!this.mergeItemStack(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY);
            else slot.onSlotChanged();
            if (stack.getCount() == result.getCount()) return ItemStack.EMPTY;
            slot.onTake(playerIn, stack);
        }
        return result;
    }
}
