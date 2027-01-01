package com.modernvillagers.client.gui;

import net.minecraft.client.gui.Gui;

public class GuiWorkstationHelper {

    public static void drawPanel(int x, int y, int width, int height) {
        // Outer border
        Gui.drawRect(x, y, x + width, y + height, 0xFF000000);
        // Top/left highlight
        Gui.drawRect(x + 1, y + 1, x + width - 1, y + height - 1, 0xFFFFFFFF);
        // Bottom/right shadow
        Gui.drawRect(x + 3, y + 3, x + width - 1, y + height - 1, 0xFF555555);
        // Main panel face
        Gui.drawRect(x + 3, y + 3, x + width - 3, y + height - 3, 0xFFC6C6C6);
    }

    public static void drawSlot(int x, int y) {
        Gui.drawRect(x, y, x + 18, y + 18, 0xFF373737);
        Gui.drawRect(x + 1, y + 1, x + 18, y + 18, 0xFFFFFFFF);
        Gui.drawRect(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
    }

    public static void drawPlayerInventorySlots(int guiLeft, int guiTop) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlot(guiLeft + 7 + col * 18, guiTop + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlot(guiLeft + 7 + col * 18, guiTop + 141);
        }
    }

    public static void drawArrow(int x, int y) {
        Gui.drawRect(x, y + 5, x + 16, y + 11, 0xFF8B8B8B);
        Gui.drawRect(x + 14, y + 2, x + 18, y + 14, 0xFF8B8B8B);
        Gui.drawRect(x + 18, y + 4, x + 21, y + 12, 0xFF8B8B8B);
        Gui.drawRect(x + 21, y + 6, x + 23, y + 10, 0xFF8B8B8B);
    }
}
