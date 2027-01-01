package com.modernvillagers.villager.ai;

import com.modernvillagers.ModConfig;
import com.modernvillagers.init.ModBlocks;
import com.modernvillagers.villager.IModernVillager;
import com.modernvillagers.villager.ModernVillagerProvider;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.math.BlockPos;

import java.util.List;

/**
 * Afternoon socializing (9000-11000): villagers gather near the village Bell and share gossip.
 */
public class EntityAIGatherAtBell extends EntityAIBase {

    private final EntityVillager villager;
    private int cooldown = 0;

    public EntityAIGatherAtBell(EntityVillager villager) {
        this.villager = villager;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (!ModConfig.enableDailySchedule || !villager.isEntityAlive()) return false;
        long timeOfDay = villager.world.getWorldTime() % 24000L;
        if (timeOfDay < 9000L || timeOfDay > 11000L) return false;

        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data == null || data.isModdedProfession() || data.isSleeping()) return false;

        if (cooldown > 0) {
            cooldown--;
            return false;
        }
        cooldown = 100;

        if (data.getBellPos() == null || villager.world.getBlockState(data.getBellPos()).getBlock() != ModBlocks.BELL) {
            BlockPos bell = POIHelper.findNearestBell(villager.world, villager.getPosition(), ModConfig.poiSearchRadius);
            data.setBellPos(bell);
        }
        return data.getBellPos() != null;
    }

    @Override
    public void startExecuting() {
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data != null && data.getBellPos() != null) {
            BlockPos bell = data.getBellPos();
            villager.getNavigator().tryMoveToXYZ(
                bell.getX() + 0.5 + (villager.getRNG().nextDouble() - 0.5) * 4.0,
                bell.getY(),
                bell.getZ() + 0.5 + (villager.getRNG().nextDouble() - 0.5) * 4.0,
                0.55D
            );
        }
    }

    @Override
    public boolean shouldContinueExecuting() {
        long timeOfDay = villager.world.getWorldTime() % 24000L;
        return timeOfDay >= 9000L && timeOfDay <= 11000L && !villager.getNavigator().noPath();
    }

    @Override
    public void updateTask() {
        if (villager.ticksExisted % 60 == 0) {
            IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
            if (data == null) return;
            List<EntityVillager> nearby = villager.world.getEntitiesWithinAABB(
                EntityVillager.class, villager.getEntityBoundingBox().grow(5.0)
            );
            for (EntityVillager other : nearby) {
                if (other == villager) continue;
                IModernVillager otherData = other.getCapability(ModernVillagerProvider.CAPABILITY, null);
                if (otherData != null) {
                    data.getGossipManager().shareGossipWith(otherData.getGossipManager());
                }
            }
        }
    }
}
