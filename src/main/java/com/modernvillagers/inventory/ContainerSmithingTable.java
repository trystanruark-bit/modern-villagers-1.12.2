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
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ContainerSmithingTable extends Container {

    private final IInventory inputInv = new InventoryBasic("Smithing", true, 2) {
        @Override
        public void markDirty() {
            super.markDirty();
            ContainerSmithingTable.this.onCraftMatrixChanged(this);
        }
    };
    private final IInventory outputInv = new InventoryCraftResult();
    private final World world;
    private final BlockPos pos;

    public ContainerSmithingTable(InventoryPlayer playerInv, World world, BlockPos pos) {
        this.world = world;
        this.pos = pos;

        this.addSlotToContainer(new Slot(inputInv, 0, 27, 47));
        this.addSlotToContainer(new Slot(inputInv, 1, 76, 47));
        this.addSlotToContainer(new Slot(outputInv, 0, 134, 47) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public ItemStack onTake(EntityPlayer thePlayer, ItemStack stack) {
                inputInv.decrStackSize(0, 1);
                inputInv.decrStackSize(1, 1);
                if (!world.isRemote) {
                    world.playSound(null, pos, ModSounds.BLOCK_SMITHING_TABLE_USE, SoundCategory.BLOCKS, 1.0F, 1.0F);
                }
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
        ItemStack gear = inputInv.getStackInSlot(0);
        ItemStack mat = inputInv.getStackInSlot(1);

        if (gear.isEmpty() || mat.isEmpty()) {
            outputInv.setInventorySlotContents(0, ItemStack.EMPTY);
            return;
        }

        // XP-free durability repair with matching repair material (iron/gold/diamond/leather)
        if (gear.isItemStackDamageable() && gear.getItemDamage() > 0 && gear.getItem().getIsRepairable(gear, mat)) {
            ItemStack repaired = gear.copy();
            int heal = Math.max(1, repaired.getMaxDamage() / 3);
            repaired.setItemDamage(Math.max(0, repaired.getItemDamage() - heal));
            outputInv.setInventorySlotContents(0, repaired);
            return;
        }

        // Upgrade Iron gear -> Diamond gear with a Diamond (preserving all enchantments & name!)
        if (mat.getItem() == Items.DIAMOND) {
            Item upgraded = getDiamondUpgrade(gear.getItem());
            if (upgraded != null) {
                ItemStack out = new ItemStack(upgraded);
                if (gear.hasTagCompound()) {
                    out.setTagCompound(gear.getTagCompound().copy());
                }
                outputInv.setInventorySlotContents(0, out);
                return;
            }
        }

        outputInv.setInventorySlotContents(0, ItemStack.EMPTY);
    }

    private static Item getDiamondUpgrade(Item ironItem) {
        if (ironItem == Items.IRON_SWORD) return Items.DIAMOND_SWORD;
        if (ironItem == Items.IRON_PICKAXE) return Items.DIAMOND_PICKAXE;
        if (ironItem == Items.IRON_AXE) return Items.DIAMOND_AXE;
        if (ironItem == Items.IRON_SHOVEL) return Items.DIAMOND_SHOVEL;
        if (ironItem == Items.IRON_HOE) return Items.DIAMOND_HOE;
        if (ironItem == Items.IRON_HELMET) return Items.DIAMOND_HELMET;
        if (ironItem == Items.IRON_CHESTPLATE) return Items.DIAMOND_CHESTPLATE;
        if (ironItem == Items.IRON_LEGGINGS) return Items.DIAMOND_LEGGINGS;
        if (ironItem == Items.IRON_BOOTS) return Items.DIAMOND_BOOTS;
        return null;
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
        return world.getBlockState(pos).getBlock() == ModBlocks.SMITHING_TABLE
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
                if (!this.mergeItemStack(stack, 3, 39, true)) return ItemStack.EMPTY;
                slot.onSlotChange(stack, result);
            } else if (index == 0 || index == 1) {
                if (!this.mergeItemStack(stack, 3, 39, false)) return ItemStack.EMPTY;
            } else if (stack.getItem() instanceof ItemTool || stack.getItem() instanceof ItemSword || stack.getItem() instanceof ItemArmor) {
                if (!this.mergeItemStack(stack, 0, 1, false)) return ItemStack.EMPTY;
            } else if (!this.mergeItemStack(stack, 1, 2, false)) {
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
