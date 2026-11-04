package com.otavi.mobmod.client.mob.sealion;

import com.mojang.blaze3d.vertex.PoseStack;
import com.otavi.mobmod.client.core.ModMobRenderer;
import com.otavi.mobmod.mob.sealion.SeaLion;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * Textures come from {@link ModMobRenderer}: sea_lion.png, sea_lion_albino.png and sea_lion_melanistic.png.
 */
public class SeaLionRenderer extends ModMobRenderer<SeaLion, SeaLionRenderState, SeaLionModel> {
    private static final float SHADOW_RADIUS = 0.6F;

    public SeaLionRenderer(EntityRendererProvider.Context context) {
        super(
                context,
                new SeaLionModel(context.bakeLayer(SeaLionClient.ADULT_LAYER)),
                new SeaLionModel(context.bakeLayer(SeaLionClient.BABY_LAYER)),
                SHADOW_RADIUS
        );
    }

    @Override
    public SeaLionRenderState createRenderState() {
        return new SeaLionRenderState();
    }

    @Override
    public void extractRenderState(SeaLion seaLion, SeaLionRenderState state, float partialTick) {
        super.extractRenderState(seaLion, state, partialTick);
        state.swimAmount = seaLion.getSwimAmount(partialTick);
        state.sitAmount = seaLion.getSitAmount(partialTick);
        state.clapPhase = seaLion.getClapPhase(partialTick);
        int tick = seaLion.getAttackAnimationTick();
        state.attackProgress = tick > 0 ? Math.max(0.0F, (tick - partialTick) / SeaLion.ATTACK_ANIMATION_LENGTH) : 0.0F;
    }

    /**
     * Sleeps flat on its belly, not on its side: the model lays itself down, nothing to turn here.
     */
    @Override
    protected void applySleepPose(SeaLionRenderState state, PoseStack poseStack, float amount) {
    }
}
