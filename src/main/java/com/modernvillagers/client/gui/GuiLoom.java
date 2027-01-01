package com.modernvillagers.client.gui;

import com.modernvillagers.inventory.ContainerLoom;
import com.modernvillagers.network.ModNetwork;
import com.modernvillagers.network.PacketLoomSelect;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.io.IOException;

public class GuiLoom extends GuiContainer {

    private final InventoryPlayer playerInv;
    private final ContainerLoom container;

    public GuiLoom(InventoryPlayer playerInv, World world, BlockPos pos) {
        super(new ContainerLoom(playerInv, world, pos));
        this.playerInv = playerInv;
        this.container = (ContainerLoom) this.inventorySlots;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRenderer.drawString(I18n.format("container.modernvillagers.loom"), 8, 6, 4210752);
        this.fontRenderer.drawString(playerInv.getDisplayName().getUnformattedText(), 8, this.ySize - 94, 4210752);
        String patName = ContainerLoom.SELECTABLE_PATTERNS[container.getSelectedPattern()].getHashname().toUpperCase();
        this.fontRenderer.drawString("Pat: " + patName, 122, 22, 0x404040);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        GuiWorkstationHelper.drawPanel(x, y, this.xSize, this.ySize);
        GuiWorkstationHelper.drawPlayerInventorySlots(x, y);
        GuiWorkstationHelper.drawSlot(x + 12, y + 25);
        GuiWorkstationHelper.drawSlot(x + 32, y + 25);
        GuiWorkstationHelper.drawSlot(x + 142, y + 56);

        // 5x4 pattern selector grid at x+58, y+16
        drawRect(x + 57, y + 15, x + 57 + 5 * 12 + 2, y + 15 + 4 * 14 + 2, 0xFF373737);
        for (int i = 0; i < ContainerLoom.SELECTABLE_PATTERNS.length; i++) {
            int col = i % 5;
            int row = i / 5;
            int px = x + 58 + col * 12;
            int py = y + 16 + row * 14;
            boolean sel = i == container.getSelectedPattern();
            boolean hov = mouseX >= px && mouseX < px + 11 && mouseY >= py && mouseY < py + 13;
            drawRect(px, py, px + 11, py + 13, sel ? 0xFF55AA55 : (hov ? 0xFFA0A0A0 : 0xFF7B7B7B));
            drawRect(px + 2, py + 2, px + 9, py + 11, 0xFFE8DFC8);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        for (int i = 0; i < ContainerLoom.SELECTABLE_PATTERNS.length; i++) {
            int col = i % 5;
            int row = i / 5;
            int px = x + 58 + col * 12;
            int py = y + 16 + row * 14;
            if (mouseX >= px && mouseX < px + 11 && mouseY >= py && mouseY < py + 13) {
                container.selectPattern(i);
                ModNetwork.INSTANCE.sendToServer(new PacketLoomSelect(i));
                return;
            }
        }
    }
}
