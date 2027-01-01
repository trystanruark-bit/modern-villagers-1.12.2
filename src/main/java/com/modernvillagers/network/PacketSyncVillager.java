package com.modernvillagers.network;

import com.modernvillagers.villager.IModernVillager;
import com.modernvillagers.villager.ModernVillagerProvider;
import com.modernvillagers.villager.VillagerBiomeType;
import com.modernvillagers.villager.VillagerProfessionType;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class PacketSyncVillager implements IMessage {

    private int entityId;
    private int professionOrd;
    private int biomeOrd;
    private int xp;
    private boolean sleeping;
    private boolean modded;
    private boolean hasBed;
    private BlockPos bedPos;

    public PacketSyncVillager() {}

    public PacketSyncVillager(EntityVillager villager, IModernVillager data) {
        this.entityId = villager.getEntityId();
        this.professionOrd = data.getProfession().ordinal();
        this.biomeOrd = data.getBiomeType().ordinal();
        this.xp = data.getXp();
        this.sleeping = data.isSleeping();
        this.modded = data.isModdedProfession();
        this.hasBed = data.getBedPos() != null;
        this.bedPos = data.getBedPos();
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        professionOrd = buf.readInt();
        biomeOrd = buf.readInt();
        xp = buf.readInt();
        sleeping = buf.readBoolean();
        modded = buf.readBoolean();
        hasBed = buf.readBoolean();
        if (hasBed) {
            bedPos = BlockPos.fromLong(buf.readLong());
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeInt(professionOrd);
        buf.writeInt(biomeOrd);
        buf.writeInt(xp);
        buf.writeBoolean(sleeping);
        buf.writeBoolean(modded);
        buf.writeBoolean(hasBed);
        if (hasBed && bedPos != null) {
            buf.writeLong(bedPos.toLong());
        }
    }

    public static class Handler implements IMessageHandler<PacketSyncVillager, IMessage> {
        @Override
        @SideOnly(Side.CLIENT)
        public IMessage onMessage(PacketSyncVillager msg, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                if (Minecraft.getMinecraft().world == null) return;
                Entity entity = Minecraft.getMinecraft().world.getEntityByID(msg.entityId);
                if (entity instanceof EntityVillager) {
                    IModernVillager data = entity.getCapability(ModernVillagerProvider.CAPABILITY, null);
                    if (data != null) {
                        data.setInitialized(true);
                        data.setProfession(VillagerProfessionType.byOrdinalSafe(msg.professionOrd));
                        data.setBiomeType(VillagerBiomeType.byOrdinalSafe(msg.biomeOrd));
                        data.setXp(msg.xp);
                        data.setSleeping(msg.sleeping);
                        data.setModdedProfession(msg.modded);
                        data.setBedPos(msg.hasBed ? msg.bedPos : null);
                    }
                }
            });
            return null;
        }
    }
}
