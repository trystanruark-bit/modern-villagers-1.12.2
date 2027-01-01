package com.modernvillagers.network;

import com.modernvillagers.inventory.ContainerModernTrading;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketSelectTrade implements IMessage {

    private int tradeIndex;

    public PacketSelectTrade() {}

    public PacketSelectTrade(int tradeIndex) {
        this.tradeIndex = tradeIndex;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.tradeIndex = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.tradeIndex);
    }

    public static class Handler implements IMessageHandler<PacketSelectTrade, IMessage> {
        @Override
        public IMessage onMessage(PacketSelectTrade msg, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                if (player.openContainer instanceof ContainerModernTrading) {
                    ((ContainerModernTrading) player.openContainer).selectAndAutofillTrade(msg.tradeIndex);
                }
            });
            return null;
        }
    }
}
