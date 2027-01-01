package com.modernvillagers.villager;

import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

public interface IModernVillager {

    boolean isInitialized();
    void setInitialized(boolean initialized);

    boolean isModdedProfession();
    void setModdedProfession(boolean modded);

    VillagerProfessionType getProfession();
    void setProfession(VillagerProfessionType profession);

    VillagerBiomeType getBiomeType();
    void setBiomeType(VillagerBiomeType biomeType);

    VillagerLevel getLevel();
    int getXp();
    void setXp(int xp);
    boolean addXp(int amount, Random rand);

    boolean areTradesLocked();
    void setTradesLocked(boolean locked);

    @Nullable BlockPos getWorkstationPos();
    void setWorkstationPos(@Nullable BlockPos pos);

    @Nullable BlockPos getBedPos();
    void setBedPos(@Nullable BlockPos pos);

    @Nullable BlockPos getBellPos();
    void setBellPos(@Nullable BlockPos pos);

    int getRestocksToday();
    void setRestocksToday(int count);

    long getLastRestockDay();
    void setLastRestockDay(long day);

    long getLastRestockTick();
    void setLastRestockTick(long tick);

    boolean isSleeping();
    void setSleeping(boolean sleeping);

    long getPanicUntilTick();
    void setPanicUntilTick(long tick);

    int getFoodPoints();
    void setFoodPoints(int points);
    void addFoodPoints(int delta);

    long getLastBreedTick();
    void setLastBreedTick(long tick);

    List<ModernTradeOffer> getOffers();
    void setOffers(List<ModernTradeOffer> offers);
    void generateOffersForLevel(VillagerLevel level, Random rand);
    void resetProfessionAndTrades();
    void restockAllOffers(long worldDay, long worldTick);

    GossipManager getGossipManager();
}
