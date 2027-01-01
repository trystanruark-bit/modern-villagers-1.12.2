package com.modernvillagers.client.gui;

import com.modernvillagers.inventory.ContainerSmithingTable;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class GuiSmithingTable extends GuiContainer {

    private final InventoryPlayer playerInv;

    public GuiSmithingTable(InventoryPlayer playerInv, World world, BlockPos pos) {
        super(new ContainerSmithingTable(playerInv, world, pos));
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
        this.fontRenderer.drawString(I18n.format("container.modernvillagers.smithing_table"), 8, 6, 4210752);
        this.fontRenderer.drawString(playerInv.getDisplayName().getUnformattedText(), 8, this.ySize - 94, 4210752);
        this.fontRenderer.drawString("Upgrade Iron -> Diamond", 26, 22, 0x555555);
        this.fontRenderer.drawString("or Repair Gear (No XP)", 26, 32, 0x555555);
        this.fontRenderer.drawString("+", 56, 51, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        GuiWorkstationHelper.drawPanel(x, y, this.xSize, this.ySize);
        GuiWorkstationHelper.drawPlayerInventorySlots(x, y);
        GuiWorkstationHelper.drawSlot(x + 26, y + 46);
        GuiWorkstationHelper.drawSlot(x + 75, y + 46);
        GuiWorkstationHelper.drawArrow(x + 101, y + 48);
        GuiWorkstationHelper.drawSlot(x + 133, y + 46);
    }
}
