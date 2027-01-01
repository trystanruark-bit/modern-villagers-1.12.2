package com.modernvillagers.client.render;

import com.modernvillagers.ModernVillagersMod;
import com.modernvillagers.villager.*;
import net.minecraft.block.BlockBed;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderVillager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderModernVillager extends RenderVillager {

    private static final ResourceLocation BASE_SKIN = new ResourceLocation(ModernVillagersMod.MODID, "textures/entity/villager/villager_base.png");

    public RenderModernVillager(RenderManager renderManagerIn) {
        super(renderManagerIn);
        this.addLayer(new LayerVillagerOverlays(this));
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityVillager entity) {
        IModernVillager data = entity.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data == null || data.isModdedProfession()) {
            return super.getEntityTexture(entity);
        }
        return BASE_SKIN;
    }

    @Override
    protected void applyRotations(EntityVillager entityLiving, float ageInTicks, float rotationYaw, float partialTicks) {
        IModernVillager data = entityLiving.getCapability(ModernVillagerProvider.CAPABILITY, null);
        if (data != null && !data.isModdedProfession() && data.isSleeping()) {
            float bedAngle = 0.0F;
            BlockPos bedPos = data.getBedPos();
            if (bedPos != null && entityLiving.world != null) {
                IBlockState state = entityLiving.world.getBlockState(bedPos);
                if (state.getBlock() instanceof BlockBed) {
                    EnumFacing facing = state.getValue(BlockBed.FACING);
                    bedAngle = facing.getHorizontalAngle();
                }
            }
            GlStateManager.rotate(180.0F - bedAngle, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.translate(0.0F, -0.75F, -0.15F);
            return;
        }
        super.applyRotations(entityLiving, ageInTicks, rotationYaw, partialTicks);
    }

    private static class LayerVillagerOverlays implements LayerRenderer<EntityVillager> {

        private final RenderModernVillager renderer;
        private final ModelModernVillagerOverlay biomeModel = new ModelModernVillagerOverlay(0.22F);
        private final ModelModernVillagerOverlay profModel = new ModelModernVillagerOverlay(0.38F);
        private final ModelModernVillagerOverlay levelModel = new ModelModernVillagerOverlay(0.45F);

        public LayerVillagerOverlays(RenderModernVillager renderer) {
            this.renderer = renderer;
        }

        @Override
        public void doRenderLayer(EntityVillager entity, float limbSwing, float limbSwingAmount, float partialTicks,
                                  float ageInTicks, float netHeadYaw, float headPitch, float scale) {
            if (entity.isInvisible()) return;
            IModernVillager data = entity.getCapability(ModernVillagerProvider.CAPABILITY, null);
            if (data == null || data.isModdedProfession()) return;

            boolean hasFullProfHat = !entity.isChild() && hasFullProfessionHat(data.getProfession());

            // 1. Biome outfit layer (inflated +0.22F -> zero Z-fighting)
            VillagerBiomeType biome = data.getBiomeType();
            ResourceLocation biomeTex = new ResourceLocation(ModernVillagersMod.MODID, "textures/entity/villager/type/" + biome.getId() + ".png");
            biomeModel.setHatVisible(!hasFullProfHat);
            renderOverlay(biomeModel, biomeTex, entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);

            // 2. Profession overlay layer (+0.38F with vanilla 1.14+ hat & hat_rim UVs)
            if (!entity.isChild() && data.getProfession() != VillagerProfessionType.NONE) {
                VillagerProfessionType prof = data.getProfession();
                profModel.setHatVisible(true);
                ResourceLocation profTex = new ResourceLocation(ModernVillagersMod.MODID, "textures/entity/villager/profession/" + prof.getId() + ".png");
                renderOverlay(profModel, profTex, entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);

                // 3. Level belt badge layer (+0.45F)
                if (prof.isWorkProfession()) {
                    VillagerLevel level = data.getLevel();
                    levelModel.setHatVisible(false);
                    ResourceLocation lvlTex = new ResourceLocation(ModernVillagersMod.MODID, "textures/entity/villager/level/" + level.getBadgeId() + ".png");
                    renderOverlay(levelModel, lvlTex, entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
                }
            }
        }

        private static boolean hasFullProfessionHat(VillagerProfessionType prof) {
            return prof == VillagerProfessionType.BUTCHER
                || prof == VillagerProfessionType.FARMER
                || prof == VillagerProfessionType.FISHERMAN
                || prof == VillagerProfessionType.FLETCHER
                || prof == VillagerProfessionType.LIBRARIAN
                || prof == VillagerProfessionType.SHEPHERD;
        }

        private void renderOverlay(ModelModernVillagerOverlay model, ResourceLocation texture,
                                   EntityVillager entity, float limbSwing, float limbSwingAmount,
                                   float ageInTicks, float netHeadYaw, float headPitch, float scale) {
            model.setModelAttributes(this.renderer.getMainModel());
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
            this.renderer.bindTexture(texture);
            model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
            GlStateManager.disableBlend();
        }

        @Override
        public boolean shouldCombineTextures() {
            return true;
        }
    }
}
