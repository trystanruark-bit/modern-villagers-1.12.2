package com.modernvillagers.client.gui;

import com.modernvillagers.inventory.ContainerStonecutter;
import com.modernvillagers.network.ModNetwork;
import com.modernvillagers.network.PacketStonecutterSelect;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.io.IOException;
import java.util.List;

public class GuiStonecutter extends GuiContainer {

    private final InventoryPlayer playerInv;
    private final ContainerStonecutter container;

    public GuiStonecutter(InventoryPlayer playerInv, World world, BlockPos pos) {
        super(new ContainerStonecutter(playerInv, world, pos));
        this.playerInv = playerInv;
        this.container = (ContainerStonecutter) this.inventorySlots;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRenderer.drawString(I18n.format("container.modernvillagers.stonecutter"), 8, 6, 4210752);
        this.fontRenderer.drawString(playerInv.getDisplayName().getUnformattedText(), 8, this.ySize - 94, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        GuiWorkstationHelper.drawPanel(x, y, this.xSize, this.ySize);
        GuiWorkstationHelper.drawPlayerInventorySlots(x, y);
        GuiWorkstationHelper.drawSlot(x + 19, y + 32);
        GuiWorkstationHelper.drawSlot(x + 142, y + 32);

        // Draw recipe grid (4x3) at x+52, y+15
        drawRect(x + 51, y + 14, x + 51 + 4 * 18 + 2, y + 14 + 3 * 18 + 2, 0xFF373737);
        List<ItemStack> recipes = container.getAvailableResults();
        RenderHelper.enableGUIStandardItemLighting();
        for (int i = 0; i < Math.min(12, recipes.size()); i++) {
            int col = i % 4;
            int row = i / 4;
            int rx = x + 52 + col * 18;
            int ry = y + 15 + row * 18;
            boolean selected = i == container.getSelectedIndex();
            boolean hovered = mouseX >= rx && mouseX < rx + 18 && mouseY >= ry && mouseY < ry + 18;
            int bg = selected ? 0xFF6B8E23 : (hovered ? 0xFFA0A0A0 : 0xFF8B8B8B);
            drawRect(rx, ry, rx + 17, ry + 17, bg);
            this.itemRender.renderItemAndEffectIntoGUI(recipes.get(i), rx + 1, ry + 1);
            this.itemRender.renderItemOverlayIntoGUI(this.fontRenderer, recipes.get(i), rx + 1, ry + 1, null);
        }
        RenderHelper.disableStandardItemLighting();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        List<ItemStack> recipes = container.getAvailableResults();
        for (int i = 0; i < Math.min(12, recipes.size()); i++) {
            int col = i % 4;
            int row = i / 4;
            int rx = x + 52 + col * 18;
            int ry = y + 15 + row * 18;
            if (mouseX >= rx && mouseX < rx + 18 && mouseY >= ry && mouseY < ry + 18) {
                container.selectRecipe(i);
                ModNetwork.INSTANCE.sendToServer(new PacketStonecutterSelect(i));
                return;
            }
        }
    }
}
