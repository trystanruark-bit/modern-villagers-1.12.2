package com.modernvillagers.villager;

import io.netty.buffer.ByteBuf;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.common.network.ByteBufUtils;

public class ModernTradeOffer {

    private ItemStack input1;
    private ItemStack input2;
    private ItemStack output;
    private int uses;
    private int maxUses;
    private int villagerXp;
    private float priceMultiplier;
    private int specialPriceDiff;

    public ModernTradeOffer(ItemStack input1, ItemStack input2, ItemStack output,
                            int maxUses, int villagerXp, float priceMultiplier) {
        this.input1 = input1.copy();
        this.input2 = input2.copy();
        this.output = output.copy();
        this.uses = 0;
        this.maxUses = maxUses;
        this.villagerXp = villagerXp;
        this.priceMultiplier = priceMultiplier;
        this.specialPriceDiff = 0;
    }

    public ModernTradeOffer(ItemStack input1, ItemStack output, int maxUses, int villagerXp, float priceMultiplier) {
        this(input1, ItemStack.EMPTY, output, maxUses, villagerXp, priceMultiplier);
    }

    public ItemStack getBaseInput1() {
        return input1;
    }

    public ItemStack getAdjustedInput1(int playerReputation) {
        if (input1.isEmpty()) return ItemStack.EMPTY;
        int baseCount = input1.getCount();
        int repDiff = -MathHelper.floor(playerReputation * priceMultiplier);
        int adjusted = MathHelper.clamp(baseCount + repDiff + specialPriceDiff, 1, input1.getMaxStackSize());
        ItemStack copy = input1.copy();
        copy.setCount(adjusted);
        return copy;
    }

    public ItemStack getInput2() {
        return input2;
    }

    public ItemStack getOutput() {
        return output;
    }

    public int getUses() {
        return uses;
    }

    public int getMaxUses() {
        return maxUses;
    }

    public boolean isOutOfStock() {
        return uses >= maxUses;
    }

    public void incrementUses() {
        this.uses++;
    }

    public void resetUses() {
        this.uses = 0;
    }

    public int getVillagerXp() {
        return villagerXp;
    }

    public float getPriceMultiplier() {
        return priceMultiplier;
    }

    public int getSpecialPriceDiff() {
        return specialPriceDiff;
    }

    public void setSpecialPriceDiff(int diff) {
        this.specialPriceDiff = diff;
    }

    public boolean matchesInputs(ItemStack slot1, ItemStack slot2, int playerReputation) {
        ItemStack req1 = getAdjustedInput1(playerReputation);
        if (!matchesStack(slot1, req1)) return false;
        if (input2.isEmpty()) return true;
        return matchesStack(slot2, input2);
    }

    private static boolean matchesStack(ItemStack given, ItemStack required) {
        if (required.isEmpty()) return true;
        if (given.isEmpty()) return false;
        if (given.getItem() != required.getItem()) return false;
        if (required.getHasSubtypes() && given.getMetadata() != required.getMetadata()) return false;
        return given.getCount() >= required.getCount();
    }

    public NBTTagCompound writeToNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag("Buy1", input1.writeToNBT(new NBTTagCompound()));
        if (!input2.isEmpty()) {
            tag.setTag("Buy2", input2.writeToNBT(new NBTTagCompound()));
        }
        tag.setTag("Sell", output.writeToNBT(new NBTTagCompound()));
        tag.setInteger("Uses", uses);
        tag.setInteger("MaxUses", maxUses);
        tag.setInteger("Xp", villagerXp);
        tag.setFloat("PriceMult", priceMultiplier);
        tag.setInteger("SpecialDiff", specialPriceDiff);
        return tag;
    }

    public static ModernTradeOffer readFromNBT(NBTTagCompound tag) {
        ItemStack in1 = new ItemStack(tag.getCompoundTag("Buy1"));
        ItemStack in2 = tag.hasKey("Buy2", 10) ? new ItemStack(tag.getCompoundTag("Buy2")) : ItemStack.EMPTY;
        ItemStack out = new ItemStack(tag.getCompoundTag("Sell"));
        ModernTradeOffer offer = new ModernTradeOffer(
            in1, in2, out,
            tag.getInteger("MaxUses"),
            tag.getInteger("Xp"),
            tag.getFloat("PriceMult")
        );
        offer.uses = tag.getInteger("Uses");
        offer.specialPriceDiff = tag.getInteger("SpecialDiff");
        return offer;
    }

    public void writeToBuf(ByteBuf buf) {
        ByteBufUtils.writeItemStack(buf, input1);
        ByteBufUtils.writeItemStack(buf, input2);
        ByteBufUtils.writeItemStack(buf, output);
        buf.writeInt(uses);
        buf.writeInt(maxUses);
        buf.writeInt(villagerXp);
        buf.writeFloat(priceMultiplier);
        buf.writeInt(specialPriceDiff);
    }

    public static ModernTradeOffer readFromBuf(ByteBuf buf) {
        ItemStack in1 = ByteBufUtils.readItemStack(buf);
        ItemStack in2 = ByteBufUtils.readItemStack(buf);
        ItemStack out = ByteBufUtils.readItemStack(buf);
        int uses = buf.readInt();
        int maxUses = buf.readInt();
        int xp = buf.readInt();
        float mult = buf.readFloat();
        int diff = buf.readInt();
        ModernTradeOffer offer = new ModernTradeOffer(in1, in2, out, maxUses, xp, mult);
        offer.uses = uses;
        offer.specialPriceDiff = diff;
        return offer;
    }
}
