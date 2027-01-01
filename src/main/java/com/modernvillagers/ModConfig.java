package com.modernvillagers;

import com.modernvillagers.villager.VillagerProfessionType;
import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Config(modid = ModernVillagersMod.MODID, name = "modernvillagers")
public class ModConfig {

    @Config.Comment("Maximum number of stackable zombie villager cures that grant discounts (1.14-1.20.1 default is 5).")
    @Config.RangeInt(min = 1, max = 10)
    public static int maxCureDiscountStacks = 5;

    @Config.Comment("Maximum number of times a villager can restock at their workstation per Minecraft day.")
    @Config.RangeInt(min = 1, max = 10)
    public static int restocksPerDay = 2;

    @Config.Comment("Minimum ticks between restocks at a workstation (vanilla 1.14+ is 2400 ticks = 2 minutes).")
    @Config.RangeInt(min = 200, max = 24000)
    public static int minTicksBetweenRestocks = 2400;

    @Config.Comment("Replace 1.12.2 door-based villager breeding with modern bed & food-based breeding.")
    public static boolean enableBedBreeding = true;

    @Config.Comment("Enable modern daily schedule (work hours, afternoon bell gathering, sleeping in beds at night).")
    public static boolean enableDailySchedule = true;

    @Config.Comment("Replace vanilla 1.12.2 villages with full modern 1.14+ biome-themed villages (Plains, Desert, Savanna, Taiga, Snowy).")
    public static boolean enableModernVillages = true;

    @Config.Comment("Grid spacing in chunks between modern villages (vanilla is 32; 24 makes villages slightly easier to find).")
    @Config.RangeInt(min = 12, max = 48)
    public static int modernVillageSpacingChunks = 24;

    @Config.Comment("Automatically retrofit vanilla 1.12.2 villages with beds, a Bell, and workstations (used only if enableModernVillages is false).")
    public static boolean enableVillageRetrofit = true;

    @Config.Comment("Enable modern layered villager rendering (biome outfits, profession hats/robes, level badges, sleeping pose).")
    public static boolean enableLayeredRenderer = true;

    @Config.Comment("Preserve non-vanilla modded villager professions (keep their 1.12.2 trades and appearance).")
    public static boolean preserveModdedProfessions = true;

    @Config.Comment("Horizontal search radius in blocks when villagers look for unclaimed workstations or beds.")
    @Config.RangeInt(min = 12, max = 64)
    public static int poiSearchRadius = 32;

    @Config.Comment({
        "Extra workstation block mappings in the format 'modid:blockname=profession'.",
        "Valid professions: armorer, butcher, cartographer, cleric, farmer, fisherman, fletcher, leatherworker, librarian, mason, shepherd, toolsmith, weaponsmith.",
        "Example: futuremc:lectern=librarian"
    })
    public static String[] extraWorkstationMappings = new String[] {};

    @Config.Ignore
    public static final Map<ResourceLocation, VillagerProfessionType> EXTRA_WORKSTATIONS = new HashMap<>();

    public static void parseExtraWorkstations() {
        EXTRA_WORKSTATIONS.clear();
        if (extraWorkstationMappings == null) return;
        for (String entry : extraWorkstationMappings) {
            if (entry == null || !entry.contains("=")) continue;
            String[] parts = entry.split("=", 2);
            String blockName = parts[0].trim();
            String profName = parts[1].trim().toUpperCase(Locale.ROOT);
            try {
                VillagerProfessionType prof = VillagerProfessionType.valueOf(profName);
                if (prof.isWorkProfession()) {
                    EXTRA_WORKSTATIONS.put(new ResourceLocation(blockName), prof);
                }
            } catch (IllegalArgumentException e) {
                ModernVillagersMod.LOGGER.warn("Invalid profession in extraWorkstationMappings: {}", entry);
            }
        }
    }

    public static VillagerProfessionType getExtraProfessionForBlock(Block block) {
        if (block == null || block.getRegistryName() == null) return null;
        return EXTRA_WORKSTATIONS.get(block.getRegistryName());
    }

    @Mod.EventBusSubscriber(modid = ModernVillagersMod.MODID)
    public static class EventHandler {
        @SubscribeEvent
        public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
            if (event.getModID().equals(ModernVillagersMod.MODID)) {
                ConfigManager.sync(ModernVillagersMod.MODID, Config.Type.INSTANCE);
                parseExtraWorkstations();
            }
        }
    }
}
