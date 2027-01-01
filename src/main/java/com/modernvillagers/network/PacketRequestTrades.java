package com.modernvillagers.network;

import com.modernvillagers.inventory.ContainerModernTrading;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketRequestTrades implements IMessage {

    public PacketRequestTrades() {}

    @Override
    public void fromBytes(ByteBuf buf) {}

    @Override
    public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<PacketRequestTrades, IMessage> {
        @Override
        public IMessage onMessage(PacketRequestTrades msg, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                if (player.openContainer instanceof ContainerModernTrading) {
                    ((ContainerModernTrading) player.openContainer).syncTradesToPlayer(player);
                }
            });
            return null;
        }
    }
}
