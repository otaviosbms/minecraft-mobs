package com.otavi.mobmod.client.mob.lion;

import com.otavi.mobmod.client.core.ModMobRenderer;
import com.otavi.mobmod.entity.genetics.Sex;
import com.otavi.mobmod.mob.lion.Lion;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * Textures come from {@link ModMobRenderer}: lion.png, lion_albino.png and lion_melanistic.png.
 * The cub model is a scaled-down adult, so both share the same UV layout.
 */
public class LionRenderer extends ModMobRenderer<Lion, LionRenderState, LionModel> {
    public LionRenderer(EntityRendererProvider.Context context) {
        super(
                context,
                new LionModel(context.bakeLayer(LionClient.ADULT_LAYER)),
                new LionModel(context.bakeLayer(LionClient.CUB_LAYER)),
                0.6F
        );
    }

    @Override
    public LionRenderState createRenderState() {
        return new LionRenderState();
    }

    @Override
    public void extractRenderState(Lion lion, LionRenderState state, float partialTick) {
        super.extractRenderState(lion, state, partialTick);
        state.attackProgress = progress(lion.getAttackAnimationTick(), Lion.ATTACK_ANIMATION_LENGTH, partialTick);
        state.roarProgress = progress(lion.getRoarAnimationTick(), Lion.ROAR_ANIMATION_LENGTH, partialTick);
        state.growlProgress = progress(lion.getGrowlAnimationTick(), Lion.GROWL_ANIMATION_LENGTH, partialTick);
        state.angerAmount = lion.isAggressive() ? 1.0F : 0.0F;
    }

    private static float progress(int tick, int length, float partialTick) {
        return tick > 0 ? Math.max(0.0F, (tick - partialTick) / length) : 0.0F;
    }

    /**
     * Lies on its side like the default pose: the body (9 px wide once scaled) rests on the ground. The mane of a male is wider
     * than the body, so a male lies a little higher to keep it out of the ground.
     */
    @Override
    protected float getSleepingHalfWidth(LionRenderState state) {
        boolean maned = state.traits.sex == Sex.MALE && !state.isBaby;
        return state.boundingBoxWidth * (maned ? 0.4F : 0.31F);
    }
}
