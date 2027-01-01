package com.modernvillagers.network;

import com.modernvillagers.inventory.ContainerStonecutter;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketStonecutterSelect implements IMessage {

    private int index;

    public PacketStonecutterSelect() {}

    public PacketStonecutterSelect(int index) {
        this.index = index;
    }

    @Override
    public void fromBytes(ByteBuf buf) { this.index = buf.readInt(); }

    @Override
    public void toBytes(ByteBuf buf) { buf.writeInt(this.index); }

    public static class Handler implements IMessageHandler<PacketStonecutterSelect, IMessage> {
        @Override
        public IMessage onMessage(PacketStonecutterSelect msg, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                if (player.openContainer instanceof ContainerStonecutter) {
                    ((ContainerStonecutter) player.openContainer).selectRecipe(msg.index);
                }
            });
            return null;
        }
    }
}
