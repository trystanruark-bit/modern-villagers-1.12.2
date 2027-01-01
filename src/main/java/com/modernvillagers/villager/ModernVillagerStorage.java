package com.modernvillagers.villager;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ModernVillagerStorage implements Capability.IStorage<IModernVillager> {

    @Nullable
    @Override
    public NBTBase writeNBT(Capability<IModernVillager> capability, IModernVillager instance, EnumFacing side) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setBoolean("Init", instance.isInitialized());
        tag.setBoolean("Modded", instance.isModdedProfession());
        tag.setString("Profession", instance.getProfession().getId());
        tag.setString("Biome", instance.getBiomeType().getId());
        tag.setInteger("Xp", instance.getXp());
        tag.setBoolean("Locked", instance.areTradesLocked());

        if (instance.getWorkstationPos() != null) {
            tag.setTag("WorkPos", NBTUtil.createPosTag(instance.getWorkstationPos()));
        }
        if (instance.getBedPos() != null) {
            tag.setTag("BedPos", NBTUtil.createPosTag(instance.getBedPos()));
        }
        if (instance.getBellPos() != null) {
            tag.setTag("BellPos", NBTUtil.createPosTag(instance.getBellPos()));
        }

        tag.setInteger("RestocksToday", instance.getRestocksToday());
        tag.setLong("LastRestockDay", instance.getLastRestockDay());
        tag.setLong("LastRestockTick", instance.getLastRestockTick());
        tag.setBoolean("Sleeping", instance.isSleeping());
        tag.setInteger("FoodPoints", instance.getFoodPoints());
        tag.setLong("LastBreedTick", instance.getLastBreedTick());

        NBTTagList offerList = new NBTTagList();
        for (ModernTradeOffer offer : instance.getOffers()) {
            offerList.appendTag(offer.writeToNBT());
        }
        tag.setTag("Offers", offerList);
        tag.setTag("Gossips", instance.getGossipManager().serializeNBT());
        return tag;
    }

    @Override
    public void readNBT(Capability<IModernVillager> capability, IModernVillager instance, EnumFacing side, NBTBase nbt) {
        if (!(nbt instanceof NBTTagCompound)) return;
        NBTTagCompound tag = (NBTTagCompound) nbt;
        instance.setInitialized(tag.getBoolean("Init"));
        instance.setModdedProfession(tag.getBoolean("Modded"));
        instance.setProfession(VillagerProfessionType.byId(tag.getString("Profession")));
        instance.setBiomeType(VillagerBiomeType.byId(tag.getString("Biome")));
        instance.setXp(tag.getInteger("Xp"));
        instance.setTradesLocked(tag.getBoolean("Locked"));

        instance.setWorkstationPos(tag.hasKey("WorkPos", 10) ? NBTUtil.getPosFromTag(tag.getCompoundTag("WorkPos")) : null);
        instance.setBedPos(tag.hasKey("BedPos", 10) ? NBTUtil.getPosFromTag(tag.getCompoundTag("BedPos")) : null);
        instance.setBellPos(tag.hasKey("BellPos", 10) ? NBTUtil.getPosFromTag(tag.getCompoundTag("BellPos")) : null);

        instance.setRestocksToday(tag.getInteger("RestocksToday"));
        instance.setLastRestockDay(tag.getLong("LastRestockDay"));
        instance.setLastRestockTick(tag.getLong("LastRestockTick"));
        instance.setSleeping(tag.getBoolean("Sleeping"));
        instance.setFoodPoints(tag.getInteger("FoodPoints"));
        instance.setLastBreedTick(tag.getLong("LastBreedTick"));

        List<ModernTradeOffer> offers = new ArrayList<>();
        NBTTagList offerList = tag.getTagList("Offers", 10);
        for (int i = 0; i < offerList.tagCount(); i++) {
            offers.add(ModernTradeOffer.readFromNBT(offerList.getCompoundTagAt(i)));
        }
        instance.setOffers(offers);
        instance.getGossipManager().deserializeNBT(tag.getTagList("Gossips", 10));
    }
}
