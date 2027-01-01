package com.modernvillagers.inventory;

import com.modernvillagers.init.ModBlocks;
import com.modernvillagers.init.ModSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapData;

public class ContainerCartographyTable extends Container {

    private final IInventory inputInv = new InventoryBasic("Cartography", true, 2) {
        @Override
        public void markDirty() {
            super.markDirty();
            ContainerCartographyTable.this.onCraftMatrixChanged(this);
        }
    };
    private final IInventory outputInv = new InventoryCraftResult();
    private final World world;
    private final BlockPos pos;

    public ContainerCartographyTable(InventoryPlayer playerInv, World world, BlockPos pos) {
        this.world = world;
        this.pos = pos;

        this.addSlotToContainer(new Slot(inputInv, 0, 15, 15) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return stack.getItem() == Items.FILLED_MAP;
            }
        });
        this.addSlotToContainer(new Slot(inputInv, 1, 15, 52) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return stack.getItem() == Items.PAPER || stack.getItem() == Items.MAP;
            }
        });
        this.addSlotToContainer(new Slot(outputInv, 0, 145, 39) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public ItemStack onTake(EntityPlayer thePlayer, ItemStack stack) {
                ItemStack mapIn = inputInv.getStackInSlot(0);
                ItemStack modIn = inputInv.getStackInSlot(1);

                // Actually create the zoomed-out MapData on the server when taking the zoomed map!
                if (!world.isRemote && !mapIn.isEmpty() && modIn.getItem() == Items.PAPER) {
                    MapData oldData = Items.FILLED_MAP.getMapData(mapIn, world);
                    if (oldData != null && oldData.scale < 4) {
                        int newId = world.getUniqueDataId("map");
                        byte newScale = (byte) Math.min(4, oldData.scale + 1);
                        MapData newData = new MapData("map_" + newId);
                        newData.scale = newScale;
                        newData.calculateMapCenter(oldData.xCenter, oldData.zCenter, newScale);
                        newData.dimension = oldData.dimension;
                        newData.trackingPosition = oldData.trackingPosition;
                        newData.unlimitedTracking = oldData.unlimitedTracking;
                        newData.markDirty();
                        world.setData("map_" + newId, newData);
                        stack.setItemDamage(newId);
                        if (stack.hasTagCompound()) {
                            stack.getTagCompound().removeTag("map_scale_direction");
                        }
                    }
                }

                inputInv.decrStackSize(0, 1);
                inputInv.decrStackSize(1, 1);
                if (!world.isRemote) {
                    world.playSound(null, pos, ModSounds.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundCategory.BLOCKS, 1.0F, 1.0F);
                }
                onCraftMatrixChanged(inputInv);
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

    @Override
    public void onCraftMatrixChanged(IInventory inventoryIn) {
        super.onCraftMatrixChanged(inventoryIn);
        ItemStack map = inputInv.getStackInSlot(0);
        ItemStack mod = inputInv.getStackInSlot(1);

        if (map.isEmpty() || mod.isEmpty() || map.getItem() != Items.FILLED_MAP) {
            outputInv.setInventorySlotContents(0, ItemStack.EMPTY);
            return;
        }

        if (mod.getItem() == Items.MAP) {
            // Clone map
            ItemStack copy = map.copy();
            copy.setCount(2);
            outputInv.setInventorySlotContents(0, copy);
        } else if (mod.getItem() == Items.PAPER) {
            // Zoom out map (up to scale 4)
            MapData data = Items.FILLED_MAP.getMapData(map, world);
            if (data != null && data.scale >= 4) {
                outputInv.setInventorySlotContents(0, ItemStack.EMPTY);
                return;
            }
            ItemStack preview = new ItemStack(Items.FILLED_MAP, 1, map.getMetadata());
            outputInv.setInventorySlotContents(0, preview);
        } else {
            outputInv.setInventorySlotContents(0, ItemStack.EMPTY);
        }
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
        return world.getBlockState(pos).getBlock() == ModBlocks.CARTOGRAPHY_TABLE
            && playerIn.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            result = stack.copy();
            if (index == 2) {
                slot.onTake(playerIn, stack);
                if (!this.mergeItemStack(stack, 3, 39, true)) return ItemStack.EMPTY;
                slot.onSlotChange(stack, result);
                return result;
            } else if (index == 0 || index == 1) {
                if (!this.mergeItemStack(stack, 3, 39, false)) return ItemStack.EMPTY;
            } else if (stack.getItem() == Items.FILLED_MAP) {
                if (!this.mergeItemStack(stack, 0, 1, false)) return ItemStack.EMPTY;
            } else if (stack.getItem() == Items.PAPER || stack.getItem() == Items.MAP) {
                if (!this.mergeItemStack(stack, 1, 2, false)) return ItemStack.EMPTY;
            } else {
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
