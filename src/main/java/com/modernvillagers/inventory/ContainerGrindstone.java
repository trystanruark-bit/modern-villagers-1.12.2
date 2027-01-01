package com.modernvillagers.inventory;

import com.modernvillagers.init.ModBlocks;
import com.modernvillagers.init.ModSounds;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.item.EntityXPOrb;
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

import java.util.HashMap;
import java.util.Map;

public class ContainerGrindstone extends Container {

    private final IInventory inputInv = new InventoryBasic("Grindstone", true, 2) {
        @Override
        public void markDirty() {
            super.markDirty();
            ContainerGrindstone.this.onCraftMatrixChanged(this);
        }
    };
    private final IInventory outputInv = new InventoryCraftResult();
    private final World world;
    private final BlockPos pos;
    private int storedXp = 0;

    public ContainerGrindstone(InventoryPlayer playerInv, World world, BlockPos pos) {
        this.world = world;
        this.pos = pos;

        this.addSlotToContainer(new Slot(inputInv, 0, 49, 19));
        this.addSlotToContainer(new Slot(inputInv, 1, 49, 40));
        this.addSlotToContainer(new Slot(outputInv, 0, 129, 34) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public ItemStack onTake(EntityPlayer thePlayer, ItemStack stack) {
                if (!world.isRemote) {
                    if (storedXp > 0) {
                        int xp = storedXp;
                        while (xp > 0) {
                            int split = EntityXPOrb.getXPSplit(xp);
                            xp -= split;
                            world.spawnEntity(new EntityXPOrb(world, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, split));
                        }
                    }
                    world.playSound(null, pos, ModSounds.BLOCK_GRINDSTONE_USE, SoundCategory.BLOCKS, 1.0F, 1.0F);
                }
                inputInv.setInventorySlotContents(0, ItemStack.EMPTY);
                inputInv.setInventorySlotContents(1, ItemStack.EMPTY);
                storedXp = 0;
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
        updateResult();
    }

    private void updateResult() {
        ItemStack top = inputInv.getStackInSlot(0);
        ItemStack bot = inputInv.getStackInSlot(1);
        storedXp = 0;

        if (top.isEmpty() && bot.isEmpty()) {
            outputInv.setInventorySlotContents(0, ItemStack.EMPTY);
            return;
        }

        boolean bothPresent = !top.isEmpty() && !bot.isEmpty();
        if (bothPresent) {
            if (top.getItem() != bot.getItem() || !top.isItemStackDamageable() || top.getCount() > 1 || bot.getCount() > 1) {
                outputInv.setInventorySlotContents(0, ItemStack.EMPTY);
                return;
            }
            int maxDmg = top.getMaxDamage();
            int rem1 = maxDmg - top.getItemDamage();
            int rem2 = maxDmg - bot.getItemDamage();
            int combined = Math.min(maxDmg, rem1 + rem2 + maxDmg * 5 / 100);
            ItemStack result = new ItemStack(top.getItem());
            result.setItemDamage(Math.max(0, maxDmg - combined));

            Map<Enchantment, Integer> curses = new HashMap<>();
            storedXp += extractXpAndCurses(top, curses);
            storedXp += extractXpAndCurses(bot, curses);
            if (!curses.isEmpty()) {
                EnchantmentHelper.setEnchantments(curses, result);
            }
            outputInv.setInventorySlotContents(0, result);
        } else {
            ItemStack single = !top.isEmpty() ? top : bot;
            if (single.getCount() > 1) {
                outputInv.setInventorySlotContents(0, ItemStack.EMPTY);
                return;
            }
            Map<Enchantment, Integer> enchants = EnchantmentHelper.getEnchantments(single);
            if (enchants.isEmpty()) {
                outputInv.setInventorySlotContents(0, ItemStack.EMPTY);
                return;
            }
            Map<Enchantment, Integer> curses = new HashMap<>();
            storedXp = extractXpAndCurses(single, curses);
            if (storedXp <= 0 && curses.size() == enchants.size()) {
                // Only curses present, cannot disenchant
                outputInv.setInventorySlotContents(0, ItemStack.EMPTY);
                return;
            }
            ItemStack result;
            if (single.getItem() == Items.ENCHANTED_BOOK && curses.isEmpty()) {
                result = new ItemStack(Items.BOOK);
            } else {
                result = single.copy();
                EnchantmentHelper.setEnchantments(curses, result);
                if (result.hasTagCompound() && result.getTagCompound().hasKey("RepairCost")) {
                    result.getTagCompound().removeTag("RepairCost");
                }
            }
            outputInv.setInventorySlotContents(0, result);
        }
    }

    private int extractXpAndCurses(ItemStack stack, Map<Enchantment, Integer> cursesOut) {
        int xp = 0;
        Map<Enchantment, Integer> enchants = EnchantmentHelper.getEnchantments(stack);
        for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet()) {
            Enchantment ench = entry.getKey();
            int lvl = entry.getValue();
            if (ench.isCurse()) {
                cursesOut.put(ench, lvl);
            } else {
                xp += Math.max(1, ench.getMinEnchantability(lvl) / 2);
            }
        }
        return xp;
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
        return world.getBlockState(pos).getBlock() == ModBlocks.GRINDSTONE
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
            } else if (!this.mergeItemStack(stack, 0, 2, false)) {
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
