package com.modernvillagers.client.gui;

import com.modernvillagers.inventory.ContainerGrindstone;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class GuiGrindstone extends GuiContainer {

    private final InventoryPlayer playerInv;

    public GuiGrindstone(InventoryPlayer playerInv, World world, BlockPos pos) {
        super(new ContainerGrindstone(playerInv, world, pos));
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
        this.fontRenderer.drawString(I18n.format("container.modernvillagers.grindstone"), 8, 6, 4210752);
        this.fontRenderer.drawString(playerInv.getDisplayName().getUnformattedText(), 8, this.ySize - 94, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        GuiWorkstationHelper.drawPanel(x, y, this.xSize, this.ySize);
        GuiWorkstationHelper.drawPlayerInventorySlots(x, y);
        GuiWorkstationHelper.drawSlot(x + 48, y + 18);
        GuiWorkstationHelper.drawSlot(x + 48, y + 39);
        GuiWorkstationHelper.drawArrow(x + 86, y + 35);
        GuiWorkstationHelper.drawSlot(x + 128, y + 33);
    }
}
