package com.modernvillagers.proxy;

import com.modernvillagers.ModConfig;
import com.modernvillagers.block.TileEntityBell;
import com.modernvillagers.client.render.RenderModernVillager;
import com.modernvillagers.client.render.TileEntityBellRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        if (ModConfig.enableLayeredRenderer) {
            RenderingRegistry.registerEntityRenderingHandler(EntityVillager.class, RenderModernVillager::new);
        }
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBell.class, new TileEntityBellRenderer());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
    }

    @Override
    public void openLecternBook(EntityPlayer player, ItemStack book) {
        if (book.isEmpty()) return;

        ItemStack displayBook = book;
        if (book.getItem() == Items.WRITABLE_BOOK) {
            // Convert unsigned Book & Quill pages into JSON TextComponents so GuiScreenBook displays them cleanly
            displayBook = new ItemStack(Items.WRITTEN_BOOK);
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString("title", book.hasDisplayName() ? book.getDisplayName() : "Book");
            tag.setString("author", "");
            NBTTagList jsonPages = new NBTTagList();
            if (book.hasTagCompound() && book.getTagCompound().hasKey("pages", 9)) {
                NBTTagList rawPages = book.getTagCompound().getTagList("pages", 8);
                for (int i = 0; i < rawPages.tagCount(); i++) {
                    String text = rawPages.getStringTagAt(i);
                    jsonPages.appendTag(new NBTTagString(ITextComponent.Serializer.componentToJson(new TextComponentString(text))));
                }
            }
            if (jsonPages.tagCount() == 0) {
                jsonPages.appendTag(new NBTTagString(ITextComponent.Serializer.componentToJson(new TextComponentString(""))));
            }
            tag.setTag("pages", jsonPages);
            displayBook.setTagCompound(tag);
        }

        Minecraft.getMinecraft().displayGuiScreen(new GuiScreenBook(player, displayBook, false));
    }
}
