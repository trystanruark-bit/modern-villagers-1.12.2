package com.modernvillagers.world;

import com.modernvillagers.ModConfig;
import com.modernvillagers.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Random;

/**
 * Automatically retrofits newly generated 1.12.2 vanilla villages with:
 * - Beds inside village houses
 * - A Bell near the village well
 * - Context-appropriate modern workstations (Lectern in libraries, Composter near farms,
 *   Blast Furnace/Grindstone in smithies, and assorted workstations in houses).
 */
public class VillageRetrofitHandler {

    private static final Block[] HOUSE_WORKSTATIONS = new Block[] {
        ModBlocks.BARREL, ModBlocks.SMOKER, ModBlocks.LOOM,
        ModBlocks.CARTOGRAPHY_TABLE, ModBlocks.FLETCHING_TABLE,
        ModBlocks.STONECUTTER, ModBlocks.SMITHING_TABLE
    };

    @SubscribeEvent
    public void onPopulateChunkPost(PopulateChunkEvent.Post event) {
        if (ModConfig.enableModernVillages || !ModConfig.enableVillageRetrofit || !event.isHasVillageGenerated()) return;
        World world = event.getWorld();
        if (world.isRemote || world.provider.getDimension() != 0) return;

        int baseX = event.getChunkX() * 16;
        int baseZ = event.getChunkZ() * 16;
        Random rand = event.getRand();

        boolean placedBell = false;
        boolean placedComposter = false;
        boolean placedLectern = false;
        boolean placedSmithy = false;
        int bedsPlaced = 0;
        int extraWorkstationsPlaced = 0;

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = 1; dx < 15; dx++) {
            for (int dz = 1; dz < 15; dz++) {
                int x = baseX + dx;
                int z = baseZ + dz;
                int topY = world.getHeight(x, z);
                int minY = Math.max(55, topY - 12);
                int maxY = Math.min(115, topY + 2);

                for (int y = minY; y <= maxY; y++) {
                    pos.setPos(x, y, z);
                    Block block = world.getBlockState(pos).getBlock();

                    // 1. Library -> place Lectern next to bookshelves
                    if (!placedLectern && block == Blocks.BOOKSHELF) {
                        BlockPos spot = findAdjacentAirOnFloor(world, pos);
                        if (spot != null) {
                            world.setBlockState(spot, ModBlocks.LECTERN.getDefaultState(), 2);
                            placedLectern = true;
                        }
                    }

                    // 2. Farm -> place Composter next to farmland
                    if (!placedComposter && block == Blocks.FARMLAND) {
                        BlockPos spot = findAdjacentAirOnSolid(world, pos.up());
                        if (spot != null) {
                            world.setBlockState(spot, ModBlocks.COMPOSTER.getDefaultState(), 2);
                            placedComposter = true;
                        }
                    }

                    // 3. Blacksmith -> place Blast Furnace & Grindstone near furnace/lava
                    if (!placedSmithy && block == Blocks.FURNACE) {
                        BlockPos spot = findAdjacentAirOnFloor(world, pos);
                        if (spot != null) {
                            world.setBlockState(spot, ModBlocks.BLAST_FURNACE.getDefaultState(), 2);
                            BlockPos spot2 = findAdjacentAirOnFloor(world, spot);
                            if (spot2 != null) {
                                world.setBlockState(spot2, ModBlocks.GRINDSTONE.getDefaultState(), 2);
                            }
                            placedSmithy = true;
                        }
                    }

                    // 4. Village Well -> place Bell on rim of cobblestone well
                    if (!placedBell && block == Blocks.WATER && world.getBlockState(pos.north()).getBlock() == Blocks.COBBLESTONE) {
                        BlockPos rim = pos.north().up();
                        if (world.isAirBlock(rim) && world.getBlockState(rim.down()).isFullCube()) {
                            world.setBlockState(rim, ModBlocks.BELL.getDefaultState(), 2);
                            placedBell = true;
                        }
                    }

                    // 5. Village House interiors (wooden plank / cobble floor with a roof overhead) -> place Beds & Workstations
                    if ((block == Blocks.PLANKS || block == Blocks.COBBLESTONE) && isIndoorFloor(world, pos)) {
                        if (bedsPlaced < 3 && tryPlaceBed(world, pos.up())) {
                            bedsPlaced++;
                        } else if (extraWorkstationsPlaced < 2 && world.isAirBlock(pos.up()) && world.isAirBlock(pos.up(2)) && rand.nextInt(12) == 0) {
                            Block ws = HOUSE_WORKSTATIONS[rand.nextInt(HOUSE_WORKSTATIONS.length)];
                            IBlockState wsState = ws.getDefaultState();
                            if (wsState.getPropertyKeys().contains(BlockHorizontal.FACING)) {
                                wsState = wsState.withProperty(BlockHorizontal.FACING, EnumFacing.HORIZONTALS[rand.nextInt(4)]);
                            }
                            world.setBlockState(pos.up(), wsState, 2);
                            extraWorkstationsPlaced++;
                        }
                    }
                }
            }
        }
    }

    private boolean isIndoorFloor(World world, BlockPos floorPos) {
        if (!world.isAirBlock(floorPos.up()) || !world.isAirBlock(floorPos.up(2))) return false;
        // Must have a solid roof within 3-6 blocks above (not open sky)
        for (int dy = 3; dy <= 6; dy++) {
            if (world.getBlockState(floorPos.up(dy)).isOpaqueCube()) {
                return true;
            }
        }
        return false;
    }

    private boolean tryPlaceBed(World world, BlockPos footPos) {
        for (EnumFacing facing : EnumFacing.HORIZONTALS) {
            BlockPos headPos = footPos.offset(facing);
            if (world.isAirBlock(footPos) && world.isAirBlock(headPos)
                && world.isAirBlock(footPos.up()) && world.isAirBlock(headPos.up())
                && world.getBlockState(footPos.down()).isFullCube()
                && world.getBlockState(headPos.down()).isFullCube()) {
                IBlockState footState = Blocks.BED.getDefaultState()
                    .withProperty(BlockBed.FACING, facing)
                    .withProperty(BlockBed.PART, BlockBed.EnumPartType.FOOT);
                IBlockState headState = Blocks.BED.getDefaultState()
                    .withProperty(BlockBed.FACING, facing)
                    .withProperty(BlockBed.PART, BlockBed.EnumPartType.HEAD);
                world.setBlockState(footPos, footState, 2);
                world.setBlockState(headPos, headState, 2);
                return true;
            }
        }
        return false;
    }

    private BlockPos findAdjacentAirOnFloor(World world, BlockPos center) {
        for (EnumFacing f : EnumFacing.HORIZONTALS) {
            BlockPos p = center.offset(f);
            if (world.isAirBlock(p) && world.isAirBlock(p.up()) && world.getBlockState(p.down()).isFullCube()) {
                return p;
            }
        }
        return null;
    }

    private BlockPos findAdjacentAirOnSolid(World world, BlockPos center) {
        for (EnumFacing f : EnumFacing.HORIZONTALS) {
            BlockPos p = center.offset(f);
            if (world.isAirBlock(p) && world.getBlockState(p.down()).isOpaqueCube()
                && world.getBlockState(p.down()).getBlock() != Blocks.FARMLAND) {
                return p;
            }
        }
        return null;
    }
}
