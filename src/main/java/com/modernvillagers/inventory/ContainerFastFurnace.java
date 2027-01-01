package com.modernvillagers.inventory;

import com.modernvillagers.block.TileEntityFastFurnace;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnaceFuel;
import net.minecraft.inventory.SlotFurnaceOutput;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ContainerFastFurnace extends Container {

    private final TileEntityFastFurnace furnace;
    private int cookTime, totalCookTime, burnTime, currentItemBurnTime;

    public ContainerFastFurnace(InventoryPlayer playerInv, TileEntityFastFurnace furnace) {
        this.furnace = furnace;
        this.addSlotToContainer(new Slot(furnace, 0, 56, 17));
        this.addSlotToContainer(new SlotFurnaceFuel(furnace, 1, 56, 53));
        this.addSlotToContainer(new SlotFurnaceOutput(playerInv.player, furnace, 2, 116, 35));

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
    public void addListener(IContainerListener listener) {
        super.addListener(listener);
        listener.sendAllWindowProperties(this, furnace);
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (IContainerListener listener : this.listeners) {
            if (cookTime != furnace.getField(2)) listener.sendWindowProperty(this, 2, furnace.getField(2));
            if (burnTime != furnace.getField(0)) listener.sendWindowProperty(this, 0, furnace.getField(0));
            if (currentItemBurnTime != furnace.getField(1)) listener.sendWindowProperty(this, 1, furnace.getField(1));
            if (totalCookTime != furnace.getField(3)) listener.sendWindowProperty(this, 3, furnace.getField(3));
        }
        cookTime = furnace.getField(2);
        burnTime = furnace.getField(0);
        currentItemBurnTime = furnace.getField(1);
        totalCookTime = furnace.getField(3);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void updateProgressBar(int id, int data) {
        furnace.setField(id, data);
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return furnace.isUsableByPlayer(playerIn);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            result = stack.copy();
            if (index == 2) {
                if (!this.mergeItemStack(stack, 3, 39, true)) return ItemStack.EMPTY;
                slot.onSlotChange(stack, result);
            } else if (index != 1 && index != 0) {
                if (furnace.canAcceptInput(stack)) {
                    if (!this.mergeItemStack(stack, 0, 1, false)) return ItemStack.EMPTY;
                } else if (TileEntityFurnace.isItemFuel(stack)) {
                    if (!this.mergeItemStack(stack, 1, 2, false)) return ItemStack.EMPTY;
                } else if (index >= 3 && index < 30) {
                    if (!this.mergeItemStack(stack, 30, 39, false)) return ItemStack.EMPTY;
                } else if (index >= 30 && index < 39 && !this.mergeItemStack(stack, 3, 30, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.mergeItemStack(stack, 3, 39, false)) {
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
