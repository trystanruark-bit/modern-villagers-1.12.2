package com.modernvillagers.client.gui;

import com.modernvillagers.inventory.ContainerModernTrading;
import com.modernvillagers.network.ModNetwork;
import com.modernvillagers.network.PacketRequestTrades;
import com.modernvillagers.network.PacketSelectTrade;
import com.modernvillagers.villager.ModernTradeOffer;
import com.modernvillagers.villager.VillagerLevel;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.List;

/**
 * Authentic 1.14+ Villager Trading GUI:
 * - Left scrollable trade sidebar (7 rows visible, click-to-autofill)
 * - Crossed-out original price + green discounted price (or red penalty)
 * - Red X indicator on out-of-stock trades
 * - Top XP bar and Profession - Level header
 */
public class GuiModernTrading extends GuiContainer {

    private static final int VISIBLE_ROWS = 7;
    private static final int ROW_HEIGHT = 20;
    private static final int SIDEBAR_X = 5;
    private static final int SIDEBAR_Y = 18;
    private static final int SIDEBAR_W = 88;

    private final ContainerModernTrading container;
    private final InventoryPlayer playerInv;
    private int scrollOffset = 0;

    public GuiModernTrading(InventoryPlayer playerInv, EntityVillager villager, EntityPlayer player) {
        super(new ContainerModernTrading(playerInv, villager, player));
        this.container = (ContainerModernTrading) this.inventorySlots;
        this.playerInv = playerInv;
        this.xSize = 276;
        this.ySize = 166;
    }

