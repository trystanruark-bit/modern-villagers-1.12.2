package com.modernvillagers.network;

import com.modernvillagers.ModernVillagersMod;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class ModNetwork {

    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(ModernVillagersMod.MODID);

    public static void init() {
        int id = 0;
        INSTANCE.registerMessage(PacketSyncVillager.Handler.class, PacketSyncVillager.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(PacketSyncTrades.Handler.class, PacketSyncTrades.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(PacketSelectTrade.Handler.class, PacketSelectTrade.class, id++, Side.SERVER);
        INSTANCE.registerMessage(PacketStonecutterSelect.Handler.class, PacketStonecutterSelect.class, id++, Side.SERVER);
        INSTANCE.registerMessage(PacketLoomSelect.Handler.class, PacketLoomSelect.class, id++, Side.SERVER);
        INSTANCE.registerMessage(PacketRequestTrades.Handler.class, PacketRequestTrades.class, id++, Side.SERVER);
    }
}
