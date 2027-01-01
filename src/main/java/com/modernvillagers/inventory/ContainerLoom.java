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
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.BannerPattern;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ContainerLoom extends Container {

    public static final BannerPattern[] SELECTABLE_PATTERNS = new BannerPattern[] {
        BannerPattern.SQUARE_BOTTOM_LEFT, BannerPattern.SQUARE_BOTTOM_RIGHT,
        BannerPattern.SQUARE_TOP_LEFT, BannerPattern.SQUARE_TOP_RIGHT,
        BannerPattern.STRIPE_BOTTOM, BannerPattern.STRIPE_TOP,
        BannerPattern.STRIPE_LEFT, BannerPattern.STRIPE_RIGHT,
        BannerPattern.STRIPE_CENTER, BannerPattern.STRIPE_MIDDLE,
        BannerPattern.STRIPE_DOWNRIGHT, BannerPattern.STRIPE_DOWNLEFT,
        BannerPattern.STRIPE_SMALL, BannerPattern.CROSS,
        BannerPattern.STRAIGHT_CROSS, BannerPattern.TRIANGLE_BOTTOM,
        BannerPattern.TRIANGLE_TOP, BannerPattern.CIRCLE_MIDDLE,
        BannerPattern.RHOMBUS_MIDDLE, BannerPattern.BORDER
    };

    private final IInventory inputInv = new InventoryBasic("Loom", true, 2) {
        @Override
        public void markDirty() {
            super.markDirty();
            ContainerLoom.this.onCraftMatrixChanged(this);
        }
    };
    private final IInventory outputInv = new InventoryCraftResult();
    private final World world;
    private final BlockPos pos;
    private int selectedPattern = 0;

    public ContainerLoom(InventoryPlayer playerInv, World world, BlockPos pos) {
        this.world = world;
        this.pos = pos;

        this.addSlotToContainer(new Slot(inputInv, 0, 13, 26) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return stack.getItem() == Items.BANNER;
            }
        });
        this.addSlotToContainer(new Slot(inputInv, 1, 33, 26) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return stack.getItem() == Items.DYE;
            }
        });
        this.addSlotToContainer(new Slot(outputInv, 0, 143, 57) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public ItemStack onTake(EntityPlayer thePlayer, ItemStack stack) {
                inputInv.decrStackSize(0, 1);
                inputInv.decrStackSize(1, 1);
                if (!world.isRemote) {
                    world.playSound(null, pos, ModSounds.UI_LOOM_TAKE_RESULT, SoundCategory.BLOCKS, 1.0F, 1.0F);
                }
                updateResult();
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

    public int getSelectedPattern() {
        return selectedPattern;
    }

    public void selectPattern(int index) {
        if (index >= 0 && index < SELECTABLE_PATTERNS.length) {
            this.selectedPattern = index;
            if (!world.isRemote) {
                world.playSound(null, pos, ModSounds.UI_LOOM_SELECT_PATTERN, SoundCategory.BLOCKS, 0.8F, 1.0F);
            }
            updateResult();
        }
    }

    @Override
    public void onCraftMatrixChanged(IInventory inventoryIn) {
        super.onCraftMatrixChanged(inventoryIn);
        updateResult();
    }

    private void updateResult() {
        ItemStack banner = inputInv.getStackInSlot(0);
        ItemStack dye = inputInv.getStackInSlot(1);
        if (banner.isEmpty() || dye.isEmpty() || banner.getItem() != Items.BANNER || dye.getItem() != Items.DYE) {
            outputInv.setInventorySlotContents(0, ItemStack.EMPTY);
            return;
        }
        ItemStack out = banner.copy();
        out.setCount(1);
        NBTTagCompound blockEntityTag = out.getOrCreateSubCompound("BlockEntityTag");
        NBTTagList patterns = blockEntityTag.getTagList("Patterns", 10);
        if (patterns.tagCount() >= 6) {
            outputInv.setInventorySlotContents(0, ItemStack.EMPTY);
            return;
        }
        NBTTagCompound newPat = new NBTTagCompound();
        newPat.setString("Pattern", SELECTABLE_PATTERNS[selectedPattern].getHashname());
        newPat.setInteger("Color", dye.getMetadata());
        patterns.appendTag(newPat);
        blockEntityTag.setTag("Patterns", patterns);
        outputInv.setInventorySlotContents(0, out);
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
        return world.getBlockState(pos).getBlock() == ModBlocks.LOOM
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
            } else if (stack.getItem() == Items.BANNER) {
                if (!this.mergeItemStack(stack, 0, 1, false)) return ItemStack.EMPTY;
            } else if (stack.getItem() == Items.DYE) {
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
