package com.modernvillagers.villager;

public enum VillagerLevel {
    NOVICE(1, "Novice", "stone", 0),
    APPRENTICE(2, "Apprentice", "iron", 10),
    JOURNEYMAN(3, "Journeyman", "gold", 70),
    EXPERT(4, "Expert", "emerald", 150),
    MASTER(5, "Master", "diamond", 250);

    private final int level;
    private final String displayName;
    private final String badgeId;
    private final int minXp;

    VillagerLevel(int level, String displayName, String badgeId, int minXp) {
        this.level = level;
        this.displayName = displayName;
        this.badgeId = badgeId;
        this.minXp = minXp;
    }

    public int getLevel() {
        return level;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeId() {
        return badgeId;
    }

    public int getMinXp() {
        return minXp;
    }

    public int getNextLevelXp() {
        if (this == MASTER) return minXp;
        return values()[this.ordinal() + 1].minXp;
    }

    public static VillagerLevel fromLevel(int lvl) {
        for (VillagerLevel vl : values()) {
            if (vl.level == lvl) return vl;
        }
        return lvl >= 5 ? MASTER : NOVICE;
    }

    public static VillagerLevel fromXp(int xp) {
        VillagerLevel result = NOVICE;
        for (VillagerLevel vl : values()) {
            if (xp >= vl.minXp) {
                result = vl;
            }
        }
        return result;
    }
}
