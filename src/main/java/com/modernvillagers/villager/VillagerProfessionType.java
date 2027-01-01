package com.modernvillagers.villager;

import com.modernvillagers.ModConfig;
import com.modernvillagers.init.ModBlocks;
import com.modernvillagers.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundEvent;

import javax.annotation.Nullable;

public enum VillagerProfessionType {
    NONE("none", "Villager", false, SoundEvents.ENTITY_VILLAGER_AMBIENT),
    NITWIT("nitwit", "Nitwit", false, SoundEvents.ENTITY_VILLAGER_NO),
    ARMORER("armorer", "Armorer", true, ModSounds.ENTITY_VILLAGER_WORK_ARMORER),
    BUTCHER("butcher", "Butcher", true, ModSounds.ENTITY_VILLAGER_WORK_BUTCHER),
    CARTOGRAPHER("cartographer", "Cartographer", true, ModSounds.ENTITY_VILLAGER_WORK_CARTOGRAPHER),
    CLERIC("cleric", "Cleric", true, SoundEvents.BLOCK_BREWING_STAND_BREW),
    FARMER("farmer", "Farmer", true, ModSounds.ENTITY_VILLAGER_WORK_FARMER),
    FISHERMAN("fisherman", "Fisherman", true, ModSounds.ENTITY_VILLAGER_WORK_FISHERMAN),
    FLETCHER("fletcher", "Fletcher", true, ModSounds.ENTITY_VILLAGER_WORK_FLETCHER),
    LEATHERWORKER("leatherworker", "Leatherworker", true, SoundEvents.ITEM_BUCKET_FILL),
    LIBRARIAN("librarian", "Librarian", true, ModSounds.ENTITY_VILLAGER_WORK_LIBRARIAN),
    MASON("mason", "Mason", true, ModSounds.ENTITY_VILLAGER_WORK_MASON),
    SHEPHERD("shepherd", "Shepherd", true, ModSounds.ENTITY_VILLAGER_WORK_SHEPHERD),
    TOOLSMITH("toolsmith", "Toolsmith", true, ModSounds.ENTITY_VILLAGER_WORK_TOOLSMITH),
    WEAPONSMITH("weaponsmith", "Weaponsmith", true, ModSounds.ENTITY_VILLAGER_WORK_WEAPONSMITH);

    private final String id;
    private final String displayName;
    private final boolean workProfession;
    private final SoundEvent workSound;

    VillagerProfessionType(String id, String displayName, boolean workProfession, SoundEvent workSound) {
        this.id = id;
        this.displayName = displayName;
        this.workProfession = workProfession;
        this.workSound = workSound;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isWorkProfession() {
        return workProfession;
    }

    public SoundEvent getWorkSound() {
        return workSound;
    }

    @Nullable
    public Block getPrimaryWorkstation() {
        switch (this) {
            case ARMORER: return ModBlocks.BLAST_FURNACE;
            case BUTCHER: return ModBlocks.SMOKER;
            case CARTOGRAPHER: return ModBlocks.CARTOGRAPHY_TABLE;
            case CLERIC: return Blocks.BREWING_STAND;
            case FARMER: return ModBlocks.COMPOSTER;
            case FISHERMAN: return ModBlocks.BARREL;
            case FLETCHER: return ModBlocks.FLETCHING_TABLE;
            case LEATHERWORKER: return Blocks.CAULDRON;
            case LIBRARIAN: return ModBlocks.LECTERN;
            case MASON: return ModBlocks.STONECUTTER;
            case SHEPHERD: return ModBlocks.LOOM;
            case TOOLSMITH: return ModBlocks.SMITHING_TABLE;
            case WEAPONSMITH: return ModBlocks.GRINDSTONE;
            default: return null;
        }
    }

    @Nullable
    public static VillagerProfessionType fromWorkstation(Block block) {
        if (block == null) return null;
        if (block == ModBlocks.BLAST_FURNACE) return ARMORER;
        if (block == ModBlocks.SMOKER) return BUTCHER;
        if (block == ModBlocks.CARTOGRAPHY_TABLE) return CARTOGRAPHER;
        if (block == Blocks.BREWING_STAND) return CLERIC;
        if (block == ModBlocks.COMPOSTER) return FARMER;
        if (block == ModBlocks.BARREL) return FISHERMAN;
        if (block == ModBlocks.FLETCHING_TABLE) return FLETCHER;
        if (block == Blocks.CAULDRON) return LEATHERWORKER;
        if (block == ModBlocks.LECTERN) return LIBRARIAN;
        if (block == ModBlocks.STONECUTTER) return MASON;
        if (block == ModBlocks.LOOM) return SHEPHERD;
        if (block == ModBlocks.SMITHING_TABLE) return TOOLSMITH;
        if (block == ModBlocks.GRINDSTONE) return WEAPONSMITH;
        return ModConfig.getExtraProfessionForBlock(block);
    }

    public static VillagerProfessionType byId(String id) {
        if (id == null) return NONE;
        for (VillagerProfessionType type : values()) {
            if (type.id.equalsIgnoreCase(id)) return type;
        }
        return NONE;
    }

    public static VillagerProfessionType byOrdinalSafe(int ord) {
        VillagerProfessionType[] vals = values();
        return (ord >= 0 && ord < vals.length) ? vals[ord] : NONE;
    }
}
