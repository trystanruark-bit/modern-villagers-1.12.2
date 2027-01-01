package com.modernvillagers.world.village;

import com.modernvillagers.ModConfig;
import com.modernvillagers.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraftforge.event.terraingen.InitMapGenEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.*;

/**
 * Replaces vanilla 1.12.2 villages with full modern 1.14+ biome-themed villages
 * (Plains, Desert, Savanna, Taiga, Snowy) with Bell plazas, biome paths,
 * lamp posts, hay piles, furnished houses, dedicated job-site buildings,
 * modern farms with composters, loot chests, Iron Golems, and villagers.
 */
public class ModernVillageGenerator implements IWorldGenerator {

    private static final Block[] EXTRA_WORKSTATIONS = new Block[] {
        ModBlocks.CARTOGRAPHY_TABLE,
        ModBlocks.FLETCHING_TABLE,
        ModBlocks.LOOM,
        ModBlocks.STONECUTTER,
        ModBlocks.BARREL,
        Blocks.CAULDRON
    };

    /**
     * Suppresses old vanilla 1.12.2 cobble villages when enableModernVillages is true.
     */
    @SubscribeEvent
    public void onInitMapGen(InitMapGenEvent event) {
        if (ModConfig.enableModernVillages && event.getType() == InitMapGenEvent.EventType.VILLAGE) {
            event.setNewGen(new MapGenVillage() {
                @Override
                protected boolean canSpawnStructureAtCoords(int chunkX, int chunkZ) {
                    return false;
                }
            });
        }
    }

