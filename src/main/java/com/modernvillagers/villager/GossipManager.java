package com.modernvillagers.villager;

import com.modernvillagers.ModConfig;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Implements 1.14-1.20.1 Villager Gossip & Reputation system:
 * - MAJOR_POSITIVE: Zombie villager curing (+20 per cure, stackable up to maxCureDiscountStacks * 20, weight 5)
 * - MINOR_POSITIVE: Trading (+2 per trade, max 25, weight 1)
 * - MINOR_NEGATIVE: Hitting a villager (+25 per hit, max 200, weight -1)
 * - MAJOR_NEGATIVE: Killing a nearby villager (+100, max 100, weight -5)
 */
public class GossipManager {

    public static class PlayerGossip {
        public int majorPositive;
        public int minorPositive;
        public int minorNegative;
        public int majorNegative;

        public int getReputation() {
            return majorPositive * 5 + minorPositive - minorNegative - majorNegative * 5;
        }

        public boolean isEmpty() {
            return majorPositive <= 0 && minorPositive <= 0 && minorNegative <= 0 && majorNegative <= 0;
        }
    }

    private final Map<UUID, PlayerGossip> gossips = new HashMap<>();

    private PlayerGossip getOrCreate(UUID playerUuid) {
        return gossips.computeIfAbsent(playerUuid, k -> new PlayerGossip());
    }

    public void addCureBonus(UUID playerUuid) {
        PlayerGossip g = getOrCreate(playerUuid);
        int maxMajor = Math.max(1, ModConfig.maxCureDiscountStacks) * 20;
        g.majorPositive = Math.min(maxMajor, g.majorPositive + 20);
        g.minorPositive = Math.min(200, g.minorPositive + 25);
    }

    public void addTradeBonus(UUID playerUuid) {
        PlayerGossip g = getOrCreate(playerUuid);
        g.minorPositive = Math.min(25, g.minorPositive + 2);
    }

    public void addMinorNegative(UUID playerUuid, int amount) {
        PlayerGossip g = getOrCreate(playerUuid);
        g.minorNegative = Math.min(200, g.minorNegative + amount);
    }

    public void addMajorNegative(UUID playerUuid, int amount) {
        PlayerGossip g = getOrCreate(playerUuid);
        g.majorNegative = Math.min(100, g.majorNegative + amount);
    }

    public int getReputation(UUID playerUuid) {
        PlayerGossip g = gossips.get(playerUuid);
        return g != null ? g.getReputation() : 0;
    }

    public void shareGossipWith(GossipManager other) {
        for (Map.Entry<UUID, PlayerGossip> entry : this.gossips.entrySet()) {
            PlayerGossip src = entry.getValue();
            PlayerGossip dst = other.getOrCreate(entry.getKey());
            if (src.minorPositive > 20) {
                dst.minorPositive = Math.max(dst.minorPositive, src.minorPositive - 20);
            }
            if (src.minorNegative > 20) {
                dst.minorNegative = Math.max(dst.minorNegative, src.minorNegative - 20);
            }
            if (src.majorNegative > 10) {
                dst.majorNegative = Math.max(dst.majorNegative, src.majorNegative - 10);
            }
        }
    }

    public void decay() {
        Iterator<Map.Entry<UUID, PlayerGossip>> it = gossips.entrySet().iterator();
        while (it.hasNext()) {
            PlayerGossip g = it.next().getValue();
            // Major positive (curing) does NOT decay in 1.14-1.20.1
            g.minorPositive = Math.max(0, g.minorPositive - 1);
            g.minorNegative = Math.max(0, g.minorNegative - 20);
            g.majorNegative = Math.max(0, g.majorNegative - 10);
            if (g.isEmpty()) {
                it.remove();
            }
        }
    }

    public NBTTagList serializeNBT() {
        NBTTagList list = new NBTTagList();
        for (Map.Entry<UUID, PlayerGossip> entry : gossips.entrySet()) {
            PlayerGossip g = entry.getValue();
            if (g.isEmpty()) continue;
            NBTTagCompound tag = new NBTTagCompound();
            tag.setUniqueId("UUID", entry.getKey());
            tag.setInteger("MajPos", g.majorPositive);
            tag.setInteger("MinPos", g.minorPositive);
            tag.setInteger("MinNeg", g.minorNegative);
            tag.setInteger("MajNeg", g.majorNegative);
            list.appendTag(tag);
        }
        return list;
    }

    public void deserializeNBT(NBTTagList list) {
        gossips.clear();
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            if (!tag.hasUniqueId("UUID")) continue;
            UUID uuid = tag.getUniqueId("UUID");
            PlayerGossip g = new PlayerGossip();
            g.majorPositive = tag.getInteger("MajPos");
            g.minorPositive = tag.getInteger("MinPos");
            g.minorNegative = tag.getInteger("MinNeg");
            g.majorNegative = tag.getInteger("MajNeg");
            if (!g.isEmpty()) {
                gossips.put(uuid, g);
            }
        }
    }
}
