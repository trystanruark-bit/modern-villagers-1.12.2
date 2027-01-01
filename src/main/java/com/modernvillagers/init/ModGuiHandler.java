package com.modernvillagers.init;

import com.modernvillagers.block.TileEntityBarrel;
import com.modernvillagers.block.TileEntityFastFurnace;
import com.modernvillagers.client.gui.*;
import com.modernvillagers.inventory.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

import javax.annotation.Nullable;

public class ModGuiHandler implements IGuiHandler {

    public static final int GUI_TRADING = 0;
    public static final int GUI_BARREL = 1;
    public static final int GUI_FAST_FURNACE = 2;
    public static final int GUI_GRINDSTONE = 3;
    public static final int GUI_STONECUTTER = 4;
    public static final int GUI_CARTOGRAPHY = 5;
    public static final int GUI_LOOM = 6;
    public static final int GUI_SMITHING = 7;

    @Nullable
    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        switch (id) {
            case GUI_TRADING: {
                Entity entity = world.getEntityByID(x);
                if (entity instanceof EntityVillager) {
                    return new ContainerModernTrading(player.inventory, (EntityVillager) entity, player);
                }
                return null;
            }
            case GUI_BARREL: {
                TileEntity te = world.getTileEntity(pos);
                if (te instanceof TileEntityBarrel) {
                    return new ContainerBarrel(player.inventory, (TileEntityBarrel) te);
                }
                return null;
            }
            case GUI_FAST_FURNACE: {
                TileEntity te = world.getTileEntity(pos);
                if (te instanceof TileEntityFastFurnace) {
                    return new ContainerFastFurnace(player.inventory, (TileEntityFastFurnace) te);
                }
                return null;
            }
            case GUI_GRINDSTONE:
                return new ContainerGrindstone(player.inventory, world, pos);
            case GUI_STONECUTTER:
                return new ContainerStonecutter(player.inventory, world, pos);
            case GUI_CARTOGRAPHY:
                return new ContainerCartographyTable(player.inventory, world, pos);
            case GUI_LOOM:
                return new ContainerLoom(player.inventory, world, pos);
            case GUI_SMITHING:
                return new ContainerSmithingTable(player.inventory, world, pos);
            default:
                return null;
        }
    }

    @Nullable
    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        switch (id) {
            case GUI_TRADING: {
                Entity entity = world.getEntityByID(x);
                if (entity instanceof EntityVillager) {
                    return new GuiModernTrading(player.inventory, (EntityVillager) entity, player);
                }
                return null;
            }
            case GUI_BARREL: {
                TileEntity te = world.getTileEntity(pos);
                if (te instanceof TileEntityBarrel) {
                    return new GuiBarrel(player.inventory, (TileEntityBarrel) te);
                }
                return null;
            }
            case GUI_FAST_FURNACE: {
                TileEntity te = world.getTileEntity(pos);
                if (te instanceof TileEntityFastFurnace) {
                    return new GuiFastFurnace(player.inventory, (TileEntityFastFurnace) te);
                }
                return null;
            }
            case GUI_GRINDSTONE:
                return new GuiGrindstone(player.inventory, world, pos);
            case GUI_STONECUTTER:
                return new GuiStonecutter(player.inventory, world, pos);
            case GUI_CARTOGRAPHY:
                return new GuiCartographyTable(player.inventory, world, pos);
            case GUI_LOOM:
                return new GuiLoom(player.inventory, world, pos);
            case GUI_SMITHING:
                return new GuiSmithingTable(player.inventory, world, pos);
            default:
                return null;
        }
    }
}
