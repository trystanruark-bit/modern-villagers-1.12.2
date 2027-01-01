package com.modernvillagers.villager;

import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ModernVillagerCapability implements IModernVillager {

    private boolean initialized = false;
    private boolean moddedProfession = false;
    private VillagerProfessionType profession = VillagerProfessionType.NONE;
    private VillagerBiomeType biomeType = VillagerBiomeType.PLAINS;
    private VillagerLevel level = VillagerLevel.NOVICE;
    private int xp = 0;
    private boolean tradesLocked = false;

    @Nullable private BlockPos workstationPos = null;
    @Nullable private BlockPos bedPos = null;
    @Nullable private BlockPos bellPos = null;

    private int restocksToday = 0;
    private long lastRestockDay = -1;
    private long lastRestockTick = -10000;

    private boolean sleeping = false;
    private long panicUntilTick = 0;
    private int foodPoints = 0;
    private long lastBreedTick = -10000;

    private List<ModernTradeOffer> offers = new ArrayList<>();
    private final GossipManager gossipManager = new GossipManager();

    @Override
    public boolean isInitialized() { return initialized; }

    @Override
    public void setInitialized(boolean initialized) { this.initialized = initialized; }

    @Override
    public boolean isModdedProfession() { return moddedProfession; }

    @Override
    public void setModdedProfession(boolean modded) { this.moddedProfession = modded; }

    @Override
    public VillagerProfessionType getProfession() { return profession; }

    @Override
    public void setProfession(VillagerProfessionType profession) {
        this.profession = profession != null ? profession : VillagerProfessionType.NONE;
    }

    @Override
    public VillagerBiomeType getBiomeType() { return biomeType; }

    @Override
    public void setBiomeType(VillagerBiomeType biomeType) {
        this.biomeType = biomeType != null ? biomeType : VillagerBiomeType.PLAINS;
    }

    @Override
    public VillagerLevel getLevel() { return level; }

    public void setLevel(VillagerLevel level) {
        this.level = level != null ? level : VillagerLevel.NOVICE;
    }

    @Override
    public int getXp() { return xp; }

    @Override
    public void setXp(int xp) {
        this.xp = Math.max(0, xp);
        this.level = VillagerLevel.fromXp(this.xp);
    }

    @Override
    public boolean addXp(int amount, Random rand) {
        if (amount <= 0) return false;
        VillagerLevel oldLevel = this.level;
        this.xp += amount;
        VillagerLevel newLevel = VillagerLevel.fromXp(this.xp);
        if (newLevel.getLevel() > oldLevel.getLevel()) {
            for (int l = oldLevel.getLevel() + 1; l <= newLevel.getLevel(); l++) {
                VillagerLevel tier = VillagerLevel.fromLevel(l);
                this.level = tier;
                generateOffersForLevel(tier, rand);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean areTradesLocked() { return tradesLocked; }

    @Override
    public void setTradesLocked(boolean locked) { this.tradesLocked = locked; }

    @Nullable
    @Override
    public BlockPos getWorkstationPos() { return workstationPos; }

    @Override
    public void setWorkstationPos(@Nullable BlockPos pos) { this.workstationPos = pos; }

    @Nullable
    @Override
    public BlockPos getBedPos() { return bedPos; }

    @Override
    public void setBedPos(@Nullable BlockPos pos) { this.bedPos = pos; }

    @Nullable
    @Override
    public BlockPos getBellPos() { return bellPos; }

    @Override
    public void setBellPos(@Nullable BlockPos pos) { this.bellPos = pos; }

    @Override
    public int getRestocksToday() { return restocksToday; }

    @Override
    public void setRestocksToday(int count) { this.restocksToday = count; }

    @Override
    public long getLastRestockDay() { return lastRestockDay; }

    @Override
    public void setLastRestockDay(long day) { this.lastRestockDay = day; }

    @Override
    public long getLastRestockTick() { return lastRestockTick; }

    @Override
    public void setLastRestockTick(long tick) { this.lastRestockTick = tick; }

    @Override
    public boolean isSleeping() { return sleeping; }

    @Override
    public void setSleeping(boolean sleeping) { this.sleeping = sleeping; }

    @Override
    public long getPanicUntilTick() { return panicUntilTick; }

    @Override
    public void setPanicUntilTick(long tick) { this.panicUntilTick = tick; }

    @Override
    public int getFoodPoints() { return foodPoints; }

    @Override
    public void setFoodPoints(int points) { this.foodPoints = Math.max(0, points); }

    @Override
    public void addFoodPoints(int delta) { this.foodPoints = Math.max(0, this.foodPoints + delta); }

    @Override
    public long getLastBreedTick() { return lastBreedTick; }

    @Override
    public void setLastBreedTick(long tick) { this.lastBreedTick = tick; }

    @Override
    public List<ModernTradeOffer> getOffers() { return offers; }

    @Override
    public void setOffers(List<ModernTradeOffer> offers) {
        this.offers = new ArrayList<>(offers);
    }

    @Override
    public void generateOffersForLevel(VillagerLevel tier, Random rand) {
        if (!profession.isWorkProfession()) return;
        List<ModernTradeOffer> newOffers = TradeTableRegistry.rollTrades(profession, tier, rand);
        this.offers.addAll(newOffers);
    }

    @Override
    public void resetProfessionAndTrades() {
        if (tradesLocked) return;
        this.profession = VillagerProfessionType.NONE;
        this.level = VillagerLevel.NOVICE;
        this.xp = 0;
        this.workstationPos = null;
        this.offers.clear();
    }

    @Override
    public void restockAllOffers(long worldDay, long worldTick) {
        if (worldDay != lastRestockDay) {
            lastRestockDay = worldDay;
            restocksToday = 0;
        }
        for (ModernTradeOffer offer : offers) {
            offer.resetUses();
        }
        restocksToday++;
        lastRestockTick = worldTick;
    }

    @Override
    public GossipManager getGossipManager() { return gossipManager; }
}