    @Override
    public void initGui() {
        super.initGui();
        ModNetwork.INSTANCE.sendToServer(new PacketRequestTrades());
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
        renderSidebarTooltips(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        VillagerLevel lvl = container.getVillagerLevel();
        String title = container.getProfession().getDisplayName() + " - " + lvl.getDisplayName();
        int titleX = 108 + (162 - this.fontRenderer.getStringWidth(title)) / 2;
        this.fontRenderer.drawString(title, titleX, 6, 4210752);

        this.fontRenderer.drawString("Trades", 8, 6, 4210752);
        this.fontRenderer.drawString(playerInv.getDisplayName().getUnformattedText(), 108, 72, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;

        // Main panel
        GuiWorkstationHelper.drawPanel(x, y, this.xSize, this.ySize);

        // Trade sidebar background well
        drawRect(x + SIDEBAR_X - 1, y + SIDEBAR_Y - 1, x + SIDEBAR_X + SIDEBAR_W + 7, y + SIDEBAR_Y + VISIBLE_ROWS * ROW_HEIGHT + 1, 0xFF373737);
        drawRect(x + SIDEBAR_X, y + SIDEBAR_Y, x + SIDEBAR_X + SIDEBAR_W + 6, y + SIDEBAR_Y + VISIBLE_ROWS * ROW_HEIGHT, 0xFF555555);

        // XP Progress Bar (top right)
        drawXpBar(x + 136, y + 18, 102, 5);

        // Trade payment & output slots
        GuiWorkstationHelper.drawSlot(x + 135, y + 36);
        GuiWorkstationHelper.drawSlot(x + 161, y + 36);
        GuiWorkstationHelper.drawArrow(x + 188, y + 38);
        GuiWorkstationHelper.drawSlot(x + 219, y + 36);

        // Player inventory slots (offset right by +100)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                GuiWorkstationHelper.drawSlot(x + 107 + col * 18, y + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            GuiWorkstationHelper.drawSlot(x + 107 + col * 18, y + 141);
        }

        // Render trade rows
        List<ModernTradeOffer> offers = container.getOffers();
        int rep = container.getPlayerReputation();
        int maxScroll = Math.max(0, offers.size() - VISIBLE_ROWS);
        scrollOffset = MathHelper.clamp(scrollOffset, 0, maxScroll);

        for (int i = 0; i < VISIBLE_ROWS; i++) {
            int idx = i + scrollOffset;
            if (idx >= offers.size()) break;
            ModernTradeOffer offer = offers.get(idx);
            int rx = x + SIDEBAR_X;
            int ry = y + SIDEBAR_Y + i * ROW_HEIGHT;

            boolean selected = idx == container.getSelectedTradeIndex();
            boolean hovered = mouseX >= rx && mouseX < rx + SIDEBAR_W && mouseY >= ry && mouseY < ry + ROW_HEIGHT;
            int bg = selected ? 0xFF5D7A48 : (hovered ? 0xFFA0A0A0 : 0xFF8B8B8B);
            drawRect(rx, ry, rx + SIDEBAR_W, ry + ROW_HEIGHT - 1, bg);
            drawRect(rx, ry + ROW_HEIGHT - 1, rx + SIDEBAR_W, ry + ROW_HEIGHT, 0xFF373737);

            ItemStack base1 = offer.getBaseInput1();
            ItemStack adj1 = offer.getAdjustedInput1(rep);
            ItemStack in2 = offer.getInput2();
            ItemStack out = offer.getOutput();

            RenderHelper.enableGUIStandardItemLighting();
            // Input 1
            this.itemRender.renderItemAndEffectIntoGUI(adj1, rx + 3, ry + 2);
            if (adj1.getCount() != base1.getCount()) {
                // Show discounted/raised count in green/red
                String priceStr = String.valueOf(adj1.getCount());
                int color = adj1.getCount() < base1.getCount() ? 0x55FF55 : 0xFF5555;
                GlStateManager.disableLighting();
                GlStateManager.disableDepth();
                this.fontRenderer.drawStringWithShadow(priceStr, rx + 19 - this.fontRenderer.getStringWidth(priceStr), ry + 10, color);
                GlStateManager.enableDepth();
                GlStateManager.enableLighting();
            } else {
                this.itemRender.renderItemOverlayIntoGUI(this.fontRenderer, adj1, rx + 3, ry + 2, null);
            }

            // Input 2
            if (!in2.isEmpty()) {
                this.itemRender.renderItemAndEffectIntoGUI(in2, rx + 25, ry + 2);
                this.itemRender.renderItemOverlayIntoGUI(this.fontRenderer, in2, rx + 25, ry + 2, null);
            }

            // Output
            this.itemRender.renderItemAndEffectIntoGUI(out, rx + 67, ry + 2);
            this.itemRender.renderItemOverlayIntoGUI(this.fontRenderer, out, rx + 67, ry + 2, null);
            RenderHelper.disableStandardItemLighting();

            // Arrow or Red X if out of stock
            GlStateManager.disableLighting();
            if (offer.isOutOfStock()) {
                this.fontRenderer.drawStringWithShadow("X", rx + 51, ry + 6, 0xFF3333);
            } else {
                this.fontRenderer.drawString(">", rx + 52, ry + 6, 0x333333);
            }
        }

        // Scrollbar thumb
        int barX = x + SIDEBAR_X + SIDEBAR_W + 1;
        int barH = VISIBLE_ROWS * ROW_HEIGHT;
        drawRect(barX, y + SIDEBAR_Y, barX + 5, y + SIDEBAR_Y + barH, 0xFF2B2B2B);
        int thumbH = offers.size() <= VISIBLE_ROWS ? barH : Math.max(16, barH * VISIBLE_ROWS / offers.size());
        int thumbY = maxScroll == 0 ? 0 : (barH - thumbH) * scrollOffset / maxScroll;
        drawRect(barX, y + SIDEBAR_Y + thumbY, barX + 5, y + SIDEBAR_Y + thumbY + thumbH, 0xFFC6C6C6);
    }

    private void drawXpBar(int x, int y, int width, int height) {
        VillagerLevel lvl = container.getVillagerLevel();
        int xp = container.getVillagerXp();
        drawRect(x - 1, y - 1, x + width + 1, y + height + 1, 0xFF222222);
        drawRect(x, y, x + width, y + height, 0xFF555555);

        float progress;
        if (lvl == VillagerLevel.MASTER) {
            progress = 1.0F;
        } else {
            int span = Math.max(1, lvl.getNextLevelXp() - lvl.getMinXp());
            progress = MathHelper.clamp((float) (xp - lvl.getMinXp()) / (float) span, 0.0F, 1.0F);
        }
        int filled = Math.round(width * progress);
        if (filled > 0) {
            drawRect(x, y, x + filled, y + height, 0xFF3FD052);
        }
    }

    private void renderSidebarTooltips(int mouseX, int mouseY) {
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        List<ModernTradeOffer> offers = container.getOffers();
        int rep = container.getPlayerReputation();

        for (int i = 0; i < VISIBLE_ROWS; i++) {
            int idx = i + scrollOffset;
            if (idx >= offers.size()) break;
            ModernTradeOffer offer = offers.get(idx);
            int rx = x + SIDEBAR_X;
            int ry = y + SIDEBAR_Y + i * ROW_HEIGHT;

            if (mouseY >= ry + 2 && mouseY < ry + 18) {
                if (mouseX >= rx + 3 && mouseX < rx + 19) {
                    this.renderToolTip(offer.getAdjustedInput1(rep), mouseX, mouseY);
                    return;
                }
                if (!offer.getInput2().isEmpty() && mouseX >= rx + 25 && mouseX < rx + 41) {
                    this.renderToolTip(offer.getInput2(), mouseX, mouseY);
                    return;
                }
                if (mouseX >= rx + 67 && mouseX < rx + 83) {
                    this.renderToolTip(offer.getOutput(), mouseX, mouseY);
                    return;
                }
            }
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        List<ModernTradeOffer> offers = container.getOffers();

        for (int i = 0; i < VISIBLE_ROWS; i++) {
            int idx = i + scrollOffset;
            if (idx >= offers.size()) break;
            int rx = x + SIDEBAR_X;
            int ry = y + SIDEBAR_Y + i * ROW_HEIGHT;
            if (mouseX >= rx && mouseX < rx + SIDEBAR_W && mouseY >= ry && mouseY < ry + ROW_HEIGHT) {
                container.selectAndAutofillTrade(idx);
                ModNetwork.INSTANCE.sendToServer(new PacketSelectTrade(idx));
                return;
            }
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_SPACE) {
            int sel = container.getSelectedTradeIndex();
            if (sel >= 0 && sel < container.getOffers().size()) {
                container.selectAndAutofillTrade(sel);
                ModNetwork.INSTANCE.sendToServer(new PacketSelectTrade(sel));
                return;
            }
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            int maxScroll = Math.max(0, container.getOffers().size() - VISIBLE_ROWS);
            scrollOffset = MathHelper.clamp(scrollOffset - (wheel > 0 ? 1 : -1), 0, maxScroll);
        }
    }
}
