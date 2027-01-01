package com.modernvillagers.villager.ai;

import com.modernvillagers.ModConfig;
import com.modernvillagers.villager.IModernVillager;
import com.modernvillagers.villager.ModernTradeOffer;
import com.modernvillagers.villager.ModernVillagerProvider;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;

/**
 * During work hours (2000-9000), villagers walk to their claimed workstation and restock
 * depleted trades up to ModConfig.restocksPerDay times per Minecraft day.
 */
public class EntityAIRestockAtWorkstation extends EntityAIBase {

    private final EntityVillager villager;
    private int checkCooldown = 0;

    public EntityAIRestockAtWorkstation(EntityVillager villager) {
        this.villager = villager;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (villager.isChild() || !villager.isEntityAlive()) return false;
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data == null || data.isModdedProfession() || data.isSleeping()) return false;
        if (!data.getProfession().isWorkProfession() || data.getWorkstationPos() == null) return false;

        long timeOfDay = villager.world.getWorldTime() % 24000L;
        if (timeOfDay < 2000L || timeOfDay > 9000L) return false;

        if (checkCooldown > 0) {
            checkCooldown--;
            return false;
        }
        checkCooldown = 60;

        long worldDay = villager.world.getWorldTime() / 24000L;
        long worldTick = villager.world.getTotalWorldTime();

        int restocksToday = (worldDay == data.getLastRestockDay()) ? data.getRestocksToday() : 0;
        if (restocksToday >= ModConfig.restocksPerDay) return false;
        if (worldTick - data.getLastRestockTick() < ModConfig.minTicksBetweenRestocks) return false;

        // Only restock if at least one offer has been used
        boolean anyUsed = false;
        for (ModernTradeOffer offer : data.getOffers()) {
            if (offer.getUses() > 0) {
                anyUsed = true;
                break;
            }
        }
        return anyUsed;
    }

    @Override
    public void startExecuting() {
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data != null && data.getWorkstationPos() != null) {
            BlockPos pos = data.getWorkstationPos();
            villager.getNavigator().tryMoveToXYZ(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.55D);
        }
    }

    @Override
    public boolean shouldContinueExecuting() {
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data == null || data.getWorkstationPos() == null) return false;
        return villager.getDistanceSqToCenter(data.getWorkstationPos()) > 4.0 && !villager.getNavigator().noPath();
    }

    @Override
    public void updateTask() {
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data == null || data.getWorkstationPos() == null) return;
        BlockPos pos = data.getWorkstationPos();
        if (villager.getDistanceSqToCenter(pos) <= 5.0) {
            performRestock(data, pos);
        }
    }

    @Override
    public void resetTask() {
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data != null && data.getWorkstationPos() != null
            && villager.getDistanceSqToCenter(data.getWorkstationPos()) <= 6.25) {
            performRestock(data, data.getWorkstationPos());
        }
    }

    private void performRestock(IModernVillager data, BlockPos pos) {
        long worldDay = villager.world.getWorldTime() / 24000L;
        long worldTick = villager.world.getTotalWorldTime();
        data.restockAllOffers(worldDay, worldTick);
        villager.world.playSound(null, pos, data.getProfession().getWorkSound(), SoundCategory.NEUTRAL, 0.9F, 1.0F);
        POIHelper.spawnParticlesAtBlock(villager.world, pos, EnumParticleTypes.VILLAGER_HAPPY, 8);
        POIHelper.spawnParticlesAtEntity(villager, EnumParticleTypes.VILLAGER_HAPPY, 8);
    }
}