    /**
     * Suppresses vanilla surface water/lava lakes inside Modern Village bounds so
     * neighboring chunk population never carves a pond through an already-built house.
     */
    @SubscribeEvent
    public void onPopulateLake(PopulateChunkEvent.Populate event) {
        if (!ModConfig.enableModernVillages || event.getWorld().provider.getDimension() != 0) return;
        if (event.getType() != PopulateChunkEvent.Populate.EventType.LAKE
            && event.getType() != PopulateChunkEvent.Populate.EventType.LAVA) {
            return;
        }
        int cx = event.getChunkX();
        int cz = event.getChunkZ();
        int spacing = Math.max(12, ModConfig.modernVillageSpacingChunks);
        int baseCellX = Math.floorDiv(cx, spacing);
        int baseCellZ = Math.floorDiv(cz, spacing);

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int[] vc = getVillageChunkForCell(event.getWorld().getSeed(), baseCellX + dx, baseCellZ + dz, spacing);
                if (Math.abs(cx - vc[0]) <= 3 && Math.abs(cz - vc[1]) <= 3) {
                    event.setResult(Event.Result.DENY);
                    return;
                }
            }
        }
    }

    private static int[] getVillageChunkForCell(long worldSeed, int cellX, int cellZ, int spacing) {
        long cellSeed = (cellX * 341873128712L) ^ (cellZ * 132897987541L) ^ worldSeed ^ 0x5EED114L;
        Random cellRand = new Random(cellSeed);
        int margin = Math.max(2, spacing / 4);
        int targetChunkX = cellX * spacing + margin + cellRand.nextInt(Math.max(1, spacing - margin * 2));
        int targetChunkZ = cellZ * spacing + margin + cellRand.nextInt(Math.max(1, spacing - margin * 2));
        return new int[] { targetChunkX, targetChunkZ };
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (!ModConfig.enableModernVillages || world.provider.getDimension() != 0) return;

        int spacing = Math.max(12, ModConfig.modernVillageSpacingChunks);
        int cellX = Math.floorDiv(chunkX, spacing);
        int cellZ = Math.floorDiv(chunkZ, spacing);

        int[] target = getVillageChunkForCell(world.getSeed(), cellX, cellZ, spacing);
        if (chunkX != target[0] || chunkZ != target[1]) return;

        long cellSeed = (cellX * 341873128712L) ^ (cellZ * 132897987541L) ^ world.getSeed() ^ 0x5EED114L;
        Random cellRand = new Random(cellSeed);

        int cx = chunkX * 16 + 8;
        int cz = chunkZ * 16 + 8;
        BlockPos center = new BlockPos(cx, 64, cz);
        VillagePalette pal = VillagePalette.fromBiome(world.getBiome(center));
        if (pal == null) return;

        int centerY = getGroundY(world, cx, cz);
        if (centerY < 62 || centerY > 115) return;
        IBlockState groundState = world.getBlockState(new BlockPos(cx, centerY, cz));
        if (groundState.getMaterial().isLiquid()) return;

        generateModernVillage(world, cx, centerY, cz, pal, cellRand);
    }

    private void generateModernVillage(World world, int cx, int centerY, int cz, VillagePalette pal, Random rand) {
        // 1. Lay 4 radiating biome paths (N, S, E, W)
        buildPath(world, cx, cz, 1, 0, 28, pal);
        buildPath(world, cx, cz, -1, 0, 28, pal);
        buildPath(world, cx, cz, 0, 1, 28, pal);
        buildPath(world, cx, cz, 0, -1, 28, pal);

        // 2. Central Bell Meeting Plaza
        ModernVillagePieces.buildMeetingPoint(world, cx, centerY, cz, pal, rand);

        // 3. Lamp posts & hay piles along main roads
        int[][] lampOffsets = { {9, -2}, {-9, 2}, {2, 9}, {-2, -9}, {20, 2}, {-20, -2} };
        for (int[] lo : lampOffsets) {
            int lx = cx + lo[0], lz = cz + lo[1];
            int ly = getGroundY(world, lx, lz);
            if (ly >= 60 && Math.abs(ly - centerY) <= 8) {
                ModernVillagePieces.buildLampPost(world, lx, ly, lz, pal);
            }
        }
        int hx = cx + 7, hz = cz + 5;
        int hy = getGroundY(world, hx, hz);
        if (hy >= 60 && Math.abs(hy - centerY) <= 6) {
            ModernVillagePieces.buildHayPile(world, hx, hy, hz, pal);
        }

        // 4. Shuffled extra workstations for profession workshops
        List<Block> workshops = new ArrayList<>(Arrays.asList(EXTRA_WORKSTATIONS));
        Collections.shuffle(workshops, rand);

        // 5. Place 10 well-spaced buildings around the 4 roads (no overlapping footprints!)
        // Slot offsets: {dx, dz} for building top-left corners
        int[][] plots = {
            {  7, -14 }, // NE-inner: Library
            { -18, -14 }, // NW-inner: Smithy Forge
            {  7,   6 }, // SE-inner: Medium House
            { -16,  6 }, // SW-inner: Temple / Church
            { 17,  -12 }, // E-north: Butcher Shop
            { 17,   6 }, // E-south: Profession Workshop 1
            { -27, -12 }, // W-north: Profession Workshop 2
            { -27,  6 }, // W-south: Two-Story Large House
            { -11, -26 }, // N-west: Modern Farm 1
            {  5,  -26 }, // N-east: Small Cottage
            { -11, 18 }, // S-west: Modern Farm 2
            {  5,  18 }  // S-east: Profession Workshop 3
        };

        for (int i = 0; i < plots.length; i++) {
            int bx = cx + plots[i][0];
            int bz = cz + plots[i][1];
            int by = getGroundY(world, bx + 3, bz + 3);
            if (by < 61 || Math.abs(by - centerY) > 10) continue;
            if (hasLiquidInFootprint(world, bx, bz, 8, 7)) continue;

            switch (i) {
                case 0: ModernVillagePieces.buildLibrary(world, bx, by, bz, pal, rand); break;
                case 1: ModernVillagePieces.buildSmithy(world, bx, by, bz, pal, rand); break;
                case 2: ModernVillagePieces.buildMediumHouse(world, bx, by, bz, pal, rand); break;
                case 3: ModernVillagePieces.buildChurch(world, bx, by, bz, pal, rand); break;
                case 4: ModernVillagePieces.buildButcherShop(world, bx, by, bz, pal, rand); break;
                case 5: ModernVillagePieces.buildProfessionWorkshop(world, bx, by, bz, pal, workshops.get(0), rand); break;
                case 6: ModernVillagePieces.buildProfessionWorkshop(world, bx, by, bz, pal, workshops.get(1), rand); break;
                case 7: ModernVillagePieces.buildTwoStoryHouse(world, bx, by, bz, pal, rand); break;
                case 8: ModernVillagePieces.buildFarm(world, bx, by, bz, pal, rand); break;
                case 9: ModernVillagePieces.buildSmallHouse(world, bx, by, bz, pal, rand); break;
                case 10: ModernVillagePieces.buildFarm(world, bx, by, bz, pal, rand); break;
                case 11: ModernVillagePieces.buildProfessionWorkshop(world, bx, by, bz, pal, workshops.get(2), rand); break;
                default: break;
            }
        }
    }

    private void buildPath(World world, int cx, int cz, int stepX, int stepZ, int length, VillagePalette pal) {
        int perpX = stepZ;
        int perpZ = stepX;
        for (int i = 4; i <= length; i++) {
            for (int w = -1; w <= 1; w++) {
                int x = cx + stepX * i + perpX * w;
                int z = cz + stepZ * i + perpZ * w;
                int y = getGroundY(world, x, z);
                if (y < 60) continue;
                BlockPos pos = new BlockPos(x, y, z);
                IBlockState state = world.getBlockState(pos);
                if (state.getMaterial().isLiquid()) {
                    // Build wooden/sandstone bridge over small water pockets
                    world.setBlockState(pos, pal.floor, 2);
                } else {
                    world.setBlockState(pos, pal.pathBlock, 2);
                    // Clear tall grass/flowers/snow above path
                    BlockPos up = pos.up();
                    if (!world.getBlockState(up).isOpaqueCube()) {
                        world.setBlockState(up, Blocks.AIR.getDefaultState(), 2);
                    }
                }
            }
        }
    }

    private static boolean hasLiquidInFootprint(World world, int x0, int z0, int w, int d) {
        int[][] samples = {
            { x0, z0 }, { x0 + w, z0 }, { x0, z0 + d }, { x0 + w, z0 + d }, { x0 + w / 2, z0 + d / 2 }
        };
        for (int[] s : samples) {
            int gy = getGroundY(world, s[0], s[1]);
            if (world.getBlockState(new BlockPos(s[0], gy, s[1])).getMaterial().isLiquid()) {
                return true;
            }
        }
        return false;
    }

    private static int getGroundY(World world, int x, int z) {
        int y = world.getHeight(x, z);
        if (y <= 0) y = 80;
        for (int cy = Math.min(250, y + 4); cy >= 50; cy--) {
            BlockPos p = new BlockPos(x, cy, z);
            IBlockState s = world.getBlockState(p);
            Material m = s.getMaterial();
            if (m.isLiquid()) return cy;
            if (s.isOpaqueCube() && s.getBlock() != Blocks.LOG && s.getBlock() != Blocks.LOG2
                && s.getBlock() != Blocks.LEAVES && s.getBlock() != Blocks.LEAVES2) {
                return cy;
            }
        }
        return 64;
    }
}
