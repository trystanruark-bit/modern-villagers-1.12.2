package com.modernvillagers.villager.ai;

import com.modernvillagers.ModConfig;
import com.modernvillagers.network.ModNetwork;
import com.modernvillagers.network.PacketSyncVillager;
import com.modernvillagers.villager.IModernVillager;
import com.modernvillagers.villager.ModernVillagerProvider;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;

/**
 * Claims an unclaimed bed and makes the villager walk to and sleep in their bed at night
 * (12000-24000) or whenever a nearby Bell alarm is active.
 */
public class EntityAIFindAndSleepInBed extends EntityAIBase {

    private final EntityVillager villager;
    private int scanCooldown = 0;

    public EntityAIFindAndSleepInBed(EntityVillager villager) {
        this.villager = villager;
        this.setMutexBits(3);
    }

    private boolean shouldSleepNow(IModernVillager data) {
        long timeOfDay = villager.world.getWorldTime() % 24000L;
        boolean isNight = timeOfDay >= 12000L && timeOfDay < 24000L;
        boolean bellAlarm = villager.world.getTotalWorldTime() < data.getPanicUntilTick();
        return isNight || bellAlarm;
    }

    @Override
    public boolean shouldExecute() {
        if (!ModConfig.enableDailySchedule || !villager.isEntityAlive()) return false;
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data == null || data.isModdedProfession()) return false;

        // Validate existing bed
        if (data.getBedPos() != null && !POIHelper.isBedHead(villager.world, data.getBedPos())) {
            data.setBedPos(null);
            POIHelper.spawnParticlesAtEntity(villager, EnumParticleTypes.VILLAGER_ANGRY, 6);
            if (data.isSleeping()) {
                wakeUp(data);
            }
        }

        // Claim a bed if we don't have one
        if (data.getBedPos() == null) {
            if (scanCooldown > 0) {
                scanCooldown--;
            } else {
                scanCooldown = 20 + villager.getRNG().nextInt(20);
                BlockPos bed = POIHelper.findNearestUnclaimedBed(villager, ModConfig.poiSearchRadius, false);
                if (bed != null) {
                    data.setBedPos(bed);
                    POIHelper.spawnParticlesAtBlock(villager.world, bed, EnumParticleTypes.VILLAGER_HAPPY, 8);
                    POIHelper.spawnParticlesAtEntity(villager, EnumParticleTypes.VILLAGER_HAPPY, 8);
                    ModNetwork.INSTANCE.sendToAllTracking(new PacketSyncVillager(villager, data), villager);
                }
            }
        }

        if (!shouldSleepNow(data)) {
            if (data.isSleeping()) {
                wakeUp(data);
            }
            return false;
        }

        return data.getBedPos() != null;
    }

    @Override
    public void startExecuting() {
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data != null && data.getBedPos() != null) {
            BlockPos bed = data.getBedPos();
            villager.getNavigator().tryMoveToXYZ(bed.getX() + 0.5, bed.getY() + 0.5, bed.getZ() + 0.5, 0.7D);
        }
    }

    @Override
    public boolean shouldContinueExecuting() {
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data == null || data.getBedPos() == null) return false;
        if (!POIHelper.isBedHead(villager.world, data.getBedPos())) return false;
        return shouldSleepNow(data);
    }

    @Override
    public void updateTask() {
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data == null || data.getBedPos() == null) return;
        BlockPos bed = data.getBedPos();
        double distSq = villager.getDistanceSqToCenter(bed);

        if (distSq <= 4.0) {
            villager.getNavigator().clearPath();
            villager.setPosition(bed.getX() + 0.5, bed.getY() + 0.6875, bed.getZ() + 0.5);
            villager.motionX = 0;
            villager.motionY = 0;
            villager.motionZ = 0;
            if (!data.isSleeping()) {
                data.setSleeping(true);
                ModNetwork.INSTANCE.sendToAllTracking(new PacketSyncVillager(villager, data), villager);
            }
        } else if (villager.getNavigator().noPath() && villager.ticksExisted % 20 == 0) {
            villager.getNavigator().tryMoveToXYZ(bed.getX() + 0.5, bed.getY() + 0.5, bed.getZ() + 0.5, 0.7D);
        }
    }

    @Override
    public void resetTask() {
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data != null && data.isSleeping()) {
            wakeUp(data);
        }
    }

    private void wakeUp(IModernVillager data) {
        data.setSleeping(false);
        ModNetwork.INSTANCE.sendToAllTracking(new PacketSyncVillager(villager, data), villager);
    }
}
