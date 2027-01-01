package com.modernvillagers.villager.ai;

import com.modernvillagers.ModConfig;
import com.modernvillagers.network.ModNetwork;
import com.modernvillagers.network.PacketSyncVillager;
import com.modernvillagers.villager.IModernVillager;
import com.modernvillagers.villager.ModernVillagerProvider;
import com.modernvillagers.villager.VillagerBiomeType;
import com.modernvillagers.villager.VillagerProfessionType;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;

import java.util.List;

/**
 * Replaces 1.12.2 door-counting breeding with modern 1.14+ bed & food-based breeding:
 * - Each parent needs >= 12 food points (3 bread or 12 carrots/potatoes/beetroots).
 * - Parents court each other with visible heart particles.
 * - Requires at least one unclaimed bed with 2 non-solid blocks of headroom nearby;
 *   if none exists, emits angry particles (just like 1.14+) without consuming food.
 * - Spawns a baby villager with the biome outfit of its birthplace and claims the free bed.
 */
public class EntityAIModernBreed extends EntityAIBase {

    private final EntityVillager villager;
    private EntityVillager partner;
    private int breedTimer = 0;
    private int checkCooldown = 0;

    public EntityAIModernBreed(EntityVillager villager) {
        this.villager = villager;
        this.setMutexBits(3);
    }

    private boolean isWilling(EntityVillager v, IModernVillager data) {
        if (v.isChild() || !v.isEntityAlive() || data == null) return false;
        if (data.isSleeping() || data.isModdedProfession()) return false;
        if (data.getFoodPoints() < 12) return false;
        return v.world.getTotalWorldTime() - data.getLastBreedTick() >= 6000L;
    }

    @Override
    public boolean shouldExecute() {
        if (!ModConfig.enableBedBreeding || villager.isChild()) return false;
        if (checkCooldown > 0) {
            checkCooldown--;
            return false;
        }
        checkCooldown = 30 + villager.getRNG().nextInt(30);

        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (!isWilling(villager, data)) return false;

        List<EntityVillager> candidates = villager.world.getEntitiesWithinAABB(
            EntityVillager.class, villager.getEntityBoundingBox().grow(16.0, 4.0, 16.0)
        );
        for (EntityVillager other : candidates) {
            if (other == villager) continue;
            IModernVillager otherData = other.getCapability(ModernVillagerProvider.CAPABILITY, null);
            if (isWilling(other, otherData)) {
                this.partner = other;
                return true;
            }
        }
        return false;
    }

    @Override
    public void startExecuting() {
        breedTimer = 80;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return partner != null && partner.isEntityAlive() && breedTimer > 0;
    }

    @Override
    public void updateTask() {
        if (partner == null) return;
        villager.getLookHelper().setLookPositionWithEntity(partner, 10.0F, 30.0F);
        partner.getLookHelper().setLookPositionWithEntity(villager, 10.0F, 30.0F);

        if (villager.getDistanceSq(partner) > 4.5) {
            villager.getNavigator().tryMoveToEntityLiving(partner, 0.55D);
        } else {
            villager.getNavigator().clearPath();
            breedTimer--;
            if (breedTimer % 15 == 0) {
                POIHelper.spawnParticlesAtEntity(villager, EnumParticleTypes.HEART, 3);
                POIHelper.spawnParticlesAtEntity(partner, EnumParticleTypes.HEART, 3);
            }
            if (breedTimer <= 0) {
                giveBirth();
            }
        }
    }

    private void giveBirth() {
        IModernVillager myData = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        IModernVillager partnerData = partner.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (myData == null || partnerData == null) return;
        if (myData.getFoodPoints() < 12 || partnerData.getFoodPoints() < 12) return;

        // Verify an unclaimed bed with 2-block headroom exists
        BlockPos freeBed = POIHelper.findNearestUnclaimedBed(villager, ModConfig.poiSearchRadius, true);
        if (freeBed == null) {
            // 1.14+ storm/angry particles indicating not enough beds (keep food for retry!)
            POIHelper.spawnParticlesAtEntity(villager, EnumParticleTypes.VILLAGER_ANGRY, 6);
            POIHelper.spawnParticlesAtEntity(partner, EnumParticleTypes.VILLAGER_ANGRY, 6);
            checkCooldown = 200;
            return;
        }

        myData.addFoodPoints(-12);
        partnerData.addFoodPoints(-12);
        long now = villager.world.getTotalWorldTime();
        myData.setLastBreedTick(now);
        partnerData.setLastBreedTick(now);

        EntityVillager baby = new EntityVillager(villager.world);
        baby.setGrowingAge(-24000);
        baby.setLocationAndAngles(villager.posX, villager.posY, villager.posZ, 0.0F, 0.0F);

        IModernVillager babyData = baby.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (babyData != null) {
            babyData.setInitialized(true);
            babyData.setProfession(VillagerProfessionType.NONE);
            VillagerBiomeType biome = VillagerBiomeType.fromBiome(villager.world.getBiome(villager.getPosition()));
            babyData.setBiomeType(biome);
            babyData.setBedPos(freeBed);
        }

        villager.world.spawnEntity(baby);
        POIHelper.spawnParticlesAtEntity(baby, EnumParticleTypes.HEART, 8);
        POIHelper.spawnParticlesAtBlock(villager.world, freeBed, EnumParticleTypes.VILLAGER_HAPPY, 8);
        if (babyData != null) {
            ModNetwork.INSTANCE.sendToAllTracking(new PacketSyncVillager(baby, babyData), baby);
        }
    }

    @Override
    public void resetTask() {
        partner = null;
        breedTimer = 0;
    }
}
