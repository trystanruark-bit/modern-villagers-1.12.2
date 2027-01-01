package com.modernvillagers.villager;

import com.modernvillagers.init.ModBlocks;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

import java.util.*;

/**
 * Authentic 1.14-1.20.1 Village & Pillage trade pools for all 13 professions across all 5 levels.
 * Post-1.12.2 trade items are faithfully substituted with 1.12.2 vanilla equivalents (and our Bell).
 */
public class TradeTableRegistry {

    @FunctionalInterface
    public interface TradeFactory {
        ModernTradeOffer create(Random rand);
    }

    private static final Map<VillagerProfessionType, Map<VillagerLevel, List<TradeFactory>>> TABLES = new EnumMap<>(VillagerProfessionType.class);

    public static void init() {
        TABLES.clear();
        registerFarmer();
        registerLibrarian();
        registerArmorer();
        registerWeaponsmith();
        registerToolsmith();
        registerCleric();
        registerButcher();
        registerFisherman();
        registerFletcher();
        registerCartographer();
        registerLeatherworker();
        registerMason();
        registerShepherd();
    }

    public static List<ModernTradeOffer> rollTrades(VillagerProfessionType prof, VillagerLevel level, Random rand) {
        if (TABLES.isEmpty()) init();
        Map<VillagerLevel, List<TradeFactory>> byLevel = TABLES.get(prof);
        if (byLevel == null) return Collections.emptyList();
        List<TradeFactory> pool = byLevel.get(level);
        if (pool == null || pool.isEmpty()) return Collections.emptyList();

        List<TradeFactory> shuffled = new ArrayList<>(pool);
        Collections.shuffle(shuffled, rand);
        int count = Math.min(2, shuffled.size());
        List<ModernTradeOffer> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            result.add(shuffled.get(i).create(rand));
        }
        return result;
    }

    private static void add(VillagerProfessionType prof, VillagerLevel level, TradeFactory factory) {
        TABLES.computeIfAbsent(prof, k -> new EnumMap<>(VillagerLevel.class))
            .computeIfAbsent(level, k -> new ArrayList<>())
            .add(factory);
    }

    private static TradeFactory buyForEmerald(Item item, int count, int maxUses, int xp) {
        return r -> new ModernTradeOffer(new ItemStack(item, count), new ItemStack(Items.EMERALD), maxUses, xp, 0.05F);
    }

    private static TradeFactory buyForEmeraldMeta(Item item, int meta, int count, int maxUses, int xp) {
        return r -> new ModernTradeOffer(new ItemStack(item, count, meta), new ItemStack(Items.EMERALD), maxUses, xp, 0.05F);
    }

    private static TradeFactory sellForEmeralds(int emeralds, Item item, int count, int maxUses, int xp) {
        return r -> new ModernTradeOffer(new ItemStack(Items.EMERALD, emeralds), new ItemStack(item, count), maxUses, xp, 0.05F);
    }

    private static TradeFactory sellForEmeraldsMeta(int emeralds, Item item, int meta, int count, int maxUses, int xp) {
        return r -> new ModernTradeOffer(new ItemStack(Items.EMERALD, emeralds), new ItemStack(item, count, meta), maxUses, xp, 0.05F);
    }

    private static TradeFactory sellEnchanted(Item item, int baseEmeralds, int maxUses, int xp) {
        return r -> {
            int enchantLevel = 5 + r.nextInt(15);
            ItemStack stack = EnchantmentHelper.addRandomEnchantment(r, new ItemStack(item), enchantLevel, false);
            int cost = MathHelper.clamp(baseEmeralds + r.nextInt(10), 1, 64);
            return new ModernTradeOffer(new ItemStack(Items.EMERALD, cost), stack, maxUses, xp, 0.2F);
        };
    }

    private static TradeFactory sellEnchantedBook(int xp) {
        return r -> {
            List<Enchantment> all = new ArrayList<>();
            for (Enchantment e : Enchantment.REGISTRY) {
                if (e != null) all.add(e);
            }
            Enchantment ench = all.get(r.nextInt(all.size()));
            int lvl = MathHelper.getInt(r, ench.getMinLevel(), ench.getMaxLevel());
            ItemStack book = ItemEnchantedBook.getEnchantedItemStack(new EnchantmentData(ench, lvl));
            int cost = 2 + r.nextInt(5 + lvl * 10) + 3 * lvl;
            if (ench.isTreasureEnchantment()) cost *= 2;
            cost = MathHelper.clamp(cost, 1, 64);
            return new ModernTradeOffer(
                new ItemStack(Items.EMERALD, cost),
                new ItemStack(Items.BOOK),
                book, 12, xp, 0.2F
            );
        };
    }

    private static void registerFarmer() {
        VillagerProfessionType p = VillagerProfessionType.FARMER;
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.WHEAT, 20, 16, 2));
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.POTATO, 26, 16, 2));
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.CARROT, 22, 16, 2));
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.BEETROOT, 15, 16, 2));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(1, Items.BREAD, 6, 16, 1));

        add(p, VillagerLevel.APPRENTICE, buyForEmerald(Item.getItemFromBlock(Blocks.PUMPKIN), 6, 12, 10));
        add(p, VillagerLevel.APPRENTICE, sellForEmeralds(1, Items.PUMPKIN_PIE, 4, 12, 5));
        add(p, VillagerLevel.APPRENTICE, sellForEmeralds(1, Items.APPLE, 4, 16, 5));

        add(p, VillagerLevel.JOURNEYMAN, buyForEmerald(Item.getItemFromBlock(Blocks.MELON_BLOCK), 4, 12, 20));
        add(p, VillagerLevel.JOURNEYMAN, sellForEmeralds(3, Items.COOKIE, 18, 12, 10));

        add(p, VillagerLevel.EXPERT, sellForEmeralds(1, Items.CAKE, 1, 12, 15));
        add(p, VillagerLevel.EXPERT, sellForEmeralds(1, Items.MUSHROOM_STEW, 1, 12, 15));

        add(p, VillagerLevel.MASTER, sellForEmeralds(3, Items.GOLDEN_CARROT, 3, 12, 30));
        add(p, VillagerLevel.MASTER, sellForEmeralds(4, Items.SPECKLED_MELON, 3, 12, 30));
    }

    private static void registerLibrarian() {
        VillagerProfessionType p = VillagerProfessionType.LIBRARIAN;
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.PAPER, 24, 16, 2));
        add(p, VillagerLevel.NOVICE, sellEnchantedBook(1));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(9, Item.getItemFromBlock(Blocks.BOOKSHELF), 1, 12, 1));

        add(p, VillagerLevel.APPRENTICE, buyForEmerald(Items.BOOK, 4, 12, 10));
        add(p, VillagerLevel.APPRENTICE, sellEnchantedBook(5));
        add(p, VillagerLevel.APPRENTICE, sellForEmeralds(1, Item.getItemFromBlock(Blocks.GLOWSTONE), 1, 12, 5));

        add(p, VillagerLevel.JOURNEYMAN, buyForEmeraldMeta(Items.DYE, 0, 5, 12, 20));
        add(p, VillagerLevel.JOURNEYMAN, sellEnchantedBook(10));
        add(p, VillagerLevel.JOURNEYMAN, sellForEmeralds(1, Item.getItemFromBlock(Blocks.GLASS), 4, 12, 10));

        add(p, VillagerLevel.EXPERT, buyForEmerald(Items.WRITABLE_BOOK, 2, 12, 30));
        add(p, VillagerLevel.EXPERT, sellEnchantedBook(15));
        add(p, VillagerLevel.EXPERT, sellForEmeralds(5, Items.CLOCK, 1, 12, 15));
        add(p, VillagerLevel.EXPERT, sellForEmeralds(4, Items.COMPASS, 1, 12, 15));

        add(p, VillagerLevel.MASTER, sellForEmeralds(20, Items.NAME_TAG, 1, 12, 30));
    }

    private static void registerArmorer() {
        VillagerProfessionType p = VillagerProfessionType.ARMORER;
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.COAL, 15, 16, 2));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(5, Items.IRON_HELMET, 1, 12, 1));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(9, Items.IRON_CHESTPLATE, 1, 12, 1));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(7, Items.IRON_LEGGINGS, 1, 12, 1));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(4, Items.IRON_BOOTS, 1, 12, 1));

        add(p, VillagerLevel.APPRENTICE, buyForEmerald(Items.IRON_INGOT, 4, 12, 10));
        add(p, VillagerLevel.APPRENTICE, sellForEmeralds(36, Item.getItemFromBlock(ModBlocks.BELL), 1, 12, 5));
        add(p, VillagerLevel.APPRENTICE, sellForEmeralds(3, Items.CHAINMAIL_LEGGINGS, 1, 12, 5));
        add(p, VillagerLevel.APPRENTICE, sellForEmeralds(1, Items.CHAINMAIL_BOOTS, 1, 12, 5));

        add(p, VillagerLevel.JOURNEYMAN, buyForEmerald(Items.LAVA_BUCKET, 1, 12, 20));
        add(p, VillagerLevel.JOURNEYMAN, buyForEmerald(Items.DIAMOND, 1, 12, 20));
        add(p, VillagerLevel.JOURNEYMAN, sellForEmeralds(5, Items.SHIELD, 1, 12, 10));
        add(p, VillagerLevel.JOURNEYMAN, sellForEmeralds(4, Items.CHAINMAIL_CHESTPLATE, 1, 12, 10));

        add(p, VillagerLevel.EXPERT, sellEnchanted(Items.DIAMOND_LEGGINGS, 14, 3, 15));
        add(p, VillagerLevel.EXPERT, sellEnchanted(Items.DIAMOND_BOOTS, 8, 3, 15));

        add(p, VillagerLevel.MASTER, sellEnchanted(Items.DIAMOND_HELMET, 8, 3, 30));
        add(p, VillagerLevel.MASTER, sellEnchanted(Items.DIAMOND_CHESTPLATE, 16, 3, 30));
    }

    private static void registerWeaponsmith() {
        VillagerProfessionType p = VillagerProfessionType.WEAPONSMITH;
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.COAL, 15, 16, 2));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(3, Items.IRON_AXE, 1, 12, 1));
        add(p, VillagerLevel.NOVICE, sellEnchanted(Items.IRON_SWORD, 2, 3, 1));

        add(p, VillagerLevel.APPRENTICE, buyForEmerald(Items.IRON_INGOT, 4, 12, 10));
        add(p, VillagerLevel.APPRENTICE, sellForEmeralds(36, Item.getItemFromBlock(ModBlocks.BELL), 1, 12, 5));

        add(p, VillagerLevel.JOURNEYMAN, buyForEmerald(Items.FLINT, 24, 12, 20));
        add(p, VillagerLevel.JOURNEYMAN, sellEnchanted(Items.IRON_AXE, 4, 3, 10));

        add(p, VillagerLevel.EXPERT, buyForEmerald(Items.DIAMOND, 1, 12, 30));
        add(p, VillagerLevel.EXPERT, sellEnchanted(Items.DIAMOND_AXE, 12, 3, 15));

        add(p, VillagerLevel.MASTER, sellEnchanted(Items.DIAMOND_SWORD, 8, 3, 30));
    }

    private static void registerToolsmith() {
        VillagerProfessionType p = VillagerProfessionType.TOOLSMITH;
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.COAL, 15, 16, 2));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(1, Items.STONE_AXE, 1, 12, 1));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(1, Items.STONE_SHOVEL, 1, 12, 1));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(1, Items.STONE_PICKAXE, 1, 12, 1));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(1, Items.STONE_HOE, 1, 12, 1));

        add(p, VillagerLevel.APPRENTICE, buyForEmerald(Items.IRON_INGOT, 4, 12, 10));
        add(p, VillagerLevel.APPRENTICE, sellForEmeralds(36, Item.getItemFromBlock(ModBlocks.BELL), 1, 12, 5));

        add(p, VillagerLevel.JOURNEYMAN, buyForEmerald(Items.FLINT, 30, 12, 20));
        add(p, VillagerLevel.JOURNEYMAN, sellEnchanted(Items.IRON_AXE, 2, 3, 10));
        add(p, VillagerLevel.JOURNEYMAN, sellEnchanted(Items.IRON_SHOVEL, 2, 3, 10));
        add(p, VillagerLevel.JOURNEYMAN, sellEnchanted(Items.IRON_PICKAXE, 3, 3, 10));
        add(p, VillagerLevel.JOURNEYMAN, sellForEmeralds(4, Items.DIAMOND_HOE, 1, 3, 10));

        add(p, VillagerLevel.EXPERT, buyForEmerald(Items.DIAMOND, 1, 12, 30));
        add(p, VillagerLevel.EXPERT, sellEnchanted(Items.DIAMOND_AXE, 12, 3, 15));
        add(p, VillagerLevel.EXPERT, sellEnchanted(Items.DIAMOND_SHOVEL, 5, 3, 15));

        add(p, VillagerLevel.MASTER, sellEnchanted(Items.DIAMOND_PICKAXE, 13, 3, 30));
    }

    private static void registerCleric() {
        VillagerProfessionType p = VillagerProfessionType.CLERIC;
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.ROTTEN_FLESH, 32, 16, 2));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(1, Items.REDSTONE, 2, 12, 1));

        add(p, VillagerLevel.APPRENTICE, buyForEmerald(Items.GOLD_INGOT, 3, 12, 10));
        add(p, VillagerLevel.APPRENTICE, sellForEmeraldsMeta(1, Items.DYE, 4, 1, 12, 5)); // Lapis Lazuli

        add(p, VillagerLevel.JOURNEYMAN, buyForEmerald(Items.RABBIT_FOOT, 2, 12, 20));
        add(p, VillagerLevel.JOURNEYMAN, sellForEmeralds(4, Item.getItemFromBlock(Blocks.GLOWSTONE), 1, 12, 10));

        add(p, VillagerLevel.EXPERT, buyForEmerald(Items.GLASS_BOTTLE, 9, 12, 30));
        add(p, VillagerLevel.EXPERT, sellForEmeralds(5, Items.ENDER_PEARL, 1, 12, 15));

        add(p, VillagerLevel.MASTER, buyForEmerald(Items.NETHER_WART, 22, 12, 30));
        add(p, VillagerLevel.MASTER, sellForEmeralds(3, Items.EXPERIENCE_BOTTLE, 1, 12, 30));
    }

    private static void registerButcher() {
        VillagerProfessionType p = VillagerProfessionType.BUTCHER;
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.CHICKEN, 14, 16, 2));
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.PORKCHOP, 7, 16, 2));
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.RABBIT, 4, 16, 2));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(1, Items.RABBIT_STEW, 1, 12, 1));

        add(p, VillagerLevel.APPRENTICE, buyForEmerald(Items.COAL, 15, 16, 2));
        add(p, VillagerLevel.APPRENTICE, sellForEmeralds(1, Items.COOKED_PORKCHOP, 5, 16, 5));
        add(p, VillagerLevel.APPRENTICE, sellForEmeralds(1, Items.COOKED_CHICKEN, 8, 16, 5));

        add(p, VillagerLevel.JOURNEYMAN, buyForEmerald(Items.MUTTON, 7, 16, 20));
        add(p, VillagerLevel.JOURNEYMAN, buyForEmerald(Items.BEEF, 10, 16, 20));

        add(p, VillagerLevel.EXPERT, buyForEmerald(Items.MELON, 10, 12, 30));
        add(p, VillagerLevel.EXPERT, sellForEmeralds(1, Items.COOKED_BEEF, 5, 16, 15));

        add(p, VillagerLevel.MASTER, buyForEmerald(Items.APPLE, 10, 12, 30));
        add(p, VillagerLevel.MASTER, sellForEmeralds(1, Items.COOKED_MUTTON, 5, 16, 30));
    }

    private static void registerFisherman() {
        VillagerProfessionType p = VillagerProfessionType.FISHERMAN;
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.STRING, 20, 16, 2));
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.COAL, 10, 16, 2));
        add(p, VillagerLevel.NOVICE, r -> new ModernTradeOffer(
            new ItemStack(Items.EMERALD, 1), new ItemStack(Items.FISH, 6, 0),
            new ItemStack(Items.COOKED_FISH, 6, 0), 16, 1, 0.05F
        ));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(3, Items.WATER_BUCKET, 1, 12, 1));

        add(p, VillagerLevel.APPRENTICE, buyForEmeraldMeta(Items.FISH, 0, 15, 16, 10));
        add(p, VillagerLevel.APPRENTICE, r -> new ModernTradeOffer(
            new ItemStack(Items.EMERALD, 1), new ItemStack(Items.FISH, 6, 1),
            new ItemStack(Items.COOKED_FISH, 6, 1), 16, 5, 0.05F
        ));
        add(p, VillagerLevel.APPRENTICE, sellForEmeralds(2, Item.getItemFromBlock(Blocks.FURNACE), 1, 12, 5));

        add(p, VillagerLevel.JOURNEYMAN, buyForEmeraldMeta(Items.FISH, 1, 13, 16, 20));
        add(p, VillagerLevel.JOURNEYMAN, sellEnchanted(Items.FISHING_ROD, 7, 3, 10));

        add(p, VillagerLevel.EXPERT, buyForEmeraldMeta(Items.FISH, 2, 6, 12, 30));
        add(p, VillagerLevel.EXPERT, sellForEmeralds(2, Items.BOAT, 1, 12, 15));

        add(p, VillagerLevel.MASTER, buyForEmeraldMeta(Items.FISH, 3, 4, 12, 30));
        add(p, VillagerLevel.MASTER, sellForEmeralds(4, Items.PRISMARINE_CRYSTALS, 4, 12, 30));
    }

    private static void registerFletcher() {
        VillagerProfessionType p = VillagerProfessionType.FLETCHER;
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.STICK, 32, 16, 2));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(1, Items.ARROW, 16, 12, 1));
        add(p, VillagerLevel.NOVICE, r -> new ModernTradeOffer(
            new ItemStack(Items.EMERALD, 1), new ItemStack(Blocks.GRAVEL, 10),
            new ItemStack(Items.FLINT, 10), 12, 1, 0.05F
        ));

        add(p, VillagerLevel.APPRENTICE, buyForEmerald(Items.FLINT, 26, 12, 10));
        add(p, VillagerLevel.APPRENTICE, sellForEmeralds(2, Items.BOW, 1, 12, 5));

        add(p, VillagerLevel.JOURNEYMAN, buyForEmerald(Items.STRING, 14, 16, 20));
        add(p, VillagerLevel.JOURNEYMAN, sellForEmeralds(3, Items.SPECTRAL_ARROW, 8, 12, 10));

        add(p, VillagerLevel.EXPERT, buyForEmerald(Items.FEATHER, 24, 16, 30));
        add(p, VillagerLevel.EXPERT, sellEnchanted(Items.BOW, 7, 3, 15));

        add(p, VillagerLevel.MASTER, buyForEmerald(Item.getItemFromBlock(Blocks.TRIPWIRE_HOOK), 8, 12, 30));
        add(p, VillagerLevel.MASTER, sellForEmeralds(2, Items.SPECTRAL_ARROW, 12, 12, 30));
    }

    private static void registerCartographer() {
        VillagerProfessionType p = VillagerProfessionType.CARTOGRAPHER;
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.PAPER, 24, 16, 2));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(7, Items.MAP, 1, 12, 1));

        add(p, VillagerLevel.APPRENTICE, buyForEmerald(Item.getItemFromBlock(Blocks.GLASS_PANE), 11, 16, 10));
        add(p, VillagerLevel.APPRENTICE, sellForEmeralds(8, Items.COMPASS, 1, 12, 5));

        add(p, VillagerLevel.JOURNEYMAN, buyForEmerald(Items.COMPASS, 1, 12, 20));
        add(p, VillagerLevel.JOURNEYMAN, sellForEmeralds(7, Items.ITEM_FRAME, 1, 12, 10));

        add(p, VillagerLevel.EXPERT, sellForEmeralds(7, Items.ITEM_FRAME, 1, 12, 15));
        add(p, VillagerLevel.EXPERT, r -> new ModernTradeOffer(
            new ItemStack(Items.EMERALD, 3), new ItemStack(Items.BANNER, 1, r.nextInt(16)), 12, 15, 0.05F
        ));

        add(p, VillagerLevel.MASTER, sellForEmeralds(8, Items.BANNER, 1, 12, 30));
        add(p, VillagerLevel.MASTER, sellForEmeralds(12, Items.CLOCK, 1, 12, 30));
    }

    private static void registerLeatherworker() {
        VillagerProfessionType p = VillagerProfessionType.LEATHERWORKER;
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.LEATHER, 6, 16, 2));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(3, Items.LEATHER_LEGGINGS, 1, 12, 1));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(7, Items.LEATHER_CHESTPLATE, 1, 12, 1));

        add(p, VillagerLevel.APPRENTICE, buyForEmerald(Items.FLINT, 26, 12, 10));
        add(p, VillagerLevel.APPRENTICE, sellForEmeralds(5, Items.LEATHER_HELMET, 1, 12, 5));
        add(p, VillagerLevel.APPRENTICE, sellForEmeralds(4, Items.LEATHER_BOOTS, 1, 12, 5));

        add(p, VillagerLevel.JOURNEYMAN, buyForEmerald(Items.RABBIT_HIDE, 9, 12, 20));
        add(p, VillagerLevel.JOURNEYMAN, sellForEmeralds(7, Items.LEATHER_CHESTPLATE, 1, 12, 10));

        add(p, VillagerLevel.EXPERT, buyForEmerald(Items.LEATHER, 4, 12, 30));
        add(p, VillagerLevel.EXPERT, sellForEmeralds(6, Items.IRON_HORSE_ARMOR, 1, 12, 15));

        add(p, VillagerLevel.MASTER, sellForEmeralds(6, Items.SADDLE, 1, 12, 30));
        add(p, VillagerLevel.MASTER, sellForEmeralds(10, Items.DIAMOND_HORSE_ARMOR, 1, 3, 30));
    }

    private static void registerMason() {
        VillagerProfessionType p = VillagerProfessionType.MASON;
        add(p, VillagerLevel.NOVICE, buyForEmerald(Items.CLAY_BALL, 10, 16, 2));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(1, Items.BRICK, 10, 16, 1));

        add(p, VillagerLevel.APPRENTICE, buyForEmerald(Item.getItemFromBlock(Blocks.STONE), 20, 16, 10));
        add(p, VillagerLevel.APPRENTICE, sellForEmeraldsMeta(1, Item.getItemFromBlock(Blocks.STONEBRICK), 3, 4, 16, 5));

        add(p, VillagerLevel.JOURNEYMAN, buyForEmeraldMeta(Item.getItemFromBlock(Blocks.STONE), 1, 16, 16, 20));
        add(p, VillagerLevel.JOURNEYMAN, buyForEmeraldMeta(Item.getItemFromBlock(Blocks.STONE), 3, 16, 16, 20));
        add(p, VillagerLevel.JOURNEYMAN, buyForEmeraldMeta(Item.getItemFromBlock(Blocks.STONE), 5, 16, 16, 20));
        add(p, VillagerLevel.JOURNEYMAN, sellForEmeraldsMeta(1, Item.getItemFromBlock(Blocks.STONE), 2, 4, 16, 10));
        add(p, VillagerLevel.JOURNEYMAN, sellForEmeraldsMeta(1, Item.getItemFromBlock(Blocks.STONE), 4, 4, 16, 10));
        add(p, VillagerLevel.JOURNEYMAN, sellForEmeraldsMeta(1, Item.getItemFromBlock(Blocks.STONE), 6, 4, 16, 10));

        add(p, VillagerLevel.EXPERT, buyForEmerald(Items.QUARTZ, 12, 12, 30));
        add(p, VillagerLevel.EXPERT, r -> new ModernTradeOffer(
            new ItemStack(Items.EMERALD, 1), new ItemStack(Blocks.STAINED_HARDENED_CLAY, 1, r.nextInt(16)), 12, 15, 0.05F
        ));

        add(p, VillagerLevel.MASTER, sellForEmeraldsMeta(1, Item.getItemFromBlock(Blocks.QUARTZ_BLOCK), 2, 1, 12, 30));
        add(p, VillagerLevel.MASTER, sellForEmeraldsMeta(1, Item.getItemFromBlock(Blocks.QUARTZ_BLOCK), 0, 1, 12, 30));
    }

    private static void registerShepherd() {
        VillagerProfessionType p = VillagerProfessionType.SHEPHERD;
        add(p, VillagerLevel.NOVICE, buyForEmeraldMeta(Item.getItemFromBlock(Blocks.WOOL), 0, 18, 16, 2));
        add(p, VillagerLevel.NOVICE, buyForEmeraldMeta(Item.getItemFromBlock(Blocks.WOOL), 12, 18, 16, 2));
        add(p, VillagerLevel.NOVICE, buyForEmeraldMeta(Item.getItemFromBlock(Blocks.WOOL), 15, 18, 16, 2));
        add(p, VillagerLevel.NOVICE, sellForEmeralds(2, Items.SHEARS, 1, 12, 1));

        add(p, VillagerLevel.APPRENTICE, buyForEmeraldMeta(Items.DYE, 15, 12, 16, 10));
        add(p, VillagerLevel.APPRENTICE, r -> new ModernTradeOffer(
            new ItemStack(Items.EMERALD, 1), new ItemStack(Blocks.WOOL, 1, r.nextInt(16)), 16, 5, 0.05F
        ));
        add(p, VillagerLevel.APPRENTICE, r -> new ModernTradeOffer(
            new ItemStack(Items.EMERALD, 1), new ItemStack(Blocks.CARPET, 4, r.nextInt(16)), 16, 5, 0.05F
        ));

        add(p, VillagerLevel.JOURNEYMAN, buyForEmeraldMeta(Items.DYE, 11, 12, 16, 20));
        add(p, VillagerLevel.JOURNEYMAN, r -> new ModernTradeOffer(
            new ItemStack(Items.EMERALD, 3), new ItemStack(Items.BED, 1, r.nextInt(16)), 12, 10, 0.05F
        ));

        add(p, VillagerLevel.EXPERT, buyForEmeraldMeta(Items.DYE, 2, 12, 16, 30));
        add(p, VillagerLevel.EXPERT, r -> new ModernTradeOffer(
            new ItemStack(Items.EMERALD, 3), new ItemStack(Items.BANNER, 1, r.nextInt(16)), 12, 15, 0.05F
        ));

        add(p, VillagerLevel.MASTER, sellForEmeralds(2, Items.PAINTING, 3, 12, 30));
    }
}
