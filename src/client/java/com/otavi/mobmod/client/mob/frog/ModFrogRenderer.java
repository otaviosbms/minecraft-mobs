package com.otavi.mobmod.client.mob.frog;

import com.mojang.blaze3d.vertex.PoseStack;
import com.otavi.mobmod.client.core.ModMobRenderer;
import net.minecraft.client.model.animal.frog.FrogModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.frog.Frog;

/**
 * Replaces the vanilla frog renderer, reusing all of it: the game's model (with eyelids added), animations and shadow.
 * From {@link ModMobRenderer} it gets the info bar and the sleep data; the skin variant textures are made from the
 * game's frog textures by {@link com.otavi.mobmod.client.core.VanillaVariantTextures}. There are no baby frogs: tadpoles
 * are another mob, so the adult model is passed for both.
 */
public class ModFrogRenderer extends ModMobRenderer<Frog, ModFrogRenderState, FrogModel> {
    /**
     * Same shadow as the vanilla frog, in the size of the frog.
     */
    private static final float SHADOW_RADIUS = 0.3F;

    public ModFrogRenderer(EntityRendererProvider.Context context) {
        super(
                context,
                new ModFrogModel(context.bakeLayer(FrogClient.LAYER)),
                new ModFrogModel(context.bakeLayer(FrogClient.LAYER)),
                SHADOW_RADIUS
        );
    }

    @Override
    public ModFrogRenderState createRenderState() {
        return new ModFrogRenderState();
    }

    @Override
    public void extractRenderState(Frog frog, ModFrogRenderState state, float partialTick) {
        super.extractRenderState(frog, state, partialTick);
        // What the vanilla renderer extracts
        state.isSwimming = frog.isInWater();
        state.jumpAnimationState.copyFrom(frog.jumpAnimationState);
        state.croakAnimationState.copyFrom(frog.croakAnimationState);
        state.tongueAnimationState.copyFrom(frog.tongueAnimationState);
        state.swimIdleAnimationState.copyFrom(frog.swimIdleAnimationState);
        state.texture = frog.getVariant().value().assetInfo().texturePath();
    }

    /**
     * The skin variant of the color of its biome. A frog variant from a data pack has no generated variants, so it
     * keeps its own texture.
     */
    @Override
    public Identifier getTextureLocation(ModFrogRenderState state) {
        var spec = FrogClient.skin(state.texture);
        return spec != null ? spec.texture(state.traits.skinVariant) : state.texture;
    }

    /**
     * The frog already sits low and sleeps as it is: the model only closes its eyes and lowers its head.
     */
    @Override
    protected void applySleepPose(ModFrogRenderState state, PoseStack poseStack, float amount) {
    }
}
