package com.modernvillagers.villager.ai;

import com.modernvillagers.villager.IModernVillager;
import com.modernvillagers.villager.ModernVillagerProvider;
import com.modernvillagers.villager.VillagerProfessionType;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;

import java.util.List;

/**
 * 1.14+ Food-seeking, food-sharing, and Farmer harvesting AI:
 * - Villagers actively spot dropped bread, carrots, potatoes, and beetroots within 12 blocks,
 *   run over to pick them up, and add them to their breeding food points.
 * - Villagers with >= 24 food points walk up to and share food with hungry adult villagers (< 12 points).
 * - Farmers walk to, harvest, and replant mature crops within 8 blocks.
 */
public class EntityAIShareFoodAndFarm extends EntityAIBase {

    private final EntityVillager villager;
    private EntityItem targetFood = null;
    private EntityVillager shareTarget = null;
    private BlockPos targetCrop = null;
    private int scanCooldown = 0;

    public EntityAIShareFoodAndFarm(EntityVillager villager) {
        this.villager = villager;
        this.setMutexBits(1);
    }

    public static int getFoodValue(Item item) {
        if (item == Items.BREAD) return 4;
        if (item == Items.CARROT || item == Items.POTATO || item == Items.BEETROOT) return 1;
        return 0;
    }

    @Override
    public boolean shouldExecute() {
        if (!villager.isEntityAlive()) return false;
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data == null || data.isSleeping() || data.isModdedProfession()) return false;

        if (scanCooldown > 0) {
            scanCooldown--;
            return false;
        }
        scanCooldown = 10;

        // 1. Look for dropped food within 12 blocks (highest priority!)
        if (data.getFoodPoints() < 48) {
            EntityItem bestItem = findNearestFood(12.0);
            if (bestItem != null) {
                this.targetFood = bestItem;
                this.shareTarget = null;
                this.targetCrop = null;
                return true;
            }
        }

        // 2. Share excess food (>= 24 points) with a nearby hungry adult villager (< 12 points)
        if (!villager.isChild() && data.getFoodPoints() >= 24) {
            List<EntityVillager> others = villager.world.getEntitiesWithinAABB(
                EntityVillager.class, villager.getEntityBoundingBox().grow(10.0, 3.0, 10.0)
            );
            for (EntityVillager other : others) {
                if (other == villager || other.isChild() || !other.isEntityAlive()) continue;
                IModernVillager od = other.getCapability(ModernVillagerProvider.CAPABILITY, null);
                if (od != null && !od.isSleeping() && od.getFoodPoints() < 12) {
                    this.shareTarget = other;
                    this.targetFood = null;
                    this.targetCrop = null;
                    return true;
                }
            }
        }

        // 3. Farmers harvest and replant mature crops within 8 blocks
        if (!villager.isChild() && data.getProfession() == VillagerProfessionType.FARMER
            && villager.world.getGameRules().getBoolean("mobGriefing")) {
            BlockPos crop = findNearestMatureCrop(8);
            if (crop != null) {
                this.targetCrop = crop;
                this.targetFood = null;
                this.shareTarget = null;
                return true;
            }
        }

