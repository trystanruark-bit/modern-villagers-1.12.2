package com.modernvillagers.client.render;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelVillager;
import net.minecraft.entity.Entity;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Inflated outer clothing layer for modern 1.14+ layered villagers,
 * matching vanilla 1.14–1.20.1 VillagerModel UV layout including
 * head hat overlay (UV 32,0) and wide hat rim (UV 30,47).
 */
@SideOnly(Side.CLIENT)
public class ModelModernVillagerOverlay extends ModelVillager {

    public final ModelRenderer hat;
    public final ModelRenderer hatRim;
    private boolean hatVisible = true;

    public ModelModernVillagerOverlay(float inflation) {
        super(inflation, 0.0F, 64, 64);

        // Vanilla 1.14+ villager hat overlay box (UV 32, 0)
        this.hat = new ModelRenderer(this, 32, 0);
        this.hat.setTextureSize(64, 64);
        this.hat.addBox(-4.0F, -10.0F, -4.0F, 8, 10, 8, inflation + 0.5F);
        this.villagerHead.addChild(this.hat);

        // Vanilla 1.14+ villager wide hat brim (UV 30, 47), rotated flat horizontally
        this.hatRim = new ModelRenderer(this, 30, 47);
        this.hatRim.setTextureSize(64, 64);
        this.hatRim.addBox(-8.0F, -8.0F, -6.0F, 16, 16, 1, 0.0F);
        this.hatRim.rotateAngleX = -(float) (Math.PI / 2.0D);
        this.hat.addChild(this.hatRim);
    }

    public void setHatVisible(boolean visible) {
        this.hatVisible = visible;
        this.hat.showModel = visible;
        this.hatRim.showModel = visible;
    }

    @Override
    public void render(Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks,
                       float netHeadYaw, float headPitch, float scale) {
        this.hat.showModel = hatVisible;
        this.hatRim.showModel = hatVisible;
        super.render(entityIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
    }
}
