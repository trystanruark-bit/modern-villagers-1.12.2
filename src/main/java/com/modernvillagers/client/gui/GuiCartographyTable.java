package com.modernvillagers.client.gui;

import com.modernvillagers.inventory.ContainerCartographyTable;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class GuiCartographyTable extends GuiContainer {

    private final InventoryPlayer playerInv;

    public GuiCartographyTable(InventoryPlayer playerInv, World world, BlockPos pos) {
        super(new ContainerCartographyTable(playerInv, world, pos));
        this.playerInv = playerInv;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRenderer.drawString(I18n.format("container.modernvillagers.cartography_table"), 8, 4, 4210752);
        this.fontRenderer.drawString(playerInv.getDisplayName().getUnformattedText(), 8, this.ySize - 94, 4210752);
        this.fontRenderer.drawString("Map + Paper = Zoom", 42, 24, 0x555555);
        this.fontRenderer.drawString("Map + Empty = Clone", 42, 42, 0x555555);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        GuiWorkstationHelper.drawPanel(x, y, this.xSize, this.ySize);
        GuiWorkstationHelper.drawPlayerInventorySlots(x, y);
        GuiWorkstationHelper.drawSlot(x + 14, y + 14);
        GuiWorkstationHelper.drawSlot(x + 14, y + 51);
        GuiWorkstationHelper.drawSlot(x + 144, y + 38);
    }
}
