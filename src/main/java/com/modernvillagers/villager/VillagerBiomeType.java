package com.modernvillagers.villager;

import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;

public enum VillagerBiomeType {
    PLAINS("plains"),
    DESERT("desert"),
    JUNGLE("jungle"),
    SAVANNA("savanna"),
    SNOW("snow"),
    SWAMP("swamp"),
    TAIGA("taiga");

    private final String id;

    VillagerBiomeType(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public static VillagerBiomeType fromBiome(Biome biome) {
        if (biome == null) return PLAINS;
        if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.SANDY) || BiomeDictionary.hasType(biome, BiomeDictionary.Type.MESA)) {
            return DESERT;
        }
        if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.JUNGLE)) {
            return JUNGLE;
        }
        if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.SAVANNA)) {
            return SAVANNA;
        }
        if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.SNOWY)) {
            return SNOW;
        }
        if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.SWAMP)) {
            return SWAMP;
        }
        if (BiomeDictionary.hasType(biome, BiomeDictionary.Type.CONIFEROUS)) {
            return TAIGA;
        }
        return PLAINS;
    }

    public static VillagerBiomeType byId(String id) {
        if (id == null) return PLAINS;
        for (VillagerBiomeType b : values()) {
            if (b.id.equalsIgnoreCase(id)) return b;
        }
        return PLAINS;
    }

    public static VillagerBiomeType byOrdinalSafe(int ord) {
        VillagerBiomeType[] vals = values();
        return (ord >= 0 && ord < vals.length) ? vals[ord] : PLAINS;
    }
}