        return false;
    }

    @Override
    public void startExecuting() {
        if (targetFood != null) {
            villager.getNavigator().tryMoveToEntityLiving(targetFood, 0.65D);
        } else if (shareTarget != null) {
            villager.getNavigator().tryMoveToEntityLiving(shareTarget, 0.55D);
        } else if (targetCrop != null) {
            villager.getNavigator().tryMoveToXYZ(targetCrop.getX() + 0.5, targetCrop.getY(), targetCrop.getZ() + 0.5, 0.55D);
        }
    }

    @Override
    public boolean shouldContinueExecuting() {
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data == null || data.isSleeping()) return false;

        if (targetFood != null) {
            return !targetFood.isDead && !targetFood.getItem().isEmpty() && data.getFoodPoints() < 48
                && villager.getDistanceSq(targetFood) <= 225.0;
        }
        if (shareTarget != null) {
            IModernVillager od = shareTarget.getCapability(ModernVillagerProvider.CAPABILITY, null);
            return shareTarget.isEntityAlive() && data.getFoodPoints() >= 24 && od != null && od.getFoodPoints() < 12;
        }
        if (targetCrop != null) {
            IBlockState state = villager.world.getBlockState(targetCrop);
            return state.getBlock() instanceof BlockCrops && ((BlockCrops) state.getBlock()).isMaxAge(state);
        }
        return false;
    }

    @Override
    public void updateTask() {
        IModernVillager data = villager.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data == null) return;

        // 1. Chase and pick up dropped food
        if (targetFood != null) {
            villager.getLookHelper().setLookPositionWithEntity(targetFood, 30.0F, 30.0F);
            double distSq = villager.getDistanceSq(targetFood);
            if (distSq <= 4.0) {
                pickupFoodItem(targetFood, data);
                targetFood = null;
            } else if (villager.ticksExisted % 10 == 0) {
                villager.getNavigator().tryMoveToEntityLiving(targetFood, 0.65D);
            }
            return;
        }

        // 2. Walk up to hungry villager and share 12 food points
        if (shareTarget != null) {
            villager.getLookHelper().setLookPositionWithEntity(shareTarget, 30.0F, 30.0F);
            if (villager.getDistanceSq(shareTarget) <= 6.25) {
                IModernVillager od = shareTarget.getCapability(ModernVillagerProvider.CAPABILITY, null);
                if (od != null && data.getFoodPoints() >= 24 && od.getFoodPoints() < 12) {
                    data.addFoodPoints(-12);
                    od.addFoodPoints(12);
                    villager.world.playSound(null, shareTarget.getPosition(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.NEUTRAL, 0.4F, 1.4F);
                }
                shareTarget = null;
            } else if (villager.ticksExisted % 15 == 0) {
                villager.getNavigator().tryMoveToEntityLiving(shareTarget, 0.55D);
            }
            return;
        }

        // 3. Walk to mature crop and harvest + replant
        if (targetCrop != null) {
            if (villager.getDistanceSqToCenter(targetCrop) <= 4.0) {
                IBlockState state = villager.world.getBlockState(targetCrop);
                Block block = state.getBlock();
                if (block instanceof BlockCrops && ((BlockCrops) block).isMaxAge(state)) {
                    data.addFoodPoints(block == Blocks.WHEAT ? 2 : 3);
                    villager.world.setBlockState(targetCrop, ((BlockCrops) block).withAge(0), 3);
                    villager.world.playSound(null, targetCrop, SoundEvents.BLOCK_GRASS_BREAK, SoundCategory.BLOCKS, 0.6F, 1.0F);
                }
                targetCrop = null;
            } else if (villager.ticksExisted % 15 == 0) {
                villager.getNavigator().tryMoveToXYZ(targetCrop.getX() + 0.5, targetCrop.getY(), targetCrop.getZ() + 0.5, 0.55D);
            }
        }
    }

    private void pickupFoodItem(EntityItem entityItem, IModernVillager data) {
        if (entityItem.isDead) return;
        ItemStack stack = entityItem.getItem();
        int value = getFoodValue(stack.getItem());
        if (value <= 0) return;
        int maxTake = Math.min(stack.getCount(), (48 - data.getFoodPoints() + value - 1) / value);
        if (maxTake > 0) {
            data.addFoodPoints(maxTake * value);
            stack.shrink(maxTake);
            villager.world.playSound(null, villager.getPosition(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.NEUTRAL, 0.4F, 1.2F + villager.getRNG().nextFloat() * 0.4F);
            if (stack.isEmpty()) {
                entityItem.setDead();
            }
        }
    }

    private EntityItem findNearestFood(double radius) {
        List<EntityItem> items = villager.world.getEntitiesWithinAABB(
            EntityItem.class, villager.getEntityBoundingBox().grow(radius, 4.0, radius)
        );
        EntityItem best = null;
        double bestDist = Double.MAX_VALUE;
        for (EntityItem ei : items) {
            if (ei.isDead || ei.getItem().isEmpty()) continue;
            if (getFoodValue(ei.getItem().getItem()) <= 0) continue;
            double d = villager.getDistanceSq(ei);
            if (d < bestDist) {
                bestDist = d;
                best = ei;
            }
        }
        return best;
    }

    private BlockPos findNearestMatureCrop(int radius) {
        BlockPos origin = villager.getPosition();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    cursor.setPos(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    IBlockState state = villager.world.getBlockState(cursor);
                    if (state.getBlock() instanceof BlockCrops && ((BlockCrops) state.getBlock()).isMaxAge(state)) {
                        double d = origin.distanceSq(cursor);
                        if (d < bestDist) {
                            bestDist = d;
                            best = cursor.toImmutable();
                        }
                    }
                }
            }
        }
        return best;
    }

    @Override
    public void resetTask() {
        targetFood = null;
        shareTarget = null;
        targetCrop = null;
    }
}
