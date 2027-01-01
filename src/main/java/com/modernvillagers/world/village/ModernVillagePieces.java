package com.modernvillagers.world.village;

import com.modernvillagers.init.ModBlocks;
import com.modernvillagers.villager.IModernVillager;
import com.modernvillagers.villager.ModernVillagerProvider;
import com.modernvillagers.villager.VillagerProfessionType;
import net.minecraft.block.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.loot.LootTableList;

import java.util.Random;

/**
 * Authentic modern 1.14+ village building blueprints rendered in any of the 5 biome palettes
 * (Plains, Desert, Savanna, Taiga, Snowy) with proper pitched gable roofs vs. Desert flat terraced roofs,
 * solid foundation stilts, furnished interiors, loot chests, workstations, and villagers.
 */
public class ModernVillagePieces {

    // --- Placement Helpers ---
    private static void set(World w, BlockPos p, IBlockState s) {
        w.setBlockState(p, s, 2);
    }

    private static void clearAbove(World w, int x, int y, int z, int h) {
        for (int dy = 0; dy < h; dy++) {
            set(w, new BlockPos(x, y + dy, z), Blocks.AIR.getDefaultState());
        }
    }

    private static void fillFoundation(World w, int x, int baseY, int z, IBlockState mat) {
        for (int y = baseY - 1; y >= Math.max(4, baseY - 10); y--) {
            BlockPos p = new BlockPos(x, y, z);
            IBlockState cur = w.getBlockState(p);
            if (cur.isOpaqueCube() && cur.getBlock() != Blocks.LOG && cur.getBlock() != Blocks.LOG2 && cur.getBlock() != Blocks.LEAVES) {
                break;
            }
            set(w, p, mat);
        }
    }

