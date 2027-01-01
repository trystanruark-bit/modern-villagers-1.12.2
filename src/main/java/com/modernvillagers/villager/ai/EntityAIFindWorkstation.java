package com.modernvillagers.villager.ai;

import com.modernvillagers.ModConfig;
import com.modernvillagers.network.ModNetwork;
import com.modernvillagers.network.PacketSyncVillager;
import com.modernvillagers.villager.IModernVillager;
import com.modernvillagers.villager.ModernVillagerProvider;
import com.modernvillagers.villager.VillagerLevel;
import com.modernvillagers.villager.VillagerProfessionType;
import net.minecraft.block.Block;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;

/**
 * Handles workstation claiming, profession adoption, and Novice (0 XP) trade rerolling
 * when a workstation is broken and replaced.
 */
public class EntityAIFindWorkstation extends EntityAIBase {

    private final EntityVillager villager;
    private int scanCooldown = 0;
    private BlockPos targetWorkstation = null;

    public EntityAIFindWorkstation(EntityVillager villager) {
        this.villager = villager;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (villager.isChild() || !villager.isEntityAlive()) return false;
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data == null || data.isModdedProfession() || data.isSleeping()) return false;
        if (data.getProfession() == VillagerProfessionType.NITWIT) return false;

        // Validate existing workstation periodically
        BlockPos current = data.getWorkstationPos();
        if (current != null) {
            Block block = villager.world.getBlockState(current).getBlock();
            VillagerProfessionType blockProf = VillagerProfessionType.fromWorkstation(block);
            if (blockProf != data.getProfession()) {
                data.setWorkstationPos(null);
                POIHelper.spawnParticlesAtEntity(villager, EnumParticleTypes.VILLAGER_ANGRY, 6);
                if (!data.areTradesLocked()) {
                    // Lose profession & clear trades for 1.14+ rerolling!
                    data.resetProfessionAndTrades();
                    ModNetwork.INSTANCE.sendToAllTracking(new PacketSyncVillager(villager, data), villager);
                }
            } else {
                return false;
            }
        }

        if (scanCooldown > 0) {
            scanCooldown--;
            return false;
        }
        scanCooldown = 15 + villager.getRNG().nextInt(15);

        if (data.getProfession() == VillagerProfessionType.NONE || (data.areTradesLocked() && data.getWorkstationPos() == null)) {
            BlockPos found = POIHelper.findNearestUnclaimedWorkstation(villager, ModConfig.poiSearchRadius);
            if (found != null) {
                long timeOfDay = villager.world.getWorldTime() % 24000L;
                // During daytime claim anywhere in radius; at night still allow claiming nearby (<= 8 blocks) for trading halls
                if (timeOfDay >= 12000L && villager.getDistanceSqToCenter(found) > 64.0) {
                    return false;
                }
                VillagerProfessionType foundProf = VillagerProfessionType.fromWorkstation(villager.world.getBlockState(found).getBlock());
                if (data.areTradesLocked() && foundProf != data.getProfession()) {
                    return false;
                }
                this.targetWorkstation = found;
                // If already very close (e.g. 1x1 trading hall cell), claim immediately!
                if (villager.getDistanceSqToCenter(found) <= 12.25) {
                    claimWorkstation(found);
                    this.targetWorkstation = null;
                    return false;
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public void startExecuting() {
        if (targetWorkstation != null) {
            villager.getNavigator().tryMoveToXYZ(
                targetWorkstation.getX() + 0.5,
                targetWorkstation.getY(),
                targetWorkstation.getZ() + 0.5,
                0.6D
            );
        }
    }

    @Override
    public boolean shouldContinueExecuting() {
        if (targetWorkstation == null) return false;
        Block block = villager.world.getBlockState(targetWorkstation).getBlock();
        if (VillagerProfessionType.fromWorkstation(block) == null) return false;
        return villager.getDistanceSqToCenter(targetWorkstation) > 4.0 && !villager.getNavigator().noPath();
    }

    @Override
    public void updateTask() {
        if (targetWorkstation == null) return;
        if (villager.getDistanceSqToCenter(targetWorkstation) <= 5.0) {
            claimWorkstation(targetWorkstation);
            targetWorkstation = null;
        }
    }

    private void claimWorkstation(BlockPos pos) {
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data == null) return;
        Block block = villager.world.getBlockState(pos).getBlock();
        VillagerProfessionType prof = VillagerProfessionType.fromWorkstation(block);
        if (prof == null || !prof.isWorkProfession()) return;

        // Re-check unclaimed
        if (POIHelper.getClaimedWorkstations(villager.world, pos, 16, villager).contains(pos)) return;

        data.setWorkstationPos(pos);
        if (!data.areTradesLocked()) {
            data.setProfession(prof);
            data.getOffers().clear();
            data.generateOffersForLevel(VillagerLevel.NOVICE, villager.getRNG());
        }
        villager.world.playSound(null, pos, prof.getWorkSound(), SoundCategory.NEUTRAL, 0.8F, 1.0F);
        POIHelper.spawnParticlesAtBlock(villager.world, pos, EnumParticleTypes.VILLAGER_HAPPY, 8);
        POIHelper.spawnParticlesAtEntity(villager, EnumParticleTypes.VILLAGER_HAPPY, 8);
        ModNetwork.INSTANCE.sendToAllTracking(new PacketSyncVillager(villager, data), villager);
    }

    @Override
    public void resetTask() {
        if (targetWorkstation != null && villager.getDistanceSqToCenter(targetWorkstation) <= 6.25) {
            claimWorkstation(targetWorkstation);
        }
        targetWorkstation = null;
    }
}
