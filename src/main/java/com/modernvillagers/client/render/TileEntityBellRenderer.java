package com.modernvillagers.client.render;

import com.modernvillagers.ModernVillagersMod;
import com.modernvillagers.block.BlockBell;
import com.modernvillagers.block.TileEntityBell;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/**
 * Renders the 3D golden Bell body swinging smoothly from its wooden crossbar
 * using the exact 1.14+ damped sine-wave swing formula whenever rung or hit.
 */
@SideOnly(Side.CLIENT)
public class TileEntityBellRenderer extends TileEntitySpecialRenderer<TileEntityBell> {

    private static final ResourceLocation TEX_SIDE = new ResourceLocation(ModernVillagersMod.MODID, "textures/blocks/bell_side.png");
    private static final ResourceLocation TEX_TOP = new ResourceLocation(ModernVillagersMod.MODID, "textures/blocks/bell_top.png");
    private static final ResourceLocation TEX_BOTTOM = new ResourceLocation(ModernVillagersMod.MODID, "textures/blocks/bell_bottom.png");

    @Override
    public void render(TileEntityBell te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 13.0 / 16.0, z + 0.5);

        EnumFacing blockFacing = EnumFacing.NORTH;
        if (te.getWorld() != null) {
            IBlockState state = te.getWorld().getBlockState(te.getPos());
            if (state.getBlock() instanceof BlockBell) {
                blockFacing = state.getValue(BlockBell.FACING);
            }
        }

        // Align with the block's horizontal facing so the bell swings perpendicular to the wooden crossbar
        float yRot = 0.0F;
        switch (blockFacing) {
            case SOUTH: yRot = 180.0F; break;
            case WEST:  yRot = 90.0F;  break;
            case EAST:  yRot = 270.0F; break;
            default:    yRot = 0.0F;   break;
        }
        GlStateManager.rotate(yRot, 0.0F, 1.0F, 0.0F);

        if (te.isRinging()) {
            float t = (float) te.getRingTicks() + partialTicks;
            // Exact 1.14+ damped harmonic swing formula (converted to degrees)
            float swingRad = MathHelper.sin(t / (float) Math.PI) / (4.0F + t / 3.0F);
            float swingDeg = swingRad * (180.0F / (float) Math.PI) * 1.4F;
            GlStateManager.rotate(swingDeg, 1.0F, 0.0F, 0.0F);
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        // Upper bell body: [-3/16..3/16, -8/16..0, -3/16..3/16]
        drawTexturedBox(-3.0 / 16.0, -8.0 / 16.0, -3.0 / 16.0, 3.0 / 16.0, 0.0, 3.0 / 16.0, 1.0 / 16.0, 0.0, 7.0 / 16.0, 7.0 / 16.0);
        // Flared bottom lip: [-4/16..4/16, -10/16..-8/16, -4/16..4/16]
        drawTexturedBox(-4.0 / 16.0, -10.0 / 16.0, -4.0 / 16.0, 4.0 / 16.0, -8.0 / 16.0, 4.0 / 16.0, 0.0, 7.0 / 16.0, 8.0 / 16.0, 9.0 / 16.0);

        GlStateManager.popMatrix();
    }

    private void drawTexturedBox(double x1, double y1, double z1, double x2, double y2, double z2,
                                 double u1, double v1, double u2, double v2) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();

        // 4 Sides
        bindTexture(TEX_SIDE);
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_NORMAL);
        // North (-Z)
        buf.pos(x2, y1, z1).tex(u1, v2).normal(0, 0, -1).endVertex();
        buf.pos(x1, y1, z1).tex(u2, v2).normal(0, 0, -1).endVertex();
        buf.pos(x1, y2, z1).tex(u2, v1).normal(0, 0, -1).endVertex();
        buf.pos(x2, y2, z1).tex(u1, v1).normal(0, 0, -1).endVertex();
        // South (+Z)
        buf.pos(x1, y1, z2).tex(u1, v2).normal(0, 0, 1).endVertex();
        buf.pos(x2, y1, z2).tex(u2, v2).normal(0, 0, 1).endVertex();
        buf.pos(x2, y2, z2).tex(u2, v1).normal(0, 0, 1).endVertex();
        buf.pos(x1, y2, z2).tex(u1, v1).normal(0, 0, 1).endVertex();
        // West (-X)
        buf.pos(x1, y1, z1).tex(u1, v2).normal(-1, 0, 0).endVertex();
        buf.pos(x1, y1, z2).tex(u2, v2).normal(-1, 0, 0).endVertex();
        buf.pos(x1, y2, z2).tex(u2, v1).normal(-1, 0, 0).endVertex();
        buf.pos(x1, y2, z1).tex(u1, v1).normal(-1, 0, 0).endVertex();
        // East (+X)
        buf.pos(x2, y1, z2).tex(u1, v2).normal(1, 0, 0).endVertex();
        buf.pos(x2, y1, z1).tex(u2, v2).normal(1, 0, 0).endVertex();
        buf.pos(x2, y2, z1).tex(u2, v1).normal(1, 0, 0).endVertex();
        buf.pos(x2, y2, z2).tex(u1, v1).normal(1, 0, 0).endVertex();
        tess.draw();

        // Top
        bindTexture(TEX_TOP);
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_NORMAL);
        buf.pos(x1, y2, z2).tex(0, 0.5).normal(0, 1, 0).endVertex();
        buf.pos(x2, y2, z2).tex(0.5, 0.5).normal(0, 1, 0).endVertex();
        buf.pos(x2, y2, z1).tex(0.5, 0).normal(0, 1, 0).endVertex();
        buf.pos(x1, y2, z1).tex(0, 0).normal(0, 1, 0).endVertex();
        tess.draw();

        // Bottom
        bindTexture(TEX_BOTTOM);
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_NORMAL);
        buf.pos(x1, y1, z1).tex(0, 0).normal(0, -1, 0).endVertex();
        buf.pos(x2, y1, z1).tex(0.5, 0).normal(0, -1, 0).endVertex();
        buf.pos(x2, y1, z2).tex(0.5, 0.5).normal(0, -1, 0).endVertex();
        buf.pos(x1, y1, z2).tex(0, 0.5).normal(0, -1, 0).endVertex();
        tess.draw();
    }
}