    private static void placeDoor(World w, BlockPos p, Block door, EnumFacing facing) {
        IBlockState lower = door.getDefaultState()
            .withProperty(BlockDoor.FACING, facing)
            .withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.LOWER);
        IBlockState upper = door.getDefaultState()
            .withProperty(BlockDoor.FACING, facing)
            .withProperty(BlockDoor.HALF, BlockDoor.EnumDoorHalf.UPPER);
        set(w, p, lower);
        set(w, p.up(), upper);
    }

    private static void placeBed(World w, BlockPos foot, EnumFacing facing) {
        BlockPos head = foot.offset(facing);
        set(w, foot, Blocks.BED.getDefaultState().withProperty(BlockBed.FACING, facing).withProperty(BlockBed.PART, BlockBed.EnumPartType.FOOT));
        set(w, head, Blocks.BED.getDefaultState().withProperty(BlockBed.FACING, facing).withProperty(BlockBed.PART, BlockBed.EnumPartType.HEAD));
    }

    private static void placeLootChest(World w, BlockPos p, EnumFacing facing, Random rand) {
        set(w, p, Blocks.CHEST.getDefaultState().withProperty(BlockChest.FACING, facing));
        TileEntity te = w.getTileEntity(p);
        if (te instanceof TileEntityChest) {
            ((TileEntityChest) te).setLootTable(LootTableList.CHESTS_VILLAGE_BLACKSMITH, rand.nextLong());
        }
    }

    private static void spawnVillager(World w, double x, double y, double z, VillagePalette pal) {
        EntityVillager v = new EntityVillager(w);
        v.setLocationAndAngles(x + 0.5, y, z + 0.5, w.rand.nextFloat() * 360.0F, 0.0F);
        IModernVillager data = v.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data != null) {
            data.setInitialized(true);
            data.setBiomeType(pal.villagerBiome);
            data.setProfession(VillagerProfessionType.NONE);
        }
        w.spawnEntity(v);
    }

    /**
     * Builds a biome-authentic roof over [x0..x0+w-1, z0..z0+d-1] starting at roofY.
     * Desert -> flat sandstone terrace with crenelated parapet & terracotta trim.
     * Plains/Savanna/Taiga/Snowy -> pitched stair gable roof with log ridge & overhang!
     */
    private static void buildRoof(World w, int x0, int roofY, int z0, int width, int depth, VillagePalette pal) {
        if (pal.flatRoof) {
            for (int dx = 0; dx < width; dx++) {
                for (int dz = 0; dz < depth; dz++) {
                    set(w, new BlockPos(x0 + dx, roofY, z0 + dz), pal.roofBlock);
                    boolean edge = (dx == 0 || dx == width - 1 || dz == 0 || dz == depth - 1);
                    if (edge) {
                        boolean merlon = ((dx + dz) % 2 == 0);
                        set(w, new BlockPos(x0 + dx, roofY + 1, z0 + dz), merlon ? pal.wallAccent : pal.roofSlab);
                    }
                }
            }
        } else {
            for (int layer = 0; ; layer++) {
                int y = roofY + layer;
                int leftX = x0 - 1 + layer;
                int rightX = x0 + width - layer;
                if (leftX > rightX) break;
                for (int dz = -1; dz <= depth; dz++) {
                    int z = z0 + dz;
                    if (leftX < rightX) {
                        set(w, new BlockPos(leftX, y, z), pal.roofStairs.withProperty(BlockStairs.FACING, EnumFacing.EAST));
                        set(w, new BlockPos(rightX, y, z), pal.roofStairs.withProperty(BlockStairs.FACING, EnumFacing.WEST));
                    } else {
                        // Odd-width center ridge cap (leftX == rightX) -> zero gap!
                        set(w, new BlockPos(leftX, y, z), pal.roofBlock);
                        set(w, new BlockPos(leftX, y + 1, z), pal.roofSlab);
                    }
                    // Fill gable triangles on front & back walls
                    if (dz == 0 || dz == depth - 1) {
                        for (int gx = leftX + 1; gx < rightX; gx++) {
                            set(w, new BlockPos(gx, y, z), pal.wallPrimary);
                        }
                    }
                }
            }
        }
    }

    /**
     * Builds a standard walled box shell with corner pillars, floor, foundation stilts,
     * front door (south side z = z0 + depth - 1), and glass pane windows.
     */
    private static void buildShell(World w, int x0, int y0, int z0, int width, int height, int depth, VillagePalette pal) {
        for (int dx = 0; dx < width; dx++) {
            for (int dz = 0; dz < depth; dz++) {
                fillFoundation(w, x0 + dx, y0, z0 + dz, pal.foundation);
                clearAbove(w, x0 + dx, y0, z0 + dz, height + (width / 2) + 4);
                boolean edge = (dx == 0 || dx == width - 1 || dz == 0 || dz == depth - 1);
                set(w, new BlockPos(x0 + dx, y0, z0 + dz), edge ? pal.foundation : pal.floor);
            }
        }
        for (int dy = 1; dy <= height; dy++) {
            for (int dx = 0; dx < width; dx++) {
                for (int dz = 0; dz < depth; dz++) {
                    boolean edgeX = (dx == 0 || dx == width - 1);
                    boolean edgeZ = (dz == 0 || dz == depth - 1);
                    if (!edgeX && !edgeZ) continue;
                    boolean corner = edgeX && edgeZ;
                    IBlockState mat = corner ? pal.pillar : (dy == 1 ? pal.wallAccent : pal.wallPrimary);
                    // Windows at eye level (dy == 2) in middle of walls
                    if (dy == 2 && !corner) {
                        if ((edgeZ && dx == width / 2 && dz == 0) || (edgeX && dz == depth / 2)) {
                            mat = Blocks.GLASS_PANE.getDefaultState();
                        }
                    }
                    set(w, new BlockPos(x0 + dx, y0 + dy, z0 + dz), mat);
                }
            }
        }
        // Front door facing South (z0 + depth - 1)
        int doorX = x0 + width / 2;
        int doorZ = z0 + depth - 1;
        placeDoor(w, new BlockPos(doorX, y0 + 1, doorZ), pal.doorBlock, EnumFacing.NORTH);
        // Entrance step
        set(w, new BlockPos(doorX, y0, doorZ + 1), pal.roofStairs.withProperty(BlockStairs.FACING, EnumFacing.NORTH));
        // Interior wall-mounted torch attached to south wall above the door
        set(w, new BlockPos(doorX, y0 + 3, doorZ - 1), Blocks.TORCH.getDefaultState().withProperty(BlockTorch.FACING, EnumFacing.NORTH));
    }

    // =========================================================================
    // 1. MEETING POINT / BELL PLAZA (Center of every modern 1.14+ village)
    // =========================================================================
    public static void buildMeetingPoint(World w, int cx, int y0, int cz, VillagePalette pal, Random rand) {
        int r = 4;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (dx * dx + dz * dz <= r * r + 2) {
                    fillFoundation(w, cx + dx, y0, cz + dz, pal.foundation);
                    clearAbove(w, cx + dx, y0 + 1, cz + dz, 8);
                    boolean rim = Math.abs(dx) <= 1 && Math.abs(dz) <= 1;
                    set(w, new BlockPos(cx + dx, y0, cz + dz), rim ? pal.foundation : pal.pathBlock);
                }
            }
        }
        // Central well/fountain basin
        set(w, new BlockPos(cx, y0, cz), Blocks.WATER.getDefaultState());
        set(w, new BlockPos(cx, y0 - 1, cz), pal.foundation);
        // Corner pillars & canopy
        for (int sx : new int[]{-2, 2}) {
            for (int sz : new int[]{-2, 2}) {
                for (int dy = 1; dy <= 3; dy++) {
                    set(w, new BlockPos(cx + sx, y0 + dy, cz + sz), dy == 1 ? pal.foundation : pal.fence);
                }
                set(w, new BlockPos(cx + sx, y0 + 4, cz + sz), pal.awningA);
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                boolean stripe = ((dx + dz) & 1) == 0;
                set(w, new BlockPos(cx + dx, y0 + 4, cz + dz), stripe ? pal.awningA : pal.awningB);
            }
        }
        // Hanging Bell + stone arch on north rim
        set(w, new BlockPos(cx, y0 + 1, cz - 2), pal.foundation);
        set(w, new BlockPos(cx, y0 + 2, cz - 2), ModBlocks.BELL.getDefaultState());
        // Corner torches
        set(w, new BlockPos(cx - 2, y0 + 5, cz - 2), Blocks.TORCH.getDefaultState());
        set(w, new BlockPos(cx + 2, y0 + 5, cz - 2), Blocks.TORCH.getDefaultState());
        set(w, new BlockPos(cx - 2, y0 + 5, cz + 2), Blocks.TORCH.getDefaultState());
        set(w, new BlockPos(cx + 2, y0 + 5, cz + 2), Blocks.TORCH.getDefaultState());

        // Spawn village defender Iron Golem + 2 villagers
        EntityIronGolem golem = new EntityIronGolem(w);
        golem.setPlayerCreated(false);
        golem.setLocationAndAngles(cx + 2.5, y0 + 1, cz + 0.5, 0.0F, 0.0F);
        w.spawnEntity(golem);
        spawnVillager(w, cx - 2, y0 + 1, cz + 1, pal);
        spawnVillager(w, cx + 1, y0 + 1, cz + 2, pal);
    }

    // =========================================================================
    // 2. SMALL FURNISHED COTTAGE (1 Bed)
    // =========================================================================
    public static void buildSmallHouse(World w, int x0, int y0, int z0, VillagePalette pal, Random rand) {
        buildShell(w, x0, y0, z0, 6, 4, 6, pal);
        buildRoof(w, x0, y0 + 4, z0, 6, 6, pal);
        placeBed(w, new BlockPos(x0 + 1, y0 + 1, z0 + 2), EnumFacing.NORTH);
        set(w, new BlockPos(x0 + 4, y0 + 1, z0 + 1), Blocks.CRAFTING_TABLE.getDefaultState());
        set(w, new BlockPos(x0 + 2, y0 + 1, z0 + 2), pal.carpet);
        set(w, new BlockPos(x0 + 3, y0 + 1, z0 + 2), pal.carpet);
        spawnVillager(w, x0 + 3, y0 + 1, z0 + 3, pal);
    }

    // =========================================================================
    // 3. MEDIUM FURNISHED HOUSE (2 Beds + Loot Chest)
    // =========================================================================
    public static void buildMediumHouse(World w, int x0, int y0, int z0, VillagePalette pal, Random rand) {
        buildShell(w, x0, y0, z0, 8, 4, 7, pal);
        buildRoof(w, x0, y0 + 4, z0, 8, 7, pal);
        placeBed(w, new BlockPos(x0 + 1, y0 + 1, z0 + 2), EnumFacing.NORTH);
        placeBed(w, new BlockPos(x0 + 6, y0 + 1, z0 + 2), EnumFacing.NORTH);
        placeLootChest(w, new BlockPos(x0 + 3, y0 + 1, z0 + 1), EnumFacing.SOUTH, rand);
        set(w, new BlockPos(x0 + 4, y0 + 1, z0 + 1), Blocks.CRAFTING_TABLE.getDefaultState());
        for (int dx = 2; dx <= 5; dx++) {
            set(w, new BlockPos(x0 + dx, y0 + 1, z0 + 3), pal.carpet);
        }
        spawnVillager(w, x0 + 3, y0 + 1, z0 + 4, pal);
        spawnVillager(w, x0 + 5, y0 + 1, z0 + 4, pal);
    }

    // =========================================================================
    // 4. TWO-STORY LARGE HOUSE (Upstairs 2-Bed Suite)
    // =========================================================================
    public static void buildTwoStoryHouse(World w, int x0, int y0, int z0, VillagePalette pal, Random rand) {
        buildShell(w, x0, y0, z0, 8, 7, 7, pal);
        buildRoof(w, x0, y0 + 7, z0, 8, 7, pal);
        // Second floor deck at y0 + 4
        for (int dx = 1; dx < 7; dx++) {
            for (int dz = 1; dz < 6; dz++) {
                set(w, new BlockPos(x0 + dx, y0 + 4, z0 + dz), pal.floor);
            }
        }
        // Ladder shaft
        set(w, new BlockPos(x0 + 1, y0 + 4, z0 + 4), Blocks.AIR.getDefaultState());
        for (int dy = 1; dy <= 4; dy++) {
            set(w, new BlockPos(x0 + 1, y0 + dy, z0 + 4), Blocks.LADDER.getDefaultState().withProperty(BlockLadder.FACING, EnumFacing.EAST));
        }
        // Upstairs windows & 2 beds
        set(w, new BlockPos(x0 + 3, y0 + 6, z0 + 6), Blocks.GLASS_PANE.getDefaultState());
        set(w, new BlockPos(x0 + 4, y0 + 6, z0 + 6), Blocks.GLASS_PANE.getDefaultState());
        placeBed(w, new BlockPos(x0 + 2, y0 + 5, z0 + 2), EnumFacing.NORTH);
        placeBed(w, new BlockPos(x0 + 5, y0 + 5, z0 + 2), EnumFacing.NORTH);
        set(w, new BlockPos(x0 + 4, y0 + 6, z0 + 1), Blocks.TORCH.getDefaultState().withProperty(BlockTorch.FACING, EnumFacing.SOUTH));
        placeLootChest(w, new BlockPos(x0 + 6, y0 + 1, z0 + 1), EnumFacing.WEST, rand);
        spawnVillager(w, x0 + 4, y0 + 1, z0 + 3, pal);
        spawnVillager(w, x0 + 4, y0 + 5, z0 + 3, pal);
    }

    // =========================================================================
    // 5. MODERN LIBRARY (Bookshelves + Lectern)
    // =========================================================================
    public static void buildLibrary(World w, int x0, int y0, int z0, VillagePalette pal, Random rand) {
        buildShell(w, x0, y0, z0, 9, 4, 7, pal);
        buildRoof(w, x0, y0 + 4, z0, 9, 7, pal);
        for (int dx = 1; dx <= 7; dx++) {
            if (dx == 4) continue;
            set(w, new BlockPos(x0 + dx, y0 + 1, z0 + 1), Blocks.BOOKSHELF.getDefaultState());
            set(w, new BlockPos(x0 + dx, y0 + 2, z0 + 1), Blocks.BOOKSHELF.getDefaultState());
        }
        set(w, new BlockPos(x0 + 4, y0 + 1, z0 + 2), ModBlocks.LECTERN.getDefaultState());
        set(w, new BlockPos(x0 + 2, y0 + 1, z0 + 3), pal.carpet);
        set(w, new BlockPos(x0 + 6, y0 + 1, z0 + 3), pal.carpet);
        spawnVillager(w, x0 + 4, y0 + 1, z0 + 4, pal);
    }

    // =========================================================================
    // 6. SMITHY / WEAPONSMITH & ARMORER FORGE (Blast Furnace, Grindstone, Smithing Table)
    // =========================================================================
    public static void buildSmithy(World w, int x0, int y0, int z0, VillagePalette pal, Random rand) {
        buildShell(w, x0, y0, z0, 7, 4, 7, pal);
        buildRoof(w, x0, y0 + 4, z0, 7, 7, pal);
        // Fireproof Smithy: replace East wall (x0+6) with stone so lava can NEVER ignite wooden walls!
        for (int dy = 1; dy <= 4; dy++) {
            for (int dz = 0; dz < 7; dz++) {
                set(w, new BlockPos(x0 + 6, y0 + dy, z0 + dz), pal.foundation);
            }
        }
        // Covered fireproof stone forge patio attached on the East side (x0+7..x0+10)
        IBlockState stoneRoof = Blocks.STONE_SLAB.getDefaultState();
        for (int dx = 7; dx <= 10; dx++) {
            for (int dz = 0; dz < 7; dz++) {
                fillFoundation(w, x0 + dx, y0, z0 + dz, pal.foundation);
                clearAbove(w, x0 + dx, y0 + 1, z0 + dz, 6);
                set(w, new BlockPos(x0 + dx, y0, z0 + dz), pal.foundation);
                set(w, new BlockPos(x0 + dx, y0 + 4, z0 + dz), stoneRoof);
            }
        }
        // Cobblestone forge pillars (fireproof!)
        for (int dy = 1; dy <= 3; dy++) {
            set(w, new BlockPos(x0 + 10, y0 + dy, z0), pal.foundation);
            set(w, new BlockPos(x0 + 10, y0 + dy, z0 + 6), pal.foundation);
        }

        // Enclosed fireproof lava trough at far East corner (x0+9, z0+1) with cobblestone surround & iron bars
        set(w, new BlockPos(x0 + 9, y0, z0 + 1), Blocks.COBBLESTONE.getDefaultState());
        set(w, new BlockPos(x0 + 9, y0 + 1, z0 + 1), Blocks.LAVA.getDefaultState());
        set(w, new BlockPos(x0 + 8, y0 + 1, z0 + 1), Blocks.COBBLESTONE.getDefaultState());
        set(w, new BlockPos(x0 + 10, y0 + 1, z0 + 1), Blocks.COBBLESTONE.getDefaultState());
        set(w, new BlockPos(x0 + 9, y0 + 1, z0), Blocks.COBBLESTONE.getDefaultState());
        set(w, new BlockPos(x0 + 9, y0 + 1, z0 + 2), Blocks.IRON_BARS.getDefaultState());
        set(w, new BlockPos(x0 + 9, y0 + 2, z0 + 1), Blocks.IRON_BARS.getDefaultState());

        set(w, new BlockPos(x0 + 7, y0 + 1, z0 + 3), ModBlocks.BLAST_FURNACE.getDefaultState().withProperty(BlockHorizontal.FACING, EnumFacing.EAST));
        set(w, new BlockPos(x0 + 7, y0 + 1, z0 + 4), ModBlocks.GRINDSTONE.getDefaultState().withProperty(BlockHorizontal.FACING, EnumFacing.EAST));
        set(w, new BlockPos(x0 + 7, y0 + 1, z0 + 5), ModBlocks.SMITHING_TABLE.getDefaultState());

        // Inside smithy: bed + blacksmith loot chest
        placeBed(w, new BlockPos(x0 + 1, y0 + 1, z0 + 2), EnumFacing.NORTH);
        placeLootChest(w, new BlockPos(x0 + 5, y0 + 1, z0 + 1), EnumFacing.WEST, rand);
        spawnVillager(w, x0 + 8, y0 + 1, z0 + 4, pal);
        spawnVillager(w, x0 + 3, y0 + 1, z0 + 4, pal);
    }

    // =========================================================================
    // 7. TEMPLE / CHURCH (Steeple Tower + Brewing Stand)
    // =========================================================================
    public static void buildChurch(World w, int x0, int y0, int z0, VillagePalette pal, Random rand) {
        buildShell(w, x0, y0, z0, 7, 5, 8, pal);
        // Steeple tower rising 5 blocks higher on north half
        for (int dy = 5; dy <= 10; dy++) {
            for (int dx = 1; dx <= 5; dx++) {
                for (int dz = 0; dz <= 4; dz++) {
                    boolean edge = (dx == 1 || dx == 5 || dz == 0 || dz == 4);
                    if (!edge && dy < 10) {
                        set(w, new BlockPos(x0 + dx, y0 + dy, z0 + dz), Blocks.AIR.getDefaultState());
                        continue;
                    }
                    IBlockState mat = (dy == 8 && ((dx == 3 && (dz == 0 || dz == 4)) || (dz == 2 && (dx == 1 || dx == 5))))
                        ? pal.stainedGlass : pal.foundation;
                    set(w, new BlockPos(x0 + dx, y0 + dy, z0 + dz), mat);
                }
            }
        }
        // Crenelations on steeple top
        for (int dx = 1; dx <= 5; dx += 2) {
            set(w, new BlockPos(x0 + dx, y0 + 11, z0), pal.foundation);
            set(w, new BlockPos(x0 + dx, y0 + 11, z0 + 4), pal.foundation);
        }
        // South nave roof
        for (int dx = 0; dx < 7; dx++) {
            for (int dz = 5; dz < 8; dz++) {
                set(w, new BlockPos(x0 + dx, y0 + 5, z0 + dz), pal.foundation);
            }
        }
        // Altar + Brewing Stand
        set(w, new BlockPos(x0 + 3, y0 + 1, z0 + 1), pal.wallAccent);
        set(w, new BlockPos(x0 + 3, y0 + 2, z0 + 1), Blocks.BREWING_STAND.getDefaultState());
        set(w, new BlockPos(x0 + 3, y0 + 2, z0), pal.stainedGlass);
        spawnVillager(w, x0 + 3, y0 + 1, z0 + 4, pal);
    }

    // =========================================================================
    // 8. BUTCHER SHOP (Smoker + Livestock Pen)
    // =========================================================================
    public static void buildButcherShop(World w, int x0, int y0, int z0, VillagePalette pal, Random rand) {
        buildShell(w, x0, y0, z0, 7, 4, 6, pal);
        buildRoof(w, x0, y0 + 4, z0, 7, 6, pal);
        set(w, new BlockPos(x0 + 2, y0 + 1, z0 + 1), ModBlocks.SMOKER.getDefaultState().withProperty(BlockHorizontal.FACING, EnumFacing.SOUTH));
        set(w, new BlockPos(x0 + 3, y0 + 1, z0 + 1), ModBlocks.SMOKER.getDefaultState().withProperty(BlockHorizontal.FACING, EnumFacing.SOUTH));
        // Fenced animal pen behind shop (z0-4..z0-1)
        for (int dx = 0; dx < 7; dx++) {
            for (int dz = -4; dz <= -1; dz++) {
                fillFoundation(w, x0 + dx, y0, z0 + dz, pal.foundation);
                clearAbove(w, x0 + dx, y0 + 1, z0 + dz, 4);
                set(w, new BlockPos(x0 + dx, y0, z0 + dz), Blocks.GRASS.getDefaultState());
                if (dx == 0 || dx == 6 || dz == -4) {
                    set(w, new BlockPos(x0 + dx, y0 + 1, z0 + dz), pal.fence);
                }
            }
        }
        EntityPig pig = new EntityPig(w);
        pig.setLocationAndAngles(x0 + 2.5, y0 + 1, z0 - 2.5, 0, 0);
        w.spawnEntity(pig);
        EntitySheep sheep = new EntitySheep(w);
        sheep.setLocationAndAngles(x0 + 4.5, y0 + 1, z0 - 2.5, 0, 0);
        w.spawnEntity(sheep);
        spawnVillager(w, x0 + 3, y0 + 1, z0 + 3, pal);
    }

    // =========================================================================
    // 9. DEDICATED PROFESSION WORKSHOPS (Cartographer, Fletcher, Shepherd, Mason, Tannery, Fisherman)
    // =========================================================================
    public static void buildProfessionWorkshop(World w, int x0, int y0, int z0, VillagePalette pal, Block workstation, Random rand) {
        buildShell(w, x0, y0, z0, 7, 4, 6, pal);
        buildRoof(w, x0, y0 + 4, z0, 7, 6, pal);
        IBlockState wsState = workstation.getDefaultState();
        if (wsState.getPropertyKeys().contains(BlockHorizontal.FACING)) {
            wsState = wsState.withProperty(BlockHorizontal.FACING, EnumFacing.SOUTH);
        }
        set(w, new BlockPos(x0 + 2, y0 + 1, z0 + 1), wsState);
        if (workstation == Blocks.CAULDRON) {
            set(w, new BlockPos(x0 + 2, y0 + 1, z0 + 1), Blocks.CAULDRON.getDefaultState().withProperty(BlockCauldron.LEVEL, 3));
        }
        placeBed(w, new BlockPos(x0 + 5, y0 + 1, z0 + 2), EnumFacing.NORTH);
        set(w, new BlockPos(x0 + 3, y0 + 1, z0 + 3), pal.carpet);
        spawnVillager(w, x0 + 3, y0 + 1, z0 + 3, pal);
    }

    // =========================================================================
    // 10. MODERN FRAMED CROP FARM (Central Water Channel + Composter)
    // =========================================================================
    public static void buildFarm(World w, int x0, int y0, int z0, VillagePalette pal, Random rand) {
        Block cropBlock = rand.nextBoolean() ? Blocks.WHEAT : (rand.nextBoolean() ? Blocks.CARROTS : Blocks.POTATOES);
        int width = 7, depth = 9;
        for (int dx = 0; dx < width; dx++) {
            for (int dz = 0; dz < depth; dz++) {
                fillFoundation(w, x0 + dx, y0, z0 + dz, pal.foundation);
                clearAbove(w, x0 + dx, y0 + 1, z0 + dz, 4);
                boolean border = (dx == 0 || dx == width - 1 || dz == 0 || dz == depth - 1);
                if (border) {
                    set(w, new BlockPos(x0 + dx, y0, z0 + dz), pal.pillar);
                } else if (dx == 3) {
                    set(w, new BlockPos(x0 + dx, y0, z0 + dz), Blocks.WATER.getDefaultState());
                } else {
                    set(w, new BlockPos(x0 + dx, y0, z0 + dz), Blocks.FARMLAND.getDefaultState().withProperty(BlockFarmland.MOISTURE, 7));
                    int age = rand.nextInt(5) + 3;
                    if (cropBlock instanceof BlockCrops) {
                        set(w, new BlockPos(x0 + dx, y0 + 1, z0 + dz), ((BlockCrops) cropBlock).withAge(Math.min(((BlockCrops) cropBlock).getMaxAge(), age)));
                    }
                }
            }
        }
        // Composter sitting on top of the water channel rim (iconic 1.14+ farm detail!)
        set(w, new BlockPos(x0 + 3, y0 + 1, z0), ModBlocks.COMPOSTER.getDefaultState());
        spawnVillager(w, x0 + 3, y0 + 1, z0 + depth - 1, pal);
    }

    // =========================================================================
    // 11. LAMP POSTS & HAY BALE PILES
    // =========================================================================
    public static void buildLampPost(World w, int x, int y0, int z, VillagePalette pal) {
        fillFoundation(w, x, y0, z, pal.foundation);
        set(w, new BlockPos(x, y0 + 1, z), pal.fence);
        set(w, new BlockPos(x, y0 + 2, z), pal.fence);
        set(w, new BlockPos(x, y0 + 3, z), pal.lampHead);
        set(w, new BlockPos(x + 1, y0 + 3, z), Blocks.TORCH.getDefaultState().withProperty(BlockTorch.FACING, EnumFacing.EAST));
        set(w, new BlockPos(x - 1, y0 + 3, z), Blocks.TORCH.getDefaultState().withProperty(BlockTorch.FACING, EnumFacing.WEST));
        set(w, new BlockPos(x, y0 + 3, z + 1), Blocks.TORCH.getDefaultState().withProperty(BlockTorch.FACING, EnumFacing.SOUTH));
        set(w, new BlockPos(x, y0 + 3, z - 1), Blocks.TORCH.getDefaultState().withProperty(BlockTorch.FACING, EnumFacing.NORTH));
    }

    public static void buildHayPile(World w, int x0, int y0, int z0, VillagePalette pal) {
        IBlockState block = (pal.style == VillagePalette.Style.DESERT)
            ? Blocks.SANDSTONE.getDefaultState() : Blocks.HAY_BLOCK.getDefaultState();
        for (int dx = 0; dx < 2; dx++) {
            for (int dz = 0; dz < 2; dz++) {
                fillFoundation(w, x0 + dx, y0, z0 + dz, pal.foundation);
                set(w, new BlockPos(x0 + dx, y0 + 1, z0 + dz), block);
            }
        }
        set(w, new BlockPos(x0, y0 + 2, z0), block);
    }
}
