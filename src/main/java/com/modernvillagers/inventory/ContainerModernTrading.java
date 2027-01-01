package com.modernvillagers.inventory;

import com.modernvillagers.network.ModNetwork;
import com.modernvillagers.network.PacketSyncTrades;
import com.modernvillagers.network.PacketSyncVillager;
import com.modernvillagers.villager.IModernVillager;
import com.modernvillagers.villager.ModernTradeOffer;
import com.modernvillagers.villager.ModernVillagerProvider;
import com.modernvillagers.villager.VillagerLevel;
import com.modernvillagers.villager.VillagerProfessionType;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.SoundCategory;

import java.util.ArrayList;
import java.util.List;

public class ContainerModernTrading extends Container {

    private final EntityVillager villager;
    private final EntityPlayer player;
    private final IModernVillager villagerData;

    private final IInventory paymentInv = new InventoryBasic("TradeInput", true, 2) {
        @Override
        public void markDirty() {
            super.markDirty();
            ContainerModernTrading.this.onCraftMatrixChanged(this);
        }
    };
    private final IInventory resultInv = new InventoryCraftResult();

    private List<ModernTradeOffer> clientOffers = new ArrayList<>();
    private VillagerProfessionType clientProfession = VillagerProfessionType.NONE;
    private int clientXp = 0;
    private int clientReputation = 0;
    private int selectedTradeIndex = 0;
    private boolean needsInitialSync = true;

    public ContainerModernTrading(InventoryPlayer playerInv, EntityVillager villager, EntityPlayer player) {
        this.villager = villager;
        this.player = player;
        this.villagerData = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);

        if (villagerData != null) {
            this.clientOffers = new ArrayList<>(villagerData.getOffers());
            this.clientProfession = villagerData.getProfession();
            this.clientXp = villagerData.getXp();
            this.clientReputation = villagerData.getGossipManager().getReputation(player.getUniqueID());
        }

