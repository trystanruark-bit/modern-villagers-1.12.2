package com.modernvillagers.villager.ai;

import com.modernvillagers.init.ModBlocks;
import com.modernvillagers.villager.IModernVillager;
import com.modernvillagers.villager.ModernVillagerProvider;
import com.modernvillagers.villager.VillagerProfessionType;
import net.minecraft.block.BlockBed;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class POIHelper {

    public static Set<BlockPos> getClaimedWorkstations(World world, BlockPos center, int radius, @Nullable EntityVillager exclude) {
        Set<BlockPos> claimed = new HashSet<>();
        List<EntityVillager> villagers = world.getEntitiesWithinAABB(EntityVillager.class, new AxisAlignedBB(center).grow(radius + 16));
        for (EntityVillager v : villagers) {
            if (v == exclude || !v.isEntityAlive()) continue;
            IModernVillager data = v.getCapability(ModernVillagerProvider.CAPABILITY, null);
            if (data != null && data.getWorkstationPos() != null) {
                claimed.add(data.getWorkstationPos());
            }
        }
        return claimed;
    }

    public static Set<BlockPos> getClaimedBeds(World world, BlockPos center, int radius, @Nullable EntityVillager exclude) {
        Set<BlockPos> claimed = new HashSet<>();
        List<EntityVillager> villagers = world.getEntitiesWithinAABB(EntityVillager.class, new AxisAlignedBB(center).grow(radius + 16));
        for (EntityVillager v : villagers) {
            if (v == exclude || !v.isEntityAlive()) continue;
            IModernVillager data = v.getCapability(ModernVillagerProvider.CAPABILITY, null);
            if (data != null && data.getBedPos() != null) {
                claimed.add(data.getBedPos());
            }
        }
        return claimed;
    }

    @Nullable
    public static BlockPos findNearestUnclaimedWorkstation(EntityVillager villager, int radius) {
        World world = villager.world;
        BlockPos origin = villager.getPosition();
        Set<BlockPos> claimed = getClaimedWorkstations(world, origin, radius, villager);

        BlockPos best = null;
        double bestDistSq = Double.MAX_VALUE;
        int yRange = 6;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -yRange; dy <= yRange; dy++) {
                    cursor.setPos(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (!world.isBlockLoaded(cursor)) continue;
                    IBlockState state = world.getBlockState(cursor);
                    VillagerProfessionType prof = VillagerProfessionType.fromWorkstation(state.getBlock());
                    if (prof != null && prof.isWorkProfession()) {
                        BlockPos imm = cursor.toImmutable();
                        if (!claimed.contains(imm)) {
                            double distSq = origin.distanceSq(imm);
                            if (distSq < bestDistSq) {
                                bestDistSq = distSq;
                                best = imm;
                            }
                        }
                    }
                }
            }
        }
        return best;
    }

    public static boolean isBedHead(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        return state.getBlock() instanceof BlockBed
            && state.getValue(BlockBed.PART) == BlockBed.EnumPartType.HEAD;
    }

    @Nullable
    public static BlockPos resolveBedHead(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof BlockBed)) return null;
        if (state.getValue(BlockBed.PART) == BlockBed.EnumPartType.HEAD) {
            return pos;
        }
        BlockPos head = pos.offset(state.getValue(BlockBed.FACING));
        return isBedHead(world, head) ? head : null;
    }

    public static boolean hasBreedingHeadroom(World world, BlockPos bedPos) {
        return !world.getBlockState(bedPos.up()).getMaterial().blocksMovement()
            && !world.getBlockState(bedPos.up(2)).getMaterial().blocksMovement();
    }

    @Nullable
    public static BlockPos findNearestUnclaimedBed(EntityVillager villager, int radius, boolean requireBreedingHeadroom) {
        World world = villager.world;
        BlockPos origin = villager.getPosition();
        Set<BlockPos> claimed = getClaimedBeds(world, origin, radius, villager);

        BlockPos best = null;
        double bestDistSq = Double.MAX_VALUE;
        int yRange = 6;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -yRange; dy <= yRange; dy++) {
                    cursor.setPos(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (!world.isBlockLoaded(cursor)) continue;
                    if (isBedHead(world, cursor)) {
                        if (requireBreedingHeadroom && !hasBreedingHeadroom(world, cursor)) continue;
                        BlockPos imm = cursor.toImmutable();
                        if (!claimed.contains(imm)) {
                            double distSq = origin.distanceSq(imm);
                            if (distSq < bestDistSq) {
                                bestDistSq = distSq;
                                best = imm;
                            }
                        }
                    }
                }
            }
        }
        return best;
    }

    @Nullable
    public static BlockPos findNearestBell(World world, BlockPos origin, int radius) {
        BlockPos best = null;
        double bestDistSq = Double.MAX_VALUE;
        int yRange = 8;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -yRange; dy <= yRange; dy++) {
                    cursor.setPos(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (!world.isBlockLoaded(cursor)) continue;
                    if (world.getBlockState(cursor).getBlock() == ModBlocks.BELL) {
                        BlockPos imm = cursor.toImmutable();
                        double distSq = origin.distanceSq(imm);
                        if (distSq < bestDistSq) {
                            bestDistSq = distSq;
                            best = imm;
                        }
                    }
                }
            }
        }
        return best;
    }

    public static void spawnParticlesAtBlock(World world, BlockPos pos, EnumParticleTypes type, int count) {
        if (world instanceof WorldServer) {
            ((WorldServer) world).spawnParticle(
                type,
                pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5,
                count, 0.35, 0.25, 0.35, 0.02
            );
        }
    }

    public static void spawnParticlesAtEntity(Entity entity, EnumParticleTypes type, int count) {
        if (entity.world instanceof WorldServer) {
            ((WorldServer) entity.world).spawnParticle(
                type,
                entity.posX, entity.posY + entity.height + 0.2, entity.posZ,
                count, 0.35, 0.25, 0.35, 0.02
            );
        }
    }
}
