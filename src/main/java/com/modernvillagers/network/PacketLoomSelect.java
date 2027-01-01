package com.modernvillagers.network;

import com.modernvillagers.inventory.ContainerLoom;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketLoomSelect implements IMessage {

    private int index;

    public PacketLoomSelect() {}

    public PacketLoomSelect(int index) {
        this.index = index;
    }

    @Override
    public void fromBytes(ByteBuf buf) { this.index = buf.readInt(); }

    @Override
    public void toBytes(ByteBuf buf) { buf.writeInt(this.index); }

    public static class Handler implements IMessageHandler<PacketLoomSelect, IMessage> {
        @Override
        public IMessage onMessage(PacketLoomSelect msg, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                if (player.openContainer instanceof ContainerLoom) {
                    ((ContainerLoom) player.openContainer).selectPattern(msg.index);
                }
            });
            return null;
        }
    }
}