        // Trade input & output slots (aligned with 276x166 modern merchant layout)
        this.addSlotToContainer(new Slot(paymentInv, 0, 136, 37));
        this.addSlotToContainer(new Slot(paymentInv, 1, 162, 37));
        this.addSlotToContainer(new Slot(resultInv, 0, 220, 37) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public ItemStack onTake(EntityPlayer thePlayer, ItemStack stack) {
                onTradeCompleted(thePlayer);
                return stack;
            }
        });

        // Player inventory (shifted right by +100 for left trade sidebar)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 108 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlotToContainer(new Slot(playerInv, col, 108 + col * 18, 142));
        }

        if (!player.world.isRemote && player instanceof EntityPlayerMP && villagerData != null) {
            villager.setCustomer(player);
            needsInitialSync = true;
        }
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (needsInitialSync && !player.world.isRemote && player instanceof EntityPlayerMP && villagerData != null) {
            needsInitialSync = false;
            syncTradesToPlayer((EntityPlayerMP) player);
        }
    }

    public void syncTradesToPlayer(EntityPlayerMP mp) {
        if (villagerData == null) return;
        int rep = villagerData.getGossipManager().getReputation(mp.getUniqueID());
        ModNetwork.INSTANCE.sendTo(
            new PacketSyncTrades(villagerData.getProfession(), villagerData.getXp(), rep, villagerData.getOffers()),
            mp
        );
    }

    public void applyClientSync(VillagerProfessionType prof, int xp, int rep, List<ModernTradeOffer> offers) {
        this.clientProfession = prof;
        this.clientXp = xp;
        this.clientReputation = rep;
        this.clientOffers = new ArrayList<>(offers);
        if (clientOffers.isEmpty()) {
            selectedTradeIndex = -1;
        } else if (selectedTradeIndex < 0 || selectedTradeIndex >= clientOffers.size()) {
            selectedTradeIndex = 0;
        }
        updateTradeOutput();
    }

    public List<ModernTradeOffer> getOffers() {
        return player.world.isRemote ? clientOffers : (villagerData != null ? villagerData.getOffers() : clientOffers);
    }

    public VillagerProfessionType getProfession() {
        return player.world.isRemote ? clientProfession : (villagerData != null ? villagerData.getProfession() : clientProfession);
    }

    public int getVillagerXp() {
        return player.world.isRemote ? clientXp : (villagerData != null ? villagerData.getXp() : clientXp);
    }

    public VillagerLevel getVillagerLevel() {
        return VillagerLevel.fromXp(getVillagerXp());
    }

    public int getPlayerReputation() {
        return player.world.isRemote ? clientReputation : (villagerData != null ? villagerData.getGossipManager().getReputation(player.getUniqueID()) : 0);
    }

    public int getSelectedTradeIndex() {
        return selectedTradeIndex;
    }

    public void selectAndAutofillTrade(int index) {
        List<ModernTradeOffer> offers = getOffers();
        if (index < 0 || index >= offers.size()) return;
        this.selectedTradeIndex = index;

        if (!player.world.isRemote) {
            returnPaymentSlotsToPlayer();
            ModernTradeOffer offer = offers.get(index);
            if (!offer.isOutOfStock()) {
                ItemStack req1 = offer.getAdjustedInput1(getPlayerReputation());
                ItemStack req2 = offer.getInput2();
                pullFromPlayerInventory(req1, 0);
                if (!req2.isEmpty()) {
                    pullFromPlayerInventory(req2, 1);
                }
            }
            updateTradeOutput();
            detectAndSendChanges();
        } else {
            updateTradeOutput();
        }
    }

    private void returnPaymentSlotsToPlayer() {
        for (int i = 0; i < 2; i++) {
            ItemStack stack = paymentInv.removeStackFromSlot(i);
            if (!stack.isEmpty()) {
                if (!player.inventory.addItemStackToInventory(stack)) {
                    player.dropItem(stack, false);
                }
            }
        }
    }

    private void pullFromPlayerInventory(ItemStack required, int targetSlot) {
        if (required.isEmpty()) return;
        ItemStack accumulated = ItemStack.EMPTY;
        int maxPull = required.getMaxStackSize();
        for (int i = 0; i < player.inventory.mainInventory.size(); i++) {
            ItemStack invStack = player.inventory.mainInventory.get(i);
            if (invStack.isEmpty()) continue;
            if (invStack.getItem() == required.getItem()
                && (!required.getHasSubtypes() || invStack.getMetadata() == required.getMetadata())) {
                if (accumulated.isEmpty()) {
                    accumulated = invStack.copy();
                    player.inventory.mainInventory.set(i, ItemStack.EMPTY);
                } else if (ItemStack.areItemStackTagsEqual(accumulated, invStack)) {
                    int space = maxPull - accumulated.getCount();
                    int take = Math.min(space, invStack.getCount());
                    accumulated.grow(take);
                    invStack.shrink(take);
                    if (invStack.isEmpty()) {
                        player.inventory.mainInventory.set(i, ItemStack.EMPTY);
                    }
                }
                if (accumulated.getCount() >= maxPull) break;
            }
        }
        if (!accumulated.isEmpty()) {
            paymentInv.setInventorySlotContents(targetSlot, accumulated);
        }
    }

    @Override
    public void onCraftMatrixChanged(IInventory inventoryIn) {
        super.onCraftMatrixChanged(inventoryIn);
        updateTradeOutput();
    }

    private void updateTradeOutput() {
        List<ModernTradeOffer> offers = getOffers();
        if (offers.isEmpty()) {
            resultInv.setInventorySlotContents(0, ItemStack.EMPTY);
            return;
        }
        ItemStack s1 = paymentInv.getStackInSlot(0);
        ItemStack s2 = paymentInv.getStackInSlot(1);
        int rep = getPlayerReputation();

        // Strictly respect the player's selected trade row (never jump to another trade!)
        if (selectedTradeIndex >= 0 && selectedTradeIndex < offers.size()) {
            ModernTradeOffer selected = offers.get(selectedTradeIndex);
            if (!selected.isOutOfStock() && selected.matchesInputs(s1, s2, rep)) {
                resultInv.setInventorySlotContents(0, selected.getOutput().copy());
            } else {
                resultInv.setInventorySlotContents(0, ItemStack.EMPTY);
            }
            return;
        }

        // Only if NO trade is selected yet (-1), prefer 2-input matches over 1-input matches
        if (!s1.isEmpty()) {
            int bestMatch = -1;
            for (int i = 0; i < offers.size(); i++) {
                ModernTradeOffer offer = offers.get(i);
                if (!offer.isOutOfStock() && offer.matchesInputs(s1, s2, rep)) {
                    if (!s2.isEmpty() && !offer.getInput2().isEmpty()) {
                        bestMatch = i;
                        break;
                    }
                    if (bestMatch == -1) {
                        bestMatch = i;
                    }
                }
            }
            if (bestMatch != -1) {
                selectedTradeIndex = bestMatch;
                resultInv.setInventorySlotContents(0, offers.get(bestMatch).getOutput().copy());
                return;
            }
        }
        resultInv.setInventorySlotContents(0, ItemStack.EMPTY);
    }

    private void onTradeCompleted(EntityPlayer thePlayer) {
        List<ModernTradeOffer> offers = getOffers();
        if (selectedTradeIndex < 0 || selectedTradeIndex >= offers.size()) return;
        ModernTradeOffer offer = offers.get(selectedTradeIndex);
        int rep = getPlayerReputation();
        ItemStack req1 = offer.getAdjustedInput1(rep);
        ItemStack req2 = offer.getInput2();

        paymentInv.decrStackSize(0, req1.getCount());
        if (!req2.isEmpty()) {
            paymentInv.decrStackSize(1, req2.getCount());
        }

        if (!thePlayer.world.isRemote && villagerData != null) {
            offer.incrementUses();
            villagerData.setTradesLocked(true);
            villagerData.getGossipManager().addTradeBonus(thePlayer.getUniqueID());

            boolean leveledUp = villagerData.addXp(offer.getVillagerXp(), villager.getRNG());
            if (leveledUp) {
                villager.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 200, 0));
                villager.world.setEntityState(villager, (byte) 14); // happy particles
                ModNetwork.INSTANCE.sendToAllTracking(new PacketSyncVillager(villager, villagerData), villager);
            }

            villager.world.playSound(null, villager.getPosition(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 1.0F, 1.0F);
            int orbXp = 3 + villager.getRNG().nextInt(4);
            villager.world.spawnEntity(new EntityXPOrb(villager.world, villager.posX, villager.posY + 0.5, villager.posZ, orbXp));

            if (thePlayer instanceof EntityPlayerMP) {
                syncTradesToPlayer((EntityPlayerMP) thePlayer);
            }
        }
        updateTradeOutput();
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return villager.isEntityAlive() && playerIn.getDistanceSq(villager) <= 64.0;
    }

    @Override
    public void onContainerClosed(EntityPlayer playerIn) {
        super.onContainerClosed(playerIn);
        if (!playerIn.world.isRemote) {
            villager.setCustomer(null);
            this.clearContainer(playerIn, playerIn.world, paymentInv);
        }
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
            } else if (index >= 3 && index < 30) {
                if (!this.mergeItemStack(stack, 30, 39, false)) return ItemStack.EMPTY;
            } else if (index >= 30 && index < 39) {
                if (!this.mergeItemStack(stack, 3, 30, false)) return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY);
            else slot.onSlotChanged();
            if (stack.getCount() == result.getCount()) return ItemStack.EMPTY;
            slot.onTake(playerIn, stack);
        }
        return result;
    }
}
