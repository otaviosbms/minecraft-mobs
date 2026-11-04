package com.otavi.mobmod.client.mob.fox;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.otavi.mobmod.client.core.ModMobRenderer;
import net.minecraft.client.model.animal.fox.AdultFoxModel;
import net.minecraft.client.model.animal.fox.BabyFoxModel;
import net.minecraft.client.model.animal.fox.FoxModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.FoxHeldItemLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.fox.Fox;

/**
 * Replaces the vanilla fox renderer, reusing all of it: the game's models and layers, the item in its mouth, its poses
 * and shadow. From {@link ModMobRenderer} it gets the info bar and the sleep data; the skin variant textures are made
 * from the game's fox textures by {@link com.otavi.mobmod.client.core.VanillaVariantTextures}.
 */
public class ModFoxRenderer extends ModMobRenderer<Fox, ModFoxRenderState, FoxModel> {
    /**
     * Same shadow as the vanilla fox.
     */
    private static final float SHADOW_RADIUS = 0.4F;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public ModFoxRenderer(EntityRendererProvider.Context context) {
        super(
                context,
                new AdultFoxModel(context.bakeLayer(ModelLayers.FOX)),
                new BabyFoxModel(context.bakeLayer(ModelLayers.FOX_BABY)),
                SHADOW_RADIUS
        );
        // The layer is declared for the vanilla state, which the state of this renderer extends
        this.addLayer((RenderLayer) new FoxHeldItemLayer((RenderLayerParent) this));
    }

    @Override
    public ModFoxRenderState createRenderState() {
        return new ModFoxRenderState();
    }

    @Override
    public void extractRenderState(Fox fox, ModFoxRenderState state, float partialTick) {
        super.extractRenderState(fox, state, partialTick);
        // What the vanilla renderer extracts
        HoldingEntityRenderState.extractHoldingEntityRenderState(fox, state, this.itemModelResolver);
        state.headRollAngle = fox.getHeadRollAngle(partialTick);
        state.isCrouching = fox.isCrouching();
        state.crouchAmount = fox.getCrouchAmount(partialTick);
        state.isSleeping = fox.isSleeping();
        state.isSitting = fox.isSitting();
        state.isFaceplanted = fox.isFaceplanted();
        state.isPouncing = fox.isPouncing();
        state.variant = fox.getVariant();
    }

    /**
     * Pouncing and landing head first, the whole fox tilts with its pitch, as in the vanilla renderer.
     */
    @Override
    protected void setupRotations(ModFoxRenderState state, PoseStack poseStack, float bodyRot, float scale) {
        super.setupRotations(state, poseStack, bodyRot, scale);
        if (state.isPouncing || state.isFaceplanted) {
            poseStack.rotateDegrees(Axis.XP, -state.xRot);
        }
    }

    @Override
    public Identifier getTextureLocation(ModFoxRenderState state) {
        return FoxClient.skin(state.variant, state.isSleeping, state.isBaby).texture(state.traits.skinVariant);
    }

    /**
     * The fox sleeps curled up, the vanilla pose of the model: nothing to turn here.
     */
    @Override
    protected void applySleepPose(ModFoxRenderState state, PoseStack poseStack, float amount) {
    }
}
