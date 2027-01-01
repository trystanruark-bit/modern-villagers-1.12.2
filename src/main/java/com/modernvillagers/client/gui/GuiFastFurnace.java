package com.modernvillagers.client.gui;

import com.modernvillagers.block.TileEntityFastFurnace;
import com.modernvillagers.inventory.ContainerFastFurnace;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

public class GuiFastFurnace extends GuiContainer {

    private static final ResourceLocation FURNACE_GUI_TEXTURES = new ResourceLocation("textures/gui/container/furnace.png");
    private final InventoryPlayer playerInv;
    private final TileEntityFastFurnace furnace;

    public GuiFastFurnace(InventoryPlayer playerInv, TileEntityFastFurnace furnace) {
        super(new ContainerFastFurnace(playerInv, furnace));
        this.playerInv = playerInv;
        this.furnace = furnace;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = furnace.getDisplayName().getUnformattedText();
        this.fontRenderer.drawString(title, this.xSize / 2 - this.fontRenderer.getStringWidth(title) / 2, 6, 4210752);
        this.fontRenderer.drawString(playerInv.getDisplayName().getUnformattedText(), 8, this.ySize - 96 + 2, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(FURNACE_GUI_TEXTURES);
        int i = (this.width - this.xSize) / 2;
        int j = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(i, j, 0, 0, this.xSize, this.ySize);

        if (furnace.getField(0) > 0) {
            int burn = furnace.getField(0);
            int total = Math.max(1, furnace.getField(1));
            int k = burn * 13 / total;
            this.drawTexturedModalRect(i + 56, j + 36 + 12 - k, 176, 12 - k, 14, k + 1);
        }

        int cook = furnace.getField(2);
        int totalCook = Math.max(1, furnace.getField(3));
        int l = cook * 24 / totalCook;
        this.drawTexturedModalRect(i + 79, j + 34, 176, 14, l + 1, 16);
    }
}
