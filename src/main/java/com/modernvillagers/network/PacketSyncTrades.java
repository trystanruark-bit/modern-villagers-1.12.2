package com.modernvillagers.network;

import com.modernvillagers.inventory.ContainerModernTrading;
import com.modernvillagers.villager.ModernTradeOffer;
import com.modernvillagers.villager.VillagerProfessionType;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;

public class PacketSyncTrades implements IMessage {

    private int professionOrd;
    private int xp;
    private int playerReputation;
    private List<ModernTradeOffer> offers = new ArrayList<>();

    public PacketSyncTrades() {}

    public PacketSyncTrades(VillagerProfessionType prof, int xp, int playerReputation, List<ModernTradeOffer> offers) {
        this.professionOrd = prof.ordinal();
        this.xp = xp;
        this.playerReputation = playerReputation;
        this.offers = new ArrayList<>(offers);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        professionOrd = buf.readInt();
        xp = buf.readInt();
        playerReputation = buf.readInt();
        int count = buf.readInt();
        offers = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            offers.add(ModernTradeOffer.readFromBuf(buf));
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(professionOrd);
        buf.writeInt(xp);
        buf.writeInt(playerReputation);
        buf.writeInt(offers.size());
        for (ModernTradeOffer offer : offers) {
            offer.writeToBuf(buf);
        }
    }

    public static class Handler implements IMessageHandler<PacketSyncTrades, IMessage> {
        @Override
        @SideOnly(Side.CLIENT)
        public IMessage onMessage(PacketSyncTrades msg, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                EntityPlayer player = Minecraft.getMinecraft().player;
                if (player != null && player.openContainer instanceof ContainerModernTrading) {
                    ContainerModernTrading container = (ContainerModernTrading) player.openContainer;
                    container.applyClientSync(
                        VillagerProfessionType.byOrdinalSafe(msg.professionOrd),
                        msg.xp,
                        msg.playerReputation,
                        msg.offers
                    );
                }
            });
            return null;
        }
    }
}
